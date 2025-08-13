package com.example.lainassistant

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import com.example.lainassistant.databinding.ActivityMainBinding
import com.example.lainassistant.db.AppDatabase
import com.example.lainassistant.service.WakeWordService
import com.example.lainassistant.ui.CameraFragment
import com.example.lainassistant.viewmodel.AssistantViewModel

class MainActivity : AppCompatActivity() {
    private lateinit var viewModel: AssistantViewModel
    private lateinit var binding: ActivityMainBinding

    private val requestPermissions = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { _ ->
        // No-op
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        viewModel = ViewModelProvider(this)[AssistantViewModel::class.java]
        viewModel.setDatabase(AppDatabase.getDatabase(this))

        ensurePermissions()

        // Запуск сервиса wake-word
        startForegroundService(Intent(this, WakeWordService::class.java))

        // UI
        supportFragmentManager.beginTransaction()
            .replace(com.example.lainassistant.R.id.fragment_container, CameraFragment())
            .commit()
    }

    private fun ensurePermissions() {
        val toRequest = mutableListOf<String>()
        val required = arrayOf(
            Manifest.permission.RECORD_AUDIO,
            Manifest.permission.CAMERA
        )
        required.forEach {
            if (ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED) {
                toRequest += it
            }
        }
        if (toRequest.isNotEmpty()) {
            requestPermissions.launch(toRequest.toTypedArray())
        }
    }
}