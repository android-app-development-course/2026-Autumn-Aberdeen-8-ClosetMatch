# ClosetMatch 十人试用：本地 Node + localtunnel

每台 Android 手机运行同一个 APK，并在 App「我的 → 设置 → 体验服务」中输入本次 localtunnel HTTPS 地址和体验码。电脑运行 Node 后端，后端持有 DeepSeek API Key，负责衣物图片识别与从本机衣橱生成穿搭。天气来自 Open-Meteo。**电脑和两个 PowerShell 窗口必须保持运行。**

## 电脑端

打开第一个 PowerShell：

```powershell
cd D:\ClosetMatchAndroid\closetmatch_ai_server
$env:DEEPSEEK_API_KEY = '你的 DeepSeek API Key'
node server.mjs
```

终端会显示 3000 端口和本次 **体验码**。API Key 不要写进 APK，也不要发给体验者。服务使用 Node 内置模块，不需要为后端运行 `npm install`。

第二个 PowerShell：

```powershell
npx localtunnel --port 3000
```

第一次运行 `npx` 可能询问是否安装 localtunnel，输入 `y`。终端给出 `https://...loca.lt` 或 `https://...localtunnel.me` 地址。将这个 **HTTPS 地址** 和体验码发给 10 位体验者；localtunnel 的地址每次重启可能变化，重启后请他们在 App 设置里更新。该服务不保证长期稳定，适合课程限时试用。

## localtunnel 返回 503 时

如果在电脑上访问隧道的 `/api/health` 返回 `503 - Tunnel Unavailable`，说明 localtunnel 当前地址已经失效。本机 Node 服务无需改动。可以换用 Cloudflare Quick Tunnel（免注册，仍是临时试用）：

```powershell
npx wrangler tunnel quick-start http://localhost:3000
```

首次运行按提示安装 Wrangler。复制终端显示的 `https://...trycloudflare.com` 地址，在 App「我的 → 设置 → 体验服务」更新服务地址。Node 服务若重启，体验码也会变化，需要同步更新。Cloudflare Quick Tunnel 同样不是长期线上服务；电脑和隧道窗口需要保持运行。

## 手机端

1. 安装 `app/build/outputs/apk/debug/app-debug.apk`。正式发布需要自行生成签名版 APK。
2. 打开 App →「我的」→「设置」→「体验服务」，填 localtunnel 地址与体验码，点保存。
3. 首页选城市，检查天气；添加衣物照片，点开始识别；进入智能穿搭，生成搭配。
4. 如果某台手机的文件选择器未提供相机入口，可先从相册选图。项目没有自定义原生相机代码。

图片从手机通过 localtunnel 发送到你的电脑，再从电脑发送给 DeepSeek。只把隧道地址和体验码发给参与测试的同学。Open-Meteo 无需密钥；DeepSeek 按实际 token 用量计费，充值金额由你自己决定。

## 快速检查

电脑浏览器打开 `http://localhost:3000/api/health`，应显示 `{"ok":true,"aiConfigured":true}`。如果 `aiConfigured:false`，请在同一个 PowerShell 窗口设置 `DEEPSEEK_API_KEY` 并重新启动服务。手机端保存隧道地址后，如果天气仍无法加载，先检查两个 PowerShell 是否都在运行。
