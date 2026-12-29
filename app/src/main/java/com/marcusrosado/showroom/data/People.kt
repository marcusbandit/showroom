package com.marcusrosado.showroom.data

import android.Manifest
import android.content.ContentUris
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.MediaStore
import android.util.Size
import com.google.android.gms.tasks.Tasks
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import java.io.File
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** A gallery picture with a person in it. The face is in fractions of the picture's own size. */
data class Shot(val id: Long, val takenAt: Long, val faceX: Float, val faceY: Float, val faceWidth: Float) {
    val uri: Uri get() = ContentUris.withAppendedId(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, id)
}

/**
 * Finds the pictures of people among the newest in the phone's gallery. Faces are found on the
 * phone, by a detector inside the app, and the app has no network permission. What is kept is
 * the picture's id and where the face is, in a file that backups skip.
 */
class People(private val context: Context) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val cache = File(context.noBackupFilesDir, "people.csv")
    private val state = MutableStateFlow<List<Shot>>(emptyList())
    private val running = MutableStateFlow<Job?>(null)

    val shots: StateFlow<List<Shot>> = state.asStateFlow()

    /** Going through the gallery, or null while it is not. */
    val looking: StateFlow<Job?> = running.asStateFlow()

    val allowed: Boolean
        get() = Permissions.any { context.checkSelfPermission(it) == PackageManager.PERMISSION_GRANTED }

    /** Reads the gallery again. Safe to call at every start and after every permission change. */
    fun refresh() {
        if (running.value?.isActive == true) return
        if (!allowed) {
            state.value = emptyList()
            return
        }
        val job = scope.launch {
            val known = readCache()
            val pictures = newestPictures()
            val ids = pictures.mapTo(HashSet()) { it.id }
            // Yesterday's answer shows at once, without the pictures deleted since.
            state.value = known.values.filterNotNull().filter { it.id in ids }.spread()
            scan(pictures, known)
        }
        running.value = job
        // By then the next one may be on its way.
        job.invokeOnCompletion { running.compareAndSet(job, null) }
    }

    private class Picture(val id: Long, val takenAt: Long)

    private fun newestPictures(): List<Picture> {
        val columns = arrayOf(
            MediaStore.Images.Media._ID,
            MediaStore.Images.Media.DATE_ADDED,
            MediaStore.Images.Media.RELATIVE_PATH,
        )
        val camera = ArrayList<Picture>()
        val other = ArrayList<Picture>()
        val cursor = runCatching {
            context.contentResolver.query(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI, columns, null, null,
                "${MediaStore.Images.Media.DATE_ADDED} DESC",
            )
        }.getOrNull() ?: return emptyList()
        cursor.use {
            while (it.moveToNext() && camera.size < MAX_LOOKED_AT) {
                val picture = Picture(it.getLong(0), it.getLong(1))
                val path = it.getString(2).orEmpty()
                when {
                    path.contains("Screenshots", ignoreCase = true) -> Unit
                    path.startsWith("DCIM/") -> camera += picture
                    else -> other += picture
                }
            }
        }
        return (camera + other).take(MAX_LOOKED_AT)
    }

    private fun CoroutineScope.scan(pictures: List<Picture>, known: Map<Long, Shot?>) {
        val seen = LinkedHashMap<Long, Shot?>()
        val detector = FaceDetection.getClient(
            FaceDetectorOptions.Builder()
                .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
                .setMinFaceSize(MIN_FACE)
                .build(),
        )
        try {
            for (picture in pictures) {
                ensureActive()
                val shot = if (picture.id in known) {
                    known[picture.id]
                } else {
                    try {
                        val thumb = context.contentResolver.loadThumbnail(
                            ContentUris.withAppendedId(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, picture.id),
                            Size(480, 480), null,
                        )
                        val faces = Tasks.await(detector.process(InputImage.fromBitmap(thumb, 0)))
                        faces.maxByOrNull { it.boundingBox.width() }?.boundingBox
                            ?.takeIf { it.width() >= thumb.width * MIN_FACE }
                            ?.let {
                                Shot(
                                    picture.id, picture.takenAt,
                                    it.exactCenterX() / thumb.width,
                                    it.exactCenterY() / thumb.height,
                                    it.width().toFloat() / thumb.width,
                                )
                            }
                    } catch (e: CancellationException) {
                        throw e
                    } catch (_: Exception) {
                        null // A picture that cannot be read is a picture without a person.
                    }
                }
                seen[picture.id] = shot
                if (shot != null) {
                    // Few and large steps, since every one of them can change who is in a picture.
                    val found = seen.values.filterNotNull().moments()
                    val next = Steps.firstOrNull { it > state.value.size }
                    if (next != null && found.size >= next) state.value = found
                    if (found.size >= ENOUGH) break
                }
            }
        } finally {
            detector.close()
        }
        state.value = seen.values.filterNotNull().spread()
        writeCache(seen)
    }

    /** One picture per moment, so a burst of the same smile does not fill the app. */
    private fun List<Shot>.moments(): List<Shot> {
        val kept = ArrayList<Shot>()
        for (shot in this) {
            if (kept.none { kotlin.math.abs(it.takenAt - shot.takenAt) < SAME_MOMENT_SECONDS }) kept += shot
        }
        return kept
    }

    /** The moments, or every picture when the whole gallery has only a few. */
    private fun List<Shot>.spread(): List<Shot> = moments().takeIf { it.size >= FEW } ?: take(ENOUGH)

    private fun readCache(): Map<Long, Shot?> = runCatching {
        cache.readLines().associate { line ->
            val p = line.split(',')
            val id = p[0].toLong()
            id to if (p.size < 5) null else Shot(id, p[1].toLong(), p[2].toFloat(), p[3].toFloat(), p[4].toFloat())
        }
    }.getOrDefault(emptyMap())

    private fun writeCache(seen: Map<Long, Shot?>) {
        runCatching {
            cache.writeText(
                seen.entries.joinToString("\n") { (id, s) ->
                    if (s == null) "$id" else "$id,${s.takenAt},${s.faceX},${s.faceY},${s.faceWidth}"
                },
            )
        }
    }

    companion object {
        val Permissions = arrayOf(
            Manifest.permission.READ_MEDIA_IMAGES,
            Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED,
        )
        private const val MAX_LOOKED_AT = 900
        private const val ENOUGH = 40
        private const val FEW = 12
        private val Steps = intArrayOf(4, FEW)
        private const val MIN_FACE = 0.1f
        private const val SAME_MOMENT_SECONDS = 30
    }
}
