package io.github.aicybridge.hook;

import java.util.concurrent.TimeUnit;
import org.junit.Test;
import static org.junit.Assert.*;

public class NativeStreamTimeoutsTest {
    private static final class Profile {
        final long a, b, c;

        Profile(long connect, long read, long write) {
            a = connect;
            b = read;
            c = write;
        }
    }

    private static final class Builder {
        long connect = 10_000, read = 10_000, write = 10_000;

        public void b(long value, TimeUnit unit) { connect = unit.toMillis(value); }
        public void d(long value, TimeUnit unit) { read = unit.toMillis(value); }
        public void e(long value, TimeUnit unit) { write = unit.toMillis(value); }
    }

    @Test public void streamingClientUsesProfileConnectAndWriteWithLongerIdleRead() throws Throwable {
        Builder builder = new Builder();
        new NativeStreamTimeouts(Profile.class, Builder.class).apply(new Profile(15_000, 60_000, 30_000), builder);
        assertEquals(15_000, builder.connect);
        assertEquals(120_000, builder.read);
        assertEquals(30_000, builder.write);
    }

    @Test public void longerOrUnlimitedReadPolicySurvivesConversionToOkHttp() throws Throwable {
        NativeStreamTimeouts timeouts = new NativeStreamTimeouts(Profile.class, Builder.class);
        Builder builder = new Builder();
        timeouts.apply(new Profile(10_000, 240_000, 30_000), builder);
        assertEquals(240_000, builder.read);
        timeouts.apply(new Profile(10_000, Long.MAX_VALUE, 30_000), builder);
        assertEquals(0, builder.read);
    }

    @Test public void invalidTimeoutIsRejectedBeforeTheBuilderIsChanged() throws Exception {
        Builder builder = new Builder();
        NativeStreamTimeouts timeouts = new NativeStreamTimeouts(Profile.class, Builder.class);
        assertThrows(IllegalArgumentException.class, () -> timeouts.apply(new Profile(15_000, 60_000, -1), builder));
        assertEquals(10_000, builder.connect);
        assertEquals(10_000, builder.read);
        assertEquals(10_000, builder.write);
    }
}
