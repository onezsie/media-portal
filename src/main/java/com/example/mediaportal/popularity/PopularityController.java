package com.example.mediaportal.popularity;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class PopularityController {

    private final PopularityService service;

    public PopularityController(PopularityService service) {
        this.service = service;
    }

    @GetMapping("/api/popular")
    public List<PopularContent> getPopular() {
        return service.getPopular();
    }
}
