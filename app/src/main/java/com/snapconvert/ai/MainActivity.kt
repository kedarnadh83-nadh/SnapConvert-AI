package com.snapconvert.ai

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.FilePresent
import androidx.compose.material.icons.outlined.GridOn
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.Slideshow
import androidx.compose.material.icons.outlined.TableChart
import androidx.compose.material.icons.outlined.TextSnippet
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import com.snapconvert.ai.core.recognition.LocalTextRecognizer
import com.snapconvert.ai.core.export.DocumentExporter
import com.snapconvert.ai.core.export.SpreadsheetExporter
import com.snapconvert.ai.core.export.WordExporter
import com.snapconvert.ai.core.export.PowerPointExporter
import com.snapconvert.ai.core.export.ImageExporter
import com.snapconvert.ai.core.export.ImageOutputFormat
import com.snapconvert.ai.core.export.ImageCrop
import com.snapconvert.ai.core.recognition.ReconstructedTable
import com.snapconvert.ai.core.recognition.ReconstructedRow
import com.snapconvert.ai.core.recognition.ReconstructedCell
import com.snapconvert.ai.core.recognition.TableReconstructor
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import java.io.File

private val Ink = Color(0xFF101827)
private val Violet = Color(0xFF796CF4)
private val Muted = Color(0xFF8B95A8)
private val Canvas = Color(0xFFF6F7FB)

private data class ConversionTool(val title: String, val description: String, val icon: ImageVector, val accent: Color)
private val tools = listOf(
    ConversionTool("Photo to PDF", "Scanned pages, combined into PDF", Icons.Outlined.PictureAsPdf, Color(0xFF7668E8)),
    ConversionTool("Photo to Excel", "Rebuild tables into cells", Icons.Outlined.TableChart, Color(0xFF24966A)),
    ConversionTool("Photo to Word", "Create editable documents", Icons.Outlined.Description, Color(0xFF3978C9)),
    ConversionTool("Photo to PowerPoint", "Turn notes into slides", Icons.Outlined.Slideshow, Color(0xFFD77A3B)),
    ConversionTool("Photo to Text", "Extract and review text", Icons.Outlined.TextSnippet, Color(0xFF2596A5)),
    ConversionTool("Photo to CSV", "Structure rows and columns", Icons.Outlined.GridOn, Color(0xFF269782)),
    ConversionTool("JPG / PNG", "Convert image formats", Icons.Outlined.Image, Color(0xFFCA6284)),
    ConversionTool("Document tools", "More PDF and image utilities", Icons.Outlined.FilePresent, Color(0xFF64748B))
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { SnapConvertTheme { SnapConvertHome() } }
    }
}

@Composable
private fun SnapConvertTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(primary = Violet, background = Canvas, surface = Color.White, onSurface = Ink, onBackground = Ink),
        content = content
    )
}

@Composable
private fun SnapConvertHome() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var selectedTool by remember { mutableStateOf<ConversionTool?>(null) }
    var selectedTab by remember { mutableIntStateOf(0) }
    val selectedImages = remember { mutableStateListOf<Uri>() }
    val imageRotations = remember { androidx.compose.runtime.mutableStateMapOf<Uri, Float>() }
    val imageCrops = remember { androidx.compose.runtime.mutableStateMapOf<Uri, ImageCrop>() }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }
    var pendingCameraFile by remember { mutableStateOf<File?>(null) }
    var isRecognizing by remember { mutableStateOf(false) }
    var recognitionMessage by remember { mutableStateOf<String?>(null) }
    var recognizedText by remember { mutableStateOf("") }
    var showReview by remember { mutableStateOf(false) }
    var showTableReview by remember { mutableStateOf(false) }
    var reconstructedTable by remember { mutableStateOf<ReconstructedTable?>(null) }
    var exportMessage by remember { mutableStateOf<String?>(null) }

    val docxSaveLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/vnd.openxmlformats-officedocument.wordprocessingml.document")) { destination ->
        if (destination != null) scope.launch {
            exportMessage = runCatching {
                WordExporter.saveDocx(context.contentResolver, destination, recognizedText)
            }.fold({ "Word document saved successfully." }, { "Could not save Word document: ${it.localizedMessage ?: "please try again."}" })
        }
    }
    val pptxSaveLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/vnd.openxmlformats-officedocument.presentationml.presentation")) { destination ->
        if (destination != null) scope.launch {
            exportMessage = runCatching {
                PowerPointExporter.savePptx(context.contentResolver, destination, recognizedText)
            }.fold({ "PowerPoint presentation saved successfully." }, { "Could not save PowerPoint: ${it.localizedMessage ?: "please try again."}" })
        }
    }
    val textSaveLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/plain")) { destination ->
        if (destination != null) scope.launch {
            exportMessage = try {
                DocumentExporter.saveText(context.contentResolver, destination, recognizedText)
                "Text file saved successfully."
            } catch (error: Exception) {
                "Could not save text: ${error.localizedMessage ?: "please try again."}"
            }
        }
    }
    val csvSaveLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { destination ->
        val table = reconstructedTable
        if (destination != null && table != null) scope.launch {
            exportMessage = runCatching {
                SpreadsheetExporter.saveCsv(context.contentResolver, destination, table)
                "CSV file saved successfully."
            }.fold({ "CSV file saved successfully." }, { "Could not save CSV: ${it.localizedMessage ?: "please try again."}" })
        }
    }
    val xlsxSaveLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")) { destination ->
        val table = reconstructedTable
        if (destination != null && table != null) scope.launch {
            exportMessage = runCatching {
                SpreadsheetExporter.saveXlsx(context.contentResolver, destination, table)
                "Excel workbook saved successfully."
            }.fold({ "Excel workbook saved successfully." }, { "Could not save Excel: ${it.localizedMessage ?: "please try again."}" })
        }
    }
    val pdfSaveLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { destination ->
        if (destination != null) scope.launch {
            exportMessage = try {
                DocumentExporter.savePdf(context.contentResolver, destination, recognizedText)
                "PDF created and saved successfully."
            } catch (error: Exception) {
                "Could not create PDF: ${error.localizedMessage ?: "please try again."}"
            }
        }
    }

    val jpgSaveLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("image/jpeg")) { destination ->
        val source = selectedImages.firstOrNull()
        if (destination != null && source != null) scope.launch {
            exportMessage = runCatching {
                ImageExporter.save(context.contentResolver, source, destination, ImageOutputFormat.JPG, imageRotations[source] ?: 0f, imageCrops[source] ?: ImageCrop())
            }.fold({ "JPG image saved successfully." }, { "Could not save JPG: ${it.localizedMessage ?: "please try again."}" })
        }
    }
    val pngSaveLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("image/png")) { destination ->
        val source = selectedImages.firstOrNull()
        if (destination != null && source != null) scope.launch {
            exportMessage = runCatching {
                ImageExporter.save(context.contentResolver, source, destination, ImageOutputFormat.PNG, imageRotations[source] ?: 0f, imageCrops[source] ?: ImageCrop())
            }.fold({ "PNG image saved successfully." }, { "Could not save PNG: ${it.localizedMessage ?: "please try again."}" })
        }
    }

    val galleryPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        uris.forEach { uri ->
            runCatching { context.contentResolver.takePersistableUriPermission(uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            if (uri !in selectedImages) selectedImages.add(uri)
        }
    }
    val cameraCapture = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        val uri = pendingCameraUri
        if (success && uri != null && uri !in selectedImages) selectedImages.add(uri)
        else if (!success) pendingCameraFile?.delete()
        pendingCameraUri = null
        pendingCameraFile = null
    }

    fun launchCamera() {
        val directory = File(context.cacheDir, "captures").apply { mkdirs() }
        val file = File(directory, "snap_${System.currentTimeMillis()}.jpg")
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        pendingCameraUri = uri
        pendingCameraFile = file
        cameraCapture.launch(uri)
    }

    Scaffold(
        containerColor = Canvas,
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                listOf("Home", "Scanner", "Utilities", "History").forEachIndexed { index, label ->
                    val icons = listOf(Icons.Outlined.GridOn, Icons.Outlined.Image, Icons.Outlined.FilePresent, Icons.Outlined.Description)
                    NavigationBarItem(selected = selectedTab == index, onClick = { selectedTab = index }, icon = { Icon(icons[index], contentDescription = label) }, label = { Text(label, fontSize = 10.sp) })
                }
            }
        }
    ) { innerPadding ->
        Column(Modifier.fillMaxSize().padding(innerPadding).background(Canvas)) {
            Row(
                Modifier.fillMaxWidth().background(Color.White).padding(horizontal = 20.dp, vertical = 17.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.size(38.dp).background(Violet, RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                    Text("S", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                }
                Column(Modifier.padding(start = 11.dp)) {
                    Text("SnapConvert AI", color = Ink, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    Text("YOUR DOCUMENT WORKSPACE", color = Muted, fontSize = 9.sp, letterSpacing = 1.3.sp)
                }
                Spacer(Modifier.weight(1f))
                Surface(color = Color(0xFFF0EEFF), shape = CircleShape) {
                    Text("BETA", color = Violet, fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                }
            }

            if (showTableReview && reconstructedTable != null) {
                TableReviewScreen(
                    table = reconstructedTable!!,
                    toolName = selectedTool?.title ?: "Photo to Excel",
                    exportMessage = exportMessage,
                    onBack = { showTableReview = false },
                    onExportCsv = { exportMessage = null; csvSaveLauncher.launch("SnapConvert-Table.csv") },
                    onExportXlsx = { exportMessage = null; xlsxSaveLauncher.launch("SnapConvert-Table.xlsx") },
                    onCellChange = { rowIndex, columnIndex, value ->
                        val current = reconstructedTable ?: return@TableReviewScreen
                        val rows = current.rows.toMutableList()
                        val row = rows[rowIndex]
                        val cells = row.cells.toMutableList()
                        val existing = cells.indexOfFirst { it.columnIndex == columnIndex }
                        if (existing >= 0) cells[existing] = cells[existing].copy(text = value)
                        else cells.add(ReconstructedCell(value, columnIndex, emptyList()))
                        rows[rowIndex] = row.copy(cells = cells.sortedBy { it.columnIndex })
                        reconstructedTable = current.copy(rows = rows)
                    }
                )
            } else if (showReview) {
                ReviewScreen(
                    toolName = selectedTool?.title ?: "Selected format",
                    text = recognizedText,
                    onTextChange = { recognizedText = it },
                    onBack = { showReview = false },
                    onClear = { recognizedText = ""; exportMessage = null },
                    exportMessage = exportMessage,
                    onExport = {
                        exportMessage = null
                        when (selectedTool?.title) {
                            "Photo to Text" -> textSaveLauncher.launch("SnapConvert-Text.txt")
                            "Photo to PDF" -> pdfSaveLauncher.launch("SnapConvert-Document.pdf")
                            "Photo to Word" -> docxSaveLauncher.launch("SnapConvert-Document.docx")
                            "Photo to PowerPoint" -> pptxSaveLauncher.launch("SnapConvert-Presentation.pptx")
                        }
                    }
                )
            } else if (selectedTool == null) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 22.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(17.dp)
                ) {
                    item {
                        Column {
                            Text("DOCUMENT INTELLIGENCE", color = Violet, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                            Text("One photo.\nYour choice.", color = Ink, fontSize = 34.sp, lineHeight = 39.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(top = 9.dp))
                            Text("Create useful, editable documents from the photos you capture.", color = Muted, fontSize = 13.sp, lineHeight = 19.sp, modifier = Modifier.padding(top = 8.dp))
                        }
                    }
                    item {
                        Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Color.White), modifier = Modifier.fillMaxWidth()) {
                            Box(Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(Color(0xFFF1F0FF), Color(0xFFEAF3FF), Color(0xFFF8F9FF)))).padding(20.dp)) {
                                Column {
                                    Text("START WITH YOUR OUTPUT", color = Violet, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                                    Text("What do you want to create?", color = Ink, fontWeight = FontWeight.Bold, fontSize = 19.sp, modifier = Modifier.padding(top = 9.dp))
                                    Text("Choose a format first. SnapConvert follows your choice.", color = Muted, fontSize = 11.sp, lineHeight = 16.sp, modifier = Modifier.padding(top = 6.dp))
                                }
                            }
                        }
                    }
                    item {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Conversion tools", color = Ink, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.weight(1f))
                            Text("SELECT OUTPUT", color = Muted, fontSize = 9.sp, letterSpacing = 1.sp)
                        }
                    }
                    item {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            modifier = Modifier.fillMaxWidth().height(534.dp),
                            userScrollEnabled = false,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(tools) { tool -> ToolCard(tool, false) { selectedTool = tool } }
                        }
                    }
                }
            } else {
                SelectionScreen(
                    tool = selectedTool!!,
                    images = selectedImages,
                    onBack = { selectedTool = null; selectedImages.clear() },
                    onCamera = { launchCamera() },
                    onGallery = { galleryPicker.launch(arrayOf("image/*")) },
                    onRemove = { selectedImages.remove(it); imageRotations.remove(it) },
                    rotations = imageRotations,
                    onRotate = { uri -> imageRotations[uri] = ((imageRotations[uri] ?: 0f) + 90f) % 360f },
                    crops = imageCrops,
                    onCropChange = { uri, crop -> imageCrops[uri] = crop },
                    isRecognizing = isRecognizing,
                    recognitionMessage = recognitionMessage,
                    exportMessage = exportMessage,
                    onExportJpg = { exportMessage = null; jpgSaveLauncher.launch("SnapConvert-Image.jpg") },
                    onExportPng = { exportMessage = null; pngSaveLauncher.launch("SnapConvert-Image.png") },
                    onConvert = {
                        if (selectedImages.isNotEmpty() && !isRecognizing) {
                            isRecognizing = true
                            recognitionMessage = "Reading ${selectedImages.size} photo(s) on this device…"
                            val pages = selectedImages.toList()
                            scope.launch {
                                var recognizer: LocalTextRecognizer? = null
                                try {
                                    val activeRecognizer = LocalTextRecognizer(context)
                                    recognizer = activeRecognizer
                                    val results = pages.mapIndexed { index, uri -> activeRecognizer.recognize(uri, index) }
                                    val allBlocks = results.flatMap { it.blocks }
                                    if (allBlocks.isEmpty()) {
                                        recognitionMessage = "No readable text was found. Try a clearer, well-lit photo."
                                    } else if (selectedTool?.title == "Photo to Excel" || selectedTool?.title == "Photo to CSV") {
                                        reconstructedTable = TableReconstructor.reconstruct(allBlocks)
                                        exportMessage = null
                                        recognitionMessage = null
                                        showTableReview = true
                                    } else {
                                        recognizedText = results.joinToString("\n\n") { page ->
                                            page.blocks.joinToString("\n") { it.text }
                                        }
                                        exportMessage = null
                                        showReview = true
                                    }
                                } catch (error: Exception) {
                                    recognitionMessage = error.localizedMessage ?: "Recognition failed. Please try another photo."
                                } finally {
                                    recognizer?.close()
                                    isRecognizing = false
                                }
                            }
                        }
                    },
                    onMove = { uri, direction ->
                        val index = selectedImages.indexOf(uri)
                        val target = index + direction
                        if (index >= 0 && target in selectedImages.indices) {
                            val item = selectedImages.removeAt(index)
                            selectedImages.add(target, item)
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun SelectionScreen(
    tool: ConversionTool,
    images: List<Uri>,
    onBack: () -> Unit,
    onCamera: () -> Unit,
    onGallery: () -> Unit,
    onRemove: (Uri) -> Unit,
    rotations: Map<Uri, Float>,
    onRotate: (Uri) -> Unit,
    crops: Map<Uri, ImageCrop>,
    onCropChange: (Uri, ImageCrop) -> Unit,
    onMove: (Uri, Int) -> Unit,
    isRecognizing: Boolean,
    recognitionMessage: String?,
    exportMessage: String?,
    onExportJpg: () -> Unit,
    onExportPng: () -> Unit,
    onConvert: () -> Unit
) {
    Column(Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 18.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Outlined.ArrowBack, contentDescription = "Back", tint = Ink) }
            Column(Modifier.padding(start = 4.dp)) {
                Text("Prepare your photos", color = Ink, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                Text("Output: ${tool.title}", color = Violet, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        Text("Arrange your pages, rotate previews and remove images before conversion.", color = Muted, fontSize = 12.sp, lineHeight = 18.sp, modifier = Modifier.padding(top = 10.dp, bottom = 18.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(onClick = onCamera, modifier = Modifier.weight(1f), shape = RoundedCornerShape(14.dp)) {
                Icon(Icons.Outlined.PhotoCamera, contentDescription = null, modifier = Modifier.size(18.dp))
                Text(" Camera", modifier = Modifier.padding(start = 5.dp))
            }
            Button(onClick = onGallery, modifier = Modifier.weight(1f), shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = Violet)) {
                Icon(Icons.Outlined.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                Text(" Gallery", modifier = Modifier.padding(start = 5.dp))
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 24.dp, bottom = 10.dp)) {
            Text("Selected images", color = Ink, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(Modifier.weight(1f))
            Text("${images.size} selected", color = Violet, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
        if (images.isEmpty()) {
            Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Color.White), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.fillMaxWidth().padding(vertical = 34.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Outlined.Image, contentDescription = null, tint = Violet, modifier = Modifier.size(36.dp))
                    Text("No photos added yet", color = Ink, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 10.dp))
                    Text("Capture a new photo or choose from your gallery.", color = Muted, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
                }
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                items(images, key = { it.toString() }) { uri ->
                    val crop = crops[uri] ?: ImageCrop()
                    var cropExpanded by remember(uri) { mutableStateOf(false) }
                    Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = Color.White), modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.fillMaxWidth().padding(9.dp)) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            AsyncImage(model = uri, contentDescription = "Selected photo", modifier = Modifier.size(66.dp).graphicsLayer { rotationZ = rotations[uri] ?: 0f }.background(Color(0xFFE9ECF3), RoundedCornerShape(10.dp)))
                            Column(Modifier.weight(1f).padding(horizontal = 11.dp)) {
                                Text("Image ${images.indexOf(uri) + 1}", color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                Text("Page ${images.indexOf(uri) + 1} · Preview rotation ${rotations[uri]?.toInt() ?: 0}°", color = Muted, fontSize = 10.sp, modifier = Modifier.padding(top = 3.dp))
                                TextButton(onClick = { cropExpanded = !cropExpanded }) { Text(if (cropExpanded) "Hide crop" else "Adjust crop", color = Violet, fontSize = 10.sp) }
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Row {
                                    IconButton(onClick = { onMove(uri, -1) }, enabled = images.indexOf(uri) > 0) { Text("↑", color = Violet, fontSize = 18.sp) }
                                    IconButton(onClick = { onMove(uri, 1) }, enabled = images.indexOf(uri) < images.lastIndex) { Text("↓", color = Violet, fontSize = 18.sp) }
                                }
                                Row {
                                    IconButton(onClick = { onRotate(uri) }) { Text("↻", color = Ink, fontSize = 20.sp) }
                                    IconButton(onClick = { onRemove(uri) }) { Text("×", color = Color(0xFFB84B62), fontSize = 23.sp) }
                                }
                            }
                        }
                        if (cropExpanded) {
                            Text("Trim image edges · applied to JPG/PNG export", color = Muted, fontSize = 10.sp)
                            CropSlider("Left", crop.left) { onCropChange(uri, crop.copy(left = it.coerceAtMost(0.45f - crop.right))) }
                            CropSlider("Top", crop.top) { onCropChange(uri, crop.copy(top = it.coerceAtMost(0.45f - crop.bottom))) }
                            CropSlider("Right", crop.right) { onCropChange(uri, crop.copy(right = it.coerceAtMost(0.45f - crop.left))) }
                            CropSlider("Bottom", crop.bottom) { onCropChange(uri, crop.copy(bottom = it.coerceAtMost(0.45f - crop.top))) }
                            androidx.compose.material3.TextButton(onClick = { onCropChange(uri, ImageCrop()) }) { Text("Reset crop", color = Muted, fontSize = 10.sp) }
                        }
                        }
                    }
                }
            }
        }
        if (recognitionMessage != null) {
            Text(recognitionMessage, color = if (recognitionMessage.startsWith("No readable") || recognitionMessage.startsWith("Recognition failed")) Color(0xFFB84B62) else Violet, fontSize = 11.sp, modifier = Modifier.fillMaxWidth().padding(top = 10.dp))
        }
        if (tool.title == "JPG / PNG" && exportMessage != null) {
            Text(exportMessage, color = if (exportMessage.startsWith("Could not")) Color(0xFFB84B62) else Color(0xFF24966A), fontSize = 11.sp, modifier = Modifier.fillMaxWidth().padding(top = 8.dp))
        }
        if (tool.title == "JPG / PNG") {
            Text("Choose the image format to save. The first selected photo is exported at a time, with your preview rotation applied.", color = Muted, fontSize = 10.sp, lineHeight = 15.sp, modifier = Modifier.padding(top = 12.dp))
            Row(Modifier.fillMaxWidth().padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = onExportJpg, enabled = images.isNotEmpty(), modifier = Modifier.weight(1f).height(50.dp), shape = RoundedCornerShape(14.dp)) {
                    Text("Save as JPG", fontWeight = FontWeight.Bold)
                }
                Button(onClick = onExportPng, enabled = images.isNotEmpty(), modifier = Modifier.weight(1f).height(50.dp), shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = Violet)) {
                    Text("Save as PNG", fontWeight = FontWeight.Bold)
                }
            }
        } else {
            Button(
                onClick = onConvert,
                enabled = images.isNotEmpty() && !isRecognizing,
                modifier = Modifier.fillMaxWidth().padding(top = 14.dp).height(50.dp),
                shape = RoundedCornerShape(15.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Violet)
            ) {
                if (isRecognizing) {
                    CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                    Text("  Recognizing…")
                } else {
                    Text("Recognize & review", fontWeight = FontWeight.Bold)
                }
            }
        }
        Surface(
            color = Color(0xFFEEECFF),
            shape = RoundedCornerShape(13.dp),
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
        ) {
            Text(
                "Page order and rotation previews are adjustable. Crop and final file processing are the next preparation features.",
                color = Color(0xFF575078),
                fontSize = 11.sp,
                lineHeight = 16.sp,
                modifier = Modifier.padding(13.dp)
            )
        }
    }
}

@Composable
private fun CropSlider(label: String, value: Float, onChange: (Float) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Text(label, color = Ink, fontSize = 10.sp, modifier = Modifier.size(width = 48.dp, height = 20.dp))
        Slider(value = value, onValueChange = onChange, valueRange = 0f..0.4f, modifier = Modifier.weight(1f))
        Text((value * 100).toInt().toString() + "%", color = Muted, fontSize = 9.sp)
    }
}

@Composable
private fun ToolCard(tool: ConversionTool, selected: Boolean, onClick: () -> Unit) {
    Card(onClick = onClick, shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = if (selected) Color(0xFFF0EEFF) else Color.White), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp), modifier = Modifier.fillMaxWidth().height(126.dp).animateContentSize()) {
        Column(Modifier.padding(13.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Box(Modifier.size(34.dp).background(tool.accent.copy(alpha = 0.12f), RoundedCornerShape(10.dp)), contentAlignment = Alignment.Center) {
                Icon(tool.icon, contentDescription = null, tint = tool.accent, modifier = Modifier.size(20.dp))
            }
            Column {
                Text(tool.title, color = Ink, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text(tool.description, color = Muted, fontSize = 9.sp, lineHeight = 12.sp, modifier = Modifier.padding(top = 3.dp))
            }
        }
    }
}


@Composable
private fun ReviewScreen(
    toolName: String,
    text: String,
    onTextChange: (String) -> Unit,
    onBack: () -> Unit,
    onClear: () -> Unit,
    exportMessage: String?,
    onExport: () -> Unit
) {
    Column(Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 18.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Outlined.ArrowBack, contentDescription = "Back", tint = Ink) }
            Column(Modifier.padding(start = 4.dp)) {
                Text("Review recognized text", color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text("Selected output: $toolName", color = Violet, fontSize = 11.sp)
            }
        }
        Text("Check and correct the recognition result before saving your document.", color = Muted, fontSize = 12.sp, lineHeight = 18.sp, modifier = Modifier.padding(top = 10.dp, bottom = 14.dp))
        OutlinedTextField(
            value = text,
            onValueChange = onTextChange,
            modifier = Modifier.fillMaxWidth().weight(1f),
            label = { Text("Recognized content") },
            placeholder = { Text("Recognized text will appear here") },
            shape = RoundedCornerShape(16.dp)
        )
        if (toolName == "Photo to Text" || toolName == "Photo to PDF" || toolName == "Photo to Word" || toolName == "Photo to PowerPoint") {
            Button(
                onClick = onExport,
                enabled = text.isNotBlank(),
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp).height(50.dp),
                shape = RoundedCornerShape(13.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Violet)
            ) {
                Text(when (toolName) { "Photo to Text" -> "Save as TXT"; "Photo to PDF" -> "Create PDF"; "Photo to Word" -> "Create Word document"; else -> "Create PowerPoint" }, fontWeight = FontWeight.Bold)
            }
        } else {
            Text(
                "The dedicated ${toolName.removePrefix("Photo to ")} exporter is still being developed. You can review and edit the recognized text here.",
                color = Muted,
                fontSize = 11.sp,
                lineHeight = 16.sp,
                modifier = Modifier.padding(top = 12.dp)
            )
        }
        if (exportMessage != null) {
            Text(exportMessage, color = if (exportMessage.startsWith("Could not")) Color(0xFFB84B62) else Color(0xFF24966A), fontSize = 11.sp, modifier = Modifier.padding(top = 9.dp))
        }
        Row(Modifier.fillMaxWidth().padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(onClick = onClear, modifier = Modifier.weight(1f), shape = RoundedCornerShape(13.dp)) { Text("Clear") }
            OutlinedButton(onClick = onBack, modifier = Modifier.weight(1f), shape = RoundedCornerShape(13.dp)) { Text("Back to photos") }
        }
    }
}


@Composable
private fun TableReviewScreen(
    table: ReconstructedTable,
    toolName: String,
    exportMessage: String?,
    onBack: () -> Unit,
    onExportCsv: () -> Unit,
    onExportXlsx: () -> Unit,
    onCellChange: (Int, Int, String) -> Unit
) {
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Outlined.ArrowBack, contentDescription = "Back", tint = Ink) }
            Column(Modifier.padding(start = 4.dp)) {
                Text("Review your table", color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text("${table.rows.size} rows · ${table.columnCount} detected columns", color = Violet, fontSize = 11.sp)
            }
        }
        Text("Tap any cell to correct it. Automatic detection can make mistakes, so review before export.",
            color = Muted, fontSize = 11.sp, lineHeight = 16.sp, modifier = Modifier.padding(vertical = 8.dp))
        if (table.warnings.isNotEmpty()) {
            Text(table.warnings.joinToString(" "), color = Color(0xFF8A642A), fontSize = 10.sp,
                modifier = Modifier.padding(bottom = 8.dp))
        }
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(table.rows.size) { rowIndex ->
                val row = table.rows[rowIndex]
                Card(shape = RoundedCornerShape(13.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Column(Modifier.padding(9.dp)) {
                        Text("Row ${rowIndex + 1}", color = Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            (0 until table.columnCount).forEach { column ->
                                val value = row.cells.firstOrNull { it.columnIndex == column }?.text ?: ""
                                OutlinedTextField(
                                    value = value,
                                    onValueChange = { onCellChange(rowIndex, column, it) },
                                    modifier = Modifier.weight(1f),
                                    label = { Text("Col ${column + 1}", fontSize = 9.sp) },
                                    singleLine = false,
                                    textStyle = androidx.compose.ui.text.TextStyle(fontSize = 11.sp),
                                    shape = RoundedCornerShape(9.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
        if (exportMessage != null) {
            Text(exportMessage, color = if (exportMessage.startsWith("Could not")) Color(0xFFB84B62) else Color(0xFF24966A),
                fontSize = 11.sp, modifier = Modifier.padding(vertical = 6.dp))
        }
        Row(Modifier.fillMaxWidth().padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (toolName == "Photo to CSV") {
                Button(onClick = onExportCsv, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Violet)) {
                    Text("Save CSV", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            } else {
                Button(onClick = onExportXlsx, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Violet)) {
                    Text("Save Excel", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
