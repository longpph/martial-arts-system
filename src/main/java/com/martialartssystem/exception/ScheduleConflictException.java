package com.martialartssystem.exception;

public class ScheduleConflictException extends BusinessRuleException {

    public ScheduleConflictException(String message) {
        super("SCHEDULE_CONFLICT", message);
    }
}
