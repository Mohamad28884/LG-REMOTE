# Infrared protocol notes

## Android transport

The app accesses `android.hardware.ConsumerIrManager`, checks `PackageManager.FEATURE_CONSUMER_IR`, calls `hasIrEmitter()`, and queries carrier-frequency ranges. `transmit(frequencyHz, pattern)` takes an alternating mark/space array in microseconds. The Android API documents a maximum transmission pattern length below two seconds. The app sends a single frame per key press and does not emulate a long press or repeat train.

## Included frame encoder

The implemented profile uses common LG 32-bit NEC-style handset frames and a 38,000 Hz carrier:

| Element | Timing |
|---|---:|
| Header mark | 9,000 μs |
| Header space | 4,500 μs |
| Bit mark | 560 μs |
| Zero space | 560 μs |
| One space | 1,690 μs |
| Stop mark | 560 μs |

The 32-bit values are transmitted most-significant bit first, with no byte swapping in the encoder. Example commonly published values: power `20DF10EF`, input `20DFD02F`, volume up `20DF40BF`, volume down `20DFC03F`, channel up `20DF00FF`, channel down `20DF807F`, and OK `20DF22DD`.

## Compatibility and evidence

IR commands can vary across LG product families, handset generations, regional models and device subsystems. The included codes are a common profile gathered from a public community code list and have not been tested against a physical TV in this delivery. A code that works for one TV does not certify the rest. Capture or verify the code set for each target model and add a separate profile as needed. Direct HDMI commands are not included because input-selection behavior is model-dependent.

## Sources

- Android `ConsumerIrManager` API: https://developer.android.com/reference/android/hardware/ConsumerIrManager
- Community list of commonly used LG IR values: https://gist.github.com/francis2110/8f69843dd57ae07dce80
