package com.example.languagelearner

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.lifecycle.lifecycleScope
import com.example.languagelearner.data.AppDatabase
import com.example.languagelearner.data.AppRepository
import com.example.languagelearner.ui.AppNav
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val db = AppDatabase.getInstance(applicationContext)
        val repo = AppRepository(db)

        lifecycleScope.launch(Dispatchers.IO) {
            repo.initializeIfNeeded()
        }

        setContent {
            CompositionLocalProvider(LocalAppRepository provides repo) {
                MaterialTheme {
                    Surface {
                        AppNav()
                    }
                }
            }
        }
    }
}

