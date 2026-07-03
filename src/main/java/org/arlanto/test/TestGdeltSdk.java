package org.arlanto.test;

import org.arlanto.config.AppConfig;
import org.arlanto.model.MonitoringRequest;
import org.arlanto.service.MonitoringService;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import java.util.List;

public class TestGdeltSdk {

    public static void main(String[] args) {
        // =========================================================================
        // CONFIGURATION SECTION: CHANGE COORDINATES / REGION HERE TO TEST
        // =========================================================================
        
        // Example 1: Mumbai, India (Region = "India")
        // double latitude = 19.0760;
        // double longitude = 72.8777;
        // String region = "India";
        
        // Example 2: London, United Kingdom (Region = null -> geocodes to "London")
        // double latitude = 51.5074;
        // double longitude = -0.1278;
        // String region = null;
        
        // Example 3: Paris, France (Region = "Paris" -> validates coordinates match Paris)
        // double latitude = 48.8566;
        // double longitude = 2.3522;
        // String region = "Paris";
        
        // Example 4: New York, USA (Region = null -> geocodes to "New York")
        // double latitude = 40.7128;
        // double longitude = -74.0060;
        // String region = null;

        double latitude = 48.8566;
        double longitude = 2.3522;
        String region = null;
        int radius = 50;

        // =========================================================================

        System.out.println("--- Starting GDELT SDK Verification Context ---");
        AnnotationConfigApplicationContext context =
                new AnnotationConfigApplicationContext(AppConfig.class);

        MonitoringService monitoringService = context.getBean(MonitoringService.class);

        MonitoringRequest request = new MonitoringRequest();
        request.setRegion(region);
        request.setLatitude(latitude);
        request.setLongitude(longitude);
        request.setRadius(radius);

        System.out.println("Starting background monitoring job asynchronously...");
        String jobId = monitoringService.startMonitoring(request);
        System.out.println("Job started successfully. Job ID: " + jobId);

        // Sleep for 40 seconds to allow the background task to poll and store events in the database
        System.out.println("Waiting 40 seconds for the first polling task to complete...");
        try {
            Thread.sleep(40000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        System.out.println("Stopping background monitoring job...");
        monitoringService.stopMonitoring(jobId);
        System.out.println("Job stopped successfully.");

        System.out.println("--- Querying Database for Saved Events ---");
        EntityManagerFactory emf = context.getBean(EntityManagerFactory.class);
        EntityManager em = emf.createEntityManager();
        try {
            long eventCount = em.createQuery("SELECT COUNT(e) FROM EventEntity e", Long.class).getSingleResult();
            System.out.println("Total Events saved in DB: " + eventCount);
            
            List<org.arlanto.entity.EventEntity> events = em.createQuery("FROM EventEntity", org.arlanto.entity.EventEntity.class)
                    .setMaxResults(5)
                    .getResultList();
            
            System.out.println("Top 5 events in DB:");
            for (org.arlanto.entity.EventEntity event : events) {
                System.out.println("- " + event.getTitle() + " (" + event.getUrl() + ")");
            }
        } finally {
            em.close();
        }

        context.close();
        System.out.println("--- Test execution completed successfully! ---");
    }
}
