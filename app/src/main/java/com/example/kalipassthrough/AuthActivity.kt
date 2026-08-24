package com.example.kalipassthrough

import android.app.Activity
import android.os.Bundle
import android.widget.Button
import android.widget.TextView

/**
 * 授权管理页：列出已授权的应用（按 uid），支持撤销。
 */
class AuthActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_auth)

        val listText = findViewById<TextView>(R.id.auth_list_text)
        val refreshBtn = findViewById<Button>(R.id.refresh_btn)

        refreshBtn.setOnClickListener { refresh(listText) }
        refresh(listText)
    }

    private fun refresh(listText: TextView) {
        val uids = AuthManager.listGranted(this)
        val lines = uids.map { uid ->
            val pkg = packageManager.getNameForUid(uid) ?: "unknown"
            "$uid  ($pkg)"
        }
        listText.text = if (lines.isEmpty()) "暂无已授权的应用" else lines.joinToString("\n")
    }
}
