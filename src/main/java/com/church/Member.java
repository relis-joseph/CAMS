package com.church;

import java.util.HashSet;
import java.util.Set;

public class Member {

    private String name;
    private String email;
    private int id;
    private double monthlyTarget;

    private static int counter = 1;

    private Set<String> attendance = new HashSet<>();


    public Member(String name, String email) {
        this.name = name;
        this.email = email;
        this.id = counter++;
    }

    public Member(String name, String email, int id) {
        this.name = name;
        this.email = email;
        this.id = id;
    }

    public Member() {
        this.id = counter++;
    }


    public boolean hasAttended(String key) {
        return attendance.contains(key);
    }

    public void markPresent(String key) {
        attendance.add(key);
    }

    public void removeAttendance(String key) {
        attendance.remove(key);
    }

    public Set<String> getAttendance() {
        return attendance;
    }


    public String getName() { return name; }
    public String getEmail() { return email; }
    public int getId() { return id; }
    public double getMonthlyTarget() { return monthlyTarget; }


    public void setName(String name) { this.name = name; }
    public void setEmail(String email) { this.email = email; }

    public void setId(int id) { this.id = id; }

    public void setMonthlyTarget(double monthlyTarget) {
        this.monthlyTarget = monthlyTarget;
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Member)) return false;

        Member m = (Member) o;
        return id == m.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }


    @Override
    public String toString() {
        return name;
    }


    public void displayMember() {
        System.out.println("Name: " + name + ", Email: " + email);
    }
}