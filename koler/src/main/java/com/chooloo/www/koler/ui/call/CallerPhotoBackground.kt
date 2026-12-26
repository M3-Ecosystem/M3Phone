package com.chooloo.www.koler.ui.call

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import coil3.compose.AsyncImage
import com.chooloo.www.chooloolib.ui.theme.Layout

@Composable
fun CallerPhotoBackground(photoUri: String, onLoaded: () -> Unit) {
    val background = MaterialTheme.colorScheme.background
    AsyncImage(
        model = photoUri,
        contentDescription = null,
        contentScale = ContentScale.Crop,
        // Anchored towards the top, so faces are not cut at the head.
        alignment = BiasAlignment(0f, -0.5f),
        onSuccess = { onLoaded() },
        modifier = Modifier
            .fillMaxSize()
            .drawWithCache {
                val fade = background.copy(alpha = Layout.CALLER_PHOTO_FADE)
                val brush = if (size.width > size.height) {
                    SolidColor(fade)
                } else {
                    // Veiled behind the name at the top and behind the controls at the bottom,
                    // so the text stays readable and the middle of the photo stays clear.
                    Brush.verticalGradient(
                        0f to background.copy(alpha = Layout.CALLER_PHOTO_FADE_TOP),
                        Layout.CALLER_PHOTO_FADE_MIDDLE_START to
                            background.copy(alpha = Layout.CALLER_PHOTO_FADE_MIDDLE),
                        Layout.CALLER_PHOTO_FADE_MIDDLE_END to
                            background.copy(alpha = Layout.CALLER_PHOTO_FADE_MIDDLE),
                        1f to background.copy(alpha = Layout.CALLER_PHOTO_FADE_BOTTOM),
                    )
                }
                onDrawWithContent {
                    drawContent()
                    drawRect(brush)
                }
            },
    )
}
