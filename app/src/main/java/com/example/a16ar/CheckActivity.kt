package com.example.a16ar

import android.app.Activity
import android.content.Intent
import android.os.*
import android.widget.*
import com.google.ar.core.ArCoreApk
import com.google.ar.core.Config
import com.google.ar.core.Session

class CheckActivity : Activity() {
    private lateinit var log: TextView
    private var askInstall = true

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        log = TextView(this).apply { textSize = 16f; setPadding(32, 96, 32, 32); setTextIsSelectable(true) }
        val test = Button(this).apply { text = "Test ARCore session"; setOnClickListener { testSession() } }
        val marker = Button(this).apply {
            text = "Marker AR (no ARCore)"
            setOnClickListener { startActivity(Intent(context, MarkerActivity::class.java)) }
        }
        setContentView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            addView(test); addView(marker); addView(ScrollView(context).apply { addView(log) })
        })
        say("${Build.MODEL} (${Build.DEVICE}), Android ${Build.VERSION.RELEASE}, API ${Build.VERSION.SDK_INT}")
        say(Build.FINGERPRINT)
        ArCoreApk.getInstance().checkAvailabilityAsync(this) { say("Availability: $it") }
    }

    private fun say(s: String) = log.append("$s\n\n")

    private fun testSession() {
        try {
            val status = ArCoreApk.getInstance().requestInstall(this, askInstall)
            if (status == ArCoreApk.InstallStatus.INSTALL_REQUESTED) { askInstall = false; return }
            val s = Session(this)
            say("Session OK. Depth: ${s.isDepthModeSupported(Config.DepthMode.AUTOMATIC)}")
            s.close()
        } catch (e: Exception) {
            say("ARCore failed: ${e.javaClass.simpleName}: ${e.message}")
            askInstall = true
        }
    }
}
