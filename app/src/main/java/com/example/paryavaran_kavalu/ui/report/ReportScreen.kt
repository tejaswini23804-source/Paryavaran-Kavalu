package com.example.paryavaran_kavalu.ui.report

import android.Manifest
import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.paryavaran_kavalu.viewmodel.ReportUiState
import com.example.paryavaran_kavalu.viewmodel.ReportViewModel
import com.example.paryavaran_kavalu.ui.components.GlassmorphicSurface
import com.example.paryavaran_kavalu.ui.theme.ForestGradientEnd
import com.example.paryavaran_kavalu.ui.theme.ForestGradientStart
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberMultiplePermissionsState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
fun ReportScreen(
    reportViewModel: ReportViewModel,
    onReportSubmitted: () -> Unit,
    onBack: (() -> Unit)? = null
) {
    val state by reportViewModel.formState.collectAsState()
    val uiState by reportViewModel.uiState.collectAsState()
    val context = LocalContext.current
    var cameraUri by remember { mutableStateOf<Uri?>(null) }

    val galleryPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Manifest.permission.READ_MEDIA_IMAGES
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }

    val permissionsState = rememberMultiplePermissionsState(
        permissions = listOf(Manifest.permission.CAMERA, Manifest.permission.ACCESS_FINE_LOCATION, galleryPermission)
    )

    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success && cameraUri != null) {
            reportViewModel.updateImage(cameraUri!!)
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let { reportViewModel.updateImage(it) }
    }

    fun createImageUri(context: Context): Uri? {
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, "paryavaran_report_${System.currentTimeMillis()}.jpg")
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/ParyavaranKavalu")
            }
        }
        return context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
    }

    LaunchedEffect(uiState) {
        if (uiState is ReportUiState.Success) {
            onReportSubmitted()
        }
    }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(ForestGradientStart, ForestGradientEnd)))
        ) {
            Column(modifier = Modifier.fillMaxSize().padding(20.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                
                Spacer(modifier = Modifier.height(24.dp))
                Text(text = "Report Waste Blackspot", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = Color.White)
                Text(text = "Help us clean up the environment by reporting illegal dumping sites.", style = MaterialTheme.typography.bodyMedium, color = Color(0xCCFFFFFF))
                Spacer(modifier = Modifier.height(12.dp))

                GlassmorphicSurface(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        if (state.imageUri != null) {
                            AsyncImage(
                                model = state.imageUri,
                                contentDescription = "Selected image",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(240.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .border(1.dp, Color(0x4DFFFFFF), RoundedCornerShape(16.dp))
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(240.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color(0x1AFFFFFF))
                                    .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(16.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Default.Image, contentDescription = null, tint = Color.White, modifier = Modifier.size(48.dp))
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(text = "Choose a photo", color = Color.White)
                                }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Button(
                                onClick = {
                                    if (!permissionsState.allPermissionsGranted) {
                                        permissionsState.launchMultiplePermissionRequest()
                                    } else {
                                        cameraUri = createImageUri(context)
                                        cameraLauncher.launch(cameraUri!!)
                                    }
                                },
                                modifier = Modifier.weight(1f).height(48.dp),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Camera", fontSize = 14.sp)
                            }
                            Button(
                                onClick = {
                                    if (!permissionsState.allPermissionsGranted) {
                                        permissionsState.launchMultiplePermissionRequest()
                                    } else {
                                        galleryLauncher.launch("image/*")
                                    }
                                },
                                modifier = Modifier.weight(1f).height(48.dp),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Gallery", fontSize = 14.sp)
                            }
                        }
                        
                        OutlinedTextField(
                            value = state.description,
                            onValueChange = reportViewModel::updateDescription,
                            label = { Text("Description", color = Color(0xDDFFFFFF)) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = Color(0xFF9FF8BC),
                                unfocusedBorderColor = Color(0x4DFFFFFF),
                                cursorColor = Color(0xFF9FF8BC)
                            ),
                            shape = RoundedCornerShape(12.dp)
                        )
                        OutlinedTextField(
                            value = state.wasteType,
                            onValueChange = reportViewModel::updateWasteType,
                            label = { Text("Waste Type (e.g. Plastic, Organic)", color = Color(0xDDFFFFFF)) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = Color(0xFF9FF8BC),
                                unfocusedBorderColor = Color(0x4DFFFFFF),
                                cursorColor = Color(0xFF9FF8BC)
                            ),
                            shape = RoundedCornerShape(12.dp)
                        )
                        
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0x1AFFFFFF), RoundedCornerShape(12.dp))
                                .padding(12.dp)
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween, 
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.LocationOn, contentDescription = null, tint = Color(0xFF9FF8BC))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(text = "Lat: ${state.latitude ?: "Unknown"}", style = MaterialTheme.typography.bodySmall, color = Color.White)
                                        Text(text = "Lng: ${state.longitude ?: "Unknown"}", style = MaterialTheme.typography.bodySmall, color = Color.White)
                                    }
                                }
                                TextButton(onClick = { reportViewModel.captureCurrentLocation(context) }) {
                                    Text("Get Location", color = Color(0xFF9FF8BC), fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        Button(
                            onClick = { reportViewModel.submitReport(context) }, 
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text("Submit Report", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                        
                        when (uiState) {
                            is ReportUiState.Loading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally), color = Color(0xFF9FF8BC))
                            is ReportUiState.Error -> Text((uiState as ReportUiState.Error).message, color = Color(0xFFFFB4AB))
                            is ReportUiState.Success -> Text((uiState as ReportUiState.Success).message, color = Color(0xFF9FF8BC), fontWeight = FontWeight.Bold)
                            else -> Unit
                        }
                    }
                }
                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }
