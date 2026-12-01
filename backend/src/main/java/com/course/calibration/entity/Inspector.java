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

/**
 * 检测员实体。
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "inspector")
public class Inspector {

    /** 检测员编号（主键，自增） */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 姓名 */
    @Column(name = "name", nullable = false, length = 50)
    private String name;

    /** 所属部门 */
    @Column(name = "department", length = 100)
    private String department;

    /** 联系电话 */
    @Column(name = "phone", length = 20)
    private String phone;
}
