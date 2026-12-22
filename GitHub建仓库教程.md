# GitHub 建仓库 + 上传代码 傻瓜教程

这一步**必须用电脑**完成（手机浏览器做不了），全程大概 10 分钟。不用懂代码，照着点就行。

---

## 开工前准备

1. 一台能上网的电脑（Windows 或 Mac 都行）
2. 一个常用邮箱（QQ 邮箱、163 邮箱都可以）
3. 把 `study-buddy.zip` 在电脑上**解压**，得到一个 `study-buddy` 文件夹，先放在桌面（不要直接在 zip 里操作）

---

## 第 1 步：注册 GitHub 账号

1. 浏览器打开 <https://github.com/signup>
2. `Email`：填你的邮箱
3. `Password`：设一个密码（自己记住）
4. `Username`：起个用户名，只能用英文字母、数字和横杠，比如 `study-2026`（如果提示被占用，就换一个）
5. 按页面提示完成拼图验证，点 `Create account`
6. 去邮箱收一封验证邮件，点里面的链接完成验证（没收到就看一下垃圾邮件箱）

已经在 GitHub 注册过的话，直接登录，跳过这步。

---

## 第 2 步：新建一个 Public 仓库

1. 登录 GitHub 后，看页面**右上角**，有一个 `+` 号，点它 → 在下拉菜单里选 `New repository`
2. `Repository name`：填 `study-buddy`（随便起，只能用英文）
3. 往下一点会看到 `Public` 和 `Private` 两个圆点，**一定选 `Public`**
4. 下面的选项（Add a README file 等）**全部不要勾**，保持空的状态
5. 点绿色的 `Create repository` 按钮

---

## 第 3 步：上传代码（最关键，仔细看）

> **重要更新：** 旧教程里让你找的 `…or upload an existing file` 这行字，GitHub 新版界面已经改掉了，**找不到是正常的，不用再找**。现在统一的入口是文件列表上方的 `Add file` 按钮。

建好仓库后，你会看到仓库主页的文件列表（哪怕是空的也有这一行）。在文件列表的**右上方**，找到绿色的 **`Add file`** 按钮，点它 → 在下拉菜单里选 **`Upload files`**，就进入了上传页面。

这一步分两小步，一定要都做完：

### 3A：先上传普通文件

1. 在电脑上打开解压好的 `study-buddy` 文件夹
2. 全选里面的**可见文件和文件夹**（`settings.gradle.kts`、`build.gradle.kts`、`gradle.properties`、`gradle`、`app`、`README.md`、本教程文件等）
3. 把它们拖进浏览器的上传区域（或者点 `choose your files` 去选中它们）
4. 等全部上传完，点绿色的 `Commit changes` 提交

### 3B：再单独建编译脚本（漏了这一步就永远不会有安装包！）

`.github` 是隐藏文件夹，直接拖拽经常传不上去，所以这里用**手动新建文件**的方式，最稳：

1. 回到仓库主页面（点页面顶部的仓库名字就能回去）
2. 点 `Add file` 按钮 → 选 `Create new file`
3. 在文件名输入框里，**原样输入**：

```
.github/workflows/build.yml
```

（带斜杠，GitHub 会自动帮你建好 `.github` 和 `workflows` 两个文件夹，不用手动建）

4. 在下面的大输入框里，把下面这段内容**从头到尾完整复制粘贴进去**：

```yaml
name: Build Android APK

on:
  push:
    branches: [ main, master ]
  workflow_dispatch:

jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - name: Checkout
        uses: actions/checkout@v4

      - name: Setup JDK 17
        uses: actions/setup-java@v4
        with:
          distribution: temurin
          java-version: '17'

      - name: Setup Android SDK
        uses: android-actions/setup-android@v3

      - name: Install build tools
        run: |
          sdkmanager "platforms;android-34" "build-tools;34.0.0"
          yes | sdkmanager --licenses || true

      - name: Setup Gradle
        uses: gradle/actions/setup-gradle@v3
        with:
          gradle-version: '8.7'

      - name: Build Debug APK
        run: gradle assembleDebug --no-daemon --stacktrace

      - name: Upload APK
        uses: actions/upload-artifact@v4
        with:
          name: study-buddy-apk
          path: app/build/outputs/apk/debug/app-debug.apk
          if-no-files-found: error
```

5. 拉到页面最下面，点绿色的 `Commit changes` 提交

> 如果你在 3A 拖文件时把 `.github` 也拖上去了，没关系，3B 再提交一次只是把同样内容覆盖一遍，不会出错。**但 3B 一定要做**，这是编译能不能跑起来的开关。

---

## 第 4 步：等它自动编译

1. 在仓库页面点顶部的 `Actions` 标签
2. 左侧列表里点 `Build Android APK`
3. 右边会出现一次运行记录（名字类似 "Build Android APK"），点进去
4. 等 3–8 分钟（第一次会慢一些），页面上方出现**绿色对勾**就是编译成功了
5. 如果是**红色叉号**：点进去看报错，把报错信息截图发给我，我来改代码

---

## 第 5 步：下载安装包

1. 编译成功的页面往下滑，找到 `Artifacts` 区域，里面有一个 `study-buddy-apk`，点它
2. 会下载一个 zip 压缩包，解压
3. 里面有个 `app-debug.apk`，这就是安装包

---

## 第 6 步：装到手机上

1. 把 `app-debug.apk` 发给她
2. 她手机上：设置 → 安全/隐私 → **安装未知应用** → 给"文件管理"或"浏览器"授权
3. 在文件管理器里找到 APK，点它 → 选"软件包安装程序" → 安装

**微信传 APK 的坑**：微信会把 `.apk` 自动改名成 `.apk.1`，导致装不上。解决办法二选一：
- 用 QQ 发，或传到网盘给她下载链接，让她用浏览器下载
- 或者她在文件管理里找到 `xxx.apk.1`，长按重命名，把末尾的 `.1` 删掉

**华为/小米手机**：如果提示"纯净模式"拦截，临时关掉或点"仍要安装"。看到风险提示是正常的（自己签名的应用都会提示），点继续即可。

---

## 卡住了怎么办

把**出错的那一页截图**发给我，告诉我卡在第几步。常见情况：

- `Actions` 里没有编译记录 → 检查 3B 的 `.github/workflows/build.yml` 是否真的建好了
- 红色叉号 → 代码问题，截图发我
- 找不到 `Artifacts` → 只有绿色对勾的编译才有产物，红色/黄色都没有
- 提示用户名/仓库名冲突 → 换个名字就行，不影响编译
