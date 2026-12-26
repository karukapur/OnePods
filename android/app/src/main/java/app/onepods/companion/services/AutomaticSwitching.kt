package app.onepods.companion.services


internal fun AirPodsService.ServiceConfig.allowsAutomaticSwitch(
    trigger: String,
    connectionState: String?,
    bothOutOfEar: Boolean
): Boolean {
    if (bothOutOfEar) return false
    val enabled = when (trigger) {
        "music" -> takeoverWhenMediaStart
        "call" -> takeoverWhenRingingCall
        else -> false
    }
    return enabled && when (connectionState) {
        "Disconnected" -> takeoverWhenDisconnected
        "Idle" -> takeoverWhenIdle
        "Music" -> takeoverWhenMusic
        "Call", "Ringing", "Hanging Up" -> takeoverWhenCall
        else -> false
    }
}
