package io.github.aicybridge.hook;

import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class ModeIsolationTest {
    @Test public void eachOriginalProviderRetainsItsOwnSessionRoute() {
        for (String provider : new String[]{"local", "workbuddy", "qwenoffice", "dumate"}) {
            Map<String, String> original = Map.of("channel", "phone_chat");
            assertFalse(ModeIsolation.ownsSession(original));
            assertTrue(ModeIsolation.visible(provider, original));
        }
    }
    @Test public void channelNameAloneCannotActivateTheCustomClient() {
        assertFalse(ModeIsolation.ownsSession(Map.of("channel", ModeIsolation.LEGACY_CHANNEL)));
        assertFalse(ModeIsolation.ownsSession(Map.of(ModeIsolation.METADATA_KEY, "workbuddy")));
        assertTrue(ModeIsolation.ownsSession(Map.of("channel", "phone_chat", ModeIsolation.METADATA_KEY, ModeIsolation.PROVIDER)));
    }
    @Test public void recordsSharingTheNativeChannelRemainIsolatedByMode() {
        Map<String, String> custom = Map.of("channel", "phone_chat", ModeIsolation.METADATA_KEY, ModeIsolation.PROVIDER);
        Map<String, String> original = Map.of("channel", "phone_chat");
        assertTrue(ModeIsolation.visible(ModeIsolation.PROVIDER, custom));
        assertFalse(ModeIsolation.visible("local", custom));
        assertFalse(ModeIsolation.visible(ModeIsolation.PROVIDER, original));
        assertTrue(ModeIsolation.visible("local", original));
    }
    @Test public void changingTheSelectedUiModeDoesNotChangeSessionOwnership() {
        Map<String, String> stored = Map.of(ModeIsolation.METADATA_KEY, ModeIsolation.PROVIDER);
        for (String selected : new String[]{"default", "workbuddy", "qwenoffice", "dumate"}) {
            assertTrue(ModeIsolation.visible(selected, stored));
        }
        assertTrue(ModeIsolation.ownsSession(stored));
    }
}
