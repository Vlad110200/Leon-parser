package com.leon.parser.dto.util;

import com.leon.parser.dto.event.EventDto;
import com.leon.parser.dto.market.EventMarketsResponse;
import com.leon.parser.dto.market.MarketDto;
import com.leon.parser.dto.market.OutcomeDto;
import com.leon.parser.dto.model.League;
import com.leon.parser.dto.service.EventService;
import com.leon.parser.dto.service.HttpService;
import com.leon.parser.dto.service.MarketService;
import com.leon.parser.dto.service.SportService;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class Main {

    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss 'UTC'")
                    .withZone(ZoneId.of("UTC"));
    public static void main(String[] args) {
        HttpService httpService = new HttpService();
        SportService sportService = new SportService(httpService);
        EventService eventService = new EventService(httpService);
        MarketService marketService = new MarketService(httpService);

        System.out.println("Start parsing...");
        long startTime = System.currentTimeMillis();

        CompletableFuture<Void> pipeLine = sportService.getTopLeagues()
                .thenCompose(leagues -> {
                    List<CompletableFuture<Void>> leagueFutures = new ArrayList<>();

                    for (League league : leagues) {
                        CompletableFuture<Void> leagueTask = eventService.getEventsForLeague(league.getId())
                                .thenCompose(events -> {
                                    List<CompletableFuture<Void>> matchFutures = new ArrayList<>();
                                    events.stream().limit(2).forEach(event -> {
                                        CompletableFuture<Void> matchTask = marketService.loadEventMarkets(event.getId())
                                                .thenAccept(marketResponse -> {
                                                    printMatchData(league, event, marketResponse);
                                                });
                                        matchFutures.add(matchTask);
                                    });
                                    return CompletableFuture.allOf(matchFutures.toArray(new CompletableFuture[0]));
                                });
                        leagueFutures.add(leagueTask);
                    }
                    return CompletableFuture.allOf(leagueFutures.toArray(new CompletableFuture[0]));
                });

        try {
            pipeLine.join();
        } catch (Exception e) {
            System.err.println("Error occurred during execution: " + e.getMessage());
            e.printStackTrace();
        }

        long duration = System.currentTimeMillis() - startTime;
        System.out.println("Ready! Time execution: " + duration + " ms");
        httpService.shutDown();
    }

    private static synchronized void printMatchData(League league, EventDto event, EventMarketsResponse marketsResponse) {
        if (marketsResponse == null || marketsResponse.getMarkets() == null) {
            return;
        }

        StringBuilder sb = new StringBuilder();
        sb.append(league.getSportName()).append(", ").append(league.getName()).append("\n");

        String dateString = DATE_FORMATTER.format(Instant.ofEpochMilli(event.getKickOff()));
        sb.append(event.getName()).append(", ").append(dateString).append(", ").append(event.getId()).append("\n");

        for (MarketDto market : marketsResponse.getMarkets()) {
            sb.append(market.getName()).append("\n");
            if (market.getOutcomes() != null) {
                for (OutcomeDto outcome : market.getOutcomes()) {
                    sb.append(outcome.getName()).append(", ")
                            .append(outcome.getPrice()).append(", ")
                            .append(outcome.getId()).append("\n");
                }
            }
        }
        sb.append("----------------------------------------------------------\n");

        System.out.println(sb.toString());
    }
}
