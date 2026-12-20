# 指令汉语对照开发规范

先核对本地差异和实际构建目标。缺少 Git 元数据时，在项目外按相对路径备份将触及的文件，校验 SHA-256。逐批核对源码、测试结果和包内差异。发布、推送、部署和重启按用户授权范围执行。

[架构](docs/ARCHITECTURE.md) · [开发环境](docs/DEVELOPMENT.md) · [编码规范](docs/CODING-STANDARDS.md) · [隐私](docs/PRIVACY.md) · [发行检查](docs/RELEASE.md)

## 兼容约束

| 目标 | Minecraft | 最低 Loader | Java |
| --- | --- | --- | --- |
| legacy | 1.21–1.21.5 | 0.16.10 | 21 |
| modern | 1.21.6–1.21.11 | 0.17.3 | 21 |
| named | 26.1–26.1.2 | 0.19.5 | 25 |
| named-gui | 26.2–26.3 | 0.19.5 | 25 |

- 仅在 Fabric 客户端运行。保留 Mod Menu 可选设置入口。候选翻译只影响测量和绘制，点击和 Tab 保留 Brigadier 原文。默认紧凑布局、最多 10 行。
- `CommandSources` 判定来源，`CommandTree` 生成分组、行和命中统计，`RowPages` 按展开后的行数分页。折叠不应改变总词条数。屏幕负责输入、焦点和绘制。
- `CustomLabels` 管理 UTF-8 TSV，保留自定义优先级及旧文件兼容。用临时目录测试导入失败、重复路径和导出冲突。不要将个人配置、存档、日志或本机类路径加入源码和制品。

## 验证

在项目根目录用 JDK 21 运行独立测试，测试类放在 `tests/`，与 `src/main/java` 和 `src/main/resources` 分开。

```powershell
python tests/run.py
```

设置 `JAVA_HOME` 选择 JDK，`ZH_BRIGADIER` 指向本地 Brigadier JAR 以包含命令上下文测试。缺少后者时测试入口会报告跳过。`CommandRows` 包含新旧输入接口及构建标记。`CommandScope` 读取 Brigadier 的 run 重定向，优先保留完整路径自定义词条。

构建使用 `python build.py <目标> --classpath <对应类路径> --javac <编译器路径>`。准备对应游戏、Loader、Mixin、Brigadier、Gson 和 Mod Menu 依赖。`build.py` 会替换源码片段并写入实际版本和依赖范围。改动目标方法名或控件结构后要重建四组，核对生成的元数据、Mixin、资源和类清单。使用独立副本保护 `dist/` 下同名包。

本机可选包装脚本使用 `ZH_CACHE` 指定旧版编译缓存、`ZH_LIBRARIES` 指定游戏依赖库、`ZH_RUNTIME` 指定运行时父目录、`ZH_LEGACY_JAR` 指定 1.21 intermediary 客户端。26.x 沿用各目标的 classpath.txt。通用构建入口不依赖本机包装脚本。

客户端回归用隔离实例检查筛选及折叠恢复、滚动翻页、鼠标和键盘选中、TSV 往返、双列裁切和 Tab 补全。报告中分开记录独立测试、编译与实际客户端结果。
