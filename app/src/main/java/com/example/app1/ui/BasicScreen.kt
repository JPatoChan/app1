package com.example.app1.ui

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.example.app1.ui.theme.App1Theme
import com.example.app1.ui.theme.EggshellYellow
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BasicScreen() {
    val context = LocalContext.current
    var showSmiley by remember { mutableStateOf(false) }
    var switchChecked by remember { mutableStateOf(false) }
    var sliderPosition by remember { mutableFloatStateOf(0f) }
    var badgeOffset by remember { mutableStateOf(Offset.Zero) }

    var imageUri by remember { mutableStateOf<Uri?>(null) }
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture(),
        onResult = { success ->
            if (success) {
                imageUri?.let { uri ->
                    saveImageToGallery(context, uri)
                }
            }
        }
    )

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted ->
            if (isGranted) {
                val uri = createImageUri(context)
                imageUri = uri
                cameraLauncher.launch(uri)
            } else {
                Toast.makeText(context, "Camera permission denied", Toast.LENGTH_SHORT).show()
            }
        }
    )

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = EggshellYellow,
                    titleContentColor = Color.Black,
                ),
                title = {
                    Text("🧀Pako Analytics")
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
                .fillMaxSize()
        ) {
            Text(
                text = "🧀",
                style = MaterialTheme.typography.headlineLarge
            )
            Spacer(modifier = Modifier.height(24.dp))
            Button(onClick = { showSmiley = !showSmiley }) {
                Text(if (showSmiley) "🧀" else "Click Me")
            }

            if (showSmiley) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "🧀,WTF",
                    style = MaterialTheme.typography.displayLarge
                )
            }


            Spacer(modifier = Modifier.height(24.dp))

            Button(onClick = {
                permissionLauncher.launch(android.Manifest.permission.CAMERA)
            }) {
                Text("Say 🧀")
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Sliding Toggle (Switch)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Enable Extra Cheese: ", style = MaterialTheme.typography.bodyLarge)
                Spacer(modifier = Modifier.weight(1f))
                Switch(
                    checked = switchChecked,
                    onCheckedChange = { switchChecked = it }
                )
            }

            if (switchChecked) {
                Text("🧀 Extra Cheese Enabled! 🧀", color = MaterialTheme.colorScheme.secondary)
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Continuous Slider
            Text(text = "Cheese Intensity: ${(sliderPosition * 100).toInt()}%")
            Slider(
                value = sliderPosition,
                onValueChange = { sliderPosition = it }
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Draggable Cheese Emoji
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = "Cheese: ",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = "🧀",
                    style = MaterialTheme.typography.displayLarge,
                    modifier = Modifier
                        .scale(1f + sliderPosition * 2f) // Scale based on intensity (1.0x to 3.0x)
                        .offset {
                            IntOffset(
                                badgeOffset.x.roundToInt(),
                                badgeOffset.y.roundToInt()
                            )
                        }
                        .pointerInput(Unit) {
                            detectDragGesturesAfterLongPress { change, dragAmount ->
                                change.consume()
                                badgeOffset += dragAmount
                            }
                        }
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun BasicScreenPreview() {
    App1Theme {
        BasicScreen()
    }
}

private fun createImageUri(context: Context): Uri {
    val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
    val storageDir = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES)
    val file = File.createTempFile("JPEG_${timeStamp}_", ".jpg", storageDir)
    return FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        file
    )
}

private fun saveImageToGallery(context: Context, uri: Uri) {
    try {
        val resolver = context.contentResolver
        val bitmap = BitmapFactory.decodeStream(resolver.openInputStream(uri))
        
        val contentValues = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, "Cheese_${System.currentTimeMillis()}.jpg")
            put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")
            put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_PICTURES)
        }

        val imageUri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
        imageUri?.let {
            resolver.openOutputStream(it)?.use { outputStream ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 100, outputStream)
            }
            Toast.makeText(context, "Saved to Photos! 🧀", Toast.LENGTH_LONG).show()
        }
    } catch (e: Exception) {
        Toast.makeText(context, "Failed to save: ${e.message}", Toast.LENGTH_LONG).show()
    }
}
