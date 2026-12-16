package com.morad.lgremote.protocols

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class LgNecProtocolTest {
    @Test fun powerFrameHasExpectedLengthAndHeader() {
        val data = LgNecProtocol.encode(0x20DF10EF)
        assertEquals(67, data.size)
        assertEquals(9000, data[0]); assertEquals(4500, data[1])
        assertEquals(560, data.last())
    }
    @Test fun bitsUseNecMarkSpaceTimings() {
        val data = LgNecProtocol.encode(0x80000000)
        assertEquals(1690, data[3])
        assertEquals(560, data[5])
    }
    @Test fun rejectsValuesOutside32Bits() {
        assertThrows(IllegalArgumentException::class.java) { LgNecProtocol.encode(0x1_0000_0000L) }
    }
}
