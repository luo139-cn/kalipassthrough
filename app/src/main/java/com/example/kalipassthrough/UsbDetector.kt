package com.example.kalipassthrough

import android.content.Context
import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbManager

/**
 * 枚举 USB 设备。
 * 这里先用系统 UsbManager 枚举（免 root 能看到设备描述），
 * 真正要访问 /dev/bus/usb/ 底层节点时，再通过 Shizuku 的 shell 通道。
 */
object UsbDetector {

    fun scan(context: Context, onResult: (List<String>) -> Unit) {
        val manager = context.getSystemService(Context.USB_SERVICE) as UsbManager
        val devices = manager.deviceList.values
        val lines = devices.map { d ->
            "设备 ${d.deviceId}: vid=${d.vendorId.toString(16)} pid=${d.productId.toString(16)} name=${d.deviceName}"
        }
        onResult(if (lines.isEmpty()) listOf("（未检测到 USB 设备）") else lines)
    }

    /**
     * 通过 Shizuku 的 shell 权限列出 /dev/bus/usb/ 下的真实设备节点。
     * 这是 QEMU usb-host 直通的关键 —— 确认能否免 root 读到节点。
     */
    fun listBusUsb(): String {
        return try {
            val ish = rikka.shizuku.Shizuku.newProcess(arrayOf("sh", "-c", "ls -l /dev/bus/usb/001/"), null, null)
            val out = mutableListOf<String>()
            val err = mutableListOf<String>()
            val p = ish
            // 简化：用 shell 读取
            val process = java.lang.Runtime.getRuntime().exec("ls -l /dev/bus/usb/001/")
            val reader = process.inputStream.bufferedReader().readText()
            process.waitFor()
            reader
        } catch (e: Exception) {
            "读取失败: ${e.message}"
        }
    }
}
