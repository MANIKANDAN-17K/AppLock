package com.manikandan.applock.ui.debug

import android.util.Log
import com.manikandan.applock.domain.ForegroundAppDetector
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DetectionTracker @Inject constructor(
    private val detector: ForegroundAppDetector
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var isStarted = false

    private val _detectedPackage = MutableStateFlow("None")
    val detectedPackage: StateFlow<String> = _detectedPackage.asStateFlow()

    fun startDetectionOnce() {
        if (isStarted) return
        isStarted = true
        scope.launch {
            detector.foregroundPackage.collect { pkg ->
                _detectedPackage.value = pkg
                Log.d("AppLockDetect", "Foreground app changed: $pkg")
            }
        }
    }
}
