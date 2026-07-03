package org.arlanto.test;

import org.arlanto.client.GdeltClient;
import org.arlanto.config.AppConfig;
import org.arlanto.model.GdeltRequest;
import org.arlanto.model.GdeltResponse;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class TestClient {

    public static void main(String[] args) {

        AnnotationConfigApplicationContext context =
                new AnnotationConfigApplicationContext(AppConfig.class);

        GdeltClient client = context.getBean(GdeltClient.class);

        GdeltRequest request = new GdeltRequest();

        request.setRegion(null);
        request.setLatitude(19.0760);
        request.setLongitude(72.8777);
        request.setRadius(50);

        GdeltResponse response =
                client.fetchEvents(request);

        System.out.println("Events : "
                + response.getEvents().size());

        response.getEvents()
                .stream()
                .limit(5)
                .forEach(e ->
                        System.out.println(e.getTitle()));

        context.close();
    }
}
