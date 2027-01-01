package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.ChatPartnerTarget
import com.example.data.model.CommunityPost
import com.example.data.model.PostComment
import com.example.data.model.ProfileSummary
import com.example.data.model.SirajganjConstants
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.screens.formatRelativeBengaliTime
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostCommentsSheet(
    post: CommunityPost,
    comments: List<PostComment>,
    isLoggedIn: Boolean,
    isLoading: Boolean,
    isSubmitting: Boolean,
    profilesById: Map<String, ProfileSummary> = emptyMap(),
    currentUserId: String = "",
    currentUserName: String = "",
    currentUserAvatarUrl: String? = null,
    isCurrentUserAdmin: Boolean = false,
    onDismiss: () -> Unit,
    onRequestLogin: () -> Unit,
    onSubmitComment: (comment: String, parentCommentId: String?) -> Unit,
    onOpenAuthorProfile: (ChatPartnerTarget) -> Unit = {},
    onMessageAuthor: (ChatPartnerTarget) -> Unit = {}
) {
    val s = LocalAppStrings.current
    val isBangla = s.language == AppLanguage.BN
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var draft by remember { mutableStateOf("") }
    var replyingTo by remember { mutableStateOf<PostComment?>(null) }
    val expandedThreads = remember { mutableStateMapOf<String, Boolean>() }
    val likedCommentIds = remember { mutableStateMapOf<String, Boolean>() }

    val orderedComments = remember(comments) {
        comments.sortedBy { it.createdAt }
    }
    val topLevelComments = remember(orderedComments) {
        val knownIds = orderedComments.map { it.id }.toSet()
        orderedComments.filter { it.parentCommentId.isNullOrBlank() || it.parentCommentId !in knownIds }
    }
    val repliesByParent = remember(orderedComments) {
        orderedComments
            .filter { !it.parentCommentId.isNullOrBlank() }
            .groupBy { it.parentCommentId!! }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = { BottomSheetDefaults.DragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 320.dp, max = 640.dp)
                .navigationBarsPadding()
                .imePadding()
        ) {
            // Bold Header: "কমেন্ট (N)" + Close X
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (isBangla) {
                        "কমেন্ট (${comments.size})"
                    } else {
                        "Comments (${comments.size})"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("comments_sheet_close")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = s.closeLabel
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))

            // Scrollable Comments List
            Box(
                modifier = Modifier
                    .weight(1f, fill = true)
                    .fillMaxWidth()
            ) {
                if (isLoading && comments.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(28.dp))
                    }
                } else if (topLevelComments.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = s.noCommentsYet,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(topLevelComments, key = { it.id }) { comment ->
                            val childReplies = repliesByParent[comment.id].orEmpty()
                            val isExpanded = expandedThreads[comment.id] == true

                            Column(modifier = Modifier.fillMaxWidth()) {
                                FacebookCommentRow(
                                    comment = comment,
                                    profilesById = profilesById,
                                    currentUserId = currentUserId,
                                    isReply = false,
                                    isBangla = isBangla,
                                    isLiked = likedCommentIds[comment.id] == true,
                                    onToggleLike = {
                                        likedCommentIds[comment.id] = !(likedCommentIds[comment.id] ?: false)
                                    },
                                    onReplyClick = {
                                        if (!isLoggedIn) {
                                            onDismiss()
                                            onRequestLogin()
                                        } else {
                                            replyingTo = comment
                                        }
                                    },
                                    onOpenProfile = onOpenAuthorProfile,
                                    onMessageClick = onMessageAuthor
                                )

                                if (childReplies.isNotEmpty()) {
                                    // Collapsible Replies Toggle (Facebook/TikTok style)
                                    Row(
                                        modifier = Modifier
                                            .padding(start = 44.dp, top = 2.dp)
                                            .heightIn(min = 40.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable {
                                                expandedThreads[comment.id] = !isExpanded
                                            }
                                            .padding(horizontal = 6.dp, vertical = 6.dp)
                                            .testTag("toggle_replies_${comment.id}"),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .width(20.dp)
                                                .height(1.5.dp)
                                                .background(MaterialTheme.colorScheme.outline)
                                        )
                                        Text(
                                            text = if (isExpanded) {
                                                if (isBangla) "রিপ্লাই লুকান" else "Hide replies"
                                            } else {
                                                if (isBangla) {
                                                    "${childReplies.size}টি রিপ্লাই দেখুন"
                                                } else {
                                                    "View ${childReplies.size} ${if (childReplies.size == 1) "reply" else "replies"}"
                                                }
                                            },
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    AnimatedVisibility(visible = isExpanded) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(start = 16.dp, top = 4.dp)
                                                .height(IntrinsicSize.Min)
                                        ) {
                                            childReplies.forEach { reply ->
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(IntrinsicSize.Min)
                                                ) {
                                                    // Vertical thread line
                                                    Box(
                                                        modifier = Modifier
                                                            .padding(start = 12.dp, end = 12.dp)
                                                            .width(2.dp)
                                                            .fillMaxHeight()
                                                            .background(
                                                                MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                                                            )
                                                    )
                                                    Box(
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .padding(bottom = 10.dp)
                                                    ) {
                                                        FacebookCommentRow(
                                                            comment = reply,
                                                            profilesById = profilesById,
                                                            currentUserId = currentUserId,
                                                            isReply = true,
                                                            isBangla = isBangla,
                                                            isLiked = likedCommentIds[reply.id] == true,
                                                            onToggleLike = {
                                                                likedCommentIds[reply.id] =
                                                                    !(likedCommentIds[reply.id] ?: false)
                                                            },
                                                            onReplyClick = {
                                                                if (!isLoggedIn) {
                                                                    onDismiss()
                                                                    onRequestLogin()
                                                                } else {
                                                                    replyingTo = comment
                                                                }
                                                            },
                                                            onOpenProfile = onOpenAuthorProfile,
                                                            onMessageClick = onMessageAuthor
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Sticky Bottom Composer Bar
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (!isLoggedIn) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = s.loginToCommentHint,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Button(
                            onClick = {
                                onDismiss()
                                onRequestLogin()
                            },
                            shape = CircleShape,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("login_to_comment_button")
                        ) {
                            Text(s.loginRegisterButton)
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        replyingTo?.let { target ->
                            val targetIsOfficial = isOfficialCommentAuthor(target, profilesById)
                            val targetDisplayName = if (targetIsOfficial) "আমার সিরাজগঞ্জ" else target.authorName
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 2.dp, bottom = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = if (isBangla) {
                                            "রিপ্লাই দিচ্ছেন: $targetDisplayName"
                                        } else {
                                            "Replying to: $targetDisplayName"
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(
                                        onClick = { replyingTo = null },
                                        modifier = Modifier.testTag("cancel_reply_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = s.cancelReplyLabel,
                                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (isCurrentUserAdmin) {
                                OfficialAppLogoCircle(
                                    contentDescription = "আমার সিরাজগঞ্জ",
                                    sizeDp = 36
                                )
                            } else {
                                UserAvatar(
                                    name = currentUserName.ifBlank { "আমি" },
                                    avatarUrl = currentUserAvatarUrl,
                                    size = 36.dp
                                )
                            }

                            val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
                            val pillBg = if (isDark) {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f)
                            } else {
                                Color(0xFFF0F2F5)
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 44.dp, max = 110.dp)
                                    .clip(RoundedCornerShape(24.dp))
                                    .background(pillBg)
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                if (draft.isEmpty()) {
                                    Text(
                                        text = if (isBangla) "কমেন্ট লিখুন..." else "Write a comment...",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                BasicTextField(
                                    value = draft,
                                    onValueChange = { draft = it },
                                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                                        color = MaterialTheme.colorScheme.onSurface
                                    ),
                                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                    maxLines = 4,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("post_comment_input")
                                )
                            }

                            val canSend = draft.isNotBlank() && !isSubmitting
                            Surface(
                                shape = CircleShape,
                                color = if (canSend) {
                                    FacebookLikeBlue
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .clickable(enabled = canSend) {
                                        val text = draft.trim()
                                        if (text.isNotEmpty()) {
                                            val parentId = replyingTo?.id
                                            if (parentId != null) {
                                                expandedThreads[parentId] = true
                                            }
                                            draft = ""
                                            replyingTo = null
                                            onSubmitComment(text, parentId)
                                        }
                                    }
                                    .testTag("submit_post_comment_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    if (isSubmitting) {
                                        CircularProgressIndicator(
                                            color = Color.White,
                                            strokeWidth = 2.dp,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.Send,
                                            contentDescription = s.postCommentButton,
                                            tint = if (canSend) {
                                                Color.White
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                            },
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun isOfficialCommentAuthor(
    comment: PostComment,
    profilesById: Map<String, ProfileSummary>
): Boolean = comment.isOfficial ||
    comment.userId == SirajganjConstants.OFFICIAL_ADMIN_USER_ID ||
    comment.authorName.trim().equals("আমার সিরাজগঞ্জ", ignoreCase = true) ||
    profilesById[comment.userId]?.role.equals("admin", ignoreCase = true)

@Composable
private fun FacebookCommentRow(
    comment: PostComment,
    profilesById: Map<String, ProfileSummary>,
    currentUserId: String,
    isReply: Boolean,
    isBangla: Boolean,
    isLiked: Boolean,
    onToggleLike: () -> Unit,
    onReplyClick: () -> Unit,
    onOpenProfile: (ChatPartnerTarget) -> Unit,
    onMessageClick: (ChatPartnerTarget) -> Unit
) {
    val isOfficial = isOfficialCommentAuthor(comment, profilesById)
    val displayAuthor = if (isOfficial) "আমার সিরাজগঞ্জ" else comment.authorName
    val resolvedAvatar = profilesById[comment.userId]?.avatarUrl ?: comment.avatarUrl
    val isOtherUser = comment.userId.isNotBlank() && comment.userId != currentUserId
    val authorTarget = ChatPartnerTarget(
        userId = comment.userId,
        name = displayAuthor,
        avatarUrl = if (isOfficial) null else resolvedAvatar,
        isBloodContext = false
    )
    val relativeTime = remember(comment.createdAt, isBangla) {
        formatRelativeBengaliTime(comment.createdAt, isBangla)
    }
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val bubbleColor = if (isDark) {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f)
    } else {
        Color(0xFFF0F2F5)
    }

    var bounced by remember { mutableStateOf(false) }
    val thumbScale by animateFloatAsState(
        targetValue = if (bounced) 1.3f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "comment_thumb_bounce"
    )
    LaunchedEffect(bounced) {
        if (bounced) {
            delay(140)
            bounced = false
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("comment_item_${comment.id}"),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .then(
                    if (isOtherUser) {
                        Modifier.clickable { onOpenProfile(authorTarget) }
                    } else Modifier
                )
                .testTag("comment_avatar_${comment.id}")
        ) {
            if (isOfficial) {
                OfficialAppLogoCircle(
                    contentDescription = displayAuthor,
                    sizeDp = if (isReply) 28 else 36
                )
            } else {
                UserAvatar(
                    name = displayAuthor,
                    avatarUrl = resolvedAvatar,
                    size = if (isReply) 28.dp else 36.dp
                )
            }
        }

        Column(modifier = Modifier.weight(1f)) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = bubbleColor,
                border = if (isOfficial) {
                    BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
                } else null
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .then(
                                if (isOtherUser) {
                                    Modifier.clickable { onOpenProfile(authorTarget) }
                                } else Modifier
                            )
                            .testTag("comment_author_${comment.id}")
                    ) {
                        Text(
                            text = displayAuthor,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (isOfficial) {
                            VerificationBadge(isVerified = true)
                        }
                    }
                    Text(
                        text = comment.comment,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            // Compact Action Row below bubble: Time • Like (ThumbsUp) • Reply
            Row(
                modifier = Modifier.padding(start = 8.dp, top = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = relativeTime,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                val likeColor = if (isLiked) FacebookLikeBlue else MaterialTheme.colorScheme.onSurfaceVariant
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable {
                            bounced = true
                            onToggleLike()
                        }
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                        .testTag("like_comment_${comment.id}"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = if (isLiked) Icons.Rounded.ThumbUp else Icons.Outlined.ThumbUp,
                        contentDescription = if (isBangla) "লাইক" else "Like",
                        tint = likeColor,
                        modifier = Modifier
                            .size(14.dp)
                            .scale(thumbScale)
                    )
                    Text(
                        text = if (isLiked) {
                            if (isBangla) "লাইক (১)" else "Liked (1)"
                        } else {
                            if (isBangla) "লাইক" else "Like"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (isLiked) FontWeight.Bold else FontWeight.SemiBold,
                        color = likeColor
                    )
                }

                Text(
                    text = if (isBangla) "রিপ্লাই" else "Reply",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable { onReplyClick() }
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                        .testTag("reply_comment_${comment.id}")
                )

                if (!isOfficial && isOtherUser) {
                    Text(
                        text = if (isBangla) "মেসেজ" else "Message",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { onMessageClick(authorTarget) }
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                            .testTag("message_comment_${comment.id}")
                    )
                }
            }
        }
    }
}
