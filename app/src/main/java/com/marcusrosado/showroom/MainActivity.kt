package com.marcusrosado.showroom

import android.animation.ValueAnimator
import android.app.Application
import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.view.SurfaceView
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.window.SplashScreenView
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
import java.time.Duration
import java.time.Instant

class ShowroomApp : Application() {
    val colors by lazy { ColorStore(this) }
    val people by lazy { People(this) }
    val updates by lazy { Updates(this) }
    val intro by lazy { IntroStore(this) }
}

class MainActivity : ComponentActivity() {
    /** An element to open, from `am start --es open <id>`. scripts/tour.sh walks the app with it. */
    private var wanted by mutableStateOf<String?>(null)

    /** The logo is gone and the app can be seen. */
    private var arrived by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        splashScreen.setOnExitAnimationListener(::leaveSplash)
        val app = application as ShowroomApp
        if (savedInstanceState == null) wanted = intent.getStringExtra("open")
        setContent { App(app.colors, app.people, app.updates, app.intro, wanted, { arrived }) { wanted = null } }
    }

    /** Lets the logo finish what it began, however soon the app is ready, and then fades to the app. */
    private fun leaveSplash(splash: SplashScreenView) {
        // The app under it is live already, and must not get taps nobody can aim.
        splash.isClickable = true
        val began = splash.iconAnimationStart
        // The logo keeps to the phone's animation speed.
        val length = splash.iconAnimationDuration?.let { Duration.ofMillis((it.toMillis() * ValueAnimator.getDurationScale()).toLong()) }
        val left = if (began == null || length == null || !ValueAnimator.areAnimatorsEnabled()) 0L
        else Duration.between(Instant.now(), began + length).toMillis().coerceIn(0, length.toMillis())
        splash.postDelayed({
            // The system draws its logo on a surface of its own, which cannot fade with the rest.
            splash.iconView?.let { icon ->
                val done = ImageView(this).apply { setImageResource(R.drawable.logo_done) }
                // That surface shows only the middle two thirds of the drawing, without its margin.
                val size = if (icon is SurfaceView) icon.width * 3 / 2 else icon.width
                splash.addView(done, FrameLayout.LayoutParams(size, size, Gravity.CENTER))
                // The two reach the screen apart, so the surface stays until the picture under it is there.
                splash.viewTreeObserver.registerFrameCommitCallback {
                    splash.postOnAnimation { splash.postOnAnimation { icon.visibility = View.INVISIBLE } }
                }
                splash.invalidate()
            }
            splash.animate().alpha(0f).setStartDelay(100).setDuration(180).withEndAction { splash.remove(); arrived = true }
        }, left)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        wanted = intent.getStringExtra("open")
    }
}
