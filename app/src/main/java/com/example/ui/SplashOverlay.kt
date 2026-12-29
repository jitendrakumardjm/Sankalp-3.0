package com.example.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.i18n.appStrings
import com.example.ui.theme.DisplayLatinFont
import com.example.ui.theme.IvoryBackground
import com.example.ui.theme.SplashAccentDot
import com.example.ui.theme.SplashBrandTeal
import com.example.ui.theme.SplashBrandTealDeep
import com.example.ui.theme.glassStyle

private const val SPLASH_EXIT_DURATION_MS = 400

/**
 * Ultra-fast launch splash overlay with zero artificial multi-second wait timer.
 * Renders the Sankalp main logo and the "Designed & Built by DJM" frosted-glass credit
 * on frame 0 while the real app mounts underneath, then smoothly fades out in 400ms.
 */
@Composable
fun SankalpSplashOverlay(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val s = appStrings()
    val exitProgress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        // Wait exactly one rendered frame so the branded logo is painted cleanly, then fade right out.
        withFrameNanos { }
        exitProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = SPLASH_EXIT_DURATION_MS,
                easing = FastOutSlowInEasing,
            ),
        )
        onFinished()
    }

    val p = exitProgress.value
    Box(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer {
                alpha = (1f - p).coerceIn(0f, 1f)
            }
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        SplashBrandTeal,
                        SplashBrandTealDeep,
                    ),
                ),
            )
            .testTag("splash_overlay"),
        contentAlignment = Alignment.Center,
    ) {
        // Subtle radial glow behind the main logo for refined optical depth
        Box(
            modifier = Modifier
                .size(260.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.14f),
                            SplashAccentDot.copy(alpha = 0.08f),
                            Color.Transparent,
                        ),
                    ),
                    shape = CircleShape,
                ),
        )

        Column(
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 32.dp)
                .graphicsLayer {
                    val scale = 1f + (p * 0.035f)
                    scaleX = scale
                    scaleY = scale
                },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            // Frosted glass outer frame cradling the Sankalp logo
            Surface(
                shape = RoundedCornerShape(30.dp),
                color = Color.White.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.30f)),
                modifier = Modifier.size(116.dp),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(7.dp),
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_sankalp_logo_1798487442967),
                        contentDescription = s.cdAppLogo,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(24.dp)),
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            Text(
                text = s.appName,
                fontFamily = DisplayLatinFont,
                fontWeight = FontWeight.Bold,
                fontSize = 32.sp,
                letterSpacing = 1.4.sp,
                color = IvoryBackground,
            )

            Spacer(Modifier.height(14.dp))

            DjmCreditBadge(
                onDarkBrandBackground = true,
                modifier = Modifier.testTag("splash_credit_text"),
            )
        }
    }
}

/**
 * Refined English credit pill ("Designed & Built by DJM") shared by the instant splash overlay
 * and the footer of the Welcome / Sign-In screen.
 */
@Composable
fun DjmCreditBadge(
    onDarkBrandBackground: Boolean,
    modifier: Modifier = Modifier,
) {
    val glass = glassStyle()
    val prefix = stringResource(R.string.credit_prefix)
    val author = stringResource(R.string.credit_author_djm)

    val containerColor = if (onDarkBrandBackground) {
        Color.White.copy(alpha = 0.10f)
    } else if (glass.enabled) {
        glass.cardFill(MaterialTheme.colorScheme.surfaceContainerLowest)
    } else {
        MaterialTheme.colorScheme.surfaceContainerLow
    }

    val borderStroke = if (onDarkBrandBackground) {
        BorderStroke(1.dp, Color.White.copy(alpha = 0.24f))
    } else {
        glass.border(1.dp)
            ?: BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
    }

    val dotColor = if (onDarkBrandBackground) {
        SplashAccentDot
    } else {
        MaterialTheme.colorScheme.primary
    }

    val prefixColor = if (onDarkBrandBackground) {
        IvoryBackground.copy(alpha = 0.80f)
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    val authorColor = if (onDarkBrandBackground) {
        IvoryBackground
    } else {
        MaterialTheme.colorScheme.primary
    }

    val styledCredit = buildAnnotatedString {
        withStyle(
            SpanStyle(
                color = prefixColor,
                fontWeight = FontWeight.Medium,
            ),
        ) {
            append("$prefix ")
        }
        withStyle(
            SpanStyle(
                color = authorColor,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.8.sp,
            ),
        ) {
            append(author)
        }
    }

    Surface(
        shape = RoundedCornerShape(999.dp),
        color = containerColor,
        border = borderStroke,
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .background(dotColor, CircleShape),
            )
            Text(
                text = styledCredit,
                fontFamily = DisplayLatinFont,
                fontSize = 11.5.sp,
                letterSpacing = 0.8.sp,
                maxLines = 1,
            )
        }
    }
}
