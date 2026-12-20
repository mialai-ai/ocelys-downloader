// Attention : Code généré par IA
package dev.miai.ocelys.downloader

import android.content.Context
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.InputStream
import java.security.MessageDigest
import java.util.concurrent.atomic.AtomicBoolean
import java.util.zip.GZIPInputStream

/**
 * Stockage privé des modèles téléchargés, dans le dossier interne de l'app.
 *
 * Un pack multi-fichiers est tout-ou-rien : chaque fichier est d'abord
 * vérifié en zone de préparation (`.part`), et la bascule vers les noms
 * définitifs n'a lieu qu'une fois tout le pack vérifié. Un échec ou une
 * annulation supprime la préparation et laisse l'installation précédente
 * intacte.
 */
object ModelStore {

    fun modelsDir(context: Context): File =
        File(context.filesDir, "models").apply { mkdirs() }

    fun fileFor(context: Context, file: ModelFile): File =
        File(modelsDir(context), file.fileName)

    /** Fichier de préparation, jamais servi par le bridge. */
    fun partFileFor(context: Context, file: ModelFile): File =
        File(modelsDir(context), file.fileName + ".part")

    /** Fichier téléchargé brut en préparation (avant décompression). */
    fun downloadPartFileFor(context: Context, file: ModelFile): File =
        File(modelsDir(context), file.fileName + ".download.part")

    /** Installé = tous les fichiers du pack présents, tailles exactes. */
    fun isInstalled(context: Context, model: ModelInfo): Boolean =
        model.files.all { file ->
            val installed = fileFor(context, file)
            installed.isFile && installed.length() == file.installedSizeBytes
        }

    fun isFileInstalled(context: Context, file: ModelFile): Boolean {
        val installed = fileFor(context, file)
        return installed.isFile && installed.length() == file.installedSizeBytes
    }

    fun installedBytes(context: Context): Long =
        Catalog.models.filter { isInstalled(context, it) }.sumOf { it.sizeBytes }

    fun delete(context: Context, model: ModelInfo): Boolean {
        var ok = true
        for (file in model.files) {
            partFileFor(context, file).delete()
            downloadPartFileFor(context, file).delete()
            val installed = fileFor(context, file)
            if (installed.exists() && !installed.delete()) ok = false
        }
        return ok
    }

    fun cleanupParts(context: Context, model: ModelInfo) {
        for (file in model.files) {
            partFileFor(context, file).delete()
            downloadPartFileFor(context, file).delete()
        }
    }

    /** Empreinte SHA-256 hexadécimale en minuscules, lue en flux borné. */
    fun sha256Of(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buffer = ByteArray(64 * 1024)
            while (true) {
                if (cancelled?.get() == true) throw IOException("Annulé.")
                val read = input.read(buffer)
                if (read <= 0) break
                digest.update(buffer, 0, read)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    /**
     * Copie [input] vers [target] en imposant taille exacte et empreinte
     * SHA-256. Lève [IOException] en français sinon ; l'appelant supprime
     * le partiel.
     */
    fun copyVerified(
        input: InputStream,
        target: File,
        expectedSize: Long,
        expectedSha256: String,
        what: String,
        cancelled: AtomicBoolean? = null,
        onBytes: ((Long) -> Unit)? = null
    ) {
        val digest = MessageDigest.getInstance("SHA-256")
        var copied = 0L
        FileOutputStream(target).use { output ->
            val buffer = ByteArray(64 * 1024)
            while (true) {
                if (cancelled?.get() == true) throw IOException("Annulé.")
                val read = input.read(buffer)
                if (read <= 0) break
                copied += read
                if (copied > expectedSize) {
                    throw IOException(
                        "$what dépasse la taille attendue. Refusé et supprimé."
                    )
                }
                digest.update(buffer, 0, read)
                output.write(buffer, 0, read)
                onBytes?.invoke(copied)
            }
            output.fd.sync()
        }
        if (copied != expectedSize) {
            throw IOException(
                "$what incomplet ($copied octets sur $expectedSize). " +
                    "Rien n'a été installé."
            )
        }
        val actualSha = digest.digest().joinToString("") { "%02x".format(it) }
        if (actualSha != expectedSha256) {
            throw IOException(
                "Empreinte de $what différente de celle attendue. " +
                    "Fichier refusé et supprimé."
            )
        }
    }

    /**
     * Prépare un fichier du pack depuis son flux téléchargé/importé :
     * vérifie le flux brut (taille + empreinte), décompresse si gzip en
     * revérifiant taille + empreinte du contenu installé, laisse le
     * résultat en `.part`. Ne bascule rien : voir [commitParts].
     */
    fun stageFromStream(
        context: Context,
        file: ModelFile,
        input: InputStream,
        cancelled: AtomicBoolean? = null,
        onDownloadBytes: ((Long) -> Unit)? = null
    ) {
        val rawPart = downloadPartFileFor(context, file)
        val part = partFileFor(context, file)
        rawPart.delete()
        part.delete()
        copyVerified(
            input, rawPart, file.downloadSizeBytes, file.downloadSha256,
            "Le fichier ${file.fileName}", cancelled, onDownloadBytes
        )
        if (file.gzip) {
            rawPart.inputStream().use { raw ->
                GZIPInputStream(raw).use { gunzipped ->
                    copyVerified(
                        gunzipped, part, file.installedSizeBytes,
                        file.installedSha256, "Le contenu de ${file.fileName}",
                        cancelled
                    )
                }
            }
            rawPart.delete()
        } else {
            if (!rawPart.renameTo(part)) {
                throw IOException("Impossible de préparer ${file.fileName}.")
            }
        }
    }

    /**
     * Bascule tout le pack préparé vers les noms définitifs. À n'appeler
     * qu'après [stageFromStream] réussi pour chaque fichier.
     */
    fun commitParts(context: Context, model: ModelInfo) {
        for (file in model.files) {
            val part = partFileFor(context, file)
            if (!part.isFile || part.length() != file.installedSizeBytes) {
                cleanupParts(context, model)
                throw IOException(
                    "Pack incomplet : ${file.fileName} manquant. Rien n'a été installé."
                )
            }
        }
        for (file in model.files) {
            val target = fileFor(context, file)
            if (target.exists()) target.delete()
            if (!partFileFor(context, file).renameTo(target)) {
                throw IOException("Impossible d'installer ${file.fileName}.")
            }
        }
    }

    /** Vérification complète d'un fichier installé : taille puis empreinte. */
    fun verifyFile(context: Context, file: ModelFile): Boolean {
        val installed = fileFor(context, file)
        if (!installed.isFile || installed.length() != file.installedSizeBytes) return false
        return sha256Of(installed) == file.installedSha256
    }

    /** Vérification complète du pack : chaque fichier, taille et empreinte. */
    fun verify(context: Context, model: ModelInfo): Boolean =
        model.files.all { verifyFile(context, it) }
}
