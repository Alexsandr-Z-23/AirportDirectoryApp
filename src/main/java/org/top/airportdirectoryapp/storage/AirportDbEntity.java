package org.top.airportdirectoryapp.storage;

import jakarta.persistence.*;
import org.top.airportdirectoryapp.model.Airport;

@Entity
@Table(name = "airport")
public class AirportDbEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "code", unique = true, nullable = false, length = 3)
    private String code;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "runway_count", nullable = false)
    private Integer runwayCount;

    public AirportDbEntity() {}

    public AirportDbEntity(Airport airport) {
        this.code = airport.getCode();
        this.name = airport.getName();
        this.runwayCount = airport.getRunwayCount();
    }

    public Airport asAirport() {
        return new Airport(code, name, runwayCount);
    }

    // Getters and Setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Integer getRunwayCount() { return runwayCount; }
    public void setRunwayCount(Integer runwayCount) { this.runwayCount = runwayCount; }
}