
package com.neerumarga.neerumarga_api.controller;

import com.neerumarga.neerumarga_api.dto.CreateFieldRequest;
import com.neerumarga.neerumarga_api.dto.FieldResponse;
import com.neerumarga.neerumarga_api.service.FieldService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/fields")
public class FieldController {

    private final FieldService fieldService;

    public FieldController(FieldService fieldService) {
        this.fieldService = fieldService;
    }

    // Register a new field
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FieldResponse createField(
            @Valid @RequestBody CreateFieldRequest request) {

        return fieldService.createField(request);
    }

    // Get all fields belonging to logged-in farmer
    @GetMapping
    public List<FieldResponse> getMyFields() {

        return fieldService.getMyFields();
    }

    // Find a field using its field number
    @GetMapping("/{fieldNo}")
    public FieldResponse getFieldByNumber(
            @PathVariable String fieldNo) {

        return fieldService.getFieldByNumber(fieldNo);
    }

    // ADMIN: Get all registered fields
    @GetMapping("/admin/all")
    @PreAuthorize("hasRole('ADMIN')")
    public List<FieldResponse> getAllFieldsForAdmin() {

        return fieldService.getAllFieldsForAdmin();
    }

    // FARMER: Delete own field
    @DeleteMapping("/{fieldId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('FARMER')")
    public void deleteMyField(
            @PathVariable Long fieldId) {

        fieldService.deleteMyField(fieldId);
    }
}
