package id.rjk.os.appdrawer

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import android.graphics.drawable.BitmapDrawable
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.ImageBitmap
import android.graphics.Canvas
import android.graphics.Bitmap

data class LauncherApp(
    val name: String,
    val packageName: String,
    val icon: ImageBitmap
)

fun loadInstalledApps(context: Context): List<LauncherApp> {
    val packageManager = context.packageManager

    val intent = Intent(Intent.ACTION_MAIN).apply {
        addCategory(Intent.CATEGORY_LAUNCHER)
    }

    return packageManager.queryIntentActivities(intent, 0)
        .mapNotNull { info ->
            try {
                val drawable = info.loadIcon(packageManager)
                val bitmap = Bitmap.createBitmap(
                    128,
                    128,
                    Bitmap.Config.ARGB_8888
                )

                val canvas = Canvas(bitmap)
                drawable.setBounds(0, 0, 128, 128)
                drawable.draw(canvas)

                LauncherApp(
                    name = info.loadLabel(packageManager).toString(),
                    packageName = info.activityInfo.packageName,
                    icon = bitmap.asImageBitmap()
                )
            } catch (e: Exception) {
                null
            }
        }
        .distinctBy { it.packageName }
        .sortedBy { it.name.lowercase() }
}

@Composable
fun AppDrawer() {
    val context = LocalContext.current

    var search by remember { mutableStateOf("") }

    val apps = remember {
        loadInstalledApps(context)
    }

    val filteredApps = apps.filter {
        it.name.contains(search, ignoreCase = true)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF101522))
            .padding(20.dp)
    ) {
        Text(
            "Applications",
            color = Color.White,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(18.dp))

        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text("Search applications")
            },
            singleLine = true,
            shape = RoundedCornerShape(20.dp)
        )

        Spacer(Modifier.height(20.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            items(filteredApps) { app ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable {
                            val launchIntent =
                                context.packageManager
                                    .getLaunchIntentForPackage(
                                        app.packageName
                                    )

                            launchIntent?.let {
                                context.startActivity(it)
                            }
                        }
                        .padding(5.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        bitmap = app.icon,
                        contentDescription = app.name,
                        modifier = Modifier.size(48.dp)
                    )

                    Spacer(Modifier.height(7.dp))

                    Text(
                        app.name,
                        color = Color.White,
                        fontSize = 10.sp,
                        maxLines = 2
                    )
                }
            }
        }
    }
}
