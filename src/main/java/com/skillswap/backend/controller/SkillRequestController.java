package com.skillswap.backend.controller;

import com.skillswap.backend.SkillRequest;
import com.skillswap.backend.repository.SkillRequestRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/requests")
@CrossOrigin(origins = "*")
public class SkillRequestController {

    private final SkillRequestRepository requestRepository;

    public SkillRequestController(SkillRequestRepository requestRepository) {
        this.requestRepository = requestRepository;
    }

    // Create Request
    @PostMapping
    public SkillRequest createRequest(@RequestBody SkillRequest request) {
        if (request.getStatus() == null || request.getStatus().isBlank()) {
            request.setStatus("PENDING");
        }
        return requestRepository.save(request);
    }

    // Get All Requests
    @GetMapping
    public List<SkillRequest> getAllRequests() {
        return requestRepository.findAll();
    }

    // Update Request Status
    @PutMapping("/{id}/status")
    public SkillRequest updateStatus(
            @PathVariable Long id,
            @RequestParam String status) {

        SkillRequest request = requestRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        request.setStatus(status.toUpperCase());

        return requestRepository.save(request);
    }

    // Delete Request
    @DeleteMapping("/{id}")
    public String deleteRequest(@PathVariable Long id) {
        SkillRequest request = requestRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        requestRepository.delete(request);

        return "Request deleted successfully!";
    }
}