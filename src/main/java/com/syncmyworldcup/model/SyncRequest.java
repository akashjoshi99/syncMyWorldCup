package com.syncmyworldcup.model;

import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record SyncRequest(
        @NotEmpty List<String> teamIds,
        String timezone,
        boolean selectAll
) {}
