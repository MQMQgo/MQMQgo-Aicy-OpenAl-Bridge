# 安装包下载

**本项目是 AI 辅助氛围编程（Vibe Coding）的产物。** v0.5.3 预览适配 Aicy **13.2.0（13002000）**，实际对话仍待 Flyme 真机复测。

[下载 v0.5.3 APK（原包名）](https://github.com/MQMQgo/MQMQgo-Aicy-OpenAl-Bridge/releases/download/v0.5.3/aicy-openai-bridge-v0.5.3-api102.apk) · [仓库备用下载](aicy-openai-bridge-v0.5.3-api102.apk?raw=true) · [Release 说明](https://github.com/MQMQgo/MQMQgo-Aicy-OpenAl-Bridge/releases/tag/v0.5.3)

修正自定义模式发送后的空值异常与流式读取超时配置。连接测试验证 OpenAI 兼容的流式回复。原有模式继续使用各自的接口。模块支持保存渠道、获取模型、Miuix 玻璃底栏和独立调用日志。

APK 使用原包名 `io.github.aicybridge`，可覆盖安装 v0.5.2、v0.5.1 和 v0.5.0 原包名版。v0.4.x 的签名不同，无法覆盖更新。

在 LSPosed 中为 Aicy 启用模块，保存并启用渠道后强行停止并重开 Aicy，再从模式菜单选择“自定义 API”。完整步骤见 [使用说明](../README.md)。

## 校验

- 文件 `aicy-openai-bridge-v0.5.3-api102.apk`，7,521,840 字节。
- SHA-256 `4564eddbd5ccc68b51b659b3cd5ae67ae02310994a6bed0e51d1d78235ca27eb`。
- 证书 SHA-256 `9e8c735ea28a6df7fa325c3b68ea8aebb77511d3da7cde707d32bf0d61b67c4f`。
- 版本 0.5.3（13），minSdk26 / targetSdk35 / compileSdk37，现代 libxposed API102。
- 原包名构建的 86 项 Gradle 测试、API102 打包、Provider 地址、v2/v3 签名和 16 KiB 对齐检查通过。

[验证记录](../VALIDATION.md) · [机器可读校验](artifact-verification.json) · [全部校验值](SHA256SUMS.txt)

## 历史版本

Aicy 13.2.0 的首次安装包见 [v0.5.0 Release](https://github.com/MQMQgo/MQMQgo-Aicy-OpenAl-Bridge/releases/tag/v0.5.0-preview.1)。

Aicy **13.1.1** 请使用 [v0.4.2 原包名版](aicy-openai-bridge-v0.4.2-api102.apk?raw=true) 或 [v0.4.2 官方申请包名版](aicy-openai-bridge-v0.4.2-lsposed-api102.apk?raw=true)。两者适配历史全局接管路径，不是新版独立模式。历史签名核对见 [v0.4.2 记录](artifact-verification-v0.4.2.json)。官方仓库收录尚未完成。
