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

package app.onepods.companion.receivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

import android.util.Log
import app.onepods.companion.services.canStartMonitoring
import app.onepods.companion.services.AirPodsService

class BootReceiver: BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED &&
            intent.action != Intent.ACTION_MY_PACKAGE_REPLACED) return
        if (!context.canStartMonitoring()) return
        try {
            context.startForegroundService(Intent(context, AirPodsService::class.java))
        } catch (error: IllegalStateException) {
            Log.w("BootReceiver", "Android blocked background startup", error)
        } catch (error: SecurityException) {
            Log.w("BootReceiver", "Missing permission for background startup", error)
        }
    }
}
