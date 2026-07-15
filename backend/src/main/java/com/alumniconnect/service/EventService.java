package com.alumniconnect.service;

import com.alumniconnect.entity.Event;
import com.alumniconnect.repository.EventRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class EventService {

    private final EventRepository eventRepository;

    public EventService(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    public List<Event> getAllEvents() {
        return eventRepository.findAllByOrderByCreatedAtDesc();
    }

    public Event createEvent(String title, String description, String eventType, String date, String location) {
        Event event = new Event();
        event.setTitle(title);
        event.setDescription(description);
        event.setEventType(eventType);
        event.setDate(date);
        event.setLocation(location);
        return eventRepository.save(event);
    }
}
