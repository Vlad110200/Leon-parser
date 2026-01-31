package com.leon.parser.dto.service;

import com.leon.parser.dto.market.EventMarketsResponse;
import com.leon.parser.dto.util.JsonMapper;

import java.util.concurrent.CompletableFuture;

public class MarketService {

    private static final String API_URL = "https://leon.bet/api-2/betline/event/all";

    private final HttpService httpService;

    public MarketService(HttpService httpService) {
        this.httpService = httpService;
    }

    public CompletableFuture<EventMarketsResponse> loadEventMarkets(long eventId) {
        String url = API_URL + "?eventId=" + eventId + "&ctag=en-US&flags=urlv2";

        return httpService.get(url)
                .thenApply(json -> {
                    if(json == null) return null;
                    return JsonMapper.parse(json, EventMarketsResponse.class);
                });
    }
}