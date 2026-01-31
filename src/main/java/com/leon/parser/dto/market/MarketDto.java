package com.leon.parser.dto.market;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class MarketDto {

    private long id;
    private String name;
    @JsonProperty("runners")
    private List<OutcomeDto> outcomes;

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

    public List<OutcomeDto> getOutcomes() {
        return outcomes;
    }

    public void setOutcomes(List<OutcomeDto> outcomes) {
        this.outcomes = outcomes;
    }
}
