package com.example.pocketai.ui.models

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pocketai.data.download.DownloadProgressState
import com.example.pocketai.data.model.AiModelInfo
import com.example.pocketai.ui.theme.BackgroundDark
import com.example.pocketai.ui.theme.CardBackground
import com.example.pocketai.ui.theme.CardBorder
import com.example.pocketai.ui.theme.EmeraldSuccess
import com.example.pocketai.ui.theme.PrimaryIndigo
import com.example.pocketai.ui.theme.SecondaryCyan
import com.example.pocketai.ui.theme.SurfaceDark
import com.example.pocketai.ui.theme.TextPrimary
import com.example.pocketai.ui.theme.TextSecondary
import com.example.pocketai.ui.theme.TextTertiary
import java.util.Locale

@Composable
fun ModelHubScreen(
    onNavigateBack: () -> Unit,
    viewModel: ModelHubViewModel = viewModel()
) {
    val context = LocalContext.current
    val activeModelId by viewModel.activeModelId.collectAsState()
    val downloadStates by viewModel.downloadStates.collectAsState()
    val customModels by viewModel.customModels.collectAsState()

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            viewModel.importCustomGgufFile(uri, context)
            Toast.makeText(context, "Importing custom model file...", Toast.LENGTH_SHORT).show()
        }
    }

    val allModels = AiModelInfo.PREDEFINED_MODELS + customModels

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .statusBarsPadding()
            .navigationBarsPadding(),
        topBar = {
            Surface(
                color = SurfaceDark,
                modifier = Modifier.fillMaxWidth(),
                shadowElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = TextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Column {
                        Text(
                            text = "Offline Model Hub",
                            color = TextPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Ultra-low MB on-device AI engines",
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        },
        containerColor = BackgroundDark
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header Info Banner
            item {
                ModelHubExplainerBanner()
            }

            // List of Curated Models
            items(allModels, key = { it.id }) { modelInfo ->
                val state = downloadStates[modelInfo.id] ?: DownloadProgressState(
                    isCompleted = viewModel.isModelDownloaded(modelInfo)
                )
                val isDownloaded = modelInfo.isPreinstalled || state.isCompleted
                val isActive = activeModelId == modelInfo.id

                ModelCard(
                    modelInfo = modelInfo,
                    downloadState = state,
                    isDownloaded = isDownloaded,
                    isActive = isActive,
                    onSelect = {
                        val success = viewModel.selectModel(modelInfo)
                        if (success) {
                            Toast.makeText(context, "Activated ${modelInfo.displayName}", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(context, "Please download the model first", Toast.LENGTH_SHORT).show()
                        }
                    },
                    onDownload = {
                        viewModel.startDownload(modelInfo)
                    },
                    onCancel = {
                        viewModel.cancelDownload(modelInfo.id)
                    },
                    onDelete = {
                        viewModel.deleteModel(modelInfo)
                        Toast.makeText(context, "Deleted ${modelInfo.displayName}", Toast.LENGTH_SHORT).show()
                    }
                )
            }

            // Custom GGUF File Import Button
            item {
                CustomModelImportCard(
                    onImportClick = {
                        filePickerLauncher.launch("*/*")
                    }
                )
            }

            item {
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
fun ModelHubExplainerBanner() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF131C2D))
            .border(1.dp, Color(0xFF23324C), RoundedCornerShape(14.dp))
            .padding(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.OfflinePin,
                    contentDescription = null,
                    tint = SecondaryCyan,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Edge-Optimized Quantization",
                    color = SecondaryCyan,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = "Traditional 7B models (4GB+) crash mobile RAM and drain battery. Our curated models use 4-bit (Q4_K_M) compression to deliver 50-80 tokens/sec in as little as 95 MB download footprint.",
                color = TextSecondary,
                fontSize = 12.sp,
                lineHeight = 17.sp
            )
        }
    }
}

@Composable
fun ModelCard(
    modelInfo: AiModelInfo,
    downloadState: DownloadProgressState,
    isDownloaded: Boolean,
    isActive: Boolean,
    onSelect: () -> Unit,
    onDownload: () -> Unit,
    onCancel: () -> Unit,
    onDelete: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(CardBackground)
            .border(
                width = if (isActive) 1.5.dp else 1.dp,
                color = if (isActive) PrimaryIndigo else CardBorder,
                shape = RoundedCornerShape(16.dp)
            )
            .padding(16.dp)
    ) {
        // Title row with Tag and Active badge
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = modelInfo.displayName,
                    color = TextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = modelInfo.tag,
                    color = if (modelInfo.isPreinstalled) EmeraldSuccess else SecondaryCyan,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            if (isActive) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(PrimaryIndigo.copy(alpha = 0.2f))
                        .border(1.dp, PrimaryIndigo, RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "ACTIVE",
                        color = PrimaryIndigo,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = modelInfo.description,
            color = TextSecondary,
            fontSize = 12.sp,
            lineHeight = 17.sp
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Specs row (Size, Speed, RAM)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SpecChip(label = "Download", value = modelInfo.sizeFormatted)
            SpecChip(label = "Speed", value = modelInfo.speedTokensSec)
            SpecChip(label = "RAM", value = "${modelInfo.ramRequiredMb} MB")
        }

        // Live Download Progress Bar (When downloading)
        AnimatedVisibility(visible = downloadState.isDownloading) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                LinearProgressIndicator(
                    progress = { downloadState.progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = PrimaryIndigo,
                    trackColor = Color(0xFF1E293B)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val downloadedMb = downloadState.downloadedBytes / (1024 * 1024)
                    val totalMb = downloadState.totalBytes / (1024 * 1024)
                    Text(
                        text = "${(downloadState.progress * 100).toInt()}% • $downloadedMb/$totalMb MB",
                        color = TextSecondary,
                        fontSize = 11.sp
                    )
                    Text(
                        text = String.format(Locale.US, "%.1f MB/s", downloadState.speedMbPerSec),
                        color = SecondaryCyan,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Error message if download failed
        if (downloadState.errorMessage != null) {
            Text(
                text = downloadState.errorMessage,
                color = Color(0xFFF43F5E),
                fontSize = 11.sp,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Action Buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (downloadState.isDownloading) {
                OutlinedButton(
                    onClick = onCancel,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFF43F5E))
                ) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "Cancel", fontSize = 12.sp)
                }
            } else if (isDownloaded) {
                if (!isActive) {
                    Button(
                        onClick = onSelect,
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryIndigo)
                    ) {
                        Text(text = "Activate Model", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                if (!modelInfo.isPreinstalled) {
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete model file",
                            tint = TextTertiary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            } else {
                Button(
                    onClick = onDownload,
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryIndigo)
                ) {
                    Icon(
                        imageVector = Icons.Default.Download,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Download (${modelInfo.sizeFormatted})",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun SpecChip(label: String, value: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(Color(0xFF141A26))
            .border(1.dp, CardBorder, RoundedCornerShape(6.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Column {
            Text(text = label, color = TextTertiary, fontSize = 9.sp)
            Text(text = value, color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun CustomModelImportCard(onImportClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF141A26))
            .border(1.dp, CardBorder, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Import Custom .GGUF File",
                    color = TextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Load any quantized GGUF or BIN model from your device storage.",
                    color = TextSecondary,
                    fontSize = 12.sp
                )
            }

            Button(
                onClick = onImportClick,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF23324C))
            ) {
                Icon(imageVector = Icons.Default.FolderOpen, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = "Browse", fontSize = 12.sp)
            }
        }
    }
}
