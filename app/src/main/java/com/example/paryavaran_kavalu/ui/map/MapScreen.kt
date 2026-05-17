package com.example.paryavaran_kavalu.ui.map

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.paryavaran_kavalu.navigation.Screen
import com.example.paryavaran_kavalu.ui.common.BottomNavigationBar
import com.example.paryavaran_kavalu.viewmodel.MapViewModel
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.shape.CircleShape
import com.example.paryavaran_kavalu.ui.components.GlassmorphicSurface

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreen(
    mapViewModel: MapViewModel,
    onNavigate: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val reports by mapViewModel.reports.collectAsState()
    val selectedReport by mapViewModel.selectedReport.collectAsState()

    Configuration.getInstance().userAgentValue = context.packageName

    Scaffold(
        bottomBar = {
            BottomNavigationBar(currentRoute = Screen.Map.route) { route ->
                onNavigate(route)
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            AndroidView(factory = { ctx ->
                MapView(ctx).apply {
                    setTileSource(TileSourceFactory.MAPNIK)
                    setMultiTouchControls(true)
                    controller.setZoom(12.0)
                    controller.setCenter(GeoPoint(20.5937, 78.9629))
                }
            }, update = { mapView ->
                mapView.overlays.clear()
                reports.forEach { report ->
                    val marker = Marker(mapView).apply {
                        position = GeoPoint(report.latitude, report.longitude)
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                        title = report.wasteType
                        val iconDrawable = createMarkerDrawable(context, report.status)
                        iconDrawable?.let { icon = it }
                        setOnMarkerClickListener { _, _ ->
                            mapViewModel.selectReport(report)
                            true
                        }
                    }
                    mapView.overlays.add(marker)
                }
                mapView.invalidate()
            }, modifier = Modifier.fillMaxSize())
            
            // Floating Glassmorphic Header
            GlassmorphicSurface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .align(Alignment.TopCenter),
                backgroundColor = Color(0xCC093028),
                shape = RoundedCornerShape(24.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Cleanliness Map", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }

            selectedReport?.let { report ->
                Box(modifier = Modifier.fillMaxSize().background(Color(0x33000000))) {
                    GlassmorphicSurface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                            .align(Alignment.BottomCenter),
                        backgroundColor = Color(0xF2FFFFFF),
                        shape = RoundedCornerShape(32.dp)
                    ) {
                        Column(modifier = Modifier.padding(24.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(report.wasteType, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = Color(0xFF093028))
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(if (report.status == "Cleaned") "Status: Cleaned" else "Status: Pending", 
                                        style = MaterialTheme.typography.labelLarge, 
                                        fontWeight = FontWeight.Bold,
                                        color = if (report.status == "Cleaned") Color(0xFF2E7D32) else Color(0xFFC62828)
                                    )
                                }
                                IconButton(onClick = { mapViewModel.clearSelection() }, modifier = Modifier.background(Color(0xFFE3EFE4), CircleShape)) {
                                    Icon(Icons.Default.Close, contentDescription = "Close", tint = Color(0xFF093028))
                                }
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(report.description, style = MaterialTheme.typography.bodyLarge, color = Color(0xFF4A634E))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Location: ${report.latitude}, ${report.longitude}", style = MaterialTheme.typography.bodySmall, color = Color(0xFF707972))
                            Spacer(modifier = Modifier.height(24.dp))
                            
                            if (report.status != "Cleaned") {
                                Button(
                                    onClick = { mapViewModel.markReportCleaned() },
                                    modifier = Modifier.fillMaxWidth().height(56.dp),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = Color(0xFF0F522D))
                                ) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color.White)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Mark As Cleaned", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            } else {
                                Button(
                                    onClick = { },
                                    modifier = Modifier.fillMaxWidth().height(56.dp),
                                    shape = RoundedCornerShape(16.dp),
                                    enabled = false
                                ) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Already Cleaned", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun createMarkerDrawable(context: Context, status: String): Drawable {
    val sizePx = 48
    val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = if (status == "Cleaned")
            android.graphics.Color.parseColor("#4CAF50")
        else
            android.graphics.Color.parseColor("#D32F2F")
        style = Paint.Style.FILL
    }
    val radius = sizePx / 2f
    canvas.drawCircle(radius, radius, radius - 4, paint)
    val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE
        style = Paint.Style.STROKE
        strokeWidth = 4f
    }
    canvas.drawCircle(radius, radius, radius - 4, strokePaint)
    return BitmapDrawable(context.resources, bitmap)
}
