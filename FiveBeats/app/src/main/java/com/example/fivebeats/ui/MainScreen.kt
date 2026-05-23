package com.example.fivebeats.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.foundation.clickable
import androidx.compose.ui.text.style.TextOverflow
import java.text.SimpleDateFormat
import java.util.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.fivebeats.data.AppRepository
import com.example.fivebeats.data.local.AppDatabase
import com.example.fivebeats.data.local.entity.ProjectEntity
import com.example.fivebeats.ui.viewmodel.FinanceViewModel
import com.example.fivebeats.ui.viewmodel.NotificationsViewModel
import com.example.fivebeats.ui.viewmodel.ProfileViewModel
import com.example.fivebeats.ui.viewmodel.ProjectsViewModel
import com.example.fivebeats.ui.viewmodel.ScheduleViewModel
import com.example.fivebeats.ui.viewmodel.ScriptVaultViewModel
import com.example.fivebeats.ui.viewmodel.LogisticsViewModel
import com.example.fivebeats.ui.viewmodel.LocationViewModel
import androidx.compose.material.icons.filled.ArrowBack

// ─── Main Screen ─────────────────────────────────────────────────────────────

@Composable
fun MainScreen() {
    var selectedItem by remember { mutableIntStateOf(0) }
    val items = listOf("Home", "Projects", "Notifications", "Profile")
    val icons = listOf(
        Icons.Default.Home,
        Icons.Default.Work,
        Icons.Default.Notifications,
        Icons.Default.Person
    )

    // ── Navigation state ──────────────────────────────────────────────────────
    var selectedProject by remember { mutableStateOf<ProjectEntity?>(null) }
    // Which module tile was tapped inside a project — null = project detail view
    var selectedModule  by remember { mutableStateOf<String?>(null) }

    // ── Database / Repository / ViewModels ───────────────────────────────────
    val context = LocalContext.current
    val db         = remember { AppDatabase.getInstance(context) }
    val repository = remember {
        com.example.fivebeats.data.AppRepository(
            db.userDao(),
            db.projectDao(),
            db.scriptDao(),
            db.scheduleEventDao()
        )
    }
    val projectsViewModel: ProjectsViewModel =
        viewModel(factory = ProjectsViewModel.Factory(repository))
    val profileViewModel: ProfileViewModel =
        viewModel(factory = ProfileViewModel.Factory(repository))
    val scheduleViewModel: ScheduleViewModel =
        viewModel(factory = ScheduleViewModel.Factory(repository))
    val notificationsViewModel: NotificationsViewModel =
        viewModel(factory = NotificationsViewModel.Factory(repository, context))

    // ScriptVaultViewModel — keyed on project id so it rebuilds when project changes
    val scriptVaultViewModel: ScriptVaultViewModel? = selectedProject?.let { proj ->
        viewModel(
            key     = "script_vault_${proj.id}",
            factory = ScriptVaultViewModel.Factory(repository, proj.id)
        )
    }

    // LogisticsViewModel — keyed on project id so it rebuilds when project changes
    val logisticsViewModel: LogisticsViewModel? = selectedProject?.let { proj ->
        viewModel(
            key     = "logistics_${proj.id}",
            factory = LogisticsViewModel.Factory(db.logisticsItemDao(), proj.id)
        )
    }

    // FinanceViewModel — keyed on project id so it rebuilds when project changes
    val financeViewModel: FinanceViewModel? = selectedProject?.let { proj ->
        viewModel(
            key     = "finance_${proj.id}",
            factory = FinanceViewModel.Factory(db.financeDao(), proj.id)
        )
    }

    // LocationViewModel — keyed on project id so it rebuilds when project changes
    val locationViewModel: LocationViewModel? = selectedProject?.let { proj ->
        viewModel(
            key     = "location_${proj.id}",
            factory = LocationViewModel.Factory(db.locationItemDao(), proj.id)
        )
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        // ── Fixed top title bar — hidden on Home tab ─────────────────────────
        topBar = {
            if (selectedItem != 0) {
                Surface(
                    color = MaterialTheme.colorScheme.primary,
                    shadowElevation = 4.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Spacer(modifier = Modifier.statusBarsPadding())
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(40.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            // Back button — visible when inside a project or a module
                            if (selectedProject != null) {
                                IconButton(
                                    onClick = {
                                        if (selectedModule != null) {
                                            selectedModule = null   // module → project detail
                                        } else {
                                            selectedProject = null  // project detail → list
                                        }
                                    },
                                    modifier = Modifier.align(Alignment.CenterStart)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.ArrowBack,
                                        contentDescription = "Back",
                                        tint = Color.White
                                    )
                                }
                            }
                            // Title: module name > project name > tab name
                            Text(
                                text = when {
                                    selectedModule  != null -> selectedModule!!
                                    selectedProject != null ->
                                        selectedProject!!.filmTitle.ifBlank { "Untitled" }
                                    else -> items[selectedItem].uppercase()
                                },
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 48.dp)
                            )
                        }
                    }
                }
            }
        },
        // ── Floating pill bottom nav ─────────────────────────────────────────
        bottomBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 24.dp, end = 24.dp, bottom = 16.dp),
                contentAlignment = Alignment.BottomCenter
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.primary,
                    tonalElevation = 12.dp,
                    shadowElevation = 8.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 8.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        items.forEachIndexed { index, item ->
                            val selected = selectedItem == index
                            NavigationBarItem(
                                icon = {
                                    Icon(
                                        icons[index],
                                        contentDescription = item,
                                        modifier = Modifier.size(24.dp)
                                    )
                                },
                                label = {
                                    Text(item, style = MaterialTheme.typography.labelSmall)
                                },
                                selected = selected,
                                onClick = { selectedItem = index },
                                modifier = Modifier.weight(1f),
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    unselectedIconColor = Color.White.copy(alpha = 0.6f),
                                    selectedTextColor = Color.White,
                                    unselectedTextColor = Color.White.copy(alpha = 0.6f),
                                    indicatorColor = Color.White
                                )
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedItem) {
                0 -> HomeScreen(
                    profileViewModel  = profileViewModel,
                    projectsViewModel = projectsViewModel,
                    scheduleViewModel = scheduleViewModel
                )
                1 -> ProjectsScreen(
                    viewModel            = projectsViewModel,
                    selectedProject      = selectedProject,
                    selectedModule       = selectedModule,
                    onProjectSelected    = { proj ->
                        selectedProject = proj
                        selectedModule  = null
                    },
                    onModuleSelected     = { moduleName -> selectedModule = moduleName },
                    onBack               = {
                        if (selectedModule != null) selectedModule = null
                        else selectedProject = null
                    },
                    scriptVaultViewModel = scriptVaultViewModel,
                    scheduleViewModel    = scheduleViewModel,
                    logisticsViewModel   = logisticsViewModel,
                    financeViewModel     = financeViewModel,
                    locationViewModel    = locationViewModel
                )
                2 -> NotificationsScreen(
                    viewModel     = notificationsViewModel,
                    onViewProject = { _ ->
                        // Navigate to the Projects tab; the user can select the project there
                        selectedProject = null
                        selectedModule  = null
                        selectedItem    = 1
                    }
                )
                3 -> ProfileScreen(viewModel = profileViewModel)
            }
        }
    }
}

// ─── Placeholder for non-Profile tabs ────────────────────────────────────────

@Composable
fun PlaceholderContent(label: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

// ─── Profile Screen ───────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(viewModel: ProfileViewModel) {
    val savedState by viewModel.uiState.collectAsStateWithLifecycle()

    // Local draft state — edits live here until saved
    var lastName       by remember(savedState.lastName)       { mutableStateOf(savedState.lastName) }
    var firstName      by remember(savedState.firstName)      { mutableStateOf(savedState.firstName) }
    var middleName     by remember(savedState.middleName)     { mutableStateOf(savedState.middleName) }
    var nameExtension  by remember(savedState.nameExtension)  { mutableStateOf(savedState.nameExtension) }
    var birthdate      by remember(savedState.birthdate)      { mutableStateOf(savedState.birthdate) }
    var gmail          by remember(savedState.gmail)          { mutableStateOf(savedState.gmail) }
    var contactNumber  by remember(savedState.contactNumber)  { mutableStateOf(savedState.contactNumber) }
    var homeAddress    by remember(savedState.homeAddress)    { mutableStateOf(savedState.homeAddress) }
    var affiliations   by remember(savedState.affiliations)   { mutableStateOf(savedState.affiliations) }
    val experiences    = remember(savedState.experiences)     { savedState.experiences.toMutableStateList() }

    // Date picker state
    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState()

    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var currentPassVisible by remember { mutableStateOf(false) }
    var newPassVisible by remember { mutableStateOf(false) }
    var confirmPassVisible by remember { mutableStateOf(false) }

    // Edit / confirm-dialog state
    var isEditing by remember { mutableStateOf(false) }
    var showConfirmDialog by remember { mutableStateOf(false) }

    // Which profile section is expanded
    val sections = listOf("Personal", "Contact", "Credentials", "Password")
    var selectedSection by remember { mutableIntStateOf(0) }

    // ── Confirmation dialog ──────────────────────────────────────────────────
    if (showConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showConfirmDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            title = {
                Text(
                    "Save Changes?",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    "Are you sure you want to save your updated information?",
                    style = MaterialTheme.typography.bodySmall
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.saveProfile(
                            com.example.fivebeats.ui.viewmodel.ProfileUiState(
                                lastName      = lastName,
                                firstName     = firstName,
                                middleName    = middleName,
                                nameExtension = nameExtension,
                                birthdate     = birthdate,
                                gmail         = gmail,
                                contactNumber = contactNumber,
                                homeAddress   = homeAddress,
                                affiliations  = affiliations,
                                experiences   = experiences.toList()
                            )
                        )
                        showConfirmDialog = false
                        isEditing = false
                    }
                ) {
                    Text("Save", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showConfirmDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // ── Birthdate picker dialog ──────────────────────────────────────────────
    if (showDatePicker) {
        key("profile-date-picker-dialog") {
            DatePickerDialog(
                onDismissRequest = { showDatePicker = false },
                confirmButton = {
                    TextButton(onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
                            cal.timeInMillis = millis
                            val sdf = SimpleDateFormat("MM/dd/yyyy", Locale.US)
                            sdf.timeZone = TimeZone.getTimeZone("UTC")
                            birthdate = sdf.format(cal.time)
                        }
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
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // ── Avatar + Upload button ───────────────────────────────────────────
        Box(
            modifier = Modifier
                .size(100.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = "Profile Photo",
                tint = Color.White,
                modifier = Modifier.size(64.dp)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = { /* Launch image picker */ },
            shape = MaterialTheme.shapes.medium
        ) {
            Text("Upload Photo", style = MaterialTheme.typography.labelSmall)
        }

        Spacer(modifier = Modifier.height(24.dp))

        // ── Section selector ─────────────────────────────────────────────
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            sections.forEachIndexed { index, label ->
                FilterChip(
                    selected = selectedSection == index,
                    onClick = {
                        selectedSection = index
                        isEditing = false
                    },
                    label = {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                label,
                                fontSize = 10.sp,
                                lineHeight = 12.sp,
                                fontWeight = if (selectedSection == index) FontWeight.Bold else FontWeight.Normal,
                                maxLines = 1,
                                softWrap = false,
                                overflow = androidx.compose.ui.text.style.TextOverflow.Visible,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    },
                    modifier = Modifier.weight(1f),
                    colors = FilterChipDefaults.filterChipColors()
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // ── Section content ─────────────────────────────────────────────────
        when (selectedSection) {
            // Personal Details
            0 -> ProfileSection(title = "PERSONAL DETAILS") {
                ProfileField("Last Name", lastName, enabled = isEditing) { lastName = it }
                ProfileField("First Name", firstName, enabled = isEditing) { firstName = it }
                ProfileField("Middle Name", middleName, enabled = isEditing) { middleName = it }
                ProfileField("Name Extension", nameExtension, enabled = isEditing) { nameExtension = it }
                // Birthdate — tappable date picker when editing
                OutlinedTextField(
                    value = birthdate,
                    onValueChange = { },
                    label = { Text("Birthdate") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                        .then(
                            if (isEditing) Modifier.clickable { showDatePicker = true } else Modifier
                        ),
                    readOnly = true,
                    enabled = false,
                    trailingIcon = {
                        if (isEditing) {
                            IconButton(onClick = { showDatePicker = true }) {
                                Icon(Icons.Default.CalendarToday, contentDescription = "Select Date")
                            }
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        disabledTextColor = MaterialTheme.colorScheme.onSurface,
                        disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        disabledBorderColor = MaterialTheme.colorScheme.outline,
                        disabledTrailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }

            // Contact Details
            1 -> ProfileSection(title = "CONTACT DETAILS") {
                ProfileField("Gmail Account", gmail, keyboardType = KeyboardType.Email, enabled = isEditing) { gmail = it }
                ProfileField("Contact Number", contactNumber, keyboardType = KeyboardType.Phone, enabled = isEditing) { contactNumber = it }
                ProfileField("Home Address", homeAddress, enabled = isEditing) { homeAddress = it }
            }

            // Credentials
            2 -> ProfileSection(title = "CREDENTIALS") {
                ProfileField("Affiliations", affiliations, enabled = isEditing) { affiliations = it }
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "Experience",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    if (isEditing) {
                        IconButton(onClick = { experiences.add(ExperienceUiState()) }) {
                            Icon(
                                Icons.Default.Add,
                                contentDescription = "Add Experience"
                            )
                        }
                    }
                }
                if (experiences.isEmpty()) {
                    Text(
                        "No experience entries yet.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 4.dp, top = 4.dp)
                    )
                } else {
                    experiences.forEachIndexed { index, exp ->
                        ExperienceItem(
                            experience = exp,
                            enabled = isEditing,
                            onUpdate = { experiences[index] = it },
                            onRemove = { experiences.removeAt(index) }
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }

            // Password
            3 -> ProfileSection(title = "PASSWORD") {
                PasswordField(
                    label = "Current Password",
                    value = currentPassword,
                    visible = currentPassVisible,
                    enabled = isEditing,
                    onValueChange = { currentPassword = it },
                    onToggleVisibility = { currentPassVisible = !currentPassVisible },
                    imeAction = ImeAction.Next
                )
                Spacer(modifier = Modifier.height(8.dp))
                PasswordField(
                    label = "New Password",
                    value = newPassword,
                    visible = newPassVisible,
                    enabled = isEditing,
                    onValueChange = { newPassword = it },
                    onToggleVisibility = { newPassVisible = !newPassVisible },
                    imeAction = ImeAction.Next
                )
                Spacer(modifier = Modifier.height(8.dp))
                PasswordField(
                    label = "Confirm New Password",
                    value = confirmPassword,
                    visible = confirmPassVisible,
                    enabled = isEditing,
                    onValueChange = { confirmPassword = it },
                    onToggleVisibility = { confirmPassVisible = !confirmPassVisible },
                    imeAction = ImeAction.Done,
                    isError = confirmPassword.isNotEmpty() && confirmPassword != newPassword,
                    errorText = "Passwords do not match"
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // ── Edit / Save Changes button ───────────────────────────────────────
        Button(
            onClick = {
                if (isEditing) {
                    showConfirmDialog = true
                } else {
                    isEditing = true
                }
            },
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium
        ) {
            Icon(
                imageVector = if (isEditing) Icons.Filled.Check else Icons.Filled.Edit,
                contentDescription = null,
                modifier = Modifier
                    .size(18.dp)
                    .padding(end = 0.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                if (isEditing) "Save Changes" else "Edit",
                fontWeight = FontWeight.Bold
            )
        }
    }
}

// ─── Reusable profile composables ────────────────────────────────────────────

@Composable
fun ProfileSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )
        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
        content()
    }
}

@Composable
fun ProfileField(
    label: String,
    value: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp),
        enabled = enabled,
        readOnly = readOnly,
        singleLine = true,
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Words,
            keyboardType = keyboardType,
            imeAction = ImeAction.Next
        ),
        colors = if (!enabled) OutlinedTextFieldDefaults.colors(
            disabledTextColor = MaterialTheme.colorScheme.onSurface,
            disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
            disabledBorderColor = MaterialTheme.colorScheme.outline,
        ) else OutlinedTextFieldDefaults.colors()
    )
}

@Composable
fun PasswordField(
    label: String,
    value: String,
    visible: Boolean,
    enabled: Boolean = true,
    onValueChange: (String) -> Unit,
    onToggleVisibility: () -> Unit,
    imeAction: ImeAction = ImeAction.Next,
    isError: Boolean = false,
    errorText: String = ""
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        enabled = enabled,
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.None,
            keyboardType = KeyboardType.Password,
            imeAction = imeAction
        ),
        trailingIcon = {
            IconButton(onClick = onToggleVisibility, enabled = enabled) {
                Icon(
                    imageVector = if (visible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                    contentDescription = if (visible) "Hide password" else "Show password"
                )
            }
        },
        isError = isError,
        supportingText = {
            if (isError) {
                Text(errorText, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
        },
        colors = if (!enabled) OutlinedTextFieldDefaults.colors(
            disabledTextColor = MaterialTheme.colorScheme.onSurface,
            disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
            disabledBorderColor = MaterialTheme.colorScheme.outline,
        ) else OutlinedTextFieldDefaults.colors(),
        singleLine = true
    )
}