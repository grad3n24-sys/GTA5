package com.example.gtavlauncher

import android.content.Intent
import android.content.SharedPreferences
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var prefs: SharedPreferences
    private lateinit var btnMain: Button
    private lateinit var btnModeStory: Button
    private lateinit var btnModeOnline: Button
    private lateinit var tvStatus: TextView
    private lateinit var tvPath: TextView

    private var currentMode = "story"

    private val folderPicker = registerForActivityResult(
        ActivityResultContracts.OpenDocumentTree()
    ) { uri: Uri? ->
        if (uri != null) {
            contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            )
            prefs.edit().putString("gta5_folder_uri", uri.toString()).apply()
            updateUi()
            Toast.makeText(this, "Папка сохранена", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        prefs = getSharedPreferences("gtav_launcher_prefs", MODE_PRIVATE)

        btnMain = findViewById(R.id.btnMain)
        btnModeStory = findViewById(R.id.btnModeStory)
        btnModeOnline = findViewById(R.id.btnModeOnline)
        tvStatus = findViewById(R.id.tvStatus)
        tvPath = findViewById(R.id.tvPath)

        btnModeStory.setOnClickListener {
            currentMode = "story"
            updateUi()
        }

        btnModeOnline.setOnClickListener {
            currentMode = "online"
            updateUi()
        }

        btnMain.setOnClickListener {
            val savedUri = prefs.getString("gta5_folder_uri", null)
            if (savedUri.isNullOrEmpty()) {
                folderPicker.launch(null)
            } else {
                launchGame(savedUri, currentMode)
            }
        }

        updateUi()
    }

    private fun updateUi() {
        val savedUri = prefs.getString("gta5_folder_uri", null)
        val modeLabel = if (currentMode == "online") "ОНЛАЙН" else "СЮЖЕТ"

        if (savedUri.isNullOrEmpty()) {
            btnMain.text = "НАЙТИ ПАПКУ"
            tvStatus.text = "Первый вход: выберите папку GTA 5 ($modeLabel)"
            tvPath.text = "Путь не выбран"
        } else {
            btnMain.text = "ИГРАТЬ"
            tvStatus.text = "Игра готова ($modeLabel)"
            tvPath.text = savedUri
        }
    }

    private fun launchGame(folderUri: String, mode: String) {
        Toast.makeText(
            this,
            "Запуск [$mode]: $folderUri",
            Toast.LENGTH_LONG
        ).show()
    }
}
