package com.fileshare

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        loadPrefs()

        findViewById<Button>(R.id.btnSave).setOnClickListener {
            savePrefs()
            Toast.makeText(this, "Configuración guardada.", Toast.LENGTH_SHORT).show()
        }

        findViewById<Button>(R.id.btnTest).setOnClickListener {
            savePrefs()
            testConnection()
        }
    }

    private fun testConnection() {
        val tvResult = findViewById<TextView>(R.id.tvTestResult)
        val progress = findViewById<ProgressBar>(R.id.progressTest)

        val server = Prefs.getServer(this)
        val share = Prefs.getShare(this)
        val path = Prefs.getPath(this)
        val username = Prefs.getUsername(this)
        val password = Prefs.getPassword(this)

        if (server.isEmpty() || share.isEmpty() || username.isEmpty()) {
            tvResult.text = "Completá todos los campos antes de probar."
            tvResult.visibility = View.VISIBLE
            return
        }

        tvResult.text = "Probando conexión a smb://$server/$share/$path ..."
        tvResult.visibility = View.VISIBLE
        progress.visibility = View.VISIBLE

        lifecycleScope.launch {
            val result = withContext(Dispatchers.IO) {
                SmbHelper.testConnection(server, share, path, username, password)
            }
            progress.visibility = View.GONE
            tvResult.text = result
        }
    }

    private fun loadPrefs() {
        findViewById<EditText>(R.id.etServer).setText(
            Prefs.getServer(this).ifEmpty { "server2" })
        findViewById<EditText>(R.id.etShare).setText(
            Prefs.getShare(this).ifEmpty { "allusers" })
        findViewById<EditText>(R.id.etPath).setText(
            Prefs.getPath(this).ifEmpty { "archivos comunes" })
        findViewById<EditText>(R.id.etUsername).setText(Prefs.getUsername(this))
        findViewById<EditText>(R.id.etPassword).setText(Prefs.getPassword(this))
    }

    private fun savePrefs() {
        Prefs.saveServer(this, findViewById<EditText>(R.id.etServer).text.toString().trim())
        Prefs.saveShare(this, findViewById<EditText>(R.id.etShare).text.toString().trim())
        Prefs.savePath(this, findViewById<EditText>(R.id.etPath).text.toString().trim())
        Prefs.saveUsername(this, findViewById<EditText>(R.id.etUsername).text.toString().trim())
        Prefs.savePassword(this, findViewById<EditText>(R.id.etPassword).text.toString())
    }
}
