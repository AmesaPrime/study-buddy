package com.example.studybuddy.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.nio.charset.StandardCharsets

/**
 * 原生云端客户端：直连 WorkBuddy 云后端（PostgREST + 手机号 OTP 认证）。
 * 仅使用 Android 内置类，不引入任何第三方依赖。
 *
 * 协议与 Web 原型使用的 @tencent-ai/workbuddy-cloud-sdk 完全一致，
 * 因此手机 APP 主界面与网页版可共用同一份云端数据。
 */
class CloudClient(context: Context) {

    companion object {
        private const val ENDPOINT = "https://kaoyan-study-design.app.workbuddy.host"
        private const val PUBLISHABLE_KEY =
            "wbpk_8wEsU5ptzVz333aAAO8v58_mJotKT1I0l2iYC3NR6aBUkRVQ1HoI4lh"
        private const val AUTH_BASE = "$ENDPOINT/.cloud/auth"
        private const val DB_BASE = "$ENDPOINT/.cloud/database/rest/study_state_app"
        private const val PREF = "studybuddy_cloud_session"
        private const val CONNECT_TIMEOUT = 12000
        private const val READ_TIMEOUT = 15000
    }

    private val prefs = context.applicationContext.getSharedPreferences(PREF, Context.MODE_PRIVATE)

    data class Result<T>(val ok: Boolean, val data: T? = null, val error: String? = null)
    data class Session(val accessToken: String, val refreshToken: String, val expiresAt: Long, val phone: String)
    data class Row(val id: Long, val state: JSONObject, val rev: Long)

    @Volatile
    private var session: Session? = loadSession()

    val isLoggedIn: Boolean get() = session != null
    val loggedInPhone: String? get() = session?.phone

    private fun loadSession(): Session? {
        val token = prefs.getString("access_token", "") ?: ""
        if (token.isBlank()) return null
        return Session(
            accessToken = token,
            refreshToken = prefs.getString("refresh_token", "") ?: "",
            expiresAt = prefs.getLong("expires_at", 0L),
            phone = prefs.getString("phone", "") ?: ""
        )
    }

    private fun saveSession(s: Session) {
        session = s
        prefs.edit()
            .putString("access_token", s.accessToken)
            .putString("refresh_token", s.refreshToken)
            .putLong("expires_at", s.expiresAt)
            .putString("phone", s.phone)
            .apply()
    }

    fun logout() {
        session = null
        prefs.edit().clear().apply()
    }

    private fun normalizePhone(phone: String): String {
        val digits = phone.replace(Regex("\\D"), "")
        val local = when {
            digits.startsWith("0086") -> digits.substring(4)
            digits.startsWith("86") && digits.length == 13 -> digits.substring(2)
            else -> digits
        }
        return "+86 $local"
    }

    private fun sessionFrom(json: JSONObject, phone: String): Session {
        val token = json.optString("access_token", "")
        val expiresIn = json.optLong("expires_in", 3600L)
        return Session(
            accessToken = token,
            refreshToken = json.optString("refresh_token", ""),
            expiresAt = System.currentTimeMillis() + expiresIn * 1000L - 60_000L,
            phone = phone
        )
    }

    /** 发送手机验证码，返回 verificationId 与是否为老用户 */
    fun sendOtp(phone: String): Result<Pair<String, Boolean>> {
        return try {
            val body = JSONObject().apply {
                put("phone_number", normalizePhone(phone))
                put("target", "ANY")
            }
            val resp = request("POST", "$AUTH_BASE/v1/verification", body, token = null)
            if (!resp.ok) return Result(false, error = resp.error)
            val vid = resp.json?.optString("verification_id", "") ?: ""
            if (vid.isBlank()) return Result(false, error = "验证码服务未返回有效标识")
            Result(true, vid to (resp.json?.optBoolean("is_user", false) ?: false))
        } catch (e: Exception) {
            Result(false, error = "发送验证码失败：${e.message}")
        }
    }

    /** 验证验证码并完成登录（新用户自动注册） */
    fun verifyAndLogin(
        phone: String,
        verificationId: String,
        code: String,
        isExistingUser: Boolean
    ): Result<Session> {
        return try {
            val verifyBody = JSONObject().apply {
                put("verification_id", verificationId)
                put("verification_code", code.trim())
            }
            val verifyResp = request("POST", "$AUTH_BASE/v1/verification/verify", verifyBody, token = null)
            if (!verifyResp.ok) return Result(false, error = verifyResp.error)
            val vt = verifyResp.json?.optString("verification_token", "") ?: ""
            if (vt.isBlank()) return Result(false, error = "验证码无效或已过期")

            // 后端并非总返回 is_user，先按提示选路径，失败时自动回退另一条
            val primary = if (isExistingUser) "/v1/signin" else "/v1/signup"
            val fallback = if (isExistingUser) "/v1/signup" else "/v1/signin"
            var resp = postSession(primary, phone, vt)
            if (!resp.ok) resp = postSession(fallback, phone, vt)
            if (!resp.ok) return Result(false, error = resp.error)
            val data = resp.json
            if (data == null || data.optString("access_token", "").isBlank())
                return Result(false, error = "登录未返回访问令牌")
            val s = sessionFrom(data, normalizePhone(phone))
            saveSession(s)
            Result(true, s)
        } catch (e: Exception) {
            Result(false, error = "登录失败：${e.message}")
        }
    }

    /** 确保 access_token 有效，必要时自动刷新 */
    private fun ensureToken(): String? {
        val s = session ?: return null
        if (System.currentTimeMillis() < s.expiresAt) return s.accessToken
        val rt = s.refreshToken
        if (rt.isBlank()) {
            logout()
            return null
        }
        return try {
            val body = JSONObject().apply {
                put("grant_type", "refresh_token")
                put("refresh_token", rt)
            }
            val resp = request("POST", "$AUTH_BASE/v1/token", body, token = null)
            val data = resp.json
            if (!resp.ok || data == null) {
                logout()
                return null
            }
            val next = sessionFrom(data, s.phone)
            saveSession(next)
            next.accessToken
        } catch (e: Exception) {
            logout()
            null
        }
    }

    /** 读取云端唯一一行状态 */
    fun selectState(): Result<Row?> {
        val token = ensureToken() ?: return Result(false, error = "未登录")
        return try {
            val resp = request("GET", "$DB_BASE?select=id,state,rev&limit=1", null, token)
            if (!resp.ok) return Result(false, error = resp.error)
            val arr = resp.array ?: return Result(true, null)
            if (arr.length() == 0) return Result(true, null)
            val row = arr.getJSONObject(0)
            val state = row.optJSONObject("state") ?: JSONObject()
            Result(true, Row(row.getLong("id"), state, row.getLong("rev")))
        } catch (e: Exception) {
            Result(false, error = "读取云端失败：${e.message}")
        }
    }

    /** 仅探测版本号（轻量轮询） */
    fun probeRev(): Result<Long?> {
        val token = ensureToken() ?: return Result(false, error = "未登录")
        return try {
            val resp = request("GET", "$DB_BASE?select=rev&limit=1", null, token)
            if (!resp.ok) return Result(false, error = resp.error)
            val arr = resp.array ?: return Result(true, null)
            if (arr.length() == 0) return Result(true, null)
            Result(true, arr.getJSONObject(0).getLong("rev"))
        } catch (e: Exception) {
            Result(false, error = "探测云端失败：${e.message}")
        }
    }

    /** 插入首行（rev = 1） */
    fun insertState(state: JSONObject): Result<Row> {
        val token = ensureToken() ?: return Result(false, error = "未登录")
        return try {
            val body = JSONObject().apply {
                put("state", state)
                put("rev", 1)
            }
            val resp = request("POST", "$DB_BASE?select=id,rev", body, token)
            if (!resp.ok) return Result(false, error = resp.error)
            val arr = resp.array
            if (arr == null || arr.length() == 0) return Result(false, error = "云端未返回新记录")
            val row = arr.getJSONObject(0)
            Result(true, Row(row.getLong("id"), state, row.getLong("rev")))
        } catch (e: Exception) {
            Result(false, error = "初始化云端失败：${e.message}")
        }
    }

    /** 乐观锁更新（rev 匹配才写入，避免覆盖另一台设备的并发修改） */
    fun updateState(id: Long, expectedRev: Long, state: JSONObject): Result<Long> {
        val token = ensureToken() ?: return Result(false, error = "未登录")
        return try {
            val body = JSONObject().apply {
                put("state", state)
                put("rev", expectedRev + 1)
            }
            val q = "?id=eq.$id&rev=eq.$expectedRev&select=id,rev"
            val resp = request("PATCH", "$DB_BASE$q", body, token)
            if (!resp.ok) return Result(false, error = resp.error)
            val arr = resp.array
            if (arr == null || arr.length() == 0) return Result(false, error = "CONFLICT")
            val rev = arr.getJSONObject(0).getLong("rev")
            Result(true, rev)
        } catch (e: Exception) {
            Result(false, error = "上传云端失败：${e.message}")
        }
    }

    private fun postSession(path: String, phone: String, verificationToken: String): HttpResult {
        val body = JSONObject().apply {
            if (path == "/v1/signin") {
                put("username", normalizePhone(phone))
                put("verification_token", verificationToken)
            } else {
                put("phone_number", normalizePhone(phone))
                put("verification_token", verificationToken)
            }
        }
        return request("POST", "$AUTH_BASE$path", body, token = null)
    }

    private class HttpResult(val ok: Boolean, val json: JSONObject? = null, val array: JSONArray? = null, val error: String? = null)

    private fun request(method: String, urlStr: String, body: JSONObject?, token: String? = null): HttpResult {
        var conn: HttpURLConnection? = null
        return try {
            conn = URL(urlStr).openConnection() as HttpURLConnection
            conn.connectTimeout = CONNECT_TIMEOUT
            conn.readTimeout = READ_TIMEOUT
            conn.requestMethod = method
            conn.setRequestProperty("x-wb-webapp-access-key", PUBLISHABLE_KEY)
            conn.setRequestProperty("Accept", "application/json")
            if (token != null) conn.setRequestProperty("Authorization", "Bearer $token")
            when (method) {
                "POST", "PATCH" -> {
                    conn.setRequestProperty("Content-Type", "application/json")
                    conn.setRequestProperty("Prefer", "return=representation")
                    conn.doOutput = true
                    val bytes = (body?.toString() ?: "{}").toByteArray(StandardCharsets.UTF_8)
                    conn.outputStream.use { it.write(bytes) }
                }
            }
            val code = conn.responseCode
            val stream = if (code >= 400) conn.errorStream else conn.inputStream
            val text = stream?.let { s ->
                BufferedReader(InputStreamReader(s, StandardCharsets.UTF_8)).use { r ->
                    val sb = StringBuilder()
                    var line: String?
                    while (r.readLine().also { line = it } != null) sb.append(line)
                    sb.toString()
                }
            } ?: ""
            if (code >= 400) {
                val msg = try {
                    val err = JSONObject(text)
                    err.optString("message", err.optString("error_description", text))
                } catch (_: Exception) {
                    text.ifBlank { "HTTP $code" }
                }
                return HttpResult(false, error = msg)
            }
            val trimmed = text.trim()
            when {
                trimmed.startsWith("[") -> HttpResult(true, array = JSONArray(trimmed))
                trimmed.startsWith("{") -> HttpResult(true, json = JSONObject(trimmed))
                else -> HttpResult(true)
            }
        } catch (e: Exception) {
            HttpResult(false, error = "网络异常：${e.message}")
        } finally {
            conn?.disconnect()
        }
    }
}
