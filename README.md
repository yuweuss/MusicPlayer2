# 🎵 MusicPlayer2 · Android 音乐与 MV 播放器

<p align="left">
  <img src="https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white" alt="Android">
  <img src="https://img.shields.io/badge/API-21%2B%20(Compile%2035)-007396" alt="API 21+">
  <img src="https://img.shields.io/badge/Language-Java%208-ED8B00?logo=openjdk&logoColor=white" alt="Java 8">
  <img src="https://img.shields.io/badge/Media3-ExoPlayer%201.8.0-4285F4" alt="Media3 ExoPlayer">
  <img src="https://img.shields.io/badge/License-MIT-green.svg" alt="MIT License">
</p>

一款基于 **Android原生 Java**、后台 `Service` 绑定通信与 **AndroidX Media3 (ExoPlayer)** 开发的轻量级本地音乐与 MV 视频播放器应用。支持歌曲列表与 MV 视频双栏平滑切换、黑胶封面旋转动效、拖拽式实时进度条以及 Android 通知栏后台播控。

---

## ✨ 功能亮点

- **📑 音乐 / MV 双栏导航**：主界面采用 `FragmentManager` + 淡入淡出过渡动画，在「歌曲列表」与「MV 视频列表」之间丝滑切换。
- **💿 黑胶封面旋转动效**：播放详情页通过 `ObjectAnimator` 实现专辑封面 360° 匀速旋转，随播放/暂停状态自动同步启停。
- **🎚️ 后台 Service 与实时进度同步**：
  - 通过 `bindService` + `Binder` (`MusicService.MusicControl`) 解耦 UI 与音频播放生命周期；
  - `Timer` + `WeakReference<Handler>` 每 500ms 刷新 `SeekBar` 进度与时间戳，支持手指拖动精准跳转（`seekTo`）与播完自动切歌。
- **🔔 前台通知栏播控**：适配 Android 8.0+ `NotificationChannel` 前台服务通知，锁屏或切出应用后仍可在系统通知栏直接点击「上一首 / 播放暂停 / 下一首」。
- **🎬 Media3 ExoPlayer 沉浸式 MV 播放**：MV 播放页采用 `androidx.media3:media3-exoplayer` 与全屏沉浸式状态栏（`IMMERSIVE_STICKY`），提供流畅的视频播放体验。

---

## 🛠️ 技术栈

| 模块 | 技术选型 |
| :--- | :--- |
| 开发语言 | Java 8 |
| SDK 版本 | `minSdk 21` (Android 5.0) / `targetSdk 35` / `compileSdk 35` |
| UI 组件 | AndroidX `AppCompat`, `ConstraintLayout`, `RecyclerView`, `CardView`, Material Design |
| 音频核心 | Android `MediaPlayer` + Bound Foreground `Service` + `NotificationCompat` |
| 视频核心 | AndroidX Media3 `ExoPlayer` (`1.8.0`) + `PlayerView` |
| 图片加载 | Glide (`4.15.1`) |

---

## 📂 项目目录结构

```text
MusicPlayer2/
├── app/
│   ├── build.gradle                     # 模块构建配置与依赖声明
│   └── src/main/
│       ├── AndroidManifest.xml          # 组件注册、前台服务与通知权限声明
│       ├── java/com/example/msnbcghjs/musicplay/
│       │   ├── MainActivity.java        # 主界面（音乐 / MV 双 Fragment 切换容器）
│       │   ├── frag1.java               # 歌曲列表页 Fragment
│       │   ├── frag2.java               # MV 视频列表页 Fragment
│       │   ├── Music_Activity.java      # 音乐播放详情页（封面旋转动画、SeekBar、切歌控制）
│       │   ├── MusicService.java        # 后台音频播放服务与前台通知栏控制器
│       │   ├── MusicServiceSingleton.java
│       │   ├── NotificationActionReceiver.java  # 通知栏播控广播接收器
│       │   ├── video_Activity.java      # 基于 Media3 ExoPlayer 的全屏沉浸式 MV 播放页
│       │   ├── SongFragment.java        # RecyclerView 卡片式曲目列表示例
│       │   ├── SongAdapter.java         # RecyclerView 歌曲卡片适配器
│       │   └── MVFragment.java
│       └── res/
│           ├── drawable/                # 专辑封面、MV 缩略图与现代表单播控图标
│           ├── layout/                  # 主界面、播放器、列表项等 XML 布局文件
│           ├── raw/                     # 内置示例音频 (music0~9.mp3) 与 MV (video0~1.mp4)
│           └── values/                  # 颜色、字符串与主题样式配置
├── build.gradle                         # 根项目 Gradle 配置
├── settings.gradle
├── LICENSE                              # MIT 开源许可证
└── README.md
```

---

## 🚀 构建与运行

### 环境要求
- **Android Studio** Ladybug / Koala 或更新版本
- **JDK** 17（Android Gradle Plugin 运行环境，项目源码兼容 Java 8）
- **Android SDK** API Level 35

### 运行步骤
1. 克隆本仓库到本地：
   ```bash
   git clone https://github.com/yuweuss/MusicPlayer2.git
   ```
2. 打开 **Android Studio**，选择 **Open** 并导入 `MusicPlayer2` 根目录（Android Studio 会自动在本地生成 `local.properties` 并关联你的 Android SDK 路径）。
3. 等待 Gradle Sync 同步完成。
4. 连接 Android 真机（开启 USB 调试）或启动 Android Emulator（API 21+），点击顶部 **Run (`Shift + F10`)** 即可安装体验。

> **注意**：在 Android 13 (API 33) 及以上设备首次运行时，建议授予应用「通知权限」，以便在下拉通知栏中正常显示音乐播控卡片。

---

## 📄 开源协议

本项目基于 [MIT License](./LICENSE) 开源，Copyright (c) 2026 Mr.Rong。
