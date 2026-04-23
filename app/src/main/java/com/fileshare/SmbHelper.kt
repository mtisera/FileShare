package com.fileshare

import android.content.Context
import android.net.Uri
import com.hierynomus.msdtyp.AccessMask
import com.hierynomus.mssmb2.SMB2CreateDisposition
import com.hierynomus.mssmb2.SMB2ShareAccess
import com.hierynomus.smbj.SMBClient
import com.hierynomus.smbj.auth.AuthenticationContext
import com.hierynomus.smbj.share.DiskShare
import java.net.UnknownHostException

object SmbHelper {

    fun testConnection(server: String, share: String, path: String, username: String, password: String): String {
        val client = SMBClient()
        return try {
            val conn = client.connect(server)
            val auth = AuthenticationContext(username, password.toCharArray(), null)
            val session = conn.authenticate(auth)
            val diskShare = session.connectShare(share) as DiskShare
            val smbPath = path.replace("/", "\\")
            val exists = diskShare.folderExists(smbPath)
            diskShare.close()
            conn.close()
            if (exists) "CONECTADO correctamente a:\n\\\\$server\\$share\\$path"
            else "Carpeta no encontrada:\n\\\\$server\\$share\\$path"
        } catch (e: UnknownHostException) {
            "No se pudo resolver el servidor '${e.message}'.\nAndroid no resuelve nombres NetBIOS.\nUsá la dirección IP del servidor (ej: 192.168.1.10)"
        } catch (e: Exception) {
            "Error de conexión: ${e.javaClass.simpleName}: ${e.message}"
        } finally {
            client.close()
        }
    }

    fun uploadFiles(
        ctx: Context,
        files: List<Pair<Uri, String>>,
        server: String,
        share: String,
        path: String,
        username: String,
        password: String
    ): Int {
        val client = SMBClient()
        var uploaded = 0
        val conn = client.connect(server)
        val auth = AuthenticationContext(username, password.toCharArray(), null)
        val session = conn.authenticate(auth)
        val diskShare = session.connectShare(share) as DiskShare
        val smbPath = path.replace("/", "\\")

        try {
            ensureDir(diskShare, smbPath)

            for ((uri, name) in files) {
                val filePath = "$smbPath\\$name"
                if (diskShare.fileExists(filePath)) {
                    uploaded++
                    continue
                }
                val smbFile = diskShare.openFile(
                    filePath,
                    setOf(AccessMask.GENERIC_WRITE),
                    null,
                    setOf(SMB2ShareAccess.FILE_SHARE_WRITE),
                    SMB2CreateDisposition.FILE_OVERWRITE_IF,
                    null
                )
                ctx.contentResolver.openInputStream(uri)?.use { input ->
                    smbFile.outputStream.use { output -> input.copyTo(output) }
                }
                uploaded++
            }
        } finally {
            diskShare.close()
            conn.close()
            client.close()
        }
        return uploaded
    }

    private fun ensureDir(share: DiskShare, path: String) {
        val parts = path.split("\\")
        var current = ""
        for (part in parts) {
            if (part.isEmpty()) continue
            current = if (current.isEmpty()) part else "$current\\$part"
            if (!share.folderExists(current)) share.mkdir(current)
        }
    }
}
