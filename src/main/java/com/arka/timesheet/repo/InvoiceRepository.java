package com.arka.timesheet.repo;
import com.arka.timesheet.model.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;
public interface InvoiceRepository extends JpaRepository<Invoice,Long> { java.util.Optional<Invoice> findByTimesheetId(Long timesheetId); }
