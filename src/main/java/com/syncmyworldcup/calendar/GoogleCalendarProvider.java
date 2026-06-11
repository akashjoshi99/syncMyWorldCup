package com.syncmyworldcup.calendar;

import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.client.util.DateTime;
import com.google.api.services.calendar.Calendar;
import com.google.api.services.calendar.model.CalendarList;
import com.google.api.services.calendar.model.CalendarListEntry;
import com.google.api.services.calendar.model.Event;
import com.google.api.services.calendar.model.EventDateTime;
import com.google.auth.http.HttpCredentialsAdapter;
import com.google.auth.oauth2.UserCredentials;
import com.syncmyworldcup.model.CalendarEvent;
import com.syncmyworldcup.model.MatchFixture;
import com.syncmyworldcup.model.SyncResult;
import com.syncmyworldcup.model.UserAccount;
import com.syncmyworldcup.repository.CalendarEventRepository;
import com.syncmyworldcup.repository.UserAccountRepository;
import com.syncmyworldcup.subscription.TeamSubscriptionService;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class GoogleCalendarProvider implements CalendarProvider {

    private static final Logger log = LoggerFactory.getLogger(GoogleCalendarProvider.class);
    private static final String CALENDAR_NAME = "FIFA World Cup 2026";
    private static final String EVENT_SOURCE = "sync-my-worldcup";
    private static final Pattern TIME_PATTERN = Pattern.compile("(\\d{1,2}):(\\d{2})\\s*UTC([+-]\\d+)");
    private static final DateTime WORLD_CUP_START = new DateTime("2026-06-01T00:00:00.000Z");
    private static final DateTime WORLD_CUP_END = new DateTime("2026-07-20T23:59:59.000Z");

    private final TokenEncryptionService encryptionService;
    private final UserAccountRepository userAccountRepository;
    private final CalendarEventRepository calendarEventRepository;
    private final TeamSubscriptionService subscriptionService;
    private final String clientId;
    private final String clientSecret;

    public GoogleCalendarProvider(
            TokenEncryptionService encryptionService,
            UserAccountRepository userAccountRepository,
            CalendarEventRepository calendarEventRepository,
            TeamSubscriptionService subscriptionService,
            @Value("${spring.security.oauth2.client.registration.google.client-id}") String clientId,
            @Value("${spring.security.oauth2.client.registration.google.client-secret}") String clientSecret) {
        this.encryptionService = encryptionService;
        this.userAccountRepository = userAccountRepository;
        this.calendarEventRepository = calendarEventRepository;
        this.subscriptionService = subscriptionService;
        this.clientId = clientId;
        this.clientSecret = clientSecret;
    }

    @Override
    public String providerId() {
        return "google";
    }

    @Override
    public SyncResult syncEvents(UserAccount user, List<MatchFixture> matches, String timezone) {
        if (user.getEncryptedRefreshToken() == null) {
            throw new IllegalStateException("Google refresh token missing. Please sign out and sign in again.");
        }

        try {
            Calendar calendarService = buildCalendarService(user);
            String calendarId = resolveCalendarId(calendarService, user);
            int created = 0;
            int skipped = 0;
            ZoneId zoneId = ZoneId.of(timezone != null && !timezone.isBlank() ? timezone : "UTC");

            for (MatchFixture match : matches) {
                if (eventExists(calendarService, user, calendarId, match.getMatchId())) {
                    skipped++;
                    continue;
                }
                Event event = buildEvent(match, zoneId);
                Event createdEvent = calendarService.events().insert(calendarId, event).execute();
                subscriptionService.recordSyncedEvent(user, match, calendarId, createdEvent.getId());
                created++;
            }

            user.setGoogleCalendarId(calendarId);
            user.setUpdatedAt(java.time.Instant.now());
            userAccountRepository.save(user);

            String calendarUrl = calendarLink(calendarId);
            SyncResult result = SyncResult.of(created, skipped, matches.size(), calendarUrl);
            if (skipped > 0) {
                result.getWarnings().add(skipped + " matches were already on your calendar.");
            }
            return result;
        } catch (Exception e) {
            log.error("Google Calendar sync failed", e);
            throw new IllegalStateException("Failed to sync with Google Calendar: " + e.getMessage(), e);
        }
    }

    @Override
    public SyncResult removeEvents(UserAccount user, List<MatchFixture> matches) {
        if (user.getEncryptedRefreshToken() == null) {
            throw new IllegalStateException("Google refresh token missing. Please sign out and sign in again.");
        }

        try {
            Calendar calendarService = buildCalendarService(user);
            String calendarId = resolveCalendarId(calendarService, user);
            int deleted = 0;
            int skipped = 0;
            List<String> removedMatchIds = new ArrayList<>();

            for (MatchFixture match : matches) {
                if (deleteEventForMatch(calendarService, user, calendarId, match.getMatchId())) {
                    deleted++;
                    removedMatchIds.add(match.getMatchId());
                } else {
                    skipped++;
                }
            }

            String calendarUrl = calendarLink(calendarId);
            SyncResult result = SyncResult.removed(deleted, skipped, matches.size(), calendarUrl);
            result.setRemovedMatchIds(removedMatchIds);
            if (deleted == 0) {
                result.getWarnings().add("No synced events were found to remove. Try syncing again first.");
            } else if (skipped > 0) {
                result.getWarnings().add(skipped + " matches were not found on your calendar.");
            }
            return result;
        } catch (Exception e) {
            log.error("Google Calendar remove failed", e);
            throw new IllegalStateException("Failed to remove from Google Calendar: " + e.getMessage(), e);
        }
    }

    private Calendar buildCalendarService(UserAccount user) throws Exception {
        String refreshToken = encryptionService.decrypt(user.getEncryptedRefreshToken());
        UserCredentials credentials = UserCredentials.newBuilder()
                .setClientId(clientId)
                .setClientSecret(clientSecret)
                .setRefreshToken(refreshToken)
                .build();
        credentials.refreshIfExpired();

        return new Calendar.Builder(
                GoogleNetHttpTransport.newTrustedTransport(),
                GsonFactory.getDefaultInstance(),
                new HttpCredentialsAdapter(credentials))
                .setApplicationName("Sync My World Cup")
                .build();
    }

    private String resolveCalendarId(Calendar calendarService, UserAccount user) throws Exception {
        if (user.getGoogleCalendarId() != null && !user.getGoogleCalendarId().isBlank()) {
            return user.getGoogleCalendarId();
        }

        CalendarList calendarList = calendarService.calendarList().list().execute();
        if (calendarList.getItems() != null) {
            for (CalendarListEntry entry : calendarList.getItems()) {
                if (CALENDAR_NAME.equalsIgnoreCase(entry.getSummary())) {
                    user.setGoogleCalendarId(entry.getId());
                    user.setUpdatedAt(java.time.Instant.now());
                    userAccountRepository.save(user);
                    return entry.getId();
                }
            }
        }

        com.google.api.services.calendar.model.Calendar newCalendar =
                new com.google.api.services.calendar.model.Calendar()
                        .setSummary(CALENDAR_NAME)
                        .setDescription("World Cup 2026 matches synced by Sync My World Cup")
                        .setTimeZone("UTC");
        com.google.api.services.calendar.model.Calendar created =
                calendarService.calendars().insert(newCalendar).execute();
        user.setGoogleCalendarId(created.getId());
        user.setUpdatedAt(java.time.Instant.now());
        userAccountRepository.save(user);
        return created.getId();
    }

    private boolean eventExists(Calendar calendarService, UserAccount user, String calendarId, String matchId)
            throws Exception {
        if (calendarEventRepository.findByUserIdAndMatchId(user.getId(), matchId).isPresent()) {
            return true;
        }
        return findEvent(calendarService, calendarId, matchId) != null;
    }

    private boolean deleteEventForMatch(
            Calendar calendarService, UserAccount user, String calendarId, String matchId) throws Exception {
        var stored = calendarEventRepository.findByUserIdAndMatchId(user.getId(), matchId);
        if (stored.isPresent()) {
            CalendarEvent record = stored.get();
            String targetCalendarId = record.getCalendarId() != null ? record.getCalendarId() : calendarId;
            try {
                calendarService.events().delete(targetCalendarId, record.getGoogleEventId()).execute();
                calendarEventRepository.delete(record);
                return true;
            } catch (Exception e) {
                log.warn("Stored Google event delete failed for match {}, falling back to lookup", matchId, e);
            }
        }

        Event event = findEvent(calendarService, calendarId, matchId);
        if (event == null) {
            return false;
        }
        calendarService.events().delete(calendarId, event.getId()).execute();
        stored.ifPresent(calendarEventRepository::delete);
        return true;
    }

    private Event findEvent(Calendar calendarService, String calendarId, String matchId) throws Exception {
        var filtered = calendarService.events().list(calendarId)
                .setPrivateExtendedProperty(List.of("matchId=" + matchId))
                .setMaxResults(5)
                .execute();
        if (filtered.getItems() != null && !filtered.getItems().isEmpty()) {
            return filtered.getItems().get(0);
        }
        return scanForEvent(calendarService, calendarId, matchId);
    }

    private Event scanForEvent(Calendar calendarService, String calendarId, String matchId) throws Exception {
        String pageToken = null;
        do {
            var listRequest = calendarService.events().list(calendarId)
                    .setTimeMin(WORLD_CUP_START)
                    .setTimeMax(WORLD_CUP_END)
                    .setSingleEvents(true)
                    .setMaxResults(250);
            if (pageToken != null) {
                listRequest.setPageToken(pageToken);
            }
            var events = listRequest.execute();
            if (events.getItems() != null) {
                for (Event event : events.getItems()) {
                    if (matchId.equals(readPrivateProperty(event, "matchId"))) {
                        return event;
                    }
                }
            }
            pageToken = events.getNextPageToken();
        } while (pageToken != null);
        return null;
    }

    private String readPrivateProperty(Event event, String key) {
        if (event.getExtendedProperties() == null || event.getExtendedProperties().getPrivate() == null) {
            return null;
        }
        return event.getExtendedProperties().getPrivate().get(key);
    }

    private String calendarLink(String calendarId) {
        return "https://calendar.google.com/calendar/r?cid=" + calendarId;
    }

    private Event buildEvent(MatchFixture match, ZoneId displayZone) {
        ZonedDateTime start = parseMatchDateTime(match).withZoneSameInstant(displayZone);
        ZonedDateTime end = start.plusHours(2);

        Event event = new Event()
                .setSummary(match.getTeam1() + " vs " + match.getTeam2())
                .setLocation(match.getGround())
                .setDescription(buildDescription(match));

        EventDateTime startDateTime = new EventDateTime()
                .setDateTime(new DateTime(start.toInstant().toEpochMilli()))
                .setTimeZone(displayZone.getId());
        EventDateTime endDateTime = new EventDateTime()
                .setDateTime(new DateTime(end.toInstant().toEpochMilli()))
                .setTimeZone(displayZone.getId());
        event.setStart(startDateTime);
        event.setEnd(endDateTime);

        Map<String, String> privateProps = new HashMap<>();
        privateProps.put("matchId", match.getMatchId());
        privateProps.put("source", EVENT_SOURCE);
        event.setExtendedProperties(new Event.ExtendedProperties().setPrivate(privateProps));
        return event;
    }

    private String buildDescription(MatchFixture match) {
        StringBuilder sb = new StringBuilder();
        sb.append(match.getRound());
        if (match.getGroup() != null) {
            sb.append(" · ").append(match.getGroup());
        }
        sb.append("\n").append(match.getTeam1()).append(" vs ").append(match.getTeam2());
        sb.append("\n\nSynced by Sync My World Cup");
        return sb.toString();
    }

    private ZonedDateTime parseMatchDateTime(MatchFixture match) {
        LocalDate date = LocalDate.parse(match.getDate());
        Matcher matcher = TIME_PATTERN.matcher(match.getTime());
        if (matcher.find()) {
            int hour = Integer.parseInt(matcher.group(1));
            int minute = Integer.parseInt(matcher.group(2));
            int offsetHours = Integer.parseInt(matcher.group(3));
            ZoneId sourceZone = ZoneId.ofOffset("UTC", java.time.ZoneOffset.ofHours(offsetHours));
            return ZonedDateTime.of(LocalDateTime.of(date, LocalTime.of(hour, minute)), sourceZone);
        }
        return ZonedDateTime.of(date, LocalTime.NOON, ZoneId.of("UTC"));
    }
}
