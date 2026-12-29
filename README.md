# 轻跳 · QingTiao

轻跳通过 Android 无障碍服务，在你选定的应用中识别并点击已有的广告「跳过」或「关闭」按钮。识别在设备上完成，无需 Root 或联网。支持 Android 8.0（API 26）及以上。

**[下载 1.2.0 APK](https://github.com/wslzx22/QingTiao/releases/download/v1.2.0/QingTiao-1.2.0.apk)** · [发布说明和校验值](https://github.com/wslzx22/QingTiao/releases/tag/v1.2.0) · [使用指南](docs/guide.md) · [MIT 许可](LICENSE)

<p align="center">
  <img src="docs/screenshots/home.png" width="30%" alt="首页，可暂停运行和选择应用">
  <img src="docs/screenshots/categories.png" width="30%" alt="更多广告类型，可分别开关七类规则">
  <img src="docs/screenshots/rewards.png" width="30%" alt="激励视频默认为不处理">
</p>

## 第一次使用

1. 安装后，先打开「生效应用」。轻跳会预选部分已安装的常用应用，请逐一核对，只保留希望自动点击的应用。
2. 回到首页，阅读权限说明，确认接受后再到系统设置开启轻跳的无障碍服务。
3. 在「功能自测」里试试模拟页面。在首页和「更多广告类型」中按需调整规则。遇到误点，请点「暂停运行」或在系统设置中关闭服务。

> **无障碍服务有权读取窗口内容并代你点击。** 自动判断可能出错。请勿勾选银行、支付、密码管理等敏感应用。激励视频默认不处理，选择「尽早退出」可能自动确认放弃奖励。

## 能做什么

- 识别部分开屏、倒计时、摇一摇、弹窗、视频和插屏广告的可用退出控件。
- 1.2.0 新增七类独立开关，分别处理横幅、信息流、悬浮广告、优惠券与红包、会员推广、应用下载推广、滑动与互动广告。
- 激励视频可选「不处理」「获奖后关闭」或「尽早退出」。轻跳不代领或验证奖励。
- 识别依赖界面提供的控件。纯图片、锁定的按钮和没有可用退出控件的页面可能无法处理。轻跳不会拦截网络请求、修改目标应用或模拟摇动手机。

## 隐私与使用范围

应用没有申请联网权限，不截图，不保存界面文字。设备本地保留设置、所选应用包名、累计点击次数和最近 20 条点击记录。每条记录包含时间、应用包名和规则类型，可在「本机记录」中清除。

部分规则使用应用包名和控件标识，界面变化可能导致漏点或误点。预选列表不代表与相关应用存在合作关系或已逐一验证兼容。使用或分发前，请考虑适用的法律和相关服务条款，尤其是面向特定应用的自动操作。

## 本地构建与测试

在 Windows 上准备 PowerShell 5.1 或 7、JDK 17、Android SDK Platform 35 和 Build Tools 35.0.0。将 `JAVA_HOME` 和 `ANDROID_HOME` 分别指向 JDK 和 Android SDK 根目录。在仓库根目录运行以下命令，构建过程无需 Gradle 或联网。

```powershell
.\tests\test-rules.ps1
.\build.ps1
```

构建脚本生成 `build/QingTiao/QingTiao.apk`，并检查签名和对齐。首次运行会在 `%LOCALAPPDATA%\QingTiao\signing` 创建本机密钥和密码文件，可用 `-SigningDir` 指定其他私有目录。请在仓库外妥善备份这两个文件。自行签名的 APK 无法直接覆盖安装签名不同的发布版。

1.2.0 通过了 405 项 Java 规则检查。[模拟器记录](tests/device-results.txt)涵盖 99 项跨应用测试，使用本地模拟广告。参见[复测方法](tests/README.md)。这些结果不代表所有真机或商业应用的表现。

## 许可与来源

轻跳采用 [MIT 许可证](LICENSE)。部分无障碍事件处理和控件遍历代码改编自 Zhengfa Dang 的 [Android-Touch-Helper](https://github.com/zfdang/Android-Touch-Helper)。[上游许可全文](app/src/main/assets/Android-Touch-Helper-LICENSE.txt)随安装包提供，应用内可从「使用帮助 → 查看开源许可」阅读。更多来源见 [NOTICE.md](NOTICE.md)。
