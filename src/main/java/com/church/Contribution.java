package com.church;

import java.time.LocalDate;

public class Contribution {

    private int id;
    private Member member;
    private double amount;
    private LocalDate date;
    private String type;

    //Constructor
    public Contribution() {}

    public Contribution(Member member, double amount, LocalDate date, String type) {
        this.member = member;
        this.amount = amount;
        this.date = date;
        this.type = type;
    }

    // ID
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    // Getter
    public Member getMember() {
        return member;
    }

    public double getAmount() {
        return amount;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getType() {
        return type;
    }

    //Setter

    public void setMember(Member member) {
        this.member = member;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public void setType(String type) {
        this.type = type;
    }
}