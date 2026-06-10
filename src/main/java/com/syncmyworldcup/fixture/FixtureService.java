package com.syncmyworldcup.fixture;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.syncmyworldcup.model.FixtureData;
import com.syncmyworldcup.model.MatchFixture;
import com.syncmyworldcup.model.TeamDto;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

@Service
public class FixtureService {

    private static final Logger log = LoggerFactory.getLogger(FixtureService.class);
    private static final Pattern PLACEHOLDER_TEAM = Pattern.compile("^[WL0-9]+[A-L]?$|^[0-9]+[A-L]$|^3[A-Z/]+$");

    private final ObjectMapper objectMapper;
    private volatile FixtureData cachedData;

    public FixtureService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
        reloadFromClasspath();
    }

    public synchronized void reloadFromClasspath() {
        try (InputStream in = new ClassPathResource("fixtures/worldcup-2026.json").getInputStream()) {
            cachedData = objectMapper.readValue(in, FixtureData.class);
            log.info("Loaded {} fixtures from classpath", cachedData.getMatches().size());
        } catch (Exception e) {
            throw new IllegalStateException("Failed to load bundled fixtures", e);
        }
    }

    public synchronized void replaceFromJson(String json) {
        try {
            FixtureData parsed = objectMapper.readValue(json, FixtureData.class);
            validate(parsed);
            cachedData = parsed;
            log.info("Replaced fixture cache with {} matches from remote source", parsed.getMatches().size());
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid fixture JSON", e);
        }
    }

    public synchronized void persistCache(Path targetFile, String json) {
        try {
            Files.createDirectories(targetFile.getParent());
            Files.writeString(targetFile, json);
        } catch (Exception e) {
            log.warn("Could not persist fixture cache to {}", targetFile, e);
        }
    }

    public List<TeamDto> getTeams() {
        Map<String, String> teamGroups = new LinkedHashMap<>();
        for (MatchFixture match : getAllMatches()) {
            if (!match.isGroupStage()) {
                continue;
            }
            if (!isRealTeam(match.getTeam1())) {
                continue;
            }
            if (!isRealTeam(match.getTeam2())) {
                continue;
            }
            teamGroups.putIfAbsent(match.getTeam1(), match.getGroup());
            teamGroups.putIfAbsent(match.getTeam2(), match.getGroup());
        }

        return teamGroups.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> new TeamDto(toTeamId(entry.getKey()), entry.getKey(), entry.getValue(), false))
                .toList();
    }

    public List<MatchFixture> getMatchesForTeams(List<String> teamIds, boolean selectAll) {
        List<MatchFixture> all = getAllMatches();
        if (selectAll) {
            return all.stream()
                    .filter(m -> m.isGroupStage() || (!isPlaceholder(m.getTeam1()) && !isPlaceholder(m.getTeam2())))
                    .sorted(Comparator.comparing(MatchFixture::getDate).thenComparing(MatchFixture::getTime))
                    .toList();
        }

        List<String> teamNames = resolveTeamNames(teamIds);
        List<MatchFixture> results = new ArrayList<>();
        for (MatchFixture match : all) {
            if (!match.isGroupStage()) {
                continue;
            }
            for (String teamName : teamNames) {
                if (match.involvesTeam(teamName)) {
                    results.add(match);
                    break;
                }
            }
        }
        return results.stream()
                .sorted(Comparator.comparing(MatchFixture::getDate).thenComparing(MatchFixture::getTime))
                .toList();
    }

    public List<MatchFixture> getAllMatches() {
        return List.copyOf(cachedData.getMatches());
    }

    private List<String> resolveTeamNames(List<String> teamIds) {
        Map<String, String> idToName = getTeams().stream()
                .collect(java.util.stream.Collectors.toMap(TeamDto::id, TeamDto::name));
        return teamIds.stream()
                .map(id -> idToName.getOrDefault(id, id))
                .toList();
    }

    public String toTeamId(String teamName) {
        return teamName.toUpperCase(Locale.ROOT)
                .replaceAll("[^A-Z0-9]+", "_")
                .replaceAll("^_|_$", "");
    }

    private boolean isRealTeam(String team) {
        return team != null && !team.isBlank() && !isPlaceholder(team);
    }

    private boolean isPlaceholder(String team) {
        if (team == null) {
            return true;
        }
        return PLACEHOLDER_TEAM.matcher(team.replace(" ", "")).matches();
    }

    private void validate(FixtureData data) {
        if (data == null || data.getMatches() == null || data.getMatches().isEmpty()) {
            throw new IllegalArgumentException("Fixture data must contain matches");
        }
        if (data.getName() == null || data.getName().isBlank()) {
            throw new IllegalArgumentException("Fixture data must have a name");
        }
    }
}
