# Third-party voice and runtime notices

Beanie bundles the following offline speech components:

| Component | Source | License |
|---|---|---|
| sherpa-onnx Android runtime 1.13.2 | [Release](https://github.com/k2-fsa/sherpa-onnx/releases/tag/v1.13.2) · [Source](https://github.com/k2-fsa/sherpa-onnx/tree/v1.13.2) | Apache-2.0; see `licenses/sherpa-onnx-LICENSE.txt` |
| Piper Amy, US English female, medium-int8 | [Model bundle](https://github.com/k2-fsa/sherpa-onnx/releases/download/tts-models/vits-piper-en_US-amy-medium-int8.tar.bz2) | Model labeled MIT in upstream metadata; Amy voice data from [MycroftAI Mimic3](https://github.com/MycroftAI/mimic3-voices) is CC-BY-SA-4.0; see `licenses/Piper-MIT.txt`, `licenses/Mimic3-CC-BY-SA-4.0.txt`, and bundled model card |
| Piper Joe, US English male, medium-int8 | [Model bundle](https://github.com/k2-fsa/sherpa-onnx/releases/download/tts-models/vits-piper-en_US-joe-medium-int8.tar.bz2) | MIT weights; CC0 training dataset per bundled model card |
| eSpeak-NG phonemizer data | Included in the Piper Amy model bundle; [Source](https://github.com/espeak-ng/espeak-ng) | GPL-3.0; see `licenses/eSpeak-NG-COPYING.txt` |

The downloaded model bundle SHA-256 digests are:

```text
Amy: bd23c0aa629eb3719448582f45ede49e8fa6a679061fed5eab16a6a6fd8e7e82
Joe: 644527f29eca0ada5595d7b6e4daf6388f5ac0c4870b4d42996a6687fcefeb37
sherpa-onnx AAR: aa5505c0ec4f8bdaee5f214a64ba3012be64f2aecc022e82a64f33392b8dd245
```

The model cards and Piper JSON metadata are included alongside the voice assets under
`app/src/main/assets/voices/piper/`. Beanie's source is licensed under GPL-3.0; see `LICENSE`.
