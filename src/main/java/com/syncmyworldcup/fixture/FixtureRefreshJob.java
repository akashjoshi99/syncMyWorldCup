package com.syncmyworldcup.fixture;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Path;
import java.time.Duration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class FixtureRefreshJob {

    private static final Logger log = LoggerFactory.getLogger(FixtureRefreshJob.class);

    private final FixtureService fixtureService;
    private final String remoteUrl;
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(15))
            .build();

    public FixtureRefreshJob(
            FixtureService fixtureService,
            @Value("${app.fixture.remote-url}") String remoteUrl) {
        this.fixtureService = fixtureService;
        this.remoteUrl = remoteUrl;
    }

    @Scheduled(cron = "${app.fixture.refresh-cron}")
    public void refreshFixtures() {
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(remoteUrl))
                    .timeout(Duration.ofSeconds(30))
                    .GET()
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                log.warn("Fixture refresh failed with status {}", response.statusCode());
                return;
            }
            fixtureService.replaceFromJson(response.body());
            fixtureService.persistCache(Path.of("data", "worldcup-2026.json"), response.body());
            log.info("Fixture data refreshed from remote source");
        } catch (Exception e) {
            log.warn("Fixture refresh failed, keeping bundled cache", e);
        }
    }
}
