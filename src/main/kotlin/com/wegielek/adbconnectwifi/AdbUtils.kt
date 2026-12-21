package com.wegielek.adbconnectwifi

import com.intellij.openapi.util.SystemInfo
import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader
import java.util.concurrent.TimeUnit

class AdbException(message: String) : Exception(message)

object AdbUtils {

    private fun findAdb(): File? {
        val exe = if (SystemInfo.isWindows) "adb.exe" else "adb"
        val home = System.getProperty("user.home")
        val sdkDirs = listOfNotNull(
            System.getenv("ANDROID_SDK_ROOT"),
            System.getenv("ANDROID_HOME"),
            "$home/Library/Android/sdk",
            "$home/Android/Sdk",
            "/opt/android-sdk",
            "$home/AppData/Local/Android/Sdk",
            "C:/Android/Sdk"
        )
        return sdkDirs.map { File(it, "platform-tools/$exe") }.firstOrNull { it.isFile }
    }

    private fun getAdbPath(): String {
        return findAdb()?.path ?: throw RuntimeException("ADB not found. Please install Android SDK / platform-tools.")
    }

    private fun runAdbCommand(vararg args: String, timeout: Long = 2): String {
        val adbPath = getAdbPath()
        val process = ProcessBuilder(adbPath, *args).start()

        return if (process.waitFor(timeout, TimeUnit.SECONDS)) {
            BufferedReader(InputStreamReader(process.inputStream)).readText()
        } else {
            process.destroy()
            throw AdbException("ADB timed out after $timeout seconds.")
        }
    }

    fun getConnectedDevices(): List<String> {
        val output = runAdbCommand("devices")
        return output.lines()
            .drop(1) // skip header
            .filter { it.isNotBlank() && it.endsWith("device") }
            .map { it.split("\t")[0] }
    }

    fun getDeviceModel(deviceId: String): String =
        runAdbCommand("-s", deviceId, "shell", "getprop", "ro.product.model").trim()

    fun enableTcpIp(deviceId: String, port: Int = 5555): String {
        return runAdbCommand("-s", deviceId, "tcpip", port.toString())
    }

    fun getDeviceIp(deviceId: String): String? {
        val output = runAdbCommand("-s", deviceId, "shell", "ip", "-f", "inet", "addr", "show", "wlan0")
        val oneLine = output.replace("\n", " ").replace(Regex("\\s+"), " ")
        val regex = Regex("inet (\\d+\\.\\d+\\.\\d+\\.\\d+)/")
        return regex.find(oneLine)?.groups?.get(1)?.value
    }

    fun connectOverWifi(ip: String): String {
        val output = runAdbCommand("connect", "$ip:5555", timeout = 2).trim()
        val connected = output.lines().any {
            it.startsWith("connected to") || it.startsWith("already connected to")
        }
        if (!connected) throw AdbException(output.ifBlank { "Could not connect to $ip" })
        return output
    }

    fun disconnectOverWifi(ip: String): String {
        return runAdbCommand("disconnect", ip)
    }

    fun isDeviceConnected(ip: String): Boolean =
        runAdbCommand("devices").lines().any {
            it.trim().split(Regex("\\s+")) == listOf("$ip:5555", "device")
        }
}
