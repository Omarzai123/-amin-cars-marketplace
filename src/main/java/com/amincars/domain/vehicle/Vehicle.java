package com.amincars.domain.vehicle;

import com.amincars.domain.shared.PublicAuditedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import org.jspecify.annotations.Nullable;
import java.time.Instant;

@Entity
@Table(name = "vehicles")
public class Vehicle extends PublicAuditedEntity {

    @Column(name = "owner_id", nullable = false)
    private Long ownerId;

    @Column(name = "make_id", nullable = false)
    private Long makeId;

    @Column(name = "model_id", nullable = false)
    private Long modelId;

    @Column(nullable = false)
    private short year;

    @Column(nullable = false, length = 64)
    private String engine;

    @Column(nullable = false, length = 32)
    private String transmission;

    @Column(name = "fuel_type", nullable = false, length = 32)
    private String fuelType;

    @Column(name = "mileage_km", nullable = false)
    private int mileageKm;

    @Column(nullable = false, length = 64)
    private String color;

    @Column(length = 32)
    private String vin;

    @Column(name = "deleted_at")
    private Instant deletedAt;

    protected Vehicle() {
    }

    public Vehicle(Long ownerId, Long makeId, Long modelId, short year, String engine, String transmission,
                   String fuelType, int mileageKm, String color, String vin) {
        this.ownerId = ownerId;
        this.makeId = makeId;
        this.modelId = modelId;
        this.year = year;
        this.engine = engine;
        this.transmission = transmission;
        this.fuelType = fuelType;
        this.mileageKm = mileageKm;
        this.color = color;
        this.vin = vin;
    }

    public Long getOwnerId() { return ownerId; }
    public Long getMakeId() { return makeId; }
    public Long getModelId() { return modelId; }
    public short getYear() { return year; }
    public String getEngine() { return engine; }
    public String getTransmission() { return transmission; }
    public String getFuelType() { return fuelType; }
    public int getMileageKm() { return mileageKm; }
    public String getColor() { return color; }
    @Nullable
    public String getVin() { return vin; }
    public Instant getDeletedAt() { return deletedAt; }

    public void setMakeId(Long makeId) { this.makeId = makeId; }
    public void setModelId(Long modelId) { this.modelId = modelId; }
    public void setYear(short year) { this.year = year; }
    public void setEngine(String engine) { this.engine = engine; }
    public void setTransmission(String transmission) { this.transmission = transmission; }
    public void setFuelType(String fuelType) { this.fuelType = fuelType; }
    public void setMileageKm(int mileageKm) { this.mileageKm = mileageKm; }
    public void setColor(String color) { this.color = color; }
    public void setVin(String vin) { this.vin = vin; }

    public void softDelete() { this.deletedAt = Instant.now(); }
    public boolean isDeleted() { return deletedAt != null; }
}
