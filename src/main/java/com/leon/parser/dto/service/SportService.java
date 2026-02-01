package com.leon.parser.dto.service;

import com.leon.parser.dto.model.League;
import com.leon.parser.dto.model.Region;
import com.leon.parser.dto.model.Sport;
import com.leon.parser.dto.util.JsonMapper;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

public class SportService {

    private static final String SPORTS_URL =
            "https://leon.bet/api-2/betline/sports?ctag=en-US&flags=urlv2";

    private static final Set<String> ALLOWED_FAMILIES = Set.of(
            "soccer", "tennis", "hockey", "ice hockey", "basketball"
    );

    private final HttpService httpService;

    public SportService(HttpService httpService) {
        this.httpService = httpService;
    }

    public CompletableFuture<List<League>> getTopLeagues() {
        return httpService.get(SPORTS_URL)
                .thenApply(json -> {
                    Sport[] sports = JsonMapper.parse(json, Sport[].class);
                    List<League> topLeagues = new ArrayList<>();

                    if (sports != null) {
                        for (Sport sport : sports) {
                            String family = sport.getFamily();
                            if(family == null) continue;
                            boolean isAllowed = ALLOWED_FAMILIES.stream()
                                    .anyMatch(allowed -> family.toLowerCase().contains(allowed));
                            if(!isAllowed) continue;

                            if (sport.getRegions() == null) continue;

                            for (Region region : sport.getRegions()) {
                                if (region.getLeagues() == null) continue;

                                for (League league : region.getLeagues()) {
                                    boolean hasMatches = league.getPrematch() > 0;
                                    boolean isTop = league.isTop();
                                    boolean hasTopOrder = league.getTopOrder() > 0;
                                    boolean isHighWeight = league.getWeight() > 1990;
                                    if(hasMatches && (isTop || hasTopOrder || isHighWeight)) {
                                        league.setSportName(sport.getName());
                                        topLeagues.add(league);
                                    }
                                }
                            }
                        }
                    }

                    topLeagues.sort(Comparator.comparingInt(League::getWeight).reversed());
                    System.out.println("Numbers of top leagues: " + topLeagues.size());
                    return topLeagues;
                });
    }

}
