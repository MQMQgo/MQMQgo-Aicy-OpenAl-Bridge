package io.github.aicybridge.hook;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.concurrent.TimeUnit;
import io.github.aicybridge.core.OpenAiClient;

/** Applies Aicy 13.2.0's streaming timeout profile to its own OkHttp builder. */
final class NativeStreamTimeouts {
    private final Field connect, read, write;
    private final Method setConnect, setRead, setWrite;

    NativeStreamTimeouts(Class<?> timeoutConfig, Class<?> builder) throws ReflectiveOperationException {
        connect = requireLong(timeoutConfig, "a");
        read = requireLong(timeoutConfig, "b");
        write = requireLong(timeoutConfig, "c");
        setConnect = requireSetter(builder, "b");
        setRead = requireSetter(builder, "d");
        setWrite = requireSetter(builder, "e");
    }

    void apply(Object profile, Object builder) throws Throwable {
        long connectMs = socketMillis(connect.getLong(profile));
        long readMs = socketMillis(read.getLong(profile));
        long writeMs = socketMillis(write.getLong(profile));
        if (readMs != 0) readMs = Math.max(readMs, OpenAiClient.DEFAULT_READ_TIMEOUT_MILLIS);
        try {
            setConnect.invoke(builder, connectMs, TimeUnit.MILLISECONDS);
            setRead.invoke(builder, readMs, TimeUnit.MILLISECONDS);
            setWrite.invoke(builder, writeMs, TimeUnit.MILLISECONDS);
        } catch (InvocationTargetException error) {
            throw error.getCause();
        }
    }

    private static long socketMillis(long value) {
        // OkHttp uses zero for unlimited; Ktor's timeout configuration can use MAX_VALUE.
        if (value == Long.MAX_VALUE) return 0;
        if (value < 0 || value > Integer.MAX_VALUE) throw new IllegalArgumentException("Invalid native timeout");
        return value;
    }

    private static Field requireLong(Class<?> type, String name) throws ReflectiveOperationException {
        Field field = type.getDeclaredField(name);
        if (field.getType() != long.class) throw new NoSuchFieldException("Native timeout type changed: " + name);
        field.setAccessible(true);
        return field;
    }

    private static Method requireSetter(Class<?> builder, String name) throws ReflectiveOperationException {
        Method method = builder.getDeclaredMethod(name, long.class, TimeUnit.class);
        if (method.getReturnType() != void.class) throw new NoSuchMethodException("Native timeout setter changed: " + name);
        method.setAccessible(true);
        return method;
    }
}
