# 跨应用测试

[1.3.0 测试记录](verification-1.3.0.md)包含覆盖升级、清理最近任务、关机重启、暂停恢复及批量勾选。默认配置完整复测的逐项结果见 [device-1.3.0.txt](device-1.3.0.txt)。

请先按[项目首页](../README.md)准备构建环境，所有命令都在项目根目录运行。

要复现跨应用测试，使用独立测试模拟器、Android Platform Tools 和下面的测试应用。测试应用仅显示本地模拟页面，不访问外部链接。仅在模拟器上安装两个 APK，在轻跳中只选择「轻跳 QA」，手动开启服务、首页四个常规开关及「更多广告类型」内的七个开关。脚本不会修改设置，请在运行每条测试命令前切换到对应的激励视频模式。

```powershell
.\build.ps1 -ProjectRoot .\fixture -Name Fixture
# 测试应用位于 build/Fixture/Fixture.apk
$serial = '替换为测试模拟器序列号'
# 首页选择「不处理」
.\tests\test-device.ps1 -Serial $serial -Mode OFF
# 首页选择「获奖后关闭」
.\tests\test-device.ps1 -Serial $serial -Mode AFTER -OnlyReward
# 首页选择「尽早退出」并确认
.\tests\test-device.ps1 -Serial $serial -Mode EARLY -OnlyReward
# 首页选择「不处理」，在「更多广告类型」中点「全部关闭」，保留首页四个常规开关
.\tests\test-device.ps1 -Serial $serial -Mode OFF -OnlyNew -ExtrasOff
```

[1.2.0 模拟器测试记录](device-results.txt)包含 52 项默认配置测试、两个激励模式各 12 项测试，以及关闭七类新增规则后的 23 项测试。共 99 项，使用 Android 12L（API 32）模拟器和本地测试应用完成。
