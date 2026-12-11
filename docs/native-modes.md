# Aicy 13.2.0 与 13.2.1 原生模式适配

自定义 API 注册为官方模式中心的独立 provider / channel。原有条目保持原对象、原顺序与原接口。`AicyRelease` 按版本名和版本码选择两版的注册、会话、历史和 HTTP 成员。

## 选择与会话归属

- 模式 provider ID：`io.github.mqmqgo.aicybridge.custom_api`，channel ID：`openai`，显示名“自定义 API”。
- 在模式注册表构造完成后复制 provider Map 并追加自己的绑定。注册表在 13.2.0 中是 `common.workmode.S`，在 13.2.1 中是 `common.workmode.T`。随后在 `phone.workmode.h` 构造完成时复制列表并追加条目。
- v0.5.1 在 Aicy 的模式初始化回调中为模块的 provider ID 返回本地就绪结果。Aicy 本来会在选择和绑定时按 ID 查找官方账号恢复组件，找不到新增 provider 的组件时会在连接后端前报错。随后仍由原生流程检查模块渠道状态、绑定后端并保存选择。其他 provider 调用原来的账号恢复逻辑。
- 未配置或关闭渠道时，选择新增条目仅打开模块设置，不持久化新选择；原有选项的选择流程原样继续。
- 自定义后端复用原生 `backend.L0`，复制 MAIN / FLOATING 会话配置，使用独立文件子目录及自己的 descriptor。
- v0.5.3 将自定义渠道的 `supportsStopAfterSend` 设为 `false`。`LocalConversationBackend.send` 会启动本地会话生成，但不调用 `onTurnAccepted`。此前标为支持时，`ChatViewModel.sendBackendMessage` 会在发送返回后要求该回调，抛出 `Required value was null.`。
- 13.2.1 的 `WorkModeChannel` 构造器去掉了停止能力参数。v0.5.4 在模式中心判定停止能力时，仅对已选中的自定义本地渠道返回 `false`，沿用本地会话处理生成和取消。
- 保留本地后端配置的原生 `channel`，供 Aicy 的 `AgentChannel` 校验及上下文组装使用。会话配置在 13.2.0 中是 `session.G`，在 13.2.1 中是 `session.H`。metadata 的 `aicy_bridge_mode` 标记随会话保存，供模型路由与历史过滤使用。
- 旧版本留下的带标记会话若保存了 `aicy_openai_bridge` 渠道，会在恢复时根据会话类型使用 `phone_chat` 或 `floating`。修正发生在传给恢复流程的副本中。
- 路由由会话配置决定，不读取全局当前菜单值。切换模式不会把已创建的原生会话客户端改到另一服务商。
- 本地会话的列表和详情按持久化标记区分默认与自定义模式，沿用 Aicy 原有的可读性检查和分页行为。其他服务商继续使用各自的历史。

## 原生 Agent 与模型连接

从原生本地后端模板复制配置、标题生成器及 descriptor，保留原生工具执行、权限确认、流式输出、图片处理和会话存储。临时构造参数满足原生后端的 `local` 不变量，随后只替换副本的 descriptor，不修改默认后端。

只有持有上述会话标记的同步 Agent 工厂调用建立线程范围。该范围内给 AgentLoop、会话内模型消费者创建自己的路由绑定；标题模型也复制。共享的原路由、Profile 列表和默认后端保持原值。

每个自有路由复制原模型元数据、预算、模态与媒体限额。自定义模型名仅写入实际 OpenAI 请求配置和标准化请求体，避免把未知模型 ID 用于原生媒体限额表。清除魅族网关专用顶层参数，保留标准消息、图片与工具字段。原生模型档位选择能力从新增后端中移除，用户在模块选择服务商模型。

每个自有路由使用新的原生 Ktor / OkHttp 客户端和流式工厂，不继承官方账号插件、Cookie 或遥测回调，两层关闭重定向。日志拦截器仅装入这些客户端。已有自定义会话在渠道关闭后会在实际创建请求 delegate 时拒绝调用；启动期间仍可读取原生元数据，不回落到官方客户端。

工具、云端搜索、远程 MCP 等共享服务仍沿用 Aicy 自身逻辑；本版没有把这些服务改为本地实现，也不修改会员、积分或工具授权状态。

## Kotlin 与 API102 边界

宿主 Kotlin 类型由宿主 ClassLoader 解析。两个模块自有回调分别继承宿主 `FunctionReferenceImpl` 与 `SuspendLambda`，满足原生构造器中的具体类型转换；不打包厂商或宿主 Kotlin 实现。连接初始化在单独工作线程执行，经过宿主 coroutine 的 intercepted continuation 恢复一次。

API102 模型路径采用异常透传，让原生错误处理看到适配错误，避免意外恢复原请求。日志写入失败不能改变响应、取消或原异常。跨 ClassLoader 的回调转换、参数/返回值身份及检查异常身份有独立 JVM 回归，但不是 ART 真机运行结果。

## 安装身份与配置迁移

当前 Release 的安装包采用原包名 `io.github.aicybridge`，沿用 v0.5.3 的签名。**与 v0.4.x 相比，签名已变更，无法覆盖更新。** 首次发布的 v0.5.0 预览包采用独立包名 `io.github.mqmqgo.aicybridge.preview`。

首次加载时，只有预览配置从未保存过，才尝试导入旧发布模块的已启用渠道。来源仅允许 `io.github.aicybridge` 或 `io.github.mqmqgo.aicybridge`，并校验当前单一签名 SHA-256 为 `85e5d46dea60f76910f4b62c94333355f4aaccf84904d7659bf67a62284dc7cf`。配置经已获准读取旧 Provider 的 Aicy UID 转交；新 Provider 再次验证调用方及来源证书，并用新 UID 的 Keystore 加密。禁用、不可读或已有新记录均不会被自动覆盖；旧日志不迁移。

## 设备复测要点

Flyme / API102 设备复测包含模式选择、流式对话、工具确认、模式切换、会话恢复及关闭配置后的行为。日志中的 HTTP 2xx 表示已收到成功响应头。
