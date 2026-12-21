package com.wegielek.adbconnectwifi

import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.components.service
import com.intellij.openapi.ui.Messages

class ADBDisconnectWiFiAction : AnAction() {
    override fun actionPerformed(e: AnActionEvent) {
        val devices = service<DeviceIpService>().getAllDevices()
        if (devices.isEmpty()) {
            Messages.showInfoMessage("No saved devices.", "ADB Wi-Fi")
            return
        }
        val id = Messages.showEditableChooseDialog(
            "Select device to disconnect", "ADB Wi-Fi", Messages.getQuestionIcon(),
            devices.map { it.deviceId }.toTypedArray(), devices.first().deviceId, null
        ) ?: return
        val ip = devices.find { it.deviceId == id }?.deviceIp ?: return

        runAdbTask(e.project, "Disconnecting", { AdbUtils.disconnectOverWifi(ip) }) {
            Messages.showInfoMessage("Disconnected from $id\nResult: $it", "ADB Wi-Fi")
        }
    }
}