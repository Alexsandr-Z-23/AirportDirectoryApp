package org.top.airportdirectoryapp.memory;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.top.airportdirectoryapp.storage.AirportDbEntity;
import org.top.airportdirectoryapp.storage.AirportRepository;

import java.util.Optional;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AirportCacheTest {

    private AirportRepository decoratedRepository;
    private AirportCache airportCache;

    @BeforeEach
    void setUp() {
        decoratedRepository = Mockito.mock(AirportRepository.class);
        airportCache = new AirportCache(decoratedRepository);
    }

    @Test
    void testFindByCode_CacheHit() {
        String code = "DME";
        AirportDbEntity entity = new AirportDbEntity();
        entity.setCode(code);
        entity.setName("Domodedovo");

        when(decoratedRepository.findByCode(code)).thenReturn(Optional.of(entity));

        Optional<AirportDbEntity> result1 = airportCache.findByCode(code);
        Optional<AirportDbEntity> result2 = airportCache.findByCode(code);

        assertTrue(result1.isPresent());
        assertTrue(result2.isPresent());
        assertEquals(entity, result1.get());
        assertEquals(entity, result2.get());
        verify(decoratedRepository, times(1)).findByCode(code);
    }

    @Test
    void testFindByCode_CacheMiss() {
        String code = "DME";
        when(decoratedRepository.findByCode(code)).thenReturn(Optional.empty());

        Optional<AirportDbEntity> result = airportCache.findByCode(code);

        assertFalse(result.isPresent());
        assertEquals(0, airportCache.getCacheSize());
    }

    @Test
    void testSave_UpdatesCache() {
        String code = "DME";
        AirportDbEntity entity = new AirportDbEntity();
        entity.setCode(code);
        entity.setName("Domodedovo");

        when(decoratedRepository.save(entity)).thenReturn(entity);

        AirportDbEntity savedEntity = airportCache.save(entity);

        assertEquals(entity, savedEntity);
        assertEquals(1, airportCache.getCacheSize());
        assertTrue(airportCache.findByCode(code).isPresent());
    }

    @Test
    void testDelete_InvalidatesCache() {
        String code = "DME";
        AirportDbEntity entity = new AirportDbEntity();
        entity.setCode(code);
        entity.setName("Domodedovo");

        when(decoratedRepository.findByCode(code)).thenReturn(Optional.of(entity));
        doNothing().when(decoratedRepository).delete(entity);

        airportCache.findByCode(code);
        airportCache.delete(entity);

        assertEquals(0, airportCache.getCacheSize());
    }

    @Test
    void testThreadSafety() throws InterruptedException {
        int threadCount = 10;
        ExecutorService executorService = Executors.newFixedThreadPool(threadCount);
        CountDownLatch latch = new CountDownLatch(threadCount);

        String code = "DME";
        AirportDbEntity entity = new AirportDbEntity();
        entity.setCode(code);
        entity.setName("Domodedovo");

        when(decoratedRepository.findByCode(code)).thenReturn(Optional.of(entity));

        for (int i = 0; i < threadCount; i++) {
            executorService.submit(() -> {
                try {
                    Optional<AirportDbEntity> result = airportCache.findByCode(code);
                    assertTrue(result.isPresent());
                    assertEquals(entity, result.get());
                } finally {
                    latch.countDown();
                }
            });
        }

        assertTrue(latch.await(5, TimeUnit.SECONDS));
        executorService.shutdown();

        verify(decoratedRepository, times(1)).findByCode(code);
        assertEquals(1, airportCache.getCacheSize());
    }
}