package com.example.varsitylegae.ui.screens

import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BrokenImage
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.varsitylegae.R
import com.example.varsitylegae.data.Property
import com.example.varsitylegae.navigation.Screen
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import kotlin.math.roundToInt

import com.example.varsitylegae.ui.components.VarsityLegaeLogo

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onNavigateToAddProperty: () -> Unit,
    onNavigateToMap: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onPropertyClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val properties by viewModel.properties.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val viewMode by viewModel.viewMode.collectAsStateWithLifecycle()
    val priceRange by viewModel.priceRange.collectAsStateWithLifecycle()
    var showFilterSheet by remember { mutableStateOf(false) }

    val typeFilters = listOf("All", "Bachelor Pad", "Single Room", "En-suite Room", "1 Bedroom Flat", "Cottage")

    val userRole by viewModel.userRole.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    VarsityLegaeLogo(modifier = Modifier.size(120.dp, 40.dp))
                },
                actions = {
                    IconButton(onClick = { showFilterSheet = true }) {
                        Icon(Icons.Default.FilterList, contentDescription = stringResource(R.string.cd_filter))
                    }
                    IconButton(onClick = { viewModel.toggleViewMode() }) {
                        val icon = if (viewMode == ViewMode.LIST) Icons.Default.Map else Icons.Default.List
                        val description = if (viewMode == ViewMode.LIST) stringResource(R.string.cd_view_map) else stringResource(R.string.cd_view_list)
                        Icon(icon, contentDescription = description)
                    }
                }
            )
        },
        floatingActionButton = {
            if (userRole == "Landlord") {
                FloatingActionButton(onClick = onNavigateToAddProperty) {
                    Icon(Icons.Default.Add, contentDescription = stringResource(R.string.cd_add_property))
                }
            }
        },
        bottomBar = {
            MainBottomNavigation(
                currentScreen = Screen.Home.route,
                onNavigate = { route ->
                    if (route == Screen.Profile.route) {
                        onNavigateToProfile()
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding)) {
            // Enhanced Search Bar
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                tonalElevation = 2.dp
            ) {
                TextField(
                    value = searchQuery,
                    onValueChange = { viewModel.onSearchQueryChange(it) },
                    placeholder = { Text(stringResource(R.string.search_placeholder)) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.onSearchQueryChange("") }) {
                                Icon(Icons.Default.Close, contentDescription = stringResource(R.string.cd_clear_search))
                            }
                        }
                    },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        disabledContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                    ),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            val selectedType by viewModel.selectedType.collectAsStateWithLifecycle()

            if (showFilterSheet) {
                ModalBottomSheet(
                    onDismissRequest = { showFilterSheet = false }
                ) {
                    Column(
                        modifier = Modifier
                            .padding(16.dp)
                            .padding(bottom = 32.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.filters_title),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        
                        Text(
                            text = stringResource(
                                R.string.price_range_label,
                                priceRange.start.roundToInt(),
                                priceRange.endInclusive.roundToInt()
                            ),
                            style = MaterialTheme.typography.titleMedium
                        )
                        RangeSlider(
                            value = priceRange,
                            onValueChange = { viewModel.onPriceRangeChange(it) },
                            valueRange = 0f..10000f,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(text = stringResource(R.string.property_type_label), style = MaterialTheme.typography.titleMedium)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            typeFilters.forEach { type ->
                                FilterChip(
                                    selected = (selectedType ?: "All") == type,
                                    onClick = { viewModel.onTypeChange(if (type == "All") null else type) },
                                    label = { Text(type) }
                                )
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(text = "Available Before", style = MaterialTheme.typography.titleMedium)
                        val selectedDate by viewModel.selectedDate.collectAsStateWithLifecycle()
                        var showDatePicker by remember { mutableStateOf(false) }
                        
                        OutlinedCard(
                            onClick = { showDatePicker = true },
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.DateRange, contentDescription = null)
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = if (selectedDate != null) {
                                        java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale.getDefault()).format(selectedDate)
                                    } else {
                                        "Any Date"
                                    }
                                )
                            }
                        }

                        if (showDatePicker) {
                            val datePickerState = rememberDatePickerState()
                            DatePickerDialog(
                                onDismissRequest = { showDatePicker = false },
                                confirmButton = {
                                    TextButton(onClick = {
                                        viewModel.onDateChange(datePickerState.selectedDateMillis)
                                        showDatePicker = false
                                    }) { Text("OK") }
                                },
                                dismissButton = {
                                    TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
                                }
                            ) {
                                DatePicker(state = datePickerState)
                            }
                        }
                        
                        Button(
                            onClick = { showFilterSheet = false },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 24.dp)
                        ) {
                            Text(stringResource(R.string.apply_filters))
                        }
                    }
                }
            }

            ScrollableTabRow(
                selectedTabIndex = typeFilters.indexOf(selectedType ?: "All"),
                edgePadding = 16.dp,
                containerColor = MaterialTheme.colorScheme.surface,
                divider = {},
                indicator = {}
            ) {
                typeFilters.forEach { type ->
                    val isSelected = (selectedType ?: "All") == type
                    FilterChip(
                        selected = isSelected,
                        onClick = { viewModel.onTypeChange(if (type == "All") null else type) },
                        label = { Text(type) },
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp)
                    )
                }
            }

            PullToRefreshBox(
                isRefreshing = isRefreshing,
                onRefresh = { viewModel.refresh() },
                modifier = Modifier.weight(1f)
            ) {
                AnimatedContent(
                    targetState = viewMode,
                    transitionSpec = {
                        fadeIn(animationSpec = tween(400)) togetherWith fadeOut(animationSpec = tween(400))
                    },
                    label = "ViewModeTransition"
                ) { targetViewMode ->
                    if (targetViewMode == ViewMode.LIST) {
                        if (properties.isEmpty()) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                val isFilterActive by viewModel.isFilterActive.collectAsStateWithLifecycle()
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = if (isFilterActive) stringResource(R.string.no_properties_match) else stringResource(R.string.no_properties_found),
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                    if (isFilterActive) {
                                        TextButton(onClick = {
                                            viewModel.onSearchQueryChange("")
                                            viewModel.onPriceRangeChange(0f..10000f)
                                            viewModel.onTypeChange(null)
                                        }) {
                                            Text(stringResource(R.string.clear_all_filters))
                                        }
                                    }
                                }
                            }
                        } else {
                            LazyColumn(
                                modifier = modifier.fillMaxSize(),
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                items(properties, key = { it.id }) { property ->
                                    PropertyCard(
                                        property = property,
                                        onSaveClick = { viewModel.toggleSaveProperty(property) },
                                        onClick = { onPropertyClick(property.id) },
                                        modifier = Modifier.animateItem()
                                    )
                                }
                            }
                        }
                    } else {
                        val mapCenter by viewModel.mapCenter.collectAsStateWithLifecycle()
                        val mapZoom by viewModel.mapZoom.collectAsStateWithLifecycle()

                        val cameraPositionState = rememberCameraPositionState {
                            position = CameraPosition.fromLatLngZoom(mapCenter, mapZoom)
                        }

                        // Sync camera state back to ViewModel when it moves
                        LaunchedEffect(cameraPositionState.isMoving) {
                            if (!cameraPositionState.isMoving) {
                                viewModel.updateMapCamera(
                                    cameraPositionState.position.target,
                                    cameraPositionState.position.zoom
                                )
                            }
                        }

                        GoogleMap(
                            modifier = Modifier.fillMaxSize(),
                            cameraPositionState = cameraPositionState
                        ) {
                            properties.forEach { property ->
                                if (property.latitude != null && property.longitude != null) {
                                    Marker(
                                        state = MarkerState(position = LatLng(property.latitude, property.longitude)),
                                        title = property.name,
                                        snippet = "BWP ${property.price}",
                                        onInfoWindowClick = {
                                            onPropertyClick(property.id)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MainBottomNavigation(
    currentScreen: String,
    onNavigate: (String) -> Unit
) {
    NavigationBar {
        NavigationBarItem(
            icon = { Icon(Icons.Default.Home, contentDescription = stringResource(R.string.cd_home_icon)) },
            label = { Text(stringResource(R.string.nav_home)) },
            selected = currentScreen == Screen.Home.route,
            onClick = { onNavigate(Screen.Home.route) }
        )
        NavigationBarItem(
            icon = { Icon(Icons.Default.Person, contentDescription = stringResource(R.string.cd_profile_icon)) },
            label = { Text(stringResource(R.string.nav_profile)) },
            selected = currentScreen == Screen.Profile.route,
            onClick = { onNavigate(Screen.Profile.route) }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PropertyCard(
    property: Property,
    onSaveClick: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessLow),
        label = "CardScale"
    )

    val favoriteScale by animateFloatAsState(
        targetValue = if (property.isSaved) 1.3f else 1.0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "FavoriteScale"
    )

    val typeColor = when {
        property.propertyType.contains("Room", ignoreCase = true) -> Color(0xFFE3F2FD)
        property.propertyType.contains("Flat", ignoreCase = true) -> Color(0xFFF1F8E9)
        property.propertyType.contains("Bachelor", ignoreCase = true) -> Color(0xFFFFF3E0)
        else -> Color(0xFFF3E5F5)
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(),
                onClick = onClick
            ),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column {
            Box(modifier = Modifier.height(220.dp)) {
                AsyncImage(
                    model = property.imageUrls.firstOrNull() ?: property.imageUrl,
                    contentDescription = stringResource(R.string.cd_property_image),
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                    error = rememberVectorPainter(Icons.Default.BrokenImage),
                    placeholder = rememberVectorPainter(Icons.Default.Image)
                )

                // Gradient Overlay for better text readability
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.4f)),
                                startY = 300f
                            )
                        )
                )
                
                // Property Type Badge
                Surface(
                    modifier = Modifier
                        .padding(16.dp)
                        .align(Alignment.TopStart),
                    color = typeColor,
                    shape = RoundedCornerShape(8.dp),
                ) {
                    Text(
                        text = property.propertyType,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.DarkGray
                    )
                }

                Surface(
                    onClick = onSaveClick,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(16.dp)
                        .size(40.dp),
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.9f),
                    tonalElevation = 4.dp
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (property.isSaved) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = if (property.isSaved) stringResource(R.string.cd_unsave) else stringResource(R.string.cd_save),
                            tint = if (property.isSaved) Color.Red else Color.Gray,
                            modifier = Modifier
                                .size(20.dp)
                                .scale(favoriteScale)
                        )
                    }
                }

                // Price Badge on Image
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp),
                    color = MaterialTheme.colorScheme.primary,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "BWP ${property.price}",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
            
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = property.name,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.LocationOn,
                        contentDescription = stringResource(R.string.cd_location_icon),
                        modifier = Modifier.size(18.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = property.address,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
