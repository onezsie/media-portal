package com.example.mediaportal.popularity;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@Tag(name = "Рейтинг")
public class PopularityController {

    private final PopularityService service;

    public PopularityController(PopularityService service) {
        this.service = service;
    }

    @Operation(summary = "Топ-10 материалов по просмотрам за текущий час")
    @GetMapping("/api/popular")
    public List<PopularContent> getPopular() {
        return service.getPopular();
    }
}
