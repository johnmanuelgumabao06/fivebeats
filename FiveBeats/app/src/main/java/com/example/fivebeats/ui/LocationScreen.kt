package com.example.fivebeats.ui

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Photo
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.fivebeats.data.local.entity.LocationItemEntity
import com.example.fivebeats.ui.viewmodel.LocationViewModel

// ─── Rainbow palette for accent color selection ───────────────────────────────

private val ACCENT_COLORS = listOf(
    Color(0xFFE53935), // Red
    Color(0xFFFF7043), // Deep Orange
    Color(0xFFFB8C00), // Orange
    Color(0xFFFFB300), // Amber
    Color(0xFFCDDC39), // Lime
    Color(0xFF43A047), // Green
    Color(0xFF00ACC1), // Cyan
    Color(0xFF1E88E5), // Blue
    Color(0xFF3949AB), // Indigo
    Color(0xFF8E24AA), // Purple
    Color(0xFFD81B60), // Pink
    Color(0xFF6D4C41), // Brown
)

// ─── Helpers ──────────────────────────────────────────────────────────────────

private fun Color.toHexString(): String =
    "#%08X".format(this.toArgb())

private fun String.toComposeColor(): Color = try {
    Color(android.graphics.Color.parseColor(this))
} catch (_: Exception) {
    Color(0xFF1E88E5)
}

private fun String.toUriList(): List<String> =
    if (isBlank()) emptyList() else split(",").map { it.trim() }.filter { it.isNotBlank() }

private fun List<String>.toUriString(): String = joinToString(",")

// ─── Native URI image (no Coil required) ─────────────────────────────────────

@Composable
private fun UriImage(
    uriString: String,
    modifier:  Modifier = Modifier
) {
    val context = LocalContext.current
    val bitmap  = remember(uriString) {
        try {
            context.contentResolver.openInputStream(Uri.parse(uriString))?.use { stream ->
                BitmapFactory.decodeStream(stream)?.asImageBitmap()
            }
        } catch (_: Exception) { null }
    }
    if (bitmap != null) {
        Image(
            bitmap             = bitmap,
            contentDescription = "Location photo",
            contentScale       = ContentScale.Crop,
            modifier           = modifier
        )
    } else {
        // Fallback placeholder
        Box(
            modifier         = modifier.background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector        = Icons.Default.Photo,
                contentDescription = null,
                tint               = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                modifier           = Modifier.size(24.dp)
            )
        }
    }
}

// ─── Screen ───────────────────────────────────────────────────────────────────

@Composable
fun LocationScreen(viewModel: LocationViewModel) {
    val items by viewModel.items.collectAsStateWithLifecycle()
    var showAddDialog by remember { mutableStateOf(false) }

    if (showAddDialog) {
        AddLocationDialog(
            onDismiss = { showAddDialog = false },
            onSave    = { hs, br, cm, pv, rg, zc, cp, cn, desc, uris, color ->
                viewModel.addItem(hs, br, cm, pv, rg, zc, cp, cn, desc, uris, color)
                showAddDialog = false
            }
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {

        // ── Top bar ───────────────────────────────────────────────────────────
        Surface(
            modifier        = Modifier.fillMaxWidth(),
            color           = MaterialTheme.colorScheme.surface,
            shadowElevation = 2.dp
        ) {
            Row(
                modifier              = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment     = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text       = "Locations",
                    style      = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                FilledIconButton(
                    onClick = { showAddDialog = true },
                    shape   = RoundedCornerShape(10.dp),
                    colors  = IconButtonDefaults.filledIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Location", tint = Color.White)
                }
            }
        }

        // ── Location list ─────────────────────────────────────────────────────
        if (items.isEmpty()) {
            Box(
                modifier         = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector        = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint               = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f),
                        modifier           = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text  = "No locations yet.\nTap + to add one.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier        = Modifier.fillMaxSize(),
                contentPadding  = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(items, key = { it.id }) { item ->
                    LocationPanel(
                        item     = item,
                        onDelete = { viewModel.deleteItem(item) }
                    )
                }
            }
        }
    }
}

// ─── Location panel ───────────────────────────────────────────────────────────

@Composable
private fun LocationPanel(
    item:     LocationItemEntity,
    onDelete: () -> Unit
) {
    val accent = item.accentColor.toComposeColor()
    val uris   = item.imageUris.toUriList()

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape    = RoundedCornerShape(14.dp),
        border   = BorderStroke(2.dp, accent),
        colors   = CardDefaults.cardColors(
            containerColor = accent.copy(alpha = 0.07f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {

            // ── Accent header strip ────────────────────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(accent)
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                val address = buildString {
                    if (item.houseStreet.isNotBlank())      { append(item.houseStreet); append(", ") }
                    if (item.barangay.isNotBlank())          { append("Brgy. "); append(item.barangay); append(", ") }
                    if (item.cityMunicipality.isNotBlank())  { append(item.cityMunicipality) }
                }.trimEnd(',', ' ')

                Row(
                    modifier          = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier         = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector        = Icons.Default.LocationOn,
                            contentDescription = null,
                            tint               = Color.White,
                            modifier           = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text      = address.ifBlank { "Location" },
                            style     = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color     = Color.White,
                            maxLines  = 1,
                            overflow  = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick  = onDelete,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector        = Icons.Default.Delete,
                            contentDescription = "Delete location",
                            tint               = Color.White.copy(alpha = 0.85f),
                            modifier           = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // ── Body ──────────────────────────────────────────────────────────
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                // Full address
                val fullAddress = buildString {
                    if (item.houseStreet.isNotBlank())      { append(item.houseStreet); append("\n") }
                    if (item.barangay.isNotBlank())          { append("Brgy. "); append(item.barangay); append("\n") }
                    if (item.cityMunicipality.isNotBlank())  { append(item.cityMunicipality); append(", ") }
                    if (item.province.isNotBlank())           { append(item.province); append("\n") }
                    if (item.region.isNotBlank())             { append(item.region) }
                    if (item.zipCode.isNotBlank())            { append(" "); append(item.zipCode) }
                }.trim()

                if (fullAddress.isNotBlank()) {
                    LocationDetailRow(label = "Address", value = fullAddress)
                }

                if (item.contactPerson.isNotBlank()) {
                    LocationDetailRow(label = "Contact Person", value = item.contactPerson)
                }
                if (item.contactNumber.isNotBlank()) {
                    LocationDetailRow(label = "Contact Number", value = item.contactNumber)
                }
                if (item.description.isNotBlank()) {
                    LocationDetailRow(label = "Description", value = item.description)
                }

                // Images
                if (uris.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text  = "Photos",
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        fontWeight = FontWeight.Bold
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding        = PaddingValues(vertical = 4.dp)
                    ) {
                        items(uris) { uri ->
                            UriImage(
                                uriString = uri,
                                modifier  = Modifier
                                    .size(90.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .border(1.dp, accent.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LocationDetailRow(label: String, value: String) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text       = label,
            style      = MaterialTheme.typography.labelSmall,
            color      = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(1.dp))
        Text(
            text  = value,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

// ─── Add Location Dialog ──────────────────────────────────────────────────────

@Composable
private fun AddLocationDialog(
    onDismiss: () -> Unit,
    onSave: (
        houseStreet:      String,
        barangay:         String,
        cityMunicipality: String,
        province:         String,
        region:           String,
        zipCode:          String,
        contactPerson:    String,
        contactNumber:    String,
        description:      String,
        imageUris:        String,
        accentColor:      String
    ) -> Unit
) {
    var houseStreet      by remember { mutableStateOf("") }
    var barangay         by remember { mutableStateOf("") }
    var cityMunicipality by remember { mutableStateOf("") }
    var province         by remember { mutableStateOf("") }
    var region           by remember { mutableStateOf("") }
    var zipCode          by remember { mutableStateOf("") }
    var contactPerson    by remember { mutableStateOf("") }
    var contactNumber    by remember { mutableStateOf("") }
    var description      by remember { mutableStateOf("") }
    var selectedColor    by remember { mutableStateOf(ACCENT_COLORS[7]) } // default blue
    val selectedUris     = remember { mutableStateListOf<Uri>() }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris ->
        selectedUris.addAll(uris)
    }

    val textOpts = KeyboardOptions(
        capitalization = KeyboardCapitalization.Words,
        keyboardType   = KeyboardType.Text
    )

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape          = RoundedCornerShape(20.dp),
            tonalElevation = 6.dp,
            modifier       = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {

                // Title
                Text(
                    text       = "New Location",
                    style      = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color      = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(16.dp))

                // ── Address section ────────────────────────────────────────────
                DialogSectionLabel("ADDRESS")
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value         = houseStreet,
                    onValueChange = { houseStreet = it },
                    label         = { Text("House No. / Street") },
                    modifier      = Modifier.fillMaxWidth(),
                    singleLine    = true,
                    keyboardOptions = textOpts
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value         = barangay,
                    onValueChange = { barangay = it },
                    label         = { Text("Barangay") },
                    modifier      = Modifier.fillMaxWidth(),
                    singleLine    = true,
                    keyboardOptions = textOpts
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value         = cityMunicipality,
                    onValueChange = { cityMunicipality = it },
                    label         = { Text("City / Municipality") },
                    modifier      = Modifier.fillMaxWidth(),
                    singleLine    = true,
                    keyboardOptions = textOpts
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier              = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value         = province,
                        onValueChange = { province = it },
                        label         = { Text("Province") },
                        modifier      = Modifier.weight(1f),
                        singleLine    = true,
                        keyboardOptions = textOpts
                    )
                    OutlinedTextField(
                        value         = zipCode,
                        onValueChange = { zipCode = it },
                        label         = { Text("ZIP Code") },
                        modifier      = Modifier.weight(0.6f),
                        singleLine    = true,
                        keyboardOptions = textOpts.copy(keyboardType = KeyboardType.Number)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value         = region,
                    onValueChange = { region = it },
                    label         = { Text("Region") },
                    modifier      = Modifier.fillMaxWidth(),
                    singleLine    = true,
                    keyboardOptions = textOpts
                )

                Spacer(modifier = Modifier.height(16.dp))

                // ── Contact section ────────────────────────────────────────────
                DialogSectionLabel("CONTACT")
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value         = contactPerson,
                    onValueChange = { contactPerson = it },
                    label         = { Text("Contact Person") },
                    leadingIcon   = { Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(20.dp)) },
                    modifier      = Modifier.fillMaxWidth(),
                    singleLine    = true,
                    keyboardOptions = textOpts
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value         = contactNumber,
                    onValueChange = { contactNumber = it },
                    label         = { Text("Contact Number") },
                    leadingIcon   = { Icon(Icons.Default.Phone, contentDescription = null, modifier = Modifier.size(20.dp)) },
                    modifier      = Modifier.fillMaxWidth(),
                    singleLine    = true,
                    keyboardOptions = textOpts.copy(keyboardType = KeyboardType.Phone)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // ── Description ────────────────────────────────────────────────
                DialogSectionLabel("DESCRIPTION")
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value         = description,
                    onValueChange = { description = it },
                    label         = { Text("Description") },
                    modifier      = Modifier.fillMaxWidth(),
                    minLines      = 2,
                    maxLines      = 4,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        keyboardType   = KeyboardType.Text
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                // ── Images ─────────────────────────────────────────────────────
                DialogSectionLabel("PHOTOS")
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedButton(
                    onClick = { imagePickerLauncher.launch("image/*") },
                    shape   = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector        = Icons.Default.Photo,
                        contentDescription = null,
                        modifier           = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Upload Photos", style = MaterialTheme.typography.labelMedium)
                }

                if (selectedUris.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier              = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        selectedUris.forEach { uri ->
                            Box {
                                UriImage(
                                    uriString = uri.toString(),
                                    modifier  = Modifier
                                        .size(72.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                )
                                // Remove button
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(2.dp)
                                        .size(18.dp)
                                        .clip(CircleShape)
                                        .background(Color.Black.copy(alpha = 0.55f))
                                        .clickable { selectedUris.remove(uri) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("×", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // ── Accent color picker ────────────────────────────────────────
                DialogSectionLabel("HIGHLIGHT COLOR")
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier              = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment     = Alignment.CenterVertically
                ) {
                    ACCENT_COLORS.forEach { color ->
                        val isSelected = color == selectedColor
                        Box(
                            modifier = Modifier
                                .size(if (isSelected) 38.dp else 30.dp)
                                .clip(CircleShape)
                                .background(color)
                                .then(
                                    if (isSelected) Modifier.border(3.dp, Color.White, CircleShape)
                                    else Modifier
                                )
                                .clickable { selectedColor = color },
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Text("✓", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                // ── Action buttons ─────────────────────────────────────────────
                Row(
                    modifier              = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment     = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            onSave(
                                houseStreet,
                                barangay,
                                cityMunicipality,
                                province,
                                region,
                                zipCode,
                                contactPerson,
                                contactNumber,
                                description,
                                selectedUris.map { it.toString() }.toUriString(),
                                selectedColor.toHexString()
                            )
                        },
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Text("Save Location", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// ─── Dialog section label ─────────────────────────────────────────────────────

@Composable
private fun DialogSectionLabel(text: String) {
    Text(
        text       = text,
        style      = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        color      = MaterialTheme.colorScheme.primary,
        letterSpacing = 0.8.sp
    )
    Spacer(modifier = Modifier.height(2.dp))
    HorizontalDivider(color = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
}