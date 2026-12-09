package com.martialartssystem.dto.training;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;

import java.util.ArrayList;
import java.util.List;

public class SessionAttendanceForm {

    @Size(max = 200, message = "Chủ đề buổi tập tối đa 200 ký tự.")
    private String topic;

    @Valid
    private List<AttendanceEntryForm> entries = new ArrayList<>();

    public String getTopic() {
        return topic;
    }

    public void setTopic(String topic) {
        this.topic = topic;
    }

    public List<AttendanceEntryForm> getEntries() {
        return entries;
    }

    public void setEntries(List<AttendanceEntryForm> entries) {
        this.entries = entries != null ? entries : new ArrayList<>();
    }
}
