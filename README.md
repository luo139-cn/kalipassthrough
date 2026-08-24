# KaliPassthrough

Kalidroid 思路复刻 —— 免 root 的 USB 网卡透传 + API 服务。

## 方案

使用 **Shizuku（免 root 提权）** + **QEMU QMP 直通**，把 USB 网卡（如 AR9271）透传进虚拟机，再通过 HTTP API 暴露给其他应用。

```
红米/安卓设备（免 root）
   └─ Shizuku（无线 ADB 配对激活，无需 root）
        └─ 访问 /dev/bus/usb/ 获取 USB 设备
             └─ QEMU + QMP（device_add usb-host 直通）
                  └─ HTTP API（attach / detach / list）
```

## 技术栈

- Kotlin（App 壳 + API 服务）
- Shizuku（免 root 提权）
- NanoHTTPD（HTTP API）
- QEMU + QMP（USB 直通）

## 构建

推送到仓库后，GitHub Actions 会自动构建 APK，产物可在 Actions 页面下载。

## License

本项目采用 **AGPL-3.0** 协议，**禁止用于商业用途**。
