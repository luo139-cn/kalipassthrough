package com.example.kalipassthrough

import android.content.Context

/**
 * 授权管理：记录「哪些应用（uid/包名）被授权调用透传接口」。
 * 模型复刻 Shizuku —— 首次调用弹窗，用户同意后登记 uid 白名单。
 */
object AuthManager {

    private const val PREFS = "passthrough_auth"
    private const val KEY_GRANTED = "granted_uids"

    /**
     * 检查某个 uid 是否已授权。
     */
    fun isGranted(context: Context, uid: Int): Boolean {
        val granted = getGranted(context)
        return granted.contains(uid)
    }

    /**
     * 登记授权（用户点「允许」后调用）。
     */
    fun grant(context: Context, uid: Int, packageName: String) {
        val granted = getGranted(context).toMutableSet()
        granted.add(uid)
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putStringSet(KEY_GRANTED, granted.map { it.toString() }.toSet())
            .apply()
    }

    /**
     * 撤销授权。
     */
    fun revoke(context: Context, uid: Int) {
        val granted = getGranted(context).toMutableSet()
        granted.remove(uid)
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putStringSet(KEY_GRANTED, granted.map { it.toString() }.toSet())
            .apply()
    }

    /**
     * 列出所有已授权的 uid。
     */
    fun listGranted(context: Context): List<Int> {
        return getGranted(context).sorted()
    }

    private fun getGranted(context: Context): Set<Int> {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return prefs.getStringSet(KEY_GRANTED, emptySet())
            ?.mapNotNull { it.toIntOrNull() }
            ?.toSet() ?: emptySet()
    }
}
