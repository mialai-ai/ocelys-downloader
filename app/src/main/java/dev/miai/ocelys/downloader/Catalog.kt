// Attention : Code généré par IA
package dev.miai.ocelys.downloader

/**
 * Catalogue des modèles téléchargeables.
 *
 * Chaque entrée épingle la source officielle, la taille exacte et l'empreinte
 * SHA-256, vérifiées depuis la source réelle le 2026-12-20. L'URL vise un
 * commit précis du dépôt amont, pas une branche mobile : si l'amont publie
 * un nouveau modèle, il faut une nouvelle entrée de catalogue, jamais un
 * téléchargement silencieux d'un fichier différent.
 */
data class ModelInfo(
    val id: String,
    val displayName: String,
    val language: String,
    val kind: String,
    val fileName: String,
    val url: String,
    val sizeBytes: Long,
    val sha256: String,
    val license: String,
    val sourceName: String
)

object Catalog {
    // tesseract-ocr/tessdata_fast, commit épinglé le 2026-12-20.
    private const val TESSDATA_FAST_COMMIT = "87416418657359cb625c412a48b6e1d6d41c29bd"
    private const val TESSDATA_FAST_BASE =
        "https://raw.githubusercontent.com/tesseract-ocr/tessdata_fast/$TESSDATA_FAST_COMMIT"

    val models: List<ModelInfo> = listOf(
        ModelInfo(
            id = "ocr-eng",
            displayName = "OCR anglais",
            language = "eng",
            kind = "ocr",
            fileName = "eng.traineddata",
            url = "$TESSDATA_FAST_BASE/eng.traineddata",
            sizeBytes = 4_113_088L,
            sha256 = "7d4322bd2a7749724879683fc3912cb542f19906c83bcc1a52132556427170b2",
            license = "Apache-2.0",
            sourceName = "Tesseract tessdata_fast (dépôt officiel tesseract-ocr)"
        ),
        ModelInfo(
            id = "ocr-fra",
            displayName = "OCR français",
            language = "fra",
            kind = "ocr",
            fileName = "fra.traineddata",
            url = "$TESSDATA_FAST_BASE/fra.traineddata",
            sizeBytes = 1_130_365L,
            sha256 = "ced037562e8c80c13122dece28dd477d399af80911a28791a66a63ac1e3445ca",
            license = "Apache-2.0",
            sourceName = "Tesseract tessdata_fast (dépôt officiel tesseract-ocr)"
        )
        // Traduction Bergamot/Marian (anglais → français) : à ajouter seulement
        // quand la taille, la source et l'empreinte auront été vérifiées de la
        // même manière. Pas d'entrée « à épingler » téléchargeable.
    )

    fun byId(id: String): ModelInfo? = models.firstOrNull { it.id == id }
}
