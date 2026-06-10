package com.syncmyworldcup.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class FixtureData {

    private String name;
    private List<MatchFixture> matches = new ArrayList<>();

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<MatchFixture> getMatches() {
        return matches;
    }

    public void setMatches(List<MatchFixture> matches) {
        this.matches = matches;
    }
}
