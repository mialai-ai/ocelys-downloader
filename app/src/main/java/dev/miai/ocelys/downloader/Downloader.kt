// Attention : Code généré par IA
package dev.miai.ocelys.downloader

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import java.io.IOException
import java.net.URL
import java.util.concurrent.atomic.AtomicBoolean
import javax.net.ssl.HttpsURLConnection

/**
 * Téléchargement d'un modèle ou d'un pack, uniquement sur appui explicite.
 *
 * Garde-fous : HTTPS seulement, hôtes épinglés, aucune redirection suivie,
 * taille exacte et empreinte SHA-256 vérifiées pour chaque fichier
 * (compressé puis décompressé pour les packs gzip), bascule tout-ou-rien
 * une fois le pack entier vérifié, annulation possible à tout moment.
 * Aucun service, aucun arrière-plan : si l'écran se ferme, le
 * téléchargement s'arrête et la préparation est supprimée.
 */
object Downloader {

    private val ALLOWED_HOSTS = setOf(
        "raw.githubusercontent.com",
        "storage.googleapis.com"
    )

    fun hasConnection(context: Context): Boolean {
        val manager = context.getSystemService(ConnectivityManager::class.java) ?: return false
        val network = manager.activeNetwork ?: return false
        val capabilities = manager.getNetworkCapabilities(network) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    /**
     * Télécharge et installe [model] (tous ses fichiers). À appeler depuis
     * un fil d'arrière-plan. Lève [IOException] avec un message en français
     * en cas d'échec ; dans ce cas l'installation précédente reste intacte
     * et aucun partiel n'est conservé.
     */
    fun download(
        context: Context,
        model: ModelInfo,
        cancelled: AtomicBoolean,
        onProgress: (downloadedBytes: Long, totalBytes: Long) -> Unit
    ) {
        val total = model.downloadSizeBytes
        var completedBefore = 0L
        var lastReported = 0L
        try {
            ModelStore.cleanupParts(context, model)
            for (file in model.files) {
                if (cancelled.get()) throw IOException("Téléchargement annulé.")
                downloadFile(context, file, cancelled) { fileBytes ->
                    val downloaded = completedBefore + fileBytes
                    if (downloaded - lastReported >= 128 * 1024 || downloaded == total) {
                        lastReported = downloaded
                        onProgress(downloaded, total)
                    }
                }
                completedBefore += file.downloadSizeBytes
                onProgress(completedBefore, total)
            }
            ModelStore.commitParts(context, model)
        } catch (error: Exception) {
            ModelStore.cleanupParts(context, model)
            if (error is IOException) throw error
            throw IOException("Échec du téléchargement : ${error.message ?: "erreur inconnue"}")
        }
    }

    private fun downloadFile(
        context: Context,
        file: ModelFile,
        cancelled: AtomicBoolean,
        onBytes: (Long) -> Unit
    ) {
        val url = URL(file.url)
        require(url.protocol == "https" && url.host in ALLOWED_HOSTS) {
            "Source de modèle refusée : ${file.url}"
        }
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
            if (announced != -1L && announced != file.downloadSizeBytes) {
                throw IOException(
                    "Taille annoncée inattendue pour ${file.fileName} " +
                        "($announced octets, ${file.downloadSizeBytes} attendus). " +
                        "Téléchargement refusé."
                )
            }
            connection.inputStream.use { input ->
                ModelStore.stageFromStream(context, file, input, cancelled, onBytes)
            }
        } finally {
            connection?.disconnect()
        }
    }
}
