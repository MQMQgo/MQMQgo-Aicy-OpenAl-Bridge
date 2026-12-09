# 安装包下载

**本项目是 AI 辅助氛围编程（Vibe Coding）的产物。** v0.5.0 预览适配 Aicy **13.2.0（13002000）**，尚未在真实 Flyme / API102 手机上运行验证。

[下载 v0.5.0 预览 APK](https://github.com/MQMQgo/MQMQgo-Aicy-OpenAl-Bridge/releases/download/v0.5.0-preview.1/aicy-openai-bridge-v0.5.0-preview-api102.apk) · [仓库备用下载](aicy-openai-bridge-v0.5.0-preview-api102.apk?raw=true) · [GitHub Releases](https://github.com/MQMQgo/MQMQgo-Aicy-OpenAl-Bridge/releases/tag/v0.5.0-preview.1)

在 Aicy 官方“选择模式”中新增“自定义 API”，保留原有选项及其原接口。保存渠道后，需要在 Aicy 中手动选择该模式。保留模型列表、Miuix 玻璃底栏、加密配置和独立日志页；日志仅观察自定义模式的客户端。

签名 APK 和 SHA256SUMS.txt 已作为 Release 附件发布。已从附件下载入口重新下载，SHA-256 与本地签名产物一致；仓库 dist 目录同时提供备用下载。

## 安装与旧版共存

本次重建环境缺少原发布私钥，预览使用**独立签名和包名** `io.github.mqmqgo.aicybridge.preview`，显示“Aicy OpenAI Bridge 预览”。它可并行安装，不能覆盖 v0.4.x。**保留旧模块及数据；在 LSPosed 中关闭旧模块，只启用预览模块并选择 Aicy 作用域。** 首次启用按框架提示重启。

打开一次预览模块，保存并启用渠道后，强行停止并重开 Aicy，再从模式菜单选择“自定义 API”。后续配置修改也需重开 Aicy。首次空配置加载会尝试迁移已安装、旧发布签名校验通过的旧模块启用渠道，新配置不会被覆盖；旧日志仍在旧应用。完整条件见 [使用说明](../README.md) 与 [模式适配](../docs/native-modes.md)。

## 校验

- 文件：`aicy-openai-bridge-v0.5.0-preview-api102.apk`
- 大小：7,505,456 字节
- SHA-256：`4b7567088fac3c4e25e25e90dd7d4a89358e286091788acee06882154d639f1c`
- 预览证书 SHA-256：`9e8c735ea28a6df7fa325c3b68ea8aebb77511d3da7cde707d32bf0d61b67c4f`
- 版本 0.5.0（10），minSdk26 / targetSdk35 / compileSdk37，现代 libxposed API102。
- 81 项 Gradle 测试与 2 项独立 JVM 回归通过；lint 0 错误、2 警告。52 类原 APK ABI、3 个自有桥接 DEX（共 4 类）、安装身份与 Provider 地址、v2/v3 签名、16 KiB 对齐检查通过。

源码标签 `v0.5.0-preview.1`。完整记录见 [VALIDATION.md](../VALIDATION.md)、[机器可读核对记录](artifact-verification.json)、[全部校验值](SHA256SUMS.txt)。发布私钥及密码不存入公开仓库或 Release。

## 历史版本

Aicy **13.1.1** 请使用 [v0.4.2 原包名版](aicy-openai-bridge-v0.4.2-api102.apk?raw=true) 或 [v0.4.2 官方申请包名版](aicy-openai-bridge-v0.4.2-lsposed-api102.apk?raw=true)。两者适配历史全局接管路径，不是新版独立模式。历史签名核对见 [v0.4.2 记录](artifact-verification-v0.4.2.json)。官方仓库收录尚未完成。
