package com.example.hibernate.entity;

import com.example.hibernate.enums.LiftStates;
import com.example.hibernate.exceptions.DBException;
import jakarta.persistence.*;

import java.util.List;

@Entity
@Table(name = "lifts")
public class Lift {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @ManyToOne
    @JoinColumn(name = "building_id")
    private Building building;

    @Column(name = "min_floor")
    private int minFloor;

    @Column(name = "max_floor")
    private int maxFloor;

    @Column(name = "current_floor")
    private int currentFloor;

    @Column(name = "current_capacity")
    private int currentCapacity;

    @Column(name = "max_capacity")
    private int maxCapacity;

    private LiftStates state;

    @ManyToOne
    @JoinColumn(name = "brand_id")
    private LiftBrand brand;

    @OneToMany(mappedBy = "lift", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<LiftRequest> liftRequests;

    public Lift(){}

    public Lift(Building building, int minFloor, int maxFloor, int maxCapacity, LiftBrand brand, LiftStates state){
        if(maxCapacity>brand.getTotalCapacityLimit()){
            throw new DBException("Lift capacity exceeds its corresponding brand capacity");
        }
        this.minFloor=minFloor;
        this.maxFloor=maxFloor;
        this.currentFloor=0;
        this.currentCapacity=0;
        this.maxCapacity=maxCapacity;
        this.state=state;
        this.brand=brand;
    }

    public void setCurrentFloor(int currentFloor){
        this.currentFloor=currentFloor;
    }

    public void setCurrentCapacity(int currentCapacity){
        this.currentCapacity=currentCapacity;
    }

    public void setState(LiftStates state){
        this.state=state;
    }
}
