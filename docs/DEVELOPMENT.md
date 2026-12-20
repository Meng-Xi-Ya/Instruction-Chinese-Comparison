# 开发与验证

准备 Python 3.11 或 3.12、JDK 21 和 JDK 25。命令在仓库根执行。Python 脚本只依赖标准库。

## 本地测试

将 `JAVA_HOME` 指向 JDK 21 或 25。将 `ZH_BRIGADIER` 指向游戏依赖中的 `com/mojang/brigadier/1.3.10/brigadier-1.3.10.jar`。运行 `python tests/run.py`。不提供这个变量时会跳过 Brigadier 测试。CI 下载并校验该依赖，运行五组测试。

## 构建目标

| 参数 | Minecraft | 最低 Fabric Loader | JDK |
| --- | --- | --- | --- |
| legacy | 1.21–1.21.5 | 0.16.10 | 21 |
| modern | 1.21.6–1.21.11 | 0.17.3 | 21 |
| named | 26.1–26.1.2 | 0.19.5 | 25 |
| named-gui | 26.2–26.3 | 0.19.5 | 25 |

每组分别设置 `MC_CP`，包含对应客户端、Fabric Loader、Mixin、Mod Menu、Gson、Brigadier 及客户端所需库。Windows 使用分号连接路径，Linux 使用冒号。legacy 使用 1.21 intermediary，modern 使用 1.21.11 intermediary，named 和 named-gui 分别使用 26.1 和 26.2 命名客户端。以下为 PowerShell 示例。

```powershell
python build.py modern --classpath "$env:MC_CP" --javac "$env:JAVA_HOME/bin/javac.exe"
```

构建写入 `dist/`，同名文件会被替换。用独立工作副本验证四组。CI 只运行可独立执行的测试。完整构建和实机验收见[发行检查](RELEASE.md)。
