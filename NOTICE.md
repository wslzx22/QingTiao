# 来源与许可

## Android-Touch-Helper

[Android-Touch-Helper](https://github.com/zfdang/Android-Touch-Helper) 采用 MIT 许可，版权所有者为 Zhengfa Dang。轻跳的 `SkipService.java` 和 `Rules.java` 改编了 [TouchHelperServiceImpl.java](https://github.com/zfdang/Android-Touch-Helper/blob/master/app/src/main/java/com/zfdang/touchhelper/TouchHelperServiceImpl.java) 中的窗口事件处理、启动时限、逐层遍历、文字与无障碍描述检查。已改为在单个工作线程内先核对整个窗口，再选择可见且可点击的小控件。没有移植坐标点击、手势或远程规则。

[MIT 许可全文](app/src/main/assets/Android-Touch-Helper-LICENSE.txt) 同时包含在 APK 资源中。可在「使用帮助 → 查看开源许可」阅读。

## 控件示例

- [GKD 本地规则文档](https://github.com/gkd-kit/docs/blob/main/gkd-docs/guide/subscription.md) 展示了知乎的 `btn_skip` 等控件特征。
- [SKIP 应用布局记录](https://github.com/GuoXiCheng/SKIP/blob/main/app/src/main/assets/skip_config_v3.yaml) 提供了部分应用与广告 SDK 的控件名称示例，如 `tt_splash_skip_btn` 和 `homesplash_close_fullscreen`。
- [公开的广告控件布局示例](https://github.com/xue-mark/BACKUP-LiTiaotiao-Custom-Rules/blob/main/AllRules.json) 可查到插屏和视频结束页的部分控件组合。1.1.0 在本机核对同一窗口中的标识和关闭按钮，未引入第三方规则包。
- 1.2.0 根据 [GKD 社区公开的应用控件示例](https://github.com/AIsouler/GKD_subscription/tree/main/src/apps) 补充了部分布局识别条件，例如 [知乎](https://github.com/AIsouler/GKD_subscription/blob/main/src/apps/com.zhihu.android.ts)、[网易云音乐](https://github.com/AIsouler/GKD_subscription/blob/main/src/apps/com.netease.cloudmusic.ts)、[京东](https://github.com/AIsouler/GKD_subscription/blob/main/src/apps/com.jingdong.app.mall.ts)、[百度网盘](https://github.com/AIsouler/GKD_subscription/blob/main/src/apps/com.baidu.netdisk.ts)、[美团](https://github.com/AIsouler/GKD_subscription/blob/main/src/apps/com.sankuai.meituan.ts)、[哔哩哔哩](https://github.com/AIsouler/GKD_subscription/blob/main/src/apps/tv.danmaku.bili.ts)、[喜马拉雅](https://github.com/AIsouler/GKD_subscription/blob/main/src/apps/com.ximalaya.ting.android.ts) 和 [雷神加速器](https://github.com/AIsouler/GKD_subscription/blob/main/src/apps/com.nn.accelerator.box.ts)。
- 轻跳根据公开的包名和控件名编写自己的条件。不包含 GKD、SKIP 的程序、规则文件或订阅库。控件名可能随应用版本变化，预选应用列表也不代表已逐款实测。

## 横幅和信息流

[Google AdMob 可收起横幅](https://developers.google.com/admob/android/banner/collapsible) 展示了折叠后保留的小横幅。[Google AdMob 原生广告](https://developers.google.com/admob/android/native/advanced) 介绍了 AdChoices 标志。轻跳会排除可识别的广告信息、反馈和举报控件，不将这些标志用作关闭按钮。

## 系统资料

- [Android 无障碍服务生命周期](https://developer.android.com/reference/android/accessibilityservice/AccessibilityService#lifecycle)
- [Android 受限制的设置](https://support.google.com/android/answer/12623953?hl=zh-Hans)
- [Android 平台的传感器管理权限](https://android.googlesource.com/platform/frameworks/base/+/refs/heads/main/core/res/AndroidManifest.xml#3161)
- [华为部分系统的设备方向权限示例](https://consumer.huawei.com/cn/support/content/zh-cn16002151/)

## 激励视频

[Google AdMob 激励广告](https://developers.google.com/admob/android/rewarded?hl=zh-cn) 和 [Pangle 激励视频](https://www.pangleglobal.com/integration/android-rewarded-video-ads) 的开发文档区分了广告关闭与奖励发放。轻跳仅尝试点击现有按钮，未集成广告 SDK，不接收奖励回调，不能判定或改变奖励到账状态。
