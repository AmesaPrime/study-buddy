package com.example.studybuddy.ui

import android.annotation.SuppressLint
import android.net.Uri
import android.webkit.CookieManager
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView

private const val CLOUD_URL = "https://kaoyan-study-design.app.workbuddy.host/?sharecode=RJR4CJF6JK"

/**
 * 云同步页：内嵌已发布的实时同步网页版。
 * 两部手机登录同一账号后，今日任务、计划、积分、里程碑、奖品与图标自动实时同步。
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun CloudScreen(onBack: () -> Unit) {
    val filePathCallback = remember { mutableStateOf<ValueCallback<Array<Uri>>?>(null) }
    val canGoBack = remember { mutableStateOf(false) }
    val webViewRef = remember { mutableStateOf<WebView?>(null) }

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        val cb = filePathCallback.value
        filePathCallback.value = null
        cb?.onReceiveValue(if (uri == null) null else arrayOf(uri))
    }

    BackHandler {
        val wv = webViewRef.value
        if (canGoBack.value && wv != null) wv.goBack() else onBack()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Harmony.Bg)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Harmony.Card)
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onBack) {
                Text("← 返回", color = Harmony.Blue, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(4.dp))
            Text(
                "☁️ 跨手机实时同步",
                color = Harmony.Ink,
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = { webViewRef.value?.reload() }) {
                Text("刷新", color = Harmony.Ink2, fontSize = 12.sp)
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFFEEF0FF))
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Text(
                "在两部手机登录同一手机号，任一端改动后另一端 2~3 秒内自动更新。",
                color = Harmony.Ink2,
                fontSize = 10.5.sp,
                lineHeight = 15.sp
            )
        }
        AndroidView(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp, vertical = 6.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Harmony.Card),
            factory = { ctx ->
                WebView(ctx).apply {
                    webViewRef.value = this
                    CookieManager.getInstance().setAcceptCookie(true)
                    settings.apply {
                        javaScriptEnabled = true
                        domStorageEnabled = true
                        databaseEnabled = true
                        allowFileAccess = true
                        allowContentAccess = true
                        mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                        useWideViewPort = true
                        loadWithOverviewMode = true
                        userAgentString = "$userAgentString StudyBuddy/0.5.0"
                    }
                    webViewClient = object : WebViewClient() {
                        override fun onPageFinished(view: WebView?, url: String?) {
                            canGoBack.value = view?.canGoBack() == true
                        }
                    }
                    webChromeClient = object : WebChromeClient() {
                        override fun onShowFileChooser(
                            webView: WebView?,
                            cb: ValueCallback<Array<Uri>>?,
                            fileChooserParams: FileChooserParams?
                        ): Boolean {
                            filePathCallback.value?.onReceiveValue(null)
                            filePathCallback.value = cb
                            return try {
                                filePicker.launch("image/*")
                                true
                            } catch (e: Exception) {
                                filePathCallback.value = null
                                cb?.onReceiveValue(null)
                                false
                            }
                        }
                    }
                    loadUrl(CLOUD_URL)
                }
            }
        )
    }
}
