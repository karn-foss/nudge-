package com.example.ui.components

import android.content.Context
import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.max

private object ResourceBitmapCache {
  private val lru = LruCache<Long, ImageBitmap>(12)

  fun key(@DrawableRes resId: Int, maxDimPx: Int): Long =
    (resId.toLong() shl 32) or (maxDimPx.toLong() and 0xFFFF_FFFFL)

  fun get(@DrawableRes resId: Int, maxDimPx: Int): ImageBitmap? = lru.get(key(resId, maxDimPx))

  fun put(@DrawableRes resId: Int, maxDimPx: Int, bitmap: ImageBitmap) {
    lru.put(key(resId, maxDimPx), bitmap)
  }
}

private fun calculateInSampleSize(srcWidth: Int, srcHeight: Int, maxDimPx: Int): Int {
  var inSampleSize = 1
  val safeMax = maxDimPx.coerceAtLeast(1)
  while (max(srcWidth / inSampleSize, srcHeight / inSampleSize) > safeMax) {
    inSampleSize *= 2
  }
  return inSampleSize
}

internal fun decodeSampledResourceBitmap(
  resources: Resources,
  @DrawableRes resId: Int,
  maxDimPx: Int,
): ImageBitmap? {
  ResourceBitmapCache.get(resId, maxDimPx)?.let { return it }

  val boundsOpts =
    BitmapFactory.Options().apply {
      inJustDecodeBounds = true
      inScaled = false
    }
  BitmapFactory.decodeResource(resources, resId, boundsOpts)
  if (boundsOpts.outWidth <= 0 || boundsOpts.outHeight <= 0) return null

  val decodeOpts =
    BitmapFactory.Options().apply {
      inSampleSize = calculateInSampleSize(boundsOpts.outWidth, boundsOpts.outHeight, maxDimPx)
      inScaled = false
      inPreferredConfig = Bitmap.Config.RGB_565
    }
  val decoded = BitmapFactory.decodeResource(resources, resId, decodeOpts) ?: return null
  return decoded.asImageBitmap().also { img -> ResourceBitmapCache.put(resId, maxDimPx, img) }
}

fun prewarmResourceBitmap(
  context: Context,
  @DrawableRes resId: Int,
  maxDimPx: Int,
) {
  if (ResourceBitmapCache.get(resId, maxDimPx) != null) return
  decodeSampledResourceBitmap(context.resources, resId, maxDimPx)
}

@Composable
fun rememberAsyncResourceBitmap(
  @DrawableRes resId: Int,
  maxDimPx: Int,
): ImageBitmap? {
  val context = LocalContext.current
  val isInspection = LocalInspectionMode.current
  var bitmap by
    remember(resId, maxDimPx) {
      val cached =
        ResourceBitmapCache.get(resId, maxDimPx)
          ?: if (isInspection) decodeSampledResourceBitmap(context.resources, resId, maxDimPx)
          else null
      mutableStateOf(cached)
    }

  LaunchedEffect(resId, maxDimPx) {
    if (bitmap == null) {
      val loaded =
        withContext(Dispatchers.IO) {
          decodeSampledResourceBitmap(context.resources, resId, maxDimPx)
        }
      if (loaded != null) {
        bitmap = loaded
      }
    }
  }

  return bitmap
}
