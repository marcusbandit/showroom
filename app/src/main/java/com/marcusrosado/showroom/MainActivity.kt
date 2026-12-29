package com.marcusrosado.showroom

import android.app.Application
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.marcusrosado.showroom.data.ColorStore
import com.marcusrosado.showroom.data.People
import com.marcusrosado.showroom.data.Updates
import com.marcusrosado.showroom.ui.App
import com.marcusrosado.showroom.ui.IntroStore

class ShowroomApp : Application() {
    val colors by lazy { ColorStore(this) }
    val people by lazy { People(this) }
    val updates by lazy { Updates(this) }
    val intro by lazy { IntroStore(this) }
}

class MainActivity : ComponentActivity() {
    /** An element to open, from `am start --es open <id>`. scripts/tour.sh walks the app with it. */
    private var wanted by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Android ends the splash by itself. With a listener for it, it would move the splash into this
        // window first, and the app shows through for a frame on the way.
        val app = application as ShowroomApp
        if (savedInstanceState == null) wanted = intent.getStringExtra("open")
        setContent { App(app.colors, app.people, app.updates, app.intro, wanted) { wanted = null } }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        wanted = intent.getStringExtra("open")
    }
}
