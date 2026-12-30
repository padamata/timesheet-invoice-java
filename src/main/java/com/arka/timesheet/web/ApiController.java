package com.arka.timesheet.web;

import com.arka.timesheet.model.*;
import com.arka.timesheet.repo.AssignmentRepository;
import com.arka.timesheet.repo.ClientRepository;
import com.arka.timesheet.repo.EmployeeRepository;
import com.arka.timesheet.repo.ProjectRepository;
import com.arka.timesheet.service.InvoiceService;
import com.arka.timesheet.service.TimesheetService;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@RestController
@RequestMapping("/api")
public class ApiController {
    private final EmployeeRepository employees;
    private final ClientRepository clients;
    private final ProjectRepository projects;
    private final AssignmentRepository assignments;
    private final TimesheetService timesheets;
    private final InvoiceService invoices;

    public ApiController(EmployeeRepository e, ClientRepository c, ProjectRepository p, AssignmentRepository a, TimesheetService t, InvoiceService i) {
        employees = e;
        clients = c;
        projects = p;
        assignments = a;
        timesheets = t;
        invoices = i;
    }

    public record EmployeeInput(String name, String email) {
    }

    public record ClientInput(String name, String billingAddress) {
    }

    public record ProjectInput(Long clientId, String name) {
    }

    public record AssignmentInput(Long employeeId, Long projectId, BigDecimal hourlyRate,
                                  BigDecimal overtimeMultiplier) {
    }

    public record PeriodInput(Long assignmentId, LocalDate periodStart, LocalDate periodEnd) {
    }

    public record EntryInput(LocalDate workDate, BigDecimal regularHours, BigDecimal overtimeHours) {
    }

    @PostMapping("/employees")
    public Employee employee(@RequestBody EmployeeInput x) {
        Employee e = new Employee();
        e.name = x.name();
        e.email = x.email();
        return employees.save(e);
    }

    @PostMapping("/clients")
    public Client client(@RequestBody ClientInput x) {
        Client c = new Client();
        c.name = x.name();
        c.billingAddress = x.billingAddress();
        return clients.save(c);
    }

    @PostMapping("/projects")
    public Project project(@RequestBody ProjectInput x) {
        Project p = new Project();
        p.client = clients.findById(x.clientId()).orElseThrow();
        p.name = x.name();
        return projects.save(p);
    }

    @PostMapping("/assignments")
    public Assignment assignment(@RequestBody AssignmentInput x) {
        Assignment a = new Assignment();
        a.employee = employees.findById(x.employeeId()).orElseThrow();
        a.project = projects.findById(x.projectId()).orElseThrow();
        a.hourlyRate = x.hourlyRate();
        a.overtimeMultiplier = x.overtimeMultiplier() == null ? new BigDecimal("1.5") : x.overtimeMultiplier();
        return assignments.save(a);
    }

    @PostMapping("/timesheets")
    public Timesheet create(@RequestBody PeriodInput x) {
        return timesheets.create(x.assignmentId(), x.periodStart(), x.periodEnd());
    }

    @GetMapping("/timesheets/{id}")
    public Timesheet get(@PathVariable Long id) {
        return timesheets.get(id);
    }

    @GetMapping("/timesheets/{id}/entries")
    public List<TimesheetEntry> entries(@PathVariable Long id) {
        return timesheets.entries(id);
    }

    @PostMapping("/timesheets/{id}/entries")
    public TimesheetEntry entry(@PathVariable Long id, @RequestBody EntryInput x) {
        return timesheets.addEntry(id, x.workDate(), x.regularHours(), x.overtimeHours());
    }

    @PostMapping(value = "/timesheets/{id}/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Timesheet upload(@PathVariable Long id, @RequestParam("file") MultipartFile file) throws Exception {
        return timesheets.upload(id, file);
    }

    @PostMapping("/timesheets/{id}/review")
    public Timesheet review(@PathVariable Long id) {
        return timesheets.review(id);
    }

    @PostMapping("/timesheets/{id}/approve")
    public Timesheet approve(@PathVariable Long id) {
        return timesheets.approve(id);
    }

    @PostMapping("/invoices/generate/{timesheetId}")
    public Invoice invoice(@PathVariable Long timesheetId) {
        return invoices.generate(timesheetId);
    }

    @GetMapping(value = "/invoices/{id}/download", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> pdf(@PathVariable Long id) throws Exception {
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=invoice-" + id + ".pdf").body(invoices.pdf(id));
    }

    @ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class, NoSuchElementException.class})
    public ResponseEntity<Map<String, String>> error(Exception ex) {
        return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage() == null ? "Invalid request" : ex.getMessage()));
    }
}
