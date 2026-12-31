package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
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
import com.example.data.DemoDataProvider
import com.example.data.model.HeroSlide
import com.example.ui.i18n.LocalAppStrings
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import androidx.compose.runtime.snapshotFlow

fun landmarkDrawableRes(key: String?): Int = when (key) {
    "rabindra_kachari" -> R.drawable.img_rabindra_kachari_1798547597481
    "enayetpur_sharif" -> R.drawable.img_enayetpur_sharif_1798547598243
    "sirajganj_handloom" -> R.drawable.img_sirajganj_handloom_1798547598994
    else -> R.drawable.img_jamuna_hardpoint_1798547596825
}

@Composable
fun HeroCarousel(
    slides: List<HeroSlide>,
    selectedUpazilaLabel: String,
    emergencyCount: Int,
    healthCount: Int,
    donorCount: Int,
    emergencySuffix: String,
    healthSuffix: String,
    donorSuffix: String,
    onSlideClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    // Merge slides with built-in Sirajganj landmark slides if fewer than 2 are present
    val effectiveSlides = when {
        slides.isEmpty() -> DemoDataProvider.heroSlides
        slides.size == 1 -> {
            val existingTitles = slides.map { it.title.trim().lowercase() }.toSet()
            slides + DemoDataProvider.heroSlides.filter { it.title.trim().lowercase() !in existingTitles }
        }
        else -> slides
    }
    if (effectiveSlides.isEmpty()) return

    val s = LocalAppStrings.current
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { effectiveSlides.size })
    val isDragged by pagerState.interactionSource.collectIsDraggedAsState()
    val currentIsDragged by rememberUpdatedState(isDragged)

    LaunchedEffect(pagerState, effectiveSlides.size) {
        while (effectiveSlides.size > 1) {
            delay(4000L)
            if (currentIsDragged) {
                snapshotFlow { currentIsDragged }.first { !it }
                delay(1500L)
            }
            val next = (pagerState.currentPage + 1) % effectiveSlides.size
            try {
                pagerState.animateScrollToPage(
                    page = next,
                    animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing)
                )
            } catch (ce: CancellationException) {
                throw ce
            } catch (_: Exception) {
                // Ignore transient scroll interruptions and continue looping
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(186.dp)
            .clip(RoundedCornerShape(22.dp))
            .testTag("hero_carousel")
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            val slide = effectiveSlides[page]
            val localRes = landmarkDrawableRes(slide.localDrawableKey)
            val model: Any = slide.imageUrl?.takeIf { it.isNotBlank() } ?: localRes
            val previewPainter = if (LocalInspectionMode.current) {
                painterResource(localRes)
            } else null
            val validLink = slide.linkUrl?.trim()?.takeIf { it.isNotBlank() }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(
                        if (validLink != null) {
                            Modifier
                                .clickable(onClickLabel = slide.title) { onSlideClick(validLink) }
                                .testTag("hero_slide_clickable_${slide.id}")
                        } else {
                            Modifier
                        }
                    )
            ) {
                AsyncImage(
                    model = model,
                    contentDescription = slide.title,
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.72f),
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.52f),
                                    Color.Black.copy(alpha = 0.18f)
                                )
                            )
                        )
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.42f)
                                )
                            )
                        )
                )

                // Top-right tasteful translucent "স্পন্সরড" / "Sponsored" pill or external link badge
                if (slide.isSponsored || validLink != null) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 12.dp, end = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (slide.isSponsored) {
                            Surface(
                                shape = CircleShape,
                                color = Color.Black.copy(alpha = 0.42f),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                                modifier = Modifier.testTag("hero_slide_sponsored_badge_${slide.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = s.sponsoredBadge,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    if (validLink != null) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(12.dp)
                                        )
                                    }
                                }
                            }
                        } else if (validLink != null) {
                            Surface(
                                shape = CircleShape,
                                color = Color.Black.copy(alpha = 0.38f),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.3f))
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                    contentDescription = s.slideLinkUrlLabel,
                                    tint = Color.White,
                                    modifier = Modifier
                                        .padding(6.dp)
                                        .size(14.dp)
                                )
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 26.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                        modifier = Modifier.padding(end = if (slide.isSponsored || validLink != null) 84.dp else 0.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.85f)
                        ) {
                            Text(
                                text = selectedUpazilaLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Text(
                            text = slide.title,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (slide.subtitle.isNotBlank()) {
                            Text(
                                text = slide.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.94f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CarouselStatPill("$emergencyCount $emergencySuffix")
                        CarouselStatPill("$healthCount $healthSuffix")
                        CarouselStatPill("$donorCount $donorSuffix")
                    }
                }
            }
        }

        if (effectiveSlides.size > 1) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(effectiveSlides.size) { index ->
                    val isCurrent = pagerState.currentPage == index
                    val width by animateDpAsState(targetValue = if (isCurrent) 20.dp else 7.dp, label = "dot_w")
                    val color by animateColorAsState(
                        targetValue = if (isCurrent) Color.White else Color.White.copy(alpha = 0.48f),
                        label = "dot_c"
                    )
                    Box(
                        modifier = Modifier
                            .height(7.dp)
                            .width(width)
                            .clip(CircleShape)
                            .background(color)
                    )
                }
            }
        }
    }
}

@Composable
private fun CarouselStatPill(text: String) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = Color.White.copy(alpha = 0.2f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.32f))
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}
