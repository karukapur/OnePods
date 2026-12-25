package app.onepods.companion.presentation.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.*
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import dev.chrisbanes.haze.*
import app.onepods.companion.R
import app.onepods.companion.data.NoiseControlMode

internal val LocalGlassInset = compositionLocalOf { 0.dp }

// The rim is brightest along the lower edge, as on the OnePlus Clock controls.
@Composable
internal fun Modifier.glassEdge(shape: Shape, strength: Float = 1f): Modifier {
    val dark = isSystemInDarkTheme()
    val tint = if (dark) Color.White else Color(0xff627186)
    val border = Brush.verticalGradient(
        0f to tint.copy(.22f * strength), .23f to tint.copy(.045f * strength),
        .75f to tint.copy(.025f * strength), 1f to tint.copy(.34f * strength)
    )
    return border(.8.dp, border, shape)
        .background(Brush.verticalGradient(
            0f to Color.White.copy(.028f * strength), .48f to Color.Transparent,
            .84f to Color.White.copy(.018f * strength), 1f to Color.White.copy(.095f * strength)
        ), shape)
}

internal fun Modifier.halo(color: Color, intensity: Float = 1f) = drawWithCache {
    val brush = Brush.radialGradient(
        listOf(color.copy(.55f * intensity), color.copy(.18f * intensity), Color.Transparent),
        center = Offset(size.width * .5f, size.height * .89f), radius = size.minDimension * .63f
    )
    onDrawBehind {
        drawRect(brush, topLeft = Offset(-size.width * .3f, 0f),
            size = androidx.compose.ui.geometry.Size(size.width * 1.6f,size.height * 1.6f))
    }
}

@Composable
internal fun GlassAction(onClick: () -> Unit, content: @Composable () -> Unit) {
    val interactions = remember { MutableInteractionSource() }
    val pressed by interactions.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) .91f else 1f, spring(.7f, 580f))
    Box(Modifier.size(48.dp).clip(CircleShape).clickable(interactions, null, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center) {
        Box(Modifier.size(40.dp).graphicsLayer { scaleX = scale; scaleY = scale }
            .halo(MaterialTheme.colorScheme.onSurface, .14f)
            .background(MaterialTheme.colorScheme.secondaryContainer.copy(.83f), CircleShape)
            .glassEdge(CircleShape), contentAlignment = Alignment.Center) {
            CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface, content = content)
        }
    }
}

@Composable
internal fun BatteryShell(modifier: Modifier, content: @Composable ColumnScope.() -> Unit) {
    val dark = isSystemInDarkTheme()
    val shape = RoundedCornerShape(30.dp)
    val base = if (dark) Color(0xff131415) else Color.White
    val blue = if (dark) Color(0xff509eff) else Color(0xff61acff)
    Column(modifier.shadow(10.dp,shape, ambientColor = Color.Black.copy(.16f),spotColor = Color.Black.copy(.24f))
        .clip(shape).background(base).drawWithCache {
            val pool = Brush.radialGradient(
                listOf(blue.copy(if (dark) .26f else .16f), Color.Transparent),
                center = Offset(size.width * .34f, size.height * 1.22f), radius = size.height * .86f)
            val shine = Brush.verticalGradient(listOf(Color.Transparent,Color.White.copy(if (dark) .052f else .25f)))
            onDrawBehind { drawRect(pool); drawRect(shine) }
        }.glassEdge(shape, .79f).padding(horizontal = 10.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally, content = content)
}

@Composable
internal fun GlassModes(
    options: List<Triple<NoiseControlMode,Int,Int>>, current: Int,
    haze: HazeState?, change: (Int) -> Unit
) {
    val dark = isSystemInDarkTheme()
    val surface = if (dark) Color(0xff1e1e20) else Color.White
    val shape = RoundedCornerShape(32.dp)
    val modeLabel = stringResource(R.string.listening_mode)
    val blur = if (haze == null) Modifier.background(surface) else Modifier.hazeEffect(state = haze) {
        backgroundColor = if (dark) Color.Black else Color(0xfff4f5f7)
        tints = listOf(HazeTint(surface.copy(alpha = if (dark) .78f else .86f)))
        blurRadius = 24.dp
        inputScale = dev.chrisbanes.haze.HazeInputScale.Fixed(.35f)
        noiseFactor = .018f
    }
    Column(Modifier.fillMaxWidth().shadow(12.dp, shape,spotColor = Color.Black.copy(.25f)).clip(shape).then(blur).glassEdge(shape)
        .padding(horizontal = 6.dp, vertical = 7.dp).selectableGroup().semantics { contentDescription = modeLabel }) {
        val perRow = when {
            LocalDensity.current.fontScale > 1.6f -> 1
            LocalDensity.current.fontScale > 1.25f && options.size == 4 -> 2
            else -> options.size
        }
        options.chunked(perRow).forEach { group ->
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                group.forEach { (mode, text, icon) ->
                    val id = mode.ordinal + 1
                    val active = current == id
                    val label = stringResource(text)
                    val short = when (mode) {
                        NoiseControlMode.NOISE_CANCELLATION -> stringResource(R.string.onepods_anc)
                        NoiseControlMode.TRANSPARENCY -> stringResource(R.string.onepods_ambient)
                        else -> label
                    }
                    val state = remember { MutableInteractionSource() }
                    val down by state.collectIsPressedAsState()
                    val amount by animateFloatAsState(if (active) 1f else 0f, spring(.86f, 420f))
                    val scale by animateFloatAsState(if (down) .9f else 1f, spring(.7f,540f))
                    val blue = if (dark) Color(0xff168efa) else Color(0xff0066ce)
                    Column(Modifier.weight(1f).heightIn(min = 60.dp)
                        .semantics { contentDescription = label }
                        .selectable(active,state,null,role = Role.RadioButton) { if (!active) change(id) }
                        .padding(vertical = 3.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(Modifier.graphicsLayer { scaleX = scale; scaleY = scale }
                            .size(42.dp).halo(blue,amount)
                            .background(blue.copy(alpha = amount),CircleShape).glassEdge(CircleShape,amount),
                            contentAlignment = Alignment.Center) {
                            val ink = if (active) Color.White else MaterialTheme.colorScheme.onSurface
                            if (mode == NoiseControlMode.OFF) Canvas(Modifier.size(22.dp)) {
                                drawCircle(ink,radius = size.width*.39f,style = Stroke(1.7.dp.toPx()))
                                drawLine(ink,Offset(size.width*.2f,size.height*.8f),Offset(size.width*.8f,size.height*.2f),1.7.dp.toPx())
                            } else Icon(ImageBitmap.imageResource(icon),null,Modifier.size(24.dp),tint = ink)
                        }
                        Spacer(Modifier.height(5.dp))
                        Text(short,modifier = Modifier.clearAndSetSemantics { },fontSize = 11.sp,lineHeight = 14.sp,
                            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                            color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
        }
    }
}

// Mirror the system blur policy, including battery saver and reduced transparency.
@Composable
internal fun rememberBlurAllowed(): Boolean {
    val context = androidx.compose.ui.platform.LocalContext.current
    val windows = remember(context) { context.getSystemService(android.view.WindowManager::class.java) }
    var allowed by remember(windows) { mutableStateOf(windows.isCrossWindowBlurEnabled) }
    DisposableEffect(windows) {
        val listener = java.util.function.Consumer<Boolean> { allowed = it }
        windows.addCrossWindowBlurEnabledListener(listener)
        onDispose { windows.removeCrossWindowBlurEnabledListener(listener) }
    }
    return allowed
}

internal val LocalGlassBlur = compositionLocalOf { false }
