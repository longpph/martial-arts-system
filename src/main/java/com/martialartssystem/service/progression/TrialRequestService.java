package com.martialartssystem.service.progression;

import com.martialartssystem.dto.progression.TrialRequestDto;
import com.martialartssystem.dto.progression.TrialRequestForm;
import com.martialartssystem.dto.progression.TrialRequestPrefillDto;
import com.martialartssystem.enums.TrialRequestStatus;

import java.util.List;

public interface TrialRequestService {

    TrialRequestPrefillDto getPrefillForUser(Long userId);

    Long submitPublicRequest(TrialRequestForm form);

    Long submitPublicRequest(TrialRequestForm form, Long authenticatedUserId);

    List<TrialRequestDto> findAll(TrialRequestStatus status);

    void markContacted(Long requestId, Long staffUserId, String note);

    void scheduleSession(Long requestId, Long classSessionId, Long staffUserId, String note);

    String convertToStudent(Long requestId, Long staffUserId);

    void cancel(Long requestId, Long staffUserId, String note);
}
