package com.logistics.delivery.mapper;

import com.logistics.delivery.dto.request.CreateDeliveryRequest;
import com.logistics.delivery.dto.response.DeliveryResponse;
import com.logistics.delivery.entity.Delivery;
import org.mapstruct.*;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface DeliveryMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "trackingNumber", ignore = true)
    @Mapping(target = "customer", ignore = true)
    @Mapping(target = "driver", ignore = true)
    @Mapping(target = "status", constant = "PENDING")
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Delivery toEntity(CreateDeliveryRequest request);

    @Mapping(target = "customerId", source = "customer.id")
    @Mapping(target = "customerName", source = "customer.fullName")
    @Mapping(target = "driverId", source = "driver.id")
    @Mapping(target = "driverName", source = "driver.user.fullName")
    @Mapping(target = "vehicleNumber", source = "driver.vehicleNumber")
    DeliveryResponse toResponse(Delivery delivery);
}
