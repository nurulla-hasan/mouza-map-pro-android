package com.mouzamappro.app.navigation

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.icon.MmpIcons
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme
import com.mouzamappro.core.designsystem.ui.Badge
import com.mouzamappro.core.designsystem.ui.BadgeSize
import com.mouzamappro.core.designsystem.ui.BadgeVariant
import kotlinx.coroutines.delay

/** One promotional slide shown in the Home hero carousel. */
internal data class HomeHeroSlide(
    val eyebrow: String,
    val title: String,
    val subtitle: String,
    val ctaLabel: String,
    val icon: ImageVector,
    val accent: Color,
    val badgeText: String?,
    val badgeVariant: BadgeVariant,
)

private val HeroSlideHeight = 144.dp
private const val HeroAutoAdvanceMillis = 5_000L

/**
 * Auto-advancing hero image carousel for the Home dashboard.
 *
 * Each slide currently renders token-driven placeholder artwork; swapping in real
 * backend images later only requires replacing [HeroSlideArtwork] with an async image.
 */
@Composable
internal fun HomeHeroSlider(
    slides: List<HomeHeroSlide>,
    onSlideClick: (HomeHeroSlide) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (slides.isEmpty()) return
    val pagerState = rememberPagerState(pageCount = { slides.size })

    LaunchedEffect(pagerState) {
        while (true) {
            delay(HeroAutoAdvanceMillis)
            if (!pagerState.isScrollInProgress && pagerState.pageCount > 1) {
                val nextPage = (pagerState.currentPage + 1) % pagerState.pageCount
                pagerState.animateScrollToPage(nextPage)
            }
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
    ) {
        HorizontalPager(
            state = pagerState,
            pageSpacing = MmpSpacing.sm,
            modifier = Modifier.fillMaxWidth(),
        ) { page ->
            HeroSlideCard(
                slide = slides[page],
                onClick = { onSlideClick(slides[page]) },
            )
        }

        HeroPageIndicator(
            pageCount = slides.size,
            selectedPage = pagerState.currentPage,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun HeroPageIndicator(
    pageCount: Int,
    selectedPage: Int,
    modifier: Modifier = Modifier,
) {
    val colors = MmpTheme.colors

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(pageCount) { index ->
            val isSelected = index == selectedPage
            val indicatorWidth by animateDpAsState(
                targetValue = if (isSelected) MmpSpacing.xl else MmpSpacing.sm,
                label = "heroPageIndicatorWidth",
            )
            Box(
                modifier = Modifier
                    .padding(horizontal = 2.dp)
                    .height(6.dp)
                    .width(indicatorWidth)
                    .clip(CircleShape)
                    .background(
                        if (isSelected) colors.primary else colors.border,
                    ),
            )
        }
    }
}

@Composable
private fun HeroSlideCard(
    slide: HomeHeroSlide,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    Surface(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(HeroSlideHeight),
        shape = MmpRadius.shapeLg,
        color = colors.card,
        contentColor = colors.cardForeground,
        border = BorderStroke(1.dp, slide.accent.copy(alpha = 0.34f)),
        shadowElevation = if (colors.isDark) 0.dp else 2.dp,
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            HeroSlideArtwork(accent = slide.accent)

            Icon(
                imageVector = slide.icon,
                contentDescription = null,
                tint = slide.accent.copy(alpha = 0.16f),
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .offset(x = MmpSpacing.lg)
                    .size(108.dp),
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Surface(
                        shape = MmpRadius.shapeSm,
                        color = colors.highlight,
                        contentColor = colors.highlightForeground,
                        border = BorderStroke(1.dp, colors.highlightForeground.copy(alpha = 0.14f)),
                    ) {
                        Row(
                            modifier = Modifier.padding(
                                horizontal = MmpSpacing.sm,
                                vertical = 3.dp,
                            ),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = slide.icon,
                                contentDescription = null,
                                tint = colors.highlightForeground,
                                modifier = Modifier.size(12.dp),
                            )
                            Text(
                                text = slide.eyebrow,
                                style = typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = colors.highlightForeground,
                                maxLines = 1,
                            )
                        }
                    }

                    val badgeText = slide.badgeText
                    if (badgeText != null) {
                        Badge(
                            text = badgeText,
                            variant = slide.badgeVariant,
                            size = BadgeSize.Sm,
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = slide.title,
                        style = typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = colors.cardForeground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = slide.subtitle,
                        style = typography.labelMedium,
                        color = colors.foreground.copy(alpha = 0.78f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Surface(
                        shape = MmpRadius.shapeMd,
                        color = slide.accent,
                        contentColor = colors.primaryForeground,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                        ) {
                            Text(
                                text = slide.ctaLabel,
                                style = typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = colors.primaryForeground,
                                maxLines = 1,
                            )
                            Icon(
                                imageVector = MmpIcons.ArrowUpRight,
                                contentDescription = null,
                                tint = colors.primaryForeground,
                                modifier = Modifier.size(13.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroSlideArtwork(accent: Color) {
    val colors = MmpTheme.colors

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        accent.copy(alpha = 0.28f),
                        accent.copy(alpha = 0.12f),
                        accent.copy(alpha = 0.03f),
                    ),
                ),
            ),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height
            val rightCenter = Offset(width * 0.94f, height * 0.20f)

            drawCircle(
                color = accent.copy(alpha = 0.10f),
                radius = height * 0.72f,
                center = rightCenter,
                style = Stroke(width = 1.4.dp.toPx()),
            )
            drawCircle(
                color = accent.copy(alpha = 0.16f),
                radius = height * 0.46f,
                center = rightCenter,
                style = Stroke(
                    width = 1.1.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(9f, 9f)),
                ),
            )

            val plotPath = Path().apply {
                moveTo(width * 0.58f, height * 0.10f)
                lineTo(width * 0.90f, height * 0.20f)
                lineTo(width * 0.96f, height * 0.62f)
                lineTo(width * 0.74f, height * 0.82f)
                lineTo(width * 0.54f, height * 0.46f)
                close()
            }
            drawPath(
                path = plotPath,
                color = accent.copy(alpha = 0.12f),
                style = Stroke(width = 1.3.dp.toPx()),
            )

            drawCircle(
                color = accent.copy(alpha = 0.10f),
                radius = 5.dp.toPx(),
                center = Offset(width * 0.74f, height * 0.42f),
            )
        }
    }
}
