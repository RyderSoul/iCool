package com.example.c001apk.compose.ui.viewer

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BrokenImage
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Collections
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.HighQuality
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableFloatState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImagePainter
import coil.compose.SubcomposeAsyncImage
import coil.compose.SubcomposeAsyncImageContent
import coil.request.ImageRequest
import com.example.c001apk.compose.ui.theme.PureBlackIosColors
import com.example.c001apk.compose.util.CookieUtil
import com.example.c001apk.compose.util.HeaderSanitizer
import com.example.c001apk.compose.util.ImageShowUtil
import com.example.c001apk.compose.util.NetWorkUtil
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.abs

private data class ViewerImageItem(
    val thumbnailUrl: String,
    val originUrl: String,
) {
    val hasDistinctOrigin: Boolean
        get() = originUrl.isNotBlank() && originUrl != thumbnailUrl
}

private enum class GestureMode {
    NONE,
    TRANSFORM,
    DISMISS,
}

class ImageViewerActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)

        val thumbnailUrls = intent.getStringArrayListExtra(EXTRA_THUMBNAIL_URLS).orEmpty()
        val originUrls = intent.getStringArrayListExtra(EXTRA_ORIGIN_URLS).orEmpty()
        val count = maxOf(thumbnailUrls.size, originUrls.size)
        val items = (0 until count).mapNotNull { index ->
            val thumb = thumbnailUrls.getOrNull(index).orEmpty()
            val origin = originUrls.getOrNull(index).orEmpty()
            val resolvedThumb = thumb.ifBlank { origin }
            val resolvedOrigin = origin.ifBlank { thumb }
            if (resolvedThumb.isBlank() && resolvedOrigin.isBlank()) {
                null
            } else {
                ViewerImageItem(
                    thumbnailUrl = resolvedThumb,
                    originUrl = resolvedOrigin,
                )
            }
        }

        if (items.isEmpty()) {
            finish()
            return
        }

        val initialPosition = intent.getIntExtra(EXTRA_INITIAL_POSITION, 0)
            .coerceIn(0, items.lastIndex)
        val cookie = intent.getStringExtra(EXTRA_COOKIE)
            ?.let { HeaderSanitizer.sanitizeHeaderValue(it) }
            ?.takeIf { it.isNotEmpty() }
        val userAgent = intent.getStringExtra(EXTRA_USER_AGENT)
            ?.takeIf { it.isNotBlank() }
            ?.let { HeaderSanitizer.safeUserAgent(it) }

        val autoLoadOrigin = when (CookieUtil.imageQuality) {
            0 -> NetWorkUtil.isWifiConnected()
            1 -> true
            else -> false
        }

        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                ImageViewerScreen(
                    items = items,
                    initialPosition = initialPosition,
                    autoLoadOrigin = autoLoadOrigin,
                    cookie = cookie,
                    userAgent = userAgent,
                    onClose = { finishViewer() },
                )
            }
        }
    }

    private fun finishViewer() {
        finish()
        @Suppress("DEPRECATION")
        overridePendingTransition(0, android.R.anim.fade_out)
    }

    companion object {
        private const val EXTRA_THUMBNAIL_URLS = "extra_thumbnail_urls"
        private const val EXTRA_ORIGIN_URLS = "extra_origin_urls"
        private const val EXTRA_INITIAL_POSITION = "extra_initial_position"
        private const val EXTRA_COOKIE = "extra_cookie"
        private const val EXTRA_USER_AGENT = "extra_user_agent"

        fun start(
            context: Context,
            thumbnailUrls: List<String>,
            originUrls: List<String>,
            initialPosition: Int = 0,
            cookie: String? = null,
            userAgent: String? = null,
        ) {
            if (thumbnailUrls.isEmpty() && originUrls.isEmpty()) return
            val intent = Intent(context, ImageViewerActivity::class.java).apply {
                putStringArrayListExtra(EXTRA_THUMBNAIL_URLS, ArrayList(thumbnailUrls))
                putStringArrayListExtra(EXTRA_ORIGIN_URLS, ArrayList(originUrls))
                putExtra(EXTRA_INITIAL_POSITION, initialPosition)
                putExtra(EXTRA_COOKIE, cookie)
                putExtra(EXTRA_USER_AGENT, userAgent)
                if (context.findActivity() == null) {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            }
            context.startActivity(intent)
        }

        private tailrec fun Context.findActivity(): Activity? = when (this) {
            is Activity -> this
            is ContextWrapper -> baseContext.findActivity()
            else -> null
        }
    }
}

@Composable
private fun ImageViewerScreen(
    items: List<ViewerImageItem>,
    initialPosition: Int,
    autoLoadOrigin: Boolean,
    cookie: String?,
    userAgent: String?,
    onClose: () -> Unit,
) {
    val context = LocalContext.current
    val pagerState = rememberPagerState(initialPage = initialPosition) { items.size }
    val originOverrideMap = remember { mutableStateMapOf<Int, Boolean>() }

    var showChrome by remember { mutableStateOf(true) }
    var isPagerScrollEnabled by remember { mutableStateOf(true) }
    val backgroundAlphaState = remember { mutableFloatStateOf(1f) }
    var isDraggingDismiss by remember { mutableStateOf(false) }

    LaunchedEffect(pagerState.currentPage) {
        isPagerScrollEnabled = true
        backgroundAlphaState.floatValue = 1f
        isDraggingDismiss = false
    }

    val currentPage = pagerState.currentPage
    val currentItem = items[currentPage]
    val isCurrentShowingOrigin = !currentItem.hasDistinctOrigin ||
        (originOverrideMap[currentPage] ?: autoLoadOrigin)
    val allOriginUrls = remember(items) { items.map { it.originUrl } }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .drawBehind {
                drawRect(
                    PureBlackIosColors.mediaViewerBackdrop.copy(
                        alpha = backgroundAlphaState.floatValue.coerceIn(0f, 1f)
                    )
                )
            },
    ) {
        HorizontalPager(
            state = pagerState,
            userScrollEnabled = isPagerScrollEnabled,
            beyondViewportPageCount = 1,
            modifier = Modifier.fillMaxSize(),
        ) { page ->
            val item = items[page]
            val pageShowOrigin = !item.hasDistinctOrigin ||
                (originOverrideMap[page] ?: autoLoadOrigin)
            val displayUrl = if (pageShowOrigin) item.originUrl else item.thumbnailUrl

            ZoomableImagePage(
                displayUrl = displayUrl,
                isCurrentPage = page == pagerState.currentPage,
                isShowingOrigin = pageShowOrigin,
                hasDistinctOrigin = item.hasDistinctOrigin,
                cookie = cookie,
                userAgent = userAgent,
                backgroundAlphaState = backgroundAlphaState,
                onLoadOrigin = { originOverrideMap[page] = true },
                onToggleChrome = { showChrome = !showChrome },
                onGestureDiscreteStateChanged = { canScrollPager, draggingDismiss ->
                    isPagerScrollEnabled = canScrollPager
                    isDraggingDismiss = draggingDismiss
                },
                onDismiss = onClose,
            )
        }

        val chromeVisible = showChrome && !isDraggingDismiss

        AnimatedVisibility(
            visible = chromeVisible,
            enter = fadeIn() + slideInVertically { -it / 2 },
            exit = fadeOut() + slideOutVertically { -it / 2 },
            modifier = Modifier.align(Alignment.TopCenter),
        ) {
            ViewerTopBar(
                currentIndex = currentPage,
                totalCount = items.size,
                showOriginBadge = isCurrentShowingOrigin,
                onClose = onClose,
            )
        }

        AnimatedVisibility(
            visible = chromeVisible,
            enter = fadeIn() + slideInVertically { it / 2 },
            exit = fadeOut() + slideOutVertically { it / 2 },
            modifier = Modifier.align(Alignment.BottomCenter),
        ) {
            ViewerBottomBar(
                showViewOriginButton = !isCurrentShowingOrigin && currentItem.hasDistinctOrigin,
                showSaveAll = items.size > 1,
                onViewOrigin = { originOverrideMap[currentPage] = true },
                onSave = {
                    ImageShowUtil.saveImage(context, currentItem.originUrl, userAgent)
                },
                onSaveAll = {
                    ImageShowUtil.saveAllImages(context, allOriginUrls, userAgent)
                },
                onShare = {
                    ImageShowUtil.shareImageUrl(context, currentItem.originUrl, userAgent)
                },
                onCopyUrl = {
                    ImageShowUtil.copyImageUrl(context, currentItem.originUrl)
                },
            )
        }
    }
}

@Composable
private fun ZoomableImagePage(
    displayUrl: String,
    isCurrentPage: Boolean,
    isShowingOrigin: Boolean,
    hasDistinctOrigin: Boolean,
    cookie: String?,
    userAgent: String?,
    backgroundAlphaState: MutableFloatState,
    onLoadOrigin: () -> Unit,
    onToggleChrome: () -> Unit,
    onGestureDiscreteStateChanged: (canScrollPager: Boolean, draggingDismiss: Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()

    var containerSize by remember { mutableStateOf(IntSize.Zero) }
    var intrinsicSize by remember { mutableStateOf(Size.Unspecified) }
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    var dismissOffsetY by remember { mutableFloatStateOf(0f) }
    var animJob by remember { mutableStateOf<Job?>(null) }
    var retryTrigger by remember { mutableIntStateOf(0) }

    val latestIsCurrentPage by rememberUpdatedState(isCurrentPage)
    val latestOnToggleChrome by rememberUpdatedState(onToggleChrome)
    val latestOnDismiss by rememberUpdatedState(onDismiss)

    fun clampOffset(targetOffset: Offset, targetScale: Float): Offset {
        if (targetScale <= 1f || containerSize.width == 0 || containerSize.height == 0) {
            return Offset.Zero
        }
        val cw = containerSize.width.toFloat()
        val ch = containerSize.height.toFloat()
        val fittedWidth: Float
        val fittedHeight: Float
        if (intrinsicSize.isSpecified && intrinsicSize.width > 0f && intrinsicSize.height > 0f) {
            val imageAspect = intrinsicSize.width / intrinsicSize.height
            val containerAspect = cw / ch
            if (imageAspect > containerAspect) {
                fittedWidth = cw
                fittedHeight = cw / imageAspect
            } else {
                fittedHeight = ch
                fittedWidth = ch * imageAspect
            }
        } else {
            fittedWidth = cw
            fittedHeight = ch
        }
        val maxX = ((fittedWidth * targetScale) - cw).coerceAtLeast(0f) / 2f
        val maxY = ((fittedHeight * targetScale) - ch).coerceAtLeast(0f) / 2f
        return Offset(
            x = targetOffset.x.coerceIn(-maxX, maxX),
            y = targetOffset.y.coerceIn(-maxY, maxY),
        )
    }

    LaunchedEffect(isCurrentPage) {
        if (!isCurrentPage) {
            animJob?.cancel()
            scale = 1f
            offset = Offset.Zero
            dismissOffsetY = 0f
        }
    }

    val canScrollPager by remember {
        derivedStateOf { scale <= 1.01f && dismissOffsetY <= 1f }
    }
    val draggingDismiss by remember {
        derivedStateOf { dismissOffsetY > 1f }
    }

    LaunchedEffect(isCurrentPage, canScrollPager, draggingDismiss) {
        if (isCurrentPage) {
            onGestureDiscreteStateChanged(canScrollPager, draggingDismiss)
        }
    }

    fun updateDismissOffset(nextY: Float) {
        dismissOffsetY = nextY
        if (latestIsCurrentPage) {
            val fraction = if (containerSize.height > 0) {
                (nextY / (containerSize.height * 0.45f)).coerceIn(0f, 1f)
            } else {
                0f
            }
            backgroundAlphaState.floatValue = 1f - fraction
        }
    }

    val imageRequest = remember(displayUrl, cookie, userAgent, retryTrigger) {
        val safeUa = userAgent?.takeIf { it.isNotBlank() }?.let { HeaderSanitizer.safeUserAgent(it) }
        val safeCookie = cookie?.let { HeaderSanitizer.sanitizeHeaderValue(it) }?.takeIf { it.isNotEmpty() }
        ImageRequest.Builder(context)
            .data(displayUrl)
            .apply {
                if (!safeUa.isNullOrBlank()) {
                    addHeader("User-Agent", safeUa)
                }
                if (!safeCookie.isNullOrBlank()) {
                    addHeader("Cookie", safeCookie)
                }
                if (retryTrigger > 0) {
                    setParameter("retry_trigger", retryTrigger, memoryCacheKey = null)
                }
            }
            .crossfade(true)
            .build()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onSizeChanged { containerSize = it }
            .pointerInput(Unit) {
                val dismissThresholdPx = with(density) { 140.dp.toPx() }
                val touchSlop = viewConfiguration.touchSlop
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    animJob?.cancel()
                    var mode = GestureMode.NONE
                    var totalPan = Offset.Zero
                    var slopPassed = false

                    do {
                        val event = awaitPointerEvent()
                        if (event.changes.any { it.isConsumed }) {
                            break
                        }
                        val pressed = event.changes.filter { it.pressed }
                        if (pressed.isEmpty()) {
                            break
                        }

                        if (pressed.size >= 2) {
                            mode = GestureMode.TRANSFORM
                            val zoomChange = event.calculateZoom()
                            val panChange = event.calculatePan()
                            val centroid = event.calculateCentroid(useCurrent = false)
                            val center = Offset(
                                containerSize.width / 2f,
                                containerSize.height / 2f,
                            )
                            val safeCentroid = if (centroid.isSpecified) centroid else center
                            val oldScale = scale
                            val newScale = (oldScale * zoomChange).coerceIn(0.85f, 4f)
                            val scaleFactor = if (oldScale > 0f) newScale / oldScale else 1f
                            val rawOffset = offset * scaleFactor +
                                (safeCentroid - center) * (1f - scaleFactor) +
                                panChange
                            scale = newScale
                            offset = clampOffset(rawOffset, newScale)
                            updateDismissOffset(0f)
                            event.changes.forEach { it.consume() }
                        } else if (scale > 1.01f || mode == GestureMode.TRANSFORM) {
                            val panChange = event.calculatePan()
                            totalPan += panChange
                            if (!slopPassed && totalPan.getDistance() > touchSlop) {
                                slopPassed = true
                                mode = GestureMode.TRANSFORM
                            }
                            if (mode == GestureMode.TRANSFORM) {
                                offset = clampOffset(offset + panChange, scale)
                                event.changes.forEach { it.consume() }
                            }
                        } else {
                            val change = pressed.first()
                            val delta = change.positionChange()
                            totalPan += delta
                            if (mode == GestureMode.NONE && totalPan.getDistance() > touchSlop) {
                                if (totalPan.y > 0f && abs(totalPan.y) > abs(totalPan.x) * 1.1f) {
                                    mode = GestureMode.DISMISS
                                } else {
                                    break
                                }
                            }
                            if (mode == GestureMode.DISMISS) {
                                change.consume()
                                updateDismissOffset((dismissOffsetY + delta.y).coerceAtLeast(0f))
                            }
                        }
                    } while (event.changes.any { it.pressed })

                    if (mode == GestureMode.DISMISS) {
                        if (dismissOffsetY >= dismissThresholdPx) {
                            latestOnDismiss()
                        } else if (dismissOffsetY > 0f) {
                            val startY = dismissOffsetY
                            animJob = scope.launch {
                                val anim = Animatable(startY)
                                anim.animateTo(
                                    targetValue = 0f,
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioNoBouncy,
                                        stiffness = Spring.StiffnessMedium,
                                    ),
                                ) {
                                    updateDismissOffset(value)
                                }
                            }
                        }
                    } else if (mode == GestureMode.TRANSFORM && scale < 1f) {
                        val startScale = scale
                        val startOffset = offset
                        animJob = scope.launch {
                            val anim = Animatable(0f)
                            anim.animateTo(
                                targetValue = 1f,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioNoBouncy,
                                    stiffness = Spring.StiffnessMedium,
                                ),
                            ) {
                                scale = lerpFloat(startScale, 1f, value)
                                offset = Offset(
                                    x = lerpFloat(startOffset.x, 0f, value),
                                    y = lerpFloat(startOffset.y, 0f, value),
                                )
                            }
                        }
                    }
                }
            }
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = { latestOnToggleChrome() },
                    onDoubleTap = { tapOffset ->
                        animJob?.cancel()
                        val targetScale = if (scale > 1.05f) 1f else 2.5f
                        val targetOffset = if (targetScale == 1f) {
                            Offset.Zero
                        } else {
                            val center = Offset(
                                containerSize.width / 2f,
                                containerSize.height / 2f,
                            )
                            clampOffset((center - tapOffset) * (targetScale - 1f), targetScale)
                        }
                        val startScale = scale
                        val startOffset = offset
                        animJob = scope.launch {
                            val progress = Animatable(0f)
                            progress.animateTo(
                                targetValue = 1f,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioNoBouncy,
                                    stiffness = Spring.StiffnessMedium,
                                ),
                            ) {
                                scale = lerpFloat(startScale, targetScale, value)
                                offset = Offset(
                                    x = lerpFloat(startOffset.x, targetOffset.x, value),
                                    y = lerpFloat(startOffset.y, targetOffset.y, value),
                                )
                            }
                        }
                    },
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        SubcomposeAsyncImage(
            model = imageRequest,
            contentDescription = null,
            contentScale = ContentScale.Fit,
            onState = { state ->
                if (state is AsyncImagePainter.State.Success) {
                    intrinsicSize = state.painter.intrinsicSize
                }
            },
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val fraction = if (containerSize.height > 0) {
                        (dismissOffsetY / (containerSize.height * 0.45f)).coerceIn(0f, 1f)
                    } else {
                        0f
                    }
                    val dismissScale = 1f - fraction * 0.18f
                    scaleX = scale * dismissScale
                    scaleY = scale * dismissScale
                    translationX = offset.x
                    translationY = offset.y + dismissOffsetY
                },
        ) {
            val viewerContent = PureBlackIosColors.mediaOverlayContent
            val viewerBackdrop = PureBlackIosColors.mediaViewerBackdrop
            when (painter.state) {
                is AsyncImagePainter.State.Loading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(
                            color = viewerContent,
                            trackColor = viewerContent.copy(alpha = 0.2f),
                            strokeWidth = 3.dp,
                            modifier = Modifier.size(38.dp),
                        )
                    }
                }

                is AsyncImagePainter.State.Error -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(viewerBackdrop.copy(alpha = 0.6f))
                                .border(
                                    width = 1.dp,
                                    color = viewerContent.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(20.dp),
                                )
                                .padding(horizontal = 24.dp, vertical = 20.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.BrokenImage,
                                contentDescription = null,
                                tint = viewerContent.copy(alpha = 0.8f),
                                modifier = Modifier.size(34.dp),
                            )
                            Text(
                                text = "图片加载失败",
                                color = viewerContent.copy(alpha = 0.88f),
                                fontSize = 14.sp,
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Surface(
                                    onClick = { retryTrigger++ },
                                    shape = CircleShape,
                                    color = viewerContent.copy(alpha = 0.16f),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(
                                            horizontal = 16.dp,
                                            vertical = 8.dp,
                                        ),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Refresh,
                                            contentDescription = null,
                                            tint = viewerContent,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Text(
                                            text = "重试",
                                            color = viewerContent,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Medium,
                                        )
                                    }
                                }
                                if (!isShowingOrigin && hasDistinctOrigin) {
                                    Surface(
                                        onClick = onLoadOrigin,
                                        shape = CircleShape,
                                        color = viewerContent.copy(alpha = 0.24f),
                                    ) {
                                        Text(
                                            text = "加载原图",
                                            color = viewerContent,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Medium,
                                            modifier = Modifier.padding(
                                                horizontal = 16.dp,
                                                vertical = 8.dp,
                                            ),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                else -> {
                    SubcomposeAsyncImageContent()
                }
            }
        }
    }
}

@Composable
private fun ViewerTopBar(
    currentIndex: Int,
    totalCount: Int,
    showOriginBadge: Boolean,
    onClose: () -> Unit,
) {
    val viewerContent = PureBlackIosColors.mediaOverlayContent
    val viewerPillFill = PureBlackIosColors.mediaViewerBackdrop.copy(alpha = 0.48f)
    val viewerPillBorder = viewerContent.copy(alpha = 0.14f)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Surface(
            onClick = onClose,
            shape = CircleShape,
            color = viewerPillFill,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .size(40.dp)
                .border(1.dp, viewerPillBorder, CircleShape),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "关闭",
                    tint = viewerContent,
                    modifier = Modifier.size(20.dp),
                )
            }
        }

        if (totalCount > 1) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .clip(CircleShape)
                    .background(viewerPillFill)
                    .border(1.dp, viewerPillBorder, CircleShape)
                    .padding(horizontal = 14.dp, vertical = 6.dp),
            ) {
                Text(
                    text = "${currentIndex + 1} / $totalCount",
                    color = viewerContent,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                )
            }
        }

        if (showOriginBadge) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .clip(CircleShape)
                    .background(viewerPillFill)
                    .border(1.dp, viewerPillBorder, CircleShape)
                    .padding(horizontal = 10.dp, vertical = 5.dp),
            ) {
                Text(
                    text = "原图",
                    color = viewerContent.copy(alpha = 0.92f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

@Composable
private fun ViewerBottomBar(
    showViewOriginButton: Boolean,
    showSaveAll: Boolean,
    onViewOrigin: () -> Unit,
    onSave: () -> Unit,
    onSaveAll: () -> Unit,
    onShare: () -> Unit,
    onCopyUrl: () -> Unit,
) {
    val viewerContent = PureBlackIosColors.mediaOverlayContent
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 16.dp),
    ) {
        if (showViewOriginButton) {
            Surface(
                onClick = onViewOrigin,
                shape = CircleShape,
                color = PureBlackIosColors.mediaViewerSurface,
                modifier = Modifier.border(
                    width = 1.dp,
                    color = viewerContent.copy(alpha = 0.18f),
                    shape = CircleShape,
                ),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.HighQuality,
                        contentDescription = null,
                        tint = viewerContent,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "查看原图",
                        color = viewerContent,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier
                .widthIn(max = 420.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(PureBlackIosColors.mediaViewerSurface)
                .border(
                    width = 1.dp,
                    color = viewerContent.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(28.dp),
                )
                .padding(horizontal = 12.dp, vertical = 6.dp),
        ) {
            ViewerActionItem(
                icon = Icons.Rounded.Download,
                label = "保存",
                onClick = onSave,
            )
            if (showSaveAll) {
                ViewerActionItem(
                    icon = Icons.Rounded.Collections,
                    label = "全部保存",
                    onClick = onSaveAll,
                )
            }
            ViewerActionItem(
                icon = Icons.Rounded.Share,
                label = "分享",
                onClick = onShare,
            )
            ViewerActionItem(
                icon = Icons.Rounded.ContentCopy,
                label = "复制链接",
                onClick = onCopyUrl,
            )
        }
    }
}

@Composable
private fun ViewerActionItem(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
) {
    val viewerContent = PureBlackIosColors.mediaOverlayContent
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = viewerContent,
            modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.size(3.dp))
        Text(
            text = label,
            color = viewerContent.copy(alpha = 0.9f),
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}

private fun lerpFloat(start: Float, stop: Float, fraction: Float): Float =
    start + (stop - start) * fraction
