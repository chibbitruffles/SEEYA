package com.seeya.visualcompanion.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Cameraswitch
import androidx.compose.material.icons.outlined.CenterFocusStrong
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.FlashOff
import androidx.compose.material.icons.outlined.FlashOn
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.seeya.visualcompanion.data.ImageProcessor
import com.seeya.visualcompanion.data.PreparedPhoto
import com.seeya.visualcompanion.model.AssistMode
import com.seeya.visualcompanion.model.TargetLanguage
import com.seeya.visualcompanion.ui.components.iconVector
import com.seeya.visualcompanion.ui.theme.SeeyaColors
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun CameraScreen(
    activeMode: AssistMode,
    language: TargetLanguage,
    analyzing: Boolean,
    error: String?,
    onChangeMode: (AssistMode) -> Unit,
    onChangeLanguage: (TargetLanguage) -> Unit,
    onClearError: () -> Unit,
    onPhotoReady: (PreparedPhoto, AssistMode, String) -> Unit,
    onClose: () -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasCameraPermission = granted
    }

    var useFrontCamera by remember { mutableStateOf(false) }
    var flashOn by remember { mutableStateOf(false) }
    var findQuery by remember { mutableStateOf("") }
    var capturing by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }

    val imageCapture = remember {
        ImageCapture.Builder()
            .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
            .build()
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                capturing = true
                localError = null
                onClearError()
                runCatching { ImageProcessor.processUri(context, uri) }
                    .onSuccess { prepared ->
                        onPhotoReady(prepared, activeMode, if (activeMode == AssistMode.FIND) findQuery.trim() else "")
                    }
                    .onFailure { err ->
                        localError = err.message ?: "Could not load the selected photo."
                    }
                capturing = false
            }
        }
    }

    LaunchedEffect(flashOn) {
        imageCapture.flashMode =
            if (flashOn) ImageCapture.FLASH_MODE_ON else ImageCapture.FLASH_MODE_OFF
    }

    val busy = capturing || analyzing
    val bannerError = error ?: localError

    if (!hasCameraPermission) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(SeeyaColors.Obsidian)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(SeeyaColors.ObsidianElevated)
                    .border(1.dp, SeeyaColors.BorderDark, RoundedCornerShape(28.dp))
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF222E1A)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CameraAlt,
                        contentDescription = null,
                        tint = SeeyaColors.LuminousLime,
                        modifier = Modifier.size(38.dp),
                    )
                }

                Text(
                    text = "Camera access needed",
                    color = Color.White,
                    style = MaterialTheme.typography.titleLarge,
                )
                Text(
                    text = "SEEYA uses your camera to describe surroundings, read small print, and explain objects. You can also pick any photo from your gallery.",
                    color = SeeyaColors.MutedDark,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                )

                Button(
                    onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SeeyaColors.LuminousLime,
                        contentColor = SeeyaColors.JetBlack,
                    ),
                ) {
                    Text("Allow Camera", fontWeight = FontWeight.ExtraBold)
                }

                Button(
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF242F21),
                        contentColor = Color.White,
                    ),
                ) {
                    Icon(Icons.Outlined.PhotoLibrary, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Pick Photo from Gallery", fontWeight = FontWeight.Bold)
                }

                TextButton(onClick = onClose, modifier = Modifier.height(48.dp)) {
                    Text("Go Back", color = SeeyaColors.MutedDark)
                }
            }
        }
        return
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
    ) {
        // Live CameraX Viewfinder
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                PreviewView(ctx).apply {
                    implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                    scaleType = PreviewView.ScaleType.FILL_CENTER
                }
            },
            update = { previewView ->
                val providerFuture = ProcessCameraProvider.getInstance(context)
                providerFuture.addListener(
                    {
                        val provider = providerFuture.get()
                        val preview = Preview.Builder().build().also {
                            it.surfaceProvider = previewView.surfaceProvider
                        }
                        val selector = if (useFrontCamera) {
                            CameraSelector.DEFAULT_FRONT_CAMERA
                        } else {
                            CameraSelector.DEFAULT_BACK_CAMERA
                        }
                        runCatching {
                            provider.unbindAll()
                            provider.bindToLifecycle(lifecycleOwner, selector, preview, imageCapture)
                        }.onFailure { err ->
                            localError = "Camera unavailable: ${err.message ?: "check emulator camera settings."}"
                        }
                    },
                    ContextCompat.getMainExecutor(context),
                )
            },
        )

        // Overlay Chrome
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding(),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Top Controls Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onClose,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color(0xB80D110C))
                        .border(1.dp, Color.White.copy(alpha = 0.18f), CircleShape),
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Close camera", tint = Color.White)
                }

                Row(
                    modifier = Modifier
                        .height(44.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(Color(0xC40D110C))
                        .border(1.dp, SeeyaColors.LuminousLime.copy(alpha = 0.55f), RoundedCornerShape(22.dp))
                        .clickable {
                            val list = TargetLanguage.entries
                            val next = list[(list.indexOf(language) + 1) % list.size]
                            onChangeLanguage(next)
                        }
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Language,
                        contentDescription = null,
                        tint = SeeyaColors.LuminousLime,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = language.displayName,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp,
                    )
                }

                IconButton(
                    onClick = { flashOn = !flashOn },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(if (flashOn) SeeyaColors.LuminousLime else Color(0xB80D110C))
                        .border(1.dp, Color.White.copy(alpha = 0.18f), CircleShape),
                ) {
                    Icon(
                        imageVector = if (flashOn) Icons.Outlined.FlashOn else Icons.Outlined.FlashOff,
                        contentDescription = "Toggle flash",
                        tint = if (flashOn) SeeyaColors.JetBlack else Color.White,
                    )
                }
            }

            if (bannerError != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xEB7F1D1D))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Outlined.ErrorOutline, contentDescription = null, tint = Color(0xFFFCA5A5))
                    Text(
                        text = bannerError,
                        color = Color(0xFFFEE2E2),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(
                        onClick = { localError = null; onClearError() },
                        modifier = Modifier.size(36.dp),
                    ) {
                        Icon(Icons.Outlined.Close, contentDescription = "Dismiss", tint = Color.White)
                    }
                }
            }

            // Center Corner Scanner Brackets
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier.size(260.dp),
                    contentAlignment = Alignment.BottomCenter,
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val stroke = 4.dp.toPx()
                        val corner = 34.dp.toPx()
                        val w = size.width
                        val h = size.height
                        val color = SeeyaColors.LuminousLime
                        // Top-left
                        drawLine(color, Offset(0f, corner), Offset(0f, 0f), stroke, StrokeCap.Round)
                        drawLine(color, Offset(0f, 0f), Offset(corner, 0f), stroke, StrokeCap.Round)
                        // Top-right
                        drawLine(color, Offset(w - corner, 0f), Offset(w, 0f), stroke, StrokeCap.Round)
                        drawLine(color, Offset(w, 0f), Offset(w, corner), stroke, StrokeCap.Round)
                        // Bottom-left
                        drawLine(color, Offset(0f, h - corner), Offset(0f, h), stroke, StrokeCap.Round)
                        drawLine(color, Offset(0f, h), Offset(corner, h), stroke, StrokeCap.Round)
                        // Bottom-right
                        drawLine(color, Offset(w - corner, h), Offset(w, h), stroke, StrokeCap.Round)
                        drawLine(color, Offset(w, h - corner), Offset(w, h), stroke, StrokeCap.Round)
                    }

                    if (busy) {
                        Row(
                            modifier = Modifier
                                .padding(bottom = 18.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xE00D110C))
                                .border(1.dp, SeeyaColors.LuminousLime, RoundedCornerShape(16.dp))
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            CircularProgressIndicator(
                                color = SeeyaColors.LuminousLime,
                                strokeWidth = 2.5.dp,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = if (capturing) "Preparing photo..." else "SEEYA is analyzing...",
                                color = SeeyaColors.LuminousLime,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp,
                            )
                        }
                    } else {
                        Text(
                            text = activeMode.label,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            modifier = Modifier
                                .padding(bottom = 18.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xA60D110C))
                                .padding(horizontal = 14.dp, vertical = 6.dp),
                        )
                    }
                }
            }

            // Bottom Control Deck
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                    .background(Color(0xE00D110C))
                    .padding(top = 14.dp, bottom = 18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                if (activeMode == AssistMode.FIND) {
                    OutlinedTextField(
                        value = findQuery,
                        onValueChange = { findQuery = it },
                        placeholder = { Text("What are you looking for? e.g. keys, red mug", color = SeeyaColors.MutedDark) },
                        leadingIcon = {
                            Icon(Icons.Outlined.Search, contentDescription = null, tint = SeeyaColors.LuminousLime)
                        },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = SeeyaColors.LuminousLime,
                            unfocusedBorderColor = SeeyaColors.BorderDark,
                            focusedContainerColor = Color(0xFF192217),
                            unfocusedContainerColor = Color(0xFF192217),
                        ),
                    )
                }

                // 6 Mode Chips
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 18.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(AssistMode.entries) { mode ->
                        val selected = mode == activeMode
                        Row(
                            modifier = Modifier
                                .height(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (selected) mode.accent else Color.White.copy(alpha = 0.10f))
                                .border(
                                    1.dp,
                                    if (selected) mode.accent else Color.White.copy(alpha = 0.16f),
                                    RoundedCornerShape(14.dp),
                                )
                                .clickable { onChangeMode(mode) }
                                .padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = mode.iconVector(),
                                contentDescription = null,
                                tint = if (selected) SeeyaColors.JetBlack else Color.White,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = mode.shortLabel,
                                color = if (selected) SeeyaColors.JetBlack else Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp,
                            )
                        }
                    }
                }

                // Gallery + Shutter + Flip Camera Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        enabled = !busy,
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.14f)),
                    ) {
                        Icon(Icons.Outlined.PhotoLibrary, contentDescription = "Pick photo from gallery", tint = Color.White)
                    }

                    // Luminous Lime Shutter Button
                    Box(
                        modifier = Modifier
                            .size(78.dp)
                            .clip(CircleShape)
                            .border(4.dp, SeeyaColors.LuminousLime, CircleShape)
                            .padding(5.dp)
                            .clip(CircleShape)
                            .background(SeeyaColors.LuminousLime.copy(alpha = if (busy) 0.55f else 1f))
                            .clickable(enabled = !busy) {
                                capturing = true
                                localError = null
                                onClearError()
                                val tempFile = File(context.cacheDir, "raw_capture_${System.currentTimeMillis()}.jpg")
                                val outputOptions = ImageCapture.OutputFileOptions.Builder(tempFile).build()
                                imageCapture.takePicture(
                                    outputOptions,
                                    ContextCompat.getMainExecutor(context),
                                    object : ImageCapture.OnImageSavedCallback {
                                        override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                                            scope.launch {
                                                runCatching { ImageProcessor.processFile(context, tempFile) }
                                                    .onSuccess { prepared ->
                                                        tempFile.delete()
                                                        onPhotoReady(
                                                            prepared,
                                                            activeMode,
                                                            if (activeMode == AssistMode.FIND) findQuery.trim() else "",
                                                        )
                                                    }
                                                    .onFailure { err ->
                                                        tempFile.delete()
                                                        localError = err.message ?: "Failed to process captured photo."
                                                    }
                                                capturing = false
                                            }
                                        }

                                        override fun onError(exception: ImageCaptureException) {
                                            tempFile.delete()
                                            capturing = false
                                            localError = "Capture failed: ${exception.message ?: "try picking a photo from Gallery."}"
                                        }
                                    }
                                )
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        if (busy) {
                            CircularProgressIndicator(
                                color = SeeyaColors.JetBlack,
                                strokeWidth = 3.dp,
                                modifier = Modifier.size(26.dp),
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Outlined.CenterFocusStrong,
                                contentDescription = "Capture photo",
                                tint = SeeyaColors.JetBlack,
                                modifier = Modifier.size(30.dp),
                            )
                        }
                    }

                    IconButton(
                        enabled = !busy,
                        onClick = { useFrontCamera = !useFrontCamera },
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.14f)),
                    ) {
                        Icon(Icons.Outlined.Cameraswitch, contentDescription = "Switch camera", tint = Color.White)
                    }
                }
            }
        }
    }
}
