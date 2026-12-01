# 互感器二次压降检测仪检定信息管理系统

本系统用于互感器二次压降检测仪的检定信息管理，实现数据输入、数据管理、查询统计、报告生成四大核心功能。

## 技术栈及选型理由

| 层次 | 技术 | 选型理由 |
| ---- | ---- | -------- |
| 前端 | Vue3 + Vite + Element Plus + ECharts + Axios | Vue3 组件化、响应式开发效率高；Vite 构建快；Element Plus 表格/表单组件成熟；ECharts 满足统计图表需求 |
| 后端 | Spring Boot 3 + Java 17 + Spring Data JPA | 约定优于配置、自动装配，RESTful 开发高效；Java 生态成熟稳定；JPA 减少样板 SQL |
| 数据库 | MySQL 8 | 关系型、支持事务、联表查询能力强（查询统计大量使用联表），普及率高 |
| 报告生成 | OpenPDF + Apache POI + OpenCSV | OpenPDF 生成 PDF 报告；POI 处理 Excel 导入导出；OpenCSV 批量导入 CSV，均开源 |

## 目录结构

```
backend/    Spring Boot 后端（Maven，Java 17）
frontend/   Vue3 前端（Vite）
```

## 环境要求

- JDK 17
- Maven 3.6+
- Node.js 16+ 与 npm
- MySQL 8（可选：未安装时可用 H2 内存库运行）

## 启动步骤

### 后端

后端默认使用 **MySQL** 长期存储。数据库连接信息统一配置在 `backend/pom.xml` 的 `<properties>` 中：

```xml
<properties>
    <db.url>jdbc:mysql://localhost:3306/calibration?...</db.url>
    <db.username>root</db.username>
    <db.password>你的MySQL密码</db.password>
</properties>
```

打包时 Maven 资源过滤会把 `application.yml` 中的 `@db.url@`、`@db.username@`、`@db.password@` 替换为上述值，因此直接运行即可：

```powershell
# 方式一：使用 MySQL（推荐，数据长期保存）
cd backend
mvn spring-boot:run
```

> 数据库 `calibration` 会自动创建（utf8mb4），表结构由 JPA 自动建立。

```powershell
# 方式二：使用 H2 内存库（无需 MySQL，快速体验，重启后数据清空）
$env:SPRING_PROFILES_ACTIVE = "h2"
cd backend
mvn spring-boot:run
```

> ⚠️ 注意：`pom.xml` 会提交到公开仓库，数据库口令会随之公开。若仓库需公开，建议使用单独的只读/测试数据库账号，或把口令改为环境变量方式（`${DB_PASSWORD:}`）。

后端启动后接口地址：`http://localhost:8080/api/**`，H2 控制台：`http://localhost:8080/h2-console`。

### 前端（开发模式，热更新）

```bash
cd frontend
npm install
npm run dev
```

前端启动后访问：`http://localhost:5173`（`/api` 请求已代理到后端 8080）。

### 单端口运行（演示模式）

前端打包产物会输出到后端静态资源目录，打包后只需启动后端，一个端口即可访问完整系统：

```bash
cd frontend
npm run build          # 输出到 backend/src/main/resources/static
cd ../backend
mvn spring-boot:run    # 启动后访问 http://localhost:8080
```

> 前端使用 hash 路由（如 `http://localhost:8080/#/statistics`），无需后端配置路由回退。

## 数据库设计（4 张表）

- `detector` 检测仪表：id(PK)、product_name、product_model、manufacturer、production_date、send_date、origin
- `inspector` 检测员表：id(PK)、name、department、phone
- `experiment` 检测实验表：id(PK)、detector_id(FK)、inspector_id(FK)、experiment_date、item、gear、percent、data_lower、data_upper、measured、result
- `report` 检测报告表：id(PK)、experiment_id(FK, UNIQUE)、report_date、conclusion

关系：detector 1—N experiment；inspector 1—N experiment；experiment 1—1 report。

完整建表语句见 `backend/src/main/resources/schema.sql`。

## 提交规范

- `feat: 新增xx功能` / `fix: 修复xxbug` / `docs: 补充文档`
- 项目全程不少于 5 次有效 commit，节点建议见 `GIT_COMMIT_PLAN.md`。
