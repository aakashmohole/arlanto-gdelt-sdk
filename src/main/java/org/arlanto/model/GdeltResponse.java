package org.arlanto.model;

import java.util.List;

public class GdeltResponse {
    private List<Event> events = new java.util.ArrayList<>();

    public List<Event> getEvents() {
        return events;
    }

    public void setEvents(List<Event> events) {
        this.events = events;
    }
}
