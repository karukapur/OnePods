package app.onepods.companion.data

enum class BluetoothStatus {
    Unavailable, PermissionRequired, Off, TurningOff, TurningOn, Unpaired, Ready;

    val enabled get() = this == Ready || this == Unpaired
}

internal fun BluetoothStatus.canReconnect(connected: Boolean, busy: Boolean) =
    this == BluetoothStatus.Ready && !connected && !busy

// Only an approved system prompt may arm an automatic retry. Quick Settings never arms it.
internal class EnableReconnect {
    private var pending = false

    fun onResult(approved: Boolean) {
        pending = approved
    }

    fun consume(status: BluetoothStatus): Boolean {
        if (!pending || status == BluetoothStatus.TurningOn) return false
        pending = false
        return status == BluetoothStatus.Ready
    }
}
