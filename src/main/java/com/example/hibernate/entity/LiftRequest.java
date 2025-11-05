package com.example.hibernate.entity;

import com.example.hibernate.dao.LiftDAO;
import com.example.hibernate.enums.LiftRequestStatus;
import jakarta.persistence.*;

@Entity
@Table(name = "lift_requests")
public class LiftRequest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @ManyToOne
    @JoinColumn(name = "lift_id")
    private Lift lift;

    @Column(name = "pick_up_floor")
    private int pickUpFloor;

    @Column(name = "drop_off_floor")
    private int dropOffFloor;

    @Column(name = "passenger_count")
    private int passengerCount;

    @Column(name = "status", length = 20)
    private LiftRequestStatus status;

    public LiftRequest(){}

    public LiftRequest(Lift lift, int pickUpFloor, int dropOffFloor, int passengerCount){
        this.lift=lift;
        this.pickUpFloor=pickUpFloor;
        this.dropOffFloor=dropOffFloor;
        this.passengerCount=passengerCount;
        this.status=LiftRequestStatus.pending;
    }

    public LiftRequest(int liftId, int pickUpFloor, int dropOffFloor, int passengerCount){
        LiftDAO liftDAO = LiftDAO.getInstance();

        this.lift= liftDAO.getLiftById(liftId);
        this.pickUpFloor=pickUpFloor;
        this.dropOffFloor=dropOffFloor;
        this.passengerCount=passengerCount;
        this.status=LiftRequestStatus.pending;
    }

    //getters and setters
    public int getId(){
        return this.id;
    }

    public int getPickUpFloor(){
        return this.pickUpFloor;
    }

    public int getDropOffFloor(){
        return this.dropOffFloor;
    }

    public int getPassengerCount(){
        return this.passengerCount;
    }

    public LiftRequestStatus getStatus(){
        return this.status;
    }

    public void setStatus(LiftRequestStatus status){
        this.status=status;
    }
}
