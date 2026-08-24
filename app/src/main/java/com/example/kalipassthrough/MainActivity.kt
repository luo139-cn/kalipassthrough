package com.example.kalipassthrough

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {

    private lateinit var authStatus: TextView
    private lateinit var shizukuStatus: TextView
    private lateinit var serviceStatus: TextView
    private lateinit var usbListText: TextView
    private lateinit var logText: TextView
    private lateinit var cmdlineCard: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        authStatus = findViewById(R.id.auth_status)
        shizukuStatus = findViewById(R.id.shizuku_status)
        serviceStatus = findViewById(R.id.service_status)
        usbListText = findViewById(R.id.usb_list_text)
        logText = findViewById(R.id.log_text)
        cmdlineCard = findViewById(R.id.cmdline_card)

        // ① Shizuku 授权
        findViewById<Button>(R.id.shizuku_auth_btn).setOnClickListener { doShizukuAuth() }

        // ② 命令行授权
        findViewById<Button>(R.id.cmdline_auth_btn).setOnClickListener { showCmdlineCard() }

        // 检查命令行授权结果
        findViewById<Button>(R.id.check_auth_btn).setOnClickListener { checkCmdlineAuth() }

        findViewById<Button>(R.id.scan_btn).setOnClickListener { scan() }
        findViewById<Button>(R.id.auth_btn).setOnClickListener {
            startActivity(Intent(this, AuthActivity::class.java))
        }

        updateShizukuStatus()
    }

    private fun updateShizukuStatus() {
        val ready = ShizukuHelper.isReady()
        if (ready) {
            setBadge(shizukuStatus, "已连接", "#22C55E")
            log("Shizuku 已连接")
        } else {
            setBadge(shizukuStatus, "未连接", "#EF4444")
            log("Shizuku 未连接")
        }

        // 同步授权状态显示
        if (CmdlineAuthManager.isCmdlineAuthorized(this) || ready) {
            authStatus.text = "已授权"
            authStatus.setTextColor(android.graphics.Color.parseColor("#22C55E"))
        }
    }

    private fun doShizukuAuth() {
        log("请求 Shizuku 授权...")
        ShizukuHelper.requestPermission(this) { granted ->
            runOnUiThread {
                if (granted) {
                    setBadge(shizukuStatus, "已连接", "#22C55E")
                    authStatus.text = "已授权（Shizuku）"
                    authStatus.setTextColor(android.graphics.Color.parseColor("#22C55E"))
                    log("Shizuku 授权成功")
                    scan()
                } else {
                    setBadge(shizukuStatus, "未授权", "#EF4444")
                    log("Shizuku 授权未完成")
                }
            }
        }
    }

    private fun showCmdlineCard() {
        val adbCmd = findViewById<TextView>(R.id.adb_cmd_text)
        val rishCmd = findViewById<TextView>(R.id.rish_cmd_text)
        adbCmd.text = CmdlineAuthManager.buildAdbCommand()
        rishCmd.text = CmdlineAuthManager.buildRishCommand()
        cmdlineCard.visibility = View.VISIBLE
        log("已生成命令行授权命令")
    }

    private fun checkCmdlineAuth() {
        if (CmdlineAuthManager.isCmdlineAuthorized(this)) {
            authStatus.text = "已授权（命令行）"
            authStatus.setTextColor(android.graphics.Color.parseColor("#22C55E"))
            log("命令行授权成功")
            cmdlineCard.visibility = View.GONE
        } else {
            authStatus.text = "未检测到授权信号"
            log("未检测到授权信号，请确认命令已执行")
        }
    }

    private fun scan() {
        setBadge(serviceStatus, "运行中", "#22C55E")
        usbListText.text = "扫描中..."
        try {
            UsbDetector.scan(this) { devices ->
                runOnUiThread {
                    if (devices.isEmpty()) {
                        usbListText.text = "未检测到 USB 设备\n\n插上 USB 网卡后点击「扫描 USB」重试"
                        log("未检测到 USB 设备")
                    } else {
                        usbListText.text = devices.joinToString("\n")
                        log("检测到 ${devices.size} 个 USB 设备")
                    }
                }
            }
        } catch (e: Throwable) {
            usbListText.text = "扫描失败: ${e.message}"
            log("扫描失败: ${e.message}")
        }
    }

    private fun setBadge(view: TextView, text: String, color: String) {
        view.text = text
        view.setTextColor(android.graphics.Color.parseColor(color))
    }

    private fun log(msg: String) {
        val time = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault())
            .format(java.util.Date())
        val current = logText.text.toString()
        val line = "[$time] $msg"
        logText.text = if (current == "—") line else "$line\n$current"
    }
}
