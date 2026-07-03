package org.arlanto.test;

import org.arlanto.config.AppConfig;
import org.arlanto.model.Event;
import org.arlanto.service.EventService;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class TestDatabase {
    public static void main(String[] args) {

        AnnotationConfigApplicationContext context =
                new AnnotationConfigApplicationContext(AppConfig.class);

        EventService service =
                context.getBean(EventService.class);

        Event event = new Event();

        event.setTitle("Test Event");
        event.setUrl("https://test.com");
        event.setDomain("test.com");
        event.setLanguage("English");
        event.setSourceCountry("India");

        service.save(event);

        System.out.println("Event Saved Successfully!");

        context.close();
    }
}
