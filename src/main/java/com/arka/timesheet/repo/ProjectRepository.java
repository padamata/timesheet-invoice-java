package com.arka.timesheet.repo;
import com.arka.timesheet.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
public interface ProjectRepository extends JpaRepository<Project,Long> {  }
