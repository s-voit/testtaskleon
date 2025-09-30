package com.example.demo.model;

import lombok.Data;

import java.util.List;

@Data
public class Event {
    private String id;
    private String name;
    private Long kickoff;
    private League league;
    private List<Market> markets;
}
