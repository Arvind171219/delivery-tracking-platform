package com.logistics.delivery.mapper;

import com.logistics.delivery.dto.response.DriverResponse;
import com.logistics.delivery.entity.Driver;
import org.mapstruct.*;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface DriverMapper {

    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "username", source = "user.username")
    @Mapping(target = "fullName", source = "user.fullName")
    @Mapping(target = "email", source = "user.email")
    @Mapping(target = "phone", source = "user.phone")
    @Mapping(target = "successRate", expression = "java(driver.getSuccessRate())")
    DriverResponse toResponse(Driver driver);
}
