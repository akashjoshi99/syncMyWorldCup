package com.syncmyworldcup.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class MatchFixture {

    private String round;
    private String date;
    private String time;
    private String team1;
    private String team2;
    private String group;
    private String ground;
    private Integer num;

    public String getMatchId() {
        if (num != null) {
            return "wc2026-" + num;
        }
        return "wc2026-" + date + "-" + slug(team1) + "-" + slug(team2);
    }

    private String slug(String value) {
        if (value == null) {
            return "tbd";
        }
        return value.toLowerCase().replaceAll("[^a-z0-9]+", "-");
    }

    public boolean isGroupStage() {
        return group != null && !group.isBlank();
    }

    public boolean involvesTeam(String teamName) {
        return teamName.equalsIgnoreCase(team1) || teamName.equalsIgnoreCase(team2);
    }

    public String getRound() {
        return round;
    }

    public void setRound(String round) {
        this.round = round;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public String getTeam1() {
        return team1;
    }

    public void setTeam1(String team1) {
        this.team1 = team1;
    }

    public String getTeam2() {
        return team2;
    }

    public void setTeam2(String team2) {
        this.team2 = team2;
    }

    public String getGroup() {
        return group;
    }

    public void setGroup(String group) {
        this.group = group;
    }

    public String getGround() {
        return ground;
    }

    public void setGround(String ground) {
        this.ground = ground;
    }

    public Integer getNum() {
        return num;
    }

    public void setNum(Integer num) {
        this.num = num;
    }
}
