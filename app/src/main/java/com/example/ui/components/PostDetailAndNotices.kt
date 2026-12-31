package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.ModeComment
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.CommunityPost
import com.example.data.model.NoticeItem
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.screens.formatCommunityDate
import com.example.ui.theme.EmergencyRed

private val NoticeDarkSurface = Color(0xFF2B2110)
private val NoticeDarkBorder = Color(0xFFD97706).copy(alpha = 0.40f)
private val NoticeDarkTitle = Color(0xFFFEF3C7)
private val NoticeDarkBody = Color(0xFFFDE68A)
private val NoticeDarkDate = Color(0xFFD6D3D1)
private val NoticeDarkIconBg = Color(0xFFD97706).copy(alpha = 0.25f)
private val NoticeDarkIconTint = Color(0xFFFBBF24)

private val NoticeLightSurface = Color(0xFFFFFBEB)
private val NoticeLightBorder = Color(0xFFF59E0B).copy(alpha = 0.40f)
private val NoticeLightTitle = Color(0xFF78350F)
private val NoticeLightBody = Color(0xFF451A03)
private val NoticeLightDate = Color(0xFF78716C)
private val NoticeLightIconBg = Color(0xFFF59E0B).copy(alpha = 0.18f)
private val NoticeLightIconTint = Color(0xFFB45309)

private val NoticeButtonContainer = Color(0xFFD97706)

@Composable
fun NoticesBannerSection(
    notices: List<NoticeItem>,
    onOpenLink: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    if (notices.isEmpty()) return
    val s = LocalAppStrings.current
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f

    val cardBg = if (isDark) NoticeDarkSurface else NoticeLightSurface
    val borderColor = if (isDark) NoticeDarkBorder else NoticeLightBorder
    val iconBg = if (isDark) NoticeDarkIconBg else NoticeLightIconBg
    val iconTint = if (isDark) NoticeDarkIconTint else NoticeLightIconTint
    val titleColor = if (isDark) NoticeDarkTitle else NoticeLightTitle
    val bodyColor = if (isDark) NoticeDarkBody else NoticeLightBody
    val dateColor = if (isDark) NoticeDarkDate else NoticeLightDate
    val dividerColor = if (isDark) {
        Color(0xFFD97706).copy(alpha = 0.30f)
    } else {
        Color(0xFFF59E0B).copy(alpha = 0.28f)
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("home_notices_section"),
        shape = RoundedCornerShape(16.dp),
        color = cardBg,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(iconBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Campaign,
                        contentDescription = s.noticesSectionTitle,
                        tint = iconTint,
                        modifier = Modifier.size(19.dp)
                    )
                }
                Text(
                    text = s.noticesSectionTitle,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = titleColor
                )
            }

            notices.forEachIndexed { index, notice ->
                if (index > 0) {
                    HorizontalDivider(color = dividerColor)
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    val formattedDate = formatCommunityDate(notice.createdAt)
                    val cleanLink = notice.linkUrl?.trim()?.takeIf {
                        it.isNotBlank() && !it.equals("null", ignoreCase = true)
                    }
                    val cleanBtnLabel = notice.buttonLabel?.trim()?.takeIf {
                        it.isNotBlank() && !it.equals("null", ignoreCase = true)
                    } ?: "বিস্তারিত দেখুন"

                    if (notice.title.isNotBlank()) {
                        Text(
                            text = notice.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = titleColor
                        )
                    }
                    if (notice.body.isNotBlank()) {
                        Text(
                            text = notice.body,
                            style = MaterialTheme.typography.bodySmall,
                            color = bodyColor
                        )
                    }
                    if (formattedDate.isNotBlank()) {
                        Text(
                            text = formattedDate,
                            style = MaterialTheme.typography.labelSmall,
                            color = dateColor
                        )
                    }
                    if (cleanLink != null) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Button(
                            onClick = { onOpenLink(cleanLink) },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NoticeButtonContainer,
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("notice_link_button_${notice.id}")
                        ) {
                            Text(
                                text = cleanBtnLabel,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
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
fun PostDetailSheet(
    post: CommunityPost,
    isOfficialPost: Boolean,
    authorAvatarUrl: String?,
    likeCount: Int,
    isLiked: Boolean,
    commentCount: Int,
    isSaved: Boolean,
    onDismiss: () -> Unit,
    onToggleLike: () -> Unit,
    onOpenComments: () -> Unit,
    onShare: () -> Unit,
    onToggleSave: () -> Unit
) {
    val s = LocalAppStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val cleanTitle = post.title.trim().takeUnless { it.isBlank() || it.equals("null", ignoreCase = true) }.orEmpty()
    val cleanBody = post.content.trim().takeUnless { it.isBlank() || it.equals("null", ignoreCase = true) }.orEmpty()
    val cleanPhotoUrl = post.photoUrl?.trim()?.takeIf { it.startsWith("http", ignoreCase = true) }
    val formattedDate = formatCommunityDate(post.createdAt)
    val displayAuthor = if (isOfficialPost) "আমার সিরাজগঞ্জ" else post.authorName

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Author Header + Close
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (isOfficialPost) {
                    OfficialAppLogoCircle(contentDescription = displayAuthor, sizeDp = 42)
                } else {
                    UserAvatar(
                        name = displayAuthor,
                        avatarUrl = authorAvatarUrl,
                        size = 42.dp
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = displayAuthor,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (isOfficialPost || post.isVerified) {
                            VerificationBadge(isVerified = true)
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (isOfficialPost) {
                            OfficialPostPill()
                        }
                        if (formattedDate.isNotBlank()) {
                            Text(
                                text = formattedDate,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("post_detail_close")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = s.closeLabel
                    )
                }
            }

            if (post.upazila.isNotBlank()) {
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

            if (cleanPhotoUrl != null && !LocalInspectionMode.current) {
                AsyncImage(
                    model = cleanPhotoUrl,
                    contentDescription = cleanTitle.ifBlank { displayAuthor },
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 10f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TextButton(
                    onClick = onToggleLike,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("post_detail_like_${post.id}")
                ) {
                    Icon(
                        imageVector = if (isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = s.likeButton,
                        tint = if (isLiked) EmergencyRed else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = if (likeCount > 0) "$likeCount" else s.likeButton,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isLiked) EmergencyRed else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                TextButton(
                    onClick = onOpenComments,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("post_detail_comments_${post.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ModeComment,
                        contentDescription = s.commentButton,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = if (commentCount > 0) "$commentCount" else s.commentButton,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                IconButton(
                    onClick = onShare,
                    modifier = Modifier.testTag("post_detail_share_${post.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = s.shareButton,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                IconButton(
                    onClick = onToggleSave,
                    modifier = Modifier.testTag("post_detail_save_${post.id}")
                ) {
                    Icon(
                        imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        contentDescription = if (isSaved) s.savedPostButton else s.savePostButton,
                        tint = if (isSaved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}
