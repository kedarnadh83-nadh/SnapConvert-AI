package com.snapconvert.ai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.FilePresent
import androidx.compose.material.icons.outlined.GridOn
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.Slideshow
import androidx.compose.material.icons.outlined.TableChart
import androidx.compose.material.icons.outlined.TextSnippet
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Ink = Color(0xFF101827)
private val Violet = Color(0xFF796CF4)
private val Muted = Color(0xFF8B95A8)
private val Canvas = Color(0xFFF6F7FB)

private data class ConversionTool(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val accent: Color
)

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
        setContent {
            SnapConvertTheme {
                SnapConvertHome()
            }
        }
    }
}

@Composable
private fun SnapConvertTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Violet,
            background = Canvas,
            surface = Color.White,
            onSurface = Ink,
            onBackground = Ink
        ),
        content = content
    )
}

@Composable
private fun SnapConvertHome() {
    var selectedTool by remember { mutableStateOf<ConversionTool?>(null) }
    var selectedTab by remember { mutableIntStateOf(0) }

    Scaffold(
        containerColor = Canvas,
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                val tabs = listOf("Home", "Scanner", "Utilities", "History")
                val icons = listOf(
                    Icons.Outlined.GridOn,
                    Icons.Outlined.Image,
                    Icons.Outlined.FilePresent,
                    Icons.Outlined.Description
                )
                tabs.forEachIndexed { index, label ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = { Icon(icons[index], contentDescription = label) },
                        label = { Text(label, fontSize = 10.sp) }
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Canvas)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Ink)
                    .padding(horizontal = 20.dp, vertical = 17.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .background(Violet, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("S", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                }
                Column(modifier = Modifier.padding(start = 11.dp)) {
                    Text("SnapConvert AI", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    Text("YOUR DOCUMENT WORKSPACE", color = Color(0xFFB9B4FF), fontSize = 9.sp, letterSpacing = 1.3.sp)
                }
                Spacer(Modifier.weight(1f))
                Surface(color = Color(0xFF263448), shape = CircleShape) {
                    Text("PRO", color = Color(0xFFC7C1FF), fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                }
            }

            androidx.compose.foundation.lazy.LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 22.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(17.dp)
            ) {
                item {
                    Column {
                        Text("DOCUMENT INTELLIGENCE", color = Violet, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                        Text(
                            "One photo.\nYour choice.",
                            color = Ink,
                            fontSize = 34.sp,
                            lineHeight = 39.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(top = 9.dp)
                        )
                        Text(
                            "Create useful, editable documents from the photos you capture.",
                            color = Muted,
                            fontSize = 13.sp,
                            lineHeight = 19.sp,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }
                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = Ink),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Brush.linearGradient(listOf(Color(0xFF202B43), Color(0xFF171D35), Color(0xFF30275E))))
                                .padding(20.dp)
                        ) {
                            Column {
                                Text("START WITH YOUR OUTPUT", color = Color(0xFFB9B4FF), fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                                Text("What do you want to create?", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 19.sp, modifier = Modifier.padding(top = 9.dp))
                                Text("Choose a format first. SnapConvert follows your choice.", color = Color(0xFFB9C3D3), fontSize = 11.sp, lineHeight = 16.sp, modifier = Modifier.padding(top = 6.dp))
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
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(534.dp),
                        userScrollEnabled = false,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(tools) { tool ->
                            ToolCard(tool = tool, selected = selectedTool == tool) {
                                selectedTool = tool
                            }
                        }
                    }
                }
                if (selectedTool != null) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFEEECFF)),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(Modifier.padding(15.dp)) {
                                Text("SELECTED OUTPUT", color = Violet, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                                Text(selectedTool!!.title, color = Ink, fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 5.dp))
                                Text("The next stage will open the dedicated capture and conversion workflow.", color = Color(0xFF626B80), fontSize = 11.sp, lineHeight = 16.sp, modifier = Modifier.padding(top = 4.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ToolCard(tool: ConversionTool, selected: Boolean, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = if (selected) Color(0xFFF0EEFF) else Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = if (selected) 2.dp else 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(126.dp)
    ) {
        Column(Modifier.padding(13.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .background(tool.accent.copy(alpha = 0.12f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(tool.icon, contentDescription = null, tint = tool.accent, modifier = Modifier.size(20.dp))
            }
            Column {
                Text(tool.title, color = Ink, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text(tool.description, color = Muted, fontSize = 9.sp, lineHeight = 12.sp, modifier = Modifier.padding(top = 3.dp))
            }
        }
    }
}
