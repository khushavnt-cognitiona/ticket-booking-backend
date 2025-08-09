package com.yourshop.controllers;

import com.yourshop.api.ApiResponse;
import com.yourshop.dto.vendor.VendorApplyRequest;
import com.yourshop.dto.vendor.VendorResponse;
import com.yourshop.services.VendorService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/vendors")
public class VendorController {

    private final VendorService vendorService;

    public VendorController(VendorService vendorService) {
        this.vendorService = vendorService;
    }

    @PostMapping("/apply")
    public ApiResponse<VendorResponse> apply(@Valid @RequestBody VendorApplyRequest request) {
        return ApiResponse.ok(vendorService.apply(request));
    }

    @PostMapping("/{id}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<VendorResponse> approve(@PathVariable Long id) {
        return ApiResponse.ok(vendorService.approve(id));
    }
}