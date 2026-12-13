# DeepTutor Android 客户端

一个只做承载的 Android 壳：启动后全屏加载你自己部署的 DeepTutor Web 端，不内置任何 DeepTutor 运行时。

设计与实施细节见：

- [设计文档](../docs-for-dev/ANDROID_WEBVIEW_CLIENT.md)
- [实施计划](../docs-for-dev/ANDROID_WEBVIEW_CLIENT_PLAN.md)

## 本地构建

前置：JDK 21、Android SDK（`platforms;android-35`、`build-tools;35.0.0`）、Gradle 8.9。

```bash
cd apps/android
gradle wrapper --gradle-version 8.9   # 仅首次
./gradlew :app:assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Windows 下可用 `gradlew.bat`。首次运行需要在 App 内输入服务器地址（例如 `https://your-domain:4433`）。

## 版本号

Android 客户端使用**独立版本号**，与 DeepTutor 版本解耦，唯一来源是 [`version.properties`](version.properties)：

- `versionName`：语义化版本（如 `1.0.0`），只有客户端自身有变化时才递增；主版本号变化表示不再兼容旧版 DeepTutor Web。
- `versionCode`：整数，必须单调递增。当前从 `100000` 起，避免与历史跟随 DeepTutor 的 `107xx` 冲突（否则无法覆盖安装）。

发版时同时修改这两项，Gradle 会读取并写入 `BuildConfig.VERSION_NAME` / `VERSION_CODE`。

## 兼容策略

- 默认保持对旧版 DeepTutor Web 的兼容：客户端升级不要求服务端同步升级。
- 只有当某项功能必须在新旧行为之间二选一时，才允许放弃对旧版的支持。
- 其余情况仅在 EOL（跨多个大版本）后停止兼容旧版 DeepTutor Web。
- 放弃兼容时，必须在对应 Release Notes 中注明最低支持的 DeepTutor Web 版本。

## 发布

`.github/workflows/android-release.yml` 由 `android-v*` tag 触发，不再跟随 DeepTutor 的 GitHub Release：

```bash
# 修改 version.properties 后提交，再打 tag
git tag android-v1.0.0
git push origin android-v1.0.0
```

workflow 会校验 tag 与 `version.properties` 一致，构建 APK 并创建/更新同名 Release。PR、`dev` 分支改动和手动触发只构建 artifact，不发布。

- 产物名：`DeepTutor-Android-v<version>.apk`
- 未配置签名 Secrets 时降级为 `DeepTutor-Android-v<version>-debug.apk`，并在日志中打印警告。

### 生成本地签名密钥

```bash
keytool -genkeypair -v -keystore release.keystore -alias deeptutor \
  -keyalg RSA -keysize 2048 -validity 10000 \
  -storetype PKCS12
```

### 配置仓库 Secrets

| Secret | 内容 |
| --- | --- |
| `ANDROID_KEYSTORE_BASE64` | `base64 -w0 release.keystore` 的输出 |
| `ANDROID_KEYSTORE_PASSWORD` | keystore 密码 |
| `ANDROID_KEY_ALIAS` | `deeptutor` |
| `ANDROID_KEY_PASSWORD` | key 密码 |

可选仓库变量 `DEEPTUTOR_ANDROID_DEFAULT_URL`：注入为首次启动的默认服务器地址；不配置时输入框为空。

私钥与密码不得提交到仓库。
