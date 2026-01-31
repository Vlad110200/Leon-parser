package com.leon.parser.service;

import com.leon.parser.dto.event.EventDto;
import com.leon.parser.dto.service.EventService;
import com.leon.parser.dto.service.HttpService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class EventServiceTest {

    @Mock
    private HttpService httpService;

    @Test
    void shouldReturnOnlyFirstTwoEventsSortedByTime() {
        String fakeJson = """
                {
                    "events": [
                        { "id": 3, "name": "Match 3", "kickoff": 3000000000000, "open": true },
                        { "id": 1, "name": "Match 1", "kickoff": 1000000000000, "open": true },
                        { "id": 2, "name": "Match 2", "kickoff": 2000000000000, "open": true }
                    ]
                }
                """;

        when(httpService.get(contains("event"))).thenReturn(CompletableFuture.completedFuture(fakeJson));
        EventService eventService = new EventService(httpService);

        List<EventDto> events = eventService.getEventsForLeague(123).join();

        Assertions.assertEquals(2, events.size(), "Only 2 events should be returned");
        Assertions.assertEquals("Match 1", events.get(0).getName(), "The match with the shortest time (kickoff) must be the first");
        Assertions.assertEquals("Match 2", events.get(1).getName(), "The second should be the next match in time");
    }

    @Test
    void shouldReturnEmptyList_WhenNoEventsFound() {
        String jsonWithNoEvents = "{ \"events\": [] }";

        when(httpService.get(contains("event")))
                .thenReturn(CompletableFuture.completedFuture(jsonWithNoEvents));

        EventService eventService = new EventService(httpService);
        List<EventDto> result = eventService.getEventsForLeague(999).join();
        Assertions.assertTrue(result.isEmpty(), "The list should be empty, there should be no errors");
    }
}
