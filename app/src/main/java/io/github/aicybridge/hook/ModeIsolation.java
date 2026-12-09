package io.github.aicybridge.hook;

import java.util.Map;

/** Ownership uses persisted session metadata, never the currently highlighted UI row. */
final class ModeIsolation {
    static final String PROVIDER = "io.github.mqmqgo.aicybridge.custom_api";
    static final String METADATA_KEY = "aicy_bridge_mode";
    static final String LEGACY_CHANNEL = "aicy_openai_bridge";
    private ModeIsolation() { }

    static boolean ownsSession(Map<?, ?> metadata) {
        return metadata != null && PROVIDER.equals(metadata.get(METADATA_KEY));
    }

    static boolean visible(String provider, Map<?, ?> metadata) {
        if (PROVIDER.equals(provider)) return ownsSession(metadata);
        return !"local".equals(provider) || !ownsSession(metadata);
    }
}
