package com.arka.timesheet.service;

import com.arka.timesheet.model.Invoice;
import com.arka.timesheet.model.InvoiceItem;
import com.arka.timesheet.model.Timesheet;
import com.arka.timesheet.model.TimesheetEntry;
import com.arka.timesheet.repo.InvoiceItemRepository;
import com.arka.timesheet.repo.InvoiceRepository;
import com.example.timesheet.model.*;
import com.example.timesheet.repo.*;
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.math.*;
import java.time.LocalDate;
import java.util.*;

@Service
public class InvoiceService {
    private final InvoiceRepository invoices;
    private final InvoiceItemRepository items;
    private final TimesheetService timesheets;

    public InvoiceService(InvoiceRepository i, InvoiceItemRepository it, TimesheetService t) {
        invoices = i;
        items = it;
        timesheets = t;
    }

    @Transactional
    public Invoice generate(Long timesheetId) {
        Timesheet t = timesheets.get(timesheetId);
        if (!t.status.equals("APPROVED")) throw new IllegalStateException("Timesheet must be approved");
        if (invoices.findByTimesheetId(timesheetId).isPresent())
            throw new IllegalStateException("Invoice already exists");
        BigDecimal regular = BigDecimal.ZERO, ot = BigDecimal.ZERO;
        for (TimesheetEntry e : timesheets.entries(timesheetId)) {
            regular = regular.add(e.regularHours);
            ot = ot.add(e.overtimeHours);
        }
        BigDecimal rate = t.assignment.hourlyRate;
        BigDecimal otRate = rate.multiply(t.assignment.overtimeMultiplier);
        Invoice i = new Invoice();
        i.timesheet = t;
        i.invoiceNumber = "INV-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase();
        i.invoiceDate = LocalDate.now();
        i.dueDate = i.invoiceDate.plusDays(30);
        i.subtotal = regular.multiply(rate).add(ot.multiply(otRate)).setScale(2, RoundingMode.HALF_UP);
        invoices.save(i);
        add(i, "Regular hours", regular, rate);
        if (ot.signum() > 0) add(i, "Overtime hours", ot, otRate);
        return i;
    }

    private void add(Invoice i, String description, BigDecimal qty, BigDecimal rate) {
        InvoiceItem item = new InvoiceItem();
        item.invoice = i;
        item.description = description;
        item.quantity = qty;
        item.unitRate = rate;
        item.amount = qty.multiply(rate).setScale(2, RoundingMode.HALF_UP);
        items.save(item);
    }

    public Invoice get(Long id) {
        return invoices.findById(id).orElseThrow();
    }

    public byte[] pdf(Long id) throws Exception {
        Invoice i = get(id);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document doc = new Document();
        PdfWriter.getInstance(doc, out);
        doc.open();
        doc.add(new Paragraph("INVOICE " + i.invoiceNumber, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18)));
        doc.add(new Paragraph("Date: " + i.invoiceDate + "    Due: " + i.dueDate));
        doc.add(new Paragraph("Contractor: " + i.timesheet.assignment.employee.name));
        doc.add(new Paragraph("Client: " + i.timesheet.assignment.project.client.name));
        doc.add(new Paragraph("Project: " + i.timesheet.assignment.project.name));
        doc.add(new Paragraph("Period: " + i.timesheet.periodStart + " to " + i.timesheet.periodEnd));
        doc.add(new Paragraph(" "));
        for (InvoiceItem item : items.findByInvoiceId(id))
            doc.add(new Paragraph(item.description + ": " + item.quantity + " x " + item.unitRate + " = " + item.amount));
        doc.add(new Paragraph("TOTAL (before tax): USD " + i.subtotal, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14)));
        doc.close();
        return out.toByteArray();
    }
}
