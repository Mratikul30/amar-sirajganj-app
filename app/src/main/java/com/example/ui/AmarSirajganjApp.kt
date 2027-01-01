package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bloodtype
import androidx.compose.material.icons.outlined.DirectionsBus
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.Bloodtype
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.BottomNavDestination
import com.example.ui.components.AddHeroSlideSheet
import com.example.ui.components.AppPopupDialog
import com.example.ui.components.AuthDialog
import com.example.ui.components.ChatThreadScreenOverlay
import com.example.ui.components.DonorFormSheet
import com.example.ui.components.InboxScreenOverlay
import com.example.ui.components.ItemReviewsSheet
import com.example.ui.components.PostCommentsSheet
import com.example.ui.components.PostComposerSheet
import com.example.ui.components.PostDetailSheet
import com.example.ui.components.SportsEventFormSheet
import com.example.ui.components.StickyDirectoryHeader
import com.example.ui.components.SubmitServiceSheet
import com.example.ui.components.UserProfileSheet
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import com.example.data.model.ChatPartnerTarget
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.stringsFor
import com.example.ui.screens.BloodDonorScreen
import com.example.ui.screens.CommunityScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ProfileAdminScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.TransportScreen
import com.example.ui.state.DirectoryViewModel
import com.example.ui.theme.AmarSirajganjTheme
import androidx.compose.foundation.layout.Arrangement
import com.example.data.model.BloodDonor
import com.example.data.model.CommunityPost
import com.example.data.model.SportsEvent
import androidx.compose.runtime.rememberCoroutineScope
import com.example.ui.util.dialPhoneNumber
import com.example.ui.util.openExternalUrl
import com.example.ui.util.openWhatsApp
import com.example.ui.util.sharePostWithImage
import com.example.ui.util.shareText
import kotlinx.coroutines.launch

private enum class AppLaunchRoute {
    SPLASH,
    MAIN
}

@Composable
fun AmarSirajganjApp(
    viewModel: DirectoryViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val appStrings = remember(uiState.language) { stringsFor(uiState.language) }
    var currentRoute by remember { mutableStateOf(AppLaunchRoute.SPLASH) }
    val coroutineScope = rememberCoroutineScope()

    val shareCommunityPost: (CommunityPost) -> Unit = remember(context, coroutineScope) {
        { post ->
            val parts = buildList {
                post.title.takeIf { it.isNotBlank() && !it.equals("null", ignoreCase = true) }?.let { add(it) }
                post.content.takeIf { it.isNotBlank() && !it.equals("null", ignoreCase = true) }?.let { add(it) }
                post.upazila.takeIf { it.isNotBlank() }?.let { add("📍 $it") }
            }
            val bodyText = parts.joinToString("\n\n")
            coroutineScope.launch {
                sharePostWithImage(
                    context = context,
                    text = bodyText,
                    imageUrl = post.photoUrl
                )
            }
        }
    }

    val shareDonor: (BloodDonor) -> Unit = remember(context) {
        { donor ->
            val summary = buildString {
                append("🩸 রক্তের গ্রুপ: ${donor.bloodGroup}\n")
                append("নাম: ${donor.name}\n")
                append("এলাকা: ${donor.upazila}\n")
                append("ফোন: ${donor.phone}")
            }
            shareText(context, summary)
        }
    }

    val shareSportsEvent: (SportsEvent) -> Unit = remember(context) {
        { event ->
            val summary = buildString {
                if (event.title.isNotBlank()) append("🏆 ${event.title}\n")
                append("${event.teamA} বনাম ${event.teamB}\n")
                if (event.scoreOrResult.isNotBlank()) append("স্কোর: ${event.scoreOrResult}\n")
                append("মাঠ: ${event.venue}, ${event.upazila}\n")
                if (event.matchDateTime.isNotBlank()) append("সময়: ${event.matchDateTime}")
            }
            shareText(context, summary)
        }
    }

    LaunchedEffect(uiState.snackbarMessage) {
        uiState.snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    BackHandler(enabled = currentRoute == AppLaunchRoute.MAIN && uiState.selectedBottomTab != BottomNavDestination.HOME) {
        viewModel.selectBottomTab(BottomNavDestination.HOME)
    }

    AmarSirajganjTheme(
        palette = uiState.themePalette,
        themeMode = uiState.themeMode
    ) {
        CompositionLocalProvider(LocalAppStrings provides appStrings) {
            Crossfade(
                targetState = currentRoute,
                animationSpec = tween(durationMillis = 550),
                label = "launch_route_transition"
            ) { route ->
                if (route == AppLaunchRoute.SPLASH) {
                    SplashScreen(
                        onFinished = { currentRoute = AppLaunchRoute.MAIN }
                    )
                } else {
                    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val isExpandedScreen = maxWidth >= 840.dp

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = MaterialTheme.colorScheme.background,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    bottomBar = {
                        if (!isExpandedScreen) {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface,
                                tonalElevation = 4.dp
                            ) {
                                BottomNavDestination.entries.forEach { dest ->
                                    val selected = uiState.selectedBottomTab == dest
                                    val label = appStrings.bottomNavLabel(dest)
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { viewModel.selectBottomTab(dest) },
                                        icon = {
                                            Icon(
                                                imageVector = navIconFor(dest, selected),
                                                contentDescription = label
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = MaterialTheme.colorScheme.primary,
                                            selectedTextColor = MaterialTheme.colorScheme.primary,
                                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                        ),
                                        modifier = Modifier.testTag("bottom_nav_${dest.name.lowercase()}")
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (isExpandedScreen) {
                            NavigationRail(
                                containerColor = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.fillMaxHeight()
                            ) {
                                BottomNavDestination.entries.forEach { dest ->
                                    val selected = uiState.selectedBottomTab == dest
                                    val label = appStrings.bottomNavLabel(dest)
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { viewModel.selectBottomTab(dest) },
                                        icon = {
                                            Icon(
                                                imageVector = navIconFor(dest, selected),
                                                contentDescription = label
                                            )
                                        },
                                        label = { Text(text = label, style = MaterialTheme.typography.labelSmall) },
                                        colors = NavigationRailItemDefaults.colors(
                                            selectedIconColor = MaterialTheme.colorScheme.primary,
                                            selectedTextColor = MaterialTheme.colorScheme.primary,
                                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                        )
                                    )
                                }
                            }
                        }

                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            StickyDirectoryHeader(
                                selectedUpazila = uiState.selectedUpazila,
                                searchQuery = uiState.searchQuery,
                                isDemoMode = uiState.isDemoMode,
                                language = uiState.language,
                                onUpazilaSelected = viewModel::selectUpazila,
                                onSearchQueryChange = viewModel::updateSearchQuery,
                                onToggleLanguage = viewModel::toggleLanguage,
                                onRefreshClick = viewModel::refreshData,
                                unreadMessageCount = uiState.unreadMessageCount,
                                onInboxClick = viewModel::openInbox
                            )

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                                    .widthIn(max = 760.dp)
                            ) {
                                when (uiState.selectedBottomTab) {
                                    BottomNavDestination.HOME -> HomeScreen(
                                        uiState = uiState,
                                        onSelectHomeTab = viewModel::selectHomeTab,
                                        onSelectEmergencyType = viewModel::selectEmergencyType,
                                        onSelectHealthType = viewModel::selectHealthType,
                                        onSelectBloodGroup = viewModel::selectBloodGroup,
                                        onSelectTransportMode = viewModel::selectTransportMode,
                                        onSelectSportType = viewModel::selectSportType,
                                        onSelectMatchStatus = viewModel::selectMatchStatus,
                                        onAddSportsEvent = viewModel::requestAddSportsEvent,
                                        onEditSportsEvent = viewModel::openEditSportsEvent,
                                        onDeleteSportsEvent = viewModel::deleteSportsEvent,
                                        onCall = { dialPhoneNumber(context, it) },
                                        onWhatsAppDonor = { donor ->
                                            openWhatsApp(context, donor.whatsappNumber, donor.phone)
                                        },
                                        onShareDonor = shareDonor,
                                        onShareSportsEvent = shareSportsEvent,
                                        onMessageDonor = viewModel::openChatWith,
                                        onOpenMap = { openExternalUrl(context, it) },
                                        onOpenReviews = viewModel::openReviewsSheet,
                                        onBecomeDonor = viewModel::requestDonorRegistration,
                                        onSubmitService = viewModel::requestSubmitService,
                                        onDeleteEmergency = viewModel::deleteEmergencyService,
                                        onDeleteHealth = viewModel::deleteHealthService,
                                        onDeleteDonor = viewModel::deleteBloodDonor
                                    )

                                    BottomNavDestination.COMMUNITY -> CommunityScreen(
                                        uiState = uiState,
                                        onWritePost = viewModel::requestPostComposer,
                                        onReportPost = viewModel::reportCommunityPost,
                                        onOpenComments = viewModel::openCommentsSheet,
                                        onToggleLike = viewModel::togglePostLike,
                                        onToggleSave = viewModel::toggleSavePost,
                                        onSharePost = shareCommunityPost,
                                        onMessageAuthor = viewModel::openChatWith,
                                        onOpenAuthorProfile = viewModel::openUserProfile
                                    )

                                    BottomNavDestination.BLOOD -> BloodDonorScreen(
                                        uiState = uiState,
                                        onSelectBloodGroup = viewModel::selectBloodGroup,
                                        onToggleAvailableOnly = viewModel::toggleOnlyAvailableDonors,
                                        onBecomeDonor = viewModel::requestDonorRegistration,
                                        onCall = { dialPhoneNumber(context, it) },
                                        onWhatsAppDonor = { donor ->
                                            openWhatsApp(context, donor.whatsappNumber, donor.phone)
                                        },
                                        onShareDonor = shareDonor,
                                        onMessageDonor = viewModel::openChatWith,
                                        onDeleteDonor = viewModel::deleteBloodDonor
                                    )

                                    BottomNavDestination.TRANSPORT -> TransportScreen(
                                        uiState = uiState,
                                        onSelectTransportMode = viewModel::selectTransportMode,
                                        onCall = { dialPhoneNumber(context, it) },
                                        onOpenReviews = viewModel::openReviewsSheet
                                    )

                                    BottomNavDestination.PROFILE -> ProfileAdminScreen(
                                        uiState = uiState,
                                        onSelectLanguage = viewModel::setLanguage,
                                        onSelectThemePalette = viewModel::setThemePalette,
                                        onSelectThemeMode = viewModel::setThemeMode,
                                        onOpenAuth = viewModel::openAuthDialog,
                                        onSignOut = viewModel::signOut,
                                        onOpenDonorForm = viewModel::requestDonorRegistration,
                                        onOpenSubmitService = viewModel::requestSubmitService,
                                        onUploadAvatar = viewModel::uploadProfilePhoto,
                                        onEditNameClick = viewModel::openEditNameDialog,
                                        onOpenInbox = viewModel::openInbox,
                                        onToggleSavePost = viewModel::toggleSavePost,
                                        onOpenSavedPostComments = viewModel::openCommentsSheet,
                                        onOpenSavedPostDetail = viewModel::openPostDetail,
                                        onShareSavedPost = shareCommunityPost,
                                        onApproveSubmission = viewModel::approvePendingSubmission,
                                        onRejectSubmission = viewModel::rejectPendingSubmission,
                                        onAddSlideClick = viewModel::openAddSlideSheet,
                                        onToggleSlideActive = viewModel::toggleSlideActive,
                                        onMoveSlideUp = viewModel::moveSlideUp,
                                        onMoveSlideDown = viewModel::moveSlideDown,
                                        onDeleteSlide = viewModel::deleteHeroSlide
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (uiState.showAuthDialog) {
                AuthDialog(
                    isLiveBackend = viewModel.isLiveBackendConnected(),
                    isLoading = uiState.isAuthenticating,
                    errorMessage = uiState.authError,
                    onDismiss = viewModel::dismissAuthDialog,
                    onSignInEmail = viewModel::signInWithEmail,
                    onSignUpEmail = viewModel::signUpWithEmail,
                    onGoogleOAuthClick = { openExternalUrl(context, viewModel.googleAuthUrl()) }
                )
            }

            if (uiState.showDonorFormSheet) {
                DonorFormSheet(
                    existingDonor = uiState.myDonorProfile,
                    defaultName = uiState.session?.displayName ?: "",
                    defaultUpazila = uiState.selectedUpazila,
                    onDismiss = viewModel::dismissDonorForm,
                    onSave = viewModel::saveBloodDonor
                )
            }

            if (uiState.showSubmitServiceSheet) {
                SubmitServiceSheet(
                    isAdmin = uiState.isAdmin,
                    defaultUpazila = uiState.selectedUpazila,
                    onDismiss = viewModel::dismissSubmitServiceForm,
                    onSubmit = viewModel::submitServiceEntry
                )
            }

            if (uiState.showPostComposerSheet) {
                PostComposerSheet(
                    defaultUpazila = uiState.selectedUpazila,
                    isPublishing = uiState.isPublishingPost,
                    onDismiss = viewModel::dismissPostComposer,
                    onPublish = viewModel::publishCommunityPost
                )
            }

            if (uiState.showSportsFormSheet) {
                SportsEventFormSheet(
                    editingEvent = uiState.editingSportsEvent,
                    defaultUpazila = uiState.selectedUpazila,
                    isPublishing = uiState.isPublishingMatch,
                    onDismiss = viewModel::dismissSportsForm,
                    onPublishNew = viewModel::publishSportsEvent,
                    onUpdateExisting = viewModel::updateSportsEventStatus
                )
            }

            if (uiState.showAddSlideSheet && uiState.isAdmin) {
                AddHeroSlideSheet(
                    isUploading = uiState.isUploadingSlide,
                    onDismiss = viewModel::dismissAddSlideSheet,
                    onSaveSlide = viewModel::addHeroSlide
                )
            }

                        uiState.activeReviewTarget?.let { target ->
                            ItemReviewsSheet(
                                target = target,
                                reviews = uiState.reviewsFor(target.itemId),
                                isLoggedIn = uiState.isLoggedIn,
                                profilesById = uiState.profilesById,
                                onDismiss = viewModel::dismissReviewsSheet,
                                onRequestLogin = viewModel::openAuthDialog,
                                onSubmitReview = viewModel::submitReview
                            )
                        }

                        uiState.activePostDetail?.let { detailPost ->
                            val isOfficialPost = detailPost.isOfficial ||
                                detailPost.userId == com.example.data.model.SirajganjConstants.OFFICIAL_ADMIN_USER_ID ||
                                detailPost.authorName.trim().equals("আমার সিরাজগঞ্জ", ignoreCase = true) ||
                                uiState.isAdminUser(detailPost.userId)
                            PostDetailSheet(
                                post = detailPost,
                                isOfficialPost = isOfficialPost,
                                authorAvatarUrl = uiState.avatarUrlFor(detailPost.userId, detailPost.avatarUrl),
                                likeCount = uiState.likeCountFor(detailPost.id),
                                isLiked = uiState.isPostLikedByMe(detailPost.id),
                                commentCount = uiState.commentsFor(detailPost.id).size,
                                isSaved = uiState.isPostSaved(detailPost.id),
                                onDismiss = viewModel::dismissPostDetail,
                                onToggleLike = { viewModel.togglePostLike(detailPost.id) },
                                onOpenComments = {
                                    viewModel.dismissPostDetail()
                                    viewModel.openCommentsSheet(detailPost)
                                },
                                onShare = { shareCommunityPost(detailPost) },
                                onToggleSave = { viewModel.toggleSavePost(detailPost.id) }
                            )
                        }

                        uiState.activeCommentsPost?.let { post ->
                            PostCommentsSheet(
                                post = post,
                                comments = uiState.commentsFor(post.id),
                                isLoggedIn = uiState.isLoggedIn,
                                isLoading = uiState.isLoadingComments,
                                isSubmitting = uiState.isSubmittingComment,
                                profilesById = uiState.profilesById,
                                currentUserId = uiState.session?.id.orEmpty(),
                                currentUserName = uiState.session?.displayName.orEmpty(),
                                currentUserAvatarUrl = uiState.session?.avatarUrl,
                                isCurrentUserAdmin = uiState.isAdmin,
                                onDismiss = viewModel::dismissCommentsSheet,
                                onRequestLogin = viewModel::openAuthDialog,
                                onSubmitComment = viewModel::submitPostComment,
                                onOpenAuthorProfile = { target ->
                                    viewModel.openUserProfile(target)
                                },
                                onMessageAuthor = { target ->
                                    viewModel.dismissCommentsSheet()
                                    viewModel.openChatWith(target)
                                }
                            )
                        }

                        uiState.activeUserProfile?.let { target ->
                            val isOfficialProfile = target.userId == com.example.data.model.SirajganjConstants.OFFICIAL_ADMIN_USER_ID ||
                                target.name.trim().equals("আমার সিরাজগঞ্জ", ignoreCase = true) ||
                                uiState.isAdminUser(target.userId)
                            val profileBio = uiState.profilesById[target.userId]?.bio
                            UserProfileSheet(
                                target = target,
                                isOfficial = isOfficialProfile,
                                bio = profileBio,
                                onDismiss = viewModel::dismissUserProfile,
                                onMessageClick = {
                                    viewModel.dismissUserProfile()
                                    viewModel.dismissCommentsSheet()
                                    viewModel.openChatWith(target)
                                }
                            )
                        }

                        if (uiState.showEditNameDialog && uiState.session != null) {
                            var editedName by remember(uiState.session?.displayName) {
                                mutableStateOf(uiState.session?.displayName.orEmpty())
                            }
                            var editedBio by remember(uiState.session?.bio) {
                                mutableStateOf(uiState.session?.bio.orEmpty())
                            }
                            val wordCount = remember(editedBio) {
                                editedBio.trim().takeIf { it.isNotEmpty() }
                                    ?.split(Regex("\\s+"))
                                    ?.size ?: 0
                            }
                            val isBioOverLimit = wordCount > 100 || editedBio.length > 600
                            AlertDialog(
                                onDismissRequest = viewModel::dismissEditNameDialog,
                                title = { Text(appStrings.editProfileTitle, fontWeight = FontWeight.Bold) },
                                text = {
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        OutlinedTextField(
                                            value = editedName,
                                            onValueChange = { editedName = it },
                                            label = { Text(appStrings.fullNameLabel) },
                                            singleLine = true,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("edit_name_input")
                                        )
                                        OutlinedTextField(
                                            value = editedBio,
                                            onValueChange = { next ->
                                                if (next.length <= 600) {
                                                    editedBio = next
                                                }
                                            },
                                            label = { Text(appStrings.bioLabel) },
                                            placeholder = { Text(appStrings.bioPlaceholder) },
                                            minLines = 3,
                                            maxLines = 5,
                                            isError = isBioOverLimit,
                                            supportingText = {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Text(
                                                        text = appStrings.bioWordCharCountHint,
                                                        style = MaterialTheme.typography.labelSmall
                                                    )
                                                    Text(
                                                        text = "$wordCount/100 • ${editedBio.length}/600",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = if (isBioOverLimit) {
                                                            MaterialTheme.colorScheme.error
                                                        } else {
                                                            MaterialTheme.colorScheme.onSurfaceVariant
                                                        }
                                                    )
                                                }
                                            },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("edit_bio_input")
                                        )
                                    }
                                },
                                confirmButton = {
                                    TextButton(
                                        onClick = { viewModel.updateProfileNameAndBio(editedName, editedBio) },
                                        enabled = editedName.isNotBlank() && !isBioOverLimit && !uiState.isUpdatingProfile,
                                        modifier = Modifier.testTag("edit_name_save_button")
                                    ) {
                                        Text(appStrings.saveButton, fontWeight = FontWeight.Bold)
                                    }
                                },
                                dismissButton = {
                                    TextButton(onClick = viewModel::dismissEditNameDialog) {
                                        Text(appStrings.closeLabel)
                                    }
                                }
                            )
                        }

                        if (uiState.showInboxSheet) {
                            InboxScreenOverlay(
                                conversations = uiState.conversations,
                                onSelectConversation = { convo ->
                                    viewModel.openChatWith(
                                        ChatPartnerTarget(
                                            userId = convo.partnerId,
                                            name = convo.partnerName,
                                            avatarUrl = convo.partnerAvatarUrl,
                                            isBloodContext = convo.isBloodContext
                                        )
                                    )
                                },
                                onClose = viewModel::dismissInbox
                            )
                        }

                        uiState.activeChatPartner?.let { partner ->
                            val currentUserId = uiState.session?.id.orEmpty()
                            ChatThreadScreenOverlay(
                                partner = partner,
                                currentUserId = currentUserId,
                                messages = uiState.messagesForPartner(partner.userId),
                                isSending = uiState.isSendingMessage,
                                onSendMessage = viewModel::sendChatMessage,
                                onClose = viewModel::closeChat
                            )
                        }

                        val popup = uiState.activePopup
                        if (popup != null && !uiState.popupDismissedThisSession) {
                            AppPopupDialog(
                                popup = popup,
                                onDismiss = viewModel::dismissAppPopup,
                                onActionClick = { url -> openExternalUrl(context, url) }
                            )
                        }
                }
            }
        }
    }
}

private fun navIconFor(dest: BottomNavDestination, selected: Boolean) = when (dest) {
    BottomNavDestination.HOME -> if (selected) Icons.Rounded.Home else Icons.Outlined.Home
    BottomNavDestination.COMMUNITY -> if (selected) Icons.Rounded.Forum else Icons.Outlined.Forum
    BottomNavDestination.BLOOD -> if (selected) Icons.Rounded.Bloodtype else Icons.Outlined.Bloodtype
    BottomNavDestination.TRANSPORT -> if (selected) Icons.Rounded.DirectionsBus else Icons.Outlined.DirectionsBus
    BottomNavDestination.PROFILE -> if (selected) Icons.Rounded.Person else Icons.Outlined.Person
}
