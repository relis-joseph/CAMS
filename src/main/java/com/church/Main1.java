/*
package com.church;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Scanner;

public class Main1 {

    static ArrayList<Member> members = new ArrayList<>();
    static ArrayList<Event> events = new ArrayList<>();

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        int choice;
        do {
            System.out.println("\n=== Church Management System ===");
            System.out.println("1. Add Member");
            System.out.println("2. View Members");
            System.out.println("3. Add Event");
            System.out.println("4. View Events");
            System.out.println("5. Record Attendance");
            System.out.println("6. View Attendance");
            System.out.println("7. View Attendance");
            System.out.println("8. Exit");

            choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {
                case 1: addMember(scanner); break;
                case 2: viewMembers(); break;
                case 3: addEvent(scanner); break;
                case 4: viewEvents(); break;
                case 5: recordAttendance(scanner); break;
                case 6: viewAttendance(scanner); break;
                case 7:
                    displayChapter();
                    break;
                case 8:
                    displayChapterInteractive(scanner);
                    break;
                case 9: System.out.println("Goodbye!"); break;
                default: System.out.println("Invalid choice.");
            }

        } while (choice != 5);

        scanner.close();
    }

    public static boolean login(Scanner scanner) {
        String username, password;

        for (int i = 0; i < 3; i++) {
            System.out.print("Username: ");
            username = scanner.nextLine();

            System.out.print("Password: ");
            password = scanner.nextLine();

            if (username.equals("admin") && password.equals("1234")) {
                System.out.println("Login successful!\n");
                return true;
            } else {
                System.out.println("Incorrect login. Attempts left: " + (2 - i));
            }
        }
        return false;
    }

    public static void addMember(Scanner scanner) {
        System.out.print("Enter name: ");
        String name = scanner.nextLine();

        System.out.print("Enter email: ");
        String email = scanner.nextLine();

        members.add(new Member(name, email));
        System.out.println("Member added successfully!");
    }

    public static void viewMembers() {
        System.out.println("\n--- Members ---");
        if (members.isEmpty()) {
            System.out.println("No members found.");
            return;
        }

        for (Member m : members) {
            m.displayMember();
        }
    }

    public static void addEvent(Scanner scanner) {
        System.out.print("Enter event name: ");
        String name = scanner.nextLine();

        System.out.print("Enter date: ");
        String date = scanner.nextLine();

        events.add(new Event(name, date));
        System.out.println("Event added successfully!");
    }

    public static void viewEvents() {
        System.out.println("\n--- Events ---");
        if (events.isEmpty()) {
            System.out.println("No events found.");
            return;
        }

        for (Event e : events) {
            e.displayEvent();
        }
    }

    public static void recordAttendance(Scanner scanner) {
        if (events.isEmpty() || members.isEmpty()) {
            System.out.println("Need at least one event and one member.");
            return;
        }

        // Show events
        System.out.println("\nSelect Event:");
        for (int i = 0; i < events.size(); i++) {
            System.out.println(i + ": ");
            events.get(i).displayEvent();
        }

        int eventIndex = scanner.nextInt();
        scanner.nextLine();

        Event selectedEvent = events.get(eventIndex);

        // Show members
        System.out.println("\nSelect Member:");
        for (int i = 0; i < members.size(); i++) {
            System.out.print(i + ": ");
            members.get(i).displayMember();
        }

        int memberIndex = scanner.nextInt();
        scanner.nextLine();

        Member selectedMember = members.get(memberIndex);

        selectedEvent.addAttendee(selectedMember);

        System.out.println("Attendance recorded!");
    }

    public static void viewAttendance(Scanner scanner) {
        if (events.isEmpty()) {
            System.out.println("No events available.");
            return;
        }

        System.out.println("\nSelect Event:");
        for (int i = 0; i < events.size(); i++) {
            System.out.print(i + ": ");
            events.get(i).displayEvent();
        }

        int eventIndex = scanner.nextInt();
        scanner.nextLine();

        events.get(eventIndex).displayAttendance();
    }

    public static void displayChapter() {
        try {
            ObjectMapper mapper = new ObjectMapper();
            InputStream is = Main.class.getResourceAsStream("/french.json");

            var root = mapper.readTree(is);

            // Get Genesis (Genèse)
            var chapter = root.get("books")
                    .get("Genèse")
                    .get(0); // Chapter 1

            System.out.println("\n=== Genèse Chapter 1 ===");

            for (int i = 0; i < chapter.size(); i++) {
                String verse = chapter.get(i).get(0).get(0).asText();
                System.out.println((i + 1) + ". " + verse);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void displayChapterInteractive(Scanner scanner) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            InputStream is = Main.class.getResourceAsStream("/french.json");

            var root = mapper.readTree(is);

            System.out.print("Enter book name (e.g., Genèse): ");
            String bookName = scanner.nextLine();

            System.out.print("Enter chapter number: ");
            int chapterIndex = scanner.nextInt() - 1;
            scanner.nextLine();

            var chapter = root.get("books")
                    .get(bookName)
                    .get(chapterIndex);

            System.out.println("\n=== " + bookName + " Chapter " + (chapterIndex + 1) + " ===");

            for (int i = 0; i < chapter.size(); i++) {
                String verse = chapter.get(i).get(0).get(0).asText();
                System.out.println((i + 1) + ". " + verse);
            }

        } catch (Exception e) {
            System.out.println("Error reading chapter. Check book name.");
        }
    }
}*/
