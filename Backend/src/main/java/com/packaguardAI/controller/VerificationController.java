package com.packaguardAI.controller;



import java.util.List;

import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.packaguardAI.ai.AIService;
import com.packaguardAI.dto.VerificationRequest;
import com.packaguardAI.dto.VerificationResponse;
import com.packaguardAI.service.VerificationService;
import com.packaguardAI.storage.ImageStorageService;

import jakarta.validation.constraints.NotNull;

@RestController
@RequestMapping("/api/v1")
public class VerificationController {

    private final VerificationService verificationService;
    private final ImageStorageService imageStorageService;
    private final AIService aiService;
    public VerificationController(
            VerificationService verificationService,
            ImageStorageService imageStorageService,
            AIService aiService) {

        this.verificationService = verificationService;
        this.imageStorageService = imageStorageService;
        this.aiService = aiService;
    }

    

    @GetMapping("/items/{itemId}/verifications")
    @PreAuthorize("hasAnyRole('ADMIN', 'SELLER')")
    public ResponseEntity<List<VerificationResponse>>
    getVerificationsByItemId(@PathVariable String itemId) {

        return ResponseEntity.ok(
                verificationService.getVerificationsByItemId(itemId)
        );
    }


    @PostMapping(
            value = "/verifications/{id}/capture",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    @PreAuthorize("hasAnyRole('ADMIN', 'SELLER')")
    public ResponseEntity<VerificationResponse> captureProduct(

            @PathVariable String id,

            @RequestPart("image") @NotNull MultipartFile image,

            @AuthenticationPrincipal UserDetails userDetails) {

        // Step 1: Save image in local storage
        String storageKey =
                imageStorageService.storeVerificationImage(image);

        // Step 2: Register storage reference against verification
        VerificationRequest request =
                new VerificationRequest(storageKey);

        VerificationResponse response =
                verificationService.captureProduct(
                        id,
                        request,
                        userDetails.getUsername()
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }


    @GetMapping("/verifications/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SELLER')")
    public ResponseEntity<VerificationResponse> getVerificationById(
            @PathVariable String id) {

        return ResponseEntity.ok(
                verificationService.getVerificationById(id)
        );
    }


    @GetMapping("/verifications/{id}/image")
    @PreAuthorize("hasAnyRole('ADMIN', 'SELLER')")
    public ResponseEntity<Resource> getCapturedImage(
            @PathVariable String id) {

        String storageKey =
                verificationService.getCapturedImageKey(id);

        Resource image =
                imageStorageService.loadImage(storageKey);

        MediaType mediaType =
                imageStorageService.getMediaType(storageKey);

        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.inline()
                                .filename(image.getFilename())
                                .build()
                                .toString()
                )
                .body(image);
    }
    @PostMapping("/verifications/{id}/analyze")
    @PreAuthorize("hasAnyRole('ADMIN', 'SELLER')")
    public ResponseEntity<VerificationResponse> analyzeProduct(

            @PathVariable String id,

            @AuthenticationPrincipal UserDetails userDetails) {

        VerificationResponse response =
                aiService.analyzeProduct(
                        id,
                        userDetails.getUsername()
                );

        return ResponseEntity.ok(response);
    }
}