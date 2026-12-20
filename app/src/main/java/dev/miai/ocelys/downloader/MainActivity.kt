// Attention : Code généré par IA
package dev.miai.ocelys.downloader

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.Switch
import android.widget.TextView
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.concurrent.thread

/**
 * Écran unique, en français, sans dépendance d'interface : framework Android
 * seulement, pour un APK très léger. Aucun travail en arrière-plan : les
 * téléchargements vivent avec cet écran et s'annulent s'il se ferme.
 */
class MainActivity : Activity() {

    private val cancelled = AtomicBoolean(false)
    private var downloadingId: String? = null
    private var pendingImport: ModelInfo? = null
    private var pendingImportIndex: Int = 0

    private lateinit var root: LinearLayout
    private lateinit var statusView: TextView
    private val modelViews = mutableMapOf<String, ModelViews>()

    private class ModelViews(
        val state: TextView,
        val progress: ProgressBar,
        val downloadButton: Button,
        val importButton: Button,
        val deleteButton: Button
    )

    private val oled: Boolean get() = Prefs.oledBlack(this)
    private val bgColor: Int get() = if (oled) Color.BLACK else Color.rgb(246, 247, 251)
    private val cardColor: Int get() = if (oled) Color.rgb(17, 17, 17) else Color.WHITE
    private val textColor: Int get() = if (oled) Color.WHITE else Color.rgb(20, 22, 31)
    private val mutedColor: Int get() = if (oled) Color.rgb(190, 190, 190) else Color.rgb(90, 95, 115)
    private val accentColor: Int = Color.rgb(91, 91, 214)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildUi()
        refreshAll()
    }

    override fun onDestroy() {
        cancelled.set(true)
        super.onDestroy()
    }

    // ---------- Construction de l'interface ----------

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private fun roundedCard(): GradientDrawable = GradientDrawable().apply {
        shape = GradientDrawable.RECTANGLE
        cornerRadius = dp(24).toFloat()
        setColor(cardColor)
    }

    private fun text(value: String, sizeSp: Float, bold: Boolean = false, muted: Boolean = false): TextView =
        TextView(this).apply {
            text = value
            textSize = sizeSp
            setTextColor(if (muted) mutedColor else textColor)
            if (bold) setTypeface(typeface, Typeface.BOLD)
            setLineSpacing(0f, 1.15f)
        }

    private fun card(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = roundedCard()
        setPadding(dp(20), dp(18), dp(20), dp(18))
        layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply { bottomMargin = dp(16) }
    }

    private fun actionButton(label: String, primary: Boolean = false): Button = Button(this).apply {
        text = label
        isAllCaps = false
        isSingleLine = true
        maxLines = 1
        textSize = 15f
        setTextColor(if (primary) Color.WHITE else accentColor)
        background = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = dp(18).toFloat()
            setColor(if (primary) accentColor else Color.TRANSPARENT)
            if (!primary) setStroke(dp(1), accentColor)
        }
        layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply { marginEnd = dp(8); topMargin = dp(10) }
        setPadding(dp(18), dp(8), dp(18), dp(8))
    }

    private fun buildUi() {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bgColor)
            setPadding(dp(20), dp(28), dp(20), dp(28))
        }

        root.addView(text("Ocelys Downloader", 30f, bold = true))
        root.addView(
            text(
                "Télécharge les modèles OCR et de traduction pour Ocelys, " +
                    "puis les lui transmet en local. Ocelys garde zéro accès " +
                    "au réseau, et cette application ne reçoit jamais tes " +
                    "textes, captures ou images.",
                16f, muted = true
            ).apply { setPadding(0, dp(8), 0, dp(20)) }
        )

        statusView = text("", 15f, bold = true).apply {
            visibility = View.GONE
            setPadding(0, 0, 0, dp(16))
        }
        root.addView(statusView)

        // Bridge opt-in
        val bridgeCard = card()
        bridgeCard.addView(text("Bridge vers Ocelys", 20f, bold = true))
        bridgeCard.addView(
            text(
                "Désactivé par défaut. Quand il est actif, seule l'application " +
                    "Ocelys (package et certificat vérifiés) peut récupérer les " +
                    "modèles téléchargés, en lecture seule. Aucune autre " +
                    "application ne peut y accéder.",
                15f, muted = true
            ).apply { setPadding(0, dp(6), 0, dp(10)) }
        )
        val bridgeSwitch = Switch(this).apply {
            text = "Autoriser Ocelys à récupérer les modèles téléchargés"
            textSize = 16f
            setTextColor(textColor)
            isChecked = Prefs.bridgeEnabled(this@MainActivity)
            setOnCheckedChangeListener { _, checked ->
                Prefs.setBridgeEnabled(this@MainActivity, checked)
                showStatus(
                    if (checked) "Bridge activé : Ocelys peut récupérer les modèles."
                    else "Bridge désactivé : plus aucun accès aux modèles."
                )
            }
        }
        bridgeCard.addView(bridgeSwitch)
        val testButton = actionButton("Tester le bridge")
        testButton.setOnClickListener { testBridge() }
        bridgeCard.addView(testButton)
        root.addView(bridgeCard)

        // Modèles
        root.addView(text("Modèles", 22f, bold = true).apply { setPadding(0, dp(4), 0, dp(12)) })
        for (model in Catalog.models) {
            root.addView(modelCard(model))
        }
        // Apparence
        val appearanceCard = card()
        appearanceCard.addView(text("Apparence", 20f, bold = true))
        val oledSwitch = Switch(this).apply {
            text = "Noir complet OLED"
            textSize = 16f
            setTextColor(textColor)
            isChecked = oled
            setOnCheckedChangeListener { _, checked ->
                Prefs.setOledBlack(this@MainActivity, checked)
                recreate()
            }
        }
        appearanceCard.addView(oledSwitch)
        root.addView(appearanceCard)

        // Crédits et limites honnêtes
        val aboutCard = card()
        aboutCard.addView(text("À propos", 20f, bold = true))
        aboutCard.addView(
            text(
                "Version ${BuildConfig.VERSION_NAME}\n\n" +
                    "Modèles OCR : Tesseract (tessdata_fast), licence Apache-2.0, " +
                    "téléchargés depuis le dépôt officiel tesseract-ocr.\n\n" +
                    "Modèle de traduction : Firefox Translations de Mozilla, " +
                    "moteur Bergamot/Marian, licence MPL-2.0, téléchargé depuis " +
                    "le registre officiel Mozilla. Empreintes SHA-256 épinglées " +
                    "et vérifiées avant installation, pack tout-ou-rien.\n\n" +
                    "Aucun suivi, aucune publicité, aucun envoi de données. " +
                    "Le réseau ne sert qu'au téléchargement que tu déclenches.\n\n" +
                    "Après le transfert vers Ocelys, tu peux supprimer ici la " +
                    "copie du modèle pour ne pas garder deux exemplaires.\n\n" +
                    "Attention : Code généré par IA",
                14f, muted = true
            ).apply { setPadding(0, dp(6), 0, 0) }
        )
        root.addView(aboutCard)

        root.layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        setContentView(ScrollView(this).apply {
            setBackgroundColor(bgColor)
            isFillViewport = false
            addView(root)
        })
    }

    private fun modelCard(model: ModelInfo): LinearLayout {
        val card = card()
        card.addView(text(model.displayName, 19f, bold = true))
        card.addView(
            text(
                "${formatSize(model.downloadSizeBytes)} à télécharger, " +
                    "${formatSize(model.sizeBytes)} installé" +
                    (if (model.fileCount > 1) " (${model.fileCount} fichiers)" else "") +
                    " · ${model.license}\nSource : ${model.sourceName}",
                14f, muted = true
            ).apply { setPadding(0, dp(4), 0, dp(8)) }
        )
        val state = text("", 15f, bold = true)
        card.addView(state)
        val progress = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 100
            visibility = View.GONE
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(10)
            ).apply { topMargin = dp(10) }
        }
        card.addView(progress)

        val buttons = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }
        val downloadButton = actionButton("Télécharger", primary = true)
        downloadButton.setOnClickListener {
            if (downloadingId == model.id) {
                cancelled.set(true)
                showStatus("Annulation du téléchargement…")
            } else {
                startDownload(model)
            }
        }
        val importButton = actionButton("Importer un fichier")
        importButton.setOnClickListener { startImport(model) }
        val deleteButton = actionButton("Supprimer")
        deleteButton.setOnClickListener {
            if (ModelStore.delete(this, model)) {
                showStatus("${model.displayName} supprimé.")
            } else {
                showStatus("Suppression impossible pour ${model.displayName}.")
            }
            refreshAll()
        }
        for (button in listOf(downloadButton, importButton, deleteButton)) {
            button.layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(10) }
            buttons.addView(button)
        }
        card.addView(buttons)

        modelViews[model.id] = ModelViews(state, progress, downloadButton, importButton, deleteButton)
        return card
    }

    // ---------- Actions ----------

    private fun startDownload(model: ModelInfo) {
        if (downloadingId != null) {
            showStatus("Un téléchargement est déjà en cours.")
            return
        }
        if (!Downloader.hasConnection(this)) {
            showStatus("Pas de connexion réseau. Rien n'a été téléchargé.")
            return
        }
        cancelled.set(false)
        downloadingId = model.id
        refreshAll()
        showStatus("Téléchargement de ${model.displayName}…")
        thread(name = "ocelys-download") {
            try {
                Downloader.download(this, model, cancelled) { downloaded, total ->
                    runOnUiThread {
                        val views = modelViews[model.id] ?: return@runOnUiThread
                        views.progress.visibility = View.VISIBLE
                        views.progress.progress =
                            if (total > 0) (downloaded * 100 / total).toInt() else 0
                        views.state.text =
                            "Téléchargement… ${formatSize(downloaded)} / ${formatSize(total)}"
                    }
                }
                runOnUiThread {
                    downloadingId = null
                    showStatus("${model.displayName} téléchargé et empreinte vérifiée.")
                    refreshAll()
                }
            } catch (error: Exception) {
                runOnUiThread {
                    downloadingId = null
                    showStatus(error.message ?: "Échec du téléchargement.")
                    refreshAll()
                }
            }
        }
    }

    private fun startImport(model: ModelInfo) {
        // Pack multi-fichiers : un sélecteur par fichier, dans l'ordre du
        // catalogue, bascule seulement quand tout le pack est vérifié.
        ModelStore.cleanupParts(this, model)
        pendingImport = model
        pendingImportIndex = 0
        pickImportFile(model)
    }

    private fun pickImportFile(model: ModelInfo) {
        val file = model.files[pendingImportIndex]
        val suffix = if (file.gzip) " (.gz)" else ""
        showStatus(
            "Choisis le fichier ${pendingImportIndex + 1}/${model.fileCount} " +
                "de ${model.displayName} : ${file.fileName}$suffix"
        )
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "*/*"
        }
        @Suppress("DEPRECATION")
        startActivityForResult(intent, REQUEST_IMPORT)
    }

    @Deprecated("Framework sans AndroidX : résultat géré ici, volontairement.")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        val model = pendingImport ?: return
        if (requestCode != REQUEST_IMPORT) return
        if (resultCode != RESULT_OK) {
            pendingImport = null
            ModelStore.cleanupParts(this, model)
            showStatus("Import annulé, rien n'a été installé.")
            refreshAll()
            return
        }
        val uri: Uri = data?.data ?: run {
            pendingImport = null
            ModelStore.cleanupParts(this, model)
            showStatus("Import annulé, rien n'a été installé.")
            return
        }
        val file = model.files[pendingImportIndex]
        showStatus("Import et vérification de ${file.fileName}…")
        thread(name = "ocelys-import") {
            try {
                val input = contentResolver.openInputStream(uri)
                    ?: throw IllegalStateException("Fichier illisible.")
                input.use { ModelStore.stageFromStream(this, file, it) }
                runOnUiThread {
                    pendingImportIndex++
                    if (pendingImportIndex < model.fileCount) {
                        pickImportFile(model)
                    } else {
                        pendingImport = null
                        try {
                            ModelStore.commitParts(this, model)
                            showStatus("${model.displayName} importé et empreintes vérifiées.")
                        } catch (error: Exception) {
                            ModelStore.cleanupParts(this, model)
                            showStatus(error.message ?: "Échec de l'import.")
                        }
                        refreshAll()
                    }
                }
            } catch (error: Exception) {
                runOnUiThread {
                    pendingImport = null
                    ModelStore.cleanupParts(this, model)
                    showStatus(error.message ?: "Échec de l'import.")
                    refreshAll()
                }
            }
        }
    }

    private fun testBridge() {
        thread(name = "ocelys-bridge-test") {
            val message = try {
                val uri = Uri.parse("content://dev.miai.ocelys.downloader.models/models")
                contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                    val installedIndex = cursor.getColumnIndex("installed")
                    var installed = 0
                    var total = 0
                    while (cursor.moveToNext()) {
                        total++
                        if (installedIndex >= 0 && cursor.getInt(installedIndex) == 1) installed++
                    }
                    "Bridge OK : $installed modèle(s) installé(s) sur $total au catalogue."
                } ?: "Bridge sans réponse."
            } catch (error: SecurityException) {
                "Bridge refusé : ${error.message}"
            } catch (error: Exception) {
                "Test du bridge impossible : ${error.message ?: "erreur inconnue"}"
            }
            runOnUiThread { showStatus(message) }
        }
    }

    // ---------- Affichage d'état ----------

    private fun refreshAll() {
        for (model in Catalog.models) {
            val views = modelViews[model.id] ?: continue
            val installed = ModelStore.isInstalled(this, model)
            val downloading = downloadingId == model.id
            views.state.text = when {
                downloading -> "Téléchargement en cours…"
                installed -> "Installé ici, prêt pour Ocelys"
                else -> "Non téléchargé"
            }
            views.progress.visibility = if (downloading) View.VISIBLE else View.GONE
            if (!downloading) views.progress.progress = 0
            views.downloadButton.text = when {
                downloading -> "Annuler"
                installed -> "Retélécharger"
                else -> "Télécharger"
            }
            views.downloadButton.isEnabled = downloadingId == null || downloading
            views.importButton.isEnabled = downloadingId == null
            views.deleteButton.visibility = if (installed) View.VISIBLE else View.GONE
            views.deleteButton.isEnabled = installed && downloadingId == null
        }
    }

    private fun showStatus(message: String) {
        statusView.text = message
        statusView.visibility = View.VISIBLE
    }

    private fun formatSize(bytes: Long): String = when {
        bytes >= 1024 * 1024 -> String.format("%.1f Mio", bytes / (1024.0 * 1024.0))
        bytes >= 1024 -> String.format("%.0f Kio", bytes / 1024.0)
        else -> "$bytes octets"
    }

    companion object {
        private const val REQUEST_IMPORT = 42
    }
}
