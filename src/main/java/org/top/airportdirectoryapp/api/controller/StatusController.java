package org.top.airportdirectoryapp.api.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import org.top.airportdirectoryapp.api.message.CommonApiMessages.StringMessage;
import org.top.airportdirectoryapp.memory.AirportCache;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

// StatusController - контроллер с обработчиками проверки статуса приложения
@RestController
@RequestMapping("api")
public class StatusController {

    private AirportCache airportCache;

    @GetMapping
    public StringMessage status() {
        return new StringMessage("server is running");
    }

    @GetMapping("ping")
    public StringMessage ping() {
        return new StringMessage("pong");
    }
    
    @GetMapping("cache/stats")
    public Map<String, Object> cacheStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("size", airportCache.getCacheSize());
        stats.put("timestamp", LocalDateTime.now());
        return stats;
    }
}
