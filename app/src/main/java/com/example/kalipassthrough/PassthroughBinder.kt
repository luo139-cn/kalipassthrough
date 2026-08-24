package com.example.kalipassthrough

import android.os.Binder
import android.os.IBinder
import android.os.Parcel
import android.os.RemoteException

/**
 * 透传 Binder 接口（纯 Kotlin 实现，不依赖 AIDL）。
 * 其他应用通过 bindService 连接本服务，调用透传接口。
 */
abstract class PassthroughBinder : Binder() {

    companion object {
        const val DESCRIPTOR = "com.example.kalipassthrough.IPassthroughService"

        // 事务码
        const val TRANSACTION_STATUS = 1
        const val TRANSACTION_LIST_USB = 2
        const val TRANSACTION_ATTACH_USB = 3
        const val TRANSACTION_DETACH_USB = 4
    }

    override fun onTransact(code: Int, data: Parcel, reply: Parcel?, flags: Int): Boolean {
        when (code) {
            TRANSACTION_STATUS -> {
                data.enforceInterface(DESCRIPTOR)
                val result = status()
                reply?.writeNoException()
                reply?.writeString(result)
                return true
            }
            TRANSACTION_LIST_USB -> {
                data.enforceInterface(DESCRIPTOR)
                val result = listUsb()
                reply?.writeNoException()
                reply?.writeString(result)
                return true
            }
            TRANSACTION_ATTACH_USB -> {
                data.enforceInterface(DESCRIPTOR)
                val hostbus = data.readInt()
                val hostaddr = data.readInt()
                val id = data.readString() ?: "wifi0"
                val result = attachUsb(hostbus, hostaddr, id)
                reply?.writeNoException()
                reply?.writeString(result)
                return true
            }
            TRANSACTION_DETACH_USB -> {
                data.enforceInterface(DESCRIPTOR)
                val id = data.readString() ?: "wifi0"
                val result = detachUsb(id)
                reply?.writeNoException()
                reply?.writeString(result)
                return true
            }
        }
        return super.onTransact(code, data, reply, flags)
    }

    abstract fun status(): String
    abstract fun listUsb(): String
    abstract fun attachUsb(hostbus: Int, hostaddr: Int, id: String): String
    abstract fun detachUsb(id: String): String
}
