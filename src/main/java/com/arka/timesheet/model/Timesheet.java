package com.arka.timesheet.model;

import jakarta.persistence.*;

import java.time.*;

@Entity
@Table(name = "timesheets")
public class Timesheet {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @ManyToOne(optional = false)
    public Assignment assignment;
    public LocalDate periodStart;
    public LocalDate periodEnd;
    public String status = "DRAFT";
    @Column(columnDefinition = "text")
    public String screenshotPath;
    @Column(columnDefinition = "text")
    public String rawOcrText;
    public OffsetDateTime createdAt = OffsetDateTime.now();
}
