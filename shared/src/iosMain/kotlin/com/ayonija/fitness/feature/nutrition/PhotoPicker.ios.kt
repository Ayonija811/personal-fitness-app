package com.ayonija.fitness.feature.nutrition

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.graphics.toComposeImageBitmap
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import org.jetbrains.skia.Image
import platform.Foundation.NSData
import platform.Foundation.NSDictionary
import platform.UIKit.UIApplication
import platform.UIKit.UIImage
import platform.UIKit.UIImageJPEGRepresentation
import platform.UIKit.UIImagePickerController
import platform.UIKit.UIImagePickerControllerDelegateProtocol
import platform.UIKit.UIImagePickerControllerOriginalImage
import platform.UIKit.UIImagePickerControllerSourceType
import platform.UIKit.UINavigationControllerDelegateProtocol
import platform.UIKit.UIViewController
import platform.Vision.VNClassifyImageRequest
import platform.Vision.VNClassificationObservation
import platform.Vision.VNImageRequestHandler
import platform.darwin.NSObject

@Composable
actual fun rememberPhotoPicker(onResult: (PickedPhoto?) -> Unit): PhotoPicker {
    val callback by rememberUpdatedState(onResult)
    return remember {
        object : PhotoPicker {
            // Kept so the delegate is not garbage collected while the picker is open.
            private var delegate: PickerDelegate? = null

            override fun launch(fromCamera: Boolean) {
                val source = if (fromCamera) UIImagePickerControllerSourceType.UIImagePickerControllerSourceTypeCamera
                else UIImagePickerControllerSourceType.UIImagePickerControllerSourceTypePhotoLibrary
                if (!UIImagePickerController.isSourceTypeAvailable(source)) {
                    callback(null)
                    return
                }
                val picker = UIImagePickerController()
                picker.sourceType = source
                val d = PickerDelegate { image ->
                    delegate = null
                    callback(image?.let { PickedPhoto(toBitmap(it), classify(it)) })
                }
                delegate = d
                picker.delegate = d
                topViewController()?.presentViewController(picker, animated = true, completion = null)
            }
        }
    }
}

private class PickerDelegate(private val done: (UIImage?) -> Unit) : NSObject(),
    UIImagePickerControllerDelegateProtocol, UINavigationControllerDelegateProtocol {
    override fun imagePickerController(picker: UIImagePickerController, didFinishPickingMediaWithInfo: Map<Any?, *>) {
        val image = didFinishPickingMediaWithInfo[UIImagePickerControllerOriginalImage] as? UIImage
        picker.dismissViewControllerAnimated(true) { done(image) }
    }

    override fun imagePickerControllerDidCancel(picker: UIImagePickerController) {
        picker.dismissViewControllerAnimated(true) { done(null) }
    }
}

private fun topViewController(): UIViewController? {
    var top = UIApplication.sharedApplication.keyWindow?.rootViewController
    while (top?.presentedViewController != null) top = top.presentedViewController
    return top
}

@OptIn(ExperimentalForeignApi::class)
private fun toBitmap(image: UIImage): androidx.compose.ui.graphics.ImageBitmap? {
    val data: NSData = UIImageJPEGRepresentation(image, 0.7) ?: return null
    val bytes = ByteArray(data.length.toInt())
    if (bytes.isNotEmpty()) bytes.usePinned { platform.posix.memcpy(it.addressOf(0), data.bytes, data.length) }
    return Image.makeFromEncoded(bytes).toComposeImageBitmap()
}

/** Apple Vision on-device classification (free, offline). Failure just means no suggestions. */
@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
private fun classify(image: UIImage): List<String> {
    val cg = image.CGImage ?: return emptyList()
    val request = VNClassifyImageRequest()
    val handler = VNImageRequestHandler(cg, options = emptyMap<Any?, Any?>())
    val ok = handler.performRequests(listOf(request), null)
    if (!ok) return emptyList()
    return (request.results ?: emptyList<Any?>())
        .filterIsInstance<VNClassificationObservation>()
        .filter { it.confidence > 0.3f }
        .sortedByDescending { it.confidence }
        .map { it.identifier.replace('_', ' ') }
}
