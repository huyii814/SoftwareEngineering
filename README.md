# 互感器二次压降检测仪检定信息管理系统

用于互感器二次压降检测仪的检定信息管理，覆盖数据录入、数据维护、统计分析与检测报告输出全流程。

## 功能模块

| 模块 | 功能 |
| ---- | ---- |
| 数据输入 | 手动录入检测仪表、检测员与检测实验；支持 CSV/Excel 批量导入（校验表头、逐行错误提示、兼容 Excel 日期格式）与模板下载；判定结果按实测数据与允许范围自动计算并实时显示 |
| 数据管理 | 检测实验、检测仪表、检测员的分页查询（编号升序、每页 15 条）、修改、删除；支持设备/项目/判定/厂商/日期组合筛选；存在关联数据时禁止删除；删除后回收自增编号保持连续 |
| 查询统计 | 概览统计、按时间段统计检测数量、按月统计检测工作量、按厂商统计合格率（联表 GROUP BY），图表由 ECharts 呈现 |
| 报告生成 | 根据检测实验结果生成检测报告，结论与实验判定自动保持一致；支持 PDF 导出（前端 Blob 下载）与打印预览（浏览器打印） |

## 技术栈及选型理由

| 层次 | 技术 | 选型理由 |
| ---- | ---- | -------- |
| 前端 | Vue3 + Vite + Element Plus + ECharts + Axios | 组件化与响应式开发效率高；Vite 构建快；Element Plus 表格/表单组件成熟；ECharts 满足统计图表需求 |
| 后端 | Spring Boot 3 + Java 17 + Spring Data JPA | 约定优于配置，RESTful 开发高效；JPA 减少样板 SQL，Specification 支持动态条件查询 |
| 数据库 | MySQL 8 | 关系型、支持事务、联表查询能力强（统计功能大量使用联表），普及率高 |
| 报告生成 | OpenPDF + Apache POI + OpenCSV | OpenPDF 生成 PDF 报告；POI 处理 Excel 导入；OpenCSV 批量导入 CSV |

## 目录结构

```
backend/    Spring Boot 后端（Maven，Java 17）
frontend/   Vue3 前端（Vite）
```

后端分层：`controller` → `service` → `repository` → `entity`，出入参使用 `dto`，统一响应 `Result`，异常由 `GlobalExceptionHandler` 处理。

## 环境要求

- JDK 17
- Maven 3.6+
- Node.js 16+ 与 npm
- MySQL 8（未安装时可用 H2 内存库运行）

## 启动步骤

### 后端

默认使用 MySQL 长期存储。连接地址与用户名配置在 `backend/pom.xml` 的 `<properties>` 中：

```xml
<properties>
    <db.url>jdbc:mysql://localhost:3306/calibration?...</db.url>
    <db.username>root</db.username>
</properties>
```

打包时 Maven 资源过滤把 `application.yml` 中的 `@db.url@`、`@db.username@` 替换为上述值；数据库口令通过环境变量 `DB_PASSWORD` 传入：

```powershell
$env:DB_PASSWORD = "你的MySQL密码"
cd backend
mvn spring-boot:run
```

> 数据库 `calibration` 会自动创建（utf8mb4），表结构由 JPA 自动建立。
> 本地可直接运行项目根目录的 `run-local.ps1`（已填好口令，且被 .gitignore 排除）。

使用 H2 内存库（无需 MySQL，重启后数据清空）：

```powershell
$env:SPRING_PROFILES_ACTIVE = "h2"
cd backend
mvn spring-boot:run
```

后端接口地址 `http://localhost:8080/api/**`；H2 模式下控制台为 `http://localhost:8080/h2-console`。

### 前端（开发模式）

```bash
cd frontend
npm install
npm run dev
```

访问 `http://localhost:5173`，`/api` 请求由 Vite 代理到后端 8080。

### 单端口运行（演示模式）

```bash
cd frontend
npm run build          # 产物输出到 backend/src/main/resources/static
cd ../backend
mvn spring-boot:run    # 访问 http://localhost:8080
```

前端使用 hash 路由（如 `http://localhost:8080/#/statistics`），无需后端配置路由回退。

## 接口一览

| 方法 | 路径 | 说明 |
| ---- | ---- | ---- |
| GET/POST | `/api/detectors` | 检测仪表列表 / 新增 |
| GET | `/api/detectors/page` | 检测仪表分页（keyword、manufacturer） |
| PUT/DELETE | `/api/detectors/{id}` | 修改 / 删除检测仪表 |
| GET/POST | `/api/inspectors` | 检测员列表 / 新增 |
| GET | `/api/inspectors/page` | 检测员分页（keyword） |
| PUT/DELETE | `/api/inspectors/{id}` | 修改 / 删除检测员 |
| POST | `/api/experiments` | 新增检测实验 |
| GET | `/api/experiments/page` | 实验分页（detectorId、item、result、manufacturer、dateFrom、dateTo） |
| GET/PUT/DELETE | `/api/experiments/{id}` | 实验详情 / 修改 / 删除 |
| POST | `/api/import/{type}` | 批量导入（CSV/Excel） |
| GET | `/api/import/templates/{type}` | 下载导入模板 |
| GET | `/api/statistics/summary` | 概览统计 |
| GET | `/api/statistics/daily` | 按天统计检测数量 |
| GET | `/api/statistics/monthly` | 按月统计检测工作量 |
| GET | `/api/statistics/manufacturer` | 按厂商统计合格率 |
| GET | `/api/reports/preview/{experimentId}` | 报告信息（不存在时自动创建） |
| GET | `/api/reports/{experimentId}/pdf` | 导出报告 PDF（默认返回文件流，前端经 Blob 下载；inline=true 时内联预览） |

> 分页接口的 `size` 取值范围为 1~100，超出按边界值处理。

## 数据库设计

- `detector` 检测仪表：id(PK)、product_name、product_model、manufacturer、production_date、send_date、origin
- `inspector` 检测员：id(PK)、name、department、phone
- `experiment` 检测实验：id(PK)、detector_id(FK)、inspector_id(FK)、experiment_date、item、gear、percent、data_lower、data_upper、measured、result
- `report` 检测报告：id(PK)、experiment_id(FK, UNIQUE)、report_date、conclusion

关系：detector 1—N experiment；inspector 1—N experiment；experiment 1—1 report。

完整建表语句见 `backend/src/main/resources/schema.sql`。

数据一致性约定：

- 检测实验的判定结果由实测数据与数据上下限自动计算，编辑保存时重新判定
- 关联报告的检测结论随实验判定同步刷新，不保留过期结论
- 删除记录后将自增编号回收到 `max(id)+1`，保证编号连续（编号可能被复用）

## 文档与测试数据

- `docs/分析建模.md`：数据模型、功能模型、行为模型、用例/活动/类/时序模型与 UI 设计要点，含模型与实现的对应关系（Mermaid 描述，GitHub 可直接渲染）
- `docs/项目测试方案.docx`：测试方案排版文档，可直接打印填写"实际结果"
- `docs/项目测试方案.md`：同上内容源文件（测试环境、数据集说明、测试用例、SQL 一致性核对语句）
- `docs/test-data.sql`：测试数据集（10 台检测仪表、3 名检测员、90 条检测实验及对应报告），导入后共 13 台设备 / 5 名检测员 / 98 条实验
- `docs/test-csv/`：批量导入测试文件
  - `experiment-import.csv` / `detector-import.csv` / `inspector-import.csv`：各含 1 行错误数据，验证逐行报错
  - `*-gbk.csv`：GBK 编码文件，验证编码回退
  - `empty-import.csv`：0 字节文件，验证空文件提示
  - `no-header-import.csv`：首行为数据，验证表头校验提示

导入方式：

```bash
mysql -u root -p --default-character-set=utf8mb4 calibration < docs/test-data.sql
```

## 提交信息规范

- `feat: 新增xx功能` / `fix: 修复xxbug` / `docs: 补充文档`
- 历史提交见 `GIT_COMMIT_PLAN.md`
