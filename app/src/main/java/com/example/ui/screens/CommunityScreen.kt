package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.ModeComment
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.ChatPartnerTarget
import com.example.data.model.CommunityPost
import com.example.ui.components.DirectorySkeletonList
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.OfficialAppLogoCircle
import com.example.ui.components.ThumbsUpLikeButton
import com.example.ui.components.UpazilaTag
import com.example.ui.components.UserAvatar
import com.example.ui.components.VerificationBadge
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.state.DirectoryUiState
import com.example.ui.theme.EmergencyRed
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@Composable
fun CommunityScreen(
    uiState: DirectoryUiState,
    onWritePost: () -> Unit,
    onReportPost: (String) -> Unit,
    onOpenComments: (CommunityPost) -> Unit = {},
    onToggleLike: (String) -> Unit = {},
    onToggleSave: (String) -> Unit = {},
    onSharePost: (CommunityPost) -> Unit = {},
    onMessageAuthor: (ChatPartnerTarget) -> Unit = {},
    onOpenAuthorProfile: (ChatPartnerTarget) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val s = LocalAppStrings.current

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "community_header") {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = s.communityTitle,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = s.communitySubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                    )
                    Button(
                        onClick = onWritePost,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                            .testTag("write_community_post_button")
                    ) {
                        Icon(Icons.Rounded.EditNote, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(s.writePostButton, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        if (uiState.isLoading) {
            item(key = "skeleton") { DirectorySkeletonList(count = 3) }
        } else if (uiState.filteredCommunityPosts.isEmpty()) {
            item(key = "empty") {
                EmptyStateCard(
                    title = s.communityEmptyTitle,
                    subtitle = s.communityEmptySubtitle
                )
            }
        } else {
            items(uiState.filteredCommunityPosts, key = { it.id }) { post ->
                val isOfficial = post.isOfficial ||
                    post.userId == com.example.data.model.SirajganjConstants.OFFICIAL_ADMIN_USER_ID ||
                    post.authorName.trim().equals("আমার সিরাজগঞ্জ", ignoreCase = true) ||
                    uiState.isAdminUser(post.userId)
                val resolvedAvatar = uiState.avatarUrlFor(post.userId, post.avatarUrl)
                val displayName = if (isOfficial) "আমার সিরাজগঞ্জ" else post.authorName
                val isOtherUser = post.userId.isNotBlank() && post.userId != uiState.session?.id
                val canMessage = !isOfficial && isOtherUser
                val authorTarget = ChatPartnerTarget(
                    userId = post.userId,
                    name = displayName,
                    avatarUrl = if (isOfficial) null else resolvedAvatar,
                    isBloodContext = false
                )
                CommunityPostCard(
                    post = post,
                    isOfficial = isOfficial,
                    authorAvatarUrl = resolvedAvatar,
                    likeCount = uiState.likeCountFor(post.id),
                    isLiked = uiState.isPostLikedByMe(post.id),
                    isSaved = uiState.isPostSaved(post.id),
                    commentCount = uiState.commentCountFor(post.id),
                    alreadyReported = post.id in uiState.reportedPostIds,
                    onToggleLike = { onToggleLike(post.id) },
                    onToggleSave = { onToggleSave(post.id) },
                    onShare = { onSharePost(post) },
                    onReport = { onReportPost(post.id) },
                    onOpenComments = { onOpenComments(post) },
                    onMessage = if (canMessage) { { onMessageAuthor(authorTarget) } } else null,
                    onOpenProfile = if (isOtherUser) { { onOpenAuthorProfile(authorTarget) } } else null
                )
            }
        }

        item(key = "bottom_spacer") { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun CommunityPostCard(
    post: CommunityPost,
    isOfficial: Boolean,
    authorAvatarUrl: String?,
    likeCount: Int,
    isLiked: Boolean,
    isSaved: Boolean,
    commentCount: Int,
    alreadyReported: Boolean,
    onToggleLike: () -> Unit,
    onToggleSave: () -> Unit,
    onShare: () -> Unit,
    onReport: () -> Unit,
    onOpenComments: () -> Unit,
    onMessage: (() -> Unit)? = null,
    onOpenProfile: (() -> Unit)? = null
) {
    val s = LocalAppStrings.current
    val showVerified = isOfficial || post.isVerified
    val displayAuthorName = if (isOfficial) "আমার সিরাজগঞ্জ" else post.authorName
    val cleanTitle = post.title.trim().takeUnless { it.isBlank() || it.equals("null", ignoreCase = true) }.orEmpty()
    val cleanBody = post.content.trim().takeUnless { it.isBlank() || it.equals("null", ignoreCase = true) }.orEmpty()
    val remoteImageUrl = post.photoUrl?.trim()?.takeIf {
        it.isNotBlank() && !it.equals("null", ignoreCase = true) && it.startsWith("http", ignoreCase = true)
    }
    val formattedDate = formatCommunityDate(post.createdAt)

    val localDrawableRes = when (post.localDrawableKey) {
        "jamuna_hardpoint" -> R.drawable.img_jamuna_hardpoint_1798547596825
        "rabindra_kachari" -> R.drawable.img_rabindra_kachari_1798547597481
        "enayetpur_sharif" -> R.drawable.img_enayetpur_sharif_1798547598243
        "sirajganj_handloom" -> R.drawable.img_sirajganj_handloom_1798547598994
        else -> null
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (isOfficial) MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
            else MaterialTheme.colorScheme.outline
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Author Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .then(
                            if (onOpenProfile != null) {
                                Modifier.clickable { onOpenProfile() }
                            } else Modifier
                        )
                        .padding(vertical = 2.dp)
                        .testTag("post_author_header_${post.id}")
                ) {
                    if (isOfficial) {
                        OfficialAppLogoCircle(
                            contentDescription = displayAuthorName,
                            sizeDp = 40,
                            modifier = Modifier.testTag("official_post_logo_${post.id}")
                        )
                    } else {
                        UserAvatar(
                            name = displayAuthorName,
                            avatarUrl = authorAvatarUrl,
                            size = 40.dp
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = displayAuthorName,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (showVerified) {
                                VerificationBadge(
                                    isVerified = true,
                                    modifier = Modifier.testTag("post_verified_badge_${post.id}")
                                )
                            }
                        }
                        if (isOfficial) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = s.officialPostLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                if (formattedDate.isNotBlank()) {
                                    Text(
                                        text = "• $formattedDate",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        } else if (formattedDate.isNotBlank()) {
                            Text(
                                text = formattedDate,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.width(6.dp))
                UpazilaTag(s.upazilaName(post.upazila))
            }

            if (cleanTitle.isNotEmpty()) {
                Text(
                    text = cleanTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            if (cleanBody.isNotEmpty()) {
                Text(
                    text = cleanBody,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            // Photo attachment (remote http(s) URL or local preview drawable)
            if (remoteImageUrl != null) {
                AsyncImage(
                    model = remoteImageUrl,
                    contentDescription = cleanTitle.ifBlank { displayAuthorName },
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .testTag("post_image_${post.id}")
                )
            } else if (localDrawableRes != null) {
                val previewPainter = if (LocalInspectionMode.current) {
                    painterResource(localDrawableRes)
                } else null
                AsyncImage(
                    model = localDrawableRes,
                    contentDescription = cleanTitle.ifBlank { displayAuthorName },
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))

            // Primary Social Row: Like | Comment | Share | Save
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                ThumbsUpLikeButton(
                    isLiked = isLiked,
                    likeCount = likeCount,
                    onClick = onToggleLike,
                    modifier = Modifier.testTag("like_post_${post.id}")
                )

                TextButton(
                    onClick = onOpenComments,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("comment_post_${post.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ModeComment,
                        contentDescription = s.commentButton,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (commentCount > 0) "${s.commentButton} ($commentCount)" else s.commentButton,
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }

                TextButton(
                    onClick = onShare,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("share_post_${post.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = s.shareButton,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = s.shareButton,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1
                    )
                }

                TextButton(
                    onClick = onToggleSave,
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("save_post_${post.id}")
                ) {
                    Icon(
                        imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        contentDescription = if (isSaved) s.savedPostButton else s.savePostButton,
                        tint = if (isSaved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Secondary Row: Message Author (for any non-self post) & Report (non-official only)
            if (onMessage != null || !isOfficial) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (onMessage != null) {
                            TextButton(
                                onClick = onMessage,
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("message_post_author_${post.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ChatBubbleOutline,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = s.messageButton,
                                    color = MaterialTheme.colorScheme.primary,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1
                                )
                            }
                        }
                        if (!isOfficial && post.reportCount > 0) {
                            Text(
                                text = "${post.reportCount}/3",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (!isOfficial) {
                        TextButton(
                            onClick = onReport,
                            enabled = !alreadyReported,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("report_post_${post.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Flag,
                                contentDescription = null,
                                tint = if (alreadyReported) {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                } else {
                                    EmergencyRed.copy(alpha = 0.85f)
                                },
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (alreadyReported) s.reportedLabel else s.reportButton,
                                color = if (alreadyReported) {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                } else {
                                    EmergencyRed.copy(alpha = 0.85f)
                                },
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

internal fun formatCommunityDate(raw: String): String {
    val trimmed = raw.trim()
    if (trimmed.isBlank() || trimmed.equals("null", ignoreCase = true)) return ""
    // If it doesn't look like an ISO date (e.g. "এইমাত্র", "Just now", "সম্প্রতি"), keep as-is
    if (!trimmed.contains("T") || trimmed.length < 10) return trimmed

    // Normalize fractional seconds (e.g., .359383+00:00 -> .359+00:00) so SimpleDateFormat parses correctly
    val normalized = trimmed.replace(Regex("\\.(\\d{3})\\d+"), ".$1")
        .replace(Regex("(\\+\\d{2}):(\\d{2})$"), "$1$2")
        .replace(Regex("(-\\d{2}):(\\d{2})$"), "$1$2")

    val patterns = listOf(
        "yyyy-MM-dd'T'HH:mm:ss.SSSZ",
        "yyyy-MM-dd'T'HH:mm:ssZ",
        "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
        "yyyy-MM-dd'T'HH:mm:ss'Z'"
    )
    for (pattern in patterns) {
        try {
            val parser = SimpleDateFormat(pattern, Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }
            val parsed: Date = parser.parse(normalized) ?: continue
            val output = SimpleDateFormat("dd MMM yyyy • hh:mm a", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("Asia/Dhaka")
            }
            return output.format(parsed)
        } catch (_: Exception) {
            // Try next pattern
        }
    }
    return trimmed.take(10)
}

internal fun formatRelativeBengaliTime(raw: String, isBangla: Boolean = true): String {
    val trimmed = raw.trim()
    if (trimmed.isBlank() || trimmed.equals("null", ignoreCase = true)) {
        return if (isBangla) "এইমাত্র" else "Just now"
    }
    if (!trimmed.contains("T") || trimmed.length < 10) return trimmed

    val normalized = trimmed.replace(Regex("\\.(\\d{3})\\d+"), ".$1")
        .replace(Regex("(\\+\\d{2}):(\\d{2})$"), "$1$2")
        .replace(Regex("(-\\d{2}):(\\d{2})$"), "$1$2")

    val patterns = listOf(
        "yyyy-MM-dd'T'HH:mm:ss.SSSZ",
        "yyyy-MM-dd'T'HH:mm:ssZ",
        "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
        "yyyy-MM-dd'T'HH:mm:ss'Z'"
    )
    for (pattern in patterns) {
        try {
            val parser = SimpleDateFormat(pattern, Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }
            val parsed: Date = parser.parse(normalized) ?: continue
            val diffMs = (System.currentTimeMillis() - parsed.time).coerceAtLeast(0L)
            val minutes = diffMs / 60_000L
            val hours = minutes / 60L
            val days = hours / 24L
            return when {
                minutes < 1 -> if (isBangla) "এইমাত্র" else "Just now"
                minutes < 60 -> if (isBangla) "${toBengaliDigits(minutes)} মি. আগে" else "${minutes}m ago"
                hours < 24 -> if (isBangla) "${toBengaliDigits(hours)} ঘণ্টা আগে" else "${hours}h ago"
                days == 1L -> if (isBangla) "গতকাল" else "Yesterday"
                days < 7 -> if (isBangla) "${toBengaliDigits(days)} দিন আগে" else "${days}d ago"
                else -> formatCommunityDate(raw)
            }
        } catch (_: Exception) {
            // Try next pattern
        }
    }
    return formatCommunityDate(raw)
}

private fun toBengaliDigits(number: Long): String {
    val bnDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')
    return number.toString().map { ch ->
        if (ch in '0'..'9') bnDigits[ch - '0'] else ch
    }.joinToString("")
}

