package com.duplicate.controller;

import com.duplicate.model.UploadedFile;
import com.duplicate.service.DuplicateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletResponse;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Controller
@SessionAttributes("uploadedFiles")  // Keep uploaded files in session
public class DuplicateController {

    @Autowired
    private DuplicateService duplicateService;

    // Home page
    @GetMapping("/")
    public String index(Model model) {
        if (!model.containsAttribute("uploadedFiles")) {
            model.addAttribute("uploadedFiles", new ArrayList<UploadedFile>());
        }
        return "index";
    }

    // Upload new files
    @PostMapping("/upload")
    public String uploadFiles(@RequestParam("files") MultipartFile[] files, Model model) {
        List<UploadedFile> uploadedFiles = (List<UploadedFile>) model.getAttribute("uploadedFiles");
        if (uploadedFiles == null) uploadedFiles = new ArrayList<>();

        try {
            for (MultipartFile multipartFile : files) {
                uploadedFiles.add(new UploadedFile(multipartFile.getOriginalFilename(), multipartFile.getBytes()));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        model.addAttribute("uploadedFiles", uploadedFiles);

        // Do not calculate duplicates here; wait for Check Duplicates
        return "index";
    }

    // Check duplicates from all uploaded files
    @PostMapping("/check")
    public String checkDuplicates(Model model) {
        List<UploadedFile> uploadedFiles = (List<UploadedFile>) model.getAttribute("uploadedFiles");
        if (uploadedFiles == null) uploadedFiles = new ArrayList<>();

        Map<String, List<String>> duplicates = duplicateService.findDuplicates(uploadedFiles);
        model.addAttribute("duplicates", duplicates);

        return "index";
    }

    // Export duplicate groups as CSV
    @GetMapping("/export")
    public void exportCSV(Model model, HttpServletResponse response) {
        try {
            List<UploadedFile> uploadedFiles = (List<UploadedFile>) model.getAttribute("uploadedFiles");
            if (uploadedFiles == null) uploadedFiles = new ArrayList<>();

            Map<String, List<String>> duplicates = duplicateService.findDuplicates(uploadedFiles);

            response.setContentType("text/csv");
            response.setHeader("Content-Disposition", "attachment; filename=\"duplicates.csv\"");

            PrintWriter writer = response.getWriter();
            writer.println("Duplicate Group,File Names");

            int groupNo = 1;
            for (Map.Entry<String, List<String>> entry : duplicates.entrySet()) {
                writer.print("Group " + groupNo + ",");
                writer.println(String.join(" | ", entry.getValue()));
                groupNo++;
            }
            writer.flush();
            writer.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Reset uploaded files and duplicates
    @PostMapping("/reset")
    public String resetFiles(Model model) {
        model.addAttribute("uploadedFiles", new ArrayList<UploadedFile>());
        model.addAttribute("duplicates", null);
        return "index";
    }
}
