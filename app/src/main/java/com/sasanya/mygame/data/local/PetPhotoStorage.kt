package com.sasanya.mygame.data.local

import android.content.Context
import android.net.Uri
import java.io.File
import java.util.UUID

class PetPhotoStorage(
    private val context: Context,
) {
    private val photosDir: File
        get() = File(context.filesDir, "pet_photos").apply { mkdirs() }

    fun copyFromUri(petId: String, sourceUri: String): String {
        val petDir = File(photosDir, petId).apply { mkdirs() }
        val target = File(petDir, "${UUID.randomUUID()}.jpg")
        context.contentResolver.openInputStream(Uri.parse(sourceUri)).use { input ->
            requireNotNull(input) { "Cannot open selected photo" }
            target.outputStream().use { output -> input.copyTo(output) }
        }
        return target.absolutePath
    }

    fun delete(photoPath: String) {
        val file = File(photoPath)
        if (file.exists() && file.canonicalPath.startsWith(photosDir.canonicalPath)) {
            file.delete()
        }
    }
}
