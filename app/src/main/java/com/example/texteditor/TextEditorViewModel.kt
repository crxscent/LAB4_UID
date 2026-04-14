package com.example.texteditor

import android.content.ContentResolver
import android.net.Uri
import android.provider.OpenableColumns
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter

class TextEditorViewModel : ViewModel() {

    var textContent by mutableStateOf("")
        private set

    var currentFileUri by mutableStateOf<Uri?>(null)
        private set

    var currentFileName by mutableStateOf("Untitled")
        private set

    var isModified by mutableStateOf(false)
        private set

    var statusMessage by mutableStateOf<String?>(null)
        private set

    fun onTextChange(newText: String) {
        textContent = newText
        isModified = true
    }

    fun newFile() {
        textContent = ""
        currentFileUri = null
        currentFileName = "Untitled"
        isModified = false
        statusMessage = "New file created"
    }

    fun openFile(uri: Uri, contentResolver: ContentResolver) {
        try {
            contentResolver.openInputStream(uri)?.use { inputStream ->
                val reader = BufferedReader(InputStreamReader(inputStream))
                textContent = reader.readText()
            }
            currentFileUri = uri
            currentFileName = getFileName(uri, contentResolver)
            isModified = false
            statusMessage = "Opened: $currentFileName"
        } catch (e: Exception) {
            statusMessage = "Error opening file: ${e.message}"
        }
    }

    fun saveFile(contentResolver: ContentResolver): Boolean {
        val uri = currentFileUri ?: return false
        return try {
            contentResolver.openOutputStream(uri, "wt")?.use { outputStream ->
                val writer = OutputStreamWriter(outputStream)
                writer.write(textContent)
                writer.flush()
            }
            isModified = false
            statusMessage = "Saved: $currentFileName"
            true
        } catch (e: Exception) {
            statusMessage = "Error saving file: ${e.message}"
            false
        }
    }

    fun saveFileAs(uri: Uri, contentResolver: ContentResolver) {
        try {
            contentResolver.openOutputStream(uri, "wt")?.use { outputStream ->
                val writer = OutputStreamWriter(outputStream)
                writer.write(textContent)
                writer.flush()
            }
            currentFileUri = uri
            currentFileName = getFileName(uri, contentResolver)
            isModified = false
            statusMessage = "Saved as: $currentFileName"
        } catch (e: Exception) {
            statusMessage = "Error saving file: ${e.message}"
        }
    }

    fun clearStatusMessage() {
        statusMessage = null
    }

    private fun getFileName(uri: Uri, contentResolver: ContentResolver): String {
        var name = "Untitled"
        contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (nameIndex >= 0 && cursor.moveToFirst()) {
                name = cursor.getString(nameIndex) ?: "Untitled"
            }
        }
        return name
    }
}
