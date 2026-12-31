package com.example.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SportsBasketball
import androidx.compose.material.icons.rounded.SportsCricket
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material.icons.rounded.SportsTennis
import androidx.compose.material.icons.rounded.SportsVolleyball
import androidx.compose.material3.Button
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
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.MatchStatus
import com.example.data.model.SirajganjConstants
import com.example.data.model.SportType
import com.example.data.model.SportsEvent
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.screens.formatCommunityDate
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.EmeraldSuccessSoft
import com.example.ui.theme.EmergencyRed
import com.example.ui.theme.EmergencyRedSoft
import com.example.ui.theme.TransportIndigo
import com.example.ui.theme.TransportIndigoSoft

private fun sportIcon(type: SportType): ImageVector = when (type) {
    SportType.FOOTBALL -> Icons.Rounded.SportsSoccer
    SportType.CRICKET -> Icons.Rounded.SportsCricket
    SportType.BADMINTON -> Icons.Rounded.SportsTennis
    SportType.VOLLEYBALL -> Icons.Rounded.SportsVolleyball
    SportType.OTHER -> Icons.Rounded.SportsBasketball
}

@Composable
fun SportsMatchCard(
    event: SportsEvent,
    isOfficial: Boolean = false,
    canEdit: Boolean,
    showAdminDelete: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onShare: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val s = LocalAppStrings.current
    val hasPoster = !event.posterUrl.isNullOrBlank() || !event.localDrawableKey.isNullOrBlank()
    val tournamentTitle = event.title.trim().takeUnless { it.equals("null", ignoreCase = true) }.orEmpty()
    val rawMatchTeams = event.matchTeams.trim().takeUnless { it.equals("null", ignoreCase = true) }.orEmpty()
    val (parsedTeamA, parsedTeamB) = remember(event.teamA, event.teamB, rawMatchTeams) {
        val a = event.teamA.trim().takeUnless { it.equals("null", ignoreCase = true) }.orEmpty()
        val b = event.teamB.trim().takeUnless { it.equals("null", ignoreCase = true) }.orEmpty()
        if (a.isNotBlank() && b.isNotBlank()) {
            a to b
        } else if (rawMatchTeams.isNotBlank()) {
            val splitMatch = Regex("\\s+(?:বনাম|v/s|V/S|vs\\.?|VS\\.?|Vs\\.?|-)\\s+")
                .split(rawMatchTeams, limit = 2)
            if (splitMatch.size == 2) {
                splitMatch[0].trim() to splitMatch[1].trim()
            } else {
                "" to ""
            }
        } else {
            "" to ""
        }
    }
    val hasBothTeams = parsedTeamA.isNotBlank() && parsedTeamB.isNotBlank()
    val displayDate = remember(event.eventDate, event.eventTime, event.matchDateTime) {
        val d = event.eventDate.trim().takeUnless { it.equals("null", ignoreCase = true) }.orEmpty()
            .let { if (it.isNotBlank()) formatCommunityDate(it) else "" }
        val t = event.eventTime.trim().takeUnless { it.equals("null", ignoreCase = true) }.orEmpty()
        val combined = listOf(d, t).filter { it.isNotBlank() }.joinToString(" • ")
        combined.ifBlank { formatCommunityDate(event.matchDateTime) }
    }
    val cleanVenue = event.venue.trim().takeUnless { it.equals("null", ignoreCase = true) }.orEmpty()
    val cleanResult = event.scoreOrResult.trim().takeUnless { it.equals("null", ignoreCase = true) }.orEmpty()

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (event.status == MatchStatus.LIVE) 1.5.dp else 1.dp,
            color = if (event.status == MatchStatus.LIVE) EmergencyRed.copy(alpha = 0.6f)
            else MaterialTheme.colorScheme.outline
        ),
        shadowElevation = if (event.status == MatchStatus.LIVE) 3.dp else 1.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("sports_card_${event.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            if (hasPoster) {
                val fallbackRes = landmarkDrawableRes(event.localDrawableKey)
                val model: Any = event.posterUrl?.takeIf { it.isNotBlank() } ?: fallbackRes
                val previewPainter = if (LocalInspectionMode.current) painterResource(fallbackRes) else null
                AsyncImage(
                    model = model,
                    contentDescription = event.title,
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(142.dp)
                )
            }

            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = sportIcon(event.sportType),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = s.sportTypeLabel(event.sportType),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                        MatchStatusBadge(status = event.status, label = s.matchStatusLabel(event.status))
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        VerificationBadge(isVerified = event.isVerified || isOfficial)
                        if (event.isVerified || isOfficial) {
                            OfficialPostPill()
                        }
                    }
                }

                if (tournamentTitle.isNotBlank()) {
                    Text(
                        text = tournamentTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                // Matchup Box: real Team A vs Team B, or full match_teams centered cleanly
                if (hasBothTeams) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = parsedTeamA,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Start,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                                modifier = Modifier.padding(horizontal = 8.dp)
                            ) {
                                Text(
                                    text = "VS",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            Text(
                                text = parsedTeamB,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.End,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                } else if (rawMatchTeams.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = rawMatchTeams,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp)
                        )
                    }
                }

                if (cleanResult.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (event.status == MatchStatus.LIVE) EmergencyRedSoft else EmeraldSuccessSoft,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = null,
                                tint = if (event.status == MatchStatus.LIVE) EmergencyRed else EmeraldSuccess,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = cleanResult,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (event.status == MatchStatus.LIVE) EmergencyRed else EmeraldSuccess
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Place,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = cleanVenue.ifBlank { s.upazilaName(event.upazila) },
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.88f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        UpazilaTag(s.upazilaName(event.upazila))
                    }
                    if (displayDate.isNotBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CalendarMonth,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = displayDate,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.88f)
                            )
                        }
                    }
                }

                if (canEdit || showAdminDelete || onShare != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (canEdit) {
                            OutlinedButton(
                                onClick = onEdit,
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("sports_edit_${event.id}")
                            ) {
                                Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = s.editScoreButton,
                                    style = MaterialTheme.typography.labelLarge,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Visible
                                )
                            }
                        }
                        if (onShare != null) {
                            OutlinedButton(
                                onClick = onShare,
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("sports_share_${event.id}")
                            ) {
                                Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = s.shareButton,
                                    style = MaterialTheme.typography.labelLarge,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        if (showAdminDelete) {
                            IconButton(
                                onClick = onDelete,
                                modifier = Modifier.testTag("sports_delete_${event.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = s.deleteButton,
                                    tint = EmergencyRed
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MatchStatusBadge(status: MatchStatus, label: String) {
    val bgColor = when (status) {
        MatchStatus.LIVE -> EmergencyRedSoft
        MatchStatus.UPCOMING -> TransportIndigoSoft
        MatchStatus.FINISHED -> EmeraldSuccessSoft
    }
    val fgColor = when (status) {
        MatchStatus.LIVE -> EmergencyRed
        MatchStatus.UPCOMING -> TransportIndigo
        MatchStatus.FINISHED -> EmeraldSuccess
    }

    val pulseAlpha = if (status == MatchStatus.LIVE) {
        val transition = rememberInfiniteTransition(label = "live_pulse")
        val alpha by transition.animateFloat(
            initialValue = 1f,
            targetValue = 0.25f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 700),
                repeatMode = RepeatMode.Reverse
            ),
            label = "live_dot_alpha"
        )
        alpha
    } else 1f

    Surface(shape = CircleShape, color = bgColor) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (status == MatchStatus.LIVE) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .alpha(pulseAlpha)
                        .clip(CircleShape)
                        .background(EmergencyRed)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = fgColor
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SportsEventFormSheet(
    editingEvent: SportsEvent?,
    defaultUpazila: String,
    isPublishing: Boolean,
    onDismiss: () -> Unit,
    onPublishNew: (
        title: String,
        sportType: SportType,
        status: MatchStatus,
        teamA: String,
        teamB: String,
        venue: String,
        upazila: String,
        matchDateTime: String,
        scoreOrResult: String,
        posterUri: Uri?
    ) -> Unit,
    onUpdateExisting: (id: String, status: MatchStatus, scoreOrResult: String) -> Unit
) {
    val s = LocalAppStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var title by remember { mutableStateOf(editingEvent?.title ?: "") }
    var sportType by remember { mutableStateOf(editingEvent?.sportType ?: SportType.FOOTBALL) }
    var status by remember { mutableStateOf(editingEvent?.status ?: MatchStatus.UPCOMING) }
    var teamA by remember { mutableStateOf(editingEvent?.teamA ?: "") }
    var teamB by remember { mutableStateOf(editingEvent?.teamB ?: "") }
    var venue by remember { mutableStateOf(editingEvent?.venue ?: "") }
    var upazila by remember {
        mutableStateOf(
            editingEvent?.upazila
                ?: if (defaultUpazila == SirajganjConstants.ALL_UPAZILAS) "সিরাজগঞ্জ সদর" else defaultUpazila
        )
    }
    var matchDateTime by remember { mutableStateOf(editingEvent?.matchDateTime ?: "") }
    var scoreOrResult by remember { mutableStateOf(editingEvent?.scoreOrResult ?: "") }
    var posterUri by remember { mutableStateOf<Uri?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> posterUri = uri }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (editingEvent != null) s.updateMatchTitle else s.newMatchTitle,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            if (editingEvent != null) {
                Text(
                    text = "${editingEvent.title}\n${editingEvent.teamA} vs ${editingEvent.teamB}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(s.tournamentTitleLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("sports_title_input")
                )

                Text(text = s.sportTypeLabel, style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SportType.entries.forEach { type ->
                        FilterChip(
                            selected = sportType == type,
                            onClick = { sportType = type },
                            label = { Text(s.sportTypeLabel(type)) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }
            }

            Text(text = s.matchStatusLabel, style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MatchStatus.entries.forEach { st ->
                    FilterChip(
                        selected = status == st,
                        onClick = { status = st },
                        label = { Text(s.matchStatusLabel(st), maxLines = 1) },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    )
                }
            }

            if (editingEvent == null) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = teamA,
                        onValueChange = { teamA = it },
                        label = { Text(s.teamALabel) },
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("sports_team_a_input")
                    )
                    OutlinedTextField(
                        value = teamB,
                        onValueChange = { teamB = it },
                        label = { Text(s.teamBLabel) },
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("sports_team_b_input")
                    )
                }

                OutlinedTextField(
                    value = venue,
                    onValueChange = { venue = it },
                    label = { Text(s.venueLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("sports_venue_input")
                )

                Text(text = s.upazilaLabel, style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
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
                    value = matchDateTime,
                    onValueChange = { matchDateTime = it },
                    label = { Text(s.matchDateTimeLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            OutlinedTextField(
                value = scoreOrResult,
                onValueChange = { scoreOrResult = it },
                label = { Text(s.scoreOrResultLabel) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("sports_score_input")
            )

            if (editingEvent == null) {
                if (posterUri != null) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        AsyncImage(
                            model = posterUri,
                            contentDescription = s.optionalPosterButton,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(130.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )
                        IconButton(
                            onClick = { posterUri = null },
                            modifier = Modifier.align(Alignment.TopEnd)
                        ) {
                            Surface(shape = CircleShape, color = Color.Black.copy(alpha = 0.6f)) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = s.removePhotoButton,
                                    tint = Color.White,
                                    modifier = Modifier.padding(4.dp).size(18.dp)
                                )
                            }
                        }
                    }
                }
                OutlinedButton(
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (posterUri == null) s.optionalPosterButton else s.changePhotoButton)
                }
            }

            Button(
                onClick = {
                    if (editingEvent != null) {
                        onUpdateExisting(editingEvent.id, status, scoreOrResult)
                    } else {
                        onPublishNew(
                            title,
                            sportType,
                            status,
                            teamA,
                            teamB,
                            venue,
                            upazila,
                            matchDateTime,
                            scoreOrResult,
                            posterUri
                        )
                    }
                },
                enabled = !isPublishing && (
                    editingEvent != null ||
                        (title.isNotBlank() && teamA.isNotBlank() && teamB.isNotBlank() && venue.isNotBlank())
                    ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .testTag("sports_submit_button")
            ) {
                if (isPublishing) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(s.compressingPhoto)
                } else {
                    Text(if (editingEvent != null) s.saveButton else s.publishNowButton)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
