-- ============================================================
-- 互感器二次压降检测仪检定信息管理系统 数据库结构（MySQL 参考 DDL）
-- 说明：实际运行由 JPA(ddl-auto) 自动建表；本文件用于数据库设计与手动建库参考。
-- ============================================================
CREATE DATABASE IF NOT EXISTS calibration DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE calibration;

-- 检测仪表表
CREATE TABLE IF NOT EXISTS detector (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '产品编号',
    product_name    VARCHAR(100) NOT NULL COMMENT '产品名称',
    product_model   VARCHAR(50)  COMMENT '产品型号',
    manufacturer    VARCHAR(100) NOT NULL COMMENT '制造商',
    production_date DATE COMMENT '生产日期',
    send_date       DATE COMMENT '送检日期',
    origin          VARCHAR(100) COMMENT '产地'
) COMMENT '检测仪表';

-- 检测员表
CREATE TABLE IF NOT EXISTS inspector (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '检测员编号',
    name       VARCHAR(50) NOT NULL COMMENT '姓名',
    department VARCHAR(100) COMMENT '所属部门',
    phone      VARCHAR(20) COMMENT '联系电话'
) COMMENT '检测员';

-- 检测实验表
CREATE TABLE IF NOT EXISTS experiment (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '实验编号',
    detector_id     BIGINT NOT NULL COMMENT '产品编号(外键)',
    inspector_id    BIGINT NOT NULL COMMENT '检测员编号(外键)',
    experiment_date DATETIME NOT NULL COMMENT '实验日期',
    item            VARCHAR(10) NOT NULL COMMENT '实验项目 PT1/PT2/CT1/CT2',
    gear            VARCHAR(20) COMMENT '档位',
    percent         DECIMAL(8,2) COMMENT '百分比',
    data_lower      DECIMAL(10,4) COMMENT '数据下限',
    data_upper      DECIMAL(10,4) COMMENT '数据上限',
    measured        DECIMAL(10,4) COMMENT '实测数据',
    result          VARCHAR(20) COMMENT '判定结果 合格/不合格',
    CONSTRAINT fk_experiment_detector  FOREIGN KEY (detector_id)  REFERENCES detector(id),
    CONSTRAINT fk_experiment_inspector FOREIGN KEY (inspector_id) REFERENCES inspector(id)
) COMMENT '检测实验';

-- 检测报告表（experiment_id 唯一约束实现 1:1）
CREATE TABLE IF NOT EXISTS report (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '报告编号',
    experiment_id BIGINT NOT NULL UNIQUE COMMENT '实验编号(外键,唯一)',
    report_date   DATETIME NOT NULL COMMENT '报告日期',
    conclusion    VARCHAR(500) COMMENT '检测结论',
    CONSTRAINT fk_report_experiment FOREIGN KEY (experiment_id) REFERENCES experiment(id)
) COMMENT '检测报告';
