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

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "experiment")
public class Experiment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "detector_id", nullable = false)
    private Detector detector;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "inspector_id", nullable = false)
    private Inspector inspector;

    /** 实验日期（用于按时间段、按月统计） */
    @Column(name = "experiment_date", nullable = false)
    private LocalDateTime experimentDate;

    @Column(name = "item", nullable = false, length = 10)
    private String item;

    @Column(name = "gear", length = 20)
    private String gear;

    @Column(name = "percent", precision = 8, scale = 2)
    private BigDecimal percent;

    @Column(name = "data_lower", precision = 10, scale = 4)
    private BigDecimal dataLower;

    @Column(name = "data_upper", precision = 10, scale = 4)
    private BigDecimal dataUpper;

    @Column(name = "measured", precision = 10, scale = 4)
    private BigDecimal measured;

    /** 判定结果：合格 / 不合格（用于合格率统计） */
    @Column(name = "result", length = 20)
    private String result;
}
