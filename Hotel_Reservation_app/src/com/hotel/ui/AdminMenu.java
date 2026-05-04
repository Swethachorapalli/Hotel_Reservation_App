package com.hotel.ui;

import com.hotel.api.AdminResource;
import com.hotel.model.Customer;
import com.hotel.model.IRoom;
import com.hotel.model.Room;
import com.hotel.model.FreeRoom;
import com.hotel.model.RoomType;

import java.util.Collection;
import java.util.Collections;
import java.util.Scanner;

public class AdminMenu {
    private static final AdminResource adminResource = AdminResource.getInstance();

    public static void adminMenu() {
        Scanner scanner = new Scanner(System.in);
        boolean keepRunning = true;

        while (keepRunning) {
            try {
                System.out.println("\nAdmin Menu");
                System.out.println("----------------------------------------");
                System.out.println("1. See all Customers");
                System.out.println("2. See all Rooms");
                System.out.println("3. See all Reservations");
                System.out.println("4. Add a Room");
                System.out.println("5. Back to Main Menu");
                System.out.println("6. Add Test Data");
                System.out.println("----------------------------------------");
                System.out.println("Please select a number for the menu option:");

                int selection = Integer.parseInt(scanner.nextLine());

                switch (selection) {
                    case 1:
                        displayAllCustomers();
                        break;
                    case 2:
                        displayAllRooms();
                        break;
                    case 3:
                        adminResource.displayAllReservations();
                        break;
                    case 4:
                        addRoom(scanner);
                        break;
                    case 5:
                        keepRunning = false;
                        MainMenu.mainMenu();
                        break;
                    case 6:
                        adminResource.populateTestData();
                        System.out.println("Test data added successfully.");
                        break;
                    default:
                        System.out.println("Please enter a valid number between 1 and 6.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number.");
            }
        }
    }

    private static void displayAllCustomers() {
        Collection<Customer> customers = adminResource.getAllCustomers();
        if (customers.isEmpty()) {
            System.out.println("No customers found.");
        } else {
            for (Customer customer : customers) {
                System.out.println(customer);
            }
        }
    }

    private static void displayAllRooms() {
        Collection<IRoom> rooms = adminResource.getAllRooms();
        if (rooms.isEmpty()) {
            System.out.println("No rooms found.");
        } else {
            for (IRoom room : rooms) {
                System.out.println(room);
            }
        }
    }

    private static void addRoom(Scanner scanner) {
        String roomNumber = "";
        while (roomNumber.trim().isEmpty()) {
            System.out.println("Enter room number:");
            roomNumber = scanner.nextLine();
            if (roomNumber.trim().isEmpty()) {
                System.out.println("Room number cannot be empty.");
            } else {
                Collection<IRoom> existingRooms = adminResource.getAllRooms();
                boolean exists = false;
                for (IRoom r : existingRooms) {
                    if (r.getRoomNumber().equals(roomNumber)) {
                        exists = true;
                        break;
                    }
                }
                if (exists) {
                    System.out.println("Room number already exists. Please enter a unique room number.");
                    roomNumber = "";
                }
            }
        }

        double price = -1.0;
        while (price < 0) {
            System.out.println("Enter price per night:");
            try {
                price = Double.parseDouble(scanner.nextLine());
                if (price < 0) {
                    System.out.println("Price cannot be negative.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid price format. Please enter a valid numeric price.");
                price = -1.0;
            }
        }

        RoomType roomType = null;
        while (roomType == null) {
            System.out.println("Enter room type: 1 for Single, 2 for Double");
            try {
                int typeSelection = Integer.parseInt(scanner.nextLine());
                if (typeSelection == 1) {
                    roomType = RoomType.SINGLE;
                } else if (typeSelection == 2) {
                    roomType = RoomType.DOUBLE;
                } else {
                    System.out.println("Invalid selection. Please enter 1 or 2.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter 1 or 2.");
            }
        }

        IRoom room;
        if (price == 0.0) {
            room = new FreeRoom(roomNumber, roomType);
        } else {
            room = new Room(roomNumber, price, roomType);
        }

        adminResource.addRoom(Collections.singletonList(room));
        System.out.println("Room added successfully!");
    }
}
