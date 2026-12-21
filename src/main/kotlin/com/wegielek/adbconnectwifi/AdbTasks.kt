package com.wegielek.adbconnectwifi

import com.intellij.openapi.progress.ProgressIndicator
import com.intellij.openapi.progress.Task
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.Messages

/** work runs in the background, done runs on the UI thread. */
fun <T : Any> runAdbTask(project: Project?, title: String, work: () -> T, done: (T) -> Unit) {
    object : Task.Backgroundable(project, title) {
        private var result: T? = null

        override fun run(indicator: ProgressIndicator) {
            result = work()
        }

        override fun onSuccess() {
            result?.let(done)
        }

        override fun onThrowable(error: Throwable) {
            Messages.showErrorDialog(error.message ?: "Unknown error", "ADB Wi-Fi Error")
        }
    }.queue()
}

/** Call from a background thread only. Returns the device IP. */
fun setUpWireless(serial: String): String {
    AdbUtils.enableTcpIp(serial)
    Thread.sleep(1500)
    val ip = AdbUtils.getDeviceIp(serial)
        ?: throw AdbException("Could not detect device IP. Make sure Wi-Fi is on.")
    AdbUtils.connectOverWifi(ip)
    return ip
}