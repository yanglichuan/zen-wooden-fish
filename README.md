# 万象木鱼 · ZenFish

<p align="center">
  <strong>一款基于 Jetpack Compose + Material 3 打造的赛博禅意木鱼 Android 应用</strong><br/>
  零外部音频素材 · 实时 DSP 合成音色与白噪音 · 6 款手绘矢量法器皮肤 · 呼吸共振 · 每日灵签 · 功德簿与祈愿回向
</p>

<p align="center">
  <img alt="Kotlin" src="https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?logo=kotlin&logoColor=white"/>
  <img alt="Jetpack Compose" src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white"/>
  <img alt="Min SDK" src="https://img.shields.io/badge/Min%20SDK-26%20(Android%208.0)-3DDC84?logo=android&logoColor=white"/>
  <img alt="Target SDK" src="https://img.shields.io/badge/Target%20SDK-35-3DDC84?logo=android&logoColor=white"/>
  <img alt="Offline First" src="https://img.shields.io/badge/100%25%20Offline-Zero%20External%20Assets-F59E0B"/>
</p>

---

## ✨ 功能亮点

### 1. 四大敲击禅修模式（叩敲主舞台）
- **自由静敲**：按下瞬间触发（`awaitFirstDown` 零延迟响应），木鱼挤压回弹、木槌挥击、冲击波纹与星屑粒子同步迸发；连续敲击可积攒 **10 / 25 / 50 连击倍率（x2 / x3 / x5）**，概率触发 **暴击加成** 与 **6 秒福缘金光双倍**！
- **自动挂机**：内置 **60 / 120 / 240 / 480 BPM** 多档节奏，支持随时启停与切换页面自动安全暂停。
- **定数持诵**：支持 **27 / 54 / 108 / 360** 颗念珠一轮，木鱼外圈实时点亮念珠进度环；圆满完成一轮可触发颂钵余韵并额外获赠 `+18` 功德。
- **呼吸禅修**：4.8 秒周期的呼吸引导光环随呼吸节奏收放，在光环转为翡翠绿的「心流甜区」顺势敲击可触发 **`心流 +3`** 共振加成。

### 2. 纯 Kotlin 实时合成音频引擎（零外部音频文件）
- 基于单路低延迟 `AudioTrack` (`MODE_STREAM`, 44.1 kHz 16-bit PCM) 与软限幅混音器 `SoftwareAudioMixer`，支持 **12 声部复音叠加**，极速连击不破音、不断音。
- **6 种合成音色**：`古刹檀木`、`清脆竹梆`、`空灵铜磬`、`赛博电音`、`8-Bit 像素`、`空谷水滴`。
- **3 种实时生成环境音**：`夜雨芭蕉`（粉红噪声雨声）、`古刹风铃`（微风伴随随机泛音风铃）、`深沉梵音`（低频共振冥想长音），支持音量调节与前后台生命周期自动暂停/恢复。

### 3. 法器工坊 & 每日灵签
- **6 款 Compose Canvas 手绘法器皮肤**：`檀香古木`、`赛博霓虹`（初始可用）、`碧玉琉璃`、`鎏金紫檀`、`星云幻境`、`像素复古`（积攒可用功德即可解锁，无任何内购）。
- **每日灵签 · 赛博问卜**：每日首抽免费（额外抽取消耗 10 功德），签文涵盖诗意偈语、幸运色、吉利方位以及现代「今日宜忌」，并保存最近抽签记录。
- **飘字文案工坊**：内置 `佛系经典`、`码农护体`（`Bug -`、`编译通过`、`需求不改`等）、`暴富锦鲤`、`考神上岸` 四大预设包，支持增删自定义祝福词条。

### 4. 功德簿、修行日课与祈愿回向
- **6 阶修行境界**：从 `Lv.1 初入禅门` 一路进阶至 `Lv.6 数字活佛`。
- **近 7 日功德走势图**：Compose `Canvas` 手绘胶囊柱状图 + 趋势连线，自动跨日结算。
- **每日修行日课 & 8 枚永久成就勋章**：`晨课三十叩`、`心流连击`、`今日问卜`、`珠圆玉润`、`一念回向` 等日课与成就自动追踪领取。
- **祈愿回向墙**：消耗功德点亮心愿灯牌，支持 `无Bug`、`暴富`、`安康`、`上岸`、`顺遂` 标签。

### 5. 双主题意境与细腻定制（禅堂设置）
- **双主题配色**：`跟随系统` / `浅色 · 宣纸素雅` / `深色 · 暗夜禅堂`。
- **物理触感定制**：支持 `关闭 / 轻柔 / 适中 / 铿锵` 四档震动强度。
- **无障碍与克制**：支持关闭飘字、关闭暴击、开启「减弱动画」模式，以及二次确认的数据重置功能。

---

## 📸 应用截图

### 核心禅修与双主题视觉

| 浅色宣纸 · 自由连击 | 定数持诵 · 百八念珠环 | 暗夜禅堂 · 赛博霓虹 | 呼吸禅修 · 翡翠心流环 |
| :---: | :---: | :---: | :---: |
| ![浅色自由敲击](docs/screenshots/01_tap_sandalwood_light.png) | ![定数持诵模式](docs/screenshots/02_tap_rosary_goal.png) | ![赛博霓虹暗夜](docs/screenshots/05_tap_cyber_dark.png) | ![呼吸禅修共振](docs/screenshots/06_tap_breath_cyber_dark.png) |

### 法器工坊、每日灵签、功德簿与设置

| 法器皮肤与灵签工坊 | 每日灵签 · 今日宜忌 | 功德簿与 7 日趋势 | 成就勋章与祈愿墙 | 禅堂个性化设置 |
| :---: | :---: | :---: | :---: | :---: |
| ![法器工坊](docs/screenshots/03_workshop_light.png) | ![每日灵签弹窗](docs/screenshots/04_fortune_slip.png) | ![功德簿统计](docs/screenshots/07_records_dark.png) | ![成就与祈愿墙](docs/screenshots/08_achievements_wish_dark.png) | ![禅堂设置](docs/screenshots/09_settings_dark.png) |

---

## 🏗 架构与目录结构

项目采用清晰的 **Clean Architecture + MVVM + 单向数据流（UDF）+ 手动依赖注入（`AppContainer`）** 分层：

```text
app/src/main/java/com/zenfish/app/
├── MainActivity.kt                  # Edge-to-Edge、主题同步、环境音生命周期调度
├── MainApplication.kt               # Application 容器入口
├── core/
│   ├── common/                      # AppResult、DispatcherProvider、TimeProvider、AppViewModelFactory
│   └── di/AppContainer.kt           # 应用级单例依赖图
├── domain/
│   ├── model/                       # 纯 Kotlin 领域模型（皮肤、音色、模式、境界、灵签、任务等）
│   ├── repository/                  # PreferencesRepository、WoodenFishRepository 接口
│   └── service/                     # CultivationEngine（纯领域规则）、SoundEngine、HapticEngine
├── data/
│   ├── audio/                       # WaveformSynthesizer（DSP 合成）、SoftwareAudioMixer、SynthesizedAudioEngine
│   ├── haptics/                     # AndroidHapticEngine（Vibrator / VibratorManager 兼容）
│   └── preferences/                 # DataStore + kotlinx-serialization-json 原子持久化
└── ui/
    ├── components/                  # WoodenFishArtwork、FloatingMeritOverlay、MeritHistoryChart、FortuneSlipDialog
    ├── navigation/                  # AppRoute、AppNavHost
    ├── screens/
    │   ├── tap/                     # 叩敲主舞台（TapScreen / TapViewModel / TapUiState）
    │   ├── workshop/                # 法器工坊（WorkshopScreen / WorkshopViewModel / WorkshopUiState）
    │   ├── records/                 # 功德簿（RecordsScreen / RecordsViewModel / RecordsUiState）
    │   └── settings/                # 禅堂设置（SettingsScreen / SettingsViewModel / SettingsUiState）
    └── theme/                       # 宣纸素雅 & 暗夜禅堂双套 Material 3 语义色板与排版
```

---

## 🚀 本地构建与运行

### 环境要求
- **JDK**: 17
- **Android SDK**: `compileSdk = 35`, `minSdk = 26`, `targetSdk = 35`
- **Gradle**: Wrapper 已内置 (`8.11.1`)

### 常用命令

```bash
# 1. 运行全量 JVM 单元测试
./gradlew testDebugUnitTest

# 2. 构建 Debug APK
./gradlew assembleDebug

# 3. 运行 Android Lint 静态检查 & Release (R8 混淆压缩) 构建
./gradlew lintDebug assembleRelease

# 4. 安装到已连接的真机或模拟器并启动
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n com.zenfish.app.debug/com.zenfish.app.MainActivity
```

---

## 🧪 测试与质量验证

- **单元测试**：共 `21` 个测试用例（9 个测试套件），覆盖 `CultivationEngine` 连击倍率/暴击/跨日重置/成就计算、`WaveformSynthesizer` & `SoftwareAudioMixer` PCM 合成与混音、`WoodenFishStorageDto` JSON 序列化往返，以及全部 4 个页面的 `ViewModel` 状态流与异常处理。
- **构建与检查**：`testDebugUnitTest`、`assembleDebug`、`lintDebug`、`lintVitalRelease`、`assembleRelease` 均已验证通过。
- **真机/模拟器实测**：已在 Android 模拟器上完整实测叩敲连击、定数念珠、呼吸心流、皮肤切换、每日灵签、日课领取、祈愿回向与深浅色主题切换，`logcat` 无崩溃与异常日志。

---

## 📄 License

本项目基于 [MIT License](LICENSE) 开源，欢迎 Star、Fork 与交流禅意玩法创意！
