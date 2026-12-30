# Timesheet Screenshot to Invoice (Spring Boot)

Java 17, Spring Boot 3.4.2, PostgreSQL, Flyway, Tess4J, OpenPDF.

## Start
1. Install Java 17+, Maven, Docker and Tesseract OCR with English language data.
2. `docker compose up -d`
3. Set `TESSDATA_DIR` to the directory containing `eng.traineddata` (default `/usr/share/tesseract-ocr/5/tessdata`).
4. `mvn spring-boot:run`
5. Use REST endpoints on `http://localhost:8080`.

## Quick API example
```bash
curl -X POST localhost:8080/api/employees -H 'Content-Type: application/json' -d '{"name":"Jane Doe","email":"jane@example.com"}'
curl -X POST localhost:8080/api/clients -H 'Content-Type: application/json' -d '{"name":"ABC Corp","billingAddress":"123 Main St"}'
curl -X POST localhost:8080/api/projects -H 'Content-Type: application/json' -d '{"clientId":1,"name":"Migration"}'
curl -X POST localhost:8080/api/assignments -H 'Content-Type: application/json' -d '{"employeeId":1,"projectId":1,"hourlyRate":50,"overtimeMultiplier":1.5}'
curl -X POST localhost:8080/api/timesheets -H 'Content-Type: application/json' -d '{"assignmentId":1,"periodStart":"2026-12-01","periodEnd":"2026-12-15"}'
curl -F 'file=@timesheet.png' localhost:8080/api/timesheets/1/upload
curl -X POST localhost:8080/api/timesheets/1/entries -H 'Content-Type: application/json' -d '{"workDate":"2026-12-01","regularHours":8,"overtimeHours":2}'
curl -X POST localhost:8080/api/timesheets/1/review
curl -X POST localhost:8080/api/timesheets/1/approve
curl -X POST localhost:8080/api/invoices/generate/1
curl -o invoice.pdf localhost:8080/api/invoices/1/download
```

## Scope and limitations
This is a runnable REST API starter, not a production-ready invoicing system. OCR extracts raw text only; users manually enter/verify daily hours. No authentication, role-based approvals, taxes, rate history, email, or frontend UI. Do not deploy publicly without security and audit controls. Invoice subtotal excludes taxes. One invoice per timesheet. PDF is generated on demand. Uploaded screenshots are stored locally.
