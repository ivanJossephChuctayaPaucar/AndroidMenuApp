package com.example.menulauncher

import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

object MenuTargets {
    val radioInfoComponents: List<Pair<String, String>> = listOf(
        "com.android.phone" to "com.android.phone.settings.RadioInfo",
        "com.android.phone" to "com.android.phone.RadioInfo",
        "com.android.settings" to "com.android.settings.RadioInfo",
        "com.samsung.android.settings" to "com.samsung.android.settings.RadioInfo",
    )

    val testingMenuComponents: List<Pair<String, String>> = listOf(
        "com.android.settings" to "com.android.settings.Settings\$TestingSettingsActivity",
        "com.android.settings" to "com.android.settings.TestingSettings",
        "com.android.phone" to "com.android.phone.settings.TestingSettings",
    )

    fun allDirectComponents(): List<Pair<String, String>> =
        radioInfoComponents + testingMenuComponents
}

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!launchDirectMenu(MenuTargets.allDirectComponents())) {
            Toast.makeText(this, getString(R.string.error_blocked), Toast.LENGTH_LONG).show()
        }
        finish()
    }

    private fun launchDirectMenu(targets: List<Pair<String, String>>): Boolean {
        for ((pkg, cls) in targets) {
            val intent = Intent(Intent.ACTION_MAIN).apply {
                component = ComponentName(pkg, cls)
            }
            try {
                startActivity(intent)
                return true
            } catch (_: Exception) {
                // Try the next candidate component
            }
        }
        return false
    }
}
