package at.hochschule.burgenland.bswe.algo.model;

import java.time.LocalTime;

public record Flight(int id, String origin, String destination, String airline, String flightNumber, int duration, double price, LocalTime departureTime) {
}
