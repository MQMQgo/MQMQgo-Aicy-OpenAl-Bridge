package io.github.aicybridge.hook;

import java.util.LinkedHashMap;
import java.util.Map;

/** Copy the native session defaults without changing a shared config or storing credentials. */
final class SessionRouteArguments {
    private SessionRouteArguments() { }

    static Object[] custom(Object original) throws ReflectiveOperationException {
        Map<Object, Object> metadata = new LinkedHashMap<>((Map<?, ?>) NativeModeApi.get(original, "e"));
        metadata.put(ModeIsolation.METADATA_KEY, ModeIsolation.PROVIDER);
        // Aicy resolves the channel through its own AgentChannel enum before each turn.
        return new Object[]{NativeModeApi.get(original, "a"), NativeModeApi.get(original, "b"), NativeModeApi.get(original, "c"),
                NativeModeApi.get(original, "d"), metadata, NativeModeApi.get(original, "f"),
                NativeModeApi.get(original, "g"), NativeModeApi.get(original, "h")};
    }

    static Map<?, ?> restoreMetadata(String sessionType, Map<?, ?> metadata) {
        if (!ModeIsolation.ownsSession(metadata) || !ModeIsolation.LEGACY_CHANNEL.equals(metadata.get("channel"))) {
            return metadata;
        }
        // These are also Aicy's defaults when restoring a record without a channel.
        String nativeChannel;
        if ("MAIN".equals(sessionType)) nativeChannel = "phone_chat";
        else if ("FLOATING".equals(sessionType)) nativeChannel = "floating";
        else return metadata;

        Map<Object, Object> copy = new LinkedHashMap<>(metadata);
        copy.put("channel", nativeChannel);
        return copy;
    }
}
