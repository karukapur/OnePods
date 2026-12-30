/*
    LibrePods - AirPods liberated from Apple’s ecosystem
    Copyright (C) 2025 LibrePods contributors

    This program is free software: you can redistribute it and/or modify
    it under the terms of the GNU General Public License as published by
    the Free Software Foundation, either version 3 of the License, or
    any later version.

    This program is distributed in the hope that it will be useful,
    but WITHOUT ANY WARRANTY; without even the implied warranty of
    MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
    GNU General Public License for more details.

    You should have received a copy of the GNU General Public License
    along with this program.  If not, see <https://www.gnu.org/licenses/>.
*/

@file:OptIn(ExperimentalEncodingApi::class)

package app.onepods.companion.presentation.components

import android.content.res.Configuration
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import app.onepods.companion.R
import app.onepods.companion.data.Battery
import app.onepods.companion.data.BatteryComponent
import app.onepods.companion.data.BatteryStatus
import app.onepods.companion.presentation.theme.OnePodsTheme
import kotlin.io.encoding.ExperimentalEncodingApi

@Composable
fun BatteryView(
    batteryList: List<Battery>,
    caseRes: Int,
    leftRes: Int = R.drawable.airpods_pro_2_left,
    rightRes: Int = R.drawable.airpods_pro_2_right
) {
    val colors = MaterialTheme.colorScheme
    BatteryShell(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            listOf(leftRes,rightRes,caseRes).forEach { image ->
                Image(ImageBitmap.imageResource(image), null, Modifier.weight(1f).height(80.dp).padding(horizontal = 6.dp))
            }
        }
        Spacer(Modifier.height(16.dp))
        Row {
            listOf(BatteryComponent.LEFT to R.string.left, BatteryComponent.RIGHT to R.string.right,
                BatteryComponent.CASE to R.string.case_alt).forEach { (component, title) ->
                val reading = batteryList.firstOrNull { it.component == component && it.available() }
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(stringResource(title), fontSize = 12.sp, color = colors.onSurfaceVariant)
                    Text(reading?.let { "${it.level}%" + if (it.status == BatteryStatus.CHARGING ||
                        it.status == BatteryStatus.OPTIMIZED_CHARGING) " ⚡" else "" } ?: "—",
                        fontSize = 20.sp, color = colors.onSurface)
                    Spacer(Modifier.height(8.dp))
                    Box(Modifier.width(42.dp).height(4.dp).background(colors.onSurface.copy(.15f),RoundedCornerShape(4.dp))) {
                        if (reading != null && reading.level > 0) Box(Modifier.fillMaxWidth(reading.level / 100f)
                            .height(4.dp).background(if (reading.level <= 15) colors.error else colors.primary, RoundedCornerShape(4.dp)))
                    }
                }
            }
        }
    }
}

internal fun Battery.available() = level in 0..100 && (status == BatteryStatus.CHARGING ||
    status == BatteryStatus.NOT_CHARGING || status == BatteryStatus.OPTIMIZED_CHARGING)

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun BatteryViewPreview() {
    val fakeBattery = listOf(
        Battery(BatteryComponent.LEFT, 85, BatteryStatus.CHARGING),
        Battery(BatteryComponent.RIGHT, 40, BatteryStatus.OPTIMIZED_CHARGING),
        Battery(BatteryComponent.CASE, 60, BatteryStatus.NOT_CHARGING)
    )

    val bg = if (isSystemInDarkTheme()) Color.Black else Color(0xFFF2F2F7)
    OnePodsTheme(m3eEnabled = false) {
        Box(
            modifier = Modifier
                .background(bg)
                .padding(16.dp)
        ) {
            BatteryView(
                batteryList = fakeBattery,
                caseRes = R.drawable.airpods_5_case
            )
        }
    }
}
