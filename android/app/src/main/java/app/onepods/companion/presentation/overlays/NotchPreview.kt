package app.onepods.companion.presentation.overlays

import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import dev.chrisbanes.haze.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import app.onepods.companion.R
import app.onepods.companion.bluetooth.AACPManager.Companion.ControlCommandIdentifiers.LISTENING_MODE
import app.onepods.companion.data.*
import app.onepods.companion.presentation.components.available
import app.onepods.companion.presentation.components.rememberBlurAllowed
import app.onepods.companion.presentation.viewmodel.AirPodsUiState

private const val PillExpansionDelay = 75
private const val ExpandMillis = 240
private const val CollapseMillis = 205
private const val PillDelayMillis = 55
private val DragRange = 120.dp
private val ReturnSpring = spring<Float>(dampingRatio = .82f, stiffness = 520f)

internal fun shouldCollapse(dragDp: Float, velocityDp: Float): Boolean =
    dragDp <= -48f || (dragDp <= -6f && velocityDp <= -650f)

private enum class Phase { Compact, Expanded, Leaving }
private val ice = Color(0xFF99D6FF)
private val secondary = Color(0xFFBBBBBF)
private val order = listOf(NoiseControlMode.OFF, NoiseControlMode.TRANSPARENCY,
    NoiseControlMode.ADAPTIVE, NoiseControlMode.NOISE_CANCELLATION)

private fun NoiseControlMode.title() = when (this) {
    NoiseControlMode.OFF -> R.string.off
    NoiseControlMode.TRANSPARENCY -> R.string.transparency
    NoiseControlMode.ADAPTIVE -> R.string.adaptive
    NoiseControlMode.NOISE_CANCELLATION -> R.string.noise_cancellation
}

private fun AirPodsUiState.level(id: Int): Int? =
    if (!isLocallyConnected) null else battery.firstOrNull { it.component == id && it.available() }?.level

@Composable
internal fun NotchPreview(
    state: AirPodsUiState,
    haze: HazeState,
    request: suspend (NoiseControlMode) -> Boolean,
    dismiss: () -> Unit,
    startExpanded: Boolean = false,
    restorePill: () -> Unit = {},
) {
    val activity = LocalActivity.current as? androidx.activity.ComponentActivity ?: return
    val density = LocalDensity.current
    val top = WindowInsets.safeDrawing.asPaddingValues().calculateTopPadding() + if (startExpanded) 0.dp else 54.dp
    val latestDismiss by rememberUpdatedState(dismiss)
    val startedConnected = remember { state.isLocallyConnected }

    DisposableEffect(activity) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE) latestDismiss()
        }
        activity.lifecycle.addObserver(observer)
        onDispose {
            activity.lifecycle.removeObserver(observer)
        }
    }
    var phase by remember { mutableStateOf(if (startExpanded) Phase.Expanded else Phase.Compact) }
    val capsule = remember { Animatable(0f) }
    val expansion = remember { Animatable(0f) }
    val latestRestore by rememberUpdatedState(restorePill)
    val range = with(density) { DragRange.toPx() }
    var offset by remember { mutableFloatStateOf(0f) }
    var rebound by remember { mutableStateOf<Job?>(null) }
    val scope = rememberCoroutineScope()
    val drag = rememberDraggableState { delta ->
        offset = (offset + delta).coerceIn(-range, 0f)
    }
    val close = {
        rebound?.cancel()
        phase = Phase.Leaving
    }
    BackHandler { close() }
    LaunchedEffect(state.isLocallyConnected) {
        if (startedConnected && !state.isLocallyConnected) latestDismiss()
    }
    LaunchedEffect(phase) {
        when (phase) {
            Phase.Compact -> {
                capsule.animateTo(1f, tween(305, easing = FastOutSlowInEasing))
                delay(4000)
                close()
            }
            Phase.Expanded -> {
                coroutineScope {
                    launch { capsule.animateTo(0f, tween(275, easing = FastOutSlowInEasing)) }
                    launch { expansion.animateTo(1f, tween(ExpandMillis, delayMillis = if (startExpanded) 0 else PillExpansionDelay, easing = FastOutSlowInEasing)) }
                }
            }
            Phase.Leaving -> {
                if (expansion.value > 0f) coroutineScope {
                    launch { expansion.animateTo(0f, tween(CollapseMillis, easing = FastOutSlowInEasing)) }
                    if (!startExpanded) launch { capsule.animateTo(1f, tween(260, delayMillis = PillDelayMillis)) }
                }
                if (startExpanded) {
                    latestRestore()
                } else {
                    capsule.animateTo(0f, tween(240))
                }
                latestDismiss()
            }
        }
    }
    val active = state.controlStates[LISTENING_MODE]?.firstOrNull()?.toInt()
    val selected = NoiseControlMode.entries.getOrNull((active ?: 0) - 1)
    var pending by remember { mutableStateOf<NoiseControlMode?>(null) }
    var failed by remember { mutableStateOf(false) }
    val currentMode by rememberUpdatedState(selected)
    LaunchedEffect(pending) {
        val target = pending ?: return@LaunchedEffect
        val acknowledged = withTimeoutOrNull(2500) {
            if (!request(target)) return@withTimeoutOrNull false
            snapshotFlow { currentMode }.first { it == target }
            true
        } ?: false
        failed = !acknowledged
        pending = null
    }
    LaunchedEffect(failed) {
        if (failed) {
            delay(1800)
            failed = false
        }
    }
    Box(Modifier.fillMaxSize().semantics { isTraversalGroup = true }) {
        Box(Modifier.matchParentSize().clickable(remember { MutableInteractionSource() }, null,
            onClickLabel = stringResource(R.string.notch_dismiss), onClick = close))
        val aggregate = listOfNotNull(state.level(BatteryComponent.LEFT),state.level(BatteryComponent.RIGHT)).minOrNull()
        if (capsule.value > 0f) {
            Box(Modifier.align(Alignment.TopCenter).offset(y = top)
                .size(102.dp,48.dp).clip(CircleShape)
                .clickable(remember { MutableInteractionSource() },null,
                    enabled = phase == Phase.Compact && capsule.value > .2f, onClickLabel = stringResource(R.string.notch_expand),
                    role = Role.Button) { phase = Phase.Expanded }, contentAlignment = Alignment.Center) {
                CameraCapsule(capsule.value, aggregate, state.instance?.model?.budsRes ?: R.drawable.pod_buds)
            }
        }
        if (phase == Phase.Expanded || expansion.value > 0f) {
            val blurRadius = with(density) { 7.dp.toPx() }
            val allowBlur = !startExpanded && rememberBlurAllowed()
            Box(Modifier.align(Alignment.TopCenter).padding(top = top + 8.dp)
                .widthIn(max = 452.dp).fillMaxWidth().padding(horizontal = 16.dp)
                // Keep the gesture surface stationary while the card moves under the finger.
                .draggable(
                    state = drag,
                    orientation = Orientation.Vertical,
                    enabled = phase == Phase.Expanded,
                    startDragImmediately = rebound?.isActive == true,
                    onDragStarted = { rebound?.cancel() },
                    onDragStopped = { velocity ->
                        if (phase == Phase.Expanded) {
                            if (shouldCollapse(offset / density.density, velocity / density.density)) {
                                close()
                            } else if (offset != 0f) {
                                rebound = scope.launch {
                                    animate(offset, 0f, velocity, ReturnSpring) { value, _ ->
                                        offset = value.coerceIn(-range, range * .05f)
                                    }
                                    rebound = null
                                }
                            }
                        }
                    }
                )
                .graphicsLayer {
                    val entry = expansion.value
                    val pull = (-offset / range).coerceIn(0f, 1f)
                    val blur = blurRadius * (1f - entry)
                    transformOrigin = TransformOrigin(.5f, .12f)
                    translationY = offset * (1f - .45f * pull) - range * .15f * (1f - entry)
                    alpha = entry * (1f - .55f * pull)
                    scaleX = (.74f + entry * .26f) * (1f - .19f * pull)
                    scaleY = scaleX
                    if (blur > .2f && allowBlur) renderEffect = BlurEffect(blur, blur, TileMode.Decal)
                }) {
                AlertCard(state, selected, pending, failed, haze, allowBlur,
                    entranceDelayMillis = if (startExpanded) 0 else PillExpansionDelay,
                    choose = { mode ->
                        failed = false
                        if (mode != selected) pending = mode
                    })
            }
        }
    }
}

@Composable
private fun CameraCapsule(amount: Float, level: Int?, art: Int) {
    val reveal = ((amount - .48f) / .52f).coerceIn(0f,1f)
    val blur = with(LocalDensity.current) { (3.dp * (1f - reveal)).toPx() }
    Box(Modifier.size(21.dp + 81.dp * amount, 21.dp + 8.dp * amount)
        .clip(CircleShape).background(Color.Black)
        .border(.8.dp,Color.White.copy(alpha = .15f * amount),CircleShape),
        contentAlignment = Alignment.Center) {
        Row(Modifier.requiredWidth(102.dp).padding(horizontal = 6.dp).graphicsLayer {
            alpha = reveal
            scaleX = .7f + .3f * reveal
            if (blur > .2f) renderEffect = BlurEffect(blur,blur,TileMode.Decal)
        }, horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Image(ImageBitmap.imageResource(art),null,Modifier.size(16.dp))
            Text(level?.let { "$it%" } ?: "—", color = Color.White, fontSize = 10.sp,
                fontWeight = FontWeight.Medium, maxLines = 1, modifier = Modifier.widthIn(max = 32.dp))
        }
    }
}

@Composable
private fun AlertCard(
    state: AirPodsUiState,
    selected: NoiseControlMode?,
    pending: NoiseControlMode?,
    failed: Boolean,
    haze: HazeState,
    allowBlur: Boolean,
    entranceDelayMillis: Int,
    choose: (NoiseControlMode) -> Unit,
) {
    val shape = RoundedCornerShape(31.dp)
    val backdrop = if (!allowBlur) Modifier.background(Color(0xff101113)) else Modifier.hazeEffect(state = haze) {
        backgroundColor = Color.Black
        tints = listOf(HazeTint(Color.Black.copy(.61f)))
        inputScale = HazeInputScale.Fixed(.45f)
        blurRadius = 19.dp
        noiseFactor = .022f
    }
    val edge = Brush.verticalGradient(0f to ice.copy(.18f), .24f to Color.White.copy(.02f),
        .78f to Color.White.copy(.04f), 1f to ice.copy(.43f))
    val fill = Brush.verticalGradient(0f to Color.Black.copy(.86f), .55f to Color(0x98161719),
        .80f to Color(0xA0232426), .91f to Color(0x9F343941), .96f to Color(0xA643515E), 1f to Color(0xAC687D91))
    val modeName = selected?.let { stringResource(it.title()) }
    val subtitle = when {
        !state.isLocallyConnected -> stringResource(R.string.notch_offline)
        pending != null -> stringResource(R.string.notch_pending)
        failed -> stringResource(R.string.notch_error)
        else -> listOfNotNull(stringResource(R.string.island_connected_text), modeName).joinToString(" · ")
    }
    val connectedControls = state.isLocallyConnected && Capability.LISTENING_MODE in state.capabilities
    Column(Modifier.clip(shape).then(backdrop).background(fill).border(.8.dp,edge,shape)
        .pointerInput(Unit) { detectTapGestures { } }
        .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 9.dp)) {
        Row(Modifier.fillMaxWidth().heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically) {
            Image(ImageBitmap.imageResource(state.instance?.model?.budsRes ?: R.drawable.pod_buds),
                null,Modifier.size(44.dp).clip(RoundedCornerShape(11.dp))
                    .background(Brush.linearGradient(listOf(Color(0xff475668),Color(0xff161d27)))).padding(4.dp))
            Spacer(Modifier.width(8.dp))
            Column(Modifier.weight(1f)) {
                Text(state.deviceName.ifBlank { "AirPods" }, color = Color.White, fontSize = 16.sp,
                    lineHeight = 21.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(subtitle, color = secondary, fontSize = 13.sp, lineHeight = 18.sp,
                    maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.semantics {
                        liveRegion = LiveRegionMode.Polite
                    })
            }
        }
        Row(Modifier.fillMaxWidth().padding(vertical = 6.dp),horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf(BatteryComponent.LEFT to R.string.left, BatteryComponent.RIGHT to R.string.right,
                BatteryComponent.CASE to R.string.case_alt).forEach { (id, label) ->
                val level = state.level(id)
                val name = stringResource(label)
                val value = level?.let { "$it%" } ?: stringResource(R.string.notch_unknown)
                Column(Modifier.weight(1f).clearAndSetSemantics { contentDescription = "$name $value" }) {
                    Row(Modifier.fillMaxWidth(),horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(name,Modifier.weight(1f), color = secondary, fontSize = 10.sp,
                            lineHeight = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(if (level == null) "—" else value, color = Color.White,
                            fontSize = 10.sp, lineHeight = 14.sp, maxLines = 1)
                    }
                    Spacer(Modifier.height(3.dp))
                    BatteryBeam(level, entranceDelayMillis)
                }
            }
        }
        if (Capability.LISTENING_MODE in state.capabilities) {
            Row(Modifier.fillMaxWidth().selectableGroup(), horizontalArrangement = Arrangement.SpaceEvenly) {
                order.filter { it != NoiseControlMode.OFF || state.offListeningMode }.forEach { mode ->
                    ModeControl(mode, connectedControls && mode == selected, mode == pending,
                        connectedControls && pending == null) { choose(mode) }
                }
            }
        }
    }
}

@Composable
private fun BatteryBeam(level: Int?, entranceDelayMillis: Int) {
    val amount = remember { Animatable(0f) }
    val light = remember { Animatable(0f) }
    var entering by remember { mutableStateOf(true) }
    LaunchedEffect(level) {
        if (level == null || level == 0) {
            amount.snapTo(0f)
            light.snapTo(0f)
            entering = level == null
            return@LaunchedEffect
        }
        val duration = if (entering) 420 else 210
        if (entering) delay(entranceDelayMillis.toLong())
        entering = false
        light.snapTo(1f)
        amount.animateTo(level / 100f, tween(duration, easing = FastOutSlowInEasing))
        light.animateTo(.58f, tween(300))
    }

    val accent = if (level != null && level <= 15) Color(0xffff8078) else ice
    Canvas(Modifier.fillMaxWidth().height(3.dp)) {
        val radius = size.height / 2
        val edge = Offset(radius, radius)
        val end = Offset(radius + (size.width - size.height) * amount.value, radius)
        drawLine(Color.White.copy(.17f), edge, Offset(size.width - radius, radius), size.height, StrokeCap.Round)
        if (level == null || level == 0 || end.x <= edge.x) return@Canvas

        val strength = light.value
        drawTrail(end, accent, strength)
        val fill = Brush.horizontalGradient(
            listOf(accent, lerp(accent, Color.White, strength)),
            startX = maxOf(edge.x, end.x - 18.dp.toPx()), endX = end.x
        )
        drawLine(fill, edge, end, size.height, StrokeCap.Round)
    }
}

private fun DrawScope.drawTrail(end: Offset, accent: Color, strength: Float) {
    val tip = end.x + size.height / 2
    val length = minOf(40.dp.toPx(), tip)
    val spread = minOf(8.dp.toPx(), length * .23f)
    if (spread <= size.height / 2) return

    // Wider layers peak farther back so the bloom narrows smoothly into the white tip.
    val inner = minOf(18.dp.toPx(), length * .5f)
    for (step in 1..12) {
        val t = step / 12f
        val height = size.height / 2 + (spread - size.height / 2) * t
        val width = inner + (length - inner) * t
        val right = tip - inner * .55f * t * t
        val tint = lerp(Color.White, accent, minOf(1f, t * 2f))
        val clear = tint.copy(alpha = 0f)
        val brush = Brush.horizontalGradient(
            0f to clear, .72f to tint.copy(alpha = .18f * strength * (1f - t * .92f)), 1f to clear,
            startX = tip - width, endX = right
        )
        drawRect(brush, Offset(tip - width, end.y - height), Size(right - tip + width, 2 * height))
    }
}

@Composable
private fun ModeControl(mode: NoiseControlMode, selected: Boolean, pending: Boolean, enabled: Boolean, click: () -> Unit) {
    val progress by animateFloatAsState(if (selected) 1f else 0f,tween(160))
    val label = stringResource(mode.title())
    Box(Modifier.size(48.dp).clip(CircleShape).semantics { contentDescription = label }
        .selectable(selected, enabled = enabled, role = Role.RadioButton, onClick = click),
        contentAlignment = Alignment.Center) {
        Box(Modifier.size(42.dp).background(
            Brush.verticalGradient(listOf(Color.White.copy(.17f * progress),ice.copy(.34f * progress))),
            CircleShape).border(.55.dp,Color.White.copy(.19f * progress),CircleShape),
            contentAlignment = Alignment.Center) {
            val ink = if (enabled || selected) Color.White else secondary.copy(.65f)
            when {
                pending -> CircularProgressIndicator(Modifier.size(18.dp), color = ice, strokeWidth = 2.dp)
                mode == NoiseControlMode.OFF -> Canvas(Modifier.size(23.dp)) {
                    drawCircle(ink,radius = size.width*.39f,style = Stroke(1.7.dp.toPx()))
                    drawLine(ink,Offset(size.width*.2f,size.height*.8f),Offset(size.width*.8f,size.height*.2f),1.7.dp.toPx())
                }
                else -> Icon(ImageBitmap.imageResource(when (mode) {
                    NoiseControlMode.ADAPTIVE -> R.drawable.adaptive
                    NoiseControlMode.TRANSPARENCY -> R.drawable.transparency
                    else -> R.drawable.noise_cancellation
                }), null,Modifier.size(25.dp),tint = ink)
            }
        }
    }
}
