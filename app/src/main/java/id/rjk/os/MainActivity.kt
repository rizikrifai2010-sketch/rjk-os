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

private val Background = Color(0xFF101522)
private val Glass = Color(0x24FFFFFF)
private val TextPrimary = Color(0xFFF5F6FA)
private val TextSecondary = Color(0xFFAAB4C5)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = android.graphics.Color.TRANSPARENT
        window.navigationBarColor = android.graphics.Color.TRANSPARENT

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

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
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
                .padding(horizontal = 24.dp, vertical = 28.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "RJK OS",
                        color = TextPrimary,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "A New Android Experience",
                        color = TextSecondary,
                        fontSize = 11.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .background(Glass, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("R", color = TextPrimary, fontSize = 18.sp)
                }
            }

            Spacer(modifier = Modifier.height(90.dp))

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

            Spacer(modifier = Modifier.height(32.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Glass,
                        RoundedCornerShape(28.dp)
                    )
                    .padding(20.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        "LIQUID GLASS",
                        color = TextSecondary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Designed for simplicity.",
                        color = TextPrimary,
                        fontSize = 16.sp
                    )
                }
                Text(
                    "✦",
                    color = Color(0xFFB7D6FF),
                    fontSize = 28.sp
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Color(0x30FFFFFF),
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
}
