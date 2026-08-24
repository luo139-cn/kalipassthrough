package com.example.kalipassthrough

import android.content.Context
import android.content.Intent

/**
 * 命令行授权入口。
 * 生成一条命令供用户在 Termux(rish) 或 adb 中执行，
 * 执行后通过广播通知本 App 完成授权。
 */
object CmdlineAuthManager {

    const val ACTION = "com.example.kalipassthrough.ACTION_CMDLINE_AUTH"

    /** 生成 adb 命令（电脑端执行） */
    fun buildAdbCommand(): String {
        return "adb shell am broadcast -a $ACTION"
    }

    /** 生成 rish 命令（Termux 端执行） */
    fun buildRishCommand(): String {
        return "rish -c 'am broadcast -a $ACTION'"
    }

    /** 是否已通过命令行授权 */
    fun isCmdlineAuthorized(context: Context): Boolean {
        return context.getSharedPreferences("passthrough_auth", Context.MODE_PRIVATE)
            .getBoolean("cmdline_authorized", false)
    }

    /** 手动触发授权（供测试/内部调用） */
    fun triggerAuth(context: Context) {
        val intent = Intent(ACTION)
        intent.setPackage(context.packageName)
        context.sendBroadcast(intent)
    }
}
