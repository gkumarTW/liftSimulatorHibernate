package com.example.hibernate.entity;

import jakarta.persistence.*;

import java.util.List;

@Entity
@Table(name = "buildings")
public class Building {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "min_floor")
    private int minFloor;

    @Column(name = "max_floor")
    private int maxFloor;

    @Column(name = "no_of_lifts")
    private int noOfLifts;

    @OneToMany(mappedBy = "building", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Lift> lifts;

    public Building(){}

    public Building(int minFloor, int maxFloor, int noOfLifts){
        this.minFloor=minFloor;
        this.maxFloor=maxFloor;
        this.noOfLifts=noOfLifts;
    }

    public int getMaxFloor(){
        return this.maxFloor;
    }

    public void setNoOfLifts(int noOfLifts){
        this.noOfLifts=noOfLifts;
    }
}
