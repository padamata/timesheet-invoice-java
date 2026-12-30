package com.arka.timesheet.repo;
import com.arka.timesheet.model.TimesheetEntry;
import org.springframework.data.jpa.repository.JpaRepository;
public interface TimesheetEntryRepository extends JpaRepository<TimesheetEntry,Long> { java.util.List<TimesheetEntry> findByTimesheetIdOrderByWorkDate(Long timesheetId); }
