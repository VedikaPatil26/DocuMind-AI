# DocuMind AI — Document Intelligence & Verification

A Java + Spring Boot + MySQL student project. It uploads PDF/TXT files, extracts selectable text, detects a few common fields, and runs basic completeness checks.

## Current scope
- Upload PDF and TXT files (maximum 10 MB).
- Extract text from PDFs with Apache PDFBox and read TXT files.
- Detect a name (when written as `Name:`), email, Indian mobile number and a date.
- Save document metadata and review results in MySQL.
- Dashboard, document detail page, manual review status and delete action.

**Important limitation:** this starter does not prove whether a document is genuine. It does not currently OCR scanned/image-only PDFs or image files, and it does not call a generative AI service. It is a working document text extraction + rule-based review prototype. Add Tesseract OCR and a securely configured AI API as future extensions. Do not upload real identity documents or sensitive personal data during demos.

## Requirements
- JDK 17 or newer
- MySQL Server 8.x
- Maven 3.9+ (or use the included Maven Wrapper if added)
- VS Code with Extension Pack for Java, or IntelliJ IDEA

## Setup on Windows
1. Install JDK 17+ and MySQL Server.
2. Create a database (optional because `createDatabaseIfNotExist=true`):
   ```sql
   CREATE DATABASE documind_db;
   ```
3. Open `src/main/resources/application.properties` and set `spring.datasource.username` and `spring.datasource.password` to your local MySQL credentials.
4. Open PowerShell in this project folder.
5. Check Java and Maven:
   ```powershell
   java -version
   mvn -version
   ```
6. Run:
   ```powershell
   mvn spring-boot:run
   ```
7. Open `http://localhost:8080` in your browser.
8. Upload `sample-document.txt` to test. You can also upload a text-based PDF.

## Build a runnable JAR
```powershell
mvn clean package
java -jar target/documind-ai-1.0.0.jar
```

## Troubleshooting
- `JAVA_HOME is not defined correctly`: set `JAVA_HOME` to your JDK folder (for example `C:\Program Files\Java\jdk-17`) and add `%JAVA_HOME%\bin` to PATH. Use the actual folder installed on your PC.
- `Access denied for user 'root'`: correct the MySQL username/password in `application.properties`.
- `Communications link failure`: start the MySQL80 service and confirm MySQL is listening on port 3306.
- Port 8080 already in use: stop the other application or change `server.port` in `application.properties`.
- PDF preview is empty: the PDF may be scanned/image-only. This version extracts selectable PDF text only.

## Suggested next improvements
- Add Tesseract OCR for image-only PDF and image uploads.
- Add Spring Security with role-based access and password hashing.
- Add an AI provider integration through environment variables (never commit API keys).
- Add file download authorization, audit logging, unit tests and deployment.
