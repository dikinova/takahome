如果你的目标是 **Windows 11 上长期运行一个比较稳定的 Ubuntu WSL2，并且你以前经常遇到“WSL2 突然无法启动”**，我会重点从下面几个方面做。

微软目前也明确建议保持 WSL 更新；另外 WSL2 的网络依赖 Windows 的 HNS/ICS 等组件，所以不要随意禁用相关 Windows 服务。([Microsoft Learn][1])

## 1. 首先：保持 WSL 本身更新

建议安装/使用 Microsoft Store 版本的 WSL，并定期：

```powershell
wsl --update
```

检查：

```powershell
wsl --version
wsl --status
```

微软目前推荐 Store 版本，因为它可以比完全依赖 Windows 系统组件更及时地获得 WSL 更新。([Microsoft Learn][1])

---

## 2. 不要随便关闭这些 Windows 功能

WSL2 的稳定性非常依赖 Windows 虚拟化和网络组件。

至少确保：

```text
Virtual Machine Platform
Windows Subsystem for Linux
```

正常启用。

BIOS/UEFI 中：

```text
Intel VT-x
或
AMD-V / SVM
```

也要保持开启。

尤其是你之前遇到过 **WSL2 VM 无法启动** 的情况，不建议为了优化 Windows 而去关闭 Hyper-V 相关虚拟化组件。

---

## 3. 不要禁用 ICS / SharedAccess

这个非常重要。

WSL2 默认网络依赖 Windows Host Network Service 和 Internet Connection Sharing 相关机制。微软的故障排查文档明确指出，如果禁用 ICS，可能导致 WSL2 网络创建失败甚至无法正常创建 WSL2 环境。([Microsoft Learn][2])

所以不要为了“减少后台服务”之类的目的把：

```text
Internet Connection Sharing (ICS)
SharedAccess
```

强制禁掉。

---

# 4. `.wslconfig` 不要乱改

Windows：

```text
C:\Users\<你的用户名>\.wslconfig
```

这是**所有 WSL2 发行版的全局配置**。([Microsoft Learn][3])

如果你追求稳定，我建议一开始甚至可以**不创建 `.wslconfig`**。

让 WSL 使用默认值。

等确定需要限制内存、CPU、swap、网络模式以后再修改。

例如确实需要限制资源时，可以使用：

```ini
[wsl2]
memory=8GB
processors=4
swap=4GB
```

但不要一开始就塞大量参数。

尤其不要随便设置：

```ini
kernel=
kernelCommandLine=
networkingMode=
firewall=
dnsTunneling=
```

这些高级选项。

**稳定性优先的话，默认配置通常比大量自定义配置更容易维护。**

---

# 5. WSL 的 VHDX 不要放在奇怪的文件系统上

这是我比较建议你注意的一点。

WSL2 的 Linux 文件系统实际存储在：

```text
ext4.vhdx
```

里面。微软文档也明确说明 WSL2 使用 VHD 来保存 Linux 文件系统。([Microsoft Learn][4])

比较推荐：

```text
C:
└── WSL
    └── Ubuntu
        └── ext4.vhdx
```

或者：

```text
D:
└── WSL
    └── Ubuntu
        └── ext4.vhdx
```

前提是这个盘是正常的 **NTFS 本地磁盘**。

我不建议把 WSL VHDX 放到：

```text
网络共享
SMB
某些第三方虚拟磁盘
同步盘
云盘目录
```

里面。

尤其不要：

```text
OneDrive
Dropbox
Google Drive
```

同步 `ext4.vhdx`。

VHDX 本身就是一个大型虚拟磁盘文件，文件同步程序对这种文件并不友好。

---

# 6. 不要把大量 Linux 工作目录放在 `/mnt/c`

如果你运行：

```text
C:\Users\xxx\project
```

对应：

```text
/mnt/c/Users/xxx/project
```

可以使用，但如果这是一个 Linux 项目大量进行：

```text
git
npm
Gradle
Kotlin
Docker
编译
大量小文件
```

我更推荐：

```text
/home/xxx/project
```

也就是：

```text
WSL ext4
└── home
    └── xxx
        └── project
```

而不是：

```text
/mnt/c/project
```

这样通常更符合 WSL2 的设计。

---

# 7. 不要让 WSL 磁盘无限膨胀

WSL2 的 VHDX 会随着使用增长。微软也专门提供了 WSL 磁盘空间管理文档。([Microsoft Learn][4])

Ubuntu 中定期看看：

```bash
df -h
```

Windows：

```powershell
wsl --list --verbose
```

如果你长期运行：

```text
Docker
Gradle
Kotlin
Node
编译缓存
apt cache
```

VHDX 很容易越来越大。

---

# 8. 最重要：建立 WSL 备份

如果你真正关心的是：

> “即使 WSL2 又坏了，我也不要重新配置整个 Ubuntu。”

那么**备份比任何稳定性优化都重要**。

例如：

```powershell
wsl --export Ubuntu D:\Backup\Ubuntu.tar
```

微软官方支持 `wsl --export` 来导出整个发行版。([Microsoft Learn][1])

如果你的发行版很大，也可以使用 VHD 格式：

```powershell
wsl --export Ubuntu D:\Backup\Ubuntu.vhdx --format vhd
```

以后可以重新导入。

这点特别适合你这种会在 Ubuntu 里面安装很多服务器软件的人。

---

# 9. 不要频繁使用 `wsl --unregister`

这个命令：

```powershell
wsl --unregister Ubuntu
```

是**破坏性的**。

它会删除整个发行版的数据。微软文档也特别警告这一点。([Microsoft Learn][1])

所以遇到：

```text
Ubuntu 无法启动
```

不要第一反应：

```powershell
wsl --unregister Ubuntu
```

应该先诊断。

---

# 10. 遇到 WSL 异常，先用这套顺序

例如突然：

```text
wsl
```

无法进入。

先：

```powershell
wsl --status
```

然后：

```powershell
wsl --list --verbose
```

再：

```powershell
wsl --version
```

然后：

```powershell
wsl --shutdown
```

重新启动：

```powershell
wsl -d Ubuntu
```

微软也把 `wsl --shutdown` 作为重启 WSL2 VM 的标准方法。([Microsoft Learn][1])

如果只是某一个发行版有问题，可以：

```powershell
wsl --terminate Ubuntu
```

而不是直接关闭所有 WSL。([Microsoft Learn][1])

---

# 11. 修改 `.wslconfig` 后不要立即测试

这个很容易踩坑。

微软现在明确说明，`.wslconfig` 的修改需要等 WSL 子系统完全停止以后才会生效；通常需要等待约 8 秒，或者直接：

```powershell
wsl --shutdown
```

然后重新启动。([Microsoft Learn][3])

所以：

```text
修改 .wslconfig
        ↓
wsl --shutdown
        ↓
重新 wsl
```

不要修改后直接打开一个新的 WSL 窗口，然后判断“配置没有生效”。

---

# 12. 如果你准备让 Ubuntu 长期运行 SSH / Javalin / Docker

结合你前面的问题，我会建议你的 WSL2 尽量采用这种结构：

```text
Windows 11
│
├── NTFS
│   └── D:\WSL\
│       └── Ubuntu\
│           └── ext4.vhdx
│
└── WSL2
    └── Ubuntu
        │
        ├── /home
        │   └── xxx
        │       ├── projects
        │       └── scripts
        │
        ├── SSH
        ├── Javalin
        ├── Java/Kotlin
        └── Docker（如果确实需要）
```

并且：

```text
WSL 本身
    ↓
尽量保持官方默认配置

项目源码
    ↓
放 Linux filesystem

重要数据
    ↓
Windows/独立磁盘/你的 NAS 做备份

网络
    ↓
Mirrored networking（如果确实需要 LAN 直接访问）

备份
    ↓
定期 wsl --export
```

### 如果你的第一目标是“稳定”，我尤其推荐这 5 条

**① WSL 保持最新**

```powershell
wsl --update
```

**② 不要关闭 Virtual Machine Platform / WSL / ICS**

**③ 不要把 `ext4.vhdx` 放进 OneDrive/SMB/同步盘**

**④ Linux 项目尽量放 `/home`，不要全部放 `/mnt/c`**

**⑤ 定期 `wsl --export`**

这几项对你这种“以前已经多次遇到 WSL2 无法启动”的情况，比各种所谓的性能优化更值得优先做。

[1]: https://learn.microsoft.com/en-us/windows/wsl/basic-commands?utm_source=chatgpt.com "Basic commands for WSL | Microsoft Learn"
[2]: https://learn.microsoft.com/en-us/windows/wsl/troubleshooting?utm_source=chatgpt.com "Troubleshooting Windows Subsystem for Linux | Microsoft Learn"
[3]: https://learn.microsoft.com/en-us/windows/wsl/wsl-config?utm_source=chatgpt.com "Advanced settings configuration in WSL | Microsoft Learn"
[4]: https://learn.microsoft.com/zh-cn/windows/wsl/disk-space?utm_source=chatgpt.com "如何管理 WSL 磁盘空间 | Microsoft Learn"
