package com.marcusrosado.showroom.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.ScaleFactor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import coil3.compose.rememberAsyncImagePainter
import coil3.compose.rememberConstraintsSizeResolver
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.marcusrosado.showroom.R
import com.marcusrosado.showroom.data.Shot
import kotlin.math.roundToInt

/** The pictures of people found in the gallery, newest first. Empty until some are found. */
val LocalPeople = compositionLocalOf<List<Shot>> { emptyList() }

/** Where in its box a photo has the face, as fractions of the box. Known once the photo is drawn. */
@Stable
class FaceSpot {
    var at by mutableStateOf(Offset(0.5f, 0.4f))
}

/** Magnifies a photo towards its face, as far to the middle as the picture's own edges allow. */
fun GraphicsLayerScope.zoomTo(spot: FaceSpot, scale: Float) {
    fun move(face: Float) = 0.5f.coerceIn(1f - (1f - face) * scale, face * scale) - face
    val (x, y) = spot.at
    scaleX = scale
    scaleY = scale
    transformOrigin = TransformOrigin(x, y)
    if (scale > 1f) {
        translationX = move(x) * size.width
        translationY = move(y) * size.height
    }
}

/** Keeps the face in view whatever the crop. [zoom] 0 shows the whole picture, 1 fills the box with the face. */
private class FaceCrop(private val shot: Shot, private val zoom: Float, private val spot: FaceSpot?) : ContentScale, Alignment {
    override fun computeScaleFactor(srcSize: Size, dstSize: Size): ScaleFactor {
        val fill = maxOf(dstSize.width / srcSize.width, dstSize.height / srcSize.height)
        val face = dstSize.width * 0.5f / (srcSize.width * shot.faceWidth)
        val s = fill + (face.coerceIn(fill, fill * 5f) - fill) * zoom
        return ScaleFactor(s, s)
    }

    override fun align(size: IntSize, space: IntSize, layoutDirection: LayoutDirection): IntOffset {
        fun place(box: Int, image: Int, face: Float, at: Float) =
            (box * at - image * face).roundToInt().coerceIn(minOf(box - image, 0), 0)
        val corner = IntOffset(
            place(space.width, size.width, shot.faceX, 0.5f),
            place(space.height, size.height, shot.faceY, 0.48f),
        )
        spot?.at = Offset(
            (corner.x + size.width * shot.faceX) / space.width,
            (corner.y + size.height * shot.faceY) / space.height,
        )
        return corner
    }
}

/**
 * Picture number [index] of a person, cropped around the face. The same index is the same person
 * everywhere, so [com.marcusrosado.showroom.Sample.people] at that index is their name. Indexes past the end start over.
 */
@Composable
fun PersonPhoto(
    index: Int,
    modifier: Modifier = Modifier,
    zoom: Float = 0f,
    contentDescription: String? = null,
    spot: FaceSpot? = null,
) {
    val shots = LocalPeople.current
    if (shots.isEmpty()) {
        Nobody(index, modifier, contentDescription)
        return
    }
    val shot = shots[index.mod(shots.size)]
    val crop = remember(shot, zoom, spot) { FaceCrop(shot, zoom, spot) }
    val context = LocalContext.current
    val fit = rememberConstraintsSizeResolver()
    val request = remember(shot, zoom > 0f, fit) {
        ImageRequest.Builder(context)
            .data(shot.uri)
            .crossfade(true)
            // A face cut out of a picture needs more pixels than the box it lands in.
            .apply { if (zoom > 0f) size(900) else size(fit) }
            .build()
    }
    // The painter's own scale has to keep the picture's proportions only. Given the face crop it
    // would apply it a second time while fading in.
    val painter = rememberAsyncImagePainter(request, contentScale = ContentScale.Crop)
    Image(
        painter = painter,
        contentDescription = contentDescription,
        modifier = modifier.background(MaterialTheme.colorScheme.surfaceContainerHighest).clipToBounds().then(fit),
        contentScale = crop,
        alignment = crop,
    )
}

@Composable
private fun Nobody(index: Int, modifier: Modifier, contentDescription: String?) {
    val c = MaterialTheme.colorScheme
    val (back, front) = when (index.mod(4)) {
        0 -> c.primaryContainer to c.onPrimaryContainer
        1 -> c.tertiaryContainer to c.onTertiaryContainer
        2 -> c.secondaryContainer to c.onSecondaryContainer
        else -> c.primaryFixedDim to c.onPrimaryFixedVariant
    }
    Box(modifier.background(back).clipToBounds(), contentAlignment = Alignment.Center) {
        Icon(
            painterResource(R.drawable.sym_person_fill), contentDescription,
            Modifier.fillMaxSize(0.6f), tint = front.copy(alpha = 0.7f),
        )
    }
}
