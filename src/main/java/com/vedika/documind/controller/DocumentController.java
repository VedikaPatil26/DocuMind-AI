package com.vedika.documind.controller;

import com.vedika.documind.entity.DocumentRecord;
import com.vedika.documind.repository.DocumentRepository;
import com.vedika.documind.service.DocumentProcessingService;
import org.springframework.http.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
public class DocumentController {
    private final DocumentRepository repository;
    private final DocumentProcessingService processingService;

    public DocumentController(DocumentRepository repository, DocumentProcessingService processingService) {
        this.repository = repository;
        this.processingService = processingService;
    }

    @GetMapping("/")
    public String dashboard(Model model) {
        model.addAttribute("documents", repository.findAllByOrderByUploadedAtDesc());
        model.addAttribute("total", repository.count());
        model.addAttribute("needsReview", repository.countByVerificationStatus("NEEDS_REVIEW"));
        model.addAttribute("reviewRequired", repository.countByVerificationStatus("REVIEW_REQUIRED"));
        return "index";
    }

    @PostMapping("/documents/upload")
    public String upload(@RequestParam("file") MultipartFile file, RedirectAttributes redirect) {
        try {
            DocumentRecord saved = processingService.process(file);
            redirect.addFlashAttribute("success", "Document processed successfully. Review the extracted information below.");
            return "redirect:/documents/" + saved.getId();
        } catch (Exception e) {
            redirect.addFlashAttribute("error", e.getMessage() == null ? "Could not process this file." : e.getMessage());
            return "redirect:/";
        }
    }

    @GetMapping("/documents/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Optional<DocumentRecord> item = repository.findById(id);
        if (item.isEmpty()) return "redirect:/";
        model.addAttribute("document", item.get());
        return "detail";
    }

    @PostMapping("/documents/{id}/review")
    public String markReviewed(@PathVariable Long id, RedirectAttributes redirect) {
        repository.findById(id).ifPresent(doc -> {
            doc.setVerificationStatus("MANUALLY_REVIEWED");
            doc.setVerificationNotes("Marked as manually reviewed by the administrator. This does not certify authenticity.");
            repository.save(doc);
        });
        redirect.addFlashAttribute("success", "Review status updated.");
        return "redirect:/documents/" + id;
    }

    @PostMapping("/documents/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirect) {
        repository.findById(id).ifPresent(doc -> {
            try {
                java.nio.file.Files.deleteIfExists(java.nio.file.Paths.get("uploads").resolve(doc.getStoredFilename()));
            } catch (Exception ignored) { }
            repository.delete(doc);
        });
        redirect.addFlashAttribute("success", "Document record deleted.");
        return "redirect:/";
    }
}
