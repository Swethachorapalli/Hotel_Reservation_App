package com.hotel.api;

import com.hotel.model.Customer;
import com.hotel.model.IRoom;
import com.hotel.model.Room;
import com.hotel.model.FreeRoom;
import com.hotel.model.RoomType;
import com.hotel.service.CustomerService;
import com.hotel.service.ReservationService;

import java.util.Collection;
import java.util.List;
import java.util.Date;
import java.util.Calendar;

public class AdminResource {
    private static final AdminResource INSTANCE = new AdminResource();
    private final CustomerService customerService = CustomerService.getInstance();
    private final ReservationService reservationService = ReservationService.getInstance();

    private AdminResource() {}

    public static AdminResource getInstance() {
        return INSTANCE;
    }

    public Customer getCustomer(String email) {
        return customerService.getCustomer(email);
    }

    public void addRoom(List<IRoom> rooms) {
        for (IRoom room : rooms) {
            reservationService.addRoom(room);
        }
    }

    public Collection<IRoom> getAllRooms() {
        return reservationService.getAllRooms();
    }

    public Collection<Customer> getAllCustomers() {
        return customerService.getAllCustomers();
    }

    public void displayAllReservations() {
        reservationService.printAllReservations();
    }

    public void populateTestData() {
        customerService.addCustomer("krish@domain.com", "Krish", "Sannidhi");
        customerService.addCustomer("swathi@domain.com", "Swathi", "Chitturi");
        
        IRoom room1 = new Room("101", 150.0, RoomType.SINGLE);
        IRoom room2 = new Room("102", 200.0, RoomType.DOUBLE);
        IRoom room3 = new FreeRoom("201", RoomType.SINGLE);
        IRoom room4 = new FreeRoom("202", RoomType.DOUBLE);
        
        reservationService.addRoom(room1);
        reservationService.addRoom(room2);
        reservationService.addRoom(room3);
        reservationService.addRoom(room4);
        
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        calendar.add(Calendar.DATE, 5); // 5 days from now
        Date checkIn = calendar.getTime();
        calendar.add(Calendar.DATE, 3); // 8 days from now
        Date checkOut = calendar.getTime();
        
        Customer customer = customerService.getCustomer("krish@domain.com");
        try {
            reservationService.reserveARoom(customer, room1, checkIn, checkOut);
        } catch (IllegalArgumentException e) {
            // Test reservation already exists for these dates
        }
    }
}
