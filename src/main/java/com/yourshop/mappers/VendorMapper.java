package com.yourshop.mappers;

import com.yourshop.dto.vendor.VendorApplyRequest;
import com.yourshop.dto.vendor.VendorResponse;
import com.yourshop.entities.User;
import com.yourshop.entities.Vendor;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface VendorMapper {

    @Mapping(source = "user.id", target = "userId")
    VendorResponse toResponse(Vendor vendor);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", expression = "java(toUser(request.getUserId()))")
    @Mapping(target = "approved", constant = "false")
    Vendor toEntity(VendorApplyRequest request);

    default User toUser(Long id) {
        if (id == null) return null;
        User u = new User();
        u.setId(id);
        return u;
    }
}