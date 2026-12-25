package it.cardpocket.app

import androidx.compose.ui.draw.rotate
import android.os.SystemClock
import android.app.KeyguardManager
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.FilterQuality
import com.google.mlkit.vision.barcode.common.Barcode
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Check
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.isSystemInDarkTheme
import com.google.zxing.common.HybridBinarizer
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.MultiFormatReader
import com.google.zxing.DecodeHintType
import com.google.zxing.BinaryBitmap
import androidx.core.graphics.drawable.IconCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.compose.ui.window.DialogWindowProvider
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.platform.LocalView
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import android.view.WindowManager
import android.content.Intent
import android.os.Build
import android.graphics.ImageDecoder
import android.graphics.Bitmap
import android.app.Activity
import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.FileProvider
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import com.google.zxing.BarcodeFormat
import com.google.zxing.MultiFormatWriter
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.InputStream
import java.io.OutputStream
import java.util.UUID
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

private enum class Theme { SYSTEM, LIGHT, DARK }
private enum class Language { IT, EN }

private const val EXTRA_CARD = "card"
private val CARD_COLORS = listOf(0, 0xFFE53935.toInt(), 0xFFFB8C00.toInt(), 0xFF43A047.toInt(), 0xFF1E88E5.toInt(), 0xFF8E24AA.toInt())

private data class LoyaltyCard(
    val id: String,
    val name: String,
    val code: String,
    val format: String,
    val photoPath: String?,
    val emoji: String = "",
    val favorite: Boolean = false,
    val note: String = "",
    val color: Int = 0
)

private data class Strings(
    val cards: String, val search: String, val emptyTitle: String, val emptyBody: String,
    val addFirst: String, val addCard: String, val open: String, val newCard: String,
    val storeName: String, val code: String, val scan: String, val takePhoto: String,
    val chooseImage: String, val imageSelected: String, val emoji: String, val save: String,
    val cancel: String, val close: String, val delete: String, val settings: String,
    val language: String, val theme: String, val light: String, val dark: String,
    val italian: String, val english: String, val localNote: String, val invalidCode: String,
    val photoOrEmoji: String, val edit: String, val exportWallet: String, val importWallet: String,
    val importWarning: String, val exportSuccess: String, val importSuccess: String,
    val operationFailed: String, val scanImage: String, val addShortcut: String,
    val system: String, val note: String, val color: String, val favorite: String,
    val version: String, val lock: String, val confirmDelete: String, val duplicate: String, val rotate: String
)

private fun strings(language: Language) = if (language == Language.EN) Strings(
    cards = "cards", search = "Search cards", emptyTitle = "Your wallet is empty",
    emptyBody = "Add a card by scanning its code or entering it manually.",
    addFirst = "Add your first card", addCard = "Add card", open = "Open", newCard = "New card",
    storeName = "Store / shopping centre name", code = "Card barcode or QR code",
    scan = "Scan barcode / QR", takePhoto = "Take a photo", chooseImage = "Choose an image",
    imageSelected = "Image selected ✓", emoji = "Emoji (optional)", save = "Save", cancel = "Cancel",
    close = "Close", delete = "Delete", settings = "Settings", language = "Language", theme = "Theme",
    light = "Light", dark = "Dark", italian = "Italian", english = "English",
    localNote = "Your data is stored on this device. Android Backup may also preserve it.",
    invalidCode = "Invalid code format", photoOrEmoji = "Card image or emoji", edit = "Edit",
    exportWallet = "Export wallet", importWallet = "Import wallet",
    importWarning = "Importing a wallet replaces the cards currently on this device. Continue?",
    exportSuccess = "Wallet exported", importSuccess = "Wallet imported",
    operationFailed = "Operation failed", scanImage = "Scan from image", addShortcut = "Add to home screen",
    system = "System", note = "Notes", color = "Color", favorite = "Favorite", version = "Version", lock = "Lock app", confirmDelete = "Delete this card?",
    duplicate = "A card with this code already exists", rotate = "Rotate"
) else Strings(
    cards = "carte", search = "Cerca una carta", emptyTitle = "Il tuo portafoglio è vuoto",
    emptyBody = "Aggiungi una carta scansionando il codice o inserendolo manualmente.",
    addFirst = "Aggiungi la prima carta", addCard = "Aggiungi carta", open = "Apri", newCard = "Nuova carta",
    storeName = "Nome negozio / centro commerciale", code = "Codice a barre o QR della carta",
    scan = "Scansiona barcode / QR", takePhoto = "Scatta una foto", chooseImage = "Scegli un'immagine",
    imageSelected = "Immagine selezionata ✓", emoji = "Emoji (facoltativa)", save = "Salva", cancel = "Annulla",
    close = "Chiudi", delete = "Elimina", settings = "Impostazioni", language = "Lingua", theme = "Tema",
    light = "Chiaro", dark = "Scuro", italian = "Italiano", english = "Inglese",
    localNote = "I dati sono salvati su questo dispositivo. Android Backup può conservarne una copia.",
    invalidCode = "Formato del codice non valido", photoOrEmoji = "Immagine o emoji della carta",
    edit = "Modifica", exportWallet = "Esporta portafoglio", importWallet = "Importa portafoglio",
    importWarning = "L'importazione sostituirà le carte presenti su questo dispositivo. Continuare?",
    exportSuccess = "Portafoglio esportato", importSuccess = "Portafoglio importato",
    operationFailed = "Operazione non riuscita", scanImage = "Scansiona da immagine", addShortcut = "Aggiungi alla schermata Home",
    system = "Sistema", note = "Note", color = "Colore", favorite = "Preferita", version = "Versione", lock = "Blocca app", confirmDelete = "Eliminare questa carta?",
    duplicate = "Esiste già una carta con questo codice", rotate = "Ruota"
)

class MainActivity : ComponentActivity() {
    companion object {
        var locked by mutableStateOf(true)
        private var stoppedAt = 0L
    }

    // Lock again after a minute in background, so camera and file pickers don't trigger it
    override fun onStart() {
        super.onStart()
        if (SystemClock.elapsedRealtime() - stoppedAt > 60_000) locked = true
    }

    override fun onStop() {
        super.onStop()
        stoppedAt = SystemClock.elapsedRealtime()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { OkApp(this) }
    }
}

private class CardStore(context: Context) {
    private val prefs = context.getSharedPreferences("cards", Context.MODE_PRIVATE)
    private val dir = context.filesDir

    // Auto Backup is skipped entirely above 25 MB, so keep photos small
    private fun shrinkPhotos() {
        if (Build.VERSION.SDK_INT < 28) return
        dir.listFiles { f -> f.extension == "jpg" && f.length() > 400_000 }?.forEach { f ->
            runCatching {
                val bitmap = ImageDecoder.decodeBitmap(ImageDecoder.createSource(f)) { decoder, info, _ ->
                    val scale = minOf(1f, 1280f / maxOf(info.size.width, info.size.height))
                    decoder.setTargetSize((info.size.width * scale).toInt(), (info.size.height * scale).toInt())
                    decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                }
                val tmp = File(dir, "${f.name}.tmp")
                tmp.outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, 80, it) }
                tmp.renameTo(f)
            }
        }
    }

    fun load(): List<LoyaltyCard> {
        shrinkPhotos()
        val raw = prefs.getString("items", "[]") ?: "[]"
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                LoyaltyCard(o.getString("id"), o.getString("name"), o.getString("code"),
                    o.optString("format", BarcodeFormat.QR_CODE.name), o.optString("photo").ifBlank { null },
                    o.optString("emoji", ""),
                    o.optBoolean("favorite"), o.optString("note"), o.optInt("color"))
            }
        } catch (_: Exception) { emptyList() }
    }

    fun save(cards: List<LoyaltyCard>) {
        val arr = JSONArray()
        cards.forEach { c -> arr.put(JSONObject().put("id", c.id).put("name", c.name)
            .put("code", c.code).put("format", c.format).put("photo", c.photoPath ?: "")
            .put("emoji", c.emoji)
            .put("favorite", c.favorite).put("note", c.note).put("color", c.color)) }
        prefs.edit().putString("items", arr.toString()).apply()
        shrinkPhotos()
    }

    fun setting(key: String, default: String) = prefs.getString(key, default) ?: default
    fun saveSetting(key: String, value: String) { prefs.edit().putString(key, value).apply() }

    fun export(cards: List<LoyaltyCard>, output: OutputStream) {
        ZipOutputStream(output).use { zip ->
            val arr = JSONArray()
            cards.forEachIndexed { index, card ->
                val photoEntry = card.photoPath?.let { path ->
                    val file = File(path)
                    if (file.isFile) {
                        val entryName = "images/image-$index.jpg"
                        zip.putNextEntry(ZipEntry(entryName))
                        file.inputStream().use { it.copyTo(zip) }
                        zip.closeEntry()
                        entryName
                    } else ""
                } ?: ""
                arr.put(JSONObject().put("id", card.id).put("name", card.name)
                    .put("code", card.code).put("format", card.format)
                    .put("photo", photoEntry).put("emoji", card.emoji)
                    .put("favorite", card.favorite).put("note", card.note).put("color", card.color))
            }
            zip.putNextEntry(ZipEntry("cards.json"))
            zip.write(JSONObject().put("version", 1).put("cards", arr).toString().toByteArray(Charsets.UTF_8))
            zip.closeEntry()
        }
    }

    fun importWallet(input: InputStream, filesDir: File): List<LoyaltyCard> {
        val entries = mutableMapOf<String, ByteArray>()
        ZipInputStream(input).use { zip ->
            while (true) {
                val entry = zip.nextEntry ?: break
                val name = entry.name
                if (!entry.isDirectory && (name == "cards.json" ||
                        (name.startsWith("images/") && !name.substringAfter("images/").contains("..") &&
                                !name.contains('\\') && name.substringAfter("images/").isNotBlank()))) {
                    entries[name] = zip.readBytes()
                }
                zip.closeEntry()
            }
        }
        val json = entries["cards.json"]?.toString(Charsets.UTF_8)
            ?: throw IllegalArgumentException("Missing cards.json")
        val arr = JSONObject(json).getJSONArray("cards")
        val imported = mutableListOf<LoyaltyCard>()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            val photoEntry = o.optString("photo")
            val photoPath = entries[photoEntry]?.let { bytes ->
                val file = File(filesDir, "card-import-${UUID.randomUUID()}.jpg")
                file.writeBytes(bytes)
                file.absolutePath
            }
            imported += LoyaltyCard(o.optString("id").ifBlank { UUID.randomUUID().toString() },
                o.getString("name"), o.getString("code"), o.optString("format", BarcodeFormat.CODE_128.name),
                photoPath, o.optString("emoji", ""),
                o.optBoolean("favorite"), o.optString("note"), o.optInt("color"))
        }
        return imported
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OkApp(activity: Activity) {
    val store = remember { CardStore(activity) }
    var cards by remember { mutableStateOf(store.load()) }
    var language by remember { mutableStateOf(Language.entries.find { it.name.equals(store.setting("language", ""), true) } ?: Language.IT) }
    var theme by remember { mutableStateOf(Theme.entries.find { it.name.equals(store.setting("theme", ""), true) } ?: Theme.SYSTEM) }
    val darkTheme = if (theme == Theme.SYSTEM) isSystemInDarkTheme() else theme == Theme.DARK
    val s = strings(language)
    var showAdd by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var showImportConfirm by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf(cards.find { it.id == activity.intent.getStringExtra(EXTRA_CARD) }) }
    var editingId by remember { mutableStateOf<String?>(null) }
    var originalPhoto by remember { mutableStateOf<String?>(null) }
    var name by remember { mutableStateOf("") }
    var code by remember { mutableStateOf("") }
    var format by remember { mutableStateOf(BarcodeFormat.CODE_128.name) }
    var pendingPhoto by remember { mutableStateOf<String?>(null) }
    var emoji by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var showAbout by remember { mutableStateOf(false) }
    var color by remember { mutableStateOf(0) }
    var query by remember { mutableStateOf("") }
    var photoFile by remember { mutableStateOf<File?>(null) }

    fun copyPickedImage(uri: Uri) {
        val destination = File(activity.filesDir, "card-${UUID.randomUUID()}.jpg")
        activity.contentResolver.openInputStream(uri)?.use { input ->
            destination.outputStream().use { output -> input.copyTo(output) }
        }
        pendingPhoto = destination.absolutePath
    }

    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) copyPickedImage(uri)
    }
    val codeImagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) try {
            val bitmap = activity.contentResolver.openInputStream(uri)!!.use { BitmapFactory.decodeStream(it)!! }
            val pixels = IntArray(bitmap.width * bitmap.height)
            bitmap.getPixels(pixels, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
            val result = MultiFormatReader().decode(
                BinaryBitmap(HybridBinarizer(RGBLuminanceSource(bitmap.width, bitmap.height, pixels))),
                mapOf(DecodeHintType.TRY_HARDER to true)
            )
            code = result.text; format = result.barcodeFormat.name
        } catch (_: Throwable) { Toast.makeText(activity, s.operationFailed, Toast.LENGTH_LONG).show() }
    }
    val photoLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success) pendingPhoto = photoFile?.absolutePath else photoFile?.delete()
    }
    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/zip")) { uri ->
        if (uri != null) try {
            activity.contentResolver.openOutputStream(uri)?.use { store.export(cards, it) }
            Toast.makeText(activity, s.exportSuccess, Toast.LENGTH_SHORT).show()
        } catch (_: Exception) { Toast.makeText(activity, s.operationFailed, Toast.LENGTH_LONG).show() }
    }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) try {
            val imported = activity.contentResolver.openInputStream(uri)?.use { store.importWallet(it, activity.filesDir) }
                ?: throw IllegalArgumentException("Cannot open archive")
            cards.forEach { old ->
                if (old.photoPath != null && imported.none { it.photoPath == old.photoPath }) File(old.photoPath).delete()
            }
            cards = imported
            store.save(imported)
            Toast.makeText(activity, s.importSuccess, Toast.LENGTH_SHORT).show()
        } catch (_: Exception) { Toast.makeText(activity, s.operationFailed, Toast.LENGTH_LONG).show() }
    }
    var confirmDelete by remember { mutableStateOf<LoyaltyCard?>(null) }
    val keyguard = activity.getSystemService(KeyguardManager::class.java)
    var lockEnabled by remember { mutableStateOf(store.setting("lock", "false") == "true") }
    val locked = lockEnabled && MainActivity.locked
    val unlockLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        if (it.resultCode == Activity.RESULT_OK) MainActivity.locked = false else activity.finish()
    }
    LaunchedEffect(locked) {
        if (locked) {
            val intent = keyguard.createConfirmDeviceCredentialIntent("OK", null)
            if (intent != null) unlockLauncher.launch(intent) else MainActivity.locked = false
        }
    }
    val scanner = remember { GmsBarcodeScanning.getClient(activity) }

    val colors = if (darkTheme) darkColorScheme(
        primary = Color(0xFF8BB8FF), secondary = Color(0xFFB7C9E8), background = Color(0xFF111318),
        surface = Color(0xFF191C22), onSurface = Color(0xFFE2E2E9)
    ) else lightColorScheme(
        primary = Color(0xFF1557C0), secondary = Color(0xFFB7D7F5), background = Color(0xFFF5F6F8),
        surface = Color.White
    )

    MaterialTheme(colorScheme = colors) {
        if (locked) {
            Surface(Modifier.fillMaxSize()) {}
            return@MaterialTheme
        }
        Scaffold(
            topBar = { TopAppBar(
                title = {
                    Row(Modifier.clickable { showAbout = true }, verticalAlignment = Alignment.CenterVertically) {
                        Image(painterResource(R.drawable.logo), null, Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)))
                    }
                },
                actions = {
                    Text("${cards.size} ${s.cards}", modifier = Modifier.padding(end = 8.dp), color = MaterialTheme.colorScheme.primary)
                    IconButton(onClick = { showSettings = true }) { Icon(Icons.Default.Settings, contentDescription = s.settings) }
                }
            ) },
            floatingActionButton = { FloatingActionButton(onClick = {
                editingId = null; originalPhoto = null; name = ""; code = ""; format = BarcodeFormat.CODE_128.name
                pendingPhoto = null; emoji = ""; note = ""; color = 0; showAdd = true
            }) { Icon(Icons.Default.Add, contentDescription = s.addCard) } }
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)) {
                OutlinedTextField(query, { query = it }, modifier = Modifier.fillMaxWidth(), label = { Text(s.search) }, singleLine = true)
                Spacer(Modifier.height(12.dp))
                if (cards.isEmpty()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.CreditCard, null, modifier = Modifier.size(56.dp), tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.height(12.dp)); Text(s.emptyTitle, style = MaterialTheme.typography.titleMedium)
                            Text(s.emptyBody, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(16.dp)); Button(onClick = {
                                editingId = null; originalPhoto = null; name = ""; code = ""; format = BarcodeFormat.CODE_128.name
                                pendingPhoto = null; emoji = ""; note = ""; color = 0; showAdd = true
                            }) { Text(s.addFirst) }
                        }
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 90.dp)) {
                        items(cards.filter { it.name.contains(query, true) || it.code.contains(query, true) }
                            .sortedWith(compareByDescending<LoyaltyCard> { it.favorite }
                                .thenByDescending { store.setting("uses_${it.id}", "0").toInt() }), key = { it.id }) { card ->
                            Card(Modifier.fillMaxWidth().clickable { selected = card }, shape = RoundedCornerShape(18.dp),
                                colors = if (card.color == 0) CardDefaults.cardColors() else CardDefaults.cardColors(
                                    containerColor = Color(card.color).copy(alpha = .25f).compositeOver(MaterialTheme.colorScheme.surface))) {
                                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                    CardIdentity(card, Modifier.size(54.dp))
                                    Column(Modifier.weight(1f).padding(start = 12.dp)) {
                                        Text((if (card.favorite) "★ " else "") + card.name, fontWeight = FontWeight.SemiBold)
                                        Text("${card.format} · ${card.code.take(22)}${if (card.code.length > 22) "…" else ""}",
                                            color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                                    }
                                    Text(s.open, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Medium)
                                }
                            }
                        }
                    }
                }
            }
        }

        if (showSettings) AlertDialog(
            onDismissRequest = { showSettings = false }, title = { Text(s.settings) },
            text = { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(s.language, fontWeight = FontWeight.SemiBold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = language == Language.IT, onClick = { language = Language.IT; store.saveSetting("language", Language.IT.name.lowercase()) })
                    Text(s.italian, modifier = Modifier.clickable { language = Language.IT; store.saveSetting("language", Language.IT.name.lowercase()) })
                    Spacer(Modifier.width(12.dp))
                    RadioButton(selected = language == Language.EN, onClick = { language = Language.EN; store.saveSetting("language", Language.EN.name.lowercase()) })
                    Text(s.english, modifier = Modifier.clickable { language = Language.EN; store.saveSetting("language", Language.EN.name.lowercase()) })
                }
                HorizontalDivider()
                Text(s.theme, fontWeight = FontWeight.SemiBold)
                listOf(Theme.SYSTEM to s.system, Theme.LIGHT to s.light, Theme.DARK to s.dark).forEach { (value, label) ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = theme == value, onClick = { theme = value; store.saveSetting("theme", value.name.lowercase()) })
                        Text(label, modifier = Modifier.clickable { theme = value; store.saveSetting("theme", value.name.lowercase()) })
                    }
                }
                HorizontalDivider()
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(s.lock, Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                    Switch(checked = lockEnabled, onCheckedChange = { enabled ->
                        if (enabled && !keyguard.isDeviceSecure) Toast.makeText(activity, s.operationFailed, Toast.LENGTH_LONG).show()
                        else {
                            MainActivity.locked = false
                            lockEnabled = enabled; store.saveSetting("lock", enabled.toString())
                        }
                    })
                }
                HorizontalDivider()
                OutlinedButton(onClick = { showSettings = false; exportLauncher.launch("OK-wallet.zip") }, modifier = Modifier.fillMaxWidth()) { Text(s.exportWallet) }
                OutlinedButton(onClick = { showSettings = false; showImportConfirm = true }, modifier = Modifier.fillMaxWidth()) { Text(s.importWallet) }
                Text(s.localNote, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            } },
            confirmButton = { TextButton(onClick = { showSettings = false }) { Text(s.close) } }
        )

        if (showImportConfirm) AlertDialog(
            onDismissRequest = { showImportConfirm = false },
            title = { Text(s.importWallet) }, text = { Text(s.importWarning) },
            confirmButton = { TextButton(onClick = {
                showImportConfirm = false
                importLauncher.launch(arrayOf("application/zip", "application/octet-stream"))
            }) { Text(s.importWallet) } },
            dismissButton = { TextButton(onClick = { showImportConfirm = false }) { Text(s.cancel) } }
        )

        if (showAdd) AlertDialog(
            onDismissRequest = {
                if (pendingPhoto != null && pendingPhoto != originalPhoto && cards.none { it.photoPath == pendingPhoto }) File(pendingPhoto!!).delete()
                showAdd = false; editingId = null
            }, title = { Text(if (editingId == null) s.newCard else s.edit) },
            text = { Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text(s.storeName) }, singleLine = true)
                OutlinedTextField(code, { code = it }, label = { Text(s.code) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii), singleLine = true)
                if (cards.any { it.id != editingId && it.code == code.trim() }) Text(s.duplicate, color = MaterialTheme.colorScheme.error)
                OutlinedButton(onClick = { scanner.startScan().addOnSuccessListener { result ->
                    code = result.rawValue ?: ""; format = result.format.toFormatName()
                } }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.QrCodeScanner, null); Spacer(Modifier.width(8.dp)); Text(s.scan)
                }
                OutlinedButton(onClick = { codeImagePicker.launch("image/*") }, modifier = Modifier.fillMaxWidth()) { Text(s.scanImage) }
                OutlinedButton(onClick = {
                    val file = File(activity.filesDir, "card-${UUID.randomUUID()}.jpg")
                    photoFile = file
                    val uri = FileProvider.getUriForFile(activity, "${activity.packageName}.files", file)
                    photoLauncher.launch(uri)
                }, modifier = Modifier.fillMaxWidth()) { Text(if (pendingPhoto == null) s.takePhoto else s.imageSelected) }
                OutlinedButton(onClick = { imagePicker.launch("image/*") }, modifier = Modifier.fillMaxWidth()) { Text(s.chooseImage) }
                OutlinedTextField(emoji, { emoji = it }, label = { Text(s.emoji) }, singleLine = true, placeholder = { Text("🏬 🛒 ⭐") })
                OutlinedTextField(note, { note = it }, label = { Text(s.note) })
                Text(s.color)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CARD_COLORS.forEach { option ->
                        Box(Modifier.size(32.dp)
                            .background(if (option == 0) Color.LightGray else Color(option), CircleShape)
                            .clickable { color = option }, contentAlignment = Alignment.Center) {
                            if (color == option) Icon(Icons.Default.Check, null, tint = Color.Black)
                        }
                    }
                }
                Text(s.photoOrEmoji, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            } },
            confirmButton = { Button(enabled = name.isNotBlank() && code.isNotBlank(), onClick = {
                val updated = if (editingId == null) {
                    cards + LoyaltyCard(UUID.randomUUID().toString(), name.trim(), code.trim(), format, pendingPhoto, emoji.trim(), note = note.trim(), color = color)
                } else {
                    cards.map { card -> if (card.id == editingId) card.copy(name = name.trim(), code = code.trim(),
                        format = format, photoPath = pendingPhoto, emoji = emoji.trim(), note = note.trim(), color = color) else card }
                }
                if (editingId != null && originalPhoto != null && originalPhoto != pendingPhoto) File(originalPhoto!!).delete()
                cards = updated; store.save(updated); showAdd = false; editingId = null; originalPhoto = null
            }) { Text(s.save) } },
            dismissButton = { TextButton(onClick = {
                if (pendingPhoto != null && pendingPhoto != originalPhoto && cards.none { it.photoPath == pendingPhoto }) File(pendingPhoto!!).delete()
                showAdd = false; editingId = null
            }) { Text(s.cancel) } }
        )

        if (showAbout) {
            val uriHandler = LocalUriHandler.current
            val url = "https://github.com/Anrighe/OK"
            AlertDialog(
                onDismissRequest = { showAbout = false },
                title = { Text("OK - Odio Klarna") },
                text = { Column {
                    Text("${s.version} ${activity.packageManager.getPackageInfo(activity.packageName, 0).versionName}")
                    TextButton(onClick = { uriHandler.openUri(url) }) { Text(url) }
                } },
                confirmButton = { TextButton(onClick = { showAbout = false }) { Text(s.close) } }
            )
        }
        selected?.let { card ->
            Dialog(onDismissRequest = { selected = null }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
                val window = (LocalView.current.parent as DialogWindowProvider).window
                LaunchedEffect(card.id) {
                    window.attributes = window.attributes.apply { screenBrightness = 1f }
                    window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                    store.saveSetting("uses_${card.id}", (store.setting("uses_${card.id}", "0").toInt() + 1).toString())
                }
                Surface(Modifier.fillMaxSize()) {
                    Column(Modifier.verticalScroll(rememberScrollState()).padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(card.name, style = MaterialTheme.typography.headlineSmall)
                        Spacer(Modifier.height(14.dp))
                        CardIdentity(card, Modifier.fillMaxWidth().height(100.dp))
                        Spacer(Modifier.height(14.dp))
                        var rotated by remember(card.id) { mutableStateOf(false) }
                        if (rotated) Box(Modifier.fillMaxWidth().height(480.dp), contentAlignment = Alignment.Center) {
                            BarcodeView(card.code, card.format, s.invalidCode, Modifier.requiredSize(480.dp, 240.dp).rotate(90f))
                        } else BarcodeView(card.code, card.format, s.invalidCode, Modifier.fillMaxWidth().height(360.dp))
                        if (card.format !in listOf(BarcodeFormat.QR_CODE.name, BarcodeFormat.DATA_MATRIX.name, BarcodeFormat.AZTEC.name))
                            TextButton(onClick = { rotated = !rotated }) { Text(s.rotate) }
                        Spacer(Modifier.height(8.dp)); Text(card.code, style = MaterialTheme.typography.bodyLarge)
                        Spacer(Modifier.height(16.dp))
                        if (card.note.isNotBlank()) {
                            Text(card.note)
                            Spacer(Modifier.height(16.dp))
                        }
                        TextButton(onClick = {
                            val updated = card.copy(favorite = !card.favorite)
                            cards = cards.map { if (it.id == card.id) updated else it }
                            store.save(cards); selected = updated
                        }) { Icon(if (card.favorite) Icons.Default.Star else Icons.Default.StarBorder, null); Text(s.favorite) }
                        OutlinedButton(onClick = {
                            val shortcut = ShortcutInfoCompat.Builder(activity, card.id)
                                .setShortLabel(card.name)
                                .setIcon(IconCompat.createWithResource(activity, R.mipmap.ic_launcher))
                                .setIntent(Intent(activity, MainActivity::class.java).setAction(Intent.ACTION_VIEW).putExtra(EXTRA_CARD, card.id))
                                .build()
                            ShortcutManagerCompat.requestPinShortcut(activity, shortcut, null)
                        }) { Text(s.addShortcut) }
                        Row {
                            TextButton(onClick = {
                                editingId = card.id; originalPhoto = card.photoPath
                                name = card.name; code = card.code; format = card.format
                                pendingPhoto = card.photoPath; emoji = card.emoji; note = card.note; color = card.color
                                selected = null; showAdd = true
                            }) { Icon(Icons.Default.Edit, null); Text(s.edit) }
                            TextButton(onClick = { confirmDelete = card }) { Icon(Icons.Default.Delete, null); Text(s.delete) }
                            TextButton(onClick = { selected = null }) { Text(s.close) }
                        }
                    }
                }
            }
        }
        confirmDelete?.let { card ->
            AlertDialog(
                onDismissRequest = { confirmDelete = null },
                title = { Text(s.confirmDelete) }, text = { Text(card.name) },
                confirmButton = { TextButton(onClick = {
                    card.photoPath?.let { File(it).delete() }
                    cards = cards.filterNot { it.id == card.id }; store.save(cards)
                    confirmDelete = null; selected = null
                }) { Text(s.delete) } },
                dismissButton = { TextButton(onClick = { confirmDelete = null }) { Text(s.cancel) } }
            )
        }
    }
}

@Composable
private fun CardIdentity(card: LoyaltyCard, modifier: Modifier = Modifier) {
    val bitmap = remember(card.photoPath) { card.photoPath?.let { BitmapFactory.decodeFile(it) } }
    Box(modifier.background(MaterialTheme.colorScheme.secondaryContainer, RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
        when {
            bitmap != null -> Image(bitmap.asImageBitmap(), contentDescription = card.name, modifier = Modifier.fillMaxSize())
            card.emoji.isNotBlank() -> Text(card.emoji, style = MaterialTheme.typography.headlineLarge)
            else -> Icon(Icons.Default.CreditCard, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(30.dp))
        }
    }
}

private fun Int.toFormatName(): String = when (this) {
    Barcode.FORMAT_CODE_39 -> BarcodeFormat.CODE_39
    Barcode.FORMAT_CODE_93 -> BarcodeFormat.CODE_93
    Barcode.FORMAT_CODABAR -> BarcodeFormat.CODABAR
    Barcode.FORMAT_DATA_MATRIX -> BarcodeFormat.DATA_MATRIX
    Barcode.FORMAT_EAN_13 -> BarcodeFormat.EAN_13
    Barcode.FORMAT_EAN_8 -> BarcodeFormat.EAN_8
    Barcode.FORMAT_ITF -> BarcodeFormat.ITF
    Barcode.FORMAT_QR_CODE -> BarcodeFormat.QR_CODE
    Barcode.FORMAT_UPC_A -> BarcodeFormat.UPC_A
    Barcode.FORMAT_UPC_E -> BarcodeFormat.UPC_E
    Barcode.FORMAT_PDF417 -> BarcodeFormat.PDF_417
    Barcode.FORMAT_AZTEC -> BarcodeFormat.AZTEC
    else -> BarcodeFormat.CODE_128
}.name

@Composable
private fun BarcodeView(value: String, format: String, invalidMessage: String, modifier: Modifier = Modifier) {
    val matrix = remember(value, format) {
        try {
            val f = runCatching { BarcodeFormat.valueOf(format) }.getOrDefault(BarcodeFormat.CODE_128)
            MultiFormatWriter().encode(value, f, 1, 1)
        } catch (_: Exception) { null }
    }
    if (matrix == null) Text(invalidMessage, color = Color.Red)
    else {
        val bitmap = remember(matrix) {
            val pixels = IntArray(matrix.width * matrix.height) {
                if (matrix[it % matrix.width, it / matrix.width]) android.graphics.Color.BLACK else android.graphics.Color.WHITE
            }
            Bitmap.createBitmap(pixels, matrix.width, matrix.height, Bitmap.Config.ARGB_8888).asImageBitmap()
        }
        Image(bitmap, null, modifier.background(Color.White).padding(5.dp),
            contentScale = if (matrix.height == 1) ContentScale.FillBounds else ContentScale.Fit,
            filterQuality = FilterQuality.None)
    }
}