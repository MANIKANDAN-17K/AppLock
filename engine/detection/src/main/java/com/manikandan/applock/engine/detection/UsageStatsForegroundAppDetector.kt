package com.manikandan.applock.engine.detection

import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.util.Log
import com.manikandan.applock.domain.ForegroundAppDetector
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UsageStatsForegroundAppDetector @Inject constructor(
    @ApplicationContext private val context: Context
) : ForegroundAppDetector {

    private val usageStatsManager =
        context.getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager

    override val foregroundPackage: Flow<String> = flow {
        var lastKnownApp: String? = null
        var lastQueryTime: Long = System.currentTimeMillis() - 60_000L

        while (true) {
            if (UsageAccessUtils.hasUsageAccess(context) && usageStatsManager != null) {
                val now = System.currentTimeMillis()
                val startTime = (lastQueryTime - 1_000L).coerceAtLeast(0L)
                val endTime = now

                val events = try {
                    usageStatsManager.queryEvents(startTime, endTime)
                } catch (e: Exception) {
                    Log.e("AppLockDetect", "Error querying usage events", e)
                    null
                }

                if (events != null) {
                    val event = UsageEvents.Event()
                    var latestAppInPoll: String? = null
                    var latestEventTime: Long = 0L

                    while (events.hasNextEvent()) {
                        events.getNextEvent(event)
                        val isResumed = event.eventType == UsageEvents.Event.ACTIVITY_RESUMED ||
                                event.eventType == 1 // MOVE_TO_FOREGROUND
                        if (isResumed && !event.packageName.isNullOrEmpty()) {
                            if (event.timeStamp >= latestEventTime) {
                                latestEventTime = event.timeStamp
                                latestAppInPoll = event.packageName
                            }
                        }
                    }

                    if (latestAppInPoll != null) {
                        lastKnownApp = latestAppInPoll
                    }
                }
                lastQueryTime = now
            }

            lastKnownApp?.let { app ->
                emit(app)
            }

            delay(500L)
        }
    }.distinctUntilChanged()
}
