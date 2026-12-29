# 轻跳 · QingTiao

轻跳通过 Android 无障碍服务，在你选定的应用中识别并点击已有的广告「跳过」或「关闭」按钮。识别在设备上完成，无需 Root 或联网。支持 Android 8.0（API 26）及以上。

**[下载 1.3.0 APK](https://github.com/wslzx22/QingTiao/releases/download/v1.3.0/QingTiao-1.3.0.apk)** · [发布说明和校验值](https://github.com/wslzx22/QingTiao/releases/tag/v1.3.0) · [使用指南](docs/guide.md) · [MIT 许可](LICENSE)

<p align="center">
  <img src="docs/screenshots/home.png" width="30%" alt="首页，可暂停运行和选择应用">
  <img src="docs/screenshots/picker.png" width="30%" alt="生效应用，支持全部勾选和取消全选">
  <img src="docs/screenshots/background.png" width="30%" alt="后台运行，可查看无障碍连接状态和电池管理设置">
</p>

## 1.3.0 更新

- **全部勾选**。在「生效应用」中批量勾选或取消全选，操作后可立即撤销。搜索时只改变匹配项。之后新安装的应用需手动勾选。
- **重启恢复**。系统保留授权并重新连接服务后，首次解锁即可恢复原有选择和规则。已暂停的服务仍会暂停。首页会区分「等待开启」和「等待连接」。
- **后台运行**。如果清理后台后经常断开，请在这里检查自启动和电池管理。系统强行停止应用后可能需重新打开轻跳。无障碍开关被关闭后，需手动开启。

已安装本项目 1.2.0 的用户可直接覆盖升级，无需卸载。

## 第一次使用

1. 安装后，先打开「生效应用」。轻跳会预选部分已安装的常用应用，请逐一核对，只保留希望自动点击的应用。
2. 回到首页，阅读权限说明，确认接受后再到系统设置开启轻跳的无障碍服务。
3. 在「功能自测」里试试模拟页面。在首页和「更多广告类型」中按需调整规则。遇到误点，请点「暂停运行」或在系统设置中关闭服务。

> **无障碍服务有权读取窗口内容并代你点击。** 自动判断可能出错。请勿勾选银行、支付、密码管理等敏感应用。激励视频默认不处理，选择「尽早退出」可能自动确认放弃奖励。

## 能做什么

- 识别部分开屏、倒计时、摇一摇、弹窗、视频和插屏广告的可用退出控件。
- [七类独立开关](docs/screenshots/categories.png)分别处理横幅、信息流、悬浮广告、优惠券与红包、会员推广、应用下载推广、滑动与互动广告。
- [激励视频](docs/screenshots/rewards.png)可选「不处理」「获奖后关闭」或「尽早退出」。轻跳不代领或验证奖励。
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

1.3.0 通过了 405 项 Java 规则检查。Android 12L 模拟器首次运行默认场景时有一次开屏漏点，完整复测时 52 项全部通过。详见[升级、重启与批量勾选测试记录](tests/verification-1.3.0.md)和[复测方法](tests/README.md)。模拟器结果不代表所有真机或商业应用的表现。

## 许可与来源

轻跳采用 [MIT 许可证](LICENSE)。部分无障碍事件处理和控件遍历代码改编自 Zhengfa Dang 的 [Android-Touch-Helper](https://github.com/zfdang/Android-Touch-Helper)。[上游许可全文](app/src/main/assets/Android-Touch-Helper-LICENSE.txt)随安装包提供，应用内可从「使用帮助 → 查看开源许可」阅读。更多来源见 [NOTICE.md](NOTICE.md)。
