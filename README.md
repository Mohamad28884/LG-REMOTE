# Remote Control Pro 1.1.1

Offline Android remote-control starter project written in Kotlin and Jetpack Compose. It uses Android `ConsumerIrManager`; no network permission or network connection is used.

## Features

- Dark, responsive remote UI with navigation pad, volume/channel, transport and color keys.
- Persian and English UI; language and chosen profile are stored locally.
- Compact brand-only selector for LG, SNOWA, X.VISION, GPLUS, DAEWOO, SAM, BLEST, BLANTON and DENAY.
- IR hardware detection, carrier-frequency range check and transmission error reporting.
- Extensible profiles and a 32-bit NEC-style waveform encoder.
- Unit tests for waveform construction.

## Build in Android Studio

1. Open this directory in Android Studio (Jellyfish or newer recommended).
2. Allow Gradle sync and install Android SDK Platform 35 if prompted.
3. Build with **Build > Make Project** or run `./gradlew test assembleDebug` after adding a Gradle wrapper.
4. Install `app/build/outputs/apk/debug/app-debug.apk` on a phone with a consumer IR emitter.

This delivery includes the Gradle project files but does not include the Gradle wrapper, SDK, APK or AAB. Generate release APK/AAB with Android Studio after signing configuration is added.

## IR protocol and profile notes

`LgNecProtocol` sends a standard 32-bit NEC-style frame: 38 kHz carrier, 9 ms mark, 4.5 ms space, then 32 MSB-first bits using a 560 μs mark and either 560 μs (zero) or 1690 μs (one) space, followed by a 560 μs mark. Android's `transmit()` accepts alternating mark/space durations in microseconds.

The included `LG Classic (20DF)` profile contains commonly published handset values such as power `20DF10EF`, mute `20DF906F`, volume up `20DF40BF`, navigation and color keys. These are a starting profile, not a claim of compatibility with every LG television. Some remote functions, including a dedicated menu key and HDMI-specific selection, vary by TV or remote. The brand selector currently includes SNOWA, X.VISION, GPLUS, DAEWOO, SAM, BLEST, BLANTON and DENAY as catalog entries only; they have no verified IR code sets yet and do not transmit. LG codes are never reused for another brand. Add a brand profile only with captured or model-verified codes.

Carrier frequency is verified against the handset's reported supported ranges before transmission. IR frames are sent synchronously through Android's Consumer IR service. No runtime permissions are requested.

## Hardware validation checklist

Software tests validate the encoded timings only. A real phone with IR hardware and a real LG TV are required to establish compatibility. Test power, mute, volume, channel, navigation/OK, back/home, input and color/transport keys on each model. Record the phone model, TV model, remote/profile and result before marking a profile tested. Do not label hardware compatibility as verified until those tests have been performed.

## Project layout

- `ui`: Compose screen and reusable controls (currently in `MainActivity.kt`)
- `infrared`: Android IR transmitter and result types
- `protocols`: NEC-style frame encoder
- `models`: remote keys and LG profiles
- `settings`: local settings are persisted with Android SharedPreferences in the activity
- `app/src/test`: JVM unit tests
