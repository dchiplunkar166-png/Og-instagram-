package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.GrandHotelFontFamily
import com.example.ui.theme.IgAmber
import com.example.ui.theme.IgMagenta
import com.example.ui.theme.LikeRed
import com.example.ui.theme.LocalOgColors
import com.example.ui.theme.LocalReducedMotion
import com.example.ui.theme.OgStoryGradient
import com.example.ui.theme.closeFriendsBrush
import com.example.ui.theme.ogBrandBrush

@Composable
fun OgCameraLogo(
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    darkVariant: Boolean = LocalOgColors.current.isDark
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = w * 0.085f
        val brush = Brush.linearGradient(
            colors = listOf(IgAmber, IgMagenta, ElectricPurple, ElectricBlue),
            start = Offset(0f, h),
            end = Offset(w, 0f)
        )
        drawRoundRect(
            brush = brush,
            topLeft = Offset(stroke / 2, stroke / 2),
            size = Size(w - stroke, h - stroke),
            cornerRadius = CornerRadius(w * 0.28f, w * 0.28f),
            style = Stroke(width = stroke)
        )
        drawCircle(
            brush = brush,
            radius = w * 0.23f,
            center = Offset(w / 2f, h / 2f),
            style = Stroke(width = stroke)
        )
        drawCircle(
            color = if (darkVariant) Color.White else ElectricPurple,
            radius = w * 0.065f,
            center = Offset(w * 0.75f, h * 0.25f)
        )
    }
}

@Composable
fun OgWordmark(
    modifier: Modifier = Modifier,
    text: String = "OG Instagram",
    fontSizeSp: Float = 28f
) {
    Text(
        text = text,
        fontFamily = GrandHotelFontFamily,
        fontSize = fontSizeSp.sp,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = modifier
    )
}

@Composable
fun OgMediaImage(
    mediaUri: String,
    fallbackResName: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val context = LocalContext.current
    val resId = context.resources.getIdentifier(
        fallbackResName.ifBlank { "img_feed_neon_city" },
        "drawable",
        context.packageName
    ).let { if (it != 0) it else R.drawable.img_feed_neon_city }

    if (mediaUri.isNotBlank()) {
        AsyncImage(
            model = mediaUri,
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = contentScale,
            placeholder = painterResource(resId),
            error = painterResource(resId)
        )
    } else {
        Image(
            painter = painterResource(resId),
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = contentScale
        )
    }
}

@Composable
fun OgAvatar(
    avatarUri: String,
    avatarResName: String,
    contentDescription: String?,
    size: Dp = 40.dp,
    hasStoryRing: Boolean = false,
    isCloseFriends: Boolean = false,
    isViewed: Boolean = false,
    animatedRing: Boolean = false,
    customRingColor: Color? = null,
    onClick: (() -> Unit)? = null
) {
    val reducedMotion = LocalReducedMotion.current
    val ogColors = LocalOgColors.current
    val infiniteTransition = rememberInfiniteTransition(label = "ring")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ringRotation"
    )

    val ringModifier = when {
        !hasStoryRing -> Modifier
        isCloseFriends -> Modifier.border(2.5.dp, closeFriendsBrush(), CircleShape)
        isViewed -> Modifier.border(1.5.dp, ogColors.border, CircleShape)
        customRingColor != null -> Modifier.border(2.5.dp, customRingColor, CircleShape)
        else -> Modifier.border(2.5.dp, ogBrandBrush(), CircleShape)
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(size + if (hasStoryRing) 8.dp else 0.dp)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
    ) {
        if (hasStoryRing) {
            Box(
                modifier = Modifier
                    .size(size + 8.dp)
                    .then(
                        if (animatedRing && !reducedMotion && !isViewed) {
                            Modifier.rotate(rotation)
                        } else Modifier
                    )
                    .then(ringModifier)
            )
        }
        OgMediaImage(
            mediaUri = avatarUri,
            fallbackResName = avatarResName,
            contentDescription = contentDescription,
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(ogColors.cardSurface)
        )
    }
}

@Composable
fun OgShimmerBox(modifier: Modifier = Modifier) {
    val ogColors = LocalOgColors.current
    val reducedMotion = LocalReducedMotion.current
    val alpha = if (reducedMotion) 0.5f else {
        val transition = rememberInfiniteTransition(label = "shimmer")
        val a by transition.animateFloat(
            initialValue = 0.25f,
            targetValue = 0.6f,
            animationSpec = infiniteRepeatable(
                animation = tween(900),
                repeatMode = RepeatMode.Reverse
            ),
            label = "shimmerAlpha"
        )
        a
    }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(ogColors.cardSurface.copy(alpha = alpha))
    )
}

@Composable
fun BoxScope.DoubleTapHeartOverlay(visible: Boolean, scale: Float) {
    if (visible) {
        Icon(
            imageVector = Icons.Filled.Favorite,
            contentDescription = null,
            tint = LikeRed.copy(alpha = 0.92f),
            modifier = Modifier
                .align(Alignment.Center)
                .size(96.dp)
                .scale(scale)
        )
    }
}
