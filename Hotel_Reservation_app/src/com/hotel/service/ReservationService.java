package com.hotel.service;

import com.hotel.model.Customer;
import com.hotel.model.IRoom;
import com.hotel.model.Reservation;

import java.util.*;

public class ReservationService {
    private static final ReservationService INSTANCE = new ReservationService();
    private final Map<String, IRoom> rooms = new HashMap<>();
    private final Map<String, Collection<Reservation>> reservations = new HashMap<>();

    private ReservationService() {}

    public static ReservationService getInstance() {
        return INSTANCE;
    }

    public void addRoom(IRoom room) {
        rooms.put(room.getRoomNumber(), room);
    }

    public IRoom getARoom(String roomId) {
        return rooms.get(roomId);
    }

    public Collection<IRoom> getAllRooms() {
        return rooms.values();
    }

    public Reservation reserveARoom(Customer customer, IRoom room, Date checkInDate, Date checkOutDate) {
        Collection<IRoom> availableRooms = findAvailableRooms(checkInDate, checkOutDate);
        if (!availableRooms.contains(room)) {
            throw new IllegalArgumentException("Error: Room is already reserved for those dates.");
        }

        Reservation reservation = new Reservation(customer, room, checkInDate, checkOutDate);
        Collection<Reservation> customerReservations = getCustomersReservation(customer);

        if (customerReservations == null) {
            customerReservations = new LinkedList<>();
        }

        customerReservations.add(reservation);
        reservations.put(customer.getEmail(), customerReservations);

        return reservation;
    }

    public Collection<IRoom> findRooms(Date checkInDate, Date checkOutDate) {
        Collection<IRoom> availableRooms = findAvailableRooms(checkInDate, checkOutDate);
        return availableRooms;
    }

    public Collection<IRoom> findRecommendedRooms(Date checkInDate, Date checkOutDate, int days) {
        return findAvailableRooms(addDays(checkInDate, days), addDays(checkOutDate, days));
    }

    public Date addDays(Date date, int days) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.add(Calendar.DATE, days);
        return calendar.getTime();
    }

    private Collection<IRoom> findAvailableRooms(Date checkInDate, Date checkOutDate) {
        Collection<IRoom> availableRooms = new LinkedList<>();

        for (IRoom room : rooms.values()) {
            boolean isRoomAvailable = true;

            for (Collection<Reservation> customerReservations : reservations.values()) {
                for (Reservation reservation : customerReservations) {
                    if (reservation.getRoom().equals(room)) {
                        // Check for overlapping dates
                        // A room is overlapping if checkInDate < reservation.checkOutDate AND checkOutDate > reservation.checkInDate
                        if (checkInDate.before(reservation.getCheckOutDate()) && checkOutDate.after(reservation.getCheckInDate())) {
                            isRoomAvailable = false;
                            break;
                        }
                    }
                }
                if (!isRoomAvailable) {
                    break;
                }
            }

            if (isRoomAvailable) {
                availableRooms.add(room);
            }
        }

        return availableRooms;
    }

    public Collection<Reservation> getCustomersReservation(Customer customer) {
        return reservations.get(customer.getEmail());
    }

    public void printAllReservations() {
        Collection<Reservation> allReservations = getAllReservations();

        if (allReservations.isEmpty()) {
            System.out.println("No reservations found.");
        } else {
            for (Reservation reservation : allReservations) {
                System.out.println(reservation + "\n");
            }
        }
    }

    private Collection<Reservation> getAllReservations() {
        Collection<Reservation> allReservations = new LinkedList<>();
        for (Collection<Reservation> customerReservations : reservations.values()) {
            allReservations.addAll(customerReservations);
        }
        return allReservations;
    }
}
