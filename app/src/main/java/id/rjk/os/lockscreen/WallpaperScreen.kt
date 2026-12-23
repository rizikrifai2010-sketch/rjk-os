
package id.rjk.os.lockscreen

import android.app.Activity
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
import android.os.Build
import android.graphics.ImageDecoder
import android.view.WindowInsets
import android.view.WindowInsetsController
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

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

private fun decodeImage(context: Context, uri: Uri): Bitmap {
    if (Build.VERSION.SDK_INT >= 28) {
        val source = ImageDecoder.createSource(
            context.contentResolver,
            uri
        )

        return ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
            val width = info.size.width
            val height = info.size.height

            val scale = minOf(
                1f,
                1600f / width,
                2400f / height
            )

            decoder.setTargetSize(
                (width * scale).toInt().coerceAtLeast(1),
                (height * scale).toInt().coerceAtLeast(1)
            )

            decoder.isMutableRequired = true
        }
    }

    val options = BitmapFactory.Options().apply {
        inJustDecodeBounds = true
    }

    context.contentResolver.openInputStream(uri)?.use {
        BitmapFactory.decodeStream(it, null, options)
    } ?: throw IllegalStateException("Tidak bisa membuka gambar")

    var sample = 1

    while (
        options.outWidth / sample > 1600 ||
        options.outHeight / sample > 2400
    ) {
        sample *= 2
    }

    val decodeOptions = BitmapFactory.Options().apply {
        inSampleSize = sample
        inPreferredConfig = Bitmap.Config.ARGB_8888
    }

    return context.contentResolver.openInputStream(uri)?.use {
        BitmapFactory.decodeStream(it, null, decodeOptions)
    } ?: throw IllegalStateException("Format gambar tidak didukung")
}

private fun savePreviewWallpaper(context: Context, bitmap: Bitmap) {
    val file = File(context.filesDir, "lockscreen_preview.jpg")

    FileOutputStream(file).use {
        bitmap.compress(Bitmap.CompressFormat.JPEG, 95, it)
    }
}

private fun loadPreviewWallpaper(context: Context): Bitmap? {
    val file = File(context.filesDir, "lockscreen_preview.jpg")

    return if (file.exists()) {
        BitmapFactory.decodeFile(file.absolutePath)
    } else {
        null
    }
}

@Composable
fun WallpaperScreen(
    onPreviewChanged: (Boolean) -> Unit = {}
) {
    val context = LocalContext.current

    var message by remember {
        mutableStateOf("Pilih wallpaper untuk lock screen")
    }

    var applying by remember {
        mutableStateOf(false)
    }

    var showPreview by remember {
        mutableStateOf(false)
    }

    if (showPreview) {
        LockScreenPreview(
            onBack = {
                showPreview = false
                onPreviewChanged(false)
            }
        )
        return
    }

    fun applyWallpaper(bitmap: Bitmap) {
        try {
            applying = true

            val manager = WallpaperManager.getInstance(context)

            if (!manager.isWallpaperSupported) {
                message = "Perangkat tidak mendukung wallpaper."
                return
            }

            if (!manager.isSetWallpaperAllowed) {
                message = "Perubahan wallpaper tidak diizinkan."
                return
            }

            manager.setBitmap(
                bitmap,
                null,
                true,
                WallpaperManager.FLAG_LOCK
            )

            savePreviewWallpaper(context, bitmap)
            message = "Wallpaper berhasil diterapkan."
        } catch (e: Exception) {
            message = "Gagal: ${e.javaClass.simpleName}: ${e.message}"
        } finally {
            applying = false
        }
    }

    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri == null) {
            message = "Pemilihan dibatalkan."
        } else {
            try {
                applying = true
                val bitmap = decodeImage(context, uri)
                applyWallpaper(bitmap)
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

        Text(
            "Lock Screen customization",
            color = Color.LightGray,
            fontSize = 14.sp
        )

        Spacer(Modifier.height(18.dp))

        Button(
            onClick = { picker.launch("image/*") },
            enabled = !applying,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Pilih dari Galeri")
        }

        Spacer(Modifier.height(10.dp))

        Button(
            onClick = {
                showPreview = true
                onPreviewChanged(true)
            },
            enabled = !applying,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF344966)
            )
        ) {
            Text("Preview Lock Screen")
        }

        Spacer(Modifier.height(12.dp))

        Text(
            message,
            color = Color(0xFFB9D9FF),
            fontSize = 13.sp
        )

        Spacer(Modifier.height(20.dp))

        Text(
            "RJK OS Collection",
            color = Color.White,
            fontSize = 17.sp,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(Modifier.height(12.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(presets) { preset ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(0.58f)
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            Brush.verticalGradient(
                                preset.colors.map { Color(it) }
                            )
                        )
                        .clickable(enabled = !applying) {
                            applyWallpaper(createWallpaper(preset.colors))
                        },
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

        if (applying) {
            CircularProgressIndicator(color = Color.White)
        }
    }
}

@Composable
private fun LockScreenPreview(onBack: () -> Unit) {
    val context = LocalContext.current
    val activity = context as? Activity

    DisposableEffect(Unit) {
        val controller = activity?.window?.insetsController

        controller?.hide(
            WindowInsets.Type.statusBars() or
                WindowInsets.Type.navigationBars()
        )

        controller?.systemBarsBehavior =
            WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE

        onDispose {
            controller?.show(
                WindowInsets.Type.statusBars() or
                    WindowInsets.Type.navigationBars()
            )
        }
    }

    val wallpaper = remember {
        loadPreviewWallpaper(context)
    }

    var currentTime by remember {
        mutableLongStateOf(System.currentTimeMillis())
    }

    LaunchedEffect(Unit) {
        while (true) {
            currentTime = System.currentTimeMillis()
            delay(1000)
        }
    }

    val clock = remember(currentTime) {
        SimpleDateFormat("HH:mm", Locale.getDefault())
            .format(Date(currentTime))
    }

    val date = remember(currentTime) {
        SimpleDateFormat(
            "EEEE, d MMMM",
            Locale("id", "ID")
        ).format(Date(currentTime))
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        if (wallpaper != null) {
            Image(
                bitmap = wallpaper.asImageBitmap(),
                contentDescription = "Lock Screen Wallpaper",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(0xFF263B59),
                                Color(0xFF101522)
                            )
                        )
                    )
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.Black.copy(alpha = 0.18f),
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.48f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(42.dp))

            Text(
                "R J K  O S",
                color = Color.White.copy(alpha = 0.9f),
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 3.sp
            )

            Spacer(Modifier.height(100.dp))

            Text(
                date,
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        clock.substring(0, 1),
                        color = Color.White.copy(alpha = 0.78f),
                        fontSize = 142.sp,
                        fontWeight = FontWeight.Thin,
                        letterSpacing = (-8).sp,
                        lineHeight = 130.sp
                    )

                    Text(
                        clock.substring(1, 2),
                        color = Color.White.copy(alpha = 0.78f),
                        fontSize = 142.sp,
                        fontWeight = FontWeight.Thin,
                        letterSpacing = (-8).sp,
                        lineHeight = 130.sp
                    )
                }

                Column(
                    modifier = Modifier.padding(horizontal = 1.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Spacer(Modifier.height(42.dp))

                    Box(
                        modifier = Modifier
                            .size(13.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color.White.copy(alpha = 0.78f))
                    )

                    Spacer(Modifier.height(75.dp))

                    Box(
                        modifier = Modifier
                            .size(13.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color.White.copy(alpha = 0.78f))
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        clock.substring(3, 4),
                        color = Color.White.copy(alpha = 0.78f),
                        fontSize = 142.sp,
                        fontWeight = FontWeight.Thin,
                        letterSpacing = (-8).sp,
                        lineHeight = 130.sp
                    )

                    Text(
                        clock.substring(4, 5),
                        color = Color.White.copy(alpha = 0.78f),
                        fontSize = 142.sp,
                        fontWeight = FontWeight.Thin,
                        letterSpacing = (-8).sp,
                        lineHeight = 130.sp
                    )
                }
            }

            Spacer(Modifier.weight(1f))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(Color.White.copy(alpha = 0.17f))
                    .padding(18.dp)
            ) {
                Text(
                    "RJK OS",
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(Modifier.height(30.dp))

            Text(
                "Pratinjau Lock Screen",
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 12.sp
            )

            Spacer(Modifier.height(12.dp))

            Button(
                onClick = onBack,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White.copy(alpha = 0.2f)
                )
            ) {
                Text("Kembali", color = Color.White)
            }

            Spacer(Modifier.height(12.dp))

            Text(
                "Keamanan layar kunci tetap dikelola Android.",
                color = Color.White.copy(alpha = 0.75f),
                fontSize = 10.sp,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(12.dp))
        }
    }
}
