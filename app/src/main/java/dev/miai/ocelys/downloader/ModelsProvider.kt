// Attention : Code généré par IA
package dev.miai.ocelys.downloader

import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import android.os.ParcelFileDescriptor
import java.io.FileNotFoundException

/**
 * Bridge lecture seule vers Ocelys, dans l'esprit du bridge Breezy Weather.
 *
 * - `content://dev.miai.ocelys.downloader.models/models` : catalogue local
 *   (une ligne par modèle, colonne `installed` à 1 si présent et vérifiable).
 * - `content://dev.miai.ocelys.downloader.models/models/<id>` : une ligne.
 * - Même adresse en `openFile(..., "r")` : flux du fichier modèle, après
 *   revérification complète de son empreinte SHA-256.
 *
 * Aucune écriture : insert, update et delete sont refusés. Aucune donnée de
 * l'utilisateur ne transite ici, seulement des fichiers de modèles publics.
 * Voir docs/BRIDGE.md pour le protocole complet côté Ocelys.
 */
class ModelsProvider : ContentProvider() {

    override fun onCreate(): Boolean = true

    private fun requireContext() = context ?: throw IllegalStateException("Provider sans contexte")

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?
    ): Cursor {
        val context = requireContext()
        CallerVerifier.requireAuthorized(context)
        val segments = uri.pathSegments
        val models = when {
            segments == listOf("models") -> Catalog.models
            segments.size == 2 && segments[0] == "models" ->
                listOfNotNull(Catalog.byId(segments[1]))
            else -> throw IllegalArgumentException("Adresse inconnue : $uri")
        }
        val cursor = MatrixCursor(COLUMNS)
        for (model in models) {
            cursor.addRow(
                arrayOf<Any>(
                    model.id,
                    model.displayName,
                    model.language,
                    model.kind,
                    model.fileName,
                    model.sizeBytes,
                    model.sha256,
                    model.license,
                    if (ModelStore.isInstalled(context, model)) 1 else 0
                )
            )
        }
        return cursor
    }

    override fun openFile(uri: Uri, mode: String): ParcelFileDescriptor {
        val context = requireContext()
        CallerVerifier.requireAuthorized(context)
        if (mode != "r") {
            throw SecurityException("Bridge en lecture seule : mode « $mode » refusé.")
        }
        val segments = uri.pathSegments
        if (segments.size != 2 || segments[0] != "models") {
            throw FileNotFoundException("Adresse inconnue : $uri")
        }
        val model = Catalog.byId(segments[1])
            ?: throw FileNotFoundException("Modèle inconnu : ${segments[1]}")
        if (!ModelStore.verify(context, model)) {
            throw FileNotFoundException(
                "Modèle ${model.id} absent ou empreinte invalide : " +
                    "télécharge-le d'abord dans Ocelys Downloader."
            )
        }
        return ParcelFileDescriptor.open(
            ModelStore.fileFor(context, model),
            ParcelFileDescriptor.MODE_READ_ONLY
        )
    }

    override fun getType(uri: Uri): String {
        val segments = uri.pathSegments
        return when {
            segments == listOf("models") ->
                "vnd.android.cursor.dir/vnd.dev.miai.ocelys.downloader.model"
            segments.size == 2 && segments[0] == "models" ->
                "application/octet-stream"
            else -> throw IllegalArgumentException("Adresse inconnue : $uri")
        }
    }

    override fun insert(uri: Uri, values: ContentValues?): Uri? =
        throw SecurityException("Bridge en lecture seule.")

    override fun update(
        uri: Uri,
        values: ContentValues?,
        selection: String?,
        selectionArgs: Array<out String>?
    ): Int = throw SecurityException("Bridge en lecture seule.")

    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int =
        throw SecurityException("Bridge en lecture seule.")

    companion object {
        val COLUMNS = arrayOf(
            "id", "name", "language", "kind", "file_name",
            "size_bytes", "sha256", "license", "installed"
        )
    }
}
