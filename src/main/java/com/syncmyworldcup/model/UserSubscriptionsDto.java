package com.syncmyworldcup.model;

import java.util.List;

public record UserSubscriptionsDto(List<TeamSubscriptionView> subscriptions, long totalSyncedEvents) {

    public record TeamSubscriptionView(String teamId, String teamName, String group, long syncedEvents) {}
}
