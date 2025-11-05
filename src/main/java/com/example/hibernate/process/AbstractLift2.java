package com.example.hibernate.process;

import com.example.hibernate.constants.StringConstants;
import com.example.hibernate.dao.LiftDAO;
import com.example.hibernate.dao.LiftRequestDAO;
import com.example.hibernate.entity.Lift;
import com.example.hibernate.enums.LiftRequestStatus;
import com.example.hibernate.enums.LiftStates;
import com.example.hibernate.exceptions.RequestFloorsOutOfRangeException;
import com.example.hibernate.utility.HibernateUtil;
import com.example.hibernate.entity.LiftRequest;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.*;


// making the class abstract as we cannot create object to abstract class
public abstract class AbstractLift2 implements LiftI {

    public final int liftId;
    public final int minFloor;
    public final int maxFloor;
    private int currentFloor;
    protected LiftStates liftState;
    private int currentCapacity;
    private final int totalCapacity;
    protected long floorTravelTimeMs = 3000;
    protected long boardingTimeMs = 2000;

    // below hashmap will hold pick up floor as key and a list of LiftRequest's
    protected Map<Integer, List<LiftRequest>> pickUpRequests = new HashMap<>();

    // below hashmap will hold drop off floor as key and a list of LiftRequest's
    protected Map<Integer, List<LiftRequest>> activeDropOffRequests = new HashMap<>();

    volatile boolean isLiftRunning = true;

    // getter and setter methods
    @Override
    public int getLiftId() {
        return this.liftId;
    }

    @Override
    public int getMinFloor() {
        return this.minFloor;
    }

    @Override
    public int getMaxFloor() {
        return this.maxFloor;
    }

    @Override
    public int getCurrentFloor() {
        return this.currentFloor;
    }

    protected void setCurrentFloor(int currentFloor) {
        this.currentFloor = currentFloor;
        this.updateDBCurrentFloor();
    }

    @Override
    public int getCurrentCapacity() {
        return this.currentCapacity;
    }

    protected void setCurrentCapacity(int currentCapacity) {
        this.currentCapacity = currentCapacity;
        this.updateDBCurrentCapacity();
    }

    @Override
    public int getTotalCapacity() {
        return this.totalCapacity;
    }

    @Override
    public LiftStates getCurrState() {
        return this.liftState;
    }

    protected void setLiftState(LiftStates liftState) {
        this.liftState = liftState;
        this.updateDBLiftState();
    }

    public long getFloorTravelTimeMs() {
        return this.floorTravelTimeMs;
    }

    protected void setFloorTravelTimeMs(long floorTravelTimeMs) {
        this.floorTravelTimeMs = floorTravelTimeMs;
    }

    public long getBoardingTimeMs() {
        return this.boardingTimeMs;
    }

    protected void setBoardingTimeMs(long boardingTimeMs) {
        this.boardingTimeMs = boardingTimeMs;
    }

    public Map<Integer, List<LiftRequest>> getPickUpRequests() {
        return this.pickUpRequests;
    }

    public Map<Integer, List<LiftRequest>> getActiveDropOffRequests() {
        return this.activeDropOffRequests;
    }

    // assigning initial values wh    en an instance is created for this class
    protected AbstractLift2(int liftId, int minFloor, int maxFloor, int totalCapacity) {
        this.liftId = liftId;
        this.minFloor = minFloor;
        this.maxFloor = maxFloor;
        this.liftState = LiftStates.idle;
        this.currentFloor = 0;
        this.currentCapacity = 0;
        this.totalCapacity = totalCapacity;
    }

    @Override
    public void run() {
        while (isLiftRunning) {
            executeLiftCycle();
        }
    }

    // holds the logic to process requests and handles lift movements
    protected void executeLiftCycle() {
        //Handle pickups if lift is idle
        if (!pickUpRequests.isEmpty() && this.getCurrState() == LiftStates.idle) {
            int nearestFloor = findNearestFloor(pickUpRequests.keySet());
            travelTo(nearestFloor, this::checkForPickUpRequests);
        }

        //Handle drop-offs if no pickups are pending
        if (pickUpRequests.isEmpty() && !activeDropOffRequests.isEmpty() && this.getCurrState() == LiftStates.idle) {
            processPendingDropOffs();
        }

        //Reset to idle if nothing to do
        if (pickUpRequests.isEmpty() && activeDropOffRequests.isEmpty()) {
            this.setLiftState(LiftStates.idle);
        }

        //Delaying the thread for data in Collections(requests Queue or Map) to process
        this.makeLiftThreadWait(200);
    }

    // used by com.example.hibernate.process.LiftManager to make the lift process a request
    // main thread comes till here to process a request
    @Override
    public synchronized void addRequest(LiftRequest newRequest) throws
            RequestFloorsOutOfRangeException {
        if (newRequest.getDropOffFloor() < this.getMinFloor() || newRequest.getPickUpFloor() < this.getMinFloor()
                || newRequest.getDropOffFloor() > this.getMaxFloor() || newRequest.getPickUpFloor() > this.getMaxFloor())
            throw new RequestFloorsOutOfRangeException("Requested lift out of buildings range");
        handleRequest(newRequest);
    }

    // this method will spread a utility.LiftRequest into pickUpRequest and dropOffRequest
    protected void handleRequest(LiftRequest newRequest) {
        // update pickUpRequests
        pickUpRequests
                .computeIfAbsent(newRequest.getPickUpFloor(), k -> new ArrayList<>())
                .add(newRequest);

        // update pendingDropOffRequests

    }

    // if there are any pending activeDropOffRequests this method will process them.
    protected void processPendingDropOffs() {
        while (!activeDropOffRequests.isEmpty()) {
            int nearestFloorToTheLift = findNearestFloor(activeDropOffRequests.keySet());
            travelTo(nearestFloorToTheLift, this::checkForDropOffRequests);
        }
    }

    /* This method is used to get the nearest floor to the lift from requests map
     * (either pickUpRequests map or activeDropOffRequests map)
     */
    protected int findNearestFloor(Set<Integer> floors) {
        return floors.stream()
                .filter(x -> x >= this.getMinFloor() && x <= this.getMaxFloor())//considering only requests within buildings range
                .min(Comparator.comparingInt(x -> Math.abs(x - this.getCurrentFloor())))//terminal operation of stream returns a value in the form of Optional object
//              .get()//we can use .get() method to get the value from the optional object returned by .min operation but can throw NoSuchElementFound exception
                .orElse(-1);//It's safer to use .orElse(valueToReturnIfNoSuchElementFound)
    }

    // used to process requests having a target floor(toFloor)
    public void travelTo(int toFloor, Runnable checkExistingRequests) {
        while (this.getCurrentFloor() != toFloor) {
            if (this.getCurrentFloor() < toFloor) {
                moveUp();
            } else {
                moveDown();
            }
            // check for new requests(if found process them)
            checkForPickUpRequests();
            checkForDropOffRequests();
        }

        // reached floor → drop passengers
        checkExistingRequests.run();
        this.setLiftState(LiftStates.idle);
    }

    // process activeDropOffRequests if any exist in the lift's current floor
    private void checkForDropOffRequests() {
        List<LiftRequest> requests = activeDropOffRequests.get(this.getCurrentFloor());
        if (requests != null) {
            for (LiftRequest request : new ArrayList<>(requests)) {
                removePassengers(request.getPassengerCount());
                System.out.println("Dropping off " + request.getPassengerCount() + " passengers at " + this.getCurrentFloor());
                makeLiftThreadWait(this.getBoardingTimeMs());
                // update request status to completed
                request.setStatus(LiftRequestStatus.completed);
                LiftRequestDAO liftRequestDAO=LiftRequestDAO.getInstance(HibernateUtil.getSessionFactory());
                liftRequestDAO.updateRequestStatus(request.getId(), LiftRequestStatus.completed);

                requests.remove(request);
            }
            if (requests.isEmpty()) activeDropOffRequests.remove(this.getCurrentFloor());
        }
    }

    // process pickUpRequests if any exist in the lift's current floor
    private void checkForPickUpRequests() {
        List<LiftRequest> requests = pickUpRequests.get(currentFloor);
        if (requests != null) {
            for (LiftRequest request : new ArrayList<>(requests)) {
                System.out.println("Picking up " + request.getPassengerCount() + " passengers at " + (currentFloor == 0 ? "G" : currentFloor));
                makeLiftThreadWait(boardingTimeMs);
                // update request status to inProgress
                request.setStatus(LiftRequestStatus.inProgress);
                LiftRequestDAO liftRequestDAO=LiftRequestDAO.getInstance(HibernateUtil.getSessionFactory());
                liftRequestDAO.updateRequestStatus(request.getId(), LiftRequestStatus.inProgress);

                // move to activeDropOffRequests map keyed by dropOffFloor
                if (activeDropOffRequests.containsKey(request.getDropOffFloor())) {
                    activeDropOffRequests.get(request.getDropOffFloor()).add(request);
                } else {
                    List<LiftRequest> tempList = new ArrayList<>();
                    tempList.add(request);
                    activeDropOffRequests.put(request.getDropOffFloor(), tempList);
                }
                requests.remove(request);
            }
            if (requests.isEmpty()) pickUpRequests.remove(currentFloor);
        }
    }

    private void moveUp() {
        makeLiftThreadWait(this.getFloorTravelTimeMs());
        this.setCurrentFloor(this.getCurrentFloor() + 1);
        this.setLiftState(LiftStates.goingUp);
    }

    private void moveDown() {
        makeLiftThreadWait(this.getFloorTravelTimeMs());
        this.setCurrentFloor(this.getCurrentFloor() - 1);
        this.setLiftState(LiftStates.goingDown);
    }

    /* Used to make the thread sleep for some time(replicating time taken
     * for lift to cross a floor, time taken for the passenger to board the lift)
     */
    public void makeLiftThreadWait(long time) {
        try {
            Thread.sleep(time);
        } catch (InterruptedException interruptedException) {
            System.out.println("Thread technical issue");
        }
    }

    public boolean canLiftFit(int passengerCount) {
        return this.getCurrentCapacity() + passengerCount <= this.getTotalCapacity();
    }

    public void stopLift() {
        this.isLiftRunning = false;
    }

    public void addPassengers(int passengerCount) {
        this.setCurrentCapacity(this.getCurrentCapacity() + passengerCount);
    }

    public void removePassengers(int passengerCount) {
        this.setCurrentCapacity(this.getCurrentCapacity() - passengerCount);
    }

    private void updateDBCurrentFloor() {
        try {
            // 1. Use existing DAO to fetch the Lift
            Lift lift = LiftDAO.getInstance().getLiftById(this.getLiftId());
            if (lift == null) {
                System.err.println("Lift not found with ID: " + this.getLiftId());
                return;
            }

            // 2. Update field in the fetched entity
            lift.setCurrentFloor(this.getCurrentFloor());

            // 3. Open a new session to persist the change (no new DAO method needed)
            try (Session session = HibernateUtil.getSessionFactory().openSession()) {
                Transaction tx = session.beginTransaction();
                session.merge(lift); // merge = update existing row
                tx.commit();
            }

        } catch (Exception e) {
            System.out.println(StringConstants.exceptionOccurredPrefixMessage + " 1 " + e.getMessage());
        }
    }

    private void updateDBCurrentCapacity() {
        try {
            // 1. Get the existing Lift entity from DAO
            Lift lift = LiftDAO.getInstance().getLiftById(this.getLiftId());
            if (lift == null) {
                System.err.println("Lift not found with ID: " + this.getLiftId());
                return;
            }

            // 2. Update the current capacity field
            lift.setCurrentCapacity(this.getCurrentCapacity());

            // 3. Save the updated entity using Hibernate (no DAO changes required)
            try (Session session = HibernateUtil.getSessionFactory().openSession()) {
                Transaction tx = session.beginTransaction();
                session.merge(lift); // merge = update existing entity
                tx.commit();
            }

        } catch (Exception e) {
            System.out.println(StringConstants.exceptionOccurredPrefixMessage + " 2 " + e.getMessage());
        }
    }

    private void updateDBLiftState() {
        try {
            LiftDAO liftDAO = LiftDAO.getInstance();

            // Fetch the lift
            Lift lift = liftDAO.getLiftById(this.getLiftId());
            if (lift == null) {
                System.err.println("Lift not found with ID: " + this.getLiftId());
                return;
            }

            // Update the state
            lift.setState(this.getCurrState());

            // Reuse saveLift() logic by merging the entity
            try (Session session = HibernateUtil.getSessionFactory().openSession()) {
                Transaction tx = session.beginTransaction();
                session.merge(lift);   // merge updates the existing record
                tx.commit();
            }

        } catch (Exception e) {
            System.out.println(StringConstants.exceptionOccurredPrefixMessage + " 3 " + e.getMessage());
        }
    }

    @Override
    public String toString() {
        return "lifts.brands.NormalLift " + this.getLiftId() + " is at " + this.getCurrentFloor() + " floor with "
                + this.getCurrentCapacity() + " passengers and current liftState is " + this.getCurrState()
                + " (" + this.getMinFloor() + ", " + this.getMaxFloor() + ", " + this.getTotalCapacity() + ")";
    }
}