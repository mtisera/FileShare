package com.fileshare

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.webkit.MimeTypeMap
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ShareActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_share)

        val uris = mutableListOf<Uri>()
        when (intent?.action) {
            Intent.ACTION_SEND -> {
                intent.getParcelableExtra<Uri>(Intent.EXTRA_STREAM)?.let { uris.add(it) }
            }
            Intent.ACTION_SEND_MULTIPLE -> {
                intent.getParcelableArrayListExtra<Uri>(Intent.EXTRA_STREAM)?.let { uris.addAll(it) }
            }
        }

        val tvStatus = findViewById<TextView>(R.id.tvStatus)
        val progressBar = findViewById<ProgressBar>(R.id.progressBar)
        val btnClose = findViewById<Button>(R.id.btnClose)

        if (uris.isEmpty()) {
            tvStatus.text = "No se recibieron archivos."
            btnClose.visibility = View.VISIBLE
            btnClose.setOnClickListener { finish() }
            return
        }

        val server = Prefs.getServer(this)
        val share = Prefs.getShare(this)
        if (server.isEmpty() || share.isEmpty()) {
            tvStatus.text = "Abrí FileShare, completá los datos del servidor y tocá 'Guardar' antes de compartir."
            btnClose.visibility = View.VISIBLE
            btnClose.setOnClickListener { finish() }
            return
        }

        val files = uris.map { uri ->
            val name = getFileName(uri) ?: fallbackName(uri)
            Pair(uri, name)
        }

        val namesPreview = files.take(3).joinToString(", ") { it.second }
        tvStatus.text = "Subiendo ${uris.size} archivo(s) a $server...\n$namesPreview"
        progressBar.visibility = View.VISIBLE

        lifecycleScope.launch {
            val result = withContext(Dispatchers.IO) {
                try {
                    val uploaded = SmbHelper.uploadFiles(
                        this@ShareActivity, files,
                        server, share,
                        Prefs.getPath(this@ShareActivity),
                        Prefs.getUsername(this@ShareActivity),
                        Prefs.getPassword(this@ShareActivity)
                    )
                    "Listo: $uploaded archivo(s) enviados correctamente."
                } catch (e: Exception) {
                    "Error al subir: ${e.message}"
                }
            }
            progressBar.visibility = View.GONE
            tvStatus.text = result
            btnClose.visibility = View.VISIBLE
        }

        btnClose.setOnClickListener { finish() }
    }

    private fun getFileName(uri: Uri): String? {
        var name: String? = null
        contentResolver.query(uri, arrayOf(android.provider.OpenableColumns.DISPLAY_NAME), null, null, null)?.use {
            if (it.moveToFirst()) name = it.getString(0)
        }
        return name?.takeIf { it.isNotBlank() } ?: uri.lastPathSegment?.takeIf { it.isNotBlank() }
    }

    private fun fallbackName(uri: Uri): String {
        val ext = contentResolver.getType(uri)?.let { mime ->
            MimeTypeMap.getSingleton().getExtensionFromMimeType(mime)?.let { ".$it" }
        } ?: ""
        return "file_${System.currentTimeMillis()}$ext"
    }
}
