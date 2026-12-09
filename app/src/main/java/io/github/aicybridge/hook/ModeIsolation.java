package io.github.aicybridge.hook;

/** Ownership uses persisted session metadata, never the currently highlighted UI row. */
final class ModeIsolation {
    static final String SESSION_CHANNEL = "aicy_openai_bridge";
    static final String PROVIDER = "io.github.mqmqgo.aicybridge.custom_api";
    private ModeIsolation() { }

    static boolean ownsSession(Object channel) { return SESSION_CHANNEL.equals(channel); }

    static boolean ownsConfig(Object channel, java.util.Map<?, ?> metadata) {
        return ownsSession(channel) && PROVIDER.equals(metadata.get("aicy_bridge_mode"));
    }

    static boolean visible(String provider, Object sessionChannel) {
        if (PROVIDER.equals(provider)) return ownsSession(sessionChannel);
        return !"local".equals(provider) || !ownsSession(sessionChannel);
    }
}
