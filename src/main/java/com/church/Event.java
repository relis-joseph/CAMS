package com.church;

import java.util.ArrayList;
import java.util.List;

public class Event {

    //Variable
    private int id; // ✅ REQUIRED for DB
    private String name;
    private String date;

    private List<Member> attendees = new ArrayList<>();

    //Constructor
    public Event(String name, String date) {
        this.name = name;
        this.date = date;
    }

    //Getter
    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDate() {
        return date;
    }

    public List<Member> getAttendees() {
        return attendees;
    }

    //Setter
    public void setId(int id) { // ✅ FIX YOUR ERROR
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setDate(String date) {
        this.date = date;
    }

    //Attendance
    public void addAttendee(Member m) {
        if (!attendees.contains(m)) {
            attendees.add(m);
        }
    }

    @Override
    public String toString() {
        return name + " (" + date + ")";
    }

    public void displayAttendance() {
        System.out.println("Attendance for " + name + ":");

        if (attendees.isEmpty()) {
            System.out.println("No attendees recorded.");
            return;
        }

        for (Member m : attendees) {
            m.displayMember();
        }
    }

    public void setAttendees(List<Member> attendees) {
        this.attendees = attendees;
    }

    public void displayEvent() {
        System.out.println("Event: " + name + ", Date: " + date);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Event)) return false;
        Event event = (Event) o;
        return id == event.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}