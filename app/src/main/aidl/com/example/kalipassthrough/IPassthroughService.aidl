package com.example.kalipassthrough;

// 供其他应用调用的透传接口（Binder IPC）
interface IPassthroughService {
    // 查询服务状态
    String status();

    // 列出可用的 USB 设备（/dev/bus/usb/）
    String listUsb();

    // 把 USB 设备直通进虚拟机
    String attachUsb(int hostbus, int hostaddr, String id);

    // 移除直通的设备
    String detachUsb(String id);
}
