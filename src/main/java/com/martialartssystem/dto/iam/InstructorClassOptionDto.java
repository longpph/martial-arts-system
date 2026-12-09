package com.martialartssystem.dto.iam;

public record InstructorClassOptionDto(
        Long classId,
        String classCode,
        String className,
        String martialArtName
) {
}
