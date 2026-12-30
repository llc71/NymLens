package com.nymlens.app.ui

import android.Manifest
import android.annotation.SuppressLint
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.view.MotionEvent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.FocusMeteringAction
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.core.TorchState
import androidx.camera.core.resolutionselector.AspectRatioStrategy
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.FlashOff
import androidx.compose.material.icons.outlined.FlashOn
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.nymlens.app.ml.Images
import com.nymlens.app.ml.Modules
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import kotlin.math.roundToInt

@Composable
fun CameraScreen(state: AppState) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var granted by remember { mutableStateOf(ContextCompat.checkSelfPermission(ctx, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) }
    var asked by remember { mutableStateOf(false) }
    val permLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted = it; asked = true }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }

    fun openUri(uri: Uri?) {
        if (uri == null) return
        scope.launch {
            busy = true
            val result = withContext(Dispatchers.IO) { runCatching { Images.load(ctx, uri) } }
            busy = false
            result.onSuccess { state.open(it) }
                .onFailure { message = Modules.message(it, "That photo couldn't be opened. Try another one.") }
        }
    }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { openUri(it) }
    val getContent = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { openUri(it) }
    fun pickPhoto() {
        try { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }
        catch (_: ActivityNotFoundException) {
            try { getContent.launch("image/*") } catch (_: ActivityNotFoundException) { message = "No gallery app was found on this phone." }
        }
    }
    LaunchedEffect(Unit) { if (!granted && !asked) permLauncher.launch(Manifest.permission.CAMERA) }
    LaunchedEffect(message) { if (message != null) { delay(4500); message = null } }

    var capture by remember { mutableStateOf<ImageCapture?>(null) }
    var camera by remember { mutableStateOf<Camera?>(null) }
    var torch by remember { mutableStateOf(false) }
    // Keep the flash icon in step with the camera (it turns off when the camera closes).
    DisposableEffect(camera) {
        val cam = camera
        val observer = androidx.lifecycle.Observer<Int> { torch = it == TorchState.ON }
        cam?.cameraInfo?.torchState?.observeForever(observer)
        onDispose { cam?.cameraInfo?.torchState?.removeObserver(observer) }
    }

    Box(Modifier.fillMaxSize().background(Color.Black)) {
        if (granted) {
            CameraPreview(onReady = { c, cam -> capture = c; camera = cam })
        } else {
            Column(Modifier.align(Alignment.Center).padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.size(64.dp).clip(CircleShape).background(NymColors.Surface2), contentAlignment = Alignment.Center) {
                    Icon(Icons.Outlined.CameraAlt, null, tint = NymColors.Mint, modifier = Modifier.size(30.dp))
                }
                Spacer(Modifier.height(Gap.l))
                Text("Allow camera access", style = MaterialTheme.typography.titleLarge, color = NymColors.Text)
                Spacer(Modifier.height(Gap.s))
                Text("NymLens uses the camera only while this screen is open. You can also pick a photo from your gallery.",
                    style = MaterialTheme.typography.bodyMedium, color = NymColors.Muted, textAlign = TextAlign.Center)
                Spacer(Modifier.height(Gap.l))
                Button(onClick = { permLauncher.launch(Manifest.permission.CAMERA) }) { Text("Allow camera") }
                Spacer(Modifier.height(Gap.s))
                OutlinedButton(onClick = { pickPhoto() }) { Text("Choose a photo") }
            }
        }

        // Top bar over a soft gradient so icons stay readable on bright scenes.
        Box(Modifier.fillMaxWidth().background(Brush.verticalGradient(listOf(Color(0x99000000), Color.Transparent)))) {
            Row(Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = Gap.s, vertical = Gap.xs), verticalAlignment = Alignment.CenterVertically) {
                Text("NymLens", color = Color.White, style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(start = Gap.s).weight(1f))
                if (granted && camera?.cameraInfo?.hasFlashUnit() == true) {
                    IconButton(onClick = { camera?.cameraControl?.enableTorch(!torch) }) {
                        Icon(if (torch) Icons.Outlined.FlashOn else Icons.Outlined.FlashOff, if (torch) "Turn flash off" else "Turn flash on",
                            tint = if (torch) NymColors.Warn else Color.White)
                    }
                }
                IconButton(onClick = { state.go(Screen.Settings) }) { Icon(Icons.Outlined.Settings, "Settings", tint = Color.White) }
            }
        }

        // Bottom controls (fixed height: the message floats above them and never pushes them).
        Column(Modifier.align(Alignment.BottomCenter).fillMaxWidth()
            .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xE60B0F14), Color(0xF20B0F14))))
            .navigationBarsPadding().padding(top = Gap.xl, bottom = Gap.l)) {
            Box(Modifier.fillMaxWidth().height(64.dp)) {
                val shown by animateFloatAsState(if (message != null) 1f else 0f, tween(200), label = "message")
                var lastMessage by remember { mutableStateOf("") }
                LaunchedEffect(message) { message?.let { lastMessage = it } }
                if (shown > 0f) Row(Modifier.align(Alignment.BottomCenter).fillMaxWidth().alpha(shown).padding(horizontal = Gap.l, vertical = Gap.xs)
                    .clip(MaterialTheme.shapes.medium).background(NymColors.Surface2).padding(Gap.m), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.ErrorOutline, null, tint = NymColors.Danger, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(Gap.s))
                    Text(lastMessage, style = MaterialTheme.typography.bodyMedium, color = NymColors.Text, maxLines = 2)
                }
            }
            Spacer(Modifier.height(Gap.m))
            Row(Modifier.fillMaxWidth().padding(horizontal = 32.dp), verticalAlignment = Alignment.CenterVertically) {
                FilledTonalIconButton(onClick = { pickPhoto() }, modifier = Modifier.size(52.dp),
                    colors = IconButtonDefaults.filledTonalIconButtonColors(containerColor = NymColors.Surface3, contentColor = NymColors.Text)) {
                    Icon(Icons.Outlined.PhotoLibrary, "Choose a photo")
                }
                Spacer(Modifier.weight(1f))
                Shutter(enabled = granted && !busy && capture != null, busy = busy) {
                    val cap = capture ?: return@Shutter
                    busy = true
                    takePhoto(cap, ctx, onDone = { bmp -> busy = false; state.open(bmp) }, onError = { busy = false; message = it })
                }
                Spacer(Modifier.weight(1f))
                Spacer(Modifier.width(52.dp))
            }
            Text("Point at text and tap the button. Tap the screen to focus.", color = NymColors.Muted, style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.fillMaxWidth().padding(top = Gap.m, start = Gap.l, end = Gap.l), textAlign = TextAlign.Center, maxLines = 2)
        }
    }
}

@Composable
private fun Shutter(enabled: Boolean, busy: Boolean, onClick: () -> Unit) {
    val s by animateFloatAsState(if (busy) 0.9f else 1f, tween(120), label = "shutter")
    Box(Modifier.size(76.dp).scale(s).border(BorderStroke(4.dp, Color.White), CircleShape).padding(7.dp).clip(CircleShape)
        .background(if (enabled || busy) Color.White else NymColors.Faint)
        .clickable(enabled = enabled, onClickLabel = "Read text") { onClick() }, contentAlignment = Alignment.Center) {
        if (busy) CircularProgressIndicator(Modifier.size(28.dp), color = NymColors.Bg, strokeWidth = 3.dp)
    }
}

@SuppressLint("ClickableViewAccessibility")
@Composable
private fun CameraPreview(onReady: (ImageCapture, Camera) -> Unit) {
    val ctx = LocalContext.current
    val owner = LocalLifecycleOwner.current
    val density = LocalDensity.current
    val previewView = remember {
        PreviewView(ctx).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
            implementationMode = PreviewView.ImplementationMode.PERFORMANCE
        }
    }
    var cam by remember { mutableStateOf<Camera?>(null) }
    var focusAt by remember { mutableStateOf<Pair<Float, Float>?>(null) }
    var focusTick by remember { mutableIntStateOf(0) }

    DisposableEffect(owner) {
        val future = ProcessCameraProvider.getInstance(ctx)
        var provider: ProcessCameraProvider? = null
        future.addListener({
            val p = runCatching { future.get() }.getOrNull() ?: return@addListener
            provider = p
            val selector = ResolutionSelector.Builder().setAspectRatioStrategy(AspectRatioStrategy.RATIO_4_3_FALLBACK_AUTO_STRATEGY)
                .setResolutionStrategy(ResolutionStrategy.HIGHEST_AVAILABLE_STRATEGY).build()
            val preview = Preview.Builder().setResolutionSelector(selector).build().also { it.surfaceProvider = previewView.surfaceProvider }
            // Full-quality still for sharp small print.
            val cap = ImageCapture.Builder().setCaptureMode(ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY)
                .setResolutionSelector(selector).setJpegQuality(95).build()
            val c = runCatching { p.unbindAll(); p.bindToLifecycle(owner, CameraSelector.DEFAULT_BACK_CAMERA, preview, cap) }.getOrNull()
            if (c != null) { cam = c; onReady(cap, c) }
        }, ContextCompat.getMainExecutor(ctx))
        onDispose { provider?.unbindAll() }
    }

    // Tap to focus and meter; returns to continuous autofocus after 4 s.
    DisposableEffect(previewView, cam) {
        val c = cam
        previewView.setOnTouchListener { _, e ->
            if (e.action == MotionEvent.ACTION_UP && c != null) {
                val point = previewView.meteringPointFactory.createPoint(e.x, e.y)
                c.cameraControl.startFocusAndMetering(
                    FocusMeteringAction.Builder(point, FocusMeteringAction.FLAG_AF or FocusMeteringAction.FLAG_AE)
                        .setAutoCancelDuration(4, TimeUnit.SECONDS).build())
                focusAt = e.x to e.y; focusTick++
            }
            true
        }
        onDispose { previewView.setOnTouchListener(null) }
    }

    Box(Modifier.fillMaxSize()) {
        AndroidView(factory = { previewView }, modifier = Modifier.fillMaxSize())
        focusAt?.let { (x, y) ->
            var visible by remember(focusTick) { mutableStateOf(true) }
            LaunchedEffect(focusTick) { delay(900); visible = false }
            val a by animateFloatAsState(if (visible) 1f else 0f, tween(250), label = "focusAlpha")
            val half = with(density) { 32.dp.toPx() }
            Box(Modifier.offset { IntOffset((x - half).roundToInt(), (y - half).roundToInt()) }.size(64.dp).alpha(a)
                .border(BorderStroke(2.dp, Color.White), CircleShape))
        }
    }
}

private val captureExec = Executors.newSingleThreadExecutor()

/** Captures a full-resolution JPEG to a private cache file, decodes it (EXIF applied, ≤3072 px), then deletes the file. */
private fun takePhoto(cap: ImageCapture, ctx: Context, onDone: (android.graphics.Bitmap) -> Unit, onError: (String) -> Unit) {
    val file = File(ctx.cacheDir, "capture.jpg")
    val main = ContextCompat.getMainExecutor(ctx)
    cap.takePicture(ImageCapture.OutputFileOptions.Builder(file).build(), captureExec, object : ImageCapture.OnImageSavedCallback {
        override fun onImageSaved(output: ImageCapture.OutputFileResults) {
            val bmp = runCatching { Images.load(file) }.getOrNull()
            file.delete()
            main.execute { if (bmp != null) onDone(bmp) else onError("The photo couldn't be processed. Please try again.") }
        }
        override fun onError(exception: ImageCaptureException) {
            file.delete()
            main.execute { onError("The camera couldn't take a photo. Please try again.") }
        }
    })
}
