package com.morad.lgremote.models

/** Replace or extend entries per tested remote/profile; codes are complete 32-bit NEC-style frames. */
data class LgRemoteProfile(val id: String, val displayName: String, val carrierHz: Int = 38_000, val codes: Map<RemoteKey, Long>)

enum class RemoteKey {
    POWER, MUTE, INPUT, SETTINGS, HOME, UP, DOWN, LEFT, RIGHT, OK, VOL_UP, VOL_DOWN,
    CHANNEL_UP, CHANNEL_DOWN, BACK, MENU, EXIT, GUIDE, INFO, PLAY, PAUSE, STOP, PREVIOUS, NEXT,
    RED, GREEN, YELLOW, BLUE
}

object LgProfiles {
    // Common 20DF NEC-style handset set. Model compatibility must be verified on the target TV.
    val classic = LgRemoteProfile("lg-classic-20df", "LG Classic (20DF)", codes = mapOf(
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
        RemoteKey.YELLOW to 0x20DFC639, RemoteKey.BLUE to 0x20DF8679
    ))
    val available = listOf(classic)
}
