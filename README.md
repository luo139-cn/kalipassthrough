# KaliPassthrough

> 免 root 的 USB 网卡透传 + HTTP API 服务（Kalidroid 思路复刻）

把 USB 网卡（如 AR9271、RTL8812AU 等）**免 root** 透传进虚拟机，再通过 HTTP API 暴露给其他应用调用。

---

## ⚠️ 重要声明

- 本项目采用 **AGPL-3.0** 协议，**禁止任何商业用途**。
- 本项目仅用于**学习、研究、安全测试**等合法场景。
- **请勿用于非法活动**：抓取他人网络、破解他人 WiFi、未授权访问等行为均属违法，后果自负。
- 使用本项目即表示你已阅读并同意上述条款。

---

## 功能特性

- ✅ **免 root**：基于 Shizuku（无线 ADB 配对），不刷机、不解锁、不丢保修
- ✅ **USB 网卡透传**：通过 QEMU QMP 的 `usb-host` 直通，把网卡交给虚拟机里的 Linux 驱动
- ✅ **HTTP API**：对外暴露 `attach/detach/list` 接口，别的应用可调用
- ✅ **自动构建**：推送代码后 GitHub Actions 自动编译 APK

---

## 工作原理

```
安卓设备（免 root）
   └─ Shizuku（无线 ADB 配对激活，无需 root）
        └─ 以 shell 权限访问 /dev/bus/usb/ 获取 USB 设备节点
             └─ QEMU + QMP（device_add usb-host 直通）
                  └─ 虚拟机内 Linux 内核加载网卡驱动（ath9k_htc 等）
                       └─ HTTP API（attach / detach / list）
```

**为什么能免 root？**

传统安卓 App 直接透传 USB，卡死在「内核不认网卡驱动」这一关，必须 root 才能加载内核模块。

本项目换个思路：**不靠安卓认网卡，而是把网卡整个丢给虚拟机里的 Linux 去认**。安卓只负责「把 USB 设备当原始数据流交给 QEMU」，驱动加载发生在虚拟机内部，与安卓内核无关。

**Shizuku 在这里的作用**：给 App 提供 shell 权限（等同 adb 用户），使得 App 能访问 `/dev/bus/usb/` 设备节点，这是 QEMU `usb-host` 直通的前提——从而**用 Shizuku 替代 root**。

---

## 技术栈

| 层 | 技术 |
|----|------|
| App 壳 + API | Kotlin |
| 免 root 提权 | Shizuku |
| HTTP API | NanoHTTPD |
| USB 直通 | QEMU + QMP |

---

## 安装与使用

### 前置条件

1. 一台 **ARM64** 安卓设备，系统 **Android 8+**（推荐 11+）
2. 支持 **USB OTG**，能接 USB 网卡
3. 一根 USB 网卡（如 AR9271）

### 步骤

1. **安装 Shizuku**
   - 从官网 <https://shizuku.rikka.app> 或应用商店下载安装

2. **激活 Shizuku（免 root）**
   - 手机开启「开发者选项」→ 打开「无线调试」
   - 打开 Shizuku → 选择「无线调试」→ 完成配对
   - 全程不刷机、不 root

3. **安装本 App**
   - 从 Release 页面下载 APK 安装
   - 打开后授予 Shizuku 权限

4. **插上 USB 网卡**
   - App 会通过 Shizuku 枚举 `/dev/bus/usb/`，检测是否能读到网卡设备节点

---

## HTTP API 接口

API 服务默认监听 `8080` 端口。

### 1. 状态查询

```
GET /api/status
```

返回：
```json
{"status":"running","qmp":true}
```

### 2. 列出 USB 设备

```
GET /api/usb/list
```

返回：
```json
{"devices":"crw-rw-r-- 1 root root 189, 2 ..."}
```

### 3. 直通 USB 网卡进虚拟机

```
POST /api/usb/attach?hostbus=1&hostaddr=2
```

| 参数 | 说明 |
|------|------|
| hostbus | USB 总线号（默认 1）|
| hostaddr | USB 设备地址（默认 2）|

返回：
```json
{"ok":true,"msg":"..."}
```

### 4. 移除直通的设备

```
POST /api/usb/detach?id=wifi0
```

| 参数 | 说明 |
|------|------|
| id | QMP 设备 id（默认 wifi0）|

---

## 构建

**自动构建（推荐）**：推送代码到仓库，GitHub Actions 自动编译，产物在 Actions 页面下载。

**本地构建**：

```bash
# 需 Android Studio / Gradle 8.5 / JDK 17
gradle assembleDebug
```

产物：`app/build/outputs/apk/debug/app-debug.apk`

---

## 已知限制

1. **性能**：无 pKVM 的普通设备（如红米、小米）走 QEMU 软件模拟，虚拟机运行较慢、发热明显。
2. **免 root 边界**：能否访问 `/dev/bus/usb/` 取决于设备具体实现，个别 ROM 可能仍需 root。
3. **预览状态**：QMP 通信与 Shizuku shell 读 USB 的逻辑目前为骨架实现，需实测验证后补全。

---

## License

本项目采用 **AGPL-3.0** 协议。**禁止商业用途**，衍生作品必须以相同协议开源。

详见 [LICENSE](LICENSE)。
