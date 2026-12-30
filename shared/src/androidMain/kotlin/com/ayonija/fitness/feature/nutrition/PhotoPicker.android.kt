package com.ayonija.fitness.feature.nutrition

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.label.ImageLabeling
import com.google.mlkit.vision.label.defaults.ImageLabelerOptions
import kotlin.coroutines.resume
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext

@Composable
actual fun rememberPhotoPicker(onResult: (PickedPhoto?) -> Unit): PhotoPicker {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val callback by rememberUpdatedState(onResult)

    fun handle(bitmap: Bitmap?) {
        if (bitmap == null) {
            callback(null)
            return
        }
        scope.launch {
            val labels = labelsOf(bitmap)
            callback(PickedPhoto(bitmap.asImageBitmap(), labels))
        }
    }

    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { handle(it) }
    val gallery = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        if (uri == null) {
            callback(null)
        } else {
            scope.launch {
                val bitmap = withContext(Dispatchers.IO) { decodeScaled(context, uri) }
                handle(bitmap)
            }
        }
    }
    return remember(camera, gallery) {
        object : PhotoPicker {
            override fun launch(fromCamera: Boolean) {
                if (fromCamera) camera.launch(null)
                else gallery.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            }
        }
    }
}

private fun decodeScaled(context: android.content.Context, uri: Uri, maxSide: Int = 1024): Bitmap? = try {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
    var sample = 1
    while (bounds.outWidth / sample > maxSide || bounds.outHeight / sample > maxSide) sample *= 2
    val opts = BitmapFactory.Options().apply { inSampleSize = sample }
    context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
} catch (e: Exception) {
    null
}

/** On-device ML Kit labeling (bundled model, free, works offline). Failure just means no suggestions. */
private suspend fun labelsOf(bitmap: Bitmap): List<String> = withContext(Dispatchers.Default) {
    val labeler = ImageLabeling.getClient(ImageLabelerOptions.Builder().setConfidenceThreshold(0.5f).build())
    try {
        suspendCancellableCoroutine { cont ->
            labeler.process(InputImage.fromBitmap(bitmap, 0))
                .addOnSuccessListener { result -> cont.resume(result.sortedByDescending { it.confidence }.map { it.text }) }
                .addOnFailureListener { cont.resume(emptyList()) }
        }
    } finally {
        labeler.close()
    }
}
