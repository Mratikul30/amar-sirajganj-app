package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.Train
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.TransportMode
import com.example.ui.components.DirectorySkeletonList
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.TransportScheduleCard
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.state.DirectoryUiState
import com.example.ui.state.ReviewTarget

@Composable
fun TransportScreen(
    uiState: DirectoryUiState,
    onSelectTransportMode: (TransportMode?) -> Unit,
    onCall: (String) -> Unit,
    onOpenReviews: (ReviewTarget) -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalAppStrings.current

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "transport_header") {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = s.transportBannerTitle,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = s.transportBannerBody,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                    )
                }
            }
        }

        item(key = "mode_filters") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = uiState.selectedTransportMode == null,
                    onClick = { onSelectTransportMode(null) },
                    label = { Text(s.allRoutes) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("transport_filter_all")
                )
                FilterChip(
                    selected = uiState.selectedTransportMode == TransportMode.TRAIN,
                    onClick = { onSelectTransportMode(TransportMode.TRAIN) },
                    leadingIcon = { Icon(Icons.Rounded.Train, contentDescription = null) },
                    label = { Text(s.transportModeLabel(TransportMode.TRAIN)) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("transport_filter_train")
                )
                FilterChip(
                    selected = uiState.selectedTransportMode == TransportMode.BUS,
                    onClick = { onSelectTransportMode(TransportMode.BUS) },
                    leadingIcon = { Icon(Icons.Rounded.DirectionsBus, contentDescription = null) },
                    label = { Text(s.transportModeLabel(TransportMode.BUS)) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("transport_filter_bus")
                )
            }
        }

        if (uiState.isLoading) {
            item(key = "skeleton") { DirectorySkeletonList(count = 4) }
        } else if (uiState.filteredTransportSchedules.isEmpty()) {
            item(key = "empty") { EmptyStateCard() }
        } else {
            items(uiState.filteredTransportSchedules, key = { it.id }) { schedule ->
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

        item(key = "bottom_spacer") { Spacer(modifier = Modifier.height(12.dp)) }
    }
}
