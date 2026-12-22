
package id.rjk.os.lockscreen

import android.app.WallpaperManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.LinearGradient
import android.graphics.Shader
import android.graphics.Rect
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight

private data class WallpaperPreset(
    val name: String,
    val colors: List<Long>
)

private val presets = listOf(
    WallpaperPreset("Midnight", listOf(0xFF263B59, 0xFF101522)),
    WallpaperPreset("Ocean", listOf(0xFF176B87, 0xFF071C35)),
    WallpaperPreset("Graphite", listOf(0xFF555B66, 0xFF111318))
)

private fun createWallpaper(colors: List<Long>): Bitmap {
    val bitmap = Bitmap.createBitmap(
        1080, 1920, Bitmap.Config.ARGB_8888
    )

    val canvas = Canvas(bitmap)
    val paint = Paint().apply {
        shader = LinearGradient(
            0f, 0f, 1080f, 1920f,
            colors.map { it.toInt() }.toIntArray(),
            null,
            Shader.TileMode.CLAMP
        )
    }

    canvas.drawRect(Rect(0, 0, 1080, 1920), paint)
    return bitmap
}

private fun decodeImage(context: Context, uri: Uri): Bitmap? {
    val resolver = context.contentResolver

    val bounds = BitmapFactory.Options().apply {
        inJustDecodeBounds = true
    }

    resolver.openInputStream(uri)?.use {
        BitmapFactory.decodeStream(it, null, bounds)
    } ?: return null

    var sampleSize = 1
    while (
        bounds.outWidth / sampleSize > 1600 ||
        bounds.outHeight / sampleSize > 2400
    ) {
        sampleSize *= 2
    }

    val options = BitmapFactory.Options().apply {
        inSampleSize = sampleSize
        inPreferredConfig = Bitmap.Config.ARGB_8888
    }

    return resolver.openInputStream(uri)?.use {
        BitmapFactory.decodeStream(it, null, options)
    }
}

@Composable
fun WallpaperScreen() {
    val context = LocalContext.current

    var message by remember {
        mutableStateOf("Pilih wallpaper untuk lock screen")
    }

    var applying by remember {
        mutableStateOf(false)
    }

    fun applyWallpaper(bitmap: Bitmap) {
        try {
            applying = true

            WallpaperManager.getInstance(context).setBitmap(
                bitmap,
                null,
                true,
                WallpaperManager.FLAG_LOCK
            )

            message = "Wallpaper lock screen berhasil diterapkan."
        } catch (e: Exception) {
            message = "Gagal menerapkan wallpaper: ${e.message}"
        } finally {
            applying = false
        }
    }

    val galleryPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            try {
                applying = true
                val bitmap = decodeImage(context, uri)

                if (bitmap != null) {
                    applyWallpaper(bitmap)
                } else {
                    message = "Gambar tidak dapat dibaca."
                }
            } catch (e: Exception) {
                message = "Gagal membaca gambar: ${e.message}"
            } finally {
                applying = false
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF101522))
            .padding(20.dp)
    ) {
        Text(
            "Wallpaper",
            color = Color.White,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(8.dp))

        Text(
            "Customize your lock screen",
            color = Color.LightGray,
            fontSize = 14.sp
        )

        Spacer(Modifier.height(22.dp))

        Button(
            onClick = {
                galleryPicker.launch("image/*")
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !applying
        ) {
            Text("Pilih dari Galeri")
        }

        Spacer(Modifier.height(24.dp))

        Text(
            "RJK OS Collection",
            color = Color.White,
            fontSize = 17.sp,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(Modifier.height(14.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(presets) { preset ->
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .clickable(enabled = !applying) {
                            applyWallpaper(createWallpaper(preset.colors))
                        }
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(0.58f)
                            .background(
                                androidx.compose.ui.graphics.Brush.verticalGradient(
                                    preset.colors.map { Color(it) }
                                ),
                                RoundedCornerShape(20.dp)
                            ),
                        contentAlignment = Alignment.BottomStart
                    ) {
                        Text(
                            preset.name,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        if (applying) {
            CircularProgressIndicator(color = Color.White)
        }

        Text(
            message,
            color = Color.LightGray,
            fontSize = 13.sp
        )
    }
}
