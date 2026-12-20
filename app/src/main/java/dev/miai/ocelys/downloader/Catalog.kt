// Attention : Code généré par IA
package dev.miai.ocelys.downloader

/**
 * Catalogue des modèles téléchargeables.
 *
 * Chaque fichier épingle la source officielle, la taille exacte et
 * l'empreinte SHA-256, vérifiées depuis la source réelle le 2026-12-20.
 * Les URL visent un commit ou un dossier d'exécution précis, pas une
 * branche mobile : si l'amont publie un nouveau modèle, il faut une
 * nouvelle entrée de catalogue, jamais un téléchargement silencieux d'un
 * fichier différent.
 *
 * Un modèle peut être un pack de plusieurs fichiers (traduction Bergamot :
 * modèle + vocabulaire + lexique). Le pack est tout-ou-rien : aucun
 * fichier n'est installé tant que tous n'ont pas été vérifiés.
 */
data class ModelFile(
    /** Nom du fichier installé, celui que le moteur lira dans Ocelys. */
    val fileName: String,
    val url: String,
    /** Taille exacte du fichier tel que téléchargé (gzip si [gzip]). */
    val downloadSizeBytes: Long,
    val downloadSha256: String,
    /** Taille exacte après décompression éventuelle. */
    val installedSizeBytes: Long,
    val installedSha256: String,
    val gzip: Boolean = false
)

data class ModelInfo(
    val id: String,
    val displayName: String,
    val language: String,
    val kind: String,
    val files: List<ModelFile>,
    val license: String,
    val sourceName: String
) {
    val sizeBytes: Long get() = files.sumOf { it.installedSizeBytes }
    val downloadSizeBytes: Long get() = files.sumOf { it.downloadSizeBytes }
    val fileCount: Int get() = files.size
}

object Catalog {
    // tesseract-ocr/tessdata_fast, commit épinglé le 2026-12-20.
    private const val TESSDATA_FAST_COMMIT = "87416418657359cb625c412a48b6e1d6d41c29bd"
    private const val TESSDATA_FAST_BASE =
        "https://raw.githubusercontent.com/tesseract-ocr/tessdata_fast/$TESSDATA_FAST_COMMIT"

    // Registre officiel des modèles Firefox Translations de Mozilla
    // (mozilla/translations, modèles distribués sous MPL-2.0, hébergés sur
    // le bucket public Google Cloud Storage du projet). Le chemin vise le
    // dossier d'exécution précis du modèle en→fr « Release » base-memory
    // relevé dans db/models.json le 2026-12-20 ; les trois fichiers .gz ont
    // été téléchargés et leurs tailles/empreintes, compressées et
    // décompressées, calculées depuis les fichiers réels. L'empreinte
    // décompressée du modèle recoupe le uncompressedHash du registre.
    private const val BERGAMOT_ENFR_BASE =
        "https://storage.googleapis.com/moz-fx-translations-data--303e-prod-translations-data" +
            "/models/en-fr/retrain_hr_NLIxDbE1TBGyOTI-zwZagw/exported"

    val models: List<ModelInfo> = listOf(
        ModelInfo(
            id = "ocr-eng",
            displayName = "OCR anglais",
            language = "eng",
            kind = "ocr",
            files = listOf(
                ModelFile(
                    fileName = "eng.traineddata",
                    url = "$TESSDATA_FAST_BASE/eng.traineddata",
                    downloadSizeBytes = 4_113_088L,
                    downloadSha256 = "7d4322bd2a7749724879683fc3912cb542f19906c83bcc1a52132556427170b2",
                    installedSizeBytes = 4_113_088L,
                    installedSha256 = "7d4322bd2a7749724879683fc3912cb542f19906c83bcc1a52132556427170b2"
                )
            ),
            license = "Apache-2.0",
            sourceName = "Tesseract tessdata_fast (dépôt officiel tesseract-ocr)"
        ),
        ModelInfo(
            id = "ocr-fra",
            displayName = "OCR français",
            language = "fra",
            kind = "ocr",
            files = listOf(
                ModelFile(
                    fileName = "fra.traineddata",
                    url = "$TESSDATA_FAST_BASE/fra.traineddata",
                    downloadSizeBytes = 1_130_365L,
                    downloadSha256 = "ced037562e8c80c13122dece28dd477d399af80911a28791a66a63ac1e3445ca",
                    installedSizeBytes = 1_130_365L,
                    installedSha256 = "ced037562e8c80c13122dece28dd477d399af80911a28791a66a63ac1e3445ca"
                )
            ),
            license = "Apache-2.0",
            sourceName = "Tesseract tessdata_fast (dépôt officiel tesseract-ocr)"
        ),
        ModelInfo(
            id = "translation-en-fr",
            displayName = "Traduction anglais → français",
            language = "en-fr",
            kind = "translation",
            files = listOf(
                ModelFile(
                    fileName = "model.enfr.intgemm.alphas.bin",
                    url = "$BERGAMOT_ENFR_BASE/model.enfr.intgemm.alphas.bin.gz",
                    downloadSizeBytes = 23_045_432L,
                    downloadSha256 = "22cdaf3dc9a1da6e5818b5576737182467f3cd97e6fd6f94e4273eb7b56d1e3f",
                    installedSizeBytes = 31_561_787L,
                    installedSha256 = "6322e296d4fecfe395a8d5723da4ec37ecbe6d7613bb1dfcf4b28e2a47498b68",
                    gzip = true
                ),
                ModelFile(
                    fileName = "vocab.enfr.spm",
                    url = "$BERGAMOT_ENFR_BASE/vocab.enfr.spm.gz",
                    downloadSizeBytes = 409_706L,
                    downloadSha256 = "5dcadaad8191fb4eb7677bce07098a20221dec95976a4db796f3a17cc82b4541",
                    installedSizeBytes = 814_404L,
                    installedSha256 = "783abf3abe075afdf8d85d233994bef2c3a064e935ab1bed946820aff6ac002a",
                    gzip = true
                ),
                ModelFile(
                    fileName = "lex.50.50.enfr.s2t.bin",
                    url = "$BERGAMOT_ENFR_BASE/lex.50.50.enfr.s2t.bin.gz",
                    downloadSizeBytes = 2_297_334L,
                    downloadSha256 = "055987f0b585b61c4914fb4469e2392fda0b25d3f7784275974f920e7b631997",
                    installedSizeBytes = 4_372_936L,
                    installedSha256 = "2585ed98d3af0bc949865aedeb390493d591f56870814376e73e4144c41ed059",
                    gzip = true
                )
            ),
            license = "MPL-2.0",
            sourceName = "Firefox Translations de Mozilla (moteur Bergamot/Marian)"
        )
    )

    fun byId(id: String): ModelInfo? = models.firstOrNull { it.id == id }
}
