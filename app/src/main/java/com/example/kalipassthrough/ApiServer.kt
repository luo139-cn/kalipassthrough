package com.example.kalipassthrough

import fi.iki.elonen.NanoHTTPD

/**
 * 对外暴露的 HTTP API 服务。
 * 别的应用通过这个服务「借用」透传的 USB 网卡。
 */
class ApiServer(private val port: Int = 8080) : NanoHTTPD(port) {

    private val qmp = QmpClient()

    override fun serve(session: IHTTPSession): Response {
        val uri = session.uri
        val method = session.method

        val response = when {
            uri == "/api/status" -> "{\"status\":\"running\",\"qmp\":true}"
            uri == "/api/usb/list" -> listUsb()
            uri == "/api/usb/attach" && method == Method.POST -> attach(session)
            uri == "/api/usb/detach" && method == Method.POST -> detach(session)
            else -> "{\"error\":\"not found\"}"
        }

        return newFixedLengthResponse(Response.Status.OK, "application/json", response)
    }

    private fun listUsb(): String {
        val raw = UsbDetector.listBusUsb()
        return "{\"devices\":\"${raw.replace("\"", "'").replace("\n", "\\n")}\"}"
    }

    private fun attach(session: IHTTPSession): String {
        val params = session.parms
        val bus = params["hostbus"]?.toIntOrNull() ?: 1
        val addr = params["hostaddr"]?.toIntOrNull() ?: 2
        val r = qmp.attachUsb(bus, addr)
        return "{\"ok\":${r.ok},\"msg\":\"${r.message}\"}"
    }

    private fun detach(session: IHTTPSession): String {
        val id = session.parms["id"] ?: "wifi0"
        val r = qmp.detachUsb(id)
        return "{\"ok\":${r.ok},\"msg\":\"${r.message}\"}"
    }
}
