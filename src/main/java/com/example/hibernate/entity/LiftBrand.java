package com.example.hibernate.entity;

import jakarta.persistence.*;

import java.util.List;

@Entity
@Table(name = "lift_brands")
public class LiftBrand {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "brand")
    private String brand;

    @Column(name = "floor_travel_time_ms")
    private long floorTravelTimeMs;

    @Column(name = "boarding_time_ms")
    private long boardingTimeMs;

    @Column(name = "total_capacity_limit")
    private int totalCapacityLimit;

    @OneToMany(mappedBy = "brand", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Lift> lifts;

    public LiftBrand(){}

    public LiftBrand(String brand, long floorTravelTimeMs, long boardingTimeMs, int totalCapacityLimit){
        this.brand=brand;
        this.floorTravelTimeMs=floorTravelTimeMs;
        this.boardingTimeMs=boardingTimeMs;
        this.totalCapacityLimit=totalCapacityLimit;
    }

    //getter methods
    public int getId(){
        return this.id;
    }

    public String getBrand() {
        return this.brand;
    }

    public long getFloorTravelTimeMs(){
        return this.floorTravelTimeMs;
    }

    public long getBoardingTimeMs(){
        return this.boardingTimeMs;
    }

    public int getTotalCapacityLimit(){
        return this.totalCapacityLimit;
    }
}
