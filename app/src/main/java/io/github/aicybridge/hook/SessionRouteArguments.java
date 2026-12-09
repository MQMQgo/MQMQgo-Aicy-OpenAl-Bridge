package io.github.aicybridge.hook;

import java.util.LinkedHashMap;
import java.util.Map;

/** Copy the native session defaults without changing a shared config or storing credentials. */
final class SessionRouteArguments {
    private SessionRouteArguments() { }

    static Object[] custom(Object original) throws ReflectiveOperationException {
        Map<Object, Object> metadata = new LinkedHashMap<>((Map<?, ?>) NativeModeApi.get(original, "e"));
        metadata.put("aicy_bridge_mode", ModeIsolation.PROVIDER);
        return new Object[]{NativeModeApi.get(original, "a"), NativeModeApi.get(original, "b"), ModeIsolation.SESSION_CHANNEL,
                NativeModeApi.get(original, "d"), metadata, NativeModeApi.get(original, "f"),
                NativeModeApi.get(original, "g"), NativeModeApi.get(original, "h")};
    }
}
