package com.example.demo.service;

import com.example.demo.client.LeonClient;
import com.example.demo.model.Event;
import com.example.demo.model.EventsResponse;
import com.example.demo.model.LeaguePreview;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LeonParsingService {

    private static final int N_THREADS = 3;
    private final ExecutorService executor = Executors.newFixedThreadPool(N_THREADS);
    private final LeonClient leonClient;

    public void printEventOfTopLeagues(Set<String> sportNames) {
        Set<String> topLeagueIds = getTopLeaguesIds(sportNames);

        List<CompletableFuture<List<Event>>> futures = topLeagueIds.stream()
                .map(leagueId -> CompletableFuture.supplyAsync(() -> getFirstTwoEventsForLeague(leagueId), executor))
                .toList();

        futures.stream()
                .map(CompletableFuture::join)
                .flatMap(List::stream)
                .forEach(this::printEvent);
    }

    private List<Event> getFirstTwoEventsForLeague(String leagueId) {
        EventsResponse eventsResponse = leonClient.getEvents(leagueId);
        return eventsResponse.getEvents().stream()
                .limit(2)
                .map(eventPreview -> leonClient.getEvent(eventPreview.getId()))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    private Set<String> getTopLeaguesIds(Set<String> sportNames) {
        return leonClient.getSports().stream()
                .filter(sport -> sportNames.contains(sport.getName()))
                .flatMap(sport -> sport.getRegions().stream())
                .flatMap(region -> region.getLeagues().stream())
                .filter(LeaguePreview::getTop)
                .map(LeaguePreview::getId)
                .collect(Collectors.toSet());
    }

    private void printEvent(Event event) {
        StringBuilder sb = new StringBuilder();

        sb.append(event.getLeague().getSport().getName()).append(", ").append(event.getLeague().getName()).append("\n");

        sb.append("\t");
        sb.append(event.getName())
                .append(", ")
                .append(LocalDateTime.ofInstant(Instant.ofEpochMilli(event.getKickoff()), ZoneOffset.UTC)
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss 'UTC'")))
                .append(", ")
                .append(event.getId())
                .append("\n");

        event.getMarkets().forEach(market -> {
            sb.append("\t\t");
            sb.append(market.getName()).append("\n");
            market.getRunners().forEach(runner -> {
                sb.append("\t\t\t");
                sb.append(runner.getName()).append(", ").append(runner.getPrice()).append(", ")
                        .append(runner.getId()).append("\n");
            });
        });

        System.out.println(sb);
    }

}
