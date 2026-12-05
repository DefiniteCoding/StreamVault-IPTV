package com.streamvault.feature.catalog.presentation.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import coil3.compose.AsyncImage
import com.streamvault.core.ui.design.AppColors
import com.streamvault.core.ui.design.BrowseShapes
import com.streamvault.core.ui.design.FocusOverflowPadding
import com.streamvault.core.ui.design.LocalAppSpacing
import com.streamvault.core.ui.design.LocalAppTypeTokens
import com.streamvault.core.ui.design.shellHorizontalInset
import com.streamvault.core.ui.design.browsePrimaryButtonColors
import com.streamvault.core.ui.image.rememberCrossfadeImageModel
import com.streamvault.core.ui.interaction.TvButton
import kotlinx.coroutines.launch

/** Black at this alpha or more keeps white text at 4.5:1 over any artwork (see VodHeroScrimContrastTest). */
internal const val HeroScrimAlpha = 0.72f
private const val HeroScrimWidthFraction = 0.66f
private val HeroContentHeight = 280.dp
private val HeroFadeHeight = 36.dp
private const val BackdropVerticalBias = -0.5f
private val HeroPosterHeight = 208.dp
private val HeroPosterWidth = 139.dp

/** What a list must bleed (beyond its focus overflow) for [VodHero] to reach the screen edges through the shell inset. */
@Composable
fun heroEdgeBleed(): Dp = LocalAppSpacing.current.shellHorizontalInset - FocusOverflowPadding

/**
 * Lets the hero reach the screen edges: the shell pads its content by [shellHorizontalInset], and the list adds
 * [FocusOverflowPadding] above its first item, which would leave a band of canvas over the art.
 */
private fun Modifier.bleedToScreenEdges(horizontal: Dp, top: Dp): Modifier = layout { measurable, constraints ->
    val horizontalPx = horizontal.roundToPx()
    val topPx = top.roundToPx()
    val width = constraints.maxWidth + 2 * horizontalPx
    val placeable = measurable.measure(constraints.copy(minWidth = width, maxWidth = width))
    layout(constraints.maxWidth, placeable.height - topPx) { placeable.place(-horizontalPx, -topPx) }
}

/**
 * Full-width hero that scrolls with the list. With a backdrop, the art fills the hero and only the text region carries
 * a scrim; without one it is an opaque theme surface with the poster on the end side, so there is no overdraw.
 *
 * [topInset] extends the hero under a floating top bar; the copy stays clear of it.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun VodHero(
    model: VodHeroModel,
    actionLabel: String,
    onActionClick: () -> Unit,
    modifier: Modifier = Modifier,
    topInset: Dp = 0.dp,
    actionModifier: Modifier = Modifier
) {
    val type = LocalAppTypeTokens.current
    val spacing = LocalAppSpacing.current
    val hasBackdrop = model.backdropUrl != null
    // Over artwork the ink is fixed white on the scrim (rule 2); on the opaque surface it follows the theme.
    val primaryInk = if (hasBackdrop) Color.White else AppColors.TextPrimary
    val secondaryInk = if (hasBackdrop) Color.White else AppColors.TextSecondary
    // The hero is taller than its button, so the default focus scroll reveals only the button and leaves the top of
    // the panel clipped. Asking for the whole hero keeps it fully visible while its button is focused.
    val heroInView = remember { BringIntoViewRequester() }
    val scope = rememberCoroutineScope()
    Box(
        modifier = modifier
            .bleedToScreenEdges(horizontal = spacing.shellHorizontalInset, top = FocusOverflowPadding)
            .fillMaxWidth()
            .height(HeroContentHeight + topInset)
            .bringIntoViewRequester(heroInView)
            .background(if (hasBackdrop) AppColors.Canvas else AppColors.SurfaceElevated)
    ) {
        if (model.backdropUrl != null) {
            AsyncImage(
                model = rememberCrossfadeImageModel(model.backdropUrl),
                contentDescription = null,
                // The art starts below the floating bar so no face sits under it, and crops from the top so heads stay in.
                modifier = Modifier.fillMaxSize().padding(top = topInset),
                contentScale = ContentScale.Crop,
                alignment = BiasAlignment(horizontalBias = 1f, verticalBias = BackdropVerticalBias)
            )
            Box(
                modifier = Modifier
                    .padding(top = topInset)
                    .fillMaxHeight()
                    .fillMaxWidth(HeroScrimWidthFraction)
                    .background(
                        Brush.horizontalGradient(
                            0f to Color.Black.copy(alpha = HeroScrimAlpha),
                            0.7f to Color.Black.copy(alpha = HeroScrimAlpha * 0.85f),
                            1f to Color.Transparent
                        )
                    )
            )
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = topInset)
                    .fillMaxWidth()
                    .height(HeroFadeHeight)
                    .background(Brush.verticalGradient(listOf(AppColors.Canvas, Color.Transparent)))
            )
        } else if (model.posterUrl != null) {
            AsyncImage(
                model = rememberCrossfadeImageModel(model.posterUrl),
                contentDescription = null,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(top = topInset, end = spacing.screenGutter)
                    .size(width = HeroPosterWidth, height = HeroPosterHeight)
                    .clip(BrowseShapes.Artwork),
                contentScale = ContentScale.Crop
            )
        }
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(HeroFadeHeight)
                .background(Brush.verticalGradient(listOf(Color.Transparent, AppColors.Canvas)))
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = spacing.screenGutter, bottom = spacing.lg)
                .fillMaxWidth(0.55f)
                .padding(end = spacing.lg),
            verticalArrangement = Arrangement.spacedBy(spacing.xxs)
        ) {
            if (model.kicker.isNotBlank()) {
                Text(
                    text = type.kicker(model.kicker),
                    style = type.labelKicker,
                    color = secondaryInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = model.title,
                style = MaterialTheme.typography.displaySmall,
                color = primaryInk,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (model.metadata.isNotEmpty()) {
                Text(
                    text = model.metadata.joinToString("  ·  "),
                    style = MaterialTheme.typography.bodyMedium,
                    color = secondaryInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            // Two lines are always reserved so the plot arriving later does not move the title or the button.
            Text(
                text = model.plot,
                style = MaterialTheme.typography.bodyMedium,
                color = secondaryInk,
                minLines = 2,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            TvButton(
                onClick = onActionClick,
                modifier = Modifier
                    .padding(top = spacing.xs)
                    .then(actionModifier)
                    .onFocusChanged { if (it.hasFocus) scope.launch { heroInView.bringIntoView() } },
                colors = browsePrimaryButtonColors()
            ) {
                Text(text = actionLabel, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
