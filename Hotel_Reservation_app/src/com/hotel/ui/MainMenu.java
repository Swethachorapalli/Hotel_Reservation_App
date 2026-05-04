package com.hotel.ui;

import com.hotel.api.HotelResource;
import com.hotel.model.IRoom;
import com.hotel.model.Reservation;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Collection;
import java.util.Date;
import java.util.Scanner;

public class MainMenu {
    private static final HotelResource hotelResource = HotelResource.getInstance();

    public static void mainMenu() {
        Scanner scanner = new Scanner(System.in);
        boolean keepRunning = true;

        while (keepRunning) {
            try {
                System.out.println("\nMain Menu");
                System.out.println("----------------------------------------");
                System.out.println("1. Find and reserve a room");
                System.out.println("2. See my reservations");
                System.out.println("3. Create an account");
                System.out.println("4. Admin");
                System.out.println("5. Exit");
                System.out.println("----------------------------------------");
                System.out.println("Please select a number for the menu option:");

                int selection = Integer.parseInt(scanner.nextLine());

                switch (selection) {
                    case 1:
                        findAndReserveRoom(scanner);
                        break;
                    case 2:
                        seeMyReservations(scanner);
                        break;
                    case 3:
                        createAccount(scanner);
                        break;
                    case 4:
                        keepRunning = false;
                        AdminMenu.adminMenu();
                        break;
                    case 5:
                        keepRunning = false;
                        System.out.println("Exiting application.");
                        System.exit(0);
                        break;
                    default:
                        System.out.println("Please enter a valid number between 1 and 5.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number.");
            }
        }
    }

    private static void findAndReserveRoom(Scanner scanner) {
        SimpleDateFormat formatter = new SimpleDateFormat("MM/dd/yyyy");
        formatter.setLenient(false);
        Date today = null;
        try {
            today = formatter.parse(formatter.format(new Date()));
        } catch (ParseException e) {
        }

        Date checkInDate = null;
        while (checkInDate == null) {
            System.out.println("Enter Check-In Date mm/dd/yyyy example 02/01/2020");
            try {
                checkInDate = formatter.parse(scanner.nextLine());
                if (today != null && checkInDate.before(today)) {
                    System.out.println("Reservations cannot be made in the past.");
                    checkInDate = null;
                }
            } catch (ParseException e) {
                System.out.println("the date format is not correct and please enter the date in correct format");
            }
        }

        Date checkOutDate = null;
        while (checkOutDate == null) {
            System.out.println("Enter Check-Out Date mm/dd/yyyy example 02/21/2020");
            try {
                checkOutDate = formatter.parse(scanner.nextLine());
            } catch (ParseException e) {
                System.out.println("the date format is not correct and please enter the date in correct format");
            }
        }

        if (checkInDate.after(checkOutDate) || checkInDate.equals(checkOutDate)) {
            System.out.println("Check-out date must be strictly after check-in date (at least one day long).");
            return;
        }

        int filterChoice = 1;
        System.out.println("Would you like to search for:\n1. All Rooms\n2. Paid Rooms Only\n3. Free Rooms Only");
        try {
            filterChoice = Integer.parseInt(scanner.nextLine());
            if (filterChoice < 1 || filterChoice > 3)
                filterChoice = 1;
        } catch (NumberFormatException e) {
            System.out.println("Invalid selection. Defaulting to All Rooms.");
        }

        Collection<IRoom> availableRooms = hotelResource.findARoom(checkInDate, checkOutDate);
        availableRooms = filterRooms(availableRooms, filterChoice);
        boolean isRecommended = false;

        if (availableRooms.isEmpty()) {
            System.out.println("No rooms available for the selected dates.");

            int addDays = 7;
            System.out.println(
                    "How many days out should we search for recommended rooms? (Enter a number, default is 7)");
            String daysInput = scanner.nextLine();
            if (!daysInput.trim().isEmpty()) {
                try {
                    addDays = Integer.parseInt(daysInput);
                } catch (NumberFormatException e) {
                    System.out.println("Invalid number. Defaulting to 7 days.");
                }
            }

            System.out.println("Searching for recommended rooms (+" + addDays + " days)...");
            availableRooms = hotelResource.findRecommendedRooms(checkInDate, checkOutDate, addDays);
            availableRooms = filterRooms(availableRooms, filterChoice);
            if (availableRooms.isEmpty()) {
                System.out.println("No recommended rooms found.");
                return;
            }
            isRecommended = true;
            checkInDate = hotelResource.addDays(checkInDate, addDays);
            checkOutDate = hotelResource.addDays(checkOutDate, addDays);
            System.out.println(
                    "Recommended Dates: " + formatter.format(checkInDate) + " to " + formatter.format(checkOutDate));
        }

        System.out.println("Available Rooms:");
        for (IRoom room : availableRooms) {
            System.out.println(room);
        }

        String bookAnswer = "";
        while (!"y".equalsIgnoreCase(bookAnswer) && !"n".equalsIgnoreCase(bookAnswer)) {
            System.out.println("Would you like to book a room? y/n");
            bookAnswer = scanner.nextLine();
            if (!"y".equalsIgnoreCase(bookAnswer) && !"n".equalsIgnoreCase(bookAnswer)) {
                System.out.println("Please enter Y (Yes) or N (No)");
            }
        }

        if ("y".equalsIgnoreCase(bookAnswer)) {
            String accountAnswer = "";
            while (!"y".equalsIgnoreCase(accountAnswer) && !"n".equalsIgnoreCase(accountAnswer)) {
                System.out.println("Do you have an account with us? y/n");
                accountAnswer = scanner.nextLine();
                if (!"y".equalsIgnoreCase(accountAnswer) && !"n".equalsIgnoreCase(accountAnswer)) {
                    System.out.println("Please enter Y (Yes) or N (No)");
                }
            }

            if ("y".equalsIgnoreCase(accountAnswer)) {
                System.out.println("Enter Email format: a@domain.com");
                String email = scanner.nextLine();
                if (hotelResource.getCustomer(email) == null) {
                    System.out.println("Customer not found. You may need to create a new account.");
                    return;
                }

                System.out.println("What room number would you like to reserve?");
                String roomNumber = scanner.nextLine();
                IRoom room = hotelResource.getRoom(roomNumber);
                if (room != null && availableRooms.contains(room)) {
                    Reservation reservation = hotelResource.bookARoom(email, room, checkInDate, checkOutDate);
                    System.out.println("Reservation successful!");
                    System.out.println(reservation);
                } else {
                    System.out.println("Invalid room number or room not available for booking.");
                }
            } else {
                System.out.println("Please create an account first from the main menu.");
            }
        }
    }

    private static void seeMyReservations(Scanner scanner) {
        System.out.println("Enter your Email format: a@domain.com");
        String email = scanner.nextLine();
        Collection<Reservation> reservations = hotelResource.getCustomersReservations(email);
        if (reservations == null || reservations.isEmpty()) {
            System.out.println("No reservations found for this email.");
        } else {
            for (Reservation reservation : reservations) {
                System.out.println(reservation + "\n");
            }
        }
    }

    private static void createAccount(Scanner scanner) {
        boolean accountCreated = false;
        while (!accountCreated) {
            System.out.println("Enter Email format: a@domain.com");
            String email = scanner.nextLine();
            System.out.println("First Name:");
            String firstName = scanner.nextLine();
            System.out.println("Last Name:");
            String lastName = scanner.nextLine();

            try {
                hotelResource.createACustomer(email, firstName, lastName);
                System.out.println("Account created successfully!");
                accountCreated = true;
            } catch (IllegalArgumentException ex) {
                System.out.println(ex.getLocalizedMessage());
                System.out.println("Please try again.\n");
            }
        }
    }

    private static Collection<IRoom> filterRooms(Collection<IRoom> rooms, int filterChoice) {
        if (filterChoice == 1)
            return rooms;
        Collection<IRoom> filtered = new java.util.LinkedList<>();
        for (IRoom room : rooms) {
            if (filterChoice == 2 && !room.isFree()) {
                filtered.add(room);
            } else if (filterChoice == 3 && room.isFree()) {
                filtered.add(room);
            }
        }
        return filtered;
    }
}
