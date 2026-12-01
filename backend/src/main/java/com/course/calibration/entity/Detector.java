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

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "detector")
public class Detector {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "product_name", nullable = false, length = 100)
    private String productName;

    @Column(name = "product_model", length = 50)
    private String productModel;

    /** 制造商（厂商，用于按厂商统计合格率） */
    @Column(name = "manufacturer", nullable = false, length = 100)
    private String manufacturer;

    @Column(name = "production_date")
    private LocalDate productionDate;

    @Column(name = "send_date")
    private LocalDate sendDate;

    @Column(name = "origin", length = 100)
    private String origin;
}
