package com.course.calibration.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 检测报告实体，一次检测实验对应一份检测报告（一对一）。
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "report")
public class Report {

    /** 报告编号（主键，自增） */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 对应检测实验（一对一，唯一约束） */
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "experiment_id", nullable = false, unique = true)
    private Experiment experiment;

    /** 报告日期 */
    @Column(name = "report_date", nullable = false)
    private LocalDateTime reportDate;

    /** 检测结论 */
    @Column(name = "conclusion", length = 500)
    private String conclusion;
}
