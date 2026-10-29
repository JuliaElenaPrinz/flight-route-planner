package at.hochschule.burgenland.bswe.algo.model;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class Route {

    private static final int MINUTES_PER_DAY = 24 * 60;
    private static final int MIN_TRANSFER_MINUTES = 20;

    private final int id;

    private final List<Flight> flights;

    public Route(int id, List<Flight> flights) {
        this.id = id;
        if (flights == null || flights.isEmpty()) {
            throw new IllegalArgumentException("a route needs at least one flight");
        }
        // Kopie, damit die Liste von außen nicht verändert werden kann
        this.flights = new ArrayList<>(flights);
    }

    public int getId() {
        return id;
    }

    public List<Flight> getFlights() {
        return new ArrayList<>(flights);
    }

    public double getTotalPrice() {
        double totalPrice = 0;
        for (Flight flight : flights) {
            totalPrice += flight.price();
        }
        return totalPrice;
    }

    // Dauer vom ersten Abflug bis zur letzten Ankunft, inkl. Wartezeiten beim Umsteigen
    public int getTotalDuration() {
        int totalDuration = flights.get(0).duration();

        for (int i = 1; i < flights.size(); i++) {
            Flight previousFlight = flights.get(i - 1);
            Flight nextFlight = flights.get(i);

            totalDuration += getWaitingTime(previousFlight, nextFlight);
            totalDuration += nextFlight.duration();
        }
        return totalDuration;
    }

    public int getStopovers() {
        return flights.size() - 1;
    }

    // Wartezeit zwischen Ankunft und nächstem Abflug (Flüge gehen täglich)
    private int getWaitingTime(Flight previousFlight, Flight nextFlight) {
        int arrival = toMinutes(previousFlight.departureTime()) + previousFlight.duration();
        int nextDeparture = toMinutes(nextFlight.departureTime());

        // Uhrzeiten gelten jeden Tag, darum modulo einen Tag
        int waitingTime = (nextDeparture - arrival) % MINUTES_PER_DAY;
        if (waitingTime < 0) {
            waitingTime += MINUTES_PER_DAY;
        }

        // unter 20 Minuten geht sich der Umstieg nicht aus -> Flug am nächsten Tag
        if (waitingTime < MIN_TRANSFER_MINUTES) {
            waitingTime += MINUTES_PER_DAY;
        }
        return waitingTime;
    }

    private int toMinutes(LocalTime time) {
        return time.getHour() * 60 + time.getMinute();
    }
}
