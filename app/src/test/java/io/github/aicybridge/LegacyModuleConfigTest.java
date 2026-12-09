package io.github.aicybridge;

import android.content.ContentResolver;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.pm.PackageInfo;
import android.content.pm.Signature;
import android.net.Uri;
import android.os.Bundle;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 27, manifest = Config.NONE)
public class LegacyModuleConfigTest {
    private String other() {
        return BuildConfig.APPLICATION_ID.equals("io.github.aicybridge")
                ? "io.github.mqmqgo.aicybridge" : "io.github.aicybridge";
    }

    @Test public void onlyAWhitelistedPreviouslyPublishedSignerCanSupplyAChannel() throws Exception {
        byte[] publicCertificate;
        try (java.io.InputStream input = getClass().getResourceAsStream("/legacy-module-cert.der")) {
            assertNotNull(input); publicCertificate = input.readAllBytes();
        }
        Context context = RuntimeEnvironment.getApplication();
        PackageInfo info = new PackageInfo(); info.packageName = other();
        info.signatures = new Signature[]{new Signature(publicCertificate)};
        Shadows.shadowOf(context.getPackageManager()).installPackage(info);
        assertTrue(LegacyModuleConfig.trusted(context, other()));
        assertFalse(LegacyModuleConfig.trusted(context, BuildConfig.APPLICATION_ID));
        assertFalse(LegacyModuleConfig.trusted(context, "io.github.someone_else.bridge"));
    }

    @Test public void matchingPackageNameWithAnUntrustedSignerIsRefused() {
        Context context = RuntimeEnvironment.getApplication();
        PackageInfo info = new PackageInfo(); info.packageName = other();
        info.signatures = new Signature[]{new Signature(new byte[]{1, 2, 3})};
        Shadows.shadowOf(context.getPackageManager()).installPackage(info);
        assertFalse(LegacyModuleConfig.trusted(context, other()));
    }

    @Test public void configuredButDisabledOrUnreadableProfileDoesNotEvenQueryLegacyProviders() {
        Bundle own = new Bundle(); own.putBoolean("configured", true); own.putBoolean("enabled", false);
        own.putString("api_key", ""); own.putString("base_url", "https://current.test/v1");
        Context noQueries = new ContextWrapper(RuntimeEnvironment.getApplication()) {
            @Override public ContentResolver getContentResolver() { throw new AssertionError("Unexpected legacy read"); }
        };
        assertSame(own, LegacyModuleConfig.importOnce(noQueries, Uri.parse("content://unused"), own));
    }
}
