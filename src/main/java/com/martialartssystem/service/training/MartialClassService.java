package com.martialartssystem.service.training;

import com.martialartssystem.dto.training.AdminClassDetailDto;
import com.martialartssystem.dto.training.AdminClassSummaryDto;
import com.martialartssystem.dto.training.ClassScheduleForm;
import com.martialartssystem.dto.training.ClassSessionDto;
import com.martialartssystem.dto.training.GenerateSessionsForm;
import com.martialartssystem.dto.training.InstructorOptionDto;
import com.martialartssystem.dto.training.MartialClassForm;
import com.martialartssystem.dto.training.PublicClassCardDto;
import com.martialartssystem.dto.training.PublicClassDetailDto;
import com.martialartssystem.dto.training.PublicClassTimetableDto;
import com.martialartssystem.dto.training.SessionGenerationResultDto;
import com.martialartssystem.dto.training.SubstituteInstructorForm;
import com.martialartssystem.enums.MartialClassStatus;
import com.martialartssystem.enums.SkillLevel;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Map;

public interface MartialClassService {

    // Admin Class Management
    List<AdminClassSummaryDto> findAllForAdmin(Long martialArtId, MartialClassStatus status);

    AdminClassDetailDto getAdminDetail(Long classId);

    MartialClassForm buildEditForm(Long classId);

    Long createClass(MartialClassForm form);

    void updateClass(Long classId, MartialClassForm form);

    void changeStatus(Long classId, MartialClassStatus targetStatus);

    // Weekly Schedules & Session Generation
    void addSchedule(Long classId, ClassScheduleForm form);

    void deleteSchedule(Long classId, Long scheduleId);

    SessionGenerationResultDto generateSessions(Long classId, GenerateSessionsForm form);

    void cancelSession(Long classId, Long sessionId, String reason);

    // Staff / Operations
    List<ClassSessionDto> findSessionsFromDate(LocalDate fromDate, Long martialArtId);

    void assignSubstituteInstructor(Long sessionId, SubstituteInstructorForm form);

    List<InstructorOptionDto> findActiveInstructorsForGroup();

    List<InstructorOptionDto> findEligibleGroupInstructorsByMartialArt(Long martialArtId);

    Map<Long, List<InstructorOptionDto>> findEligibleGroupInstructorsMap(Collection<Long> martialArtIds);

    Map<Long, List<ClassSessionDto>> findUpcomingTrialSessionsByMartialArt(LocalDateTime now);

    // Public Web
    List<PublicClassCardDto> findPublicClasses(Long martialArtId, SkillLevel skillLevel);

    PublicClassTimetableDto getPublicClassTimetable(Long martialArtId, SkillLevel skillLevel);

    PublicClassDetailDto getPublicClassDetail(Long classId);

    List<PublicClassCardDto> findOpenClassesByMartialArt(Long martialArtId);
}
