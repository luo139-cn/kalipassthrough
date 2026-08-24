package com.example.kalipassthrough

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.TextView

class MainActivity : Activity() {

    private lateinit var statusText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        statusText = findViewById(R.id.status_text)

        try {
            // 检查 Shizuku 是否已授权
            if (ShizukuHelper.isReady()) {
                statusText.text = "Shizuku 已连接 ✓\n开始检测 USB 设备..."
                UsbDetector.scan(this) { devices ->
                    runOnUiThread {
                        statusText.text = "检测到 ${devices.size} 个 USB 设备\n" +
                            devices.joinToString("\n") { it }
                    }
                }
            } else {
                statusText.text = "Shizuku 未连接，点击授权"
                ShizukuHelper.requestPermission(this) {
                    runOnUiThread {
                        statusText.text = "授权完成，重新检测..."
                        UsbDetector.scan(this@MainActivity) { devices ->
                            runOnUiThread {
                                statusText.text = "检测到 ${devices.size} 个 USB 设备\n" +
                                    devices.joinToString("\n") { it }
                            }
                        }
                    }
                }
            }
        } catch (e: Throwable) {
            // 任何启动异常都不闪退，而是显示错误信息
            statusText.text = "启动异常: ${e.javaClass.simpleName}\n${e.message}"
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == ShizukuHelper.REQUEST_CODE && resultCode == Activity.RESULT_OK) {
            statusText.text = "授权成功，开始检测..."
            UsbDetector.scan(this) { devices ->
                runOnUiThread {
                    statusText.text = "检测到 ${devices.size} 个 USB 设备\n" +
                        devices.joinToString("\n") { it }
                }
            }
        }
    }
}
