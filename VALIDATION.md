# v0.5.4 预览验证记录

日期 2026-12-11。新增 Aicy 13.2.1（13002001）。模块按版本名和版本码选择 13.2.0 或 13.2.1 的适配。

- 核对两个原始 APK 各 58 个反射相关类。新版的模式注册表为 `workmode.T`，本地会话配置为 `session.H`，历史列表、加载和可读检查分别使用 `L0.K`、`L0.S` 和 `L0.H`。
- 13.2.1 的发送协程仍要求第三方停止流程的发送回执。仅在选中模块自有模式时，改用本地后端支持的流程。会话元数据继续用于路由及历史归属。
- 13.2.1 通过 `io.ktor.client.e.a` 和 `io.ktor.client.c` 构建独立客户端，沿用两层关闭重定向、调用日志和流式读取超时设置。原始 APK 的发布证书与 13.2.0 一致。
- 88 项 Gradle 测试通过，两项桥接 JVM 检查与逐字节重建通过。lint 0 错误、2 警告。
- 验证包名 `io.github.aicybridge`、版本 0.5.4（14）、API102 元数据、Provider 地址、v2/v3 签名、16 KiB 对齐及与 v0.5.3 相同的签名。
- APK 文件 `aicy-openai-bridge-v0.5.4-api102.apk`，SHA-256 `57c143353f690f8587560b0ca9a953aea437b14dd56b67086bcff0dee1ef0d6b`。APK 内源码版本 `4d682dae307d900f13535a9d28528d95f3060371`。

实际模式选择、对话、取消生成及历史恢复仍待 Flyme 真机复测。[安装包校验记录](dist/artifact-verification.json)

---

# v0.5.3 预览验证记录

日期 2026-12-09。Aicy 已能在自定义模式把请求发往所配置的接口，用户反馈发送后出现 `Required value was null.`，随后流式请求超时。

- 核对 Aicy 的 `WorkModeChannel.supportsStopAfterSend`、发送协程和本地后端。启用该能力时，发送返回后 ViewModel 要求 `onTurnAccepted` 回填的回执，而本地会话后端没有调用该回调。自定义渠道按本地后端能力关闭这个标志。
- 核对流式客户端工厂的原生超时配置。旧回调忽略传入的配置，OkHttp 使用默认 10 秒的读写超时。现在连接与写入沿用 Aicy 的设置，有限的流式读取超时至少为 120 秒。设置页连接测试发送一条短请求并检查流式文字结果。
- 86 项 Gradle 测试通过，覆盖 SSE 请求、超时参数传递及无限超时。两项生成桥接类的 JVM 测试和逐字节重建检查通过。lint 0 错误、2 警告。静态核对原 Aicy APK 的 57 个相关类。
- 验证包名 `io.github.aicybridge`、版本 0.5.3（13）、API102 元数据、Provider 地址、v2/v3 签名、16 KiB 对齐及 v0.5.2 的同一签名。
- APK 文件 `aicy-openai-bridge-v0.5.3-api102.apk`，SHA-256 `4564eddbd5ccc68b51b659b3cd5ae67ae02310994a6bed0e51d1d78235ca27eb`。APK 内源码版本 `33855a893510f261f586f284e5ee92b4fdc44beb`。

实际流式对话、取消生成和模式切换仍待 Flyme 真机复测。[安装包校验记录](dist/artifact-verification.json)

---

# v0.5.2 预览验证记录

日期 2026-12-09。v0.5.1 能选中“自定义 API”，发送时却出现 `未知的 AgentChannel: aicy_openai_bridge`。

Aicy 在组装每轮上下文时将会话的 `channel` 转成 `AgentChannel`。旧实现用模块标识占用了该字段。v0.5.2 复制本地后端原有的渠道值，绑定自定义模式时用宿主的 `AgentChannel` 解析器检查该值。`aicy_bridge_mode` 元数据负责选择模型路由和区分默认与自定义记录。会话列表和打开会话时先执行原有可读性检查，再校验会话归属。旧记录在恢复时使用修正了渠道的副本。

- 82 项 Gradle 测试通过，包含原生聊天和悬浮渠道、历史归属及旧记录恢复。lint 0 错误、2 警告。
- 核对原 Aicy APK 的 56 个相关类。已核实 `LocalConversationBackend.L` 和 `T` 在各自的挂起恢复路径上调用记录校验 `I`，以及恢复方法 `AgentSessionManager.A` 从会话记录的元数据取渠道。
- 验证包名 `io.github.aicybridge`、版本 0.5.2（12）、API102 元数据、Provider 地址、v2/v3 签名及 16 KiB 对齐。证书与 v0.5.1 一致。
- APK 文件 `aicy-openai-bridge-v0.5.2-api102.apk`，SHA-256 `ba18ad3bc482784ca58236149639f81a6343668118ac5d16228dc50ecce2c771`。APK 内源码版本 `597d65d6a5a03f2e19c29133e60de60ef13ff052`。

实际发送、会话恢复及切换回默认模式仍待 Flyme 真机复测。[安装包校验记录](dist/artifact-verification.json)

---

# v0.5.1 预览验证记录

日期 2026-12-09。用户反馈 Aicy 13.2.0 在模块中测试 API 成功，但选择“自定义 API”时提示“连接失败，请重试”。

核对原 APK DEX 后确认 `WorkModeViewModel.prepareMode` 和 `WorkModeCenter.bindConversationChannel` 都先调用账号恢复回调。此回调按 provider ID 查找官方账号恢复组件，模块的本地 provider 不在该组件表中。v0.5.1 为模块唯一的 provider ID 返回宿主的 `Unit`，继续原生渠道检查、后端绑定及模式保存。原有 provider 执行原来的回调。

- 81 项 Gradle 测试通过，lint 0 错误、2 警告。
- 核对 Aicy 13.2.0 APK 的 53 个相关类，包含实际调用的 `Function2.invoke` 桥接方法。
- 验证 `io.github.aicybridge` 包名、API102 元数据、运行时 Provider 地址、v2/v3 签名及 16 KiB 对齐。签名与 v0.5.0 原包名 APK 一致，版本号升至 0.5.1（11）。
- APK 文件 `aicy-openai-bridge-v0.5.1-api102.apk`，SHA-256 `1aa34d086aa2cf8a26f506b10c7ed1197cf6cb2afe084945d74f68b2a5b273e9`。APK 内的源码版本为 `a3764b108dd1e5eb184aea3590456f08aec45209`。

待 Flyme 真机复测模式切换和对话。完整校验值见 [分发记录](dist/artifact-verification.json)。

---

# v0.5.0 预览验证记录

日期：2026-12-09。为 Aicy 13.2.0 官方模式中心新增独立“自定义 API”选项，原有模式继续使用原接口。**本项目是 AI 辅助氛围编程（Vibe Coding）的产物。**

## 原包名安装包

同一 v0.5.0 应用源码用原包名 `io.github.aicybridge` 重新构建。81 项 Gradle 测试及最终 APK 的包名、Provider 地址、API102 元数据、v2/v3 签名、16 KiB 对齐检查均通过。APK 内版本控制信息指向 `050f6f3703e10cc16c9b71bb01e7e7fb7212df52`。

`aicy-openai-bridge-v0.5.0-api102.apk`，7,505,456 字节，SHA-256 `a273c87eabfb5c54302397f9f957fd2d5c706223bd65fa671314804f546955a3`。本包沿用 v0.5.0 首次预览的证书。**相对于 v0.4.x，签名已变更，无法覆盖更新。** 详细值见 [校验记录](dist/artifact-verification.json)。

## 首次预览的本地验证

- JDK21 / Gradle9.7.1 / AGP9.5.1 / SDK37 / Build Tools37.0.0 完成预览包的调试与发布构建、81 项 Gradle 测试及 lint；无测试失败、错误或跳过，lint 为 0 Error/Fatal、2 Warning（反射 Application.attach、以运行时鉴权保护的导出 Provider）。
- 81 项包含协议/HTTP 23、应用 58；新增会话标记、原模式历史归属、复制原生会话配置而不污染共享 metadata、空配置迁移、来源签名与已禁用/不可读配置保护。保留成功 HTTP200 经异步队列、Provider 入库的回归、加密配置、重开恢复与界面导航测试。
- 2 项独立 JVM 回归通过：日志回调保留响应与原 IOException 实例；在独立真实 Kotlin ClassLoader 下验证 FunctionReferenceImpl / SuspendLambda 转换、arity、参数及返回值身份、异常身份。它们不是 ART 或 LSPosed 运行验证。
- 针对用户提供的 333,838,727 字节 APK，核对 SHA-256、Aicy 版本/证书以及 52 类反射成员，`tools/verify_mode_target.py` 通过。只做定向分析，没有把厂商源码或 APK 放入仓库。
- 最终签名发布 APK 的 API102 入口、静态作用域、compileOnly、Manifest 包名和 Provider 地址、运行时配置/日志 URI 检查通过。主 DEX 共 14,769 类；3 个嵌入 DEX 仅含模块自有 4 类，没有厂商或宿主 Kotlin 实现。新版日志和模式回调重新生成与提交文件逐字节一致。
- v2/v3 签名及 zipalign `-c -P 16 4` 通过。检查关闭配置时自定义会话只能使用拒绝请求的自有路由，不回落原接口；运行时效果仍需真机验证。

APK 内版本控制信息已核对至源码提交 `642f217a877dac7fcda054fddd39ee89ed7ce8ec`；后续发布提交仅添加安装包与校验文档。

## 首次预览的安装身份与数据

预览 APK：`aicy-openai-bridge-v0.5.0-preview-api102.apk`，7,505,456 字节，SHA-256 `4b7567088fac3c4e25e25e90dd7d4a89358e286091788acee06882154d639f1c`。包名 `io.github.mqmqgo.aicybridge.preview`，版本 0.5.0（10）。预览证书 SHA-256 `9e8c735ea28a6df7fa325c3b68ea8aebb77511d3da7cde707d32bf0d61b67c4f`。

当前重建环境没有旧发布私钥，因此不能产出同签名覆盖包。预览采用独立包名和新签名，保留旧模块数据，只能在 LSPosed 中启用其中一个。私钥备份保存在公开仓库之外，未上传至 GitHub。

空配置迁移只读取已安装、白名单包名且旧发布签名匹配的启用渠道，经受信任的 Aicy UID 转交后重新加密，不覆盖已经保存、禁用或不可读的配置；旧日志不复制。签名拒绝与存储边界有本地回归，手机跨进程迁移及硬件 Keystore 尚未验证。

源码、签名 APK 与标签 `v0.5.0-preview.1` 已推送。APK 与 SHA256SUMS.txt 已通过[仓库发布工作流](https://github.com/MQMQgo/MQMQgo-Aicy-OpenAl-Bridge/actions/runs/48240819609)上传到预览 Release；核实两个附件状态为 uploaded，重新下载 Release APK 后 SHA-256 与本地签名产物一致。仓库 dist 目录保留备用下载。

GitHub Actions 的 SDK 默认依赖已下架 `tools` 包，显式改用 `platform-tools` 后，[远端完整检查](https://github.com/MQMQgo/MQMQgo-Aicy-OpenAl-Bridge/actions/runs/48239846184)通过：协议、应用测试、lint、回调生成、三种安装身份的构建与 Provider / API102 打包核对全部完成。该运行对应 `ad7859d`，应用代码与签名 APK 的源码提交相同。

## 已知验证边界

没有真实 Flyme / API102 运行结果，不能以静态成员存在或单元测试证明菜单、框架加载、会话分页、恢复、工具确认、流式输出和模式隔离均已在设备通过，也不能确认此前闪退全部消除。当前版明确限制 Aicy 13.2.0 / 13002000；13.1.1 使用历史 v0.4.x。

---

# v0.4.2 验证记录

日期：2026-11-15。为 LSPosed 官方模块仓库准备符合维护者账号的分发身份，保留原包名覆盖更新；项目与发布说明增加“AI 辅助氛围编程（Vibe Coding）的产物”声明。

## 验证结果

- 原包名 `io.github.aicybridge` 与官方申请包 `io.github.mqmqgo.aicybridge` 均完成调试/发布构建、应用测试与 lint。协议层沿用同一 core，测试汇总为 69 项，无失败、错误或跳过；两个身份各重新执行应用侧测试，均包含完整 HTTP200 异步日志上报链路。
- 两次 lint 均为 0 Error/Fatal、2 Warning。actionlint 与 Python 校验脚本语法检查通过。
- 对两个最终签名包分别验证 Manifest applicationId、所有 Provider authority、DEX 中的配置/日志 URI 一致且没有混入另一身份的 URI；API102 元数据、作用域、入口、compileOnly、嵌入自有桥接类检查通过，14,734 个主 DEX 类。
- 两个包均通过 v2/v3 签名验证及 zipalign `-c -P 16 4`，同一长期证书。官方包版本 0.4.2（9），minSdk26 / targetSdk35 / compileSdk37。
- 反射映射和桥接字节码没有改动，25 类原始 ABI、桥接生成器 JVM 测试及可重现性沿用 v0.4.1 核对结果。

## 安装包

- `aicy-openai-bridge-v0.4.2-api102.apk`：7,517,943 字节，SHA-256 `e9568984e12887ff968c0e3314702bfb52ac9515819caa83372937ad8449364e`。
- `aicy-openai-bridge-v0.4.2-lsposed-api102.apk`：7,517,943 字节，SHA-256 `f12be9f014d89bc63aa9cdc3750093ebe42f92aec5204b1cef8c471cc704895d`。

新包名不会迁移旧包名的配置、Keystore 或日志，也不会删除旧包数据。旧包覆盖更新保持同一 UID 和签名，可继续读取已保存数据。仅在框架中启用一个版本。

没有在真实 Flyme / API102 环境运行；没有获得本次启动闪退的新堆栈，不能以打包身份调整或本地检查证明闪退已恢复。官方收录要求的建仓、邀请、Description 和带 APK 附件的 Release 与本地验证分别记录在分发说明中。

---

# v0.4.1 验证记录

日期：2026-11-14。针对用户反馈 Aicy 再次启动闪退，制作同签名兼容修复候选。当前尚未收到本次新的异常栈，不能断言与旧媒体限额异常同因，也不把本地测试通过等同于真机已恢复。

## 修改

撤销 v0.4.0 在 Application.attach 期间注册的全局 RealCall 日志 Hook，日志回到模块自建 HTTP 客户端内。恢复只含一个自有类的 1008 字节具体拦截器，直接转发 InvocationHandler，保留原响应及检查异常实例；响应码读取失败仍结束为未知。

进一步收紧 Profile 与 API 模型的边界：即使在 DelegateScope 创建范围内，Profile 的模型标识、ID、客户端种类、预算、模态和限额对象仍保留原值，仅复制路由凭据并维持出站凭据脱敏。真正使用的 OpenAI 配置与请求正文继续写入用户保存的模型。没有伪造媒体限额或吞掉媒体构造异常。

模型列表、搜索选择、玻璃界面、成功筛选/计数、数据库并发初始化修复与原配置格式均保留。

## 本地结果

69 项 Gradle 测试通过，无失败、错误或跳过：协议与 HTTP 23 项、配置 8 项、设置/导航 5 项、DelegateScope 5 项、Profile 路由复制 2 项、日志隐私 4 项、Provider 2 项、存储 6 项、自建连接观察器 6 项、完整上报 4 项、日志界面 2 项、模型选择界面 2 项。

新增 Profile 回归覆盖未知 API 模型无法在原生限额表查到、而客户端创建中途仍能按原生模型查询限额，以及预算/模态/限额引用和原 Profile 不变。HTTP200 从拦截器经异步队列、Provider 到私有数据库的回归仍通过，网络异常身份、取消和未知状态保留。

生成器 JVM 测试 1 项通过；使用官方 D8 再生成的 Java 包装代码与提交文件逐字节一致。原 APK SHA-256 及 25 类 ABI 核对、actionlint 均通过。调试/发布构建与 lint 通过：0 Error/Fatal、4 Warning。

## 安装包与范围

API102 入口、作用域、元数据和 compileOnly 打包核对通过，主 DEX 共 14,734 个应用及依赖类，嵌入 DEX 只含一个模块自有桥接类；当前 APK 没有 v0.4.0 的 NativeRequestLogging 类或全局 RealCall Hook。v2/v3 签名与 zipalign `-c -P 16 4` 通过。

APK：`aicy-openai-bridge-v0.4.1-api102.apk`，7,517,943 字节；SHA-256：`6ee1e25ff959a566e1c0682e838a4578c91159bd7ed9c87f4a4313cb04b8b1c1`。

包名 io.github.aicybridge，版本 0.4.1（8），minSdk 26 / targetSdk 35。证书 SHA-256 保持 `85e5d46dea60f76910f4b62c94333355f4aaccf84904d7659bf67a62284dc7cf`，可覆盖安装保留配置及日志，无需卸载或清除数据。

没有真实 Flyme / API102 运行结果。安装后重新启用模块，强行停止并重开 Aicy，才能复测新代码；如果仍闪退，需要本次异常类型和堆栈确认故障路径。没有重新通读用户旧的大日志压缩包，也未将旧日志冒充本次证据。

---

# v0.4.0 验证记录（历史）

日期：2026-11-13。新增服务商模型列表获取与选择，调整 Aicy 请求日志入口，修复日志数据库并发首次初始化和操作按钮间距。保留原有配置格式、玻璃底栏与启动资料隔离。

## 回归结果

68 项 Gradle 本地测试通过，无失败、错误或跳过。协议与 HTTP 23 项（其中模型列表 7 项），配置 8 项，设置与导航 5 项，delegate 范围隔离 5 项，日志隐私 4 项，Provider 2 项，日志存储 6 项，原生请求观察器 7 项，完整上报链路 4 项，日志界面 2 项，模型选择界面 2 项。

模型列表测试验证 GET、HTTPS 地址生成、Bearer 鉴权、禁止重定向、去重排序、空列表、异常返回、取消和响应大小限制。模型选择界面使用 Miuix 对话框，验证搜索、精确 ID 选择、深色关闭保留原值。连接测试读取实际 HTTP 状态码。所有 HTTP 测试使用替身，未访问用户服务商或使用用户 Key。

原生上报回归实际经过 NativeRequestLogging、异步队列、SettingsProvider 和私有 SQLite，验证 HTTP200 作为 Aicy 成功记录入库，HTTP401 与网络失败保留原含义，模块测试与模型列表保留真实状态，响应码不可读时结束为未知。原生观察器还验证不观察其他目的地址/路径/端口/凭据，不读取无关地址的 Authorization，并保持原响应和异常实例。

首轮完整上报测试复现后台写入与页面读取同时首次打开数据库时的 `table calls already exists`。修复后数据库打开在进程内串行化，建表与清空标记初始化保持幂等，上述 HTTP200 回归通过。既有持久化、清空、保留上限与敏感字段测试仍通过。

## 原 APK 与构建

- 原 APK SHA-256 及 24 个目标类的反射 ABI 核对通过，包含 RealCall 实际执行方法、原请求、取消状态、URL/Authorization 读取入口和响应码字段。
- API102 直接观察 RealCall，移除原动态拦截器及生成器；工作流同步去掉旧生成核对，官方 actionlint 检查通过。
- 调试/发布构建、单元测试和 lint 通过：0 Error/Fatal、4 Warning。警告涉及 Application.attach、targetSdk、测试依赖版本与运行时鉴权的导出 Provider。
- API102 入口、作用域、元数据及 compileOnly 打包检查通过；主 DEX 含 14,735 个应用及依赖类，没有旧动态日志桥接 DEX、厂商实现或接口 Stub。
- 官方 apksigner 的 v2/v3 签名及 zipalign `-c -P 16 4` 检查通过。

APK：`aicy-openai-bridge-v0.4.0-api102.apk`，7,501,559 字节；SHA-256：`dfb40133e6c8a96e7a5ce61a2dd6e539be0ca76e5c4c776466f90d5975afa923`。

包名 io.github.aicybridge，版本 0.4.0（7），minSdk 26 / targetSdk 35。发布证书 SHA-256 保持 `85e5d46dea60f76910f4b62c94333355f4aaccf84904d7659bf67a62284dc7cf`，可保留配置与日志覆盖安装。

## 范围与设备复测

日志成功指 HTTP 2xx 或模块完整测试/列表请求成功，不表示后续流式输出或 Agent 任务完成。没有读取用户新日志以确认其手机的确切漏记原因；本地复现和修复了上述数据库竞态，并替换了可能挂载失败的旧入口。真实 Flyme、API102 Hook、跨进程验签与硬件 Keystore 仍待设备验证，Robolectric 和静态 ABI 核对不能替代这些结果。升级后需强行停止并重新打开 Aicy，载入新日志入口。

---

# v0.3.2 验证记录（历史）

日期：2026-11-12。参考 Miuix 玻璃导航示例，缩小胶囊、移除底部整块空白区域，加入背景模糊与边缘折射。原生 Hook、请求协议与数据存储格式未修改。

## 页面与兼容

52 项 Gradle 本地测试通过，无失败、错误或跳过：协议 16 项、配置存储 8 项、设置与导航 5 项、delegate 范围隔离 5 项、日志隐私 4 项、Provider 调用边界 2 项、持久化与保留上限 6 项、网络请求透明性 4 项、日志界面 2 项。

设置页新增 Android 10 / SDK29 测试，实际启动 SettingsActivity，切换日志页并通过系统返回回主页，验证无新图形 API 时界面可继续使用。原有 SDK35 测试覆盖玻璃绘制、浅深色、草稿保留、配置重开、日志复制、筛选与清空。图形测试使用 Robolectric 原生渲染，没有连接真实手机。

预览确认页面内容延伸到胶囊下方，没有整块底栏占位；默认胶囊为 192×48dp，大字体会增高，最小点击高度为 48dp。滚动末尾的留白仅存在于内容内，最后一项可移到胶囊上方。截图已更新到 [docs/screenshots](docs/screenshots)。系统手势边距与厂商导航栏仍需真机检查。

## 渲染与构建

- Android 13+ 使用 AGSL 胶囊边缘折射与 RenderEffect 模糊；Android 12 仅使用模糊，低版本使用较高不透明度材质。详情见 [玻璃底栏](docs/glass-navigation.md)。
- 只采样页面显示列表，排除胶囊自身；模糊和折射限制在胶囊附近的小块区域，没有位图拷贝、额外依赖或传感器监听。动画偏移在布局阶段读取，避免逐帧重建玻璃效果。
- 离线调试/发布构建、单元测试及 lint 通过；lint 为 0 Error/Fatal、6 Warning。
- API102 元数据、入口、作用域与 compileOnly 打包检查通过；主 DEX 含 14,704 个应用及依赖类，嵌入日志桥接 DEX 仍为 1 个自有类，结构核对通过。
- 官方 apksigner 的 v2/v3 签名及 zipalign `-c -P 16 4` 检查通过；minSdk 保持 26，targetSdk 保持 35。

APK：`aicy-openai-bridge-v0.3.2-api102.apk`，7,501,559 字节；SHA-256：`dc4f7cf62900f7bd1b9e912400402e7a7c2c5cc39e71beb4d3d5dc5d50a9afd0`。

包名 io.github.aicybridge，版本 0.3.2（6）。发布证书 SHA-256 仍为 `85e5d46dea60f76910f4b62c94333355f4aaccf84904d7659bf67a62284dc7cf`，可覆盖安装并保留渠道与日志。

## 验证范围

本次没有修改原生 Hook、目标 ABI 或生成桥接代码，其额外 JVM 测试、可重现生成和目标 25 个类的 ABI 核对沿用 v0.3.0。SDK35 的图形运行与 SDK29 的回退测试不能代表所有 Flyme GPU 或 Android 12 设备效果；真实 Flyme、系统手势及 API102 框架运行仍待设备复测。没有使用用户 API Key 发送真实模型请求，也没有上传用户日志。

---

# v0.3.1 验证记录（历史）

日期：2026-11-12。设置界面增加 Miuix 悬浮胶囊底栏，将主页与调用日志拆成两页；未修改原生 Hook、请求协议或存储格式。

## 页面与回归

51 项 Gradle 本地测试通过，无失败、错误或跳过：协议 16 项、配置存储 8 项、设置与导航 4 项、delegate 范围隔离 5 项、日志隐私 4 项、Provider 调用边界 2 项、持久化与保留上限 6 项、网络请求透明性 4 项、日志界面 2 项。

新增导航测试从实际 SettingsActivity 编辑未保存的 URL、模型和测试 Key，切换到日志再返回，确认草稿仍在且没有意外写入已保存配置；同时确认两页显示各自功能。原有日志复制、失败筛选、清空与重开保持测试改为通过底栏进入。Key 仍由 ViewModel 保管，不写入 Activity Bundle。

主页和日志页使用独立的可保存滚动状态；日志筛选随页面保存，系统返回键从日志页回主页。输入法出现时收起底栏。日志轮询只在日志页可见且 Activity 在前台时运行。浅色、深色截图已更新到 [docs/screenshots](docs/screenshots)，由 Robolectric 原生图形渲染。

## 构建与安装包

- 离线调试/发布构建、Android 单元测试与 lint 通过；lint 为 0 Error/Fatal、6 Warning。
- API102 入口、作用域、元数据及 compileOnly 打包检查通过；主 DEX 共 14,693 个应用及依赖类。
- 嵌入日志桥接 DEX 仍为 1 个自有类，校验和、目标接口和无异常包装转发结构通过核对。
- 官方 apksigner 的 v2/v3 签名及 zipalign `-c -P 16 4` 检查通过。

APK：`aicy-openai-bridge-v0.3.1-api102.apk`，7,485,175 字节；SHA-256：`d46363169af83a81d411c66e24c4926b9eb594eff8662449e90fe7a3ca4a62d8`。

包名 io.github.aicybridge，版本 0.3.1（5），minSdk 26 / targetSdk 35。发布证书 SHA-256 仍为 `85e5d46dea60f76910f4b62c94333355f4aaccf84904d7659bf67a62284dc7cf`，可覆盖安装并保留渠道与日志。

## 验证范围

原生 Hook、目标 ABI 和生成桥接代码未变，其额外 JVM 测试、可重现生成和 25 个目标类的 ABI 核对沿用 v0.3.0。没有连接真实 Flyme 手机，因此上述结果不代表真机输入法、系统手势、ART 或 API102 框架运行已经通过。没有发送真实模型请求或上传用户日志。

---

# v0.3.0 验证记录（历史）

日期：2026-11-12。新增本机调用日志，保留 v0.2.1 的启动资料隔离与现有渠道存储。

## 测试与界面

50 项 Gradle 本地测试通过，无失败、错误或跳过：协议 16 项、配置存储 8 项、原设置页 3 项、delegate 范围隔离 5 项；新增日志隐私 4 项、Provider 调用边界 2 项、持久化与保留上限 6 项、网络请求透明性 4 项、日志界面 2 项。

日志测试覆盖新实例恢复、200 条上限、停用后保留历史、在途请求结束、乱序响应、重定向失败、重复结束、清空后忽略迟到记录、拒绝原始错误及额外敏感字段。界面测试验证复制、失败筛选、确认清空、深色显示与开关重开保持。截图位于 [调用日志浅色](docs/screenshots/call-logs-light.png)、[深色](docs/screenshots/call-logs-dark.png)，使用 Robolectric 的示例数据。

另运行 1 项生成桥接类的 JVM 测试，实际执行生成字节码，验证响应对象不变、检查异常 IOException 保留同一实例。D8 再生成的桥接包装代码与提交文件逐字节一致，工作流通过 actionlint 检查。

## 打包与接口

- 调试及发布构建、lint 通过：0 Error/Fatal，6 Warning。依赖和工具链与上一版本相同，构建使用离线缓存。
- 官方原 APK SHA-256 及 25 个类的反射 ABI 核对通过，包含新增 OkHttp 拦截器、调用链、取消状态和响应码字段。
- API102 入口、作用域、元数据及 compileOnly 打包检查通过。主 DEX 共 14,686 个应用及依赖类；嵌入的 1008 字节 DEX 仅含 1 个模块自有日志桥接类。
- 嵌入桥接的校验和、接口、方法描述符和无异常包装转发结构均通过核对；未打包厂商实现或接口 Stub。
- 官方 apksigner 的 v2/v3 签名及 zipalign `-c -P 16 4` 检查通过。

APK：`aicy-openai-bridge-v0.3.0-api102.apk`，7,485,175 字节；SHA-256：`19bbbb69dbfb8ddceb8a8caac89ff00ce045a9a34f768a0ab61d9a2e51959238`。

包名 io.github.aicybridge，版本 0.3.0（4），minSdk 26 / targetSdk 35。发布证书 SHA-256 仍为 `85e5d46dea60f76910f4b62c94333355f4aaccf84904d7659bf67a62284dc7cf`，可保留数据覆盖安装旧发布包。

## 验证范围

HTTP 日志只统计至响应头到达，不验证流式生成或 Agent 任务完成；连接测试记录完整请求。未发送真实模型请求、使用用户 API Key 或上传用户日志。存储与界面使用 Robolectric，生成转发类使用 JVM 测试；尚无本版本在真实 Flyme、API102、ART 类加载及第三方服务上的运行结果。记录和复制范围见 [调用日志](docs/call-logs.md)。

---

# v0.2.1 验证记录（历史）

日期：2026-11-12。此次修复针对用户日志中 Aicy 13.1.1 启用第三方模型后的启动闪退。只定向读取了压缩包目录和目标进程的崩溃段；原始日志、设备属性、其他进程记录均未加入仓库。

## 原因与修改

同日的目标进程崩溃记录重复出现：`IllegalStateException: 模型无对应的媒体分析限额配置`，根调用在 `com.flyme.agentos.app.phone.toolprovider.Z` 构造器。原 APK 的 DEX 显示，该构造器通过 LLM 绑定的快照读取模型名，再查找内置 MediaAnalyseLimits。v0.2.0 全局替换该快照，使启动工具读到了自定义模型名。

v0.2.1 对原生 LLM delegate 工厂的两个 Kotlin invoke 入口建立线程内范围，仅在同步创建实际请求客户端时替换 Profile 与 HTTP 配置。启动、媒体工具和范围外读取返回原快照。范围使用 finally 恢复，支持嵌套与异常退出，与其他线程隔离。没有添加模型限额假数据，也未修改或吞掉媒体工具的异常。

## 验证结果

- 32 项本地测试通过：原有协议 16 项、配置存储 8 项、Compose 界面 3 项，以及新增 DelegateScope 5 项。
- 新测试覆盖未知自定义模型时启动仍能查询原媒体限额、请求创建时使用自定义模型、退出及失败后恢复原资料、嵌套和并发隔离。使用独立测试数据，未打包厂商实现或用户日志。
- 调试/发布构建与 lint 通过：0 Error/Fatal，6 Warning。测试、构建使用与 v0.2.0 相同的官方依赖和工具链。
- 原始 APK SHA-256 及 21 个类的反射 ABI 核对通过，包含工厂的 typed 和 Object bridge 两个 invoke 描述符。
- API102 元数据、入口、作用域、compileOnly 打包检查通过；APK 共 14,624 个应用及依赖类。
- 官方 apksigner 验证 v2/v3 签名通过，zipalign `-c -P 16 4` 通过。包名为 io.github.aicybridge，版本 0.2.1（3），minSdk 26 / targetSdk 35。

APK 为 `aicy-openai-bridge-v0.2.1-api102.apk`，7,452,407 字节，SHA-256：`4ec8a14c8ff1d69f6a606ca64c2a5e784dd763da9ace777ea6ea48a5c2b19add`。

发布证书 SHA-256 仍为 `85e5d46dea60f76910f4b62c94333355f4aaccf84904d7659bf67a62284dc7cf`；可覆盖安装旧发布包，原配置存储和密钥别名均保留。

当前 adb 设备列表为空。用户日志能够确认旧版故障路径；新增测试和静态核对不能替代修复后在用户 Flyme、LSPosed 与第三方 API 上的复测，尚无修复后的真机结果。

---

# v0.2.0 验证记录（历史）

日期：2026-11-12。当前发布版本为 v0.2.0，适配 Aicy 13.1.1（13001001）。原始 APK 与目标签名 SHA-256 见 README。

## 本地回归测试

Gradle 9.7.1；构建使用 JDK 17.0.21，Android 单元测试由 Java 21 启动。`core:test` 和 `app:testDebugUnitTest` 均成功。

| 测试类 | 运行 | 失败 | 错误 | 跳过 |
| --- | ---: | ---: | ---: | ---: |
| OpenAiClientTest | 6 | 0 | 0 | 0 |
| ProtocolTest | 8 | 0 | 0 | 0 |
| ChatRequestSanitizerTest | 2 | 0 | 0 | 0 |
| ConfigStoreTest | 8 | 0 | 0 | 0 |
| SettingsScreenTest | 3 | 0 | 0 | 0 |

共 27 项。协议测试覆盖多模态和工具字段保留、SSE 边界及分片、提供商错误、断流、取消与魅族参数清理。HTTP 使用测试替身，未访问真实模型或使用用户 API Key。

配置存储测试使用 Robolectric SDK29 与可控的 SecretCodec 替身，验证旧版无标记记录恢复、新实例读取、停用后保留渠道、空编辑密钥保留密文、加密失败不覆盖记录、临时解密或 Provider 异常后恢复，以及更换主机时不默用原密钥。它们没有验证硬件 Keystore。

界面测试使用 Robolectric SDK35 原生图形渲染与实际 SettingsActivity，验证首次进入空配置页面、深色编辑页面，以及通过界面保存、停用、关闭 Activity 后新建 Activity 时地址、模型和开关保持。界面测试使用无密钥的测试渠道；关闭 Activity 不等同于杀死 Android 进程。浅色、深色和已保存渠道的渲染截图位于 [docs/screenshots](docs/screenshots)。

DevicePersistenceTest 的真实 AndroidKeyStore 测试源码与测试 APK 已构建，使用独立测试偏好和别名。没有连接可运行的 Android 设备，因此未执行此组设备测试，也不计入上述 27 项。

## Android 构建与检查

使用官方 libxposed 102.0.0 AAR、Android SDK 37.0、build-tools 37.0.0、AGP 9.5.1、Kotlin/Compose 编译插件 2.4.21 和 Miuix 0.9.4：

```sh
./gradlew :core:test :app:testDebugUnitTest :app:assembleDebug :app:assembleRelease :app:assembleDebugAndroidTest :app:lintDebug
```

完整任务成功。没有修改官方 AAR、关闭依赖元数据检查或使用框架/厂商实现 Stub。Miuix 的完整 Apache 2.0 许可证已核对并随 APK 打包。

lint：0 个 Error/Fatal，6 个 Warning，涉及非公开 Application.attach、targetSdk、测试依赖版本、空 super 调用，以及运行时鉴权的导出 Provider。Android 8.0 主题中不支持的导航栏属性已移除，导航栏由 AndroidX enableEdgeToEdge 按系统版本处理。AGP 的旧 DSL/Kotlin 插件兼容选项会输出后续迁移提醒，未关闭相关检查。

本次没有修改原生 Hook、工具发现或协议核心。v0.1.0 已完成原 APK 的静态 ABI 核对：原文件 SHA-256 相符，20 个类中用到的方法和字段描述符全部匹配；此记录不代表真机运行验证。

## 发布 APK

| 项目 | 结果 |
| --- | --- |
| 文件 | `aicy-openai-bridge-v0.2.0-api102.apk` |
| 字节数 | 7,452,407 |
| SHA-256 | `7f5e8cbaacf9101664dcaf9aab2a350f01d86fd40e485a4cfe3756f7f53f0c71` |
| 发布证书 SHA-256 | `85e5d46dea60f76910f4b62c94333355f4aaccf84904d7659bf67a62284dc7cf` |
| 包名 / 版本 | `io.github.aicybridge` / `0.2.0`（2） |
| minSdk / targetSdk | 26 / 35 |
| 签名 | 官方 apksigner 验证 v2、v3 通过 |
| 对齐 | 官方 zipalign `-c -P 16 4` 检查通过 |
| API102 元数据 | 入口、作用域、min/target API 均通过打包检查 |
| DEX | 共 14,619 个应用及依赖类；没有打包 libxposed API 或厂商实现 |

发布证书与本仓库 v0.1.0 相同；保留原偏好文件、Keystore 别名和密文格式，可覆盖安装保留应用数据。发布密钥位于源码仓库之外；CI 调试包使用不同签名。

## 设备验证的范围

尚未在用户手机上复现旧版配置清空的确切触发条件。本次修正保存确认、渠道存在状态、编辑密钥保留和异常恢复，并通过上述回归测试。已经被卸载或系统清除的应用数据无法凭新版本恢复。

没有真实 Flyme 手机、API102 框架或用户第三方模型的端到端运行结果。因此不能把编译、签名、Robolectric 页面重开或静态 ABI 检查等同于硬件 Keystore、进程重启、框架加载、聊天、读屏或工具执行已在真机通过。

## GitHub 与远端 CI

发布目标为用户指定的私有仓库 MQMQgo/MQMQgo-Aicy-OpenAl-Bridge。Release 附件上传接口在首次发布时返回 HTTP 401，因此签名 APK 保存在仓库 dist/，Release 页面提供该文件入口。未上传签名私钥。

首次发布的 GitHub Actions 两次 push 运行在任务启动前返回 startup_failure，任务列表为空；读取 Actions 管理设置返回 403，尚未确定 GitHub 端原因。本次工作流已增加 Java21 和 Android 单元测试，并通过官方 actionlint 1.7.7 语法检查。以上构建、测试与 lint 通过记录均来自本地环境，不代表远端 Actions 已通过。

---

# v0.1.0 验证记录（历史）

日期：2026-11-11。适配对象为用户提供的 Aicy 13.1.1（13001001），原始 APK SHA-256 见 README。

## 协议单元测试

JDK 17.0.21，Gradle 8.13，任务 `:core:test` 执行成功。

| 测试类 | 运行 | 失败 | 错误 | 跳过 |
| --- | ---: | ---: | ---: | ---: |
| OpenAiClientTest | 6 | 0 | 0 | 0 |
| ProtocolTest | 8 | 0 | 0 | 0 |
| ChatRequestSanitizerTest | 2 | 0 | 0 | 0 |

共 16 项。覆盖请求深拷贝及多模态/工具字段保留、CRLF/BOM/多行 SSE、事件大小限制、交错工具分片、提供商错误、缺少结束标记、调用取消、成功完成，以及魅族专用参数清理和工具结果回合保留。

HTTP 连接使用测试替身；没有发送真实 API 请求或使用用户 API Key。

## 原 APK 静态核对

`python3 tools/verify_target_apk.py 原APK` 成功：原文件 SHA-256 相符，20 个类中用到的方法与字段描述符全部匹配。APK Manifest 和签名也已通过官方 Android build-tools 读取。Manifest 显示 Agent 位于主进程；显式的其他进程属于旧语音唤醒、识别和 TTS。

本地工具元数据排序曾通过 5 个独立样例检查，涉及中文、英文、全角字符和原生 examples。工具执行和授权本身未替换。

## 完整 Android 构建

使用官方 libxposed `102.0.0` AAR、Android SDK 37.0、build-tools 37.0.0、AGP 8.13.2 和 Gradle 8.13：

```sh
./gradlew :core:test :app:assembleDebug :app:assembleRelease :app:lintDebug
```

完整任务成功。最后修改 Hook 异常模式与图标后，重新执行调试/发布构建和 lint 也成功。没有修改官方 AAR，没有关闭依赖元数据检查，没有使用厂商类或框架 API 的自制 Stub。

lint：0 个 Error/Fatal，11 个 Warning。警告包括非公开 `Application.attach`、targetSdk 和 AGP 版本提示、运行时鉴权的导出 Provider，以及中文界面的翻译提示。AGP 还提示其最高测试 SDK 是 36.1；实际 SDK 37.0 的编译、资源与 DEX 构建均通过。

## 发布 APK

| 项目 | 结果 |
| --- | --- |
| 文件 | `aicy-openai-bridge-v0.1.0-api102.apk` |
| 字节数 | 45,980 |
| SHA-256 | `8f4ae8fa5efca37d01323e588ef730ef49909c44cbad9615640c4edf856977fe` |
| 发布证书 SHA-256 | `85e5d46dea60f76910f4b62c94333355f4aaccf84904d7659bf67a62284dc7cf` |
| 包名 / 版本 | `io.github.aicybridge` / `0.1.0`（1） |
| minSdk / targetSdk | 26 / 35 |
| 签名 | 官方 apksigner 验证 v2、v3 通过 |
| 对齐 | 官方 zipalign 检查通过 |
| API102 元数据 | 入口、作用域、min/target API 均通过打包检查 |
| DEX | 61 个模块类；没有打包 libxposed API 实现或厂商实现 |

发布密钥使用项目独立的 RSA 3072 密钥，存放在源码仓库之外。发布包与 CI 调试包签名不同。

## APK 分析包脚本

使用人工构造的 APK 验证多 DEX、Manifest、资源表、小型 assets 文件均原样保留；大模型资源与原生库内容排除，并保留完整原始文件目录。相同输入输出路径会被拒绝。未安装或修改任何真实 APK。

## 尚未验证

执行 `adb devices -l` 时没有连接设备；没有真实 Flyme 手机、API102 框架或用户第三方模型的端到端运行结果。因此不能把编译、签名和静态 ABI 检查等同于聊天、读屏、工具执行或框架加载已在真机通过。安装后的设备验证仍需进行。

## GitHub 发布（2026-11-12）

源码和 `v0.1.0` 标签已上传到用户指定的私有仓库 `MQMQgo/MQMQgo-Aicy-OpenAl-Bridge`。Release 附件上传接口返回 HTTP 401，因此签名 APK 发布在仓库 `dist/` 中，Release 页面提供该文件的下载入口。没有上传签名私钥。

通过 GitHub Contents API 读回远端 APK，确认 45,980 字节、SHA-256 与上述本地签名包一致。

GitHub Actions 的两次 push 运行在任务启动前返回 `startup_failure`，任务列表为空；没有执行远端构建。工作流文件通过官方 actionlint 1.7.7 的语法检查，当前连接读取 Actions 管理设置返回 403，尚未确定 GitHub 端启动失败的原因。上述构建与测试通过记录均来自本地执行环境，不代表 GitHub Actions 运行通过。
