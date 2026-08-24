package com.example.kalipassthrough

import android.app.Activity
import android.content.pm.PackageManager
import rikka.shizuku.Shizuku

object ShizukuHelper {

    const val REQUEST_CODE = 1001

    fun isReady(): Boolean {
        return try {
            if (!Shizuku.pingBinder()) {
                false
            } else if (Shizuku.isPreV11()) {
                true
            } else if (Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) {
                true
            } else {
                Shizuku.shouldShowRequestPermissionRationale()
            }
        } catch (e: Throwable) {
            false
        }
    }

    fun requestPermission(activity: Activity, onResult: (Boolean) -> Unit) {
        try {
            if (Shizuku.isPreV11()) {
                onResult(true)
                return
            }
            val cb = object : Shizuku.OnRequestPermissionResultListener {
                override fun onRequestPermissionResult(requestCode: Int, grantResult: Int) {
                    Shizuku.removeRequestPermissionResultListener(this)
                    onResult(grantResult == PackageManager.PERMISSION_GRANTED)
                }
            }
            Shizuku.addRequestPermissionResultListener(cb)
            Shizuku.requestPermission(REQUEST_CODE)
        } catch (e: Throwable) {
            onResult(false)
        }
    }
}
