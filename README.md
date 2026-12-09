# Aicy OpenAl Bridge

为 **Aicy 助手 13.2.0** 的官方“选择模式”菜单新增 **自定义 API**，使用自己的 OpenAI 兼容 Chat Completions 服务。保留默认、WorkBuddy、千问办公、百度搭子等原有选项；原有选项继续使用各自的接口。采用现代 **libxposed API 102**。

> **本项目是 AI 辅助氛围编程（Vibe Coding）的产物。** 代码、界面、测试和文档主要由 AI 根据维护者需求辅助生成、修改。v0.5.0 是适配候选，已完成的本地检查见 [VALIDATION.md](VALIDATION.md)，尚未在真实 Flyme / API102 手机上运行验证。

## v0.5.0 预览版

本版从全局替换改为独立模式。保存渠道只让“自定义 API”可用，**不会自动切换 Aicy 的当前模式**。选择原有模式后继续使用原服务；已有会话按自己的会话配置路由，不会随菜单切换被重定向。

当前重建环境缺少 v0.4.x 的原发布私钥，因此本次提供独立包名 `io.github.mqmqgo.aicybridge.preview`、独立签名的可安装预览包。它可与旧模块并存，**不能覆盖旧包，也不应卸载旧包来安装**。后续预览更新需保持本次预览签名。旧版 Aicy 13.1.1 请使用历史 v0.4.x。

下载入口：[安装包与校验值](dist/README.md)、[Releases](https://github.com/MQMQgo/MQMQgo-Aicy-OpenAl-Bridge/releases)。仓库改名和 LSPosed 官方收录尚未完成，详情见 [分发记录](docs/lsposed-distribution.md)。

## 安装与使用

1. 安装 v0.5.0 **预览 APK**，先打开一次“Aicy OpenAI Bridge 预览”。
2. 在支持现代 **API 102** 的 LSPosed / 兼容框架中关闭旧模块，只启用预览模块，作用域选择 `com.meizu.voiceassistant`。首次启用按框架提示重启。
3. 在预览模块填写 HTTPS API 前缀、API Key、模型 ID，点击“保存并启用”。例如 `https://api.openai.com/v1`；也支持完整的 `/chat/completions` 地址。模型可手填或点“获取模型”读取 `/models`。
4. 强行停止并重新打开 Aicy。在侧栏顶部模式菜单中选择新增的 **自定义 API**；选回任何原有选项即可继续使用该选项的原接口。
5. 修改或关闭模块渠道后，同样强行停止并重开 Aicy。未配置时点击新增模式会打开模块设置，并保留原模式；关闭后恢复的自定义会话会拒绝调用，不回落到官方模型。

**旧渠道迁移：** 如果预览模块尚无保存记录，首次重开 Aicy 时会尝试读取已安装旧模块中启用的渠道。来源须是原包名或官方申请包名且符合旧发布证书校验，经受信任的 Aicy 进程转交后，用预览模块自己的 Keystore 重新加密。已经保存、关闭或密钥暂不可读的新配置都不会被迁移覆盖。旧配置和旧日志保留在原应用，日志不复制。未迁移成功可直接在预览模块填写渠道；迁移仍需手机验证。

无需让模块设置界面常驻后台。实际模型请求由 Aicy 进程执行；配置和日志通过受限 Provider 读写。

## 模型、Agent 与日志

本版复用 Aicy 的原生本地 Agent 后端、消息/图片/工具序列化、流式输出、权限与动作确认。在该模式的会话运行时创建独立模型路由和 HTTP 客户端；原生模型资料、预算、模态及媒体限额保留，仅实际出站 API 使用用户保存的端点、密钥和模型。架构和隔离范围见 [原生模式适配](docs/native-modes.md)。

Agent 需要服务商模型支持 `tools` / `tool_calls`；读屏等图片任务还需要视觉能力。连接测试只验证一次文字请求。联网搜索、远程 MCP、云端工具、跨设备服务仍受原服务的网络、账号与授权限制。

主页保留渠道、模型获取、连接测试和状态；独立日志页使用 Miuix 界面与悬浮玻璃胶囊导航。支持成功/失败筛选、计数、复制、清空与记录开关。默认保留最近 200 条，不记录 Key、完整 URL、对话、工具参数或响应正文。

Aicy 请求日志只观察自定义模式自己的 HTTP 客户端。HTTP 2xx 表示收到成功响应头，不等于后续流式输出或整个 Agent 任务完成；原有模式的请求不纳入模块日志。详情见 [调用日志](docs/call-logs.md)、[模型列表](docs/model-catalogue.md)、[玻璃底栏](docs/glass-navigation.md)。

## 配置与隐私

API Key 在模块 UID 下由 Android Keystore 加密，禁用系统备份。关闭渠道保留已保存数据；编辑时 Key 留空保留原 Key，更换主机需重新明确填写。保存成功后才显示“已保存”，重开设置重新读取本机记录。

Provider 校验调用 UID、包名及 Aicy 发布签名；迁移还校验旧模块签名。启用并选择自定义模式后，Aicy 进程会接触 Key，并将对话及任务所需内容发给你指定的服务商。独立传输不继承 Flyme 的账号插件或共享 Cookie，Ktor / OkHttp 均禁用自动重定向。

## 支持范围与验证

| 项目 | 当前值 |
| --- | --- |
| Aicy 包名 | `com.meizu.voiceassistant` |
| Aicy 版本 | `13.2.0` / `13002000` |
| 原 APK SHA-256 | `07717cd71e6a2ff9cdba8be4557efb00851094f33b9a0d4bac824addd335c750` |
| Aicy 证书 SHA-256 | `94153299d67ab1b37a39ed5fe17e893df87084fb129077be51863bcbd9132336` |
| 框架 API | 最低 102，目标 102 |
| Android 最低版本 | API 26 |

入口限制为上述 Aicy 版本；其他版本不安装适配 Hook。静态 ABI 核对、协议/存储/界面测试、APK 构建和签名检查不能替代真实手机上的菜单、会话恢复、框架加载与网络验证。本版不宣称已经确认修复此前所有闪退。

## 构建

使用 JDK 21、Gradle Wrapper 9.7.1、AGP 9.5.1、Android SDK 37 与 Build Tools 37.0.0。Kotlin / Compose 编译插件 2.4.21，Miuix 0.9.4，应用源码目标 JVM 17。

```sh
sdkmanager 'platforms;android-37.0' 'build-tools;37.0.0'
./gradlew -PmoduleApplicationId=io.github.mqmqgo.aicybridge.preview :core:test :app:testDebugUnitTest :app:assembleDebug :app:assembleRelease :app:lintDebug
python3 tools/test_log_bridge_generator.py
python3 tools/test_mode_bridge_generator.py
python3 tools/verify_module_apk.py app/build/outputs/apk/debug/app-debug.apk --application-id io.github.mqmqgo.aicybridge.preview
```

Windows 使用 `gradlew.bat`。`assembleDebug` 使用开发签名；`assembleRelease` 输出未签名 APK，需用自己的长期私钥签名。CI 不含发布私钥。保留原始 APK 的开发者可运行 `python3 tools/verify_mode_target.py 'AI 助手_13.2.0.apk'` 核对当前反射映射。

源码不包含原始 Aicy APK、厂商反编译实现、真实 API Key 或发布私钥。动态桥接 DEX 仅包含模块自有的日志拦截器与 Kotlin 回调适配类；框架 API 通过 `compileOnly` 使用。[Hook 映射](docs/hooks.md) 同时保留历史适配说明。
