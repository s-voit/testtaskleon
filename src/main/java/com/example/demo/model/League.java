package com.example.demo.model;

import lombok.Data;

@Data
public class League {
    private String id;
    private String name;
    private Boolean top;
    private SportPreview sport;
}
