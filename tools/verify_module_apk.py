#!/usr/bin/env python3
"""Check API102 packaging and ensure framework/vendor implementations are not bundled."""
import argparse
import base64
import hashlib
import os
from pathlib import Path
import re
import shutil
import struct
import subprocess
import zipfile
import zlib
from inspect_dex import Dex


def verify_bridge_integrity(data):
    assert struct.unpack_from('<I', data, 8)[0] == zlib.adler32(data[12:]) & 0xffffffff
    assert data[12:32] == hashlib.sha1(data[32:]).digest()
    return Dex(data)


def verify_logging_bridge(data, modern=False):
    dex = verify_bridge_integrity(data)
    own = 'Lio/github/aicybridge/nativebridge/HttpLogInterceptor' + ('132' if modern else '') + ';'
    classes = list(dex.classes(['L']))
    assert len(classes) == 1 and classes[0]['class'] == own, 'Embedded bridge must contain only our concrete interceptor'
    assert {(x['name'], x['descriptor']) for x in classes[0]['methods']} == {
        ('<init>', '(Ljava/lang/reflect/InvocationHandler;)V'),
        ('intercept', '(Lei/L;)Lei/g0;' if modern else '(Lbi/M;)Lbi/h0;')}
    assert {x[0] for x in dex.methods} <= {own, 'Ljava/lang/Object;', 'Ljava/lang/reflect/InvocationHandler;'}
    offset = dex.u32(100)
    interfaces = dex.u32(offset + 12)
    assert dex.u32(interfaces) == 1
    assert dex.types[struct.unpack_from('<H', data, interfaces + 4)[0]] == ('Lei/M;' if modern else 'Lbi/N;')
    position = dex.u32(offset + 24)
    counts = []
    for _ in range(4):
        value, position = dex.uleb(position); counts.append(value)
    for count in counts[:2]:
        for _ in range(count):
            _, position = dex.uleb(position); _, position = dex.uleb(position)
    for count in counts[2:]:
        method = 0
        for _ in range(count):
            delta, position = dex.uleb(position); method += delta
            _, position = dex.uleb(position)
            code, position = dex.uleb(position)
            assert struct.unpack_from('<H', data, code + 6)[0] == 0, 'Bridge must not wrap native exceptions'


def verify_mode_bridge(data):
    dex = verify_bridge_integrity(data)
    base = 'Lio/github/aicybridge/nativebridge/ModeFunction'
    expected = {base + str(arity) + ';' for arity in (1, 3)}
    classes = list(dex.classes(['L']))
    assert {item['class'] for item in classes} == expected, 'Only our two Kotlin callback adapters may be embedded'
    parents = {1: 'Lkotlin/jvm/internal/FunctionReferenceImpl;',
               3: 'Lkotlin/coroutines/jvm/internal/SuspendLambda;'}
    for index, item in enumerate(classes):
        arity = 1 if item['class'] == base + '1;' else 3
        methods = {('<init>', '(Ljava/lang/reflect/InvocationHandler;)V'),
                   ('invoke', '(' + 'Ljava/lang/Object;' * arity + ')Ljava/lang/Object;')}
        if arity == 3: methods.add(('invokeSuspend', '(Ljava/lang/Object;)Ljava/lang/Object;'))
        assert {(m['name'], m['descriptor']) for m in item['methods']} == methods
        entry = dex.u32(100) + index * 32
        assert dex.types[dex.u32(entry + 8)] == parents[arity]
        interfaces = dex.u32(entry + 12)
        assert dex.u32(interfaces) == 1
        assert dex.types[struct.unpack_from('<H', data, interfaces + 4)[0]] == 'Lkotlin/jvm/functions/Function' + str(arity) + ';'
    assert {m[0] for m in dex.methods} <= expected | set(parents.values()) | {'Ljava/lang/reflect/InvocationHandler;'}


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("apk")
    parser.add_argument("--application-id", help="Also verify manifest install identity and Provider authority")
    parser.add_argument("--aapt2", help="aapt2 executable; otherwise discover it from ANDROID_HOME")
    args = parser.parse_args()
    if args.application_id:
        aapt = args.aapt2 or shutil.which("aapt2")
        if not aapt:
            sdk = os.environ.get("ANDROID_HOME") or os.environ.get("ANDROID_SDK_ROOT")
            if sdk:
                candidate = Path(sdk) / "build-tools" / "37.0.0" / "aapt2"
                if candidate.is_file():
                    aapt = str(candidate)
        if not aapt:
            parser.error("--application-id requires aapt2; set --aapt2 or ANDROID_HOME")
        manifest = subprocess.check_output([aapt, "dump", "xmltree", args.apk,
                                            "--file", "AndroidManifest.xml"], text=True)
        package = re.search(r'\bA: package="([^"]+)"', manifest)
        authorities = re.findall(r'\bA: (?:android|http://schemas.android.com/apk/res/android):authorities\([^)]*\)="([^"]+)"', manifest)
        assert package and package.group(1) == args.application_id, "Unexpected manifest application ID"
        assert authorities.count(args.application_id + ".settings") == 1, "Missing or duplicate settings Provider"
        assert all(x.startswith(args.application_id + ".") for x in authorities), "Provider must use this install identity"
        print("Verified application ID and Provider authority:", args.application_id)
    with zipfile.ZipFile(args.apk) as archive:
        base = "META-INF/xposed/"
        assert archive.read(base + "java_init.list").decode().strip() == "io.github.aicybridge.hook.BridgeModule"
        assert archive.read(base + "scope.list").decode().strip() == "com.meizu.voiceassistant"
        properties = dict(line.split("=", 1) for line in archive.read(base + "module.prop").decode().splitlines()
                          if line and not line.startswith("#"))
        assert properties["minApiVersion"] == "102"
        assert properties["targetApiVersion"] == "102"
        assert properties["staticScope"] == "true"
        assert properties["autoHotReload"] == "false"
        classes = set()
        embedded = set()
        settings_uris = set()
        for name in archive.namelist():
            if name.startswith("classes") and name.endswith(".dex") and "/" not in name:
                dex = Dex(archive.read(name))
                classes.update(c["class"] for c in dex.classes(["L"]))
                embedded.update(x for x in dex.strings if x.startswith('ZGV4CjA'))
                settings_uris.update(x for x in dex.strings if x.startswith('content://') and x.endswith('.settings'))
        if args.application_id:
            assert settings_uris == {'content://' + args.application_id + '.settings'}, 'Runtime config/log clients must use the manifest Provider'
        assert "Lio/github/aicybridge/hook/BridgeModule;" in classes
        assert "Lio/github/aicybridge/hook/AicyHooks;" in classes
        assert not any(c.startswith("Lio/github/libxposed/") for c in classes), "Framework API must be compileOnly"
        assert not any(c.startswith("Lcom/flyme/") for c in classes), "Vendor implementations must not be bundled"
        assert not any(c.startswith(("Lbi/", "Lei/")) for c in classes), "Native OkHttp contracts must come from the target"
        if 'Lio/github/aicybridge/hook/NativeRequestLogging;' in classes:
            assert 'Lio/github/aicybridge/hook/NativeLogBridge;' not in classes, 'Direct request logging must not load the old dynamic bridge'
            assert not embedded, 'The current request logger does not inject DEX'
        if 'Lio/github/aicybridge/hook/NativeLogBridge;' in classes:
            expected = {'Lio/github/aicybridge/nativebridge/HttpLogInterceptor;'}
            if 'Lio/github/aicybridge/hook/NativeLogBridge132;' in classes:
                expected.add('Lio/github/aicybridge/nativebridge/HttpLogInterceptor132;')
            if 'Lio/github/aicybridge/hook/NativeModeBridge;' in classes:
                expected.add('Lio/github/aicybridge/nativebridge/ModeFunction1;')
            actual = set()
            for encoded in embedded:
                data = base64.b64decode(encoded, validate=True)
                names = {c['class'] for c in Dex(data).classes(['L'])}
                if 'Lio/github/aicybridge/nativebridge/ModeFunction1;' in names:
                    verify_mode_bridge(data)
                    actual.add('Lio/github/aicybridge/nativebridge/ModeFunction1;')
                else:
                    modern = 'Lio/github/aicybridge/nativebridge/HttpLogInterceptor132;' in names
                    verify_logging_bridge(data, modern)
                    actual.update(names)
            assert actual == expected and len(embedded) == len(expected), 'Missing, duplicate or unexpected embedded callback bridge'
    print("Verified API102 metadata, scope, entry classes and compileOnly packaging")
    print("APK classes:", len(classes))
    if embedded: print('Verified module-owned callback bridges:', len(embedded), 'DEX blobs; no vendor or Kotlin implementations bundled')


if __name__ == "__main__":
    main()
