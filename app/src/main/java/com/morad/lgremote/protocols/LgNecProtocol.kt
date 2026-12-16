package com.morad.lgremote.protocols

/** Standard LG 32-bit NEC-style frame encoder. Durations are microseconds, mark/space alternating. */
object LgNecProtocol {
    const val DEFAULT_CARRIER_HZ = 38_000
    const val DEFAULT_ADDRESS = 0x20DF

    fun encode(code: Long): IntArray {
        require(code in 0L..0xFFFF_FFFFL) { "LG NEC command must be a 32-bit value" }
        val pattern = ArrayList<Int>(67)
        pattern += 9000; pattern += 4500
        for (bit in 31 downTo 0) {
            pattern += 560
            pattern += if (((code shr bit) and 1L) == 1L) 1690 else 560
        }
        pattern += 560
        return pattern.toIntArray()
    }

    fun encodeCommand(command: Int, address: Int = DEFAULT_ADDRESS): Long {
        require(command in 0..0xFF && address in 0..0xFFFF)
        val addressHigh = (address shr 8) and 0xFF
        val addressLow = address and 0xFF
        val inverse = command xor 0xFF
        return ((addressHigh.toLong() shl 24) or (addressLow.toLong() shl 16) or
            (command.toLong() shl 8) or inverse.toLong())
    }
}
