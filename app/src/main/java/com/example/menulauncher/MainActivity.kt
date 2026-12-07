package com.example.menulauncher

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        findViewById<Button>(R.id.btnOpen).setOnClickListener { openMenu() }
        openMenu()
    }

    private fun openMenu() {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:*%23*%234636%23*%23"))
        try {
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(this, "Failed to open menu: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }
}
