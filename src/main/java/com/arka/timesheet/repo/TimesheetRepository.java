package com.arka.timesheet.repo;
import com.arka.timesheet.model.Timesheet;
import org.springframework.data.jpa.repository.JpaRepository;
public interface TimesheetRepository extends JpaRepository<Timesheet,Long> {  }
