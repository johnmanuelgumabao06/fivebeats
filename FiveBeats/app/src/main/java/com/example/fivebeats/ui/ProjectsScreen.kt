package com.example.fivebeats.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material3.*
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.fivebeats.data.local.entity.ProjectEntity
import com.example.fivebeats.ui.viewmodel.FinanceViewModel
import com.example.fivebeats.ui.viewmodel.ProjectsViewModel
import com.example.fivebeats.ui.viewmodel.ScheduleViewModel
import com.example.fivebeats.ui.viewmodel.LogisticsViewModel
import com.example.fivebeats.ui.viewmodel.LocationViewModel
import com.example.fivebeats.ui.viewmodel.ScriptVaultViewModel

// ─── Data Model (kept here for backward compat — Room uses ProjectEntity) ─────

data class Project(
    val id: Long = System.currentTimeMillis(),
    val filmTitle: String,
    val genre: String,
    val description: String,
    val director: String,
    val production: String
)

// ─── Projects Screen ──────────────────────────────────────────────────────────

@Composable
fun ProjectsScreen(
    viewModel: ProjectsViewModel,
    selectedProject: com.example.fivebeats.data.local.entity.ProjectEntity?,
    selectedModule: String?,
    onProjectSelected: (com.example.fivebeats.data.local.entity.ProjectEntity) -> Unit,
    onModuleSelected: (String) -> Unit,
    onBack: () -> Unit,
    scriptVaultViewModel: ScriptVaultViewModel?,
    scheduleViewModel: ScheduleViewModel,
    logisticsViewModel: LogisticsViewModel?,
    financeViewModel: FinanceViewModel?,
    locationViewModel: LocationViewModel?
) {
    val projects by viewModel.projects.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    var showAddDialog by remember { mutableStateOf(false) }

    // ── Module screen (deepest level) ─────────────────────────────────────────
    if (selectedProject != null && selectedModule != null) {
        when (selectedModule) {
            "Script Vault" -> {
                scriptVaultViewModel?.let { vm ->
                    ScriptVaultScreen(
                        viewModel = vm
                    )
                }
            }
            "Schedule" -> {
                ScheduleScreen(viewModel = scheduleViewModel)
            }
            "Finance" -> {
                financeViewModel?.let { vm ->
                    FinanceScreen(viewModel = vm)
                }
            }
            "Logistics" -> {
                logisticsViewModel?.let { vm ->
                    LogisticsScreen(viewModel = vm)
                }
            }
            "Location" -> {
                locationViewModel?.let { vm ->
                    LocationScreen(viewModel = vm)
                }
            }
            // TODO: add other modules here as they are built
            else -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        "$selectedModule — coming soon",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        return
    }

    // ── Project detail screen ─────────────────────────────────────────────────
    selectedProject?.let { project ->
        ProjectDetailScreen(
            project          = project,
            onModuleSelected = onModuleSelected
        )
        return
    }

    if (showAddDialog) {
        AddProjectDialog(
            onDismiss = { showAddDialog = false },
            onCreate = { filmTitle, genre, description, director, production ->
                viewModel.addProject(filmTitle, genre, description, director, production)
                showAddDialog = false
            }
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {

        // ── Fixed search bar + add button row ─────────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.onSearchQueryChange(it) },
                placeholder = { Text("Search projects…", style = MaterialTheme.typography.bodySmall) },
                leadingIcon = {
                    Icon(
                        Icons.Default.Search,
                        contentDescription = "Search",
                        modifier = Modifier.size(20.dp)
                    )
                },
                modifier = Modifier.weight(1f),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.None,
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Search
                ),
                colors = OutlinedTextFieldDefaults.colors()
            )

            FilledIconButton(
                onClick = { showAddDialog = true },
                modifier = Modifier.size(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = "Add Project",
                    tint = androidx.compose.ui.graphics.Color.White
                )
            }
        }

        HorizontalDivider()

        // ── Scrollable project list ────────────────────────────────────────────
        if (projects.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (searchQuery.isBlank()) "No projects yet.\nTap + to add one."
                    else "No results for \"$searchQuery\".",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(projects, key = { it.id }) { project ->
                    ProjectCard(
                        project = project,
                        onClick = { onProjectSelected(project) }
                    )
                }
            }
        }
    }
}

// ─── Project Card ─────────────────────────────────────────────────────────────

@Composable
fun ProjectCard(project: ProjectEntity, onClick: () -> Unit = {}) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = androidx.compose.foundation.BorderStroke(
            width = 1.5.dp,
            color = MaterialTheme.colorScheme.primary
        ),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = project.filmTitle.ifBlank { "Untitled" },
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            if (project.genre.isNotBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = project.genre,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (project.description.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = project.description,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (project.director.isNotBlank() || project.production.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    if (project.director.isNotBlank()) {
                        Column {
                            Text(
                                "Director",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                project.director,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                    if (project.production.isNotBlank()) {
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                "Production",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                project.production,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
    }
}

// ─── Add Project Dialog ───────────────────────────────────────────────────────

@Composable
fun AddProjectDialog(
    onDismiss: () -> Unit,
    onCreate: (filmTitle: String, genre: String, description: String, director: String, production: String) -> Unit
) {
    var filmTitle   by remember { mutableStateOf("") }
    var genre       by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var director    by remember { mutableStateOf("") }
    var production  by remember { mutableStateOf("") }

    val textFieldOptions = KeyboardOptions(
        capitalization = KeyboardCapitalization.Words,
        keyboardType   = KeyboardType.Text,
        imeAction      = ImeAction.Next
    )

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
        ) {
            Column(modifier = Modifier.padding(24.dp)) {

                Text(
                    text = "New Project",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(16.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = filmTitle,
                        onValueChange = { filmTitle = it },
                        label = { Text("Film Title") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions = textFieldOptions
                    )
                    OutlinedTextField(
                        value = genre,
                        onValueChange = { genre = it },
                        label = { Text("Genre") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions = textFieldOptions
                    )
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Description") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2,
                        maxLines = 4,
                        keyboardOptions = textFieldOptions.copy(
                            capitalization = KeyboardCapitalization.Sentences,
                            imeAction = ImeAction.Default
                        )
                    )
                    OutlinedTextField(
                        value = director,
                        onValueChange = { director = it },
                        label = { Text("Director") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions = textFieldOptions
                    )
                    OutlinedTextField(
                        value = production,
                        onValueChange = { production = it },
                        label = { Text("Production") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions = textFieldOptions.copy(imeAction = ImeAction.Done)
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            onCreate(filmTitle, genre, description, director, production)
                        },
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Text("Create", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
// ─── Project Detail Screen ────────────────────────────────────────────────────

@Composable
fun ProjectDetailScreen(
    project: ProjectEntity,
    onModuleSelected: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {

        // ── PROJECT DETAILS section ────────────────────────────────────────────
        ProfileSection(title = "PROJECT DETAILS") {
            ProfileField(
                label = "Film Title",
                value = project.filmTitle,
                enabled = false,
                onValueChange = {}
            )
            ProfileField(
                label = "Genre",
                value = project.genre,
                enabled = false,
                onValueChange = {}
            )
            // Description is multi-line — use OutlinedTextField directly
            OutlinedTextField(
                value = project.description,
                onValueChange = {},
                label = { Text("Description") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                enabled = false,
                minLines = 2,
                maxLines = 5,
                colors = OutlinedTextFieldDefaults.colors(
                    disabledTextColor = MaterialTheme.colorScheme.onSurface,
                    disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    disabledBorderColor = MaterialTheme.colorScheme.outline
                )
            )
            ProfileField(
                label = "Director",
                value = project.director,
                enabled = false,
                onValueChange = {}
            )
            ProfileField(
                label = "Production",
                value = project.production,
                enabled = false,
                onValueChange = {}
            )
        }

        // ── PROJECT MODULES section ────────────────────────────────────────────
        ProfileSection(title = "PROJECT MODULES") {
            Spacer(modifier = Modifier.height(8.dp))

            val modules = listOf(
                ProjectModule("Script Vault",  Icons.Filled.Description),
                ProjectModule("Schedule",      Icons.Filled.CalendarMonth),
                ProjectModule("Finance",       Icons.Filled.AttachMoney),
                ProjectModule("Logistics",     Icons.Filled.LocalShipping),
                ProjectModule("Location",      Icons.Filled.LocationOn)
            )

            val rows = modules.chunked(2)
            rows.forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowItems.forEach { module ->
                        ProjectModuleTile(
                            module    = module,
                            modifier  = Modifier.weight(1f),
                            onClick   = { onModuleSelected(module.name) }
                        )
                    }
                    if (rowItems.size < 2) Spacer(modifier = Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}

// ─── Module tile data ─────────────────────────────────────────────────────────

private data class ProjectModule(val name: String, val icon: ImageVector)

// ─── Module tile composable ───────────────────────────────────────────────────

@Composable
private fun ProjectModuleTile(
    module: ProjectModule,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    Card(
        modifier = modifier
            .aspectRatio(1.6f)
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = androidx.compose.foundation.BorderStroke(
            width = 1.5.dp,
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
        ),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = module.icon,
                contentDescription = module.name,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = module.name,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}