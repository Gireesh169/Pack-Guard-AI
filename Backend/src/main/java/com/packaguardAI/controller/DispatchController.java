package com.packaguardAI.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.packaguardAI.dto.DispatchResponse;
import com.packaguardAI.service.DispatchService;

@RestController
@RequestMapping("/api/v1/orders")
public class DispatchController {

    private final DispatchService dispatchService;

    public DispatchController(DispatchService dispatchService) {

        this.dispatchService = dispatchService;
    }

    // Check dispatch readiness
    @GetMapping("/{id}/approval-status")
    @PreAuthorize("hasAnyRole('ADMIN', 'SELLER')")
    public ResponseEntity<DispatchResponse> getApprovalStatus(
            @PathVariable String id) {

        return ResponseEntity.ok(
                dispatchService.getApprovalStatus(id)
        );
    }

    // Approve order for dispatch
    @PostMapping("/{id}/approve")
    @PreAuthorize("hasAnyRole('ADMIN', 'SELLER')")
    public ResponseEntity<DispatchResponse> approveOrder(

            @PathVariable String id,

            @AuthenticationPrincipal UserDetails userDetails) {

        DispatchResponse response =
                dispatchService.approveOrder(
                        id,
                        userDetails.getUsername()
                );

        if (response.approved()) {

            return ResponseEntity.ok(response);
        }

        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(response);
    }
}
