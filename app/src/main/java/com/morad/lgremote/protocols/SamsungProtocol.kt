package com.morad.lgremote.protocols

/** Samsung 32-bit IR frame; durations are microseconds, alternating mark/space, carrier 38 kHz. */
object SamsungProtocol {
    const val DEFAULT_CARRIER_HZ = 38_000

    fun encode(code: Long): IntArray {
        require(code in 0L..0xFFFF_FFFFL) { "Samsung command must be a 32-bit value" }
        val pattern = ArrayList<Int>(67)
        pattern += 4500
        pattern += 4500
        for (bit in 31 downTo 0) {
            pattern += 560
            pattern += if (((code shr bit) and 1L) == 1L) 1690 else 560
        }
        pattern += 560
        return pattern.toIntArray()
    }
}
