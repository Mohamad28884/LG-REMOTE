package com.morad.lgremote.models

/** A brand-level remote profile. Empty codes mean IR support has not been verified for that brand yet. */
data class LgRemoteProfile(
    val id: String,
    val displayName: String,
    val carrierHz: Int = 38_000,
    val codes: Map<RemoteKey, Long>,
    val protocol: RemoteProtocol = RemoteProtocol.LG_NEC,
    val compatibilityNote: String? = null,
    val badge: String = displayName.take(2).uppercase(),
    val displayNameEn: String = displayName
)

enum class RemoteProtocol { LG_NEC, SAMSUNG }

enum class RemoteKey {
    POWER, MUTE, INPUT, SETTINGS, HOME, UP, DOWN, LEFT, RIGHT, OK, VOL_UP, VOL_DOWN,
    CHANNEL_UP, CHANNEL_DOWN, BACK, MENU, EXIT, GUIDE, INFO, PLAY, PAUSE, STOP, PREVIOUS, NEXT,
    RED, GREEN, YELLOW, BLUE, DIGIT_0, DIGIT_1, DIGIT_2, DIGIT_3, DIGIT_4,
    DIGIT_5, DIGIT_6, DIGIT_7, DIGIT_8, DIGIT_9
}

object LgProfiles {
    // Common 20DF NEC-style handset set. Model compatibility must be verified on the target TV.
    val classic = LgRemoteProfile("lg-classic-20df", "ال‌جی", codes = mapOf(
        RemoteKey.POWER to 0x20DF10EF, RemoteKey.MUTE to 0x20DF906F, RemoteKey.INPUT to 0x20DFD02F,
        RemoteKey.HOME to 0x20DFC23D, RemoteKey.UP to 0x20DF02FD, RemoteKey.DOWN to 0x20DF827D,
        RemoteKey.RIGHT to 0x20DF609F, RemoteKey.LEFT to 0x20DFE01F, RemoteKey.OK to 0x20DF22DD,
        RemoteKey.VOL_UP to 0x20DF40BF, RemoteKey.VOL_DOWN to 0x20DFC03F,
        RemoteKey.CHANNEL_UP to 0x20DF00FF, RemoteKey.CHANNEL_DOWN to 0x20DF807F,
        RemoteKey.BACK to 0x20DF14EB, RemoteKey.INFO to 0x20DF55AA,
        RemoteKey.EXIT to 0x20DFDA25, RemoteKey.GUIDE to 0x20DFD52A,
        RemoteKey.PLAY to 0x20DF0DF2, RemoteKey.PAUSE to 0x20DF5DA2, RemoteKey.STOP to 0x20DF8D72,
        RemoteKey.PREVIOUS to 0x20DFF10E, RemoteKey.NEXT to 0x20DF718E,
        RemoteKey.RED to 0x20DF4EB1, RemoteKey.GREEN to 0x20DF8E71,
        RemoteKey.YELLOW to 0x20DFC639, RemoteKey.BLUE to 0x20DF8679,
        RemoteKey.DIGIT_0 to 0x20DF08F7, RemoteKey.DIGIT_1 to 0x20DF8877,
        RemoteKey.DIGIT_2 to 0x20DF48B7, RemoteKey.DIGIT_3 to 0x20DFC837,
        RemoteKey.DIGIT_4 to 0x20DF28D7, RemoteKey.DIGIT_5 to 0x20DFA857,
        RemoteKey.DIGIT_6 to 0x20DF6897, RemoteKey.DIGIT_7 to 0x20DFE817,
        RemoteKey.DIGIT_8 to 0x20DF18E7, RemoteKey.DIGIT_9 to 0x20DF9867
    ), badge = "LG", displayNameEn = "LG")

    // Samsung32 codes captured from a physical Samsung TV remote (2016 set).
    // This is a baseline profile, not a guarantee for every Samsung generation or Bluetooth Smart Remote.
    val samsung = LgRemoteProfile(
        id = "samsung-aa59-2016-captured",
        displayName = "سامسونگ",
        protocol = RemoteProtocol.SAMSUNG,
        compatibilityNote = "کدها از ریموت سامسونگ ضبط‌شده برای تلویزیون خریداری‌شده در ۲۰۱۶ آمده‌اند؛ سازگاری همهٔ نسل‌ها تضمین نشده است.",
        badge = "S",
        displayNameEn = "Samsung",
        codes = mapOf(
            RemoteKey.POWER to 0xE0E040BF,
            RemoteKey.MUTE to 0xE0E0F00F,
            RemoteKey.INPUT to 0xE0E0807F,
            RemoteKey.HOME to 0xE0E09E61,
            RemoteKey.SETTINGS to 0xE0E058A7,
            RemoteKey.MENU to 0xE0E058A7,
            RemoteKey.UP to 0xE0E006F9,
            RemoteKey.DOWN to 0xE0E08679,
            RemoteKey.LEFT to 0xE0E0A659,
            RemoteKey.RIGHT to 0xE0E046B9,
            RemoteKey.OK to 0xE0E016E9,
            RemoteKey.VOL_UP to 0xE0E0E01F,
            RemoteKey.VOL_DOWN to 0xE0E0D02F,
            RemoteKey.CHANNEL_UP to 0xE0E048B7,
            RemoteKey.CHANNEL_DOWN to 0xE0E008F7,
            RemoteKey.BACK to 0xE0E01AE5,
            RemoteKey.EXIT to 0xE0E0B44B,
            RemoteKey.GUIDE to 0xE0E0F20D,
            RemoteKey.INFO to 0xE0E0F807,
            RemoteKey.PLAY to 0xE0E0E21D,
            RemoteKey.PAUSE to 0xE0E052AD,
            RemoteKey.STOP to 0xE0E0629D,
            RemoteKey.PREVIOUS to 0xE0E0A25D,
            RemoteKey.NEXT to 0xE0E012ED,
            RemoteKey.RED to 0xE0E036C9,
            RemoteKey.GREEN to 0xE0E028D7,
            RemoteKey.YELLOW to 0xE0E0A857,
            RemoteKey.BLUE to 0xE0E06897,
            RemoteKey.DIGIT_0 to 0xE0E08877,
            RemoteKey.DIGIT_1 to 0xE0E020DF,
            RemoteKey.DIGIT_2 to 0xE0E0A05F,
            RemoteKey.DIGIT_3 to 0xE0E0609F,
            RemoteKey.DIGIT_4 to 0xE0E010EF,
            RemoteKey.DIGIT_5 to 0xE0E0906F,
            RemoteKey.DIGIT_6 to 0xE0E050AF,
            RemoteKey.DIGIT_7 to 0xE0E030CF,
            RemoteKey.DIGIT_8 to 0xE0E0B04F,
            RemoteKey.DIGIT_9 to 0xE0E0708F
        )
    )
    // Brand names only are exposed in the app so the selector stays uncluttered.
    // Do not copy LG codes to other brands: add a verified profile when real codes are available.
    private val brandsAwaitingCodes = listOf(
        LgRemoteProfile("snowa", "اسنوا", codes = emptyMap(), badge = "S", displayNameEn = "SNOWA"),
        LgRemoteProfile("xvision", "ایکس‌ویژن", codes = emptyMap(), badge = "XV", displayNameEn = "X.VISION"),
        LgRemoteProfile("gplus", "جی‌پلاس", codes = emptyMap(), badge = "G+", displayNameEn = "GPLUS"),
        LgRemoteProfile("daewoo", "دوو", codes = emptyMap(), badge = "D", displayNameEn = "DAEWOO"),
        LgRemoteProfile("sam", "سام", codes = emptyMap(), badge = "SAM", displayNameEn = "SAM"),
        LgRemoteProfile("blest", "بلست", codes = emptyMap(), badge = "B", displayNameEn = "BLEST"),
        LgRemoteProfile("blanton", "بلانتون", codes = emptyMap(), badge = "BL", displayNameEn = "BLANTON"),
        LgRemoteProfile("denay", "دنای", codes = emptyMap(), badge = "DN", displayNameEn = "DENAY")
    )
    val available = listOf(classic, samsung) + brandsAwaitingCodes
}
