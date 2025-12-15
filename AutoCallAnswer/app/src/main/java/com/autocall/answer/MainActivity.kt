package com.autocall.answer

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.autocall.answer.databinding.ActivityMainBinding
import com.autocall.answer.service.CallAnswerService
import com.autocall.answer.util.PreferenceManager

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var preferenceManager: PreferenceManager

    companion object {
        private const val PERMISSION_REQUEST_CODE = 100
        private val REQUIRED_PERMISSIONS = arrayOf(
            Manifest.permission.READ_PHONE_STATE,
            Manifest.permission.ANSWER_PHONE_CALLS,
            Manifest.permission.CALL_PHONE
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        preferenceManager = PreferenceManager(this)

        setupUI()
        checkPermissions()
    }

    override fun onResume() {
        super.onResume()
        updateToggleState()
    }

    private fun setupUI() {
        // Set initial toggle state
        binding.autoAnswerSwitch.isChecked = preferenceManager.isAutoAnswerEnabled()

        // Toggle switch listener
        binding.autoAnswerSwitch.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                if (hasAllPermissions()) {
                    enableAutoAnswer()
                } else {
                    binding.autoAnswerSwitch.isChecked = false
                    requestPermissions()
                }
            } else {
                disableAutoAnswer()
            }
        }

        // Card click also toggles
        binding.mainCard.setOnClickListener {
            binding.autoAnswerSwitch.toggle()
        }

        // Settings button
        binding.settingsButton.setOnClickListener {
            openAppSettings()
        }

        // Info button
        binding.infoButton.setOnClickListener {
            showInfoDialog()
        }

        updateStatusText()
    }

    private fun updateToggleState() {
        val isEnabled = preferenceManager.isAutoAnswerEnabled()
        binding.autoAnswerSwitch.isChecked = isEnabled
        updateStatusText()
    }

    private fun updateStatusText() {
        val isEnabled = preferenceManager.isAutoAnswerEnabled()
        if (isEnabled) {
            binding.statusText.text = getString(R.string.status_active)
            binding.statusText.setTextColor(ContextCompat.getColor(this, R.color.status_active))
            binding.statusIcon.setImageResource(R.drawable.ic_check_circle)
            binding.statusIcon.setColorFilter(ContextCompat.getColor(this, R.color.status_active))
            binding.mainCard.setCardBackgroundColor(ContextCompat.getColor(this, R.color.card_active))
        } else {
            binding.statusText.text = getString(R.string.status_inactive)
            binding.statusText.setTextColor(ContextCompat.getColor(this, R.color.status_inactive))
            binding.statusIcon.setImageResource(R.drawable.ic_cancel)
            binding.statusIcon.setColorFilter(ContextCompat.getColor(this, R.color.status_inactive))
            binding.mainCard.setCardBackgroundColor(ContextCompat.getColor(this, R.color.card_inactive))
        }
    }

    private fun enableAutoAnswer() {
        preferenceManager.setAutoAnswerEnabled(true)
        startCallAnswerService()
        updateStatusText()
        Toast.makeText(this, R.string.auto_answer_enabled, Toast.LENGTH_SHORT).show()
    }

    private fun disableAutoAnswer() {
        preferenceManager.setAutoAnswerEnabled(false)
        stopCallAnswerService()
        updateStatusText()
        Toast.makeText(this, R.string.auto_answer_disabled, Toast.LENGTH_SHORT).show()
    }

    private fun startCallAnswerService() {
        val serviceIntent = Intent(this, CallAnswerService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(serviceIntent)
        } else {
            startService(serviceIntent)
        }
    }

    private fun stopCallAnswerService() {
        val serviceIntent = Intent(this, CallAnswerService::class.java)
        stopService(serviceIntent)
    }

    private fun hasAllPermissions(): Boolean {
        return REQUIRED_PERMISSIONS.all {
            ContextCompat.checkSelfPermission(this, it) == PackageManager.PERMISSION_GRANTED
        }
    }

    private fun checkPermissions() {
        if (!hasAllPermissions()) {
            // Show explanation if needed
            val shouldShowRationale = REQUIRED_PERMISSIONS.any {
                ActivityCompat.shouldShowRequestPermissionRationale(this, it)
            }

            if (shouldShowRationale) {
                showPermissionRationaleDialog()
            }
        } else if (preferenceManager.isAutoAnswerEnabled()) {
            // Restart service if permissions are granted and auto-answer was enabled
            startCallAnswerService()
        }
    }

    private fun requestPermissions() {
        ActivityCompat.requestPermissions(this, REQUIRED_PERMISSIONS, PERMISSION_REQUEST_CODE)
    }

    private fun showPermissionRationaleDialog() {
        AlertDialog.Builder(this)
            .setTitle(R.string.permission_required_title)
            .setMessage(R.string.permission_required_message)
            .setPositiveButton(R.string.grant_permissions) { _, _ ->
                requestPermissions()
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.isNotEmpty() && grantResults.all { it == PackageManager.PERMISSION_GRANTED }) {
                // All permissions granted
                binding.autoAnswerSwitch.isChecked = true
                enableAutoAnswer()
            } else {
                // Some permissions denied
                Toast.makeText(this, R.string.permissions_denied, Toast.LENGTH_LONG).show()
                
                // Check if user selected "Don't ask again"
                val permanentlyDenied = REQUIRED_PERMISSIONS.any {
                    !ActivityCompat.shouldShowRequestPermissionRationale(this, it) &&
                    ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
                }
                
                if (permanentlyDenied) {
                    showSettingsDialog()
                }
            }
        }
    }

    private fun showSettingsDialog() {
        AlertDialog.Builder(this)
            .setTitle(R.string.permission_required_title)
            .setMessage(R.string.permission_settings_message)
            .setPositiveButton(R.string.open_settings) { _, _ ->
                openAppSettings()
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun openAppSettings() {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", packageName, null)
        }
        startActivity(intent)
    }

    private fun showInfoDialog() {
        AlertDialog.Builder(this)
            .setTitle(R.string.app_name)
            .setMessage(R.string.info_message)
            .setPositiveButton(R.string.ok, null)
            .show()
    }
}

