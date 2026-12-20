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
 *   (une ligne par modèle/pack, colonne `installed` à 1 si présent).
 * - `.../models/<id>` : une ligne (zéro si id inconnu) ; en `openFile`,
 *   le flux du fichier pour les modèles à un seul fichier (OCR).
 * - `.../models/<id>/files` : une ligne par fichier du pack.
 * - `.../models/<id>/files/<file_name>` en `openFile(..., "r")` : flux
 *   d'un fichier du pack, après revérification complète de son empreinte.
 *
 * Erreurs propres : bridge désactivé ou appelant non autorisé =
 * `SecurityException` avec message en français ; modèle/fichier inconnu
 * ou absent = `FileNotFoundException` (flux) ou zéro ligne (catalogue).
 * Aucune écriture : insert, update et delete sont refusés. Aucune donnée
 * de l'utilisateur ne transite ici, seulement des modèles publics.
 * Voir docs/BRIDGE.md pour le protocole complet côté Ocelys.
 */
class ModelsProvider : ContentProvider() {

    override fun onCreate(): Boolean = true

    private fun appContext() = context ?: throw IllegalStateException("Provider sans contexte")

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?
    ): Cursor {
        val context = appContext()
        CallerVerifier.requireAuthorized(context)
        val segments = uri.pathSegments
        return when {
            segments == listOf("models") -> modelCursor(context, Catalog.models)
            segments.size == 2 && segments[0] == "models" ->
                modelCursor(context, listOfNotNull(Catalog.byId(segments[1])))
            segments.size == 3 && segments[0] == "models" && segments[2] == "files" -> {
                val model = Catalog.byId(segments[1])
                val cursor = MatrixCursor(FILE_COLUMNS)
                if (model != null) {
                    for (file in model.files) {
                        cursor.addRow(
                            arrayOf<Any>(
                                model.id,
                                file.fileName,
                                file.installedSizeBytes,
                                file.installedSha256,
                                if (ModelStore.isFileInstalled(context, file)) 1 else 0
                            )
                        )
                    }
                }
                cursor
            }
            else -> throw IllegalArgumentException("Adresse inconnue : $uri")
        }
    }

    private fun modelCursor(context: android.content.Context, models: List<ModelInfo>): Cursor {
        val cursor = MatrixCursor(COLUMNS)
        for (model in models) {
            val single = model.files.singleOrNull()
            cursor.addRow(
                arrayOf<Any>(
                    model.id,
                    model.displayName,
                    model.language,
                    model.kind,
                    single?.fileName ?: "",
                    model.sizeBytes,
                    single?.installedSha256 ?: "",
                    model.license,
                    if (ModelStore.isInstalled(context, model)) 1 else 0,
                    model.fileCount,
                    model.downloadSizeBytes
                )
            )
        }
        return cursor
    }

    override fun openFile(uri: Uri, mode: String): ParcelFileDescriptor {
        val context = appContext()
        CallerVerifier.requireAuthorized(context)
        if (mode != "r") {
            throw SecurityException("Bridge en lecture seule : mode « $mode » refusé.")
        }
        val segments = uri.pathSegments
        val (model, file) = when {
            segments.size == 2 && segments[0] == "models" -> {
                val model = Catalog.byId(segments[1])
                    ?: throw FileNotFoundException("Modèle inconnu : ${segments[1]}")
                val single = model.files.singleOrNull()
                    ?: throw FileNotFoundException(
                        "Le modèle ${model.id} est un pack de ${model.fileCount} " +
                            "fichiers : récupère-les via " +
                            "models/${model.id}/files/<file_name>."
                    )
                model to single
            }
            segments.size == 4 && segments[0] == "models" && segments[2] == "files" -> {
                val model = Catalog.byId(segments[1])
                    ?: throw FileNotFoundException("Modèle inconnu : ${segments[1]}")
                val file = model.files.firstOrNull { it.fileName == segments[3] }
                    ?: throw FileNotFoundException(
                        "Fichier inconnu dans ${model.id} : ${segments[3]}"
                    )
                model to file
            }
            else -> throw FileNotFoundException("Adresse inconnue : $uri")
        }
        if (!ModelStore.verifyFile(context, file)) {
            throw FileNotFoundException(
                "Fichier ${file.fileName} du modèle ${model.id} absent ou " +
                    "empreinte invalide : télécharge d'abord le modèle " +
                    "dans Ocelys Downloader."
            )
        }
        return ParcelFileDescriptor.open(
            ModelStore.fileFor(context, file),
            ParcelFileDescriptor.MODE_READ_ONLY
        )
    }

    override fun getType(uri: Uri): String {
        val segments = uri.pathSegments
        return when {
            segments == listOf("models") ->
                "vnd.android.cursor.dir/vnd.dev.miai.ocelys.downloader.model"
            segments.size == 3 && segments[0] == "models" && segments[2] == "files" ->
                "vnd.android.cursor.dir/vnd.dev.miai.ocelys.downloader.model_file"
            segments.size == 2 && segments[0] == "models" ->
                "application/octet-stream"
            segments.size == 4 && segments[0] == "models" && segments[2] == "files" ->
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
            "size_bytes", "sha256", "license", "installed",
            "file_count", "download_size_bytes"
        )
        val FILE_COLUMNS = arrayOf(
            "model_id", "file_name", "size_bytes", "sha256", "installed"
        )
    }
}
