package com.leon.parser.service;

import com.leon.parser.dto.service.HttpService;
import com.leon.parser.dto.service.SportService;
import com.leon.parser.dto.model.League;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class SportServiceTest {

    @Mock
    private HttpService httpService;

    @Test
    void shouldFilterLeagueByTopWeight() {
        String fakeJson = """
                [
                {
                    "name": "Soccer",
                    "family": "Soccer",
                    "regions": [
                        {
                            "leagues": [
                                { "id": 1, "name": "Premier League", "top": true, "weight": 500, "prematch": 10 },
                                { "id": 2, "name": "Backyard Football", "top": false, "weight": 100, "prematch": 5 }
                            ]
                        }
                    ]
                },
                {
                    "name": "Ice Hockey",
                    "family": "Ice Hockey",
                    "regions": [
                        {
                            "leagues": [
                                { "id": 3, "name": "NHL", "top": false, "weight": 2000, "prematch": 20 }
                            ]
                        }
                    ]
                }
            ]
            """;
        when(httpService.get(anyString())).thenReturn(CompletableFuture.completedFuture(fakeJson));

        SportService sportService = new SportService(httpService);

        List<League> result = sportService.getTopLeagues().join();

        Assertions.assertEquals(2, result.size(), "Exactly 2 leagues must be found");
        Assertions.assertEquals("NHL", result.get(0).getName(), "NHL should be first because of the high weight");
        Assertions.assertEquals("Premier League", result.get(1).getName());
        boolean hasBackyard = result.stream().anyMatch(l -> l.getName().contains("Backyard"));
        Assertions.assertFalse(hasBackyard, "Amateur league should not be on the list");
    }

}
