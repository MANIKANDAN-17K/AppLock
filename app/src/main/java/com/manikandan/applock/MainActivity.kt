package com.manikandan.applock

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.fragment.app.FragmentActivity
import com.manikandan.applock.ui.debug.DetectionTracker
import com.manikandan.applock.ui.navigation.AppNavHost
import com.manikandan.applock.ui.theme.AppLockTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : FragmentActivity() {

    @Inject
    lateinit var detectionTracker: DetectionTracker

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppLockTheme {
                AppNavHost(detectionTracker = detectionTracker)
            }
        }
    }
}
