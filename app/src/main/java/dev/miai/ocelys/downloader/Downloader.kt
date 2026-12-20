// Attention : Code généré par IA
package dev.miai.ocelys.downloader

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import java.io.FileOutputStream
import java.io.IOException
import java.net.URL
import java.security.MessageDigest
import java.util.concurrent.atomic.AtomicBoolean
import javax.net.ssl.HttpsURLConnection

/**
 * Téléchargement d'un modèle, uniquement sur appui explicite de l'utilisateur.
 *
 * Garde-fous : HTTPS seulement, hôte épinglé, aucune redirection suivie,
 * taille exacte imposée pendant la lecture, empreinte SHA-256 vérifiée avant
 * installation atomique, annulation possible à tout moment. Aucun service,
 * aucun arrière-plan : si l'écran se ferme, le téléchargement s'arrête.
 */
object Downloader {

    private const val ALLOWED_HOST = "raw.githubusercontent.com"

    fun hasConnection(context: Context): Boolean {
        val manager = context.getSystemService(ConnectivityManager::class.java) ?: return false
        val network = manager.activeNetwork ?: return false
        val capabilities = manager.getNetworkCapabilities(network) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    /**
     * Télécharge et installe [model]. À appeler depuis un fil d'arrière-plan.
     * Lève [IOException] avec un message en français en cas d'échec ; dans ce
     * cas aucun fichier partiel n'est conservé comme modèle installé.
     */
    fun download(
        context: Context,
        model: ModelInfo,
        cancelled: AtomicBoolean,
        onProgress: (downloadedBytes: Long, totalBytes: Long) -> Unit
    ) {
        val url = URL(model.url)
        require(url.protocol == "https" && url.host == ALLOWED_HOST) {
            "Source de modèle refusée : ${model.url}"
        }
        val part = ModelStore.partFileFor(context, model)
        val target = ModelStore.fileFor(context, model)
        if (part.exists()) part.delete()

        var connection: HttpsURLConnection? = null
        try {
            connection = (url.openConnection() as HttpsURLConnection).apply {
                connectTimeout = 15_000
                readTimeout = 30_000
                instanceFollowRedirects = false
                setRequestProperty("User-Agent", "OcelysDownloader/${BuildConfig.VERSION_NAME}")
            }
            val code = connection.responseCode
            if (code != HttpsURLConnection.HTTP_OK) {
                throw IOException("Le serveur a répondu $code. Réessaie plus tard.")
            }
            val announced = connection.contentLengthLong
            if (announced != -1L && announced != model.sizeBytes) {
                throw IOException(
                    "Taille annoncée inattendue ($announced octets, " +
                        "${model.sizeBytes} attendus). Téléchargement refusé."
                )
            }
            val digest = MessageDigest.getInstance("SHA-256")
            var downloaded = 0L
            var lastReported = 0L
            connection.inputStream.use { input ->
                FileOutputStream(part).use { output ->
                    val buffer = ByteArray(64 * 1024)
                    while (true) {
                        if (cancelled.get()) throw IOException("Téléchargement annulé.")
                        val read = input.read(buffer)
                        if (read <= 0) break
                        downloaded += read
                        if (downloaded > model.sizeBytes) {
                            throw IOException(
                                "Le fichier reçu dépasse la taille attendue. " +
                                    "Téléchargement refusé."
                            )
                        }
                        digest.update(buffer, 0, read)
                        output.write(buffer, 0, read)
                        if (downloaded - lastReported >= 128 * 1024) {
                            lastReported = downloaded
                            onProgress(downloaded, model.sizeBytes)
                        }
                    }
                    output.fd.sync()
                }
            }
            onProgress(downloaded, model.sizeBytes)
            if (downloaded != model.sizeBytes) {
                throw IOException(
                    "Téléchargement incomplet ($downloaded octets sur " +
                        "${model.sizeBytes}). Rien n'a été installé."
                )
            }
            val actualSha = digest.digest().joinToString("") { "%02x".format(it) }
            if (actualSha != model.sha256) {
                throw IOException(
                    "Empreinte du fichier différente de celle attendue. " +
                        "Fichier refusé et supprimé."
                )
            }
            if (target.exists()) target.delete()
            if (!part.renameTo(target)) {
                throw IOException("Impossible d'installer le modèle téléchargé.")
            }
        } catch (error: Exception) {
            if (part.exists()) part.delete()
            if (error is IOException) throw error
            throw IOException("Échec du téléchargement : ${error.message ?: "erreur inconnue"}")
        } finally {
            connection?.disconnect()
        }
    }
}
