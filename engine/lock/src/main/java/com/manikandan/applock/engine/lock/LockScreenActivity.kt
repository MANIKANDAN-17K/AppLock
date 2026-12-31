package com.manikandan.applock.engine.lock

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.fragment.app.FragmentActivity
import com.manikandan.applock.core.designsystem.theme.AppLockTheme
import com.manikandan.applock.domain.UnlockSessions
import com.manikandan.applock.feature.auth.AuthViewModel
import com.manikandan.applock.feature.auth.VerifyPinScreen
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class LockScreenActivity : FragmentActivity() {

    @Inject
    lateinit var unlockSessions: UnlockSessions

    private val authViewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val lockedPackage = intent?.getStringExtra("LOCKED_PACKAGE") ?: "com.android.chrome"

        setContent {
            AppLockTheme {
                BackHandler {
                    goToHomeScreen()
                }
                VerifyPinScreen(
                    viewModel = authViewModel,
                    title = "App Locked",
                    onPinVerified = {
                        unlockSessions.markUnlocked(lockedPackage)
                        finish()
                    }
                )
            }
        }
    }

    override fun onStart() {
        super.onStart()
        isShowing = true
    }

    override fun onStop() {
        super.onStop()
        isShowing = false
    }

    override fun onDestroy() {
        super.onDestroy()
        isShowing = false
    }

    private fun goToHomeScreen() {
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        startActivity(intent)
    }

    companion object {
        @Volatile
        var isShowing: Boolean = false
    }
}
