package org.top.airportdirectoryapp.memory;

import org.springframework.data.domain.Example;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.repository.query.FluentQuery;
import org.springframework.stereotype.Component;
import org.top.airportdirectoryapp.storage.AirportDbEntity;
import org.top.airportdirectoryapp.storage.AirportRepository;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.function.Function;

@Component
public class AirportCache implements AirportRepository {

    private final AirportRepository decoratedRepository;
    private final ConcurrentMap<String, AirportDbEntity> cache = new ConcurrentHashMap<>();
    private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();

    public AirportCache(AirportRepository decoratedRepository) {
        this.decoratedRepository = decoratedRepository;
    }

    @Override
    public Optional<AirportDbEntity> findByCode(String code) {
        // Проверяем кэш сначала с блокировкой чтения
        lock.readLock().lock();
        try {
            AirportDbEntity cached = cache.get(code);
            if (cached != null) {
                return Optional.of(cached);
            }
        } finally {
            lock.readLock().unlock();
        }

        // Если нет в кэше, обращаемся к БД
        Optional<AirportDbEntity> dbEntity = decoratedRepository.findByCode(code);

        // Записываем в кэш с блокировкой записи
        lock.writeLock().lock();
        try {
            dbEntity.ifPresent(entity -> cache.put(code, entity));
            return dbEntity;
        } finally {
            lock.writeLock().unlock();
        }
    }

    // Реализация всех методов JpaRepository

    @Override
    public void flush() {
        decoratedRepository.flush();
    }

    @Override
    public <S extends AirportDbEntity> S saveAndFlush(S entity) {
        S result = decoratedRepository.saveAndFlush(entity);
        updateCache(entity.getCode(), result);
        return result;
    }

    @Override
    public <S extends AirportDbEntity> List<S> saveAllAndFlush(Iterable<S> entities) {
        List<S> result = decoratedRepository.saveAllAndFlush(entities);
        updateCache(result);
        return result;
    }

    @Override
    public void deleteAllInBatch(Iterable<AirportDbEntity> entities) {
        decoratedRepository.deleteAllInBatch(entities);
        invalidateCache(entities);
    }

    @Override
    public void deleteAllByIdInBatch(Iterable<Integer> ids) {
        decoratedRepository.deleteAllByIdInBatch(ids);
        invalidateCacheByIds(ids);
    }

    @Override
    public void deleteAllInBatch() {
        decoratedRepository.deleteAllInBatch();
        clearCache();
    }

    @Override
    public AirportDbEntity getOne(Integer id) {
        return decoratedRepository.getOne(id);
    }

    @Override
    public AirportDbEntity getById(Integer id) {
        return decoratedRepository.getById(id);
    }

    @Override
    public AirportDbEntity getReferenceById(Integer id) {
        return decoratedRepository.getReferenceById(id);
    }

    @Override
    public <S extends AirportDbEntity> Optional<S> findOne(Example<S> example) {
        return decoratedRepository.findOne(example);
    }

    @Override
    public <S extends AirportDbEntity> List<S> findAll(Example<S> example) {
        return decoratedRepository.findAll(example);
    }

    @Override
    public <S extends AirportDbEntity> List<S> findAll(Example<S> example, Sort sort) {
        return decoratedRepository.findAll(example, sort);
    }

    @Override
    public <S extends AirportDbEntity> Page<S> findAll(Example<S> example, Pageable pageable) {
        return decoratedRepository.findAll(example, pageable);
    }

    @Override
    public <S extends AirportDbEntity> long count(Example<S> example) {
        return decoratedRepository.count(example);
    }

    @Override
    public <S extends AirportDbEntity> boolean exists(Example<S> example) {
        return decoratedRepository.exists(example);
    }

    @Override
    public <S extends AirportDbEntity, R> R findBy(Example<S> example, Function<FluentQuery.FetchableFluentQuery<S>, R> queryFunction) {
        return decoratedRepository.findBy(example, queryFunction);
    }

    @Override
    public <S extends AirportDbEntity> S save(S entity) {
        S result = decoratedRepository.save(entity);
        updateCache(entity.getCode(), result);
        return result;
    }

    @Override
    public <S extends AirportDbEntity> List<S> saveAll(Iterable<S> entities) {
        List<S> result = decoratedRepository.saveAll(entities);
        updateCache(result);
        return result;
    }

    @Override
    public Optional<AirportDbEntity> findById(Integer id) {
        return decoratedRepository.findById(id);
    }

    @Override
    public boolean existsById(Integer id) {
        return decoratedRepository.existsById(id);
    }

    @Override
    public List<AirportDbEntity> findAll() {
        return decoratedRepository.findAll();
    }

    @Override
    public List<AirportDbEntity> findAllById(Iterable<Integer> ids) {
        return decoratedRepository.findAllById(ids);
    }

    @Override
    public long count() {
        return decoratedRepository.count();
    }

    @Override
    public void deleteById(Integer id) {
        decoratedRepository.deleteById(id);
        invalidateCacheById(id);
    }

    @Override
    public void delete(AirportDbEntity entity) {
        decoratedRepository.delete(entity);
        invalidateCacheByCode(entity.getCode());
    }

    @Override
    public void deleteAllById(Iterable<? extends Integer> ids) {
        decoratedRepository.deleteAllById(ids);
        invalidateCacheByIds(ids);
    }

    @Override
    public void deleteAll(Iterable<? extends AirportDbEntity> entities) {
        decoratedRepository.deleteAll(entities);
        invalidateCache(entities);
    }

    @Override
    public void deleteAll() {
        decoratedRepository.deleteAll();
        clearCache();
    }

    @Override
    public List<AirportDbEntity> findAll(Sort sort) {
        return decoratedRepository.findAll(sort);
    }

    @Override
    public Page<AirportDbEntity> findAll(Pageable pageable) {
        return decoratedRepository.findAll(pageable);
    }

    // Вспомогательные методы для работы с кэшем

    private void updateCache(String code, AirportDbEntity entity) {
        lock.writeLock().lock();
        try {
            cache.put(code, entity);
        } finally {
            lock.writeLock().unlock();
        }
    }

    private <S extends AirportDbEntity> void updateCache(List<S> entities) {
        lock.writeLock().lock();
        try {
            for (S entity : entities) {
                cache.put(entity.getCode(), entity);
            }
        } finally {
            lock.writeLock().unlock();
        }
    }

    private void invalidateCacheByCode(String code) {
        lock.writeLock().lock();
        try {
            cache.remove(code);
        } finally {
            lock.writeLock().unlock();
        }
    }

    private void invalidateCacheById(Integer id) {
        lock.writeLock().lock();
        try {
            cache.values().removeIf(entity -> entity.getId() != null && entity.getId().equals(id));
        } finally {
            lock.writeLock().unlock();
        }
    }

    private void invalidateCacheByIds(Iterable<? extends Integer> ids) {
        lock.writeLock().lock();
        try {
            for (Integer id : ids) {
                cache.values().removeIf(entity -> entity.getId() != null && entity.getId().equals(id));
            }
        } finally {
            lock.writeLock().unlock();
        }
    }

    private void invalidateCache(Iterable<? extends AirportDbEntity> entities) {
        lock.writeLock().lock();
        try {
            for (AirportDbEntity entity : entities) {
                cache.remove(entity.getCode());
            }
        } finally {
            lock.writeLock().unlock();
        }
    }

    public void clearCache() {
        lock.writeLock().lock();
        try {
            cache.clear();
        } finally {
            lock.writeLock().unlock();
        }
    }

    public int getCacheSize() {
        lock.readLock().lock();
        try {
            return cache.size();
        } finally {
            lock.readLock().unlock();
        }
    }
}