package com.m3u.smartphone

import android.content.Context
import android.content.res.Configuration
import android.os.Bundle
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.m3u.smartphone.ui.App
import com.m3u.smartphone.ui.AppViewModel
import com.m3u.smartphone.ui.common.helper.Helper
import com.m3u.smartphone.ui.common.internal.Toolkit
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    private val viewModel: AppViewModel by viewModels()
    private val helper: Helper = Helper(this)

    override fun onResume() {
        super.onResume()
        helper.applyConfiguration()
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        helper.applyConfiguration()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            Toolkit(helper) {
                Box(modifier = Modifier.fillMaxSize()) {
                    App(viewModel = viewModel)
                    SistemaApoyoAdsterra()
                }
            }
        }
    }
}

@Composable
private fun SistemaApoyoAdsterra() {
    val context = LocalContext.current
    // ⚠️ QUITAR ESPACIOS EN ESTA URL EN GEANY
    val urlDirectLink = "https://asiafilm.org/4/2076c87c90c5a1609cd9872998c62c74"

    var mostrarDialogo by remember { mutableStateOf(false) }
    var mostrarAnuncio by remember { mutableStateOf(false) }
    var segundosRestantes by remember { mutableIntStateOf(10) }

    LaunchedEffect(Unit) {
        val prefs = context.getSharedPreferences("StreamdromePrefs", Context.MODE_PRIVATE)
        val ultimaVez = prefs.getLong("ultimo_aviso_apoyo", 0L)
        val ahora = System.currentTimeMillis()
        val cuatroHorasMs = 4 * 60 * 60 * 1000L
        if (ahora - ultimaVez >= cuatroHorasMs) {
            delay(3000L)
            mostrarDialogo = true
        }
    }

    LaunchedEffect(mostrarAnuncio) {
        if (mostrarAnuncio) {
            segundosRestantes = 10
            while (segundosRestantes > 0) {
                delay(1000L)
                segundosRestantes -= 1
            }
        }
    }

    if (mostrarDialogo) {
        BackHandler(enabled = true) { }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xE6000000))
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                color = Color(0xFF050505),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(2.dp, Color(0xFF00FF66)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "🛸 STREAMDROME TV • 100% GRATIS",
                        color = Color(0xFF00FF66),
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    )
                    Text(
                        text = "Este proyecto independiente se mantiene únicamente con anuncios.\n\nAyudá a mantener los canales verificados al día mirando un anuncio patrocinado cada 4 horas (toma solo 10 segundos).",
                        color = Color.White,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 13.sp,
                        lineHeight = 19.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Button(
                        onClick = {
                            val prefs = context.getSharedPreferences("StreamdromePrefs", Context.MODE_PRIVATE)
                            prefs.edit().putLong("ultimo_aviso_apoyo", System.currentTimeMillis()).apply()
                            mostrarDialogo = false
                            mostrarAnuncio = true
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF00FF66),
                            contentColor = Color.Black
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "💚 APOYAR EL PROYECTO (VER ANUNCIO)",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }

    if (mostrarAnuncio) {
        BackHandler(enabled = true) {
            if (segundosRestantes <= 0) {
                mostrarAnuncio = false
            }
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            Button(
                onClick = { if (segundosRestantes <= 0) mostrarAnuncio = false },
                enabled = segundosRestantes <= 0,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF00FF66),
                    contentColor = Color.Black,
                    disabledContainerColor = Color(0xFF112218),
                    disabledContentColor = Color(0xFF00FF66)
                ),
                shape = RoundedCornerShape(0.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (segundosRestantes > 0)
                        "⏳ GRACIAS POR APOYAR • PODÉS CERRAR EN ${segundosRestantes}s"
                    else
                        "✖ CERRAR ANUNCIO Y VER TV",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }

            AndroidView(
                factory = { ctx ->
                    WebView(ctx).apply {
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.userAgentString = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"
                        webViewClient = WebViewClient()
                        loadUrl(urlDirectLink)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )
        }
    }
}
