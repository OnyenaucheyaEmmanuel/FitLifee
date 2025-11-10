package com.emmanuel.fitlife

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.emmanuel.fitlife.ui.navigation.FitLifeNavGraph
import com.emmanuel.fitlife.ui.theme.FitLifeTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val sharedText = if (intent?.action == Intent.ACTION_SEND && intent.type == "text/plain") {
            intent.getStringExtra(Intent.EXTRA_TEXT)
        } else null

        setContent {
            FitLifeTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    FitLifeNavGraph(sharedImportText = sharedText)
                }
            }
        }
    }
}
