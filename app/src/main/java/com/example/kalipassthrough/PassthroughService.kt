package com.example.kalipassthrough

import android.app.Service
import android.content.Intent
import android.os.Binder
import android.os.IBinder

/**
 * 透传 Binder 服务。
 * 其他应用通过 bindService 连接，调用透传接口。
 *
 * 安全模型（复刻 Shizuku）：
 *  - 用 Binder.getCallingUid() 识别调用方身份（伪造不了）
 *  - 首次调用未授权 → 返回 "unauthorized"，并弹授权框
 *  - 用户点「允许」→ 记录 uid 白名单 → 之后放行
 */
class PassthroughService : Service() {

    private val qmp = QmpClient()

    private val binder = object : IPassthroughService.Stub() {
        override fun status(): String {
            return "{\"status\":\"running\",\"qmp\":true}"
        }

        override fun listUsb(): String {
            val callingUid = Binder.getCallingUid()
            if (!AuthManager.isGranted(applicationContext, callingUid)) {
                requestGrant(callingUid)
                return "{\"error\":\"unauthorized\",\"need_grant\":true}"
            }
            val raw = UsbDetector.listBusUsb()
            return "{\"devices\":\"${raw.replace("\"", "'").replace("\n", "\\n")}\"}"
        }

        override fun attachUsb(hostbus: Int, hostaddr: Int, id: String): String {
            val callingUid = Binder.getCallingUid()
            if (!AuthManager.isGranted(applicationContext, callingUid)) {
                requestGrant(callingUid)
                return "{\"error\":\"unauthorized\",\"need_grant\":true}"
            }
            val r = qmp.attachUsb(hostbus, hostaddr, id)
            return "{\"ok\":${r.ok},\"msg\":\"${r.message}\"}"
        }

        override fun detachUsb(id: String): String {
            val callingUid = Binder.getCallingUid()
            if (!AuthManager.isGranted(applicationContext, callingUid)) {
                requestGrant(callingUid)
                return "{\"error\":\"unauthorized\",\"need_grant\":true}"
            }
            val r = qmp.detachUsb(id)
            return "{\"ok\":${r.ok},\"msg\":\"${r.message}\"}"
        }
    }

    /**
     * 弹授权框：告知用户「某应用请求透传权限」。
     * 简化实现：这里用一条系统通知/日志占位，生产可换成前台 Activity 弹窗。
     */
    private fun requestGrant(uid: Int) {
        val pkg = packageManager.getNameForUid(uid) ?: "unknown($uid)"
        // 占位：实际应跳转到一个授权 Activity，让用户点允许/拒绝
        android.util.Log.i("PassthroughAuth", "应用 $pkg (uid=$uid) 请求透传权限")
    }

    override fun onBind(intent: Intent?): IBinder = binder
}
