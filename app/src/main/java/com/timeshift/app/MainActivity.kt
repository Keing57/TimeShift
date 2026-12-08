package com.timeshift.app

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.net.toUri
import com.timeshift.app.widget.TimeoutWidgetProvider

class MainActivity : ComponentActivity() {

    private val writeSettingsLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            if (Settings.System.canWrite(this)) {
                TimeoutWidgetProvider.refreshAllWidgets(this)
                showToastAndFinish(R.string.permission_granted)
            } else {
                showToastAndFinish(R.string.permission_denied)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (Settings.System.canWrite(this)) {
            showToastAndFinish(R.string.permission_already_granted)
        } else {
            Toast.makeText(this, R.string.permission_required, Toast.LENGTH_SHORT).show()
            val intent = Intent(
                Settings.ACTION_MANAGE_WRITE_SETTINGS,
                "package:$packageName".toUri()
            )
            writeSettingsLauncher.launch(intent)
        }
    }

    private fun showToastAndFinish(messageResId: Int) {
        Toast.makeText(this, messageResId, Toast.LENGTH_SHORT).show()
        finish()
    }
}
