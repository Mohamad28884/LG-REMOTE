package com.morad.lgremote.infrared

import android.content.Context
import android.content.pm.PackageManager
import android.hardware.ConsumerIrManager
import com.morad.lgremote.models.LgRemoteProfile
import com.morad.lgremote.models.RemoteProtocol
import com.morad.lgremote.models.RemoteKey
import com.morad.lgremote.protocols.LgNecProtocol
import com.morad.lgremote.protocols.SamsungProtocol

sealed interface IrResult {
    data object Sent : IrResult
    data object NoEmitter : IrResult
    data object UnsupportedFrequency : IrResult
    data class MissingCode(val key: RemoteKey) : IrResult
    data class Failure(val reason: String) : IrResult
}

class IrTransmitter(context: Context) {
    private val appContext = context.applicationContext
    private val manager = appContext.getSystemService(Context.CONSUMER_IR_SERVICE) as? ConsumerIrManager

    fun hasEmitter(): Boolean = appContext.packageManager.hasSystemFeature(PackageManager.FEATURE_CONSUMER_IR) && manager?.hasIrEmitter() == true

    fun send(profile: LgRemoteProfile, key: RemoteKey): IrResult {
        val ir = manager ?: return IrResult.NoEmitter
        if (!hasEmitter()) return IrResult.NoEmitter
        val code = profile.codes[key] ?: return IrResult.MissingCode(key)
        val supported = try { ir.carrierFrequencies?.any { profile.carrierHz in it.minFrequency..it.maxFrequency } == true }
            catch (e: RuntimeException) { return IrResult.Failure(e.message ?: "Unable to read IR frequencies") }
        if (!supported) return IrResult.UnsupportedFrequency
        return try {
            val frame = when (profile.protocol) {
                RemoteProtocol.LG_NEC -> LgNecProtocol.encode(code)
                RemoteProtocol.SAMSUNG -> SamsungProtocol.encode(code)
            }
            ir.transmit(profile.carrierHz, frame)
            IrResult.Sent
        } catch (e: RuntimeException) {
            IrResult.Failure(e.message ?: "IR transmission failed")
        }
    }
}
