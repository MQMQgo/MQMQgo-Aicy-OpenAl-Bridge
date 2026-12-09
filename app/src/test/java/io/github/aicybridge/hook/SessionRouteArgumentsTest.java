package io.github.aicybridge.hook;

import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class SessionRouteArgumentsTest {
    static final class Session {
        final String a = "native system prompt", d = "conversation";
        final String c;
        final Object b = new Object(), h = new Object();
        final Map<String, String> e = Map.of("existing", "metadata");
        final int f = 80, g = 20;

        Session(String channel) { c = channel; }
    }
    @Test public void newCustomSessionsRetainTheNativeChatAndFloatingChannels() throws Exception {
        for (String channel : new String[]{"phone_chat", "floating"}) {
            Session original = new Session(channel);
            Object[] copied = SessionRouteArguments.custom(original);
            assertEquals(8, copied.length);
            assertEquals(original.a, copied[0]); assertSame(original.b, copied[1]);
            assertEquals(channel, copied[2]); assertEquals(original.d, copied[3]);
            assertEquals(original.f, copied[5]); assertEquals(original.g, copied[6]); assertSame(original.h, copied[7]);
            Map<?, ?> metadata = (Map<?, ?>) copied[4];
            assertEquals("metadata", metadata.get("existing"));
            assertTrue(ModeIsolation.ownsSession(metadata));
        }
    }
    @Test public void originalAndCustomSessionsDoNotShareMutableMetadataOrStoreCredentials() throws Exception {
        Session original = new Session("phone_chat");
        Object[] first = SessionRouteArguments.custom(original), second = SessionRouteArguments.custom(original);
        assertNotSame(original.e, first[4]); assertNotSame(first[4], second[4]);
        assertEquals(Map.of("existing", "metadata"), original.e);
        Map<?, ?> metadata = (Map<?, ?>) first[4];
        assertEquals(2, metadata.size());
        assertFalse(metadata.containsKey("api_key")); assertFalse(metadata.containsKey("base_url"));
    }

    @Test public void restoresLegacyCustomRecordsWithoutChangingTheSavedRecord() {
        Map<String, String> saved = Map.of("channel", "aicy_openai_bridge",
                ModeIsolation.METADATA_KEY, ModeIsolation.PROVIDER, "title", "Saved chat");
        Map<?, ?> main = SessionRouteArguments.restoreMetadata("MAIN", saved);
        Map<?, ?> floating = SessionRouteArguments.restoreMetadata("FLOATING", saved);
        assertEquals("phone_chat", main.get("channel"));
        assertEquals("floating", floating.get("channel"));
        assertEquals("Saved chat", main.get("title"));
        assertTrue(ModeIsolation.visible(ModeIsolation.PROVIDER, main));
        assertFalse(ModeIsolation.visible("local", main));
        assertEquals("aicy_openai_bridge", saved.get("channel"));
        assertSame(main, SessionRouteArguments.restoreMetadata("MAIN", main));

        Map<String, String> unmarked = Map.of("channel", "aicy_openai_bridge");
        assertSame(unmarked, SessionRouteArguments.restoreMetadata("MAIN", unmarked));
    }
}
