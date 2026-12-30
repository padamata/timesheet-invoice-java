package com.arka.timesheet.model;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "invoice_items")
public class InvoiceItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @ManyToOne(optional = false)
    public Invoice invoice;
    public String description;
    @Column(precision = 10, scale = 2)
    public BigDecimal quantity;
    @Column(precision = 12, scale = 2)
    public BigDecimal unitRate;
    @Column(precision = 14, scale = 2)
    public BigDecimal amount;
}
