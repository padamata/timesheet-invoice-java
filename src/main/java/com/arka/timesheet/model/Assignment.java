package com.arka.timesheet.model;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "assignments")
public class Assignment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @ManyToOne(optional = false)
    public Employee employee;
    @ManyToOne(optional = false)
    public Project project;
    @Column(precision = 12, scale = 2)
    public BigDecimal hourlyRate;
    @Column(precision = 5, scale = 2)
    public BigDecimal overtimeMultiplier = new BigDecimal("1.5");
}
