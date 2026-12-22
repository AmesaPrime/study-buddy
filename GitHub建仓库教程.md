# GitHub 建仓库 + 上传代码 傻瓜教程

这一步**必须用电脑**完成（手机浏览器做不了），全程大概 10 分钟。不用懂代码，照着点就行。

---

## ⚠️ 脚本已修复 —— 如果你之前编译失败（红叉），先做这一步

第一次给的编译脚本里有一个多余的「Setup Android SDK」步骤，它会去下载一个已被谷歌删除的旧组件，导致编译在开始前就失败。**现已删除该步骤，脚本已修好。**

如果你之前已经按老脚本建过仓库、编译出现过红色叉号，不用重建仓库，只要把脚本更新一下：

1. 进入你的仓库，点顶部的 `Code` 标签
2. 依次点开 `.github` 文件夹 → `workflows` 文件夹 → 点击里面的 `build.yml`（或 `main.yml`，看你当时起的名字）
3. 点文件右上角的铅笔图标（编辑）
4. 把编辑框里的内容**全部删掉**，粘贴下面这段**修好的脚本**（就是本教程第 3B 步的那段，已同步更新）：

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
6. 点顶部 `Actions` 标签，会看到新的一次编译自动开始，等 3–8 分钟看绿色对勾

> 如果你是**第一次**从头开始做，忽略这一节，直接从下面的「开工前准备」开始即可 —— 第 3B 步里的脚本已经是修好的版本。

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

### 情况 A：看到 "Get started with GitHub Actions" 引导页（有 Simple workflow 卡片）

**这是新仓库的正常状态**，说明编译脚本还没建。好在就在这个页面直接建，不用退回去找左侧列表：

1. 点标题下方那行字里的蓝色链接 **`set up a workflow yourself`**（在 "Get started with GitHub Actions" 下面第二段话里）
2. 打开编辑器后，顶部文件名框默认是 `.github/workflows/main.yml` —— 把 `main.yml` 改成 **`build.yml`**（完整就是 `.github/workflows/build.yml`）
3. 把编辑器里的默认内容**全部删干净**，把上面第 3B 步那段脚本从头到尾粘贴进去
4. 点右上角绿色的 **`Commit changes`** 提交
5. 提交后页面跳回 Actions，这时就会出现 `Build Android APK` 的运行记录，点进去看进度

### 情况 B：左侧列表能看到 `Build Android APK`

直接点它，跳到下面的第 4 小步。

### 情况 C：左侧是空的，但不是引导页

说明第 3B 步的编译脚本没真正提交上去，按下面的排查做法：

   **排查：确认编译脚本在不在**
   - 点仓库顶部的 `Code` 标签回到文件列表
   - 看文件列表里有没有 `.github` 这个文件夹（可能显示为折叠的文件夹图标，点一下展开）
     - **没有** → 3B 没做成，回到第 3B 步重新做一遍：点 `Add file` → `Create new file`，文件名填 `.github/workflows/build.yml`，粘贴脚本，提交。提交完再点 `Actions` 看
     - **有** → 点进去，确认路径是 `.github` → `workflows` → `build.yml`，并且文件内容开头是 `name: Build Android APK`。如果路径不对（比如文件直接躺在 `.github` 里、少了 `workflows` 这一层），点进该文件选编辑，把文件名改成正确路径
   - 如果文件确实在正确位置，`Actions` 左侧还是空的：在 `Code` 页面随便改一下 README 并提交一次（比如加个空格），这次提交会重新触发编译

4. 进入 `Build Android APK` 后，右边会出现运行记录（名字类似 "Build Android APK"），点进去
5. 等 3–8 分钟（第一次会慢一些），页面上方出现**绿色对勾**就是编译成功了
6. 如果是**红色叉号**：点进去看报错，把报错信息截图发给我，我来改代码

> 小技巧：只要 `Actions` 标签下能看到**任何一条运行记录**，直接点那条记录进去就行，不一定非要从左侧列表进。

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
