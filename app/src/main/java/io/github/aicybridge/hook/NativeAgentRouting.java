package io.github.aicybridge.hook;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import io.github.aicybridge.CallLogReporter;
import io.github.aicybridge.core.ChatRequestSanitizer;
import io.github.libxposed.api.XposedModule;
import io.github.libxposed.api.XposedInterface.ExceptionMode;
import org.json.JSONObject;

/** Session-owned native Agent clients; the default router and its bindings remain intact. */
final class NativeAgentRouting {
    private static final String ROUTING = "com.flyme.agentos.llm.impl.routing.";
    private final XposedModule module;
    private final NativeModeApi api;
    private final String endpoint, key, model;
    private final CallLogReporter logs;
    private final boolean enabled;
    private final DelegateScope creatingRuntime = new DelegateScope();
    private final DelegateScope creatingClient = new DelegateScope();
    private final Map<Object, Object> routers = new WeakHashMap<>();
    private final Map<Object, Object> clients = new WeakHashMap<>();
    private final Set<Object> ownedRouters = Collections.synchronizedSet(Collections.newSetFromMap(new IdentityHashMap<>()));
    private final Set<Object> ownedProfiles = Collections.synchronizedSet(Collections.newSetFromMap(new IdentityHashMap<>()));
    private final Set<Object> ownedConfigs = Collections.synchronizedSet(Collections.newSetFromMap(new IdentityHashMap<>()));
    private volatile boolean active;

    NativeAgentRouting(XposedModule module, NativeModeApi api, String endpoint, String key, String model, CallLogReporter logs, boolean enabled) {
        this.module = module; this.api = api; this.endpoint = endpoint; this.key = key; this.model = model; this.logs = logs; this.enabled = enabled;
    }

    void install() throws Throwable {
        NativeHttpClients.verifyStreaming(api.loader, api.release);
        Class<?> sessionConfig = api.type(api.release.sessionConfig);
        Class<?> client = api.type(ROUTING + "k");
        Class<?> binding = api.type(ROUTING + "l");
        Class<?> config = api.type("com.flyme.agentos.llm.impl.openai.k");
        Method factory = api.type("com.flyme.agentos.agent.domain.di.g").getDeclaredMethod("invoke", Object.class, Object.class);
        Constructor<?> clientCtor = client.getDeclaredConstructor(binding);
        Constructor<?> loopCtor = onlyConstructor(api.type("com.flyme.agentos.agent.core.loop.P"), 35);
        Constructor<?> configCtor = onlyConstructor(config, 7);
        Class<?> codec = api.type("G9.c");
        Method serialize = codec.getDeclaredMethod("M", OutputStream.class, api.type("c7.i"), boolean.class);
        Class<?> profile = api.type("F6.K");
        Class<?> delegate = api.type(ROUTING + "LlmBindings$LlmClientBinding$delegateSlot$2");

        module.hook(factory).setExceptionMode(ExceptionMode.PASSTHROUGH).setId("aicybridge.mode.runtime.scope").intercept(chain -> {
            Object configArg = chain.getArg(1);
            if (sessionConfig.isInstance(configArg) && ModeIsolation.ownsSession((Map<?, ?>) NativeModeApi.get(configArg, "e"))) {
                if (!active) throw api.error("自定义 API 适配尚未加载完成");
                return creatingRuntime.during(chain::proceed);
            }
            return chain.proceed();
        });
        module.hook(clientCtor).setExceptionMode(ExceptionMode.PASSTHROUGH).setId("aicybridge.mode.client.binding").intercept(chain -> {
            if (!creatingRuntime.isActive()) return chain.proceed();
            Object old = chain.getArg(0);
            if (ownedRouters.contains(NativeModeApi.get(old, "e"))) return chain.proceed();
            return chain.proceed(new Object[]{ownBinding(old)});
        });
        module.hook(loopCtor).setExceptionMode(ExceptionMode.PASSTHROUGH).setId("aicybridge.mode.agent.client").intercept(chain -> {
            if (!creatingRuntime.isActive()) return chain.proceed();
            Object[] args = chain.getArgs().toArray();
            args[0] = ownClient(args[0]);
            return chain.proceed(args);
        });
        for (String name : new String[]{"com.flyme.agentos.agent.core.context.compression.k",
                "com.flyme.agentos.agent.core.loop.assembly.d", "com.flyme.agentos.agent.domain.memory.M1",
                "com.flyme.agentos.agent.domain.memory.S0", "com.flyme.agentos.agent.domain.memory.d1",
                "com.flyme.agentos.session.title.a"}) {
            for (Constructor<?> constructor : api.type(name).getDeclaredConstructors()) {
                Class<?>[] params = constructor.getParameterTypes();
                List<Integer> positions = new ArrayList<>();
                for (int i = 0; i < params.length; i++) if (params[i] == client || params[i].getName().equals("Z6.f")) positions.add(i);
                if (positions.isEmpty()) continue;
                module.hook(constructor).setExceptionMode(ExceptionMode.PASSTHROUGH)
                        .setId("aicybridge.mode.consumer." + name + "." + params.length).intercept(chain -> {
                            if (!creatingRuntime.isActive()) return chain.proceed();
                            Object[] args = chain.getArgs().toArray();
                            for (int position : positions) if (args[position] != null) args[position] = ownClient(args[position]);
                            return chain.proceed(args);
                        });
            }
        }
        for (Method invoke : delegate.getDeclaredMethods()) {
            if (!invoke.getName().equals("invoke") || invoke.getParameterCount() != 0) continue;
            module.hook(invoke).setExceptionMode(ExceptionMode.PASSTHROUGH)
                    .setId("aicybridge.mode.delegate." + invoke.getReturnType().getName()).intercept(chain -> {
                        Object bound = NativeModeApi.get(chain.getThisObject(), "receiver");
                        if (!ownedRouters.contains(NativeModeApi.get(bound, "e"))) return chain.proceed();
                        if (!enabled) throw api.error("自定义 API 未启用，请先在模块中保存并启用渠道");
                        return creatingClient.during(chain::proceed);
                    });
        }
        module.hook(configCtor).setExceptionMode(ExceptionMode.PASSTHROUGH).setId("aicybridge.mode.api.model").intercept(chain -> {
            if (!creatingClient.isActive()) return chain.proceed();
            Object[] args = chain.getArgs().toArray();
            args[0] = key; args[1] = model; args[2] = endpoint; args[4] = "openai-compatible";
            Object result = chain.proceed(args);
            ownedConfigs.add(chain.getThisObject());
            return result;
        });
        module.hook(serialize).setExceptionMode(ExceptionMode.PASSTHROUGH).setId("aicybridge.mode.api.body").intercept(chain -> {
            if (!ownedConfigs.contains(NativeModeApi.get(chain.getThisObject(), "b"))) return chain.proceed();
            Object[] args = chain.getArgs().toArray();
            OutputStream output = (OutputStream) args[0];
            BoundedBuffer buffer = new BoundedBuffer(); args[0] = buffer;
            Object result = chain.proceed(args);
            JSONObject json = new JSONObject(new String(buffer.toByteArray(), StandardCharsets.UTF_8));
            output.write(ChatRequestSanitizer.sanitize(json, model, (Boolean) args[2]).toString().getBytes(StandardCharsets.UTF_8));
            return result;
        });
        module.hook(config.getDeclaredMethod("toString")).setId("aicybridge.mode.redact.config").intercept(chain ->
                ownedConfigs.contains(chain.getThisObject()) ? "CustomApiConfig(<private settings>)" : chain.proceed());
        module.hook(profile.getDeclaredMethod("toString")).setId("aicybridge.mode.redact.profile").intercept(chain ->
                ownedProfiles.contains(chain.getThisObject()) ? "CustomApiProfile(<private settings>)" : chain.proceed());
        active = true;
    }

    synchronized Object ownClient(Object original) throws Throwable {
        if (!api.type(ROUTING + "k").isInstance(original)) throw api.error("本地 Agent 模型接口与适配版本不一致");
        Object oldBinding = NativeModeApi.get(original, "a");
        if (ownedRouters.contains(NativeModeApi.get(oldBinding, "e"))) return original;
        Object known = clients.get(original);
        if (known == null) {
            Object binding = ownBinding(oldBinding);
            known = NativeModeApi.get(binding, "d");
            clients.put(original, known);
        }
        return known;
    }

    private synchronized Object ownBinding(Object original) throws Throwable {
        Object oldRouter = NativeModeApi.get(original, "e");
        if (ownedRouters.contains(oldRouter)) return original;
        Object router = routers.get(oldRouter);
        if (router == null) {
            Object store = NativeModeApi.get(oldRouter, "c");
            Map<?, ?> profiles = (Map<?, ?>) NativeModeApi.get(store, "d");
            Map<?, ?> bindings = (Map<?, ?>) NativeModeApi.get(store, "e");
            List<Object> copied = new ArrayList<>();
            for (Object p : profiles.values()) {
                Object own = api.make("F6.K", BindingProfileArguments.forEndpoint(p, endpoint, key));
                copied.add(own); ownedProfiles.add(own);
            }
            Object config = api.make("F6.Q", copied, new ArrayList<>(bindings.values()));
            Object http = NativeHttpClients.create(api.loader, api.release, logs);
            try {
                Object streaming = api.bridge.callback(1, (p, m, args) -> NativeHttpClients.createStreaming(api.loader, api.release, args[0], logs));
                router = api.make(ROUTING + "m", config, http, streaming, null, NativeModeApi.get(oldRouter, "j"));
                ownedRouters.add(router); routers.put(oldRouter, router);
            } catch (Throwable failure) { NativeHttpClients.close(http); throw failure; }
        }
        return api.make(ROUTING + "l", router, NativeModeApi.get(original, "a"), NativeModeApi.get(original, "b"));
    }

    Object copyTitle(Object original) throws Throwable {
        return api.make("com.flyme.agentos.session.title.a", ownClient(NativeModeApi.get(original, "a")),
                NativeModeApi.get(original, "b"), NativeModeApi.get(original, "c"), NativeModeApi.get(original, "d"));
    }

    static Constructor<?> onlyConstructor(Class<?> type, int count) throws NoSuchMethodException {
        Constructor<?> found = null;
        for (Constructor<?> constructor : type.getDeclaredConstructors()) if (constructor.getParameterCount() == count) {
            if (found != null) throw new NoSuchMethodException("Ambiguous native constructor"); found = constructor;
        }
        if (found == null) throw new NoSuchMethodException(type.getName());
        found.setAccessible(true); return found;
    }

    private static final class BoundedBuffer extends ByteArrayOutputStream {
        @Override public synchronized void write(int value) {
            if (count >= 32 * 1024 * 1024) throw new IllegalStateException("Request exceeds limit"); super.write(value);
        }
        @Override public synchronized void write(byte[] data, int start, int length) {
            if (length > 32 * 1024 * 1024 - count) throw new IllegalStateException("Request exceeds limit"); super.write(data, start, length);
        }
    }
}
