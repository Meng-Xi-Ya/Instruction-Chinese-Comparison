# 参与指令汉语对照

报告漏译时请写出 Minecraft、Loader、模组版本以及最短复现指令，并指出光标位置和预期中文。服务器插件请附上可公开的帮助文字。提交前请按[隐私说明](docs/PRIVACY.md)脱敏。

1. 从 main 建立分支。先读[架构说明](docs/ARCHITECTURE.md)和[编码规范](docs/CODING-STANDARDS.md)。
2. 词条修改可从[扩展词表](src/main/resources/zhcommandhints-profile.properties)入手。附上来源、完整指令路径和同名候选的反例。
3. 按[开发指南](docs/DEVELOPMENT.md)运行测试。涉及渲染或输入时记录实测客户端版本、界面缩放及截图。
4. 在 PR 里列出通过、失败和跳过项。涉及安装或兼容范围时同步更新 README 和[变更记录](CHANGELOG.md)。
