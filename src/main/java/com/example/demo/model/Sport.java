package com.example.demo.model;

import lombok.Data;

import java.util.List;

@Data
public class Sport {
    private String name;
    private List<Region> regions;
}
