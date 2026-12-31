package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.ChatPartnerTarget
import com.example.data.model.SirajganjConstants
import com.example.ui.components.BloodDonorCard
import com.example.ui.components.DirectorySkeletonList
import com.example.ui.components.EmptyStateCard
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.state.DirectoryUiState
import com.example.ui.theme.EmergencyRed
import com.example.ui.theme.EmergencyRedSoft

@Composable
fun BloodDonorScreen(
    uiState: DirectoryUiState,
    onSelectBloodGroup: (String) -> Unit,
    onToggleAvailableOnly: () -> Unit,
    onBecomeDonor: () -> Unit,
    onCall: (String) -> Unit,
    onWhatsAppDonor: (com.example.data.model.BloodDonor) -> Unit = {},
    onShareDonor: (com.example.data.model.BloodDonor) -> Unit = {},
    onMessageDonor: (ChatPartnerTarget) -> Unit = {},
    onDeleteDonor: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalAppStrings.current

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "blood_header_card") {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = EmergencyRedSoft,
                border = BorderStroke(1.dp, EmergencyRed.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = s.donorBannerTitle,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = EmergencyRed
                    )
                    Text(
                        text = s.donorBannerBody,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF1E293B)
                    )
                    Button(
                        onClick = onBecomeDonor,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmergencyRed),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                            .testTag("blood_tab_register_donor_button")
                    ) {
                        Icon(Icons.Rounded.VolunteerActivism, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (uiState.myDonorProfile != null) s.updateDonor else s.becomeDonor,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        item(key = "group_filters") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SirajganjConstants.BLOOD_GROUPS.forEach { group ->
                    val selected = uiState.selectedBloodGroup == group
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectBloodGroup(group) },
                        label = { Text(s.bloodGroupLabel(group), fontWeight = FontWeight.Bold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmergencyRed,
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("blood_group_chip_$group")
                    )
                }
            }
        }

        item(key = "available_toggle") {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = s.onlyAvailableDonors,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Switch(
                        checked = uiState.onlyAvailableDonors,
                        onCheckedChange = { onToggleAvailableOnly() },
                        modifier = Modifier.testTag("available_donors_switch")
                    )
                }
            }
        }

        if (uiState.isLoading) {
            item(key = "skeleton") { DirectorySkeletonList(count = 4) }
        } else if (uiState.filteredBloodDonors.isEmpty()) {
            item(key = "empty") {
                EmptyStateCard(title = s.emptyDonorTitle, subtitle = s.emptyDonorSubtitle)
            }
        } else {
            items(uiState.filteredBloodDonors, key = { it.id }) { donor ->
                val isOfficialDonor = uiState.isOfficialDonor(donor)
                val donorUserId = donor.userId?.takeIf { !isOfficialDonor && it.isNotBlank() && it != uiState.session?.id }
                BloodDonorCard(
                    donor = donor,
                    isOfficial = isOfficialDonor,
                    onCall = onCall,
                    onWhatsApp = if (isOfficialDonor) {
                        { onWhatsAppDonor(donor) }
                    } else null,
                    onMessage = donorUserId?.let { uid ->
                        {
                            onMessageDonor(
                                ChatPartnerTarget(
                                    userId = uid,
                                    name = donor.name,
                                    avatarUrl = uiState.avatarUrlFor(uid),
                                    isBloodContext = true
                                )
                            )
                        }
                    },
                    onShare = { onShareDonor(donor) },
                    showAdminDelete = uiState.isAdmin,
                    onDelete = { onDeleteDonor(donor.id) }
                )
            }
        }

        item(key = "bottom_spacer") { Spacer(modifier = Modifier.height(12.dp)) }
    }
}
