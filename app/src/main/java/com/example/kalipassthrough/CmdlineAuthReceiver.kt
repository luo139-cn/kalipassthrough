package com.example.kalipassthrough

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * 命令行授权接收器。
 * 用户在其他地方（Termux/rish 或 adb）执行命令触发广播后，
 * 这里收到信号，完成授权并写入白名单。
 */
class CmdlineAuthReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        if (action == ACTION_CMDLINE_AUTH) {
            // 命令行授权成功：把「自身进程」视为已授权，标记服务可用
            android.util.Log.i("KaliAuth", "收到命令行授权信号")
            // 这里写入一个授权标记，供服务校验用
            context.getSharedPreferences("passthrough_auth", Context.MODE_PRIVATE)
                .edit()
                .putBoolean("cmdline_authorized", true)
                .apply()
        }
    }

    companion object {
        const val ACTION_CMDLINE_AUTH = "com.example.kalipassthrough.ACTION_CMDLINE_AUTH"
    }
}
