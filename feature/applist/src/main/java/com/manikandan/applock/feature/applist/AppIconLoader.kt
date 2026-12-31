package com.manikandan.applock.feature.applist

import android.content.Context
import androidx.collection.LruCache
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.core.graphics.drawable.toBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val iconCache = LruCache<String, ImageBitmap>(100)

@Composable
fun rememberAppIcon(packageName: String): State<ImageBitmap?> {
    val context = LocalContext.current
    return produceState<ImageBitmap?>(initialValue = iconCache[packageName], key1 = packageName) {
        if (iconCache[packageName] != null) {
            value = iconCache[packageName]
        } else {
            val bitmap = loadIcon(context, packageName)
            if (bitmap != null) {
                iconCache.put(packageName, bitmap)
                value = bitmap
            }
        }
    }
}

private suspend fun loadIcon(context: Context, packageName: String): ImageBitmap? = withContext(Dispatchers.IO) {
    try {
        val drawable = context.packageManager.getApplicationIcon(packageName)
        drawable.toBitmap(width = 96, height = 96).asImageBitmap()
    } catch (e: Exception) {
        null
    }
}
