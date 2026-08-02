# 练琴吧（PracticeMate）

练琴吧是一款面向日常器乐练习的开源 Android 工具，将节拍器、校音器和音乐术语查询放在一个离线应用中，打开即可练习。

## 当前功能

- 节拍器：30–240 BPM、每小节 1–16 拍、二/四/八/十六分音符拍值、强拍提示和点按测速
- 节奏型：基本拍、二至六连音、附点、反附点和反拍切分
- 节拍音色：电子音色与机械节拍器采样音色
- 校音器：实时麦克风采样、YIN 音高检测、音名与音分显示、A4 430–450 Hz 校准
- 主动对音：播放目标音，可按半音或全音升降，范围覆盖 A0–C8
- 律制：十二平均律、五限纯律和五度相生律；非平均律可选择主音/调性
- 音乐术语：48 个常用术语、全文搜索、分类筛选和本地收藏
- 浅色和深色主题
- Android 8.0（API 26）及以上版本

校音器的音频只在设备上实时处理，不会保存录音，也不会上传数据。应用当前不申请网络权限。

## 下载

正式安装包可从 [GitHub Releases](https://github.com/cysworld/PracticeMate/releases/latest) 下载。安装包支持 Android 8.0（API 26）及以上版本。

## 开发环境

- Android Studio
- JDK 17
- Android SDK 36

在 Windows 上构建：

```powershell
.\gradlew.bat test lintDebug assembleDebug
```

生成的调试安装包位于：

```text
app/build/outputs/apk/debug/app-debug.apk
```

正式发布使用固定的项目签名密钥，并由 GitHub Actions 自动完成测试、构建、签名校验和 Release 上传。维护说明见 [docs/RELEASING.md](docs/RELEASING.md)。

## 项目结构

```text
app/src/main/java/com/practicemate/app/
├─ feature/metronome/  节拍器设置、音频调度和界面
├─ feature/tuner/      麦克风采样、律制计算、目标音播放和界面
├─ feature/glossary/   离线术语数据和查询界面
└─ ui/                 应用导航和主题
```

## 音频资源

应用内的机械节拍器 PCM 文件由仓库根目录中的原始 WAV 转换而来。公开发布或接受第三方分发前，项目维护者需要确认这些音效的版权和再分发许可，并在仓库中明确标注对应许可证；Apache License 2.0 不会自动解决第三方音频资源的授权问题。

## 后续计划

- 常用乐器的专用定弦模式
- 练习计时、目标和历史记录
- 扩充并校对术语库
- 无障碍和不同尺寸设备测试

## 参与贡献

问题反馈和代码贡献请参阅 [CONTRIBUTING.md](CONTRIBUTING.md)。项目代码采用 [Apache License 2.0](LICENSE) 开源。
