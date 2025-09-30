package com.example.demo;

import com.example.demo.service.LeonParsingService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
@RequiredArgsConstructor
public class LeonApplicationRunner implements ApplicationRunner {

    private final LeonParsingService leonParsingService;

    @Override
    public void run(ApplicationArguments args) {
        leonParsingService.printEventOfTopLeagues(Set.of("Football", "Ice Hockey", "Tennis", "Basketball"));
    }
}
