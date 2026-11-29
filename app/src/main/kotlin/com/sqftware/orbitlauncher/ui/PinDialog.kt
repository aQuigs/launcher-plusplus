package com.sqftware.orbitlauncher.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.sqftware.orbitlauncher.domain.AppEntry
import com.sqftware.orbitlauncher.domain.IconStyle

object PinDialogTags {
    const val DIALOG = "pin_dialog"
}

/**
 * An app asking to pin [shortcut] to the home screen; [appLabel] names the app. [icon] draws the shortcut, and [accept]
 * pins it and says whether it did.
 */
class PinRequest(val shortcut: AppEntry, val appLabel: String, val icon: suspend () -> ImageBitmap?, val accept: () -> Boolean)

/**
 * Asks whether to add [request]'s shortcut to the ring, showing it on the disc it will wear there. Cancel, Back and a tap
 * outside call [onDismiss].
 */
@Composable
fun PinDialog(request: PinRequest, onAdd: () -> Unit, onDismiss: () -> Unit) {
    ConfirmDialog(
        title = request.shortcut.label,
        text = "Shortcut from ${request.appLabel}",
        verb = "Add",
        onConfirm = onAdd,
        onDismiss = onDismiss,
        icon = {
            IconDisc(modifier = Modifier.size(48.dp)) {
                AppImage(request.shortcut, { _, _ -> request.icon()?.let { DrawnIcon(it, IconStyle.Plain) } }, Modifier.fillMaxSize())
            }
        },
        modifier = Modifier.testTag(PinDialogTags.DIALOG),
    )
}
