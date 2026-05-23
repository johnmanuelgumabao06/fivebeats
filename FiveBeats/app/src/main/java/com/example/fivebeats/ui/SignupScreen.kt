package com.example.fivebeats.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.*

// ─── In-memory account + profile store ───────────────────────────────────────

object SignUpStore {
    // Credentials
    var gmail:      String  = ""
    var password:   String  = ""
    var hasAccount: Boolean = false

    // Personal
    var lastName:      String = ""
    var firstName:     String = ""
    var middleName:    String = ""
    var nameExtension: String = ""
    var birthdate:     String = ""

    // Contact
    var contactNumber: String = ""
    var homeAddress:   String = ""

    // Credentials (profile)
    var affiliations:  String = ""
    var experiences:   List<ExperienceUiState> = emptyList()
}

// ─── Shared keyboard options ──────────────────────────────────────────────────

val DefaultKeyboardOptions = KeyboardOptions(
    capitalization = KeyboardCapitalization.None,
    keyboardType   = KeyboardType.Text,
    imeAction      = ImeAction.Next
)

// ─── Sign-Up Screen ───────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignupScreen(onNavigateToLogin: () -> Unit) {
    var currentStep by remember { mutableIntStateOf(1) }
    val totalSteps = 5

    // ── Form state — Personal ────────────────────────────────────────────────
    var lastName      by remember { mutableStateOf("") }
    var firstName     by remember { mutableStateOf("") }
    var middleName    by remember { mutableStateOf("") }   // optional
    var nameExtension by remember { mutableStateOf("") }   // optional
    var birthdate     by remember { mutableStateOf("") }

    // ── Form state — Contact ─────────────────────────────────────────────────
    var gmail         by remember { mutableStateOf("") }
    var contactNumber by remember { mutableStateOf("") }
    var homeAddress   by remember { mutableStateOf("") }

    // ── Form state — Credentials (both optional) ─────────────────────────────
    var affiliations by remember { mutableStateOf("") }
    val experiences  = remember { mutableStateListOf<ExperienceUiState>() }

    // ── Form state — Password ────────────────────────────────────────────────
    var password        by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    // ── Show-validation flag: only validate after first Next attempt ──────────
    var attemptedNext by remember { mutableStateOf(false) }

    // ── Per-step validation ───────────────────────────────────────────────────
    fun isStepValid(step: Int): Boolean = when (step) {
        1 -> lastName.isNotBlank() && firstName.isNotBlank() && birthdate.isNotBlank()
        2 -> gmail.isNotBlank() && contactNumber.isNotBlank() && homeAddress.isNotBlank()
        3 -> true   // entirely optional
        4 -> password.length >= 6 && password == confirmPassword
        5 -> true   // review only
        else -> true
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text       = "SIGN UP",
            style      = MaterialTheme.typography.headlineMedium,
            color      = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(16.dp))

        LinearProgressIndicator(
            progress    = { currentStep.toFloat() / totalSteps },
            modifier    = Modifier.fillMaxWidth().height(8.dp),
            color       = MaterialTheme.colorScheme.primary,
            trackColor  = MaterialTheme.colorScheme.surfaceVariant,
        )
        Text(
            text      = "STEP $currentStep OUT OF $totalSteps",
            style     = MaterialTheme.typography.labelSmall,
            fontStyle = FontStyle.Italic,
            modifier  = Modifier.padding(top = 4.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            when (currentStep) {
                1 -> PersonalDetailsStep(
                    lastName, { lastName = it },
                    firstName, { firstName = it },
                    middleName, { middleName = it },
                    nameExtension, { nameExtension = it },
                    birthdate, { birthdate = it },
                    showErrors = attemptedNext
                )
                2 -> ContactDetailsStep(
                    gmail, { gmail = it },
                    contactNumber, { contactNumber = it },
                    homeAddress, { homeAddress = it },
                    showErrors = attemptedNext
                )
                3 -> CredentialsStep(
                    affiliations, { affiliations = it },
                    experiences
                )
                4 -> PasswordStep(
                    password, { password = it },
                    confirmPassword, { confirmPassword = it },
                    showErrors = attemptedNext
                )
                5 -> ReviewStep(
                    lastName, firstName, middleName, nameExtension, birthdate,
                    gmail, contactNumber, homeAddress,
                    affiliations, experiences
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier              = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            if (currentStep > 1) {
                OutlinedButton(
                    onClick  = { currentStep--; attemptedNext = false },
                    modifier = Modifier.weight(1f)
                ) { Text("Back") }
                Spacer(modifier = Modifier.width(8.dp))
            }

            Button(
                onClick = {
                    attemptedNext = true
                    if (isStepValid(currentStep)) {
                        attemptedNext = false
                        if (currentStep < totalSteps) {
                            currentStep++
                        } else {
                            // Persist full profile to store so ProfileViewModel can seed the DB
                            SignUpStore.gmail         = gmail
                            SignUpStore.password      = password
                            SignUpStore.lastName       = lastName
                            SignUpStore.firstName      = firstName
                            SignUpStore.middleName     = middleName
                            SignUpStore.nameExtension  = nameExtension
                            SignUpStore.birthdate      = birthdate
                            SignUpStore.contactNumber  = contactNumber
                            SignUpStore.homeAddress    = homeAddress
                            SignUpStore.affiliations   = affiliations
                            SignUpStore.experiences    = experiences.toList()
                            SignUpStore.hasAccount     = true
                            onNavigateToLogin()
                        }
                    }
                },
                modifier = Modifier.weight(1f)
            ) {
                Text(if (currentStep == totalSteps) "Finish" else "Next")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        HorizontalDivider()
        Spacer(modifier = Modifier.height(16.dp))

        Text(text = "Already have an account?", style = MaterialTheme.typography.bodySmall)
        OutlinedButton(
            onClick  = onNavigateToLogin,
            modifier = Modifier.fillMaxWidth(),
            border   = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
            shape    = MaterialTheme.shapes.medium
        ) {
            Text("LOG IN", fontWeight = FontWeight.Bold)
        }
    }
}

// ─── Step 4: Password ────────────────────────────────────────────────────────

@Composable
fun PasswordStep(
    password: String,              onPasswordChange: (String) -> Unit,
    confirmPassword: String,       onConfirmPasswordChange: (String) -> Unit,
    showErrors: Boolean = false
) {
    var passwordVisible        by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }

    val passwordTooShort  = showErrors && password.length < 6
    val passwordsMatch    = confirmPassword.isEmpty() || password == confirmPassword
    val confirmMismatch   = showErrors && confirmPassword.isNotEmpty() && !passwordsMatch

    Column(modifier = Modifier.fillMaxWidth()) {
        Text("PASSWORD", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            "Create a secure password (min 6 characters).",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value               = password,
            onValueChange       = onPasswordChange,
            label               = { Text("Password *") },
            modifier            = Modifier.fillMaxWidth(),
            isError             = passwordTooShort,
            supportingText      = if (passwordTooShort) {
                { Text("Password must be at least 6 characters", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            } else null,
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions     = DefaultKeyboardOptions.copy(keyboardType = KeyboardType.Password, imeAction = ImeAction.Next),
            trailingIcon        = {
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(
                        imageVector        = if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                        contentDescription = if (passwordVisible) "Hide password" else "Show password"
                    )
                }
            },
            singleLine          = true
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value               = confirmPassword,
            onValueChange       = onConfirmPasswordChange,
            label               = { Text("Confirm Password *") },
            modifier            = Modifier.fillMaxWidth(),
            isError             = confirmMismatch,
            supportingText      = if (confirmMismatch) {
                { Text("Passwords do not match", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            } else null,
            visualTransformation = if (confirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions     = DefaultKeyboardOptions.copy(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
            trailingIcon        = {
                IconButton(onClick = { confirmPasswordVisible = !confirmPasswordVisible }) {
                    Icon(
                        imageVector        = if (confirmPasswordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                        contentDescription = if (confirmPasswordVisible) "Hide password" else "Show password"
                    )
                }
            },
            singleLine          = true
        )
    }
}

// ─── Step 1: Personal Details ────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PersonalDetailsStep(
    lastName: String,       onLastNameChange: (String) -> Unit,
    firstName: String,      onFirstNameChange: (String) -> Unit,
    middleName: String,     onMiddleNameChange: (String) -> Unit,
    nameExtension: String,  onNameExtensionChange: (String) -> Unit,
    birthdate: String,      onBirthdateChange: (String) -> Unit,
    showErrors: Boolean = false
) {
    var showDatePicker  by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState()

    val lastNameError  = showErrors && lastName.isBlank()
    val firstNameError = showErrors && firstName.isBlank()
    val birthdateError = showErrors && birthdate.isBlank()

    if (showDatePicker) {
        key("date-picker-dialog") {
            DatePickerDialog(
                onDismissRequest = { showDatePicker = false },
                confirmButton    = {
                    TextButton(onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
                            cal.timeInMillis = millis
                            val sdf = SimpleDateFormat("MM/dd/yyyy", Locale.US)
                            sdf.timeZone = TimeZone.getTimeZone("UTC")
                            onBirthdateChange(sdf.format(cal.time))
                        }
                        showDatePicker = false
                    }) { Text("OK") }
                },
                dismissButton    = {
                    TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
                }
            ) { DatePicker(state = datePickerState) }
        }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Text("PERSONAL DETAILS", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value          = lastName,
            onValueChange  = onLastNameChange,
            label          = { Text("Last Name *") },
            modifier       = Modifier.fillMaxWidth(),
            isError        = lastNameError,
            supportingText = if (lastNameError) {
                { Text("Last name is required", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            } else null,
            keyboardOptions = DefaultKeyboardOptions
        )
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value          = firstName,
            onValueChange  = onFirstNameChange,
            label          = { Text("First Name *") },
            modifier       = Modifier.fillMaxWidth(),
            isError        = firstNameError,
            supportingText = if (firstNameError) {
                { Text("First name is required", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            } else null,
            keyboardOptions = DefaultKeyboardOptions
        )
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value           = middleName,
            onValueChange   = onMiddleNameChange,
            label           = { Text("Middle Name (Optional)") },
            modifier        = Modifier.fillMaxWidth(),
            keyboardOptions = DefaultKeyboardOptions
        )
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value           = nameExtension,
            onValueChange   = onNameExtensionChange,
            label           = { Text("Name Extension (Optional)") },
            modifier        = Modifier.fillMaxWidth(),
            keyboardOptions = DefaultKeyboardOptions
        )
        Spacer(modifier = Modifier.height(8.dp))

        // Birthdate — tappable date picker
        OutlinedTextField(
            value         = birthdate,
            onValueChange = { },
            label         = { Text("Birthdate *") },
            modifier      = Modifier
                .fillMaxWidth()
                .clickable { showDatePicker = true },
            readOnly      = true,
            enabled       = false,
            isError       = birthdateError,
            supportingText = if (birthdateError) {
                { Text("Birthdate is required", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            } else null,
            trailingIcon  = {
                IconButton(onClick = { showDatePicker = true }) {
                    Icon(Icons.Default.CalendarToday, contentDescription = "Select Date")
                }
            },
            colors        = OutlinedTextFieldDefaults.colors(
                disabledTextColor          = if (birthdateError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                disabledLabelColor         = if (birthdateError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                disabledBorderColor        = if (birthdateError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outline,
                disabledTrailingIconColor  = MaterialTheme.colorScheme.onSurfaceVariant
            )
        )
    }
}

// ─── Step 2: Contact Details ─────────────────────────────────────────────────

@Composable
fun ContactDetailsStep(
    gmail: String,          onGmailChange: (String) -> Unit,
    contactNumber: String,  onContactNumberChange: (String) -> Unit,
    homeAddress: String,    onHomeAddressChange: (String) -> Unit,
    showErrors: Boolean = false
) {
    val gmailError         = showErrors && gmail.isBlank()
    val contactError       = showErrors && contactNumber.isBlank()
    val homeAddressError   = showErrors && homeAddress.isBlank()

    Column(modifier = Modifier.fillMaxWidth()) {
        Text("CONTACT DETAILS", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value          = gmail,
            onValueChange  = onGmailChange,
            label          = { Text("Gmail Account *") },
            modifier       = Modifier.fillMaxWidth(),
            isError        = gmailError,
            supportingText = if (gmailError) {
                { Text("Gmail is required", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            } else null,
            keyboardOptions = DefaultKeyboardOptions.copy(keyboardType = KeyboardType.Email)
        )
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value          = contactNumber,
            onValueChange  = onContactNumberChange,
            label          = { Text("Contact Number *") },
            modifier       = Modifier.fillMaxWidth(),
            isError        = contactError,
            supportingText = if (contactError) {
                { Text("Contact number is required", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            } else null,
            keyboardOptions = DefaultKeyboardOptions.copy(keyboardType = KeyboardType.Phone)
        )
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value          = homeAddress,
            onValueChange  = onHomeAddressChange,
            label          = { Text("Home Address *") },
            modifier       = Modifier.fillMaxWidth(),
            isError        = homeAddressError,
            supportingText = if (homeAddressError) {
                { Text("Home address is required", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            } else null,
            keyboardOptions = DefaultKeyboardOptions
        )
    }
}

// ─── Step 3: Credentials (entirely optional) ─────────────────────────────────

@Composable
fun CredentialsStep(
    affiliations: String, onAffiliationsChange: (String) -> Unit,
    experiences: MutableList<ExperienceUiState>
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text("CREDENTIALS", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            "All fields in this step are optional.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value           = affiliations,
            onValueChange   = onAffiliationsChange,
            label           = { Text("Affiliations (Optional)") },
            modifier        = Modifier.fillMaxWidth(),
            keyboardOptions = DefaultKeyboardOptions
        )
        Spacer(modifier = Modifier.height(16.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Experience (Optional)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.weight(1f))
            IconButton(onClick = { experiences.add(ExperienceUiState()) }) {
                Icon(Icons.Default.Add, contentDescription = "Add Experience")
            }
        }

        experiences.forEachIndexed { index, exp ->
            ExperienceItem(
                experience = exp,
                onUpdate   = { updatedExp -> experiences[index] = updatedExp },
                onRemove   = { experiences.removeAt(index) }
            )
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
fun ExperienceItem(
    experience: ExperienceUiState,
    enabled:    Boolean = true,
    onUpdate:   (ExperienceUiState) -> Unit,
    onRemove:   () -> Unit
) {
    val disabledColors = OutlinedTextFieldDefaults.colors(
        disabledTextColor   = MaterialTheme.colorScheme.onSurface,
        disabledLabelColor  = MaterialTheme.colorScheme.onSurfaceVariant,
        disabledBorderColor = MaterialTheme.colorScheme.outline
    )
    Card(modifier = Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(2.dp)) {
        Column(modifier = Modifier.padding(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Entry", style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(start = 8.dp))
                Spacer(modifier = Modifier.weight(1f))
                if (enabled) {
                    IconButton(onClick = onRemove) {
                        Icon(Icons.Default.Delete, contentDescription = "Remove", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
            OutlinedTextField(value = experience.title,      onValueChange = { onUpdate(experience.copy(title = it)) },      label = { Text("Film Title (Optional)") },       modifier = Modifier.fillMaxWidth(), enabled = enabled, keyboardOptions = DefaultKeyboardOptions, textStyle = MaterialTheme.typography.bodySmall, colors = if (!enabled) disabledColors else OutlinedTextFieldDefaults.colors())
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedTextField(value = experience.date,       onValueChange = { onUpdate(experience.copy(date = it)) },       label = { Text("Date Released (Optional)") },    modifier = Modifier.fillMaxWidth(), enabled = enabled, keyboardOptions = DefaultKeyboardOptions, textStyle = MaterialTheme.typography.bodySmall, colors = if (!enabled) disabledColors else OutlinedTextFieldDefaults.colors())
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedTextField(value = experience.director,   onValueChange = { onUpdate(experience.copy(director = it)) },   label = { Text("Director (Optional)") },         modifier = Modifier.fillMaxWidth(), enabled = enabled, keyboardOptions = DefaultKeyboardOptions, textStyle = MaterialTheme.typography.bodySmall, colors = if (!enabled) disabledColors else OutlinedTextFieldDefaults.colors())
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedTextField(value = experience.production, onValueChange = { onUpdate(experience.copy(production = it)) }, label = { Text("Production Name (Optional)") },  modifier = Modifier.fillMaxWidth(), enabled = enabled, keyboardOptions = DefaultKeyboardOptions, textStyle = MaterialTheme.typography.bodySmall, colors = if (!enabled) disabledColors else OutlinedTextFieldDefaults.colors())
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedTextField(value = experience.role,       onValueChange = { onUpdate(experience.copy(role = it)) },       label = { Text("Role (Optional)") },             modifier = Modifier.fillMaxWidth(), enabled = enabled, keyboardOptions = DefaultKeyboardOptions, textStyle = MaterialTheme.typography.bodySmall, colors = if (!enabled) disabledColors else OutlinedTextFieldDefaults.colors())
        }
    }
}

// ─── Step 5: Review ──────────────────────────────────────────────────────────

@Composable
fun ReviewStep(
    lastName: String, firstName: String, middleName: String, nameExtension: String, birthdate: String,
    gmail: String, contactNumber: String, homeAddress: String,
    affiliations: String, experiences: List<ExperienceUiState>
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text("REVIEW YOUR DETAILS", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(16.dp))

        ReviewSection("Personal Details") {
            ReviewItem("Last Name",       lastName)
            ReviewItem("First Name",      firstName)
            ReviewItem("Middle Name",     middleName)
            ReviewItem("Name Extension",  nameExtension)
            ReviewItem("Birthdate",       birthdate)
        }

        Spacer(modifier = Modifier.height(16.dp))

        ReviewSection("Contact Details") {
            ReviewItem("Gmail",          gmail)
            ReviewItem("Contact Number", contactNumber)
            ReviewItem("Home Address",   homeAddress)
        }

        Spacer(modifier = Modifier.height(16.dp))

        ReviewSection("Credentials") {
            ReviewItem("Affiliations", affiliations.ifBlank { "None" })
            if (experiences.isEmpty()) {
                ReviewItem("Experience", "None")
            } else {
                experiences.forEachIndexed { index, exp ->
                    Text(
                        "Experience Entry ${index + 1}",
                        style      = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        modifier   = Modifier.padding(top = 8.dp, start = 8.dp)
                    )
                    ReviewItem("Film Title",    exp.title)
                    ReviewItem("Date Released", exp.date)
                    ReviewItem("Director",      exp.director)
                    ReviewItem("Production",    exp.production)
                    ReviewItem("Role",          exp.role)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        ReviewSection("Password") {
            ReviewItem("Password", "••••••••")
        }
    }
}

@Composable
fun ReviewSection(title: String, content: @Composable () -> Unit) {
    Column {
        Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
        content()
    }
}

@Composable
fun ReviewItem(label: String, value: String) {
    Row(modifier = Modifier.padding(start = 8.dp, top = 2.dp, bottom = 2.dp)) {
        Text("$label: ", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
        Text(value.ifBlank { "Not specified" }, style = MaterialTheme.typography.bodySmall)
    }
}