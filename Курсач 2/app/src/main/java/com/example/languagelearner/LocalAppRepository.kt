package com.example.languagelearner

import androidx.compose.runtime.staticCompositionLocalOf
import com.example.languagelearner.data.AppRepository

val LocalAppRepository = staticCompositionLocalOf<AppRepository> {
    error("AppRepository is not provided")
}

