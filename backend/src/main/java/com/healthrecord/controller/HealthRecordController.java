package com.healthrecord.controller;

import com.healthrecord.dto.HealthRecordDTO;
import com.healthrecord.service.HealthRecordService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/records")
@CrossOrigin(origins = "*")
public class HealthRecordController {

    @Autowired
    private HealthRecordService healthRecordService;

    @PostMapping("/upload")
    public ResponseEntity<HealthRecordDTO> uploadFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "description", required = false) String description,
            HttpServletRequest request) {
        
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        HealthRecordDTO record = healthRecordService.uploadHealthRecord(file, description, request);
        return ResponseEntity.ok(record);
    }

    @GetMapping
    public ResponseEntity<List<HealthRecordDTO>> getAllRecords() {
        List<HealthRecordDTO> records = healthRecordService.getUserHealthRecords();
        return ResponseEntity.ok(records);
    }

    @GetMapping("/{id}")
    public ResponseEntity<HealthRecordDTO> getRecord(@PathVariable Long id) {
        HealthRecordDTO record = healthRecordService.getHealthRecord(id);
        return ResponseEntity.ok(record);
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<byte[]> downloadRecord(@PathVariable Long id, HttpServletRequest request) {
        byte[] fileData = healthRecordService.downloadHealthRecord(id, request);
        
        HealthRecordDTO record = healthRecordService.getHealthRecord(id);
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers.setContentDispositionFormData("attachment", record.getFileName());
        headers.setContentLength(fileData.length);

        return new ResponseEntity<>(fileData, headers, HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteRecord(@PathVariable Long id, HttpServletRequest request) {
        try {
            healthRecordService.deleteHealthRecord(id, request);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Delete failed: " + e.getMessage());
        }
    }
}

