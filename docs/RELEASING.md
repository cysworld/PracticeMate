# 正式发布

PracticeMate 的正式 APK 和 AAB 必须始终使用同一套长期签名密钥。密钥文件、口令和 GitHub Actions Secrets 都不能提交到仓库，也不能在 Issue、日志或聊天中公开。

## GitHub 配置

发布工作流需要以下 Actions Secrets：

- `PRACTICEMATE_KEYSTORE_BASE64`：JKS 密钥库的 Base64 内容
- `PRACTICEMATE_KEYSTORE_PASSWORD`：密钥库口令
- `PRACTICEMATE_KEY_ALIAS`：签名密钥别名
- `PRACTICEMATE_KEY_PASSWORD`：签名密钥口令

还需要以下 Actions Variable：

- `PRACTICEMATE_CERT_SHA256`：正式签名证书的 SHA-256 指纹

证书指纹不是秘密。工作流会在上传前验证 APK 的实际证书指纹，防止错误密钥生成的安装包进入 Release。

## 发布步骤

1. 修改 `app/build.gradle.kts` 中的 `versionCode` 和 `versionName`。
2. 提交代码并推送 `main`。
3. 创建与版本号一致的 Tag，例如版本 `0.3.0` 使用 `v0.3.0`。
4. 推送 Tag。`.github/workflows/release.yml` 会自动执行测试、Lint、正式签名构建和证书校验。
5. 工作流会创建或更新同名 GitHub Release，并上传 APK、AAB 和 `SHA256SUMS.txt`。

工作流也支持手动运行。手动运行时输入已经存在的 Tag，可用于网络失败后的重新构建或重新上传。

## 本地正式构建

在运行 Gradle 前设置以下环境变量：

```powershell
$env:PRACTICEMATE_KEYSTORE_PATH = "C:\private\practicemate-release.jks"
$env:PRACTICEMATE_KEYSTORE_PASSWORD = "<密钥库口令>"
$env:PRACTICEMATE_KEY_ALIAS = "<密钥别名>"
$env:PRACTICEMATE_KEY_PASSWORD = "<密钥口令>"
.\gradlew.bat test lintRelease assembleRelease bundleRelease
```

如果 Release 任务没有完整的签名环境变量，Gradle 会主动终止，不会生成可被误发的 unsigned Release 包。

## 密钥备份

签名密钥决定后续版本能否覆盖升级。不要重新生成另一把同名密钥，也不要只依赖 GitHub Secrets，因为已写入的 Secret 无法从 GitHub 读取出来。至少保留两份加密备份，并确认口令已保存到可靠的密码管理器中。
