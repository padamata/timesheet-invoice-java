package com.arka.timesheet.repo;
import com.arka.timesheet.model.Assignment;
import org.springframework.data.jpa.repository.JpaRepository;
public interface AssignmentRepository extends JpaRepository<Assignment,Long> {  }
