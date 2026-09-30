package com.easit.special.bundles

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.io.File
import java.util.zip.ZipFile

private data class BundleData(val name: String, val version: String, val summary: String, val file: File, val paths: List<String>)

private suspend fun loadBundle(context: Context, id: String): BundleData = withContext(Dispatchers.IO) {
    val catalog = JSONArray(context.assets.open("bundles/catalog.json").bufferedReader().use { it.readText() })
    val info = (0 until catalog.length()).map { catalog.getJSONObject(it) }.first { it.getString("id") == id }
    val folder = File(context.cacheDir, "shared-bundles").apply { mkdirs() }
    val file = File(folder, info.getString("archive"))
    // Always refresh so a new app build cannot share a stale bundle with the same version.
    val temporary = File.createTempFile("bundle-", ".zip", folder)
    try {
        context.assets.open("bundles/${file.name}").use { input -> temporary.outputStream().use { input.copyTo(it) } }
        check(temporary.renameTo(file)) { "Unable to prepare bundle" }
    } finally { temporary.delete() }
    val paths = ZipFile(file).use { zip -> zip.entries().asSequence().filter { !it.isDirectory }.map { it.name.removePrefix("$id/") }.sorted().toList() }
    BundleData(info.getString("name"), info.getString("version"), info.getString("summary"), file, paths)
}

private suspend fun readText(bundle: BundleData, id: String, path: String): String = withContext(Dispatchers.IO) {
    ZipFile(bundle.file).use { zip ->
        val entry = requireNotNull(zip.getEntry("$id/$path"))
        zip.getInputStream(entry).bufferedReader().use { it.readText() }
    }
}

/** A full-screen dialog preserves the lesson and its tuning while users inspect their bundle. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BundleScreen(id: String, onClose: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var bundle by remember(id) { mutableStateOf<BundleData?>(null) }
    var error by remember(id) { mutableStateOf<String?>(null) }
    var attempt by remember { mutableIntStateOf(0) }
    var selected by rememberSaveable(id) { mutableStateOf<String?>(null) }
    var preview by remember { mutableStateOf<String?>(null) }
    var previewError by remember { mutableStateOf(false) }
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(id, attempt) {
        error = null
        try { bundle = loadBundle(context, id) }
        catch (e: kotlinx.coroutines.CancellationException) { throw e }
        catch (e: Exception) { error = "Couldn't open this bundle. Please try again." }
    }
    LaunchedEffect(selected, bundle) {
        preview = null
        previewError = false
        val data = bundle
        val path = selected
        if (data != null && path != null) {
            try { preview = readText(data, id, path) }
            catch (e: kotlinx.coroutines.CancellationException) { throw e }
            catch (e: Exception) { previewError = true }
        }
    }
    Dialog(onDismissRequest = { if (selected != null) selected = null else onClose() }, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        BackHandler { if (selected != null) selected = null else onClose() }
        Scaffold(
            modifier = Modifier.fillMaxSize().systemBarsPadding(),
            topBar = { TopAppBar(title = { Text(if (selected == null) "Get the bundle" else "File preview") }, navigationIcon = {
                TextButton(onClick = { if (selected != null) selected = null else onClose() }) { Text("Back") }
            }) },
            snackbarHost = { SnackbarHost(snackbar) },
        ) { padding ->
            val data = bundle
            when {
                error != null -> Column(Modifier.padding(padding).padding(24.dp)) {
                    Text(error!!)
                    Button(onClick = { attempt++ }) { Text("Try again") }
                }
                data == null -> Box(Modifier.padding(padding).padding(24.dp)) { CircularProgressIndicator() }
                selected != null -> LazyColumn(Modifier.padding(padding), contentPadding = PaddingValues(24.dp)) {
                    item {
                        Text(selected!!, style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(16.dp))
                        if (previewError) Text("Couldn't read this file. Go back and try again.")
                        else if (preview == null) CircularProgressIndicator()
                        else SelectionContainer { Text(preview!!, fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.bodySmall) }
                    }
                }
                else -> LazyColumn(Modifier.padding(padding), contentPadding = PaddingValues(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    item {
                        Text(data.name, style = MaterialTheme.typography.headlineLarge)
                        Text("v${data.version} · ${data.paths.size} files · ${(data.file.length() / 1024)} KB", style = MaterialTheme.typography.labelMedium)
                        Spacer(Modifier.height(16.dp))
                        Text(data.summary, style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(8.dp))
                        Text("Take this style into your own project. The ZIP includes AI instructions, design tokens, Compose and web components, and reference images.")
                    }
                    item {
                        Button(modifier = Modifier.fillMaxWidth(), onClick = {
                            scope.launch {
                                try {
                                    val uri = FileProvider.getUriForFile(context, "${context.packageName}.bundles", data.file)
                                    val send = Intent(Intent.ACTION_SEND).apply {
                                        type = "application/zip"
                                        putExtra(Intent.EXTRA_STREAM, uri)
                                        clipData = ClipData.newRawUri(data.name, uri)
                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    }
                                    context.startActivity(Intent.createChooser(send, "Share ${data.name}"))
                                } catch (e: Exception) { snackbar.showSnackbar("Couldn't open sharing. Please try again.") }
                            }
                        }) { Text("Share ZIP") }
                        OutlinedButton(modifier = Modifier.fillMaxWidth(), onClick = {
                            scope.launch {
                                try {
                                    val skill = readText(data, id, "SKILL.md")
                                    (context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager).setPrimaryClip(ClipData.newPlainText("${data.name} SKILL.md", skill))
                                    snackbar.showSnackbar("SKILL.md copied")
                                } catch (e: kotlinx.coroutines.CancellationException) { throw e }
                                catch (e: Exception) { snackbar.showSnackbar("Couldn't copy instructions. Please try again.") }
                            }
                        }) { Text("Copy SKILL.md") }
                    }
                    item {
                        Text("Use with your AI", style = MaterialTheme.typography.titleLarge)
                        Text("Share the ZIP to your computer, extract it into your project, and follow INSTALL.md. Ask your AI to read SKILL.md before building a screen. Copying the instructions alone does not include the components or reference images.")
                        TextButton(onClick = { selected = "INSTALL.md" }) { Text("Read install guide") }
                        Text("Inside the bundle", style = MaterialTheme.typography.titleLarge)
                    }
                    items(data.paths, key = { it }) { path ->
                        val isText = path.substringAfterLast('.') in setOf("md", "mdc", "json", "kt", "css", "tsx", "js", "html")
                        Surface(shape = MaterialTheme.shapes.medium, tonalElevation = 2.dp, modifier = Modifier.fillMaxWidth().then(if (isText) Modifier.clickable { selected = path } else Modifier)) {
                            Column(Modifier.padding(16.dp)) {
                                Text(path, style = MaterialTheme.typography.bodyMedium)
                                Text(if (isText) "Tap to preview" else "Included in ZIP", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }
    }
}
