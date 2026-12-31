package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.Bloodtype
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.Emergency
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Landscape
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.EmergencyType
import com.example.data.model.HealthType
import com.example.data.model.HomeModuleTab
import com.example.data.model.MatchStatus
import com.example.data.model.SirajganjConstants
import com.example.data.model.SportType
import com.example.data.model.SportsEvent
import com.example.data.model.TransportMode
import com.example.ui.components.BloodDonorCard
import com.example.ui.components.DirectorySkeletonList
import com.example.ui.components.EmergencyServiceCard
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.HealthServiceCard
import com.example.ui.components.HeritagePlaceCard
import com.example.ui.components.HeroCarousel
import com.example.ui.components.NationalHotlineRow
import com.example.ui.components.NoticesBannerSection
import com.example.ui.components.SportsMatchCard
import com.example.ui.components.TransportScheduleCard
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.state.DirectoryUiState
import com.example.ui.state.ReviewTarget
import com.example.ui.theme.EmergencyRed

@Composable
fun HomeScreen(
    uiState: DirectoryUiState,
    onSelectHomeTab: (HomeModuleTab) -> Unit,
    onSelectEmergencyType: (EmergencyType?) -> Unit,
    onSelectHealthType: (HealthType?) -> Unit,
    onSelectBloodGroup: (String) -> Unit,
    onSelectTransportMode: (TransportMode?) -> Unit,
    onSelectSportType: (SportType?) -> Unit,
    onSelectMatchStatus: (MatchStatus?) -> Unit,
    onAddSportsEvent: () -> Unit,
    onEditSportsEvent: (SportsEvent) -> Unit,
    onDeleteSportsEvent: (String) -> Unit,
    onCall: (String) -> Unit,
    onWhatsAppDonor: (com.example.data.model.BloodDonor) -> Unit = {},
    onShareDonor: (com.example.data.model.BloodDonor) -> Unit = {},
    onShareSportsEvent: (SportsEvent) -> Unit = {},
    onMessageDonor: (com.example.data.model.ChatPartnerTarget) -> Unit = {},
    onOpenMap: (String) -> Unit,
    onOpenReviews: (ReviewTarget) -> Unit,
    onBecomeDonor: () -> Unit,
    onSubmitService: () -> Unit,
    onDeleteEmergency: (String) -> Unit,
    onDeleteHealth: (String) -> Unit,
    onDeleteDonor: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalAppStrings.current

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "hero_carousel") {
            HeroCarousel(
                slides = uiState.activeHeroSlides,
                selectedUpazilaLabel = s.upazilaName(uiState.selectedUpazila),
                emergencyCount = uiState.emergencyServices.size,
                healthCount = uiState.healthServices.size,
                donorCount = uiState.bloodDonors.count { it.isAvailable },
                emergencySuffix = if (s.language == com.example.ui.i18n.AppLanguage.BN) "জরুরি" else "Emergency",
                healthSuffix = if (s.language == com.example.ui.i18n.AppLanguage.BN) "চিকিৎসা" else "Health",
                donorSuffix = if (s.language == com.example.ui.i18n.AppLanguage.BN) "ডোনার" else "Donors",
                onSlideClick = onOpenMap
            )
        }

        if (uiState.notices.isNotEmpty()) {
            item(key = "active_notices") {
                NoticesBannerSection(
                    notices = uiState.notices,
                    onOpenLink = onOpenMap
                )
            }
        }

        // Core Module Tabs
        item(key = "module_tabs") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HomeModuleTab.entries.forEach { tab ->
                    val selected = tab == uiState.selectedHomeTab
                    val icon = when (tab) {
                        HomeModuleTab.EMERGENCY -> Icons.Rounded.Emergency
                        HomeModuleTab.HEALTH -> Icons.Rounded.LocalHospital
                        HomeModuleTab.SPORTS -> Icons.Rounded.EmojiEvents
                        HomeModuleTab.BLOOD -> Icons.Rounded.Bloodtype
                        HomeModuleTab.TRANSPORT -> Icons.Rounded.DirectionsBus
                        HomeModuleTab.PLACES -> Icons.Rounded.Landscape
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) {
                            if (tab == HomeModuleTab.EMERGENCY) EmergencyRed else MaterialTheme.colorScheme.primary
                        } else MaterialTheme.colorScheme.surface,
                        border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSelectHomeTab(tab) }
                            .testTag("home_tab_${tab.name.lowercase()}")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = if (selected) Color.White else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = s.homeTabLabel(tab),
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        if (uiState.isLoading) {
            item(key = "skeleton") { DirectorySkeletonList(count = 4) }
        } else {
            when (uiState.selectedHomeTab) {
                HomeModuleTab.EMERGENCY -> {
                    val hotlines = uiState.emergencyServices.filter { it.isNational }
                    val localServices = uiState.filteredEmergencyServices.filterNot { it.isNational }

                    item(key = "hotline_title") {
                        Text(
                            text = s.nationalHotlineHeader,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    item(key = "hotline_row") { NationalHotlineRow(hotlines = hotlines, onCall = onCall) }
                    item(key = "em_filter_row") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = uiState.selectedEmergencyType == null,
                                onClick = { onSelectEmergencyType(null) },
                                label = { Text(s.allServices) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                            EmergencyType.entries.filter { it != EmergencyType.NATIONAL_HOTLINE }.forEach { type ->
                                FilterChip(
                                    selected = uiState.selectedEmergencyType == type,
                                    onClick = { onSelectEmergencyType(type) },
                                    label = { Text(s.emergencyTypeLabel(type)) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = EmergencyRed.copy(alpha = 0.14f),
                                        selectedLabelColor = EmergencyRed
                                    ),
                                    modifier = Modifier.heightIn(min = 48.dp)
                                )
                            }
                        }
                    }
                    if (localServices.isEmpty()) {
                        item(key = "em_empty") { EmptyStateCard() }
                    } else {
                        items(localServices, key = { it.id }) { service ->
                            EmergencyServiceCard(
                                service = service,
                                onCall = onCall,
                                showAdminDelete = uiState.isAdmin,
                                onDelete = { onDeleteEmergency(service.id) }
                            )
                        }
                    }
                }

                HomeModuleTab.HEALTH -> {
                    item(key = "hs_filter_row") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = uiState.selectedHealthType == null,
                                onClick = { onSelectHealthType(null) },
                                label = { Text(s.allHealth) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                            HealthType.entries.forEach { type ->
                                FilterChip(
                                    selected = uiState.selectedHealthType == type,
                                    onClick = { onSelectHealthType(type) },
                                    label = { Text(s.healthTypeLabel(type)) },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                )
                            }
                        }
                    }
                    val healthItems = uiState.filteredHealthServices
                    if (healthItems.isEmpty()) {
                        item(key = "hs_empty") { EmptyStateCard() }
                    } else {
                        items(healthItems, key = { it.id }) { service ->
                            val reviews = uiState.reviewsFor(service.id)
                            HealthServiceCard(
                                service = service,
                                averageRating = uiState.averageRatingFor(service.id),
                                reviewCount = reviews.size,
                                onCall = onCall,
                                onOpenReviews = {
                                    onOpenReviews(ReviewTarget(service.id, service.name, "HEALTH"))
                                },
                                showAdminDelete = uiState.isAdmin,
                                onDelete = { onDeleteHealth(service.id) }
                            )
                        }
                    }
                }

                HomeModuleTab.SPORTS -> {
                    item(key = "sports_cta_banner") {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.EmojiEvents,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = s.sportsBannerTitle,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                        Text(
                                            text = s.sportsBannerBody,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                                        )
                                    }
                                }
                                Button(
                                    onClick = onAddSportsEvent,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("home_add_sports_button")
                                ) {
                                    Icon(Icons.Rounded.AddCircleOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(s.addMatchButton)
                                }
                            }
                        }
                    }

                    item(key = "sports_type_chips") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = uiState.selectedSportType == null,
                                onClick = { onSelectSportType(null) },
                                label = { Text(s.allSports) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                            SportType.entries.forEach { type ->
                                FilterChip(
                                    selected = uiState.selectedSportType == type,
                                    onClick = { onSelectSportType(type) },
                                    label = { Text(s.sportTypeLabel(type)) },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                )
                            }
                        }
                    }

                    item(key = "sports_status_chips") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = uiState.selectedMatchStatus == null,
                                onClick = { onSelectMatchStatus(null) },
                                label = { Text(s.allStatuses) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                            MatchStatus.entries.forEach { st ->
                                FilterChip(
                                    selected = uiState.selectedMatchStatus == st,
                                    onClick = { onSelectMatchStatus(st) },
                                    label = { Text(s.matchStatusLabel(st)) },
                                    colors = if (st == MatchStatus.LIVE) {
                                        FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = EmergencyRed.copy(alpha = 0.14f),
                                            selectedLabelColor = EmergencyRed
                                        )
                                    } else FilterChipDefaults.filterChipColors(),
                                    modifier = Modifier.heightIn(min = 48.dp)
                                )
                            }
                        }
                    }

                    val matches = uiState.filteredSportsEvents
                    if (matches.isEmpty()) {
                        item(key = "sports_empty") {
                            EmptyStateCard(title = s.emptySportsTitle, subtitle = s.emptySportsSubtitle)
                        }
                    } else {
                        items(matches, key = { it.id }) { event ->
                            val canEdit = uiState.isAdmin || (uiState.session?.id == event.organizerUserId && uiState.isLoggedIn)
                            val isOfficialEvent = event.isVerified || uiState.isAdminUser(event.organizerUserId)
                            SportsMatchCard(
                                event = event,
                                isOfficial = isOfficialEvent,
                                canEdit = canEdit,
                                showAdminDelete = uiState.isAdmin,
                                onShare = { onShareSportsEvent(event) },
                                onEdit = { onEditSportsEvent(event) },
                                onDelete = { onDeleteSportsEvent(event.id) }
                            )
                        }
                    }
                }

                HomeModuleTab.BLOOD -> {
                    item(key = "blood_cta") {
                        Button(
                            onClick = onBecomeDonor,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EmergencyRed),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 50.dp)
                                .testTag("home_become_donor_button")
                        ) {
                            Icon(Icons.Rounded.VolunteerActivism, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(s.becomeDonor, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        }
                    }
                    item(key = "blood_chips") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SirajganjConstants.BLOOD_GROUPS.forEach { group ->
                                FilterChip(
                                    selected = uiState.selectedBloodGroup == group,
                                    onClick = { onSelectBloodGroup(group) },
                                    label = { Text(s.bloodGroupLabel(group), fontWeight = FontWeight.SemiBold) },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                )
                            }
                        }
                    }
                    val donors = uiState.filteredBloodDonors
                    if (donors.isEmpty()) {
                        item(key = "bd_empty") {
                            EmptyStateCard(title = s.emptyDonorTitle, subtitle = s.emptyDonorSubtitle)
                        }
                    } else {
                        items(donors, key = { it.id }) { donor ->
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
                                            com.example.data.model.ChatPartnerTarget(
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
                }

                HomeModuleTab.TRANSPORT -> {
                    item(key = "tr_filter_row") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = uiState.selectedTransportMode == null,
                                onClick = { onSelectTransportMode(null) },
                                label = { Text(s.allRoutes) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                            TransportMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = uiState.selectedTransportMode == mode,
                                    onClick = { onSelectTransportMode(mode) },
                                    label = { Text(s.transportModeLabel(mode)) },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                )
                            }
                        }
                    }
                    val schedules = uiState.filteredTransportSchedules
                    if (schedules.isEmpty()) {
                        item(key = "tr_empty") { EmptyStateCard() }
                    } else {
                        items(schedules, key = { it.id }) { schedule ->
                            val reviews = uiState.reviewsFor(schedule.id)
                            TransportScheduleCard(
                                item = schedule,
                                averageRating = uiState.averageRatingFor(schedule.id),
                                reviewCount = reviews.size,
                                onCall = onCall,
                                onOpenReviews = {
                                    onOpenReviews(ReviewTarget(schedule.id, schedule.name, "TRANSPORT"))
                                }
                            )
                        }
                    }
                }

                HomeModuleTab.PLACES -> {
                    val places = uiState.filteredHeritagePlaces
                    if (places.isEmpty()) {
                        item(key = "pl_empty") { EmptyStateCard() }
                    } else {
                        items(places, key = { it.id }) { place ->
                            val reviews = uiState.reviewsFor(place.id)
                            HeritagePlaceCard(
                                place = place,
                                averageRating = uiState.averageRatingFor(place.id),
                                reviewCount = reviews.size,
                                onOpenMap = onOpenMap,
                                onOpenReviews = {
                                    onOpenReviews(ReviewTarget(place.id, place.name, "PLACES"))
                                }
                            )
                        }
                    }
                }
            }

            item(key = "contribute_card") {
                AnimatedContent(
                    targetState = uiState.selectedHomeTab,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "contrib"
                ) { _ ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = s.contributeTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = s.contributeBody,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            OutlinedButton(
                                onClick = onSubmitService,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("home_submit_service_button")
                            ) {
                                Icon(Icons.Rounded.AddCircleOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(s.contributeButton)
                            }
                        }
                    }
                }
            }
        }

        item(key = "bottom_spacer") { Spacer(modifier = Modifier.height(12.dp)) }
    }
}
