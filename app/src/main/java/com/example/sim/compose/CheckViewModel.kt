package com.example.sim.compose

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import com.facesdk.facerecognitionsdk.kit.FaceEngine
import com.facesdk.facerecognitionsdk.kit.FaceGallery
import com.facesdk.facerecognitionsdk.kit.IdentifyOutcome
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

sealed interface CheckState {
    object Idle : CheckState
    object Working : CheckState
    data class Passed(val name: String, val similarity: Float) : CheckState
    data class Failed(val reason: String) : CheckState
}

class CheckViewModel(app: Application) : AndroidViewModel(app) {
    private val gallery = FaceGallery.get(app)
    private val _state = MutableStateFlow<CheckState>(CheckState.Idle)
    val state: StateFlow<CheckState> = _state

    fun check(photo: Bitmap) {
        _state.value = CheckState.Working
        FaceEngine.worker.execute {
            _state.value = when (val o = gallery.identify(photo, Policy.limits, livenessOn = true)) {
                is IdentifyOutcome.Rejected -> CheckState.Failed(o.reason)
                is IdentifyOutcome.Done -> {
                    val best = o.result.primary?.best
                    if (best != null && Policy.limits.matches(best.similarity)) CheckState.Passed(best.name, best.similarity)
                    else CheckState.Failed("no match")
                }
            }
        }
    }

    fun reset() { _state.value = CheckState.Idle }
}
