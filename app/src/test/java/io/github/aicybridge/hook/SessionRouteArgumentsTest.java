package io.github.aicybridge.hook;

import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class SessionRouteArgumentsTest {
    static final class Session {
        final String a = "native system prompt", c = "chat", d = "conversation";
        final Object b = new Object(), h = new Object();
        final Map<String, String> e = Map.of("existing", "metadata");
        final int f = 80, g = 20;
    }
    @Test public void createsOwnedSessionWithoutChangingDefaultSceneLimitsOrPersistence() throws Exception {
        Session original = new Session();
        Object[] copied = SessionRouteArguments.custom(original);
        assertEquals(8, copied.length);
        assertEquals(original.a, copied[0]); assertSame(original.b, copied[1]);
        assertEquals(ModeIsolation.SESSION_CHANNEL, copied[2]); assertEquals(original.d, copied[3]);
        assertEquals(original.f, copied[5]); assertEquals(original.g, copied[6]); assertSame(original.h, copied[7]);
        Map<?, ?> metadata = (Map<?, ?>) copied[4];
        assertEquals("metadata", metadata.get("existing"));
        assertTrue(ModeIsolation.ownsConfig(copied[2], metadata));
    }
    @Test public void originalAndCustomSessionsDoNotShareMutableMetadataOrStoreCredentials() throws Exception {
        Session original = new Session();
        Object[] first = SessionRouteArguments.custom(original), second = SessionRouteArguments.custom(original);
        assertNotSame(original.e, first[4]); assertNotSame(first[4], second[4]);
        assertEquals(Map.of("existing", "metadata"), original.e);
        assertEquals("chat", original.c);
        Map<?, ?> metadata = (Map<?, ?>) first[4];
        assertEquals(2, metadata.size());
        assertFalse(metadata.containsKey("api_key")); assertFalse(metadata.containsKey("base_url"));
    }
}
