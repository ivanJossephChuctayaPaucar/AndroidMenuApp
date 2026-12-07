package com.example.menulauncher

import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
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

    private lateinit var tvStatus: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvStatus = findViewById(R.id.tvStatus)

        findViewById<Button>(R.id.btnOpenRadioInfo).setOnClickListener {
            launchDirectMenu(MenuTargets.radioInfoComponents)
        }
        findViewById<Button>(R.id.btnOpenTesting).setOnClickListener {
            launchDirectMenu(MenuTargets.testingMenuComponents)
        }

        launchDirectMenu(MenuTargets.allDirectComponents())
    }

    private fun launchDirectMenu(targets: List<Pair<String, String>>) {
        val errors = mutableListOf<String>()
        for ((pkg, cls) in targets) {
            val intent = Intent(Intent.ACTION_MAIN).apply {
                component = ComponentName(pkg, cls)
            }
            try {
                startActivity(intent)
                tvStatus.text = "Abierto: $cls"
                return
            } catch (e: SecurityException) {
                errors.add("$cls: bloqueado por el sistema (SecurityException)")
            } catch (e: ActivityNotFoundException) {
                errors.add("$cls: no encontrado")
            } catch (e: Exception) {
                errors.add("$cls: ${e.javaClass.simpleName}")
            }
        }

        val summary = "No se pudo abrir directamente sin marcador.\n" + errors.joinToString("\n")
        tvStatus.text = summary
        Toast.makeText(this, "Este dispositivo bloqueó el acceso directo al menú oculto", Toast.LENGTH_LONG).show()
    }
}
