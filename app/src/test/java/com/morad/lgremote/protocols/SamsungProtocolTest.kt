package com.morad.lgremote.protocols

import org.junit.Assert.assertEquals
import org.junit.Test

class SamsungProtocolTest {
    @Test fun capturedPowerFrameHasSamsungHeaderAnd32BitLength() {
        val data = SamsungProtocol.encode(0xE0E040BF)
        assertEquals(67, data.size)
        assertEquals(4500, data[0])
        assertEquals(4500, data[1])
        assertEquals(560, data.last())
    }

    @Test fun encodesOneAndZeroWithSamsungPulseDistanceTimings() {
        val data = SamsungProtocol.encode(0x80000000)
        assertEquals(560, data[2])
        assertEquals(1690, data[3])
        assertEquals(560, data[4])
        assertEquals(560, data[5])
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsValuesOutside32Bits() {
        SamsungProtocol.encode(0x1_0000_0000L)
    }
}
