package com.ayonija.fitness.feature.nutrition

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.ImageBitmap

/** A photo the user picked and the labels recognised on-device (free, offline; may be empty). */
class PickedPhoto(val image: ImageBitmap?, val labels: List<String>)

interface PhotoPicker {
    /** Opens the camera ([fromCamera]) or the gallery. The result goes to the callback given to [rememberPhotoPicker]. */
    fun launch(fromCamera: Boolean)
}

/** [onResult] receives null when the user cancelled or the picker is unavailable. */
@Composable
expect fun rememberPhotoPicker(onResult: (PickedPhoto?) -> Unit): PhotoPicker
