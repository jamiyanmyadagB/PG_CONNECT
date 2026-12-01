package com.pgconnect.app.debug

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.pgconnect.app.designsystem.theme.AppRole

/** Debug-only host for the design gallery; not part of the release app. */
class DesignGalleryActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        val role = intent
            .getStringExtra("role")
            ?.let { name -> AppRole.entries.firstOrNull { it.name.equals(name, ignoreCase = true) } }
            ?: AppRole.RESIDENT
        val reduced = if (intent.hasExtra("reduced")) intent.getBooleanExtra("reduced", false) else null
        setContent {
            DesignGalleryScreen(initialRole = role, initialReduced = reduced)
        }
    }
}
