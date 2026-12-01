package com.course.calibration.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/**
 * 被检测设备（互感器二次压降检测仪）实体。
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "detector")
public class Detector {

    /** 产品编号（主键，自增） */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 产品名称 */
    @Column(name = "product_name", nullable = false, length = 100)
    private String productName;

    /** 产品型号 */
    @Column(name = "product_model", length = 50)
    private String productModel;

    /** 制造商（厂商，用于按厂商统计合格率） */
    @Column(name = "manufacturer", nullable = false, length = 100)
    private String manufacturer;

    /** 生产日期 */
    @Column(name = "production_date")
    private LocalDate productionDate;

    /** 送检日期 */
    @Column(name = "send_date")
    private LocalDate sendDate;

    /** 产地 */
    @Column(name = "origin", length = 100)
    private String origin;
}
