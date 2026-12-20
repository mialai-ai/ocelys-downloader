// Attention : Code généré par IA
package dev.miai.ocelys.downloader

import android.content.Context
import android.content.pm.PackageManager
import android.os.Binder
import java.security.MessageDigest

/**
 * Vérification de l'appelant du bridge, façon Breezy Weather mais stricte :
 * le bridge doit être activé par l'utilisateur (désactivé par défaut) et
 * l'appelant doit être Ocelys, package ET certificat de signature épinglés.
 * Toute autre application est refusée, même si elle connaît l'adresse du
 * ContentProvider. Seule exception : Ocelys Downloader lui-même, pour le
 * bouton « Tester le bridge » (même UID, garanti par Android).
 */
object CallerVerifier {

    fun requireAuthorized(context: Context) {
        if (!Prefs.bridgeEnabled(context)) {
            throw SecurityException(
                "Bridge désactivé. Active « Autoriser Ocelys à récupérer les " +
                    "modèles téléchargés » dans Ocelys Downloader."
            )
        }
        val uid = Binder.getCallingUid()
        val packages = context.packageManager.getPackagesForUid(uid)?.toList().orEmpty()
        if (context.packageName in packages) return
        if (BuildConfig.OCELYS_PACKAGE !in packages) {
            throw SecurityException("Appelant refusé : ce n'est pas Ocelys.")
        }
        val fingerprints = signingCertSha256(context, BuildConfig.OCELYS_PACKAGE)
        if (fingerprints.size != 1 || fingerprints.single() != BuildConfig.OCELYS_CERT_SHA256) {
            throw SecurityException(
                "Appelant refusé : le certificat de signature d'Ocelys ne " +
                    "correspond pas à l'empreinte épinglée."
            )
        }
    }

    /** Empreintes SHA-256 (hex minuscules) des certificats signataires. */
    fun signingCertSha256(context: Context, packageName: String): List<String> {
        val info = try {
            context.packageManager.getPackageInfo(
                packageName,
                PackageManager.GET_SIGNING_CERTIFICATES
            )
        } catch (error: PackageManager.NameNotFoundException) {
            return emptyList()
        }
        val signers = info.signingInfo?.apkContentsSigners ?: return emptyList()
        return signers.map { signature ->
            MessageDigest.getInstance("SHA-256")
                .digest(signature.toByteArray())
                .joinToString("") { "%02x".format(it) }
        }
    }
}
