> 此文件保留 v0.4.2 / Aicy 13.1.1 的官方分发申请资料，尚未完成收录。当前 v0.5.0 是独立签名、独立包名的 Aicy 13.2.0 预览版，安装与数据迁移请看 [当前说明](https://github.com/MQMQgo/MQMQgo-Aicy-OpenAl-Bridge/blob/main/README.md)，不要将旧申请包当作本次预览更新。

**Module name:** Aicy OpenAl Bridge

**Application ID:** `io.github.mqmqgo.aicybridge`

**Maintainer:** MQMQgo

**Description:** Connect Meizu Aicy 13.1.1 to a user-configured OpenAI-compatible Chat Completions API. Includes provider model discovery, local configuration, and request metadata logs. Requires modern libxposed API102 and Android API26+; scope: `com.meizu.voiceassistant`.

**Development disclosure / 开发方式声明:** 本项目是 AI 辅助氛围编程（Vibe Coding）的产物。代码、界面、测试和文档主要由 AI 根据维护者需求辅助生成、修改，维护者负责使用反馈与发布决策。This project is a product of AI-assisted vibe coding.

**Source:** https://github.com/MQMQgo/MQMQgo-Aicy-OpenAl-Bridge

**Distribution files:** https://github.com/MQMQgo/MQMQgo-Aicy-OpenAl-Bridge/tree/main/distribution/lsposed

**Signed APK:** https://github.com/MQMQgo/MQMQgo-Aicy-OpenAl-Bridge/blob/v0.4.2/dist/aicy-openai-bridge-v0.4.2-lsposed-api102.apk?raw=true

**Release status:** v0.4.2 (versionCode 9), compatibility candidate / prerelease. Local builds, tests and packaging/signature checks are recorded in `VALIDATION.md`; full real-device Flyme/API102 validation is still pending. The latest startup-crash fix has not yet been confirmed on the reporting device.

**Package identity:** This distribution uses the maintainer-owned `io.github.mqmqgo` namespace. Earlier APKs used `io.github.aicybridge`; the two packages keep separate configuration and must not be enabled together.

After the distribution repository is available, it will receive README, SUMMARY and a Release tagged `9-0.4.2` with an APK asset. Source code remains in the source repository.
