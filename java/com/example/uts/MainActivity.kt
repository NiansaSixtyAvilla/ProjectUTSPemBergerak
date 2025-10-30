package com.example.uts

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight

import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.uts.ui.theme.PengingatMinumTheme
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PengingatMinumTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    PengingatMinumScreen(context = this)
                }
            }
        }
    }
}

@Composable
fun PengingatMinumScreen(context: Context) {
    val sharedPref = context.getSharedPreferences("MinumApp", Context.MODE_PRIVATE)
    var jumlahGelas by remember { mutableStateOf(sharedPref.getInt("jumlah_gelas", 0)) }
    val targetGelas = 8

    val riwayat = remember {
        mutableStateListOf<String>().apply {
            addAll(sharedPref.getStringSet("riwayat_minum", emptySet()) ?: emptySet())
        }
    }

    fun simpanJumlahGelas(jumlah: Int) {
        sharedPref.edit().putInt("jumlah_gelas", jumlah).apply()
    }

    fun simpanRiwayat(riwayat: List<String>) {
        sharedPref.edit().putStringSet("riwayat_minum", riwayat.toSet()).apply()
    }

    val progress = jumlahGelas / targetGelas.toFloat()

    // 🌈 Background gradasi lembut
    val gradientBrush = Brush.verticalGradient(
        colors = listOf(
            Color(0xFFB993D6), // Ungu pastel lembut
            Color(0xFF8CA6DB)  // Biru muda keunguan
        )
    )


    // 🩵 Gunakan Google Font tanpa Provider (API baru Compose)
    val poppinsFont = FontFamily.SansSerif

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(brush = gradientBrush)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.hydration),
                contentDescription = "Air Minum",
                modifier = Modifier
                    .size(100.dp)
                    .padding(8.dp)
            )

            Text(
                "Pengingat Minum Air",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                fontFamily = poppinsFont
            )
            Spacer(modifier = Modifier.height(16.dp))

            LinearProgressIndicator(
                progress = progress.coerceIn(0f, 1f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp)
                    .clip(CircleShape),
                color = Color.White,
                trackColor = Color.White.copy(alpha = 0.3f)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "${(progress * 100).toInt()}% dari target harian",
                color = Color.White,
                fontSize = 14.sp,
                fontFamily = poppinsFont
            )

            Spacer(modifier = Modifier.height(16.dp))
            Text(
                "Hari ini kamu sudah minum:",
                color = Color.White,
                fontSize = 16.sp,
                fontFamily = poppinsFont
            )
            Text(
                text = "$jumlahGelas / $targetGelas Gelas",
                fontSize = 38.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                fontFamily = poppinsFont
            )

            Spacer(modifier = Modifier.height(24.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                Button(
                    onClick = {
                        if (jumlahGelas < targetGelas) {
                            jumlahGelas++
                            simpanJumlahGelas(jumlahGelas)
                            val waktu = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
                            riwayat.add("Minum gelas ke-$jumlahGelas pada $waktu")
                            simpanRiwayat(riwayat)
                        }
                    },
                    modifier = Modifier.size(80.dp),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0078FF))
                ) {
                    Text("+1", fontSize = 20.sp, fontFamily = poppinsFont, color = Color.White)
                }

                Button(
                    onClick = {
                        jumlahGelas = 0
                        riwayat.clear()
                        simpanJumlahGelas(jumlahGelas)
                        simpanRiwayat(riwayat)
                    },
                    modifier = Modifier.size(80.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE57373)),
                    shape = CircleShape
                ) {
                    Text("↺", fontSize = 20.sp, fontFamily = poppinsFont, color = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = if (jumlahGelas >= targetGelas)
                    "🎉 Hebat! Kamu sudah cukup minum hari ini 💧"
                else
                    "Tetap semangat! Minum air lagi yuk 💧",
                color = Color.White,
                fontFamily = poppinsFont
            )

            Spacer(modifier = Modifier.height(30.dp))

            Text(
                text = "Riwayat Minum Hari Ini:",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                fontFamily = poppinsFont
            )
            Spacer(modifier = Modifier.height(8.dp))
            if (riwayat.isEmpty()) {
                Text("Belum ada catatan minum hari ini.", color = Color.White, fontFamily = poppinsFont)
            } else {
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    riwayat.sorted().forEach { item ->
                        Text(
                            text = "• $item",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontFamily = poppinsFont
                        )
                    }
                }
            }
        }
    }
}
