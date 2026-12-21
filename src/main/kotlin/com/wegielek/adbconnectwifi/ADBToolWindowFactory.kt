package com.wegielek.adbconnectwifi

import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.components.service
import com.intellij.openapi.project.DumbAware
import com.intellij.openapi.project.Project
import com.intellij.openapi.wm.ToolWindow
import com.intellij.openapi.wm.ToolWindowFactory
import com.intellij.ui.dsl.builder.panel
import com.intellij.ui.content.ContentFactory
import com.intellij.openapi.ui.Messages
import javax.swing.JComponent

class ADBToolWindowFactory : ToolWindowFactory, DumbAware {

    private data class SavedRow(val device: DeviceInfo, val connected: Boolean)
    private data class UsbRow(val serial: String, val name: String)

    override fun createToolWindowContent(project: Project, toolWindow: ToolWindow) =
        refresh(project, toolWindow)

    private fun show(toolWindow: ToolWindow, component: JComponent) {
        toolWindow.contentManager.removeAllContents(true)
        toolWindow.contentManager.addContent(
            ContentFactory.getInstance().createContent(component, "", false)
        )
    }

    private fun refresh(project: Project, toolWindow: ToolWindow) {
        show(toolWindow, panel { row { label("Loading ADB WiFi plugin...") } })
        val devices = service<DeviceIpService>().getAllDevices().map { it.copy() }

        ApplicationManager.getApplication().executeOnPooledThread {
            val saved = devices.map {
                val connected = runCatching { AdbUtils.isDeviceConnected(it.deviceIp) }
                SavedRow(it, connected.getOrDefault(false))
            }
            val usb = runCatching {
                AdbUtils.getConnectedDevices()
                    .filterNot { ':' in it } // skip wireless connections
                    .map { UsbRow(it, "${AdbUtils.getDeviceModel(it)} ($it)") }
            }.getOrDefault(emptyList())

            ApplicationManager.getApplication().invokeLater(
                { show(toolWindow, createUI(project, toolWindow, saved, usb)) },
                project.disposed
            )
        }
    }

    private fun createUI(
        project: Project,
        toolWindow: ToolWindow,
        saved: List<SavedRow>,
        usb: List<UsbRow>
    ) = panel {
        val service = service<DeviceIpService>()
        fun done(message: String) {
            Messages.showInfoMessage(message, "ADB Wi-Fi")
            refresh(project, toolWindow)
        }

        group("Saved Devices") {
            if (saved.isEmpty()) row { label("No saved devices") }
            for ((device, connected) in saved) {
                row {
                    label(device.deviceId.substringBefore(" ("))
                    button(if (connected) "Disconnect" else "Connect") {
                        runAdbTask(project, "ADB Wi-Fi", {
                            if (connected) AdbUtils.disconnectOverWifi(device.deviceIp)
                            else AdbUtils.connectOverWifi(device.deviceIp)
                        }) { done(it) }
                    }
                }
            }
        }

        group("USB Devices") {
            if (usb.isEmpty()) row { label("No devices connected via USB") }
            for ((serial, name) in usb) {
                row {
                    label(name.substringBefore(" ("))
                    button("Connect Wi-Fi") {
                        runAdbTask(project, "Connecting over Wi-Fi", { setUpWireless(serial) }) { ip ->
                            service.saveDevice("$name [saved]", ip)
                            done("Connected to $name at $ip\nYou can unplug the USB cable.")
                        }
                    }
                }
            }
        }

        group("Actions") {
            row {
                button("Forget All Devices") {
                    runAdbTask(project, "Disconnecting devices", {
                        saved.forEach { runCatching { AdbUtils.disconnectOverWifi(it.device.deviceIp) } }
                    }) {
                        service.clearDevices()
                        done("All saved devices removed.")
                    }
                }
                button("Refresh") { refresh(project, toolWindow) }
            }
        }
    }
}