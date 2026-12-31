# 衣橱搭搭 · ClosetMatch

Kotlin 和 Jetpack Compose 编写的 Android 衣橱应用。支持衣物分类、搜索与筛选、拍照或从相册添加、AI 图片识别、根据天气和场合生成穿搭，以及穿搭收藏和历史记录。AI 体验服务源码位于 closetmatch_ai_server。

## 本地体验

在 Android 8.0（API 26）或更高版本的设备安装课程提供的 APK。启动后点击「先体验一下 →」即可浏览内置的 17 件示例衣物，无需注册。登录、注册和密码找回是课堂演示流程，不会创建在线账户。

查看衣橱、筛选衣物和浏览应用页面可离线使用。AI 图片识别需要配置有效的 DeepSeek 密钥。实时天气和穿搭页面需要连接运行中的体验服务。没有 DeepSeek 密钥时，服务仍可按规则生成穿搭。

## 构建 Android 应用

使用 Android Studio、JDK 17 和 Android SDK Platform 35。首次构建需要下载 Gradle 和 Android 依赖。在项目根目录打开 PowerShell 并运行：

    .\gradlew.bat :app:assembleDebug

调试 APK 会生成在 app/build/outputs/apk/debug/app-debug.apk。此目录是源代码提交内容，不包含编译缓存或 APK。GitHub 浏览器上传单个文件有大小限制，APK 如需通过网页上传，请将其放到 GitHub Release 附件中；也可使用 Git 命令提交。GitHub 仓库不需要放入 .gradle、build、.idea、.kotlin 或 local.properties。

## 启动体验服务

安装 Node.js 后，在另一台可供手机访问的电脑或同一台电脑打开 PowerShell：

    cd .\closetmatch_ai_server
    $env:DEEPSEEK_API_KEY = '你的 DeepSeek API Key'
    node server.mjs

如需仅体验规则穿搭和天气，可以不设置密钥。图片识别需要有效的 DeepSeek API Key。请勿把真实密钥或体验码写入代码或提交到仓库。

服务启动后，手机进入「我的 → 设置 → 体验服务」。电脑和手机在同一 Wi-Fi 时，填写电脑的局域网 IP 和端口 3000，例如 http://192.168.1.103:3000，并输入服务终端显示的体验码。模拟器可填写 http://10.0.2.2:3000。从手机访问电脑时，电脑防火墙必须允许相应局域网连接。其它可接受的服务地址和云隧道配置请查看后端运行说明。

## 数据说明

衣物照片、衣橱、设置和历史记录保存在设备本地。发起图片识别时，选中的照片会缩放至最长边 1200 像素并转成 JPEG，再发送给体验服务。使用内置的粉色外套示例时由服务端读取样例图片。穿搭请求包含衣物的名称和属性，不包含衣橱照片。局域网 HTTP 连接使用明文传输。
