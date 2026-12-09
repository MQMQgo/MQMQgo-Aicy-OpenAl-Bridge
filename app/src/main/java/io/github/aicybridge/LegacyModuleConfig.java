package io.github.aicybridge;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import java.security.MessageDigest;

/** Re-encrypt a previously enabled channel in a parallel install, through the trusted Aicy UID. */
public final class LegacyModuleConfig {
    private static final String[] PACKAGES = {"io.github.aicybridge", "io.github.mqmqgo.aicybridge"};
    private static final String CERTIFICATE = "85e5d46dea60f76910f4b62c94333355f4aaccf84904d7659bf67a62284dc7cf";
    private LegacyModuleConfig() { }

    public static boolean trusted(Context context, String name) {
        if (name == null || name.equals(BuildConfig.APPLICATION_ID)) return false;
        boolean allowed = false;
        for (String candidate : PACKAGES) if (candidate.equals(name)) allowed = true;
        if (!allowed) return false;
        try {
            PackageInfo info = context.getPackageManager().getPackageInfo(name, Build.VERSION.SDK_INT >= 28
                    ? PackageManager.GET_SIGNING_CERTIFICATES : PackageManager.GET_SIGNATURES);
            Signature[] current = Build.VERSION.SDK_INT >= 28
                    ? (info.signingInfo == null ? null : info.signingInfo.getApkContentsSigners()) : info.signatures;
            if (current == null || current.length != 1) return false;
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(current[0].toByteArray());
            StringBuilder value = new StringBuilder();
            for (byte b : digest) value.append(String.format(java.util.Locale.ROOT, "%02x", b & 255));
            return CERTIFICATE.equals(value.toString());
        } catch (Exception unavailable) { return false; }
    }

    public static Bundle importOnce(Context target, Uri destination, Bundle own) {
        if (own.getBoolean("configured", false)) return own;
        for (String name : PACKAGES) {
            if (!trusted(target, name)) continue;
            try {
                Bundle legacy = target.getContentResolver().call(Uri.parse("content://" + name + ".settings"), "get_config", null, null);
                if (legacy == null || !legacy.getBoolean("enabled") || legacy.getString("api_key", "").isEmpty()) continue;
                Bundle result = target.getContentResolver().call(destination, "import_legacy_config", name, legacy);
                if (result != null && result.getBoolean("ok")) {
                    Bundle refreshed = target.getContentResolver().call(destination, "get_config", null, null);
                    if (refreshed != null) return refreshed;
                }
            } catch (RuntimeException unavailable) {
                // No exception text or credential-bearing extras enter any log.
            }
        }
        return own;
    }
}
