
package com.neerumarga.neerumarga_api.controller;

import com.neerumarga.neerumarga_api.dto.CreateFaultRequest;
import com.neerumarga.neerumarga_api.dto.FaultResponse;
import com.neerumarga.neerumarga_api.service.FaultService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/faults")
public class FaultController {

    private final FaultService faultService;

    public FaultController(FaultService faultService) {
        this.faultService = faultService;
    }

    // Farmer: Report a new fault
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FaultResponse reportFault(
            @Valid @RequestBody CreateFaultRequest request) {

        return faultService.reportFault(request);
    }

    // Farmer: Get own fault history
    @GetMapping
    public List<FaultResponse> getMyFaults() {
        return faultService.getMyFaults();
    }

    // Admin: Get all farmers' faults
    @GetMapping("/admin/all")
    @PreAuthorize("hasRole('ADMIN')")
    public List<FaultResponse> getAllFaults() {
        return faultService.getAllFaults();
    }

    // Farmer: Resolve own fault
    @PutMapping("/{faultId}/resolve")
    public FaultResponse resolveFault(
            @PathVariable Long faultId) {

        return faultService.resolveFault(faultId);
    }

    // Admin: Resolve any farmer's fault
    @PutMapping("/admin/{faultId}/resolve")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<FaultResponse> resolveFaultByAdmin(
            @PathVariable Long faultId) {

        return ResponseEntity.ok(
                faultService.resolveFaultByAdmin(faultId));
    }
}
