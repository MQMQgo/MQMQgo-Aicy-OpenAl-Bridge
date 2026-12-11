package io.github.aicybridge.hook;

import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;

import org.junit.Test;

public class AicyReleaseTest {
    @Test public void selectsEachVerifiedBuild() {
        assertSame(AicyRelease.V13_2_0, AicyRelease.forVersion(13002000L, "13.2.0"));
        assertSame(AicyRelease.V13_2_1, AicyRelease.forVersion(13002001L, "13.2.1"));
    }

    @Test public void doesNotReuseTheLatestMappingForUnknownBuilds() {
        assertNull(AicyRelease.forVersion(13002002L, "13.2.2"));
        assertNull(AicyRelease.forVersion(13002000L, "13.2.1"));
        assertNull(AicyRelease.forVersion(13002001L, null));
        assertNull(AicyRelease.forVersion(13001001L, "13.1.1"));
    }
}
