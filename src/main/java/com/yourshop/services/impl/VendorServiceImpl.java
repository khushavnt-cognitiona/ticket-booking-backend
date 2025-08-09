package com.yourshop.services.impl;

import com.yourshop.dto.vendor.VendorApplyRequest;
import com.yourshop.dto.vendor.VendorResponse;
import com.yourshop.entities.User;
import com.yourshop.entities.Vendor;
import com.yourshop.exceptions.ResourceNotFoundException;
import com.yourshop.mappers.VendorMapper;
import com.yourshop.repositories.UserRepository;
import com.yourshop.repositories.VendorRepository;
import com.yourshop.services.VendorService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class VendorServiceImpl implements VendorService {

    private final VendorRepository vendorRepository;
    private final UserRepository userRepository;
    private final VendorMapper vendorMapper;

    public VendorServiceImpl(VendorRepository vendorRepository, UserRepository userRepository, VendorMapper vendorMapper) {
        this.vendorRepository = vendorRepository;
        this.userRepository = userRepository;
        this.vendorMapper = vendorMapper;
    }

    @Override
    @Transactional
    public VendorResponse apply(VendorApplyRequest request) {
        Vendor vendor = vendorMapper.toEntity(request);
        if (request.getUserId() != null) {
            User user = userRepository.findById(request.getUserId()).orElseThrow(() -> new ResourceNotFoundException("User not found"));
            vendor.setUser(user);
        }
        return vendorMapper.toResponse(vendorRepository.save(vendor));
    }

    @Override
    @Transactional
    public VendorResponse approve(Long vendorId) {
        Vendor vendor = vendorRepository.findById(vendorId).orElseThrow(() -> new ResourceNotFoundException("Vendor not found"));
        vendor.setApproved(true);
        return vendorMapper.toResponse(vendorRepository.save(vendor));
    }
}