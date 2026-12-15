# Test report

## Software checks

- Source review: Android manifest, Kotlin sources, Gradle configuration and README included.
- Unit tests added for frame length/header, mark/space bit timings and 32-bit range validation.
- Execution status: not run in this environment because Android SDK and Gradle are not installed.

## Hardware checks

Not performed. No Android handset with an IR emitter or physical LG television was available in the build environment.

| Test | Status |
|---|---|
| App install/launch on Android | Not run |
| IR hardware detection | Not run |
| Power / mute / volume / channel | Not run |
| Navigation / OK / Home / Back | Not run |
| Input / HDMI | Not run |
| Color and media keys | Not run |
| Offline operation | No network permission or network dependency in source; runtime test not run |
| LG TV models tested | None |

Fill in device and TV model numbers and test results before claiming compatibility or publishing a release.
