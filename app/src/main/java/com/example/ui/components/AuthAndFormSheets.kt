package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.model.BloodDonor
import com.example.data.model.SirajganjConstants
import com.example.data.model.SubmissionCategory
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.EmergencyRed
import com.example.ui.theme.EmergencyRedSoft
import com.example.ui.theme.HeritageAmber
import com.example.ui.theme.HeritageAmberSoft

@Composable
fun AuthDialog(
    isLiveBackend: Boolean,
    isLoading: Boolean,
    errorMessage: String?,
    onDismiss: () -> Unit,
    onSignInEmail: (String, String) -> Unit,
    onSignUpEmail: (String, String, String) -> Unit,
    onGoogleOAuthClick: () -> Unit
) {
    val s = LocalAppStrings.current
    var selectedTab by remember { mutableStateOf(0) }
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (selectedTab == 0) s.authLoginTitle else s.authSignupTitle,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close")
                    }
                }

                TabRow(selectedTabIndex = selectedTab) {
                    Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text(s.authLoginTab) })
                    Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text(s.authSignupTab) })
                }

                if (selectedTab == 1) {
                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it },
                        label = { Text(s.fullNameLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text(s.emailLabel) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier.fillMaxWidth().testTag("auth_email_input")
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text(s.passwordLabel) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth().testTag("auth_password_input")
                )

                if (!errorMessage.isNullOrBlank()) {
                    Surface(shape = RoundedCornerShape(10.dp), color = EmergencyRedSoft, modifier = Modifier.fillMaxWidth()) {
                        Text(text = errorMessage, style = MaterialTheme.typography.bodySmall, color = EmergencyRed, modifier = Modifier.padding(10.dp))
                    }
                }

                Button(
                    onClick = {
                        if (selectedTab == 0) onSignInEmail(email, password)
                        else onSignUpEmail(fullName, email, password)
                    },
                    enabled = !isLoading && isLiveBackend,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp).testTag("auth_submit_button")
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    } else {
                        Text(if (selectedTab == 0) s.emailLoginButton else s.createAccountButton)
                    }
                }

                if (isLiveBackend) {
                    OutlinedButton(
                        onClick = onGoogleOAuthClick,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("auth_google_button")
                    ) {
                        Text(s.googleContinueButton)
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = HeritageAmberSoft,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Info,
                                contentDescription = null,
                                tint = HeritageAmber,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = s.supabaseNotConnectedHint,
                                style = MaterialTheme.typography.bodySmall,
                                color = HeritageAmber
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DonorFormSheet(
    existingDonor: BloodDonor?,
    defaultName: String,
    defaultUpazila: String,
    onDismiss: () -> Unit,
    onSave: (
        name: String,
        bloodGroup: String,
        upazila: String,
        phone: String,
        lastDonatedDate: String,
        isAvailable: Boolean
    ) -> Unit
) {
    val s = LocalAppStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember { mutableStateOf(existingDonor?.name ?: defaultName) }
    var bloodGroup by remember { mutableStateOf(existingDonor?.bloodGroup ?: "O+") }
    var upazila by remember {
        mutableStateOf(
            existingDonor?.upazila
                ?: if (defaultUpazila == SirajganjConstants.ALL_UPAZILAS) "সিরাজগঞ্জ সদর" else defaultUpazila
        )
    }
    var phone by remember { mutableStateOf(existingDonor?.phone ?: "") }
    var lastDonated by remember { mutableStateOf(existingDonor?.lastDonatedDate ?: "") }
    var isAvailable by remember { mutableStateOf(existingDonor?.isAvailable ?: true) }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (existingDonor != null) s.donorFormUpdateTitle else s.donorFormNewTitle,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(s.fullNameLabel) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Text(text = s.donorBloodGroupLabel, style = MaterialTheme.typography.labelLarge)
            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SirajganjConstants.BLOOD_GROUPS_ONLY.forEach { group ->
                    FilterChip(
                        selected = bloodGroup == group,
                        onClick = { bloodGroup = group },
                        label = { Text(group, fontWeight = FontWeight.Bold) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }

            Text(text = s.upazilaLabel, style = MaterialTheme.typography.labelLarge)
            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SirajganjConstants.UPAZILAS_ONLY.forEach { item ->
                    FilterChip(
                        selected = upazila == item,
                        onClick = { upazila = item },
                        label = { Text(s.upazilaName(item)) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }

            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text(s.servicePhoneLabel) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = lastDonated,
                onValueChange = { lastDonated = it },
                label = { Text(s.donorLastDateLabel) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Text(text = s.donorAvailableSwitch, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                Switch(checked = isAvailable, onCheckedChange = { isAvailable = it })
            }

            Button(
                onClick = { onSave(name, bloodGroup, upazila, phone, lastDonated, isAvailable) },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = EmergencyRed),
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("save_donor_button")
            ) {
                Icon(Icons.Rounded.VolunteerActivism, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(s.saveButton)
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubmitServiceSheet(
    isAdmin: Boolean,
    defaultUpazila: String,
    onDismiss: () -> Unit,
    onSubmit: (
        category: SubmissionCategory,
        title: String,
        subtitle: String,
        phone: String,
        upazila: String,
        addressOrTime: String
    ) -> Unit
) {
    val s = LocalAppStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    // Emergency numbers are strictly editable by admins only
    val allowedCategories = remember(isAdmin) {
        if (isAdmin) SubmissionCategory.entries
        else SubmissionCategory.entries.filter { it != SubmissionCategory.EMERGENCY }
    }
    var category by remember { mutableStateOf(SubmissionCategory.HEALTH) }
    var title by remember { mutableStateOf("") }
    var subtitle by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var upazila by remember {
        mutableStateOf(
            if (defaultUpazila == SirajganjConstants.ALL_UPAZILAS) "সিরাজগঞ্জ সদর" else defaultUpazila
        )
    }
    var addressOrTime by remember { mutableStateOf("") }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (isAdmin) s.submitServiceTitleAdmin else s.submitServiceTitleUser,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(Icons.Rounded.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                    Text(
                        text = if (isAdmin) s.submitServiceTitleAdmin else "${s.instantPublishNote} ${s.adminOnlyEmergencyNote}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            Text(text = s.categoryLabel, style = MaterialTheme.typography.labelLarge)
            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                allowedCategories.forEach { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = cat },
                        label = { Text(s.submissionCategoryLabel(cat)) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text(s.serviceNameLabel) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = subtitle,
                onValueChange = { subtitle = it },
                label = { Text(s.serviceSubtitleLabel) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text(s.servicePhoneLabel) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Text(text = s.upazilaLabel, style = MaterialTheme.typography.labelLarge)
            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SirajganjConstants.UPAZILAS_ONLY.forEach { item ->
                    FilterChip(
                        selected = upazila == item,
                        onClick = { upazila = item },
                        label = { Text(s.upazilaName(item)) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }

            OutlinedTextField(
                value = addressOrTime,
                onValueChange = { addressOrTime = it },
                label = { Text(s.serviceAddressLabel) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = { onSubmit(category, title, subtitle, phone, upazila, addressOrTime) },
                enabled = title.isNotBlank() && phone.isNotBlank(),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("submit_service_confirm_button")
            ) {
                Text(s.publishNowButton)
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
