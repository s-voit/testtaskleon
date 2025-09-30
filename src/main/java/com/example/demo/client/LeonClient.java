package com.example.demo.client;

import com.example.demo.model.Event;
import com.example.demo.model.EventsResponse;
import com.example.demo.model.Sport;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class LeonClient {

    private final RestClient restClient;

    public List<Sport> getSports() {
        try {
            return restClient.get()
                    .uri("https://leonbets.com/api-2/betline/sports?ctag=en-US&flags=urlv2")
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {
                    });
        } catch (Exception e) {
            log.error("Failed to retrieve sports response: {}", e.getMessage());
            return List.of();
        }
    }

    public EventsResponse getEvents(String leagueID) {
        String uri = UriComponentsBuilder
                .fromUriString(
                        "https://leonbets.com/api-2/betline/events/all?ctag=en-US&hideClosed=true&flags=reg,urlv2,mm2,rrc,nodup")
                .queryParam("league_id", leagueID)
                .toUriString();
        try {
            return restClient.get()
                    .uri(uri)
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {
                    });
        } catch (Exception e) {
            log.error("Failed to retrieve events response: {}", e.getMessage());
            return new EventsResponse(List.of());
        }
    }

    public Event getEvent(String eventId) {
        String uri = UriComponentsBuilder
                .fromUriString(
                        "https://leonbets.com/api-2/betline/event/all?ctag=en-US&flags=reg,urlv2,mm2,rrc,nodup,smgv2,outv2,wd3")
                .queryParam("eventId", eventId)
                .toUriString();
        try {
            return restClient.get()
                    .uri(uri)
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {
                    });
        } catch (Exception e) {
            log.error("Failed to retrieve event response: {}", e.getMessage());
            return null;
        }
    }
}
