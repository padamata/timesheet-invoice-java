package com.arka.timesheet.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.*;

@Entity
@Table(name = "timesheet_entries")
public class TimesheetEntry {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @ManyToOne(optional = false)
    public Timesheet timesheet;
    public LocalDate workDate;
    @Column(precision = 6, scale = 2)
    public BigDecimal regularHours;
    @Column(precision = 6, scale = 2)
    public BigDecimal overtimeHours;
}
