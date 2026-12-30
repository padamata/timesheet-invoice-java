package com.arka.timesheet.repo;
import com.arka.timesheet.model.InvoiceItem;
import org.springframework.data.jpa.repository.JpaRepository;
public interface InvoiceItemRepository extends JpaRepository<InvoiceItem,Long> { java.util.List<InvoiceItem> findByInvoiceId(Long invoiceId); }
