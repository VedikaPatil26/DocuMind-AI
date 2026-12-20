
package com.vedika.documind.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.vedika.documind.entity.DocumentRecord;
import com.vedika.documind.repository.DocumentRepository;

@Service
public class DocumentProcessingService {

    private final DocumentRepository repository;
    private final Path uploadRoot;

    public DocumentProcessingService(
            DocumentRepository repository,
            @Value("${app.upload-dir:uploads}") String uploadDir
    ) throws IOException {

        this.repository = repository;

        this.uploadRoot = Paths.get(uploadDir)
                .toAbsolutePath()
                .normalize();

        Files.createDirectories(uploadRoot);
    }

    public DocumentRecord process(MultipartFile file) throws IOException {

        if (file.isEmpty()) {
            throw new IllegalArgumentException(
                    "Please select a non-empty file."
            );
        }

        String original = Optional.ofNullable(file.getOriginalFilename())
                .orElse("document");

        String lower = original.toLowerCase(Locale.ROOT);

        if (!(lower.endsWith(".pdf") || lower.endsWith(".txt"))) {
            throw new IllegalArgumentException(
                    "This starter version supports PDF and TXT files. Image OCR can be added with Tesseract."
            );
        }

        if (file.getSize() > 10L * 1024 * 1024) {
            throw new IllegalArgumentException(
                    "File must be 10 MB or smaller."
            );
        }

        String safeName = UUID.randomUUID()
                + (lower.endsWith(".pdf") ? ".pdf" : ".txt");

        Path destination = uploadRoot.resolve(safeName).normalize();

        if (!destination.startsWith(uploadRoot)) {
            throw new IllegalArgumentException("Invalid file name.");
        }

        Files.copy(
                file.getInputStream(),
                destination,
                StandardCopyOption.REPLACE_EXISTING
        );

        String text;

        if (lower.endsWith(".pdf")) {

            try (var pdf = Loader.loadPDF(destination.toFile())) {
                text = new PDFTextStripper().getText(pdf);
            }

        } else {
            text = Files.readString(destination);
        }

        text = text == null ? "" : text.trim();

        if (text.isBlank()) {
            text = "No selectable text found. Scanned PDFs need OCR processing.";
        }

        DocumentRecord record = new DocumentRecord();

        record.setOriginalFilename(original);
        record.setStoredFilename(safeName);
        record.setContentType(file.getContentType());
        record.setFileSize(file.getSize());

        record.setExtractedText(
                text.substring(0, Math.min(text.length(), 11000))
        );

        record.setExtractedName(
                find(text,
                "(?im)\\bname\\s*[:\\-]\\s*([A-Za-z][A-Za-z .'-]{1,70})")
        );

        record.setExtractedEmail(
                find(text,
                "(?i)\\b[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,}\\b")
        );

        record.setExtractedPhone(
                find(text,
                "(?<!\\d)(?:\\+?91[- ]?)?[6-9]\\d{9}(?!\\d)")
        );

        record.setDocumentDate(
                find(text,
                "(?i)(?:date|issued on)\\s*[:\\-]?\\s*(\\d{1,2}[-/ ]\\w+[-/ ]\\d{2,4}|\\d{4}-\\d{2}-\\d{2})")
        );

        List<String> issues = new ArrayList<>();

        if (record.getExtractedName() == null) {
            issues.add("Name field was not detected.");
        }

        if (record.getExtractedEmail() == null) {
            issues.add("Email address was not detected.");
        }

        if (record.getExtractedPhone() == null) {
            issues.add("Phone number was not detected.");
        }

        if (text.length() < 40) {
            issues.add("Very little text was extracted; check document quality.");
        }

        record.setVerificationStatus(
                issues.isEmpty() ? "REVIEW_REQUIRED" : "NEEDS_REVIEW"
        );

        record.setVerificationNotes(
                issues.isEmpty()
                ? "Required sample fields were detected. Human review is still required."
                : String.join(" ", issues)
                + " This is a format/completeness check, not proof of authenticity."
        );

        return repository.save(record);
    }

    private String find(String input, String regex) {

        Matcher matcher = Pattern.compile(regex)
                .matcher(input == null ? "" : input);

        return matcher.find()
                ? matcher.groupCount() > 0
                    ? matcher.group(1).trim()
                    : matcher.group().trim()
                : null;
    }
}
