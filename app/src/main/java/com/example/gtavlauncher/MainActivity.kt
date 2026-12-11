package com.example.gtavlauncher

import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import java.io.File
import java.io.FileOutputStream

class MainActivity : AppCompatActivity() {

    private lateinit var prefs: SharedPreferences
    private lateinit var btnMain: Button
    private lateinit var btnChangeFolder: Button
    private lateinit var btnModeStory: Button
    private lateinit var btnModeOnline: Button
    private lateinit var btnInstallMod: Button
    private lateinit var tvGameTitle: TextView
    private lateinit var tvStatus: TextView
    private lateinit var tvPath: TextView
    private lateinit var tvModsCount: TextView
    private lateinit var tvModsList: TextView

    private var currentMode = "story"

    private val folderPicker = registerForActivityResult(
        ActivityResultContracts.OpenDocumentTree()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                )
            } catch (_: SecurityException) {
            }

            val folderLabel = resolveFolderLabel(uri)
            prefs.edit()
                .putString("gta5_folder_uri", uri.toString())
                .putString("gta5_folder_label", folderLabel)
                .apply()

            updateUi()
            Toast.makeText(this, "Папка выбрана: $folderLabel", Toast.LENGTH_SHORT).show()
        }
    }

    private val modFilePicker = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { modUri: Uri? ->
        if (modUri != null) {
            installModFromUri(modUri)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        prefs = getSharedPreferences("gtav_launcher_prefs", MODE_PRIVATE)

        btnMain = findViewById(R.id.btnMain)
        btnChangeFolder = findViewById(R.id.btnChangeFolder)
        btnModeStory = findViewById(R.id.btnModeStory)
        btnModeOnline = findViewById(R.id.btnModeOnline)
        btnInstallMod = findViewById(R.id.btnInstallMod)
        tvGameTitle = findViewById(R.id.tvGameTitle)
        tvStatus = findViewById(R.id.tvStatus)
        tvPath = findViewById(R.id.tvPath)
        tvModsCount = findViewById(R.id.tvModsCount)
        tvModsList = findViewById(
