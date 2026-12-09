package io.github.aicybridge.hook;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Reflection contracts verified against Aicy 13.2.0; contains no vendor code. */
final class NativeModeApi {
    static final String PROVIDER = ModeIsolation.PROVIDER;
    static final String CHANNEL = "openai";
    static final String NAME = "自定义 API";
    private static final String BACKEND = "com.flyme.agentos.backend.";
    final ClassLoader loader;
    final NativeModeBridge bridge;
    static final String SESSION_CHANNEL = ModeIsolation.SESSION_CHANNEL;
    final Object unit, channel, pair;
    private final Map<String, Class<?>> types = new HashMap<>();

    NativeModeApi(ClassLoader loader) throws Throwable {
        this.loader = loader;
        bridge = new NativeModeBridge(loader);
        unit = type("kotlin.Unit").getField("INSTANCE").get(null);
        channel = make(BACKEND + "w", PROVIDER, CHANNEL, "device");
        pair = make("kotlin.Pair", PROVIDER, CHANNEL);
        // Verify linking before either registry or UI is changed.
        type("com.flyme.agentos.app.phone.workmode.di.f");
        type("com.flyme.agentos.app.common.workmode.Q");
        type("kotlinx.coroutines.flow.K0").getConstructor(type("kotlinx.coroutines.flow.I0"));
        type("kotlinx.coroutines.flow.X0").getMethod("setValue", Object.class);
        type(BACKEND + "I");
        state(unit);
    }

    synchronized Class<?> type(String name) throws ClassNotFoundException {
        Class<?> value = types.get(name);
        if (value == null) { value = Class.forName(name, false, loader); types.put(name, value); }
        return value;
    }

    Object make(String name, Object... args) throws Throwable {
        Constructor<?> match = null;
        for (Constructor<?> constructor : type(name).getDeclaredConstructors()) {
            Class<?>[] params = constructor.getParameterTypes();
            if (params.length != args.length) continue;
            boolean fits = true;
            for (int i = 0; i < params.length; i++) {
                Class<?> p = params[i];
                if (p == boolean.class) p = Boolean.class;
                else if (p == int.class) p = Integer.class;
                else if (p == long.class) p = Long.class;
                if (args[i] != null && !p.isInstance(args[i])) fits = false;
                if (args[i] == null && params[i].isPrimitive()) fits = false;
            }
            if (fits) {
                if (match != null) throw new ReflectiveOperationException("Ambiguous native constructor: " + name);
                match = constructor;
            }
        }
        if (match == null) throw new NoSuchMethodException(name);
        match.setAccessible(true);
        try { return match.newInstance(args); }
        catch (InvocationTargetException error) { throw error.getCause(); }
    }

    static Object get(Object owner, String field) throws ReflectiveOperationException {
        for (Class<?> type = owner.getClass(); type != null; type = type.getSuperclass()) {
            try { Field member = type.getDeclaredField(field); member.setAccessible(true); return member.get(owner); }
            catch (NoSuchFieldException absent) { }
        }
        throw new NoSuchFieldException(field);
    }

    static void set(Object owner, String field, Object value) throws ReflectiveOperationException {
        Field member = owner.getClass().getDeclaredField(field); member.setAccessible(true); member.set(owner, value);
    }

    Object invoke(Object owner, String name, Class<?>[] params, Object... args) throws Throwable {
        Method method = owner.getClass().getMethod(name, params); method.setAccessible(true);
        try { return method.invoke(owner, args); } catch (InvocationTargetException error) { throw error.getCause(); }
    }

    Object function(int arity, InvocationHandler callback) throws Throwable {
        Class<?> contract = type("kotlin.jvm.functions.Function" + arity);
        return Proxy.newProxyInstance(loader, new Class<?>[]{contract}, (proxy, method, args) -> {
            if (method.getDeclaringClass() == Object.class) return objectMethod(proxy, method, args);
            return callback.invoke(proxy, method, args);
        });
    }

    static Object objectMethod(Object proxy, Method method, Object[] args) {
        if ("equals".equals(method.getName())) return proxy == args[0];
        if ("hashCode".equals(method.getName())) return System.identityHashCode(proxy);
        return "CustomApiBridge(<private settings>)";
    }

    Object state(Object value) throws Throwable {
        Method factory = type("kotlinx.coroutines.flow.j").getDeclaredMethod("c", Object.class);
        factory.setAccessible(true); return factory.invoke(null, value);
    }

    void emit(Object state, Object value) throws Throwable { invoke(state, "setValue", new Class<?>[]{Object.class}, value); }

    Object readOnly(Object state) throws Throwable { return make("kotlinx.coroutines.flow.K0", state); }

    Object suspended() throws Throwable {
        Method method = type("kotlin.coroutines.intrinsics.IntrinsicsKt").getMethod("getCOROUTINE_SUSPENDED");
        method.setAccessible(true); return method.invoke(null);
    }

    void resume(Object continuation, Object result, Throwable failure) throws Throwable {
        if (failure != null) result = type("kotlin.ResultKt").getMethod("createFailure", Throwable.class).invoke(null, failure);
        Method intercept = type("kotlin.coroutines.intrinsics.IntrinsicsKt").getMethod("intercepted", type("kotlin.coroutines.Continuation"));
        intercept.setAccessible(true); continuation = intercept.invoke(null, continuation);
        invoke(continuation, "resumeWith", new Class<?>[]{Object.class}, result);
    }

    Object value(String kind, String name) throws Throwable { return type(BACKEND + kind).getField(name).get(null); }

    Set<Object> values(String kind, String... names) throws Throwable {
        Set<Object> result = new HashSet<>(); for (String name : names) result.add(value(kind, name)); return result;
    }

    Throwable error(String message) {
        try { return (Throwable) make(BACKEND + "BackendException", make(BACKEND + "z", value("FailureKind", "UNAVAILABLE"), message), null); }
        catch (Throwable unavailable) { return new IllegalStateException(message); }
    }

    Object id(String value) throws Throwable { return make(BACKEND + "L", channel, value); }

    String ownId(Object value) throws Throwable {
        if (value == null || !channel.equals(get(value, "a"))) throw error("对话不属于自定义 API 模式");
        return (String) get(value, "b");
    }

    Object page(List<?> values) throws Throwable { return make(BACKEND + "c1", values, null); }

}
