package com.arka.timesheet.repo;
import com.arka.timesheet.model.Client;
import org.springframework.data.jpa.repository.JpaRepository;
public interface ClientRepository extends JpaRepository<Client,Long> {  }
