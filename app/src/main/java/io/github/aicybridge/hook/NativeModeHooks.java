package io.github.aicybridge.hook;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import java.io.File;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.HashSet;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import io.github.aicybridge.BuildConfig;
import io.github.aicybridge.CallLogReporter;
import io.github.aicybridge.core.OpenAiClient;
import io.github.libxposed.api.XposedModule;
import io.github.libxposed.api.XposedInterface.ExceptionMode;

/** Adds one partner and one channel to the verified official mode registries. */
final class NativeModeHooks {
    private final BridgeModule module;
    private final Context context;
    private final NativeModeApi api;
    private final NativeAgentRouting routing;
    private final boolean ready;
    private final ThreadPoolExecutor worker;
    private final ThreadLocal<String> recordProvider = new ThreadLocal<>();
    private volatile Object[] template;
    private Object backend;
    private volatile boolean active;

    static void install(BridgeModule module, Context context, ClassLoader loader, AicyRelease release) throws Throwable {
        new NativeModeHooks(module, context, loader, release).install();
    }

    private NativeModeHooks(BridgeModule module, Context context, ClassLoader loader, AicyRelease release) throws Throwable {
        this.module = module; this.context = context; api = new NativeModeApi(loader, release);
        Bundle settings = BridgeModule.readConfig(context);
        OpenAiClient.Config config = null;
        if (settings.getBoolean("enabled", false)) try {
            config = new OpenAiClient.Config(settings.getString("base_url", ""), settings.getString("api_key", ""), settings.getString("model", ""));
        } catch (Exception invalid) { }
        ready = config != null;
        if (ready) {
            String full = config.endpoint.toString();
            String endpoint = full.substring(0, full.length() - "/chat/completions".length());
            String key = settings.getString("api_key", "");
            routing = new NativeAgentRouting(module, api, endpoint, key, config.model,
                    new CallLogReporter(context, endpoint, config.model, key), true);
        } else {
            // Restored custom-session metadata must never fall back to an official client.
            // Profiles remain readable at startup; delegate creation refuses actual requests.
            String disabled = "https://disabled.invalid/v1";
            routing = new NativeAgentRouting(module, api, disabled, "", "disabled",
                    new CallLogReporter(context, disabled, "disabled", ""), false);
        }
        worker = new ThreadPoolExecutor(0, 1, 30, TimeUnit.SECONDS, new ArrayBlockingQueue<>(16), task -> {
            Thread thread = new Thread(task, "AicyBridge-ModeInit"); thread.setDaemon(true); return thread;
        });
    }

    private void install() throws Throwable {
        Constructor<?> registry = NativeAgentRouting.onlyConstructor(api.type(api.release.modeRegistry), 6);
        Class<?> centerType = api.type("com.flyme.agentos.app.phone.workmode.h");
        Constructor<?> center = NativeAgentRouting.onlyConstructor(centerType, 5);
        Class<?> localBackend = api.type("com.flyme.agentos.backend.L0");
        Constructor<?> local = NativeAgentRouting.onlyConstructor(localBackend, 13);
        Method select = api.type("com.flyme.agentos.app.phone.workmode.viewmodel.a")
                .getDeclaredMethod("j", String.class, String.class, api.type("kotlin.coroutines.jvm.internal.ContinuationImpl"));
        Method restoreAuthorization = api.type("com.flyme.agentos.app.phone.workmode.di.WorkModeModuleKt$workModeModule$1$4$1")
                .getDeclaredMethod("invoke", Object.class, Object.class);
        installSessionRecords(localBackend);
        if (!api.release.channelHasStopFlag) installStopPolicy(centerType);
        routing.install();

        module.hook(restoreAuthorization).setExceptionMode(ExceptionMode.PASSTHROUGH)
                .setId("aicybridge.mode.local.authorization").intercept(chain -> {
                    // The local provider uses the saved channel. It has no account bootstrap in Aicy's DI registry.
                    if (active && NativeModeApi.PROVIDER.equals(chain.getArg(0))) return api.unit;
                    return chain.proceed();
                });
        module.hook(local).setId("aicybridge.mode.local.template").intercept(chain -> {
            Object result = chain.proceed();
            if (active) try {
                Object channel = chain.getArg(7);
                if ("local".equals(NativeModeApi.get(channel, "a")) && !NativeModeApi.PROVIDER.equals(NativeModeApi.get(channel, "b"))) {
                    template = chain.getArgs().toArray();
                }
            } catch (Throwable error) { diagnostic(error); }
            return result;
        });
        module.hook(api.type("com.flyme.agentos.backend.L0").getDeclaredMethod("getDescriptor"))
                .setId("aicybridge.mode.local.existing").intercept(chain -> {
                    Object result = chain.proceed();
                    if (active && template == null) try {
                        Object source = chain.getThisObject(), channel = NativeModeApi.get(result, "a");
                        if ("local".equals(NativeModeApi.get(channel, "a")) && !NativeModeApi.PROVIDER.equals(NativeModeApi.get(channel, "b"))) {
                            Map<?, ?> configs = (Map<?, ?>) NativeModeApi.get(source, "k");
                            Class<?> kind = api.type("com.flyme.agentos.session.SessionType");
                            template = new Object[]{NativeModeApi.get(source, "a"), NativeModeApi.get(source, "b"),
                                    NativeModeApi.get(source, "c"), NativeModeApi.get(source, "d"), configs.get(kind.getField("MAIN").get(null)),
                                    NativeModeApi.get(source, "e"), NativeModeApi.get(source, "f"), channel, NativeModeApi.get(source, "g"),
                                    NativeModeApi.get(source, "h"), NativeModeApi.get(source, "i"), configs.get(kind.getField("FLOATING").get(null)),
                                    NativeModeApi.get(source, "j")};
                        }
                    } catch (Throwable error) { diagnostic(error); }
                    return result;
                });
        module.hook(registry).setId("aicybridge.mode.registry").intercept(chain -> {
            Object result = chain.proceed();
            if (active) try {
                Map<?, ?> original = (Map<?, ?>) NativeModeApi.get(chain.getThisObject(), "e");
                if (!original.containsKey(api.pair)) {
                    Map<Object, Object> changed = new LinkedHashMap<>(original);
                    changed.put(api.pair, provider());
                    NativeModeApi.set(chain.getThisObject(), "e", changed);
                }
            } catch (Throwable error) { diagnostic(error); }
            return result;
        });
        module.hook(center).setId("aicybridge.mode.picker.entry").intercept(chain -> {
            Object result = chain.proceed();
            if (active) try {
                Object instance = chain.getThisObject();
                Map<?, ?> registered = (Map<?, ?>) NativeModeApi.get(chain.getArg(3), "e");
                if (!registered.containsKey(api.pair)) return result;
                List<?> original = (List<?>) NativeModeApi.get(instance, "a");
                for (Object item : original) if (NativeModeApi.PROVIDER.equals(NativeModeApi.get(item, "a"))) return result;
                ArrayList<Object> extended = new ArrayList<>(original); extended.add(partner());
                // Both fields originally alias the same immutable-by-convention list.
                NativeModeApi.set(instance, "a", extended); NativeModeApi.set(instance, "g", extended);
                BridgeModule.reportStatus(context, "custom_mode_available");
            } catch (Throwable error) { diagnostic(error); }
            return result;
        });
        module.hook(select).setExceptionMode(ExceptionMode.PASSTHROUGH).setId("aicybridge.mode.configure.entry").intercept(chain -> {
            if (active && !ready && NativeModeApi.PROVIDER.equals(chain.getArg(0)) && NativeModeApi.CHANNEL.equals(chain.getArg(1))) {
                Intent intent = new Intent().setComponent(new ComponentName(BuildConfig.APPLICATION_ID, "io.github.aicybridge.SettingsActivity"))
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                try { context.startActivity(intent); } catch (RuntimeException unavailable) { diagnostic(unavailable); }
                // Close the picker while keeping the existing mode; no selection is persisted.
                return api.unit;
            }
            return chain.proceed();
        });
        for (Method row : api.type("com.flyme.agentos.app.common.ui.components.q").getDeclaredMethods()) {
            Class<?>[] params = row.getParameterTypes();
            if (!row.getName().equals("b") || params.length != 10 || params[0] != String.class || params[1] != String.class) continue;
            module.hook(row).setId("aicybridge.mode.picker.status").intercept(chain -> {
                if (!active || !((String) chain.getArg(0)).startsWith(NativeModeApi.NAME)) return chain.proceed();
                Object[] args = chain.getArgs().toArray(); args[1] = ready ? "使用模块中保存的 API 渠道" : "未配置，点击设置";
                return chain.proceed(args);
            });
        }
        active = true;
    }

    private void installStopPolicy(Class<?> center) throws ReflectiveOperationException {
        // In 13.2.1 WorkModeChannel lost its flag and the center always returns true.
        // The local backend still sends without an onTurnAccepted callback.
        Method supportsStopAfterSend = center.getDeclaredMethod("y");
        Method selectedProvider = center.getDeclaredMethod("l");
        if (supportsStopAfterSend.getReturnType() != boolean.class || selectedProvider.getReturnType() != String.class) {
            throw new NoSuchMethodException("Unexpected work mode stop policy");
        }
        module.hook(supportsStopAfterSend).setId("aicybridge.mode.local.stop").intercept(chain -> {
            if (active && NativeModeApi.PROVIDER.equals(selectedProvider.invoke(chain.getThisObject()))) return false;
            return chain.proceed();
        });
    }

    private void installSessionRecords(Class<?> localBackend) throws ReflectiveOperationException {
        Class<?> storedSession = api.type("com.flyme.agentos.session.persistence.Q");
        Class<?> continuation = api.type("kotlin.coroutines.jvm.internal.ContinuationImpl");
        Method list = localBackend.getDeclaredMethod(api.release.listHistory, api.type(api.release.historyQuery), continuation);
        Method load = localBackend.getDeclaredMethod(api.release.loadRecord, api.type("com.flyme.agentos.backend.L"), continuation);
        Method readable = localBackend.getDeclaredMethod(api.release.recordIsReadable, storedSession);
        Method restore = api.type("com.flyme.agentos.session.v").getDeclaredMethod("A", storedSession, continuation);
        for (Method method : new Method[]{list, load}) {
            module.hook(method).setExceptionMode(ExceptionMode.PASSTHROUGH)
                    .setId("aicybridge.mode.history.scope." + method.getName()).intercept(chain -> {
                        if (!active) return chain.proceed();
                        Object descriptor = NativeModeApi.get(chain.getThisObject(), "l");
                        String provider = (String) NativeModeApi.get(NativeModeApi.get(descriptor, "a"), "a");
                        String previous = recordProvider.get();
                        recordProvider.set(provider);
                        // Each entry, including coroutine re-entry, scopes only its synchronous record checks.
                        try { return chain.proceed(); }
                        finally {
                            if (previous == null) recordProvider.remove();
                            else recordProvider.set(previous);
                        }
                    });
        }
        module.hook(readable).setExceptionMode(ExceptionMode.PASSTHROUGH)
                .setId("aicybridge.mode.history.ownership").intercept(chain -> {
                    Object result = chain.proceed();
                    String provider = recordProvider.get();
                    if (provider == null || !Boolean.TRUE.equals(result)) return result;
                    return ModeIsolation.visible(provider, (Map<?, ?>) NativeModeApi.get(chain.getArg(0), "g"));
                });
        module.hook(restore).setExceptionMode(ExceptionMode.PASSTHROUGH)
                .setId("aicybridge.mode.history.restore.legacy").intercept(chain -> {
                    Object record = chain.getArg(0);
                    if (!active || record == null) return chain.proceed();
                    Map<?, ?> metadata = (Map<?, ?>) NativeModeApi.get(record, "g");
                    Map<?, ?> restored = SessionRouteArguments.restoreMetadata((String) NativeModeApi.get(record, "b"), metadata);
                    if (restored == metadata) return chain.proceed();

                    // Restore from a corrected copy. The persisted record is managed by Aicy.
                    Object copy = api.make(storedSession.getName(), NativeModeApi.get(record, "a"), NativeModeApi.get(record, "b"),
                            NativeModeApi.get(record, "c"), NativeModeApi.get(record, "d"), NativeModeApi.get(record, "e"),
                            NativeModeApi.get(record, "f"), restored, NativeModeApi.get(record, "h"),
                            NativeModeApi.get(record, "i"), NativeModeApi.get(record, "j"));
                    return chain.proceed(new Object[]{copy, chain.getArg(1)});
                });
    }

    private Object provider() throws Throwable {
        Object account = api.function(0, (p, m, args) -> "device");
        Object connect = api.bridge.callback(3, (p, m, args) -> {
            Object continuation = args[2], suspended = api.suspended();
            worker.execute(() -> {
                Object value = null; Throwable failure = null;
                try { value = backend(); }
                catch (Throwable error) { diagnostic(error); failure = api.error("自定义 API 未就绪，请先在模块中保存并启用渠道"); }
                try { api.resume(continuation, value, failure); }
                catch (Throwable error) { diagnostic(error); }
            });
            return suspended;
        });
        return api.make(api.release.providerBinding, account, null, null, connect);
    }

    private Object partner() throws Throwable {
        Object account = api.make("com.flyme.agentos.backend.t", NativeModeApi.PROVIDER, "device");
        Object auth = ready ? api.make("com.flyme.agentos.backend.p", account, Collections.emptySet())
                : api.type("com.flyme.agentos.backend.r").getField("a").get(null);
        Object status = api.readOnly(api.state(auth));
        Object signOut = api.bridge.callback(1, (p, m, args) -> api.unit);
        // LocalConversationBackend.send never calls onTurnAccepted. Enabling supportsStopAfterSend
        // makes Aicy require the missing turn callback as soon as send returns.
        String channelType = "com.flyme.agentos.app.phone.workmode.i";
        Object channel = api.release.channelHasStopFlag
                ? api.make(channelType, NativeModeApi.CHANNEL, "OpenAI 兼容", false)
                : api.make(channelType, NativeModeApi.CHANNEL, "OpenAI 兼容");
        Object policy = api.make(api.release.managementPolicy, true, true);
        return api.make("com.flyme.agentos.app.phone.workmode.di.f", NativeModeApi.PROVIDER, NativeModeApi.NAME,
                status, Collections.singletonList(channel), signOut, api.state(false), false, policy, null);
    }

    private synchronized Object backend() throws Throwable {
        if (!ready || routing == null) throw api.error("请先配置并启用自定义 API");
        if (backend != null) return backend;
        if (template == null) throw api.error("本地 Agent 尚未初始化");
        Object[] args = template.clone();
        args[2] = routing.copyTitle(args[2]);
        args[4] = session(args[4]); args[11] = session(args[11]);
        File artifacts = new File((File) args[6], "aicy-openai-bridge");
        if (!artifacts.isDirectory() && !artifacts.mkdirs()) throw api.error("无法创建自定义模式文件目录");
        args[6] = artifacts;
        args[7] = api.make("com.flyme.agentos.backend.w", "local", NativeModeApi.PROVIDER, "device");
        Object own = api.make("com.flyme.agentos.backend.L0", args);
        Object original = NativeModeApi.get(own, "l");
        Set<Object> capabilities = new HashSet<>((Set<?>) NativeModeApi.get(original, "d"));
        capabilities.remove(api.value("ConversationCapability", "MODEL_TIER_SELECTION"));
        capabilities.remove(api.value("ConversationCapability", "INITIAL_MODEL_TIER_SELECTION"));
        Object descriptor = api.make("com.flyme.agentos.backend.x", api.channel, NativeModeApi.NAME,
                NativeModeApi.get(original, "c"), capabilities, NativeModeApi.get(original, "e"));
        NativeModeApi.set(own, "l", descriptor);
        backend = own;
        return own;
    }

    private Object session(Object original) throws Throwable {
        Object[] args = SessionRouteArguments.custom(original);
        api.type("com.flyme.agentos.app.common.profile.a").getDeclaredMethod("a", String.class).invoke(null, args[2]);
        return api.make(api.release.sessionConfig, args);
    }

    private void diagnostic(Throwable error) {
        BridgeModule.reportStatus(context, "hook_error");
        // No messages: native exceptions may include serialized private configuration.
        module.log(android.util.Log.ERROR, "AicyBridge", "Mode adapter: " + error.getClass().getSimpleName());
    }
}
