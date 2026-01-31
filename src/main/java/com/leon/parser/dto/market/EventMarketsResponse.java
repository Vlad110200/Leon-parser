package com.leon.parser.dto.market;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class EventMarketsResponse {

    private long id;
    private String name;
    @JsonProperty("kickoff")
    private long startTime;
    private List<MarketDto> markets;

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public long getStartTime() {
        return startTime;
    }

    public void setStartTime(long startTime) {
        this.startTime = startTime;
    }

    public List<MarketDto> getMarkets() {
        return markets;
    }

    public void setMarkets(List<MarketDto> markets) {
        this.markets = markets;
    }
}
