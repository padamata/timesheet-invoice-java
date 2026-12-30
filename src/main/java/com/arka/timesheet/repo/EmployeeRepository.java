package com.arka.timesheet.repo;
import com.arka.timesheet.model.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
public interface EmployeeRepository extends JpaRepository<Employee,Long> {  }
