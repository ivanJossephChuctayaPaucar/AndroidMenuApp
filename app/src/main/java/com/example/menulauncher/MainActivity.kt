package com.example.menulauncher

import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

object MenuTargets {
    private const val RADIO_ALIAS_SUFFIX = ".RadioInfoAlias"
    private const val TESTING_ALIAS_SUFFIX = ".TestingMenuAlias"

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

    /**
     * Selects the candidate list from the activity alias that launched us.
     * A null/unknown class (launcher icon) keeps the original behaviour:
     * radio info first, then the testing menu.
     */
    fun targetsFor(launcherClass: String?): List<Pair<String, String>> = when {
        launcherClass?.endsWith(RADIO_ALIAS_SUFFIX) == true -> radioInfoComponents
        launcherClass?.endsWith(TESTING_ALIAS_SUFFIX) == true -> testingMenuComponents
        else -> allDirectComponents()
    }
}

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val targets = MenuTargets.targetsFor(intent.component?.className)
        if (launchDirectMenu(targets)) {
            finish()
            return
        }

        if (launchDialCode()) {
            Toast.makeText(this, R.string.dial_fallback, Toast.LENGTH_LONG).show()
        } else {
            Toast.makeText(this, R.string.error_blocked, Toast.LENGTH_LONG).show()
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
                Log.i(TAG, "Menu abierto: $pkg/$cls")
                return true
            } catch (e: SecurityException) {
                Log.w(TAG, "Componente bloqueado: $pkg/$cls", e)
            } catch (e: ActivityNotFoundException) {
                Log.w(TAG, "Componente inexistente: $pkg/$cls", e)
            } catch (e: Exception) {
                Log.w(TAG, "Error abriendo $pkg/$cls", e)
            }
        }
        return false
    }

    private fun launchDialCode(): Boolean {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${Uri.encode(DIAL_CODE)}"))
        return try {
            startActivity(intent)
            Log.i(TAG, "Marcador abierto con $DIAL_CODE")
            true
        } catch (e: Exception) {
            Log.w(TAG, "No se pudo abrir el marcador", e)
            false
        }
    }

    private companion object {
        const val TAG = "MenuLauncher"
        const val DIAL_CODE = "*#*#4636#*#*"
    }
}
