package com.church;

import java.time.LocalDate;
import java.time.temporal.WeekFields;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ChurchService {

    //Variable
    private MemberDAO memberDAO = new MemberDAO();
    private EventDAO eventDAO = new EventDAO();
    private NoteDAO noteDAO = new NoteDAO();

    private List<Member> members = new ArrayList<>();
    private List<Event> events = new ArrayList<>();
    private List<Note> notes = new ArrayList<>();

    public ChurchService() {
        members = memberDAO.getAll();
        events = eventDAO.getAll();
        notes = noteDAO.getAll();
    }

    //List
    public List<Member> getMembers() {
        return members;
    }

    //Addmember method
    public void addMember(Member m) {
        if (m == null) return;
        if (m.getName() == null || m.getName().trim().isEmpty()) return;
        memberDAO.save(m);
        members.add(m);
    }

    //Update member
    public void updateMember(Member m, String name, String email) {
        m.setName(name);
        m.setEmail(email);
        memberDAO.update(m);
    }

    //Delete member
    public void deleteMember(Member m) {
        memberDAO.delete(m.getId());
        members.remove(m);
    }

    public List<Event> getEvents() {
        return events;
    }

    //Addevent
    public void addEvent(Event e) {
        eventDAO.save(e);
        events.add(e);
    }

    //Updatevent
    public void updateEvent(Event e, String name, String date) {
        e.setName(name);
        e.setDate(date);
        eventDAO.update(e);
    }

    //Deleteevent
    public void deleteEvent(Event e) {
        eventDAO.delete(e.getId());
        events.remove(e);
    }

    //Create weekly event
    public Event findOrCreateWeeklyEvent(int week) {

        WeekFields weekFields = WeekFields.of(Locale.getDefault());

        int currentMonth = LocalDate.now().getMonthValue();
        int currentYear = LocalDate.now().getYear();

        for (Event e : events) { // ✅ USE CACHE
            try {
                LocalDate date = LocalDate.parse(e.getDate());

                if (date.getMonthValue() == currentMonth &&
                        date.getYear() == currentYear &&
                        date.get(weekFields.weekOfMonth()) == week) {

                    return e;
                }

            } catch (Exception ignored) {}
        }

        LocalDate date = LocalDate.of(currentYear, currentMonth, 1)
                .plusWeeks(week - 1);

        Event newEvent = new Event("Week " + week, date.toString());

        addEvent(newEvent); // adds to DB + cache

        return newEvent;
    }
 }