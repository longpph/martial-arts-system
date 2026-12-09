package com.martialartssystem.service.iam;

import com.martialartssystem.dto.iam.InstructorClassOptionDto;
import com.martialartssystem.dto.iam.InstructorStudentDetailDto;
import com.martialartssystem.dto.iam.InstructorStudentHealthForm;
import com.martialartssystem.dto.iam.InstructorStudentSummaryDto;

import java.util.List;

public interface InstructorStudentService {

    List<InstructorClassOptionDto> findInstructorClasses(Long instructorUserId);

    List<InstructorStudentSummaryDto> findManagedStudents(Long instructorUserId, Long classId, String keyword);

    InstructorStudentDetailDto getStudentDetailForInstructor(Long instructorUserId, Long studentProfileId);

    InstructorStudentHealthForm buildHealthForm(Long instructorUserId, Long studentProfileId);

    void updateStudentHealthMetrics(Long instructorUserId, Long studentProfileId, InstructorStudentHealthForm form);
}
