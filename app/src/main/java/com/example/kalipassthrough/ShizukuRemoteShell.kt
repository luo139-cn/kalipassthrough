package com.example.kalipassthrough

import java.io.BufferedReader
import java.io.InputStreamReader

/**
 * 通过 Shizuku 的 remote process 在宿主（shell 权限）下执行命令。
 *
 * 说明：Shizuku 13.x 中 `Shizuku.newProcess()` 被标记为 private（@RestrictedApi），
 * 规范做法是使用 UserService + AIDL。此处为了最小可用，采用反射调用。
 * 生产环境建议改用 libsu 或 UserService 方案。
 */
object ShizukuRemoteShell {

    fun exec(cmd: String): String {
        return try {
            val clazz = Class.forName("rikka.shizuku.Shizuku")
            val method = clazz.getDeclaredMethod(
                "newProcess",
                Array<String>::class.java,
                Array<String>::class.java,
                String::class.java
            )
            method.isAccessible = true
            val remoteProcess = method.invoke(null, arrayOf("sh", "-c", cmd), null, null) as Process
            val out = remoteProcess.inputStream.bufferedReader().readText()
            val err = remoteProcess.errorStream.bufferedReader().readText()
            remoteProcess.destroy()
            if (out.isNotBlank()) out else err
        } catch (e: Exception) {
            "执行失败: ${e.message}"
        }
    }
}
