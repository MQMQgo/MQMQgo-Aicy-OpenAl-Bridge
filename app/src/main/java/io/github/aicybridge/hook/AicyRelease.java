package io.github.aicybridge.hook;

/** The native members that differ between the supported Aicy builds. */
enum AicyRelease {
    V13_2_0("13.2.0", 13002000L,
            "S", "Q", "U", true,       // Mode registration and channel stop flag
            "G", "L", "L", "T", "I",  // Session config and history
            "d", "f", "z"),            // Ktor and backend error
    V13_2_1("13.2.1", 13002001L,
            "T", "S", "V", false,
            "H", "M", "K", "S", "H",
            "c", "e", "A");

    private final String versionName;
    private final long versionCode;
    final String modeRegistry, providerBinding, managementPolicy;
    final String sessionConfig, historyQuery, listHistory, loadRecord, recordIsReadable;
    final String ktorConfig, ktorFactory, backendFailure;
    final boolean channelHasStopFlag;

    AicyRelease(String versionName, long versionCode, String modeRegistry, String providerBinding,
                String managementPolicy, boolean channelHasStopFlag,
                String sessionConfig, String historyQuery, String listHistory, String loadRecord, String recordIsReadable,
                String ktorConfig, String ktorFactory, String backendFailure) {
        this.versionName = versionName;
        this.versionCode = versionCode;
        this.modeRegistry = "com.flyme.agentos.app.common.workmode." + modeRegistry;
        this.providerBinding = "com.flyme.agentos.app.common.workmode." + providerBinding;
        this.managementPolicy = "com.flyme.agentos.app.common.workmode." + managementPolicy;
        this.sessionConfig = "com.flyme.agentos.session." + sessionConfig;
        this.historyQuery = "com.flyme.agentos.session." + historyQuery;
        this.listHistory = listHistory;
        this.loadRecord = loadRecord;
        this.recordIsReadable = recordIsReadable;
        this.ktorConfig = "io.ktor.client." + ktorConfig;
        this.ktorFactory = "io.ktor.client." + ktorFactory;
        this.backendFailure = "com.flyme.agentos.backend." + backendFailure;
        this.channelHasStopFlag = channelHasStopFlag;
    }

    static AicyRelease forVersion(long code, String name) {
        for (AicyRelease release : values()) {
            if (release.versionCode == code && release.versionName.equals(name)) return release;
        }
        return null;
    }
}
