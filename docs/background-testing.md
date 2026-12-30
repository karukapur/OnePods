# Testing background connections

Use physical Xiaomi, vivo, Samsung and OnePlus phones with paired AirPods. Record the phone model, OS build, OnePods version and AirPods model. Start with default battery settings, Nearby devices granted and Live Alerts enabled. Verify a normal connection before testing idle behavior.

1. Close the case, unplug the phone and lock it. After 30 minutes, open the case and wear the earbuds without opening OnePods. Repeat after two hours and overnight.
2. Repeat after swiping OnePods out of Recents, restarting and unlocking the phone, and switching Bluetooth off and back on. Test each separately. Force stop is a separate user action and requires reopening the app.
3. With AirPods already connected, install a same-signature update. Confirm controls recover. Repeat with only an unrelated Bluetooth headset connected and confirm OnePods does not identify it as AirPods.
4. Under Connection alerts → Ongoing notification, disable only Background Service Status. Confirm the row reads Hidden on return. Repeat steps 1–3. Verify the ongoing card stays hidden and eligible battery alerts still appear. Restore the channel and check the row reads Enabled.
5. Disable all OnePods notifications. Confirm the row reports this and opens app notification settings. Restore notifications. In Troubleshooting → Background activity, verify each shortcut and check that changes appear on return.
6. On a test profile, reboot before setup and again after revoking Nearby devices. Confirm monitoring stays stopped without crashes. Complete setup or grant access and reopen OnePods to verify recovery.

For each run, record battery percentage before and after idle, time to Bluetooth audio, time to working OnePods controls, whether an alert appeared, and whether reopening the app was necessary. Check controls before opening OnePods using a configured ear detection action or widget. Record missing observations as unknown. Compare idle drain with an equal-duration baseline on the same phone.

If a connection fails, repeat with one [background setting](troubleshooting.md#connections-missed-after-the-phone-sits-idle) changed at a time. Report default and adjusted results separately.
