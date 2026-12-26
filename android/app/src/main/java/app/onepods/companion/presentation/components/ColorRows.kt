package app.onepods.companion.presentation.components


import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.*

@Composable
internal fun ColorRow(
    title: String, detail: String?, index: Int, count: Int, enabled: Boolean,
    click: (() -> Unit)?, modifier: Modifier = Modifier, checked: Boolean? = null,
    chosen: Boolean? = null, leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null, inline: Boolean = false
) {
    val colors = MaterialTheme.colorScheme
    val top = if (index == 0) 20.dp else 0.dp
    val bottom = if (index + 1 == count) 20.dp else 0.dp
    val shape = RoundedCornerShape(top, top, bottom, bottom)
    val action = when {
        click == null -> Modifier
        checked != null -> Modifier.toggleable(checked, enabled, Role.Switch) { click() }
        else -> Modifier.clickable(enabled = enabled, onClick = click)
    }
    Column(modifier.fillMaxWidth().clip(shape).background(colors.surface).then(if (count == 1) Modifier.glassEdge(shape,.32f) else Modifier)) {
        Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).then(action)
            .semantics(mergeDescendants = true) { if (chosen != null) selected = chosen }
            .alpha(if (!enabled && click != null) .5f else 1f)
            .padding(horizontal = 16.dp, vertical = 11.dp), verticalAlignment = Alignment.CenterVertically) {
            if (leading != null) { leading(); Spacer(Modifier.width(12.dp)) }
            Column(Modifier.weight(1f)) {
                Text(title, color = colors.onSurface, fontSize = 15.sp, lineHeight = 20.sp)
                if (!inline && !detail.isNullOrEmpty()) Text(detail, color = colors.onSurfaceVariant, fontSize = 13.sp, lineHeight = 17.sp)
            }
            Spacer(Modifier.width(8.dp))
            if (inline && !detail.isNullOrEmpty()) Text(detail, modifier = Modifier.widthIn(max = 145.dp), color = colors.onSurfaceVariant, fontSize = 13.sp)
            when {
                checked != null -> {
                    val tint by animateColorAsState(if (checked) Color(0xff198cff) else Color(0xff777779))
                    val x by animateDpAsState(if (checked) 23.dp else 3.dp)
                    Box(Modifier.size(44.dp,24.dp).background(tint,CircleShape).glassEdge(CircleShape,.65f), contentAlignment = Alignment.CenterStart) {
                        Box(Modifier.offset(x).size(18.dp).shadow(2.dp,CircleShape).background(Color.White,CircleShape))
                    }
                }
                trailing != null -> trailing()
                chosen == true -> Icon(Icons.Default.Check, null, tint = colors.primary, modifier = Modifier.size(20.dp))
                chosen == null && click != null -> Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight,null, tint = colors.onSurfaceVariant, modifier = Modifier.size(18.dp))
            }
        }
        if (index + 1 < count) HorizontalDivider(Modifier.padding(horizontal = 16.dp), thickness = Dp.Hairline, color = colors.outlineVariant)
    }
}
