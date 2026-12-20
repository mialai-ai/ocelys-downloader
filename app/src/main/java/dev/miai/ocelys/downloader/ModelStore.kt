// Attention : Code généré par IA
package dev.miai.ocelys.downloader

import android.content.Context
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.InputStream
import java.security.MessageDigest

/** Stockage privé des modèles téléchargés, dans le dossier interne de l'app. */
object ModelStore {

    fun modelsDir(context: Context): File =
        File(context.filesDir, "models").apply { mkdirs() }

    fun fileFor(context: Context, model: ModelInfo): File =
        File(modelsDir(context), model.fileName)

    fun partFileFor(context: Context, model: ModelInfo): File =
        File(modelsDir(context), model.fileName + ".part")

    /** Installé = fichier présent avec exactement la taille attendue. */
    fun isInstalled(context: Context, model: ModelInfo): Boolean {
        val file = fileFor(context, model)
        return file.isFile && file.length() == model.sizeBytes
    }

    fun installedBytes(context: Context): Long =
        Catalog.models.filter { isInstalled(context, it) }.sumOf { it.sizeBytes }

    fun delete(context: Context, model: ModelInfo): Boolean {
        val file = fileFor(context, model)
        val part = partFileFor(context, model)
        if (part.exists()) part.delete()
        return !file.exists() || file.delete()
    }

    /** Empreinte SHA-256 hexadécimale en minuscules, lue en flux borné. */
    fun sha256Of(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buffer = ByteArray(64 * 1024)
            while (true) {
                val read = input.read(buffer)
                if (read <= 0) break
                digest.update(buffer, 0, read)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    /**
     * Import manuel d'un fichier modèle choisi par l'utilisateur, sans
     * réseau. Même exigence que le téléchargement : taille exacte et
     * empreinte SHA-256 épinglée, sinon refus et suppression du partiel.
     * À appeler depuis un fil d'arrière-plan.
     */
    fun importFrom(context: Context, model: ModelInfo, input: InputStream) {
        val part = partFileFor(context, model)
        val target = fileFor(context, model)
        if (part.exists()) part.delete()
        try {
            val digest = MessageDigest.getInstance("SHA-256")
            var copied = 0L
            FileOutputStream(part).use { output ->
                val buffer = ByteArray(64 * 1024)
                while (true) {
                    val read = input.read(buffer)
                    if (read <= 0) break
                    copied += read
                    if (copied > model.sizeBytes) {
                        throw IOException(
                            "Ce fichier dépasse la taille attendue pour " +
                                "${model.displayName}. Import refusé."
                        )
                    }
                    digest.update(buffer, 0, read)
                    output.write(buffer, 0, read)
                }
                output.fd.sync()
            }
            if (copied != model.sizeBytes) {
                throw IOException(
                    "Taille inattendue ($copied octets, ${model.sizeBytes} " +
                        "attendus). Ce n'est pas le modèle ${model.displayName} attendu."
                )
            }
            val actualSha = digest.digest().joinToString("") { "%02x".format(it) }
            if (actualSha != model.sha256) {
                throw IOException(
                    "Empreinte différente de celle attendue. Fichier refusé."
                )
            }
            if (target.exists()) target.delete()
            if (!part.renameTo(target)) {
                throw IOException("Impossible d'installer le modèle importé.")
            }
        } catch (error: Exception) {
            if (part.exists()) part.delete()
            if (error is IOException) throw error
            throw IOException("Échec de l'import : ${error.message ?: "erreur inconnue"}")
        }
    }

    /** Vérification complète : taille exacte puis empreinte exacte. */
    fun verify(context: Context, model: ModelInfo): Boolean {
        if (!isInstalled(context, model)) return false
        return sha256Of(fileFor(context, model)) == model.sha256
    }
}
