#!/usr/bin/env python3
"""Verify the complete Aicy 13.2.0 mode/Agent/transport reflection contract."""
import argparse
import hashlib
import json
from pathlib import Path
import re
import zipfile
from inspect_dex import Dex

SHA256 = '07717cd71e6a2ff9cdba8be4557efb00851094f33b9a0d4bac824addd335c750'


def verify(apk):
    constructors = {
        'com.flyme.agentos.app.common.workmode.S': 6,
        'com.flyme.agentos.app.phone.workmode.h': 5,
        'com.flyme.agentos.app.common.workmode.Q': 4,
        'com.flyme.agentos.app.common.workmode.U': 2,
        'com.flyme.agentos.app.phone.workmode.di.f': 9,
        'com.flyme.agentos.app.phone.workmode.i': 3,
        'com.flyme.agentos.backend.L0': 13,
        'com.flyme.agentos.backend.w': 3,
        'com.flyme.agentos.backend.x': 5,
        'com.flyme.agentos.backend.t': 2,
        'com.flyme.agentos.backend.p': 2,
        'com.flyme.agentos.backend.z': 2,
        'com.flyme.agentos.backend.BackendException': 2,
        'com.flyme.agentos.session.G': 8,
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
        'com.flyme.agentos.app.phone.workmode.h': [('B', '(Ljava/lang/String;Ljava/lang/String;Lkotlin/coroutines/jvm/internal/ContinuationImpl;)Ljava/lang/Object;')],
        'com.flyme.agentos.app.phone.workmode.di.WorkModeModuleKt$workModeModule$1$4$1': [
            ('invoke', '(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;'),
            ('invoke', '(Ljava/lang/String;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;'),
        ],
        'com.flyme.agentos.app.common.profile.a': [('a', '(Ljava/lang/String;)Lcom/flyme/agentos/app/common/profile/AgentChannel;')],
        'com.flyme.agentos.app.common.profile.AgentChannel': [('getSessionChannel', '()Ljava/lang/String;')],
        'com.flyme.agentos.backend.L0': [
            ('I', '(Lcom/flyme/agentos/session/persistence/Q;)Z'),
            ('L', '(Lcom/flyme/agentos/session/L;Lkotlin/coroutines/jvm/internal/ContinuationImpl;)Ljava/lang/Object;'),
            ('T', '(Lcom/flyme/agentos/backend/L;Lkotlin/coroutines/jvm/internal/ContinuationImpl;)Ljava/lang/Object;'),
        ],
        'com.flyme.agentos.session.v': [('A', '(Lcom/flyme/agentos/session/persistence/Q;Lkotlin/coroutines/jvm/internal/ContinuationImpl;)Ljava/lang/Object;')],
        'com.flyme.agentos.agent.domain.di.g': [('invoke', '(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;')],
        'G9.c': [('M', '(Ljava/io/OutputStream;Lc7/i;Z)V')],
        'io.ktor.client.f': [('a', '(Lkotlin/jvm/functions/Function1;)Lio/ktor/client/b;')],
        'ei.T': [('a', '(Lei/M;)V'), ('b', '(JLjava/util/concurrent/TimeUnit;)V'),
                 ('d', '(JLjava/util/concurrent/TimeUnit;)V'), ('e', '(JLjava/util/concurrent/TimeUnit;)V')],
        'ei.M': [('intercept', '(Lei/L;)Lei/g0;')],
        'ei.L': [('request', '()Lei/X;'), ('proceed', '(Lei/X;)Lei/g0;'), ('call', '()Lei/m;')],
        'ei.m': [('isCanceled', '()Z')],
        'kotlinx.coroutines.flow.j': [('c', '(Ljava/lang/Object;)Lkotlinx/coroutines/flow/X0;')],
        'kotlinx.coroutines.flow.X0': [('setValue', '(Ljava/lang/Object;)V')],
        'kotlin.jvm.internal.FunctionReferenceImpl': [('<init>', '(ILjava/lang/Class;Ljava/lang/String;Ljava/lang/String;I)V')],
        'kotlin.coroutines.jvm.internal.SuspendLambda': [('<init>', '(I)V')],
    }
    fields = {
        'com.flyme.agentos.app.common.workmode.S': ['e'],
        'com.flyme.agentos.app.phone.workmode.h': ['a', 'e', 'g'],
        'com.flyme.agentos.app.phone.workmode.di.f': ['a'],
        'com.flyme.agentos.app.common.profile.AgentChannel': ['PHONE_CHAT', 'FLOATING'],
        'com.flyme.agentos.backend.L0': list('abcdefghijkl'),
        'com.flyme.agentos.backend.q': ['a'],
        'com.flyme.agentos.backend.w': ['a', 'b'],
        'com.flyme.agentos.backend.x': ['a', 'c', 'd', 'e'],
        'com.flyme.agentos.backend.L': ['a'],
        'com.flyme.agentos.session.G': list('abcdefgh'),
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
        'io.ktor.client.d': ['d', 'e'],
        'io.ktor.client.engine.okhttp.c': ['a'],
        'ei.T': ['i', 'j'], 'ei.g0': ['d'],
        'kotlin.jvm.internal.CallableReference': ['receiver'],
    }
    extras = {'com.flyme.agentos.app.common.ui.components.q', 'com.flyme.agentos.session.L',
              'com.flyme.agentos.llm.impl.routing.LlmBindings$LlmClientBinding$delegateSlot$2',
              'com.flyme.agentos.agent.core.context.compression.k', 'com.flyme.agentos.agent.core.loop.assembly.d',
              'com.flyme.agentos.agent.domain.memory.M1', 'com.flyme.agentos.agent.domain.memory.S0',
              'com.flyme.agentos.agent.domain.memory.d1'}
    names = set(constructors) | set(methods) | set(fields) | extras
    wanted = {'L' + x.replace('.', '/') + ';': x for x in names}
    actual = {}
    digest = hashlib.sha256()
    with Path(apk).open('rb') as source:
        for data in iter(lambda: source.read(1024 * 1024), b''): digest.update(data)
    assert digest.hexdigest() == SHA256, 'Different Aicy APK; re-audit this version before enabling hooks'
    with zipfile.ZipFile(apk) as archive:
        for name in archive.namelist():
            if re.fullmatch(r'classes\d*\.dex', name):
                for item in Dex(archive.read(name)).classes(list(wanted)):
                    if item['class'] in wanted: actual[wanted[item['class']]] = item
    for name in names: assert name in actual, 'Missing native type: ' + name
    for name, count in constructors.items():
        found = [m for m in actual[name]['methods'] if m['name'] == '<init>' and len(re.findall(r'\[*L[^;]+;|\[*[ZBCSIJFD]', m['descriptor'].split(')')[0])) == count]
        assert found, 'Native constructor shape: ' + name
        if name in {'com.flyme.agentos.backend.L0', 'com.flyme.agentos.agent.core.loop.P',
                    'com.flyme.agentos.app.common.workmode.S', 'com.flyme.agentos.app.phone.workmode.h',
                    'com.flyme.agentos.llm.impl.openai.k'}:
            assert len(found) == 1, 'Ambiguous native constructor: ' + name
    for name, required in methods.items():
        available = {(m['name'], m['descriptor']) for m in actual[name]['methods']}
        for item in required: assert item in available, 'Native method changed: ' + name + '.' + item[0]
    for name, required in fields.items():
        available = {f['name'] for f in actual[name]['fields']}
        for field in required: assert field in available, 'Native field changed: ' + name + '.' + field
    print(json.dumps({'apk_sha256': digest.hexdigest(), 'native_classes_verified': len(names),
                      'version': '13.2.0 / 13002000', 'signature_sha256': '94153299d67ab1b37a39ed5fe17e893df87084fb129077be51863bcbd9132336'}))


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('apk')
    verify(parser.parse_args().apk)
