
package id.rjk.os

import android.os.Bundle
import android.content.Context
import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import id.rjk.os.appdrawer.AppDrawer
import id.rjk.os.appdrawer.LauncherApp
import id.rjk.os.appdrawer.loadInstalledApps
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Background = Color(0xFF101522)
private val Glass = Color(0x30FFFFFF)
private val TextPrimary = Color(0xFFF5F6FA)
private val TextSecondary = Color(0xFFAAB4C5)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                RJKHomeScreen()
            }
        }
    }
}

private fun launchApp(context: Context, app: LauncherApp) {
    val intent = context.packageManager
        .getLaunchIntentForPackage(app.packageName)

    intent?.let {
        it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(it)
    }
}

@Composable
fun RJKHomeScreen() {
    var selectedPage by remember { mutableStateOf("Home") }

    val context = LocalContext.current
    val apps = remember {
        loadInstalledApps(context)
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
            "EEEE, d MMMM yyyy",
            Locale("id", "ID")
        ).format(Date(currentTime))
    }

    Box(modifier = Modifier.fillMaxSize()) {

        when (selectedPage) {
            "Apps" -> AppDrawer()

            "Settings" -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Background),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "RJK OS Settings\nComing Next",
                        color = TextPrimary,
                        fontSize = 20.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }

            else -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(0xFF263B59),
                                    Color(0xFF19263D),
                                    Background
                                )
                            )
                        )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(
                                start = 24.dp,
                                end = 24.dp,
                                top = 24.dp,
                                bottom = 100.dp
                            )
                    ) {
                        Text(
                            "RJK OS",
                            color = TextPrimary,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(Modifier.height(90.dp))

                        Text(
                            clock,
                            color = TextPrimary,
                            fontSize = 76.sp,
                            fontWeight = FontWeight.Light,
                            letterSpacing = (-3).sp
                        )

                        Text(
                            date,
                            color = TextSecondary,
                            fontSize = 14.sp
                        )

                        Spacer(Modifier.height(38.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(28.dp))
                                .background(Glass)
                                .padding(20.dp)
                        ) {
                            Column {
                                Text(
                                    "YOUR SPACE",
                                    color = TextSecondary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 2.sp
                                )

                                Spacer(Modifier.height(8.dp))

                                Text(
                                    "A simpler way to use Android.",
                                    color = TextPrimary,
                                    fontSize = 17.sp
                                )
                            }
                        }

                        Spacer(Modifier.weight(1f))

                        Text(
                            "Aplikasi",
                            color = TextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )

                        Spacer(Modifier.height(14.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(28.dp))
                                .background(Color(0xCC263143))
                                .padding(
                                    horizontal = 12.dp,
                                    vertical = 16.dp
                                ),
                            horizontalArrangement =
                                Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            apps.take(4).forEach { app ->
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable {
                                            launchApp(context, app)
                                        }
                                        .padding(4.dp),
                                    horizontalAlignment =
                                        Alignment.CenterHorizontally
                                ) {
                                    Image(
                                        bitmap = app.icon,
                                        contentDescription = app.name,
                                        modifier = Modifier.size(42.dp)
                                    )

                                    Spacer(Modifier.height(7.dp))

                                    Text(
                                        app.name,
                                        color = TextPrimary,
                                        fontSize = 10.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(16.dp)
                .clip(RoundedCornerShape(30.dp))
                .background(Color(0xCC263143))
                .padding(8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            listOf("Home", "Apps", "Settings").forEach { page ->
                val active = selectedPage == page

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            if (active) Color(0x40FFFFFF)
                            else Color.Transparent
                        )
                        .clickable {
                            selectedPage = page
                        }
                        .padding(vertical = 13.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        page,
                        color = if (active) TextPrimary
                        else TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = if (active) FontWeight.Bold
                        else FontWeight.Normal
                    )
                }
            }
        }
    }
}
