package org.top.airportdirectoryapp.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.repository.query.FluentQuery;
import org.top.airportdirectoryapp.memory.AirportCache;
import org.top.airportdirectoryapp.model.AirportScenario;
import org.top.airportdirectoryapp.storage.AirportDbEntity;
import org.top.airportdirectoryapp.storage.AirportRepository;
import org.top.airportdirectoryapp.storage.RdbAirportStorage;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;

@Configuration
public class ComponentConfiguration {

    private final AirportRepository airportRepository;

    public ComponentConfiguration(AirportRepository airportRepository) {
        this.airportRepository = airportRepository;
    }

    @Bean
    @Primary
    public AirportRepository airportRepositoryWithCache() {
        return new AirportCache(airportRepository) {
            @Override
            public List<AirportDbEntity> findAll(Sort sort) {
                return null;
            }

            @Override
            public Page<AirportDbEntity> findAll(Pageable pageable) {
                return null;
            }

            @Override
            public void flush() {

            }

            @Override
            public <S extends AirportDbEntity> S saveAndFlush(S entity) {
                return null;
            }

            @Override
            public <S extends AirportDbEntity> List<S> saveAllAndFlush(Iterable<S> entities) {
                return null;
            }

            @Override
            public void deleteAllInBatch(Iterable<AirportDbEntity> entities) {

            }

            @Override
            public void deleteAllByIdInBatch(Iterable<Integer> integers) {

            }

            @Override
            public void deleteAllInBatch() {

            }

            @Override
            public AirportDbEntity getOne(Integer integer) {
                return null;
            }

            @Override
            public AirportDbEntity getById(Integer integer) {
                return null;
            }

            @Override
            public AirportDbEntity getReferenceById(Integer integer) {
                return null;
            }

            @Override
            public <S extends AirportDbEntity> Optional<S> findOne(Example<S> example) {
                return Optional.empty();
            }

            @Override
            public <S extends AirportDbEntity> List<S> findAll(Example<S> example) {
                return null;
            }

            @Override
            public <S extends AirportDbEntity> List<S> findAll(Example<S> example, Sort sort) {
                return null;
            }

            @Override
            public <S extends AirportDbEntity> Page<S> findAll(Example<S> example, Pageable pageable) {
                return null;
            }

            @Override
            public <S extends AirportDbEntity> long count(Example<S> example) {
                return 0;
            }

            @Override
            public <S extends AirportDbEntity> boolean exists(Example<S> example) {
                return false;
            }

            @Override
            public <S extends AirportDbEntity, R> R findBy(Example<S> example, Function<FluentQuery.FetchableFluentQuery<S>, R> queryFunction) {
                return null;
            }
        };
    }

    @Bean
    public AirportScenario airports() {
        return new AirportScenario(new RdbAirportStorage(airportRepositoryWithCache()));
    }
}