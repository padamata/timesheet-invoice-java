package com.arka.timesheet.service;

import com.arka.timesheet.model.Timesheet;
import com.arka.timesheet.model.TimesheetEntry;
import com.arka.timesheet.repo.AssignmentRepository;
import com.arka.timesheet.repo.TimesheetEntryRepository;
import com.arka.timesheet.repo.TimesheetRepository;
import com.example.timesheet.model.*;
import com.example.timesheet.repo.*;
import net.sourceforge.tess4j.Tesseract;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.*;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.*;

@Service
public class TimesheetService {
    private final TimesheetRepository timesheets;
    private final AssignmentRepository assignments;
    private final TimesheetEntryRepository entries;
    @Value("${app.storage-dir}")
    private String storage;
    @Value("${app.tessdata-dir}")
    private String tessdata;

    public TimesheetService(TimesheetRepository t, AssignmentRepository a, TimesheetEntryRepository e) {
        timesheets = t;
        assignments = a;
        entries = e;
    }

    @Transactional
    public Timesheet create(Long assignmentId, LocalDate start, LocalDate end) {
        if (start.isAfter(end)) throw new IllegalArgumentException("Invalid period");
        Timesheet t = new Timesheet();
        t.assignment = assignments.findById(assignmentId).orElseThrow();
        t.periodStart = start;
        t.periodEnd = end;
        return timesheets.save(t);
    }

    public Timesheet get(Long id) {
        return timesheets.findById(id).orElseThrow();
    }

    public List<TimesheetEntry> entries(Long id) {
        return entries.findByTimesheetIdOrderByWorkDate(id);
    }

    @Transactional
    public TimesheetEntry addEntry(Long id, LocalDate date, BigDecimal regular, BigDecimal overtime) {
        Timesheet t = get(id);
        if (!t.status.equals("DRAFT") && !t.status.equals("REVIEWED"))
            throw new IllegalStateException("Timesheet is locked");
        if (date.isBefore(t.periodStart) || date.isAfter(t.periodEnd) || regular.signum() < 0 || overtime.signum() < 0)
            throw new IllegalArgumentException("Invalid entry");
        TimesheetEntry e = new TimesheetEntry();
        e.timesheet = t;
        e.workDate = date;
        e.regularHours = regular;
        e.overtimeHours = overtime;
        return entries.save(e);
    }

    @Transactional
    public Timesheet approve(Long id) {
        Timesheet t = get(id);
        if (!t.status.equals("REVIEWED")) throw new IllegalStateException("Review required before approval");
        if (entries(id).isEmpty()) throw new IllegalStateException("No entries");
        t.status = "APPROVED";
        return timesheets.save(t);
    }

    @Transactional
    public Timesheet review(Long id) {
        Timesheet t = get(id);
        if (!t.status.equals("DRAFT") && !t.status.equals("REVIEWED")) throw new IllegalStateException("Cannot review");
        t.status = "REVIEWED";
        return timesheets.save(t);
    }

    @Transactional
    public Timesheet upload(Long id, MultipartFile file) throws Exception {
        Timesheet t = get(id);
        if (!t.status.equals("DRAFT")) throw new IllegalStateException("Upload allowed in draft only");
        if (file.isEmpty() || file.getSize() > 10_000_000) throw new IllegalArgumentException("Invalid size");
        byte[] bytes = file.getBytes();
        String type = file.getContentType();
        if (!List.of("image/png", "image/jpeg").contains(type))
            throw new IllegalArgumentException("PNG or JPEG required");
        byte[] signature = Arrays.copyOf(bytes, Math.min(bytes.length, 8));
        boolean png = signature.length >= 8 && signature[0] == (byte) 0x89 && signature[1] == 0x50 && signature[2] == 0x4e && signature[3] == 0x47;
        boolean jpg = signature.length >= 3 && signature[0] == (byte) 0xff && signature[1] == (byte) 0xd8 && signature[2] == (byte) 0xff;
        if (!(png || jpg)) throw new IllegalArgumentException("Invalid image");
        Path dir = Paths.get(storage).toAbsolutePath().normalize();
        Files.createDirectories(dir);
        Path path = dir.resolve(UUID.randomUUID() + (png ? ".png" : ".jpg"));
        Files.write(path, bytes, StandardOpenOption.CREATE_NEW);
        t.screenshotPath = path.toString();
        try {
            Tesseract ocr = new Tesseract();
            ocr.setDatapath(tessdata);
            ocr.setLanguage("eng");
            t.rawOcrText = ocr.doOCR(path.toFile());
        } catch (Exception ex) {
            t.rawOcrText = "OCR failed: " + ex.getClass().getSimpleName();
        }
        return timesheets.save(t);
    }
}
