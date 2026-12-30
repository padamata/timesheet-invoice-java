package com.arka.timesheet.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.*;

@Entity
@Table(name = "invoices")
public class Invoice {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @OneToOne(optional = false)
    public Timesheet timesheet;
    public String invoiceNumber;
    public LocalDate invoiceDate;
    public LocalDate dueDate;
    @Column(precision = 14, scale = 2)
    public BigDecimal subtotal;
    public String status = "ISSUED";
}
