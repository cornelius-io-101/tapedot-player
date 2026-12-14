package com.example.tapedot.audio

import android.media.audiofx.Equalizer
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

data class EqBand(
    val index: Short,
    val centerFreqHz: Int,
    val levelMillibels: Short
)

class EqualizerManager {
    private var equalizer: Equalizer? = null

    var isEnabled by mutableStateOf(false)
        private set

    var minLevelMb: Short = -1500
        private set
    var maxLevelMb: Short = 1500
        private set

    val bands = mutableStateListOf<EqBand>()

    fun attachToSession(audioSessionId: Int) {
        if (audioSessionId <= 0) return
        release()
        runCatching {
            val eq = Equalizer(0, audioSessionId).apply { enabled = isEnabled }
            equalizer = eq
            minLevelMb = eq.bandLevelRange[0]
            maxLevelMb = eq.bandLevelRange[1]
            bands.clear()
            for (i in 0 until eq.numberOfBands) {
                val bandIdx = i.toShort()
                bands.add(
                    EqBand(
                        index = bandIdx,
                        centerFreqHz = eq.getCenterFreq(bandIdx) / 1000,
                        levelMillibels = eq.getBandLevel(bandIdx)
                    )
                )
            }
        }
    }

    fun toggleEnabled(enable: Boolean) {
        isEnabled = enable
        runCatching { equalizer?.enabled = enable }
    }

    fun setBandLevel(bandIndex: Short, levelMb: Short) {
        runCatching {
            equalizer?.setBandLevel(bandIndex, levelMb)
            val listIdx = bands.indexOfFirst { it.index == bandIndex }
            if (listIdx >= 0) {
                bands[listIdx] = bands[listIdx].copy(levelMillibels = levelMb)
            }
        }
    }

    fun release() {
        runCatching { equalizer?.release() }
        equalizer = null
    }
}
