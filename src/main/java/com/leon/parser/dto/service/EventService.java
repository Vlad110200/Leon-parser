package com.leon.parser.dto.service;

import com.leon.parser.dto.event.EventDto;
import com.leon.parser.dto.event.EventResponse;
import com.leon.parser.dto.util.JsonMapper;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

public class EventService {

    private final HttpService httpService;

    public EventService(HttpService httpService) {
        this.httpService = httpService;
    }

    public CompletableFuture<List<EventDto>> getEventsForLeague(long leagueId) {
        String url = "https://leon.bet/api-2/betline/events/all?league_id=" + leagueId + "&ctag=en-US&hideClosed=true&flags=urlv2";

        return httpService.get(url)
                .thenApply(json -> {
                    try {
                        if (json == null || json.trim().isEmpty()) {
                            return Collections.emptyList();
                        }
                        EventResponse response = JsonMapper.parse(json, EventResponse.class);
                        if (response == null || response.getEvents() == null) {
                            return Collections.emptyList();
                        }
                        return response.getEvents().stream()
                                .filter(EventDto::isOpen)
                                .sorted(Comparator.comparingLong(EventDto::getKickOff))
                                .limit(2)
                                .collect(Collectors.toList());
                    } catch (Exception e) {
                        System.out.println("Error parsing events for league " + leagueId + ": " + e.getMessage());
                        return Collections.emptyList();
                    }
                });
    }
}
