package com.ampwgen_android

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.ampwgen_android.core.PassphraseGenerator
import com.ampwgen_android.ui.AmpwGenScreen
import com.ampwgen_android.ui.theme.AmpwGenTheme

class MainActivity : ComponentActivity() {

    private val generator: PassphraseGenerator by lazy {
        val rawText = resources.openRawResource(R.raw.wordlist).bufferedReader().use { it.readText() }
        PassphraseGenerator(PassphraseGenerator.parseWordlist(rawText))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )

        setContent {
            AmpwGenTheme {
                AmpwGenScreen(generator = generator)
            }
        }
    }
}
