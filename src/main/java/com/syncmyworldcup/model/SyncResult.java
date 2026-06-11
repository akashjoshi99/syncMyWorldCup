package com.syncmyworldcup.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.ArrayList;
import java.util.List;

public class SyncResult {

    private int created;
    private int deleted;
    private int skipped;
    private int totalMatches;
    private String calendarUrl;
    private List<String> warnings = new ArrayList<>();

    @JsonIgnore
    private List<String> removedMatchIds = new ArrayList<>();

    public static SyncResult of(int created, int skipped, int totalMatches, String calendarUrl) {
        SyncResult result = new SyncResult();
        result.created = created;
        result.skipped = skipped;
        result.totalMatches = totalMatches;
        result.calendarUrl = calendarUrl;
        return result;
    }

    public static SyncResult removed(int deleted, int skipped, int totalMatches, String calendarUrl) {
        SyncResult result = new SyncResult();
        result.deleted = deleted;
        result.skipped = skipped;
        result.totalMatches = totalMatches;
        result.calendarUrl = calendarUrl;
        return result;
    }

    public int getCreated() {
        return created;
    }

    public void setCreated(int created) {
        this.created = created;
    }

    public int getDeleted() {
        return deleted;
    }

    public void setDeleted(int deleted) {
        this.deleted = deleted;
    }

    public int getSkipped() {
        return skipped;
    }

    public void setSkipped(int skipped) {
        this.skipped = skipped;
    }

    public int getTotalMatches() {
        return totalMatches;
    }

    public void setTotalMatches(int totalMatches) {
        this.totalMatches = totalMatches;
    }

    public String getCalendarUrl() {
        return calendarUrl;
    }

    public void setCalendarUrl(String calendarUrl) {
        this.calendarUrl = calendarUrl;
    }

    public List<String> getWarnings() {
        return warnings;
    }

    public void setWarnings(List<String> warnings) {
        this.warnings = warnings;
    }

    public List<String> getRemovedMatchIds() {
        return removedMatchIds;
    }

    public void setRemovedMatchIds(List<String> removedMatchIds) {
        this.removedMatchIds = removedMatchIds;
    }
}
