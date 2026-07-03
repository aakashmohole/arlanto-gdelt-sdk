package org.arlanto;

import org.arlanto.client.GdeltClient;
import org.arlanto.config.AppConfig;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {
        AnnotationConfigApplicationContext context =
                new AnnotationConfigApplicationContext(AppConfig.class);

        System.out.println("Spring Started Successfully!");
        System.out.println("Database Connected!");

        GdeltClient client = context.getBean(GdeltClient.class);

        System.out.println(client.getClass().getName());

        context.close();
    }
}