#!/usr/bin/env python3
"""Exercise callback adapters against a separate real Kotlin class loader."""
import os
from pathlib import Path
import subprocess
import tempfile
import unittest
from generate_mode_bridge import callback_class


class ModeBridgeGeneratorTest(unittest.TestCase):
    def test_native_kotlin_identity_arity_arguments_and_exception_identity(self):
        cache = Path(os.environ.get('GRADLE_USER_HOME', Path.home() / '.gradle'))
        jars = sorted(cache.glob('caches/modules-2/files-2.1/org.jetbrains.kotlin/kotlin-stdlib/*/*/*.jar'))
        module = next(p for p in jars if '/2.4.21/' in str(p))
        host = next((p for p in jars if '/2.2.' in str(p)), module)
        with tempfile.TemporaryDirectory(prefix='aicy-mode-bridge-') as directory:
            root = Path(directory)
            for arity in [1, 3]:
                (root / ('ModeFunction' + str(arity) + '.class')).write_bytes(callback_class(
                    'io/github/aicybridge/nativebridge/ModeFunction' + str(arity), arity, arity == 1))
            (root / 'ModeHarness.java').write_text('''
import java.net.*;
import java.nio.file.*;
import java.lang.reflect.*;
import java.io.IOException;
public class ModeHarness extends ClassLoader {
    ModeHarness(ClassLoader parent) { super(parent); }
    Class<?> define(int arity, Path root) throws Exception {
        byte[] data = Files.readAllBytes(root.resolve("ModeFunction" + arity + ".class"));
        return defineClass("io.github.aicybridge.nativebridge.ModeFunction" + arity, data, 0, data.length);
    }
    public static void main(String[] args) throws Exception {
        URLClassLoader host = new URLClassLoader(new URL[]{Path.of(args[0]).toUri().toURL()}, ClassLoader.getPlatformClassLoader());
        ModeHarness loader = new ModeHarness(host);
        Path root = Path.of(args[1]);
        for (int arity : new int[]{1, 3}) {
            Class<?> type = loader.define(arity, root);
            Class<?> contract = host.loadClass("kotlin.jvm.functions.Function" + arity);
            Object[] expected = arity == 1 ? new Object[]{new Object()} : new Object[]{new Object(), new Object(), new Object()};
            Object result = new Object();
            InvocationHandler handler = (self, method, values) -> {
                if (method != null || values.length != expected.length) throw new AssertionError("Wrong native callback arity");
                for (int i = 0; i < values.length; i++) if (values[i] != expected[i]) throw new AssertionError("Argument identity changed");
                return result;
            };
            Object callback = type.getConstructor(InvocationHandler.class).newInstance(handler);
            if (!contract.isInstance(callback)) throw new AssertionError("Not a host Kotlin function");
            if (Class.forName("kotlin.jvm.functions.Function" + arity).isInstance(callback)) throw new AssertionError("Leaked module Kotlin identity");
            String parent = arity == 1 ? "kotlin.jvm.internal.FunctionReferenceImpl" : "kotlin.coroutines.jvm.internal.SuspendLambda";
            if (!host.loadClass(parent).isInstance(callback)) throw new AssertionError("Native provider cast would fail");
            if (!type.getMethod("getArity").invoke(callback).equals(arity)) throw new AssertionError("Wrong Kotlin arity");
            Class<?>[] parameters = new Class<?>[arity]; java.util.Arrays.fill(parameters, Object.class);
            Method invoke = type.getMethod("invoke", parameters);
            if (invoke.invoke(callback, expected) != result) throw new AssertionError("Return identity changed");
            IOException original = new IOException("Own test failure");
            callback = type.getConstructor(InvocationHandler.class).newInstance((InvocationHandler) (self, method, values) -> { throw original; });
            try { invoke.invoke(callback, expected); throw new AssertionError("Failure swallowed"); }
            catch (InvocationTargetException failure) { if (failure.getCause() != original) throw new AssertionError("Callback failure wrapped", failure); }
        }
        System.out.println("Native Kotlin function casts, arity, argument identity and checked exceptions verified");
    }
}
''')
            java = Path(os.environ.get('JAVA_HOME', '/usr')) / 'bin'
            subprocess.run([str(java / 'javac'), str(root / 'ModeHarness.java')], check=True)
            subprocess.run([str(java / 'java'), '-cp', str(root) + os.pathsep + str(module), 'ModeHarness', str(host), str(root)], check=True)


if __name__ == '__main__':
    unittest.main()
