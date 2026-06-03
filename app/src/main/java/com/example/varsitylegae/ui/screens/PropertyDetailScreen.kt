package com.example.varsitylegae.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.example.varsitylegae.R
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.varsitylegae.ui.AppViewModelProvider
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberMarkerState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PropertyDetailScreen(
    onNavigateBack: () -> Unit,
    viewModel: PropertyDetailViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    
    val contentVisible = remember { mutableStateOf(false) }
    LaunchedEffect(uiState.property) {
        if (uiState.property != null) {
            contentVisible.value = true
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(uiState.property?.name ?: stringResource(R.string.details_title), fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier
                            .padding(8.dp)
                            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.7f), CircleShape)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back))
                    }
                },
                actions = {
                    uiState.property?.let { property ->
                        IconButton(
                            onClick = { viewModel.toggleSaveProperty() },
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.7f), CircleShape)
                        ) {
                            Icon(
                                imageVector = if (property.isSaved) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = if (property.isSaved) stringResource(R.string.cd_unsave) else stringResource(R.string.cd_save),
                                tint = if (property.isSaved) Color.Red else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    scrolledContainerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->
        uiState.property?.let { property ->
            // Nearby Institutions (Extension Feature)
            val schools = listOf(
                Triple("UB", -24.6617, 25.9220),
                Triple("Botho", -24.6738, 25.9364),
                Triple("BAC", -24.6464, 25.9366),
                Triple("BUAN", -24.5855, 25.9554),
                Triple("GIPS", -24.6293, 25.9142)
            )

            val distances = remember(property.latitude, property.longitude) {
                if (property.latitude != null && property.longitude != null) {
                    schools.map { (name, lat, lng) ->
                        val results = FloatArray(1)
                        android.location.Location.distanceBetween(
                            property.latitude, property.longitude,
                            lat, lng,
                            results
                        )
                        name to results[0] / 1000
                    }.sortedBy { it.second }
                } else {
                    emptyList<Pair<String, Float>>()
                }
            }

            AnimatedVisibility(
                visible = contentVisible.value,
                enter = slideInVertically(initialOffsetY = { it / 2 }) + fadeIn(animationSpec = tween(600)),
                modifier = Modifier.padding(innerPadding)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                    ) {
                        // Image Pager Section
                        Box(modifier = Modifier.height(350.dp)) {
                            if (property.imageUrls.isNotEmpty()) {
                                val pagerState = rememberPagerState(pageCount = { property.imageUrls.size })
                                HorizontalPager(
                                    state = pagerState,
                                    modifier = Modifier.fillMaxSize()
                                ) { page ->
                                    AsyncImage(
                                        model = property.imageUrls[page],
                                        contentDescription = null,
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                }
                                if (property.imageUrls.size > 1) {
                                    Row(
                                        modifier = Modifier
                                            .align(Alignment.BottomCenter)
                                            .padding(bottom = 24.dp)
                                            .background(Color.Black.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                                            .padding(horizontal = 8.dp, vertical = 4.dp),
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        repeat(property.imageUrls.size) { iteration ->
                                            val color = if (pagerState.currentPage == iteration) Color.White else Color.White.copy(alpha = 0.5f)
                                            Box(
                                                modifier = Modifier
                                                    .padding(2.dp)
                                                    .clip(CircleShape)
                                                    .background(color)
                                                    .size(6.dp)
                                            )
                                        }
                                    }
                                }
                            } else {
                                AsyncImage(
                                    model = property.imageUrl,
                                    contentDescription = null,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            }
                            
                            // Gradient Overlay for readability
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                Color.Black.copy(alpha = 0.4f),
                                                Color.Transparent,
                                                Color.Transparent,
                                                Color.Black.copy(alpha = 0.6f)
                                            )
                                        )
                                    )
                            )
                            
                            // Property Type Badge with Brand Icon
                            Surface(
                                color = MaterialTheme.colorScheme.primary,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(16.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.HomeWork,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = property.propertyType,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            if (distances.isNotEmpty()) {
                                Surface(
                                    color = MaterialTheme.colorScheme.secondary,
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(16.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            Icons.Default.Directions,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "${String.format(Locale.getDefault(), "%.1fkm", distances[0].second)} to ${distances[0].first}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }

                        Column(
                            modifier = Modifier
                                .padding(20.dp)
                                .fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = property.name,
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Outlined.LocationOn, 
                                            contentDescription = stringResource(R.string.cd_location_icon), 
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = property.address,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                
                                Text(
                                    text = "BWP ${property.price}",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val availableText = if (property.availableDate != null) {
                                    val date = Date(property.availableDate)
                                    val formatter = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                                    stringResource(R.string.available_from, formatter.format(date))
                                } else {
                                    stringResource(R.string.available_now)
                                }
                                
                                Column {
                                    Text(
                                        text = availableText,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.secondary,
                                        fontWeight = FontWeight.Medium
                                    )
                                    if (property.status == "Reserved") {
                                        Surface(
                                            color = MaterialTheme.colorScheme.errorContainer,
                                            shape = RoundedCornerShape(4.dp),
                                            modifier = Modifier.padding(top = 4.dp)
                                        ) {
                                            Text(
                                                text = "RESERVED",
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onErrorContainer,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = stringResource(R.string.price_per_month),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (property.depositAmount != null) {
                                        Text(
                                            text = "Deposit: BWP ${property.depositAmount}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(24.dp))
                            
                            // Features / Amenities placeholder
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                FeatureIcon(
                                    Icons.Default.Bed, 
                                    stringResource(R.string.feature_bedroom),
                                    enabled = property.hasBed
                                )
                                FeatureIcon(
                                    Icons.Default.Bathtub, 
                                    stringResource(R.string.feature_bathroom),
                                    enabled = property.hasBath
                                )
                                FeatureIcon(
                                    Icons.Default.Wifi, 
                                    stringResource(R.string.feature_wifi),
                                    enabled = property.hasWifi
                                )
                                FeatureIcon(
                                    Icons.Default.LocalParking, 
                                    stringResource(R.string.feature_parking),
                                    enabled = property.hasParking
                                )
                            }

                            Spacer(modifier = Modifier.height(24.dp))
                            
                            Text(
                                text = stringResource(R.string.about_property),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = property.description,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                lineHeight = 24.sp
                            )

                            if (distances.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(24.dp))
                                Text(
                                    text = "Nearby Institutions",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        distances.forEach { (school, dist) ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(school, fontWeight = FontWeight.Medium)
                                                Text(
                                                    String.format(Locale.getDefault(), "%.1f km", dist),
                                                    color = MaterialTheme.colorScheme.primary,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            if (property.latitude != null && property.longitude != null) {
                                Spacer(modifier = Modifier.height(32.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = stringResource(R.string.location_title),
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                    TextButton(onClick = {
                                        val gmmIntentUri = "geo:${property.latitude},${property.longitude}?q=${property.latitude},${property.longitude}(${property.name})".toUri()
                                        val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri)
                                        mapIntent.setPackage("com.google.android.apps.maps")
                                        context.startActivity(mapIntent)
                                    }) {
                                        Text(stringResource(R.string.open_in_maps))
                                    }
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                val propertyLocation = LatLng(property.latitude, property.longitude)
                                val cameraPositionState = rememberCameraPositionState {
                                    position = CameraPosition.fromLatLngZoom(propertyLocation, 15f)
                                }
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(220.dp)
                                        .shadow(4.dp, RoundedCornerShape(16.dp)),
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    GoogleMap(
                                        modifier = Modifier.fillMaxSize(),
                                        cameraPositionState = cameraPositionState
                                    ) {
                                        Marker(
                                            state = rememberMarkerState(position = propertyLocation),
                                            title = property.name,
                                            snippet = property.address
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(32.dp))
                            
                            // Host Info
                            Text(
                                text = stringResource(R.string.owner_info_title),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    shape = CircleShape,
                                    modifier = Modifier.size(50.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Default.Person, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
                                    }
                                }
                                Spacer(modifier = Modifier.width(16.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(stringResource(R.string.property_manager), fontWeight = FontWeight.Bold)
                                    Text(stringResource(R.string.available_inquiries), style = MaterialTheme.typography.bodySmall)
                                }
                                
                                if (!property.ownerPhone.isNullOrBlank()) {
                                    IconButton(
                                        onClick = {
                                            val intent = Intent(Intent.ACTION_DIAL).apply {
                                                data = "tel:${property.ownerPhone}".toUri()
                                            }
                                            context.startActivity(intent)
                                        },
                                        colors = IconButtonDefaults.iconButtonColors(containerColor = MaterialTheme.colorScheme.primary)
                                    ) {
                                        Icon(Icons.Default.Phone, contentDescription = stringResource(R.string.cd_call), tint = Color.White)
                                    }
                                }
                                
                                if (!property.ownerEmail.isNullOrBlank()) {
                                    Spacer(modifier = Modifier.width(8.dp))
                                    IconButton(
                                        onClick = {
                                            val intent = Intent(Intent.ACTION_SENDTO).apply {
                                                data = "mailto:${property.ownerEmail}".toUri()
                                                putExtra(Intent.EXTRA_SUBJECT, context.getString(R.string.email_subject_inquiry, property.name))
                                            }
                                            context.startActivity(intent)
                                        },
                                        colors = IconButtonDefaults.iconButtonColors(containerColor = MaterialTheme.colorScheme.secondary)
                                    ) {
                                        Icon(Icons.Default.Email, contentDescription = stringResource(R.string.cd_email), tint = Color.White)
                                    }
                                }
                            }
                            
                            Spacer(modifier = Modifier.height(100.dp)) // Padding for bottom button
                        }
                    }

                    // Floating Action Button for immediate contact
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        if (uiState.userRole == "Student") {
                            ReservationButton(
                                isReserving = uiState.isReserving,
                                onSuccess = uiState.reservationSuccess,
                                onReserve = { viewModel.makeReservation() },
                                onDismissSuccess = { viewModel.resetReservationState() },
                                depositAmount = property.depositAmount ?: (property.price * 0.5),
                                isAlreadyReserved = property.status == "Reserved",
                                receiptNumber = uiState.receiptNumber
                            )
                        } else {
                            Button(
                                onClick = {
                                    if (!property.ownerPhone.isNullOrBlank()) {
                                        val intent = Intent(Intent.ACTION_DIAL).apply {
                                            data = "tel:${property.ownerPhone}".toUri()
                                        }
                                        context.startActivity(intent)
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp)
                                    .shadow(8.dp, RoundedCornerShape(16.dp)),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Icon(Icons.Default.ElectricBolt, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    stringResource(R.string.instant_contact),
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ReservationButton(
    isReserving: Boolean,
    onSuccess: Boolean,
    onReserve: () -> Unit,
    onDismissSuccess: () -> Unit,
    depositAmount: Double,
    isAlreadyReserved: Boolean = false,
    receiptNumber: String? = null
) {
    var showConfirmDialog by remember { mutableStateOf(false) }

    if (onSuccess) {
        AlertDialog(
            onDismissRequest = onDismissSuccess,
            confirmButton = {
                TextButton(onClick = onDismissSuccess) {
                    Text("OK")
                }
            },
            title = { Text(stringResource(R.string.reservation_success)) },
            text = {
                if (receiptNumber != null) {
                    Text("Reference Number: $receiptNumber\nPlease save this for your records.")
                }
            },
            icon = { Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color.Green) }
        )
    }

    if (showConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showConfirmDialog = false },
            title = { Text(stringResource(R.string.confirm_reservation)) },
            text = {
                Column {
                    Text(stringResource(R.string.pay_deposit, depositAmount))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        stringResource(R.string.payment_secure_notice),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    showConfirmDialog = false
                    onReserve()
                }) {
                    Text(stringResource(R.string.pay_deposit, depositAmount))
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    Button(
        onClick = { if (!isReserving) showConfirmDialog = true },
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .shadow(8.dp, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        enabled = !isReserving && !isAlreadyReserved
    ) {
        if (isReserving) {
            CircularProgressIndicator(
                modifier = Modifier.size(24.dp),
                color = MaterialTheme.colorScheme.onPrimary,
                strokeWidth = 2.dp
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(stringResource(R.string.processing_payment))
        } else if (isAlreadyReserved) {
            Icon(Icons.Default.Lock, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                "Already Reserved",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium
            )
        } else {
            Icon(Icons.Default.BookmarkBorder, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                stringResource(R.string.reserve_now),
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}

@Composable
fun FeatureIcon(icon: ImageVector, label: String, enabled: Boolean = true) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(
            color = if (enabled) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.1f),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.size(48.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    icon, 
                    contentDescription = null, 
                    modifier = Modifier.size(24.dp), 
                    tint = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f)
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            label, 
            style = MaterialTheme.typography.labelSmall, 
            color = if (enabled) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
        )
    }
}
