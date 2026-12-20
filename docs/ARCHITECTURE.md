# 客户端架构

[Java 源码](../src/main/java/local/zhcommandhints)与[资源](../src/main/resources)分别参与编译和打包。Fabric 通过 Mixin 配置加载聊天界面扩展，通过可选 Mod Menu 入口打开设置。

## 从输入到显示

`CommandListMixin` 读取当前解析结果，`CommandScope` 定位跳转到根节点的 `run`。`CommandLabels` 优先检查完整自定义路径，再查子命令、内置词表和参数。`RowRanges` 为每个弹窗保存候选替换起点，`CandidateLayout` 负责双列测量与裁切。`ChatUsageMixin` 处理参数用法提示。补全仍交给原版 `Suggestion.apply`。

## 编辑与存储

`CommandCatalog` 提取可见路径。`CommandSources` 识别来源，`CommandTree` 组织分组，`RowPages` 计算页码。`CommandRows` 处理控件绘制、鼠标与键盘，`CustomLabelsScreen` 管理筛选和编辑。`CustomLabels` 校验 UTF-8 TSV，先写临时文件再替换。`HintSettings` 管理显示偏好。

## 版本差异

`build.py` 在临时目录适配旧版绘制返回值、不同输入接口及 26.x 命名类。原始资源中的版本字段是模板值，安装包的实际约束由构建目标决定。
