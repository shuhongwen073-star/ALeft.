# ALeft 项目 — 手机端环境检查报告

检查时间：2026-12-13（Asia/Shanghai）

## 一、12 项检查结果

| # | 检查项 | 结果 | 详情 |
|---|--------|------|------|
| 1 | OS / 架构 | ✅ | Ubuntu 24.04.5 LTS (proot)，内核 6.1.157-android14，aarch64 |
| 2 | 工作目录 | ✅ | /root/workspace，root 用户，空目录 |
| 3 | 读写权限 | ✅ | /tmp、workspace 可写；/etc 可读；/sdcard 可访问 |
| 4 | Shell | ✅ | GNU bash 5.2.21 (aarch64) |
| 5 | Git | ✅ | 2.43.0 |
| 6 | Java/JDK | ❌ | 无 java/javac，无 /usr/lib/jvm，JAVA_HOME 未设置 |
| 7 | Gradle | ❌ | 无 gradle，无 ~/.gradle |
| 8 | Android SDK | ❌ | 无 ANDROID_HOME/ANDROID_SDK_ROOT/sdkmanager/adb |
| 9 | Build Tools | ❌ | 不存在 |
| 10 | 网络 | ✅ | google / services.gradle.org / repo1.maven.org / registry.npmmirror.com 均 200 |
| 11 | GitHub | ✅ | git ls-remote 成功 |
| 12 | 自动化脚本 | ✅ | bash/sh/python3 3.12.15/node 24.22.1/npm 11.19.1/pnpm；无 make/gcc |

## 二、资源余量

- 磁盘：可用 51G（总量 221G，已用 78%）
- 内存：总量 11G，可用 ~2.6G，swap 可用 5.9G

## 三、结论

**当前环境不能直接编译 Android APK。**

原因：
1. JDK、Gradle、Android SDK、Build Tools 全部缺失。
2. 本机为 aarch64，而 Android 官方 SDK build-tools（aapt2 等）在 Linux 上仅发布 x86_64 版本，
   无 aarch64 版；即便补齐工具也需 qemu 模拟，慢且易崩。
3. 可用内存仅 ~2.6G，本地 Gradle 打包易 OOM。

**方案：采用 GitHub Actions 云端构建。**

## 四、GitHub Actions 方案要点

- 源码托管 GitHub，push / workflow_dispatch 触发。
- runner: ubuntu-latest（x86_64）。
- 步骤：checkout → setup-java(Temurin 17) → setup-android → gradlew assembleDebug → upload-artifact。
- release 签名用 GitHub Secrets 存 keystore。
