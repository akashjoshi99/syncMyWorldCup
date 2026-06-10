package com.syncmyworldcup.calendar;

import com.syncmyworldcup.model.MatchFixture;
import com.syncmyworldcup.model.SyncResult;
import com.syncmyworldcup.model.UserAccount;
import java.util.List;

public interface CalendarProvider {

    String providerId();

    SyncResult syncEvents(UserAccount user, List<MatchFixture> matches, String timezone);

    SyncResult removeEvents(UserAccount user, List<MatchFixture> matches);
}
