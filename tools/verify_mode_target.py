#!/usr/bin/env python3
"""Check the mode, Agent, and transport contracts for the supplied Aicy APK."""
import argparse
import hashlib
import json
from pathlib import Path
import re
import zipfile
from inspect_dex import Dex

SUPPORTED_APKS = {
    '07717cd71e6a2ff9cdba8be4557efb00851094f33b9a0d4bac824addd335c750': ('13.2.0', 13002000),
    '87160346af6add4f310ec759126d6b19c04a947a3acf2188f0ec23223d100dd7': ('13.2.1', 13002001),
}


def verify(apk):
    with Path(apk).open('rb') as source:
        digest = hashlib.sha256()
        for data in iter(lambda: source.read(1024 * 1024), b''):
            digest.update(data)
    sha256 = digest.hexdigest()
    assert sha256 in SUPPORTED_APKS, 'Different Aicy APK; re-audit this version before enabling hooks'
    version, version_code = SUPPORTED_APKS[sha256]
    updated = version_code == 13002001
    registry = 'com.flyme.agentos.app.common.workmode.' + ('T' if updated else 'S')
    provider = 'com.flyme.agentos.app.common.workmode.' + ('S' if updated else 'Q')
    policy = 'com.flyme.agentos.app.common.workmode.' + ('V' if updated else 'U')
    session = 'com.flyme.agentos.session.' + ('H' if updated else 'G')
    history = 'com.flyme.agentos.session.' + ('M' if updated else 'L')
    failure = 'com.flyme.agentos.backend.' + ('A' if updated else 'z')
    factory = 'io.ktor.client.' + ('e' if updated else 'f')
    client_config = 'io.ktor.client.' + ('c' if updated else 'd')
    center = 'com.flyme.agentos.app.phone.workmode.h'
    backend = 'com.flyme.agentos.backend.L0'
    channel = 'com.flyme.agentos.app.phone.workmode.i'
    descriptor = lambda name: 'L' + name.replace('.', '/') + ';'
    continuation = 'Lkotlin/coroutines/jvm/internal/ContinuationImpl;'
    constructors = {
        registry: 6,
        center: 5,
        provider: 4,
        policy: 2,
        'com.flyme.agentos.app.phone.workmode.di.f': 9,
        channel: 2 if updated else 3,
        backend: 13,
        'com.flyme.agentos.backend.w': 3,
        'com.flyme.agentos.backend.x': 5,
        'com.flyme.agentos.backend.t': 2,
        'com.flyme.agentos.backend.p': 2,
        failure: 2,
        'com.flyme.agentos.backend.BackendException': 2,
        session: 8,
        'com.flyme.agentos.session.persistence.Q': 10,
        'com.flyme.agentos.session.title.a': 4,
        'com.flyme.agentos.agent.core.loop.P': 35,
        'com.flyme.agentos.llm.impl.routing.m': 5,
        'com.flyme.agentos.llm.impl.routing.l': 3,
        'com.flyme.agentos.llm.impl.routing.k': 1,
        'com.flyme.agentos.llm.impl.openai.k': 7,
        'F6.K': 9, 'F6.Q': 2, 'kotlinx.coroutines.flow.K0': 1,
    }
    methods = {
        'com.flyme.agentos.app.phone.workmode.viewmodel.a': [('j', '(Ljava/lang/String;Ljava/lang/String;Lkotlin/coroutines/jvm/internal/ContinuationImpl;)Ljava/lang/Object;')],
        center: [('C' if updated else 'B', f'(Ljava/lang/String;Ljava/lang/String;{continuation})Ljava/lang/Object;')],
        'com.flyme.agentos.app.phone.workmode.di.WorkModeModuleKt$workModeModule$1$4$1': [
            ('invoke', '(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;'),
            ('invoke', '(Ljava/lang/String;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;'),
        ],
        'com.flyme.agentos.app.common.profile.a': [('a', '(Ljava/lang/String;)Lcom/flyme/agentos/app/common/profile/AgentChannel;')],
        'com.flyme.agentos.app.common.profile.AgentChannel': [('getSessionChannel', '()Ljava/lang/String;')],
        backend: [
            ('H' if updated else 'I', '(Lcom/flyme/agentos/session/persistence/Q;)Z'),
            ('K' if updated else 'L', f'({descriptor(history)}{continuation})Ljava/lang/Object;'),
            ('S' if updated else 'T', f'(Lcom/flyme/agentos/backend/L;{continuation})Ljava/lang/Object;'),
            ('getDescriptor', '()Lcom/flyme/agentos/backend/x;'),
        ],
        'com.flyme.agentos.session.v': [('A', '(Lcom/flyme/agentos/session/persistence/Q;Lkotlin/coroutines/jvm/internal/ContinuationImpl;)Ljava/lang/Object;')],
        'com.flyme.agentos.agent.domain.di.g': [('invoke', '(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;')],
        'G9.c': [('M', '(Ljava/io/OutputStream;Lc7/i;Z)V')],
        factory: [('a', '(Lkotlin/jvm/functions/Function1;)Lio/ktor/client/b;')],
        'io.ktor.client.b': [('close', '()V')],
        'ei.T': [('a', '(Lei/M;)V'), ('b', '(JLjava/util/concurrent/TimeUnit;)V'),
                 ('d', '(JLjava/util/concurrent/TimeUnit;)V'), ('e', '(JLjava/util/concurrent/TimeUnit;)V')],
        'ei.M': [('intercept', '(Lei/L;)Lei/g0;')],
        'ei.L': [('request', '()Lei/X;'), ('proceed', '(Lei/X;)Lei/g0;'), ('call', '()Lei/m;')],
        'ei.m': [('isCanceled', '()Z')],
        'kotlinx.coroutines.flow.j': [('c', '(Ljava/lang/Object;)Lkotlinx/coroutines/flow/X0;')],
        'kotlinx.coroutines.flow.X0': [('setValue', '(Ljava/lang/Object;)V')],
        'kotlin.jvm.internal.FunctionReferenceImpl': [('<init>', '(ILjava/lang/Class;Ljava/lang/String;Ljava/lang/String;I)V')],
        'kotlin.coroutines.jvm.internal.SuspendLambda': [('<init>', '(I)V')],
        'com.flyme.agentos.app.common.ui.components.q': [
            ('b', '(Ljava/lang/String;Ljava/lang/String;ZZLkotlin/jvm/functions/Function0;Landroidx/compose/runtime/internal/m;ZLandroidx/compose/runtime/m;II)V'),
        ],
    }
    if updated:
        methods[center].extend([('l', '()Ljava/lang/String;'), ('y', '()Z')])
    else:
        methods[center].append(('x', '()Z'))
    fields = {
        registry: ['e'],
        center: ['a', 'd', 'e', 'g'],
        'com.flyme.agentos.app.phone.workmode.di.f': ['a'],
        'com.flyme.agentos.app.common.profile.AgentChannel': ['PHONE_CHAT', 'FLOATING'],
        backend: list('abcdefghijkl'),
        'com.flyme.agentos.backend.r': ['a'],
        'com.flyme.agentos.backend.w': ['a', 'b'],
        'com.flyme.agentos.backend.x': ['a', 'c', 'd', 'e'],
        'com.flyme.agentos.backend.L': ['a'],
        session: list('abcdefgh'),
        'com.flyme.agentos.session.persistence.Q': list('abcdefghij'),
        'com.flyme.agentos.session.title.a': list('abcd'),
        'com.flyme.agentos.llm.impl.routing.k': ['a'],
        'com.flyme.agentos.llm.impl.routing.l': ['a', 'b', 'd', 'e'],
        'com.flyme.agentos.llm.impl.routing.m': ['j'],
        'com.flyme.agentos.llm.impl.routing.o': ['c'],
        'com.flyme.agentos.core.network.l': ['a', 'b', 'c'],
        'oc.b': ['d', 'e'],
        'F6.K': list('abefghi'),
        'G9.c': ['b'],
        client_config: ['d', 'e'],
        'io.ktor.client.engine.okhttp.c': ['a'],
        'ei.T': ['i', 'j'], 'ei.g0': ['d'],
        'kotlin.jvm.internal.CallableReference': ['receiver'],
    }
    extras = {history,
              'com.flyme.agentos.llm.impl.routing.LlmBindings$LlmClientBinding$delegateSlot$2',
              'com.flyme.agentos.agent.core.context.compression.k', 'com.flyme.agentos.agent.core.loop.assembly.d',
              'com.flyme.agentos.agent.domain.memory.M1', 'com.flyme.agentos.agent.domain.memory.S0',
              'com.flyme.agentos.agent.domain.memory.d1'}
    names = set(constructors) | set(methods) | set(fields) | extras
    wanted = {descriptor(x): x for x in names}
    actual = {}
    with zipfile.ZipFile(apk) as archive:
        for name in archive.namelist():
            if re.fullmatch(r'classes\d*\.dex', name):
                for item in Dex(archive.read(name)).classes(list(wanted)):
                    if item['class'] in wanted: actual[wanted[item['class']]] = item
    for name in names: assert name in actual, 'Missing native type: ' + name
    for name, count in constructors.items():
        found = [m for m in actual[name]['methods'] if m['name'] == '<init>' and len(re.findall(r'\[*L[^;]+;|\[*[ZBCSIJFD]', m['descriptor'].split(')')[0])) == count]
        assert found, 'Native constructor shape: ' + name
        if name in {backend, 'com.flyme.agentos.agent.core.loop.P', registry, center,
                    'com.flyme.agentos.llm.impl.openai.k'}:
            assert len(found) == 1, 'Ambiguous native constructor: ' + name
    for name, required in methods.items():
        available = {(m['name'], m['descriptor']) for m in actual[name]['methods']}
        for item in required: assert item in available, 'Native method changed: ' + name + '.' + item[0]
    for name, required in fields.items():
        available = {f['name'] for f in actual[name]['fields']}
        for field in required: assert field in available, 'Native field changed: ' + name + '.' + field
    native_field = lambda name, field: next(f for f in actual[name]['fields'] if f['name'] == field)
    assert native_field(center, 'd')['type'] == descriptor(registry)
    assert native_field(registry, 'e')['type'] == 'Ljava/util/Map;'
    assert native_field(client_config, 'd')['type'] == 'Lkotlin/jvm/functions/Function1;'
    assert native_field(client_config, 'e')['type'] == 'Z'
    assert native_field('com.flyme.agentos.backend.r', 'a')['access'] & 8
    assert all(native_field('com.flyme.agentos.core.network.l', name)['type'] == 'J' for name in 'abc')
    expected_channel = '(Ljava/lang/String;Ljava/lang/String;' + ('' if updated else 'Z') + ')V'
    assert any(m['name'] == '<init>' and m['descriptor'] == expected_channel for m in actual[channel]['methods'])
    print(json.dumps({'apk_sha256': sha256, 'native_classes_verified': len(names),
                      'version': f'{version} / {version_code}', 'signature_sha256': '94153299d67ab1b37a39ed5fe17e893df87084fb129077be51863bcbd9132336'}))


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('apk')
    verify(parser.parse_args().apk)
