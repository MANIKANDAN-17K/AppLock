package com.manikandan.applock.domain

import kotlinx.coroutines.flow.Flow

interface ForegroundAppDetector {
    val foregroundPackage: Flow<String>
}
