package com.charan.wizsy.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.UUID

/** Minimal Google Drive v3 REST client (HTTPS only). Every call needs an OAuth access token from [DriveSync]. */
object DriveApi {
    private const val BASE = "https://www.googleapis.com/drive/v3"
    private const val UPLOAD = "https://www.googleapis.com/upload/drive/v3"
    private const val FOLDER_MIME = "application/vnd.google-apps.folder"
    /** Drive ids are URL-safe base64-ish; anything else is rejected before it reaches a query. */
    private val ID = Regex("^[A-Za-z0-9_-]{10,200}$")

    data class DriveFile(val id: String, val name: String, val modifiedTime: String)

    class DriveException(val code: Int, message: String) : IOException(message)

    /** Accepts a folder link (…/folders/<id>, …?id=<id>) or a bare id. Returns null if it doesn't look like one. */
    fun parseFolderId(input: String): String? {
        val trimmed = input.trim()
        val fromUrl = Regex("/folders/([A-Za-z0-9_-]+)").find(trimmed)?.groupValues?.get(1)
            ?: Regex("[?&]id=([A-Za-z0-9_-]+)").find(trimmed)?.groupValues?.get(1)
        return (fromUrl ?: trimmed).takeIf { ID.matches(it) }
    }

    fun folderUrl(folderId: String) = "https://drive.google.com/drive/folders/$folderId"

    suspend fun createFolder(token: String, name: String): String {
        val body = JSONObject().put("name", name).put("mimeType", FOLDER_MIME).toString()
        return JSONObject(http("POST", "$BASE/files?fields=id", token, "application/json; charset=UTF-8", body)).getString("id")
    }

    /** Share files in [folderId], newest first. */
    suspend fun listShareFiles(token: String, folderId: String): List<DriveFile> {
        val id = requireId(folderId)
        val q = "'$id' in parents and (name contains '${FriendShare.DRIVE_FILE_PREFIX}' or " +
            "name contains '${FriendShare.LEGACY_DRIVE_FILE_PREFIX}') and trashed = false"
        val url = "$BASE/files?q=${enc(q)}&orderBy=modifiedTime%20desc&pageSize=100" +
            "&fields=${enc("files(id,name,modifiedTime)")}&supportsAllDrives=true&includeItemsFromAllDrives=true"
        val files = JSONObject(http("GET", url, token)).optJSONArray("files") ?: return emptyList()
        return (0 until files.length()).map {
            val f = files.getJSONObject(it)
            DriveFile(f.getString("id"), f.optString("name"), f.optString("modifiedTime"))
        }
    }

    suspend fun download(token: String, fileId: String): String =
        http("GET", "$BASE/files/${requireId(fileId)}?alt=media&supportsAllDrives=true", token)

    /** Creates [name] in [folderId], or replaces its content if it already exists. Returns the file id. */
    suspend fun upload(token: String, folderId: String, name: String, content: String): String {
        val existing = listShareFiles(token, folderId).firstOrNull { it.name == name }
        if (existing != null) {
            // HttpURLConnection has no PATCH; Google APIs accept the method override header.
            http("POST", "$UPLOAD/files/${existing.id}?uploadType=media", token, "application/json; charset=UTF-8", content, methodOverride = "PATCH")
            return existing.id
        }
        val boundary = "odt-${UUID.randomUUID()}"
        val metadata = JSONObject().put("name", name).put("mimeType", "application/json")
            .put("parents", org.json.JSONArray().put(requireId(folderId))).toString()
        val body = buildString {
            append("--$boundary\r\nContent-Type: application/json; charset=UTF-8\r\n\r\n$metadata\r\n")
            append("--$boundary\r\nContent-Type: application/json; charset=UTF-8\r\n\r\n$content\r\n")
            append("--$boundary--")
        }
        val response = http("POST", "$UPLOAD/files?uploadType=multipart&fields=id", token, "multipart/related; boundary=$boundary", body)
        return JSONObject(response).getString("id")
    }

    private fun requireId(id: String): String = id.takeIf { ID.matches(it) } ?: throw IllegalArgumentException("Invalid Drive id")

    private fun enc(value: String) = URLEncoder.encode(value, "UTF-8").replace("+", "%20")

    private suspend fun http(
        method: String,
        url: String,
        token: String,
        contentType: String? = null,
        body: String? = null,
        methodOverride: String? = null,
    ): String = withContext(Dispatchers.IO) {
        val connection = URL(url).openConnection() as HttpURLConnection
        try {
            connection.requestMethod = method
            connection.connectTimeout = 15_000
            connection.readTimeout = 30_000
            connection.setRequestProperty("Authorization", "Bearer $token")
            methodOverride?.let { connection.setRequestProperty("X-HTTP-Method-Override", it) }
            if (body != null) {
                connection.doOutput = true
                contentType?.let { connection.setRequestProperty("Content-Type", it) }
                connection.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            }
            val code = connection.responseCode
            if (code !in 200..299) {
                val error = connection.errorStream?.bufferedReader()?.use { it.readText() }.orEmpty()
                val message = runCatching { JSONObject(error).getJSONObject("error").getString("message") }.getOrNull()
                throw DriveException(code, message ?: "Drive request failed ($code)")
            }
            connection.inputStream.bufferedReader().use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }
}
