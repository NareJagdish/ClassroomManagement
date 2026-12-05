package com.classroom.management.dto;

public record ResourceAvailabilityResponse(
        String resourceType,
        Long resourceId,
        String name,
        String buildingName,
        boolean available) {
}
