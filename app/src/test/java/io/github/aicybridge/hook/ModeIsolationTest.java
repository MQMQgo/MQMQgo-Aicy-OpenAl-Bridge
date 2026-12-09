package io.github.aicybridge.hook;

import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class ModeIsolationTest {
    @Test public void eachOriginalProviderRetainsItsOwnSessionRoute() {
        for (String provider : new String[]{"local", "workbuddy", "qwenoffice", "dumate"}) {
            assertFalse(ModeIsolation.ownsConfig(provider, Map.of()));
            assertTrue(ModeIsolation.visible(provider, provider));
        }
    }
    @Test public void channelNameAloneCannotActivateTheCustomClient() {
        assertFalse(ModeIsolation.ownsConfig(ModeIsolation.SESSION_CHANNEL, Map.of()));
        assertFalse(ModeIsolation.ownsConfig("local", Map.of("aicy_bridge_mode", ModeIsolation.PROVIDER)));
        assertTrue(ModeIsolation.ownsConfig(ModeIsolation.SESSION_CHANNEL, Map.of("aicy_bridge_mode", ModeIsolation.PROVIDER)));
    }
    @Test public void customSessionsAreNotAlsoListedAsDefaultLocalSessions() {
        assertTrue(ModeIsolation.visible(ModeIsolation.PROVIDER, ModeIsolation.SESSION_CHANNEL));
        assertFalse(ModeIsolation.visible("local", ModeIsolation.SESSION_CHANNEL));
        assertFalse(ModeIsolation.visible(ModeIsolation.PROVIDER, "chat"));
    }
    @Test public void changingTheSelectedUiModeDoesNotChangeSessionOwnership() {
        Map<String, String> stored = Map.of("aicy_bridge_mode", ModeIsolation.PROVIDER);
        for (String selected : new String[]{"default", "workbuddy", "qwenoffice", "dumate"}) {
            assertTrue(ModeIsolation.ownsConfig(ModeIsolation.SESSION_CHANNEL, stored));
            assertFalse(ModeIsolation.ownsConfig(selected, stored));
        }
    }
}
