package com.example.kalipassthrough

import android.app.Activity
import android.content.Intent
import rikka.shizuku.Shizuku
import rikka.shizuku.ShizukuProvider

object ShizukuHelper {

    const val REQUEST_CODE = 1001

    private val listener = object : Shizuku.OnRequestPermissionResultListener {
        private var callback: ((Boolean) -> Unit)? = null
        override fun onRequestPermissionResult(requestCode: Int, grantResult: Int) {
            callback?.invoke(grantResult == android.content.pm.PackageManager.PERMISSION_GRANTED)
        }
        fun setCallback(cb: (Boolean) -> Unit) { callback = cb }
    }

    fun isReady(): Boolean {
        return Shizuku.isPreV11() || Shizuku.checkSelfPermission() ==
            android.content.pm.PackageManager.PERMISSION_GRANTED
    }

    fun requestPermission(activity: Activity, onResult: (Boolean) -> Unit) {
        if (Shizuku.isPreV11()) {
            onResult(true)
            return
        }
        if (Shizuku.shouldShowRequestPermissionRationale()) {
            // 已授权
            onResult(true)
            return
        }
        // 绑定并回调
        val cb = object : Shizuku.OnRequestPermissionResultListener {
            override fun onRequestPermissionResult(requestCode: Int, grantResult: Int) {
                Shizuku.removeRequestPermissionResultListener(this)
                onResult(grantResult == android.content.pm.PackageManager.PERMISSION_GRANTED)
            }
        }
        Shizuku.addRequestPermissionResultListener(cb)
        Shizuku.requestPermission(REQUEST_CODE)
    }
}
