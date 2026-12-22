package id.rjk.os

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.rjk.os.appdrawer.AppDrawer

private val Background = Color(0xFF101522)
private val Glass = Color(0x24FFFFFF)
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

@Composable
fun RJKHomeScreen() {
    var selectedPage by remember { mutableStateOf("Home") }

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
                        "Settings — Coming Next",
                        color = TextPrimary,
                        fontSize = 20.sp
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
                                    Color(0xFF141D30),
                                    Background
                                )
                            )
                        )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp)
                    ) {
                        Text(
                            "RJK OS",
                            color = TextPrimary,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(Modifier.height(100.dp))

                        Text(
                            "Welcome",
                            color = TextSecondary,
                            fontSize = 15.sp
                        )

                        Text(
                            "RJK OS",
                            color = TextPrimary,
                            fontSize = 48.sp,
                            fontWeight = FontWeight.Light
                        )

                        Text(
                            "Your Android, reimagined.",
                            color = TextSecondary,
                            fontSize = 14.sp
                        )

                        Spacer(Modifier.height(32.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Glass,
                                    RoundedCornerShape(28.dp)
                                )
                                .padding(20.dp)
                        ) {
                            Text(
                                "LIQUID GLASS\nDesigned for simplicity.",
                                color = TextPrimary,
                                fontSize = 16.sp
                            )
                        }

                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(16.dp)
                .background(
                    Color(0xCC263143),
                    RoundedCornerShape(30.dp)
                )
                .padding(8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            listOf("Home", "Apps", "Settings").forEach { page ->
                val active = selectedPage == page

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(
                            if (active) Color(0x40FFFFFF)
                            else Color.Transparent,
                            RoundedCornerShape(22.dp)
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
