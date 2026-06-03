package com.example.varsitylegae.ui.screens

import android.Manifest
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.example.varsitylegae.R
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import coil.compose.AsyncImage
import com.example.varsitylegae.data.Property
import com.example.varsitylegae.ui.LocationHelper
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
fun AddPropertyScreen(
    onNavigateBack: () -> Unit,
    onSaveClick: (Property) -> Unit,
    onOpenCamera: () -> Unit,
    modifier: Modifier = Modifier,
    navController: androidx.navigation.NavController? = null,
    propertyToEdit: Property? = null
) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val notificationPermissionState = rememberPermissionState(
            Manifest.permission.POST_NOTIFICATIONS
        )
        LaunchedEffect(Unit) {
            if (!notificationPermissionState.status.isGranted) {
                notificationPermissionState.launchPermissionRequest()
            }
        }
    }

    var name by remember { mutableStateOf(propertyToEdit?.name ?: "") }
    var address by remember { mutableStateOf(propertyToEdit?.address ?: "") }
    var price by remember { mutableStateOf(propertyToEdit?.price?.toString() ?: "") }
    var depositAmount by remember { mutableStateOf(propertyToEdit?.depositAmount?.toString() ?: "") }
    var description by remember { mutableStateOf(propertyToEdit?.description ?: "") }
    var imageUrls by remember { mutableStateOf<List<Uri>>(propertyToEdit?.imageUrls?.map { it.toUri() } ?: emptyList()) }
    var ownerPhone by remember { mutableStateOf(propertyToEdit?.ownerPhone ?: "") }
    var ownerEmail by remember { mutableStateOf(propertyToEdit?.ownerEmail ?: "") }
    var propertyType by remember { mutableStateOf(propertyToEdit?.propertyType ?: "Room") }
    var availableDate by remember { mutableStateOf<Long?>(propertyToEdit?.availableDate) }
    var latitude by remember { mutableStateOf<Double?>(propertyToEdit?.latitude) }
    var longitude by remember { mutableStateOf<Double?>(propertyToEdit?.longitude) }
    var hasWifi by remember { mutableStateOf(propertyToEdit?.hasWifi ?: false) }
    var hasBed by remember { mutableStateOf(propertyToEdit?.hasBed ?: false) }
    var hasBath by remember { mutableStateOf(propertyToEdit?.hasBath ?: false) }
    var hasParking by remember { mutableStateOf(propertyToEdit?.hasParking ?: false) }

    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val locationHelper = remember { LocationHelper(context) }
    val coroutineScope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(),
        onResult = { uris -> imageUrls = (imageUrls + uris).distinct() }
    )

    // Handle image from camera
    val capturedImageUri = navController?.currentBackStackEntry
        ?.savedStateHandle
        ?.get<String>("capturedImageUri")
    
    LaunchedEffect(capturedImageUri) {
        capturedImageUri?.let { uriString ->
            val uri = Uri.parse(uriString)
            if (!imageUrls.contains(uri)) {
                imageUrls = imageUrls + uri
            }
            navController.currentBackStackEntry?.savedStateHandle?.remove<String>("capturedImageUri")
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { 
                    Text(
                        if (propertyToEdit == null) stringResource(R.string.list_property_title) else stringResource(R.string.edit_property_title),
                        fontWeight = FontWeight.Bold
                    ) 
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = stringResource(R.string.cd_back))
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(scrollState)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Section: Basic Info
            Text(
                stringResource(R.string.basic_info_section),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(stringResource(R.string.property_name_label)) },
                placeholder = { Text(stringResource(R.string.property_name_placeholder)) },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = { Icon(Icons.Default.Home, contentDescription = null) },
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) })
            )

            var expanded by remember { mutableStateOf(false) }
            val types = listOf(
                stringResource(R.string.type_room),
                stringResource(R.string.type_flat),
                stringResource(R.string.type_house),
                stringResource(R.string.type_other)
            )
            
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = propertyType,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(stringResource(R.string.property_type_label)) },
                    leadingIcon = { Icon(Icons.Default.Category, contentDescription = null) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    types.forEach { type ->
                        DropdownMenuItem(
                            text = { Text(type) },
                            onClick = {
                                propertyType = type
                                expanded = false
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = address,
                onValueChange = { address = it },
                label = { Text(stringResource(R.string.address_label)) },
                placeholder = { Text(stringResource(R.string.address_placeholder)) },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null) },
                trailingIcon = {
                    IconButton(
                        onClick = {
                            coroutineScope.launch {
                                val location = locationHelper.getCurrentLocation()
                                if (location != null) {
                                    latitude = location.latitude
                                    longitude = location.longitude
                                    address = locationHelper.getAddressFromLocation(location.latitude, location.longitude) ?: address
                                }
                            }
                        },
                        colors = IconButtonDefaults.iconButtonColors(
                            contentColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Icon(Icons.Default.MyLocation, contentDescription = stringResource(R.string.cd_get_location))
                    }
                },
                shape = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) })
            )

            OutlinedTextField(
                value = price,
                onValueChange = { price = it },
                label = { Text(stringResource(R.string.price_label)) },
                placeholder = { Text(stringResource(R.string.price_placeholder)) },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = { Icon(Icons.Default.Sell, contentDescription = null) },
                prefix = { Text("BWP ") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            OutlinedTextField(
                value = depositAmount,
                onValueChange = { depositAmount = it },
                label = { Text("Deposit Amount") },
                placeholder = { Text("e.g. 500") },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = { Icon(Icons.Default.Payments, contentDescription = null) },
                prefix = { Text("BWP ") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            // Amenities
            Text(
                "Amenities",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                AmenityChip(label = "Wifi", selected = hasWifi, onClick = { hasWifi = !hasWifi }, icon = Icons.Default.Wifi)
                AmenityChip(label = "Bed", selected = hasBed, onClick = { hasBed = !hasBed }, icon = Icons.Default.Bed)
                AmenityChip(label = "Bath", selected = hasBath, onClick = { hasBath = !hasBath }, icon = Icons.Default.Bathtub)
                AmenityChip(label = "Parking", selected = hasParking, onClick = { hasParking = !hasParking }, icon = Icons.Default.LocalParking)
            }

            // Availability Date
            Text(
                "Availability",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            var showDatePicker by remember { mutableStateOf(false) }
            OutlinedCard(
                onClick = { showDatePicker = true },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.DateRange, contentDescription = null)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = if (availableDate != null) {
                            java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale.getDefault()).format(availableDate)
                        } else {
                            "Select Availability Date"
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
                            availableDate = datePickerState.selectedDateMillis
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

            // Section: Description
            Text(
                stringResource(R.string.description_section),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 8.dp)
            )

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text(stringResource(R.string.about_property)) },
                modifier = Modifier.fillMaxWidth(),
                minLines = 4,
                shape = RoundedCornerShape(12.dp),
                leadingIcon = { Icon(Icons.Default.Description, contentDescription = null) }
            )

            // Section: Contact
            Text(
                stringResource(R.string.contact_info_section),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 8.dp)
            )

            OutlinedTextField(
                value = ownerPhone,
                onValueChange = { ownerPhone = it },
                label = { Text(stringResource(R.string.owner_phone_label)) },
                placeholder = { Text(stringResource(R.string.owner_phone_placeholder)) },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Next),
                keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            OutlinedTextField(
                value = ownerEmail,
                onValueChange = { ownerEmail = it },
                label = { Text(stringResource(R.string.owner_email_label)) },
                placeholder = { Text(stringResource(R.string.owner_email_placeholder)) },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            // Section: Images
            Text(
                stringResource(R.string.photos_section),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 8.dp)
            )
            
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(bottom = 8.dp)
            ) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            onClick = { 
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier.size(100.dp),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(Icons.Default.AddAPhoto, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Text(stringResource(R.string.gallery_label), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
                item {
                    Surface(
                        onClick = onOpenCamera,
                        modifier = Modifier.size(100.dp),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f))
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Default.CameraAlt, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                            Text(stringResource(R.string.camera_label), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                        }
                    }
                }
                items(imageUrls) { uri ->
                    Box(modifier = Modifier.size(100.dp)) {
                        AsyncImage(
                            model = uri,
                            contentDescription = stringResource(R.string.cd_property_image),
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(16.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Surface(
                            onClick = { imageUrls = imageUrls.filter { it != uri } },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(4.dp)
                                .size(24.dp),
                            shape = CircleShape,
                            color = Color.Black.copy(alpha = 0.6f)
                        ) {
                            Icon(
                                Icons.Default.Close, 
                                contentDescription = stringResource(R.string.cd_remove_photo), 
                                tint = Color.White, 
                                modifier = Modifier.padding(4.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    val property = Property(
                        id = propertyToEdit?.id ?: 0,
                        name = name,
                        address = address,
                        price = price.toDoubleOrNull() ?: 0.0,
                        description = description,
                        imageUrl = imageUrls.firstOrNull()?.toString(),
                        imageUrls = imageUrls.map { it.toString() },
                        latitude = latitude,
                        longitude = longitude,
                        ownerPhone = ownerPhone,
                        ownerEmail = ownerEmail,
                        propertyType = propertyType,
                        availableDate = availableDate,
                        depositAmount = depositAmount.toDoubleOrNull(),
                        hasWifi = hasWifi,
                        hasBed = hasBed,
                        hasBath = hasBath,
                        hasParking = hasParking,
                        isSynced = false
                    )
                    onSaveClick(property)
                    onNavigateBack()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp),
                enabled = name.isNotBlank() && address.isNotBlank() && price.isNotBlank()
            ) {
                Text(
                    if (propertyToEdit == null) stringResource(R.string.add_property_btn) else stringResource(R.string.update_property_btn),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AmenityChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    icon: ImageVector
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        leadingIcon = {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(FilterChipDefaults.IconSize)
            )
        }
    )
}
