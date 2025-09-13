
/*package org.top.airportdirectoryapp;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.top.airportdirectoryapp.memory.AirportCache;
import org.top.airportdirectoryapp.storage.AirportRepository;

import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
public class CacheTest {

    @Autowired
    private AirportCache airportCache;

    @Autowired
    private AirportRepository airportRepository;

    @Test
    void testCachePerformance() {
        long startTime = System.currentTimeMillis();

        // Первый запрос - должен пойти в БД
        airportRepository.findByCode("DME");
        long timeWithoutCache = System.currentTimeMillis() - startTime;

        startTime = System.currentTimeMillis();
        // Второй запрос - должен быть из кэша
        airportRepository.findByCode("DME");
        long timeWithCache = System.currentTimeMillis() - startTime;

        System.out.println("Time without cache: " + timeWithoutCache + "ms");
        System.out.println("Time with cache: " + timeWithCache + "ms");

        assertTrue(timeWithCache < timeWithoutCache, "Cache should be faster");
    }

    public AirportCache getAirportCache() {
        return airportCache;
    }

    public void setAirportCache(AirportCache airportCache) {
        this.airportCache = airportCache;
    }
}*/