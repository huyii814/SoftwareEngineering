# Git 提交记录（已实际提交）

仓库规范：命名「项目名-学号-姓名」、公有仓库、配置 .gitignore、不提交编译产物。

## 已完成的提交（共 9 次，满足"≥5 次有效 commit"）

| # | 提交号 | 提交信息 | 内容 |
| - | ------ | -------- | ---- |
| 1 | fa12b75 | feat: 搭建项目骨架（后端分层+前端脚手架+数据库schema） | Maven/Spring Boot 骨架、Vue3 脚手架、4 张表实体与 Repository、schema.sql、README、.gitignore |
| 2 | 1eeede5 | feat: 数据输入模块（手动录入+CSV/Excel批量导入） | 设备/检测员/实验录入接口与表单、CSV/Excel 批量导入（含 GBK 回退）、导入模板下载 |
| 3 | 08583c6 | feat: 数据管理模块（分页查询+增删改查） | 分页与多条件组合查询、修改、删除，联动完整性校验 |
| 4 | 59ff0c2 | feat: 查询统计模块（联表查询+ECharts统计图表） | 按天/按月/按厂商 GROUP BY 统计、概览卡片、三个 ECharts 图表 |
| 5 | 11b9775 | feat: 报告生成模块（自动生成检测报告+PDF导出） | OpenPDF 生成检测报告、报告预览、PDF 下载与内联打印 |
| 6 | 53d1d43 | feat: 前端静态资源由后端统一托管，支持单端口运行 | vite 打包输出到 backend/static、hash 路由、README 单端口说明 |
| 7 | db4348f | feat: 数据库切换为 MySQL 长期存储（连接信息走环境变量） | MySQL 建库、配置调整、README 更新 |
| 8 | 9a87791 | feat: 数据库连接信息统一配置到 pom.xml（Maven 资源过滤） | pom 属性 + `@db.url@` 占位符 |
| 9 | 9f76b2b | fix: 数据库口令改为环境变量传入，不再写入仓库 | 口令改用 `${DB_PASSWORD:}`，仓库不留敏感信息 |

## 后续建议的提交节点

- `docs: 补充课程设计报告`
- `fix: 修复xxx`（发现 bug 时如实描述）
- `test: 补充核心功能测试用例`

> 说明：commit 均由本人执行，信息如实描述对应改动；若采用 AI 辅助生成代码，需在报告的《AI 使用声明》中如实登记。
