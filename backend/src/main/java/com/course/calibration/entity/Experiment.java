package com.course.calibration.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 检测实验实体（核心实体），记录一次检定实验的输入与结果数据。
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "experiment")
public class Experiment {

    /** 实验编号（主键，自增） */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 被检测设备（多对一） */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "detector_id", nullable = false)
    private Detector detector;

    /** 检测员（多对一） */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "inspector_id", nullable = false)
    private Inspector inspector;

    /** 实验日期（用于按时间段、按月统计） */
    @Column(name = "experiment_date", nullable = false)
    private LocalDateTime experimentDate;

    /** 实验项目：PT1 / PT2 / CT1 / CT2 */
    @Column(name = "item", nullable = false, length = 10)
    private String item;

    /** 档位 */
    @Column(name = "gear", length = 20)
    private String gear;

    /** 百分比 */
    @Column(name = "percent", precision = 8, scale = 2)
    private BigDecimal percent;

    /** 数据下限 */
    @Column(name = "data_lower", precision = 10, scale = 4)
    private BigDecimal dataLower;

    /** 数据上限 */
    @Column(name = "data_upper", precision = 10, scale = 4)
    private BigDecimal dataUpper;

    /** 实测数据 */
    @Column(name = "measured", precision = 10, scale = 4)
    private BigDecimal measured;

    /** 判定结果：合格 / 不合格（用于合格率统计） */
    @Column(name = "result", length = 20)
    private String result;
}
