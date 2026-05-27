package dev.carmej.sanrafael.core.service;

import dev.carmej.sanrafael.core.dto.ReportDTO;
import dev.carmej.sanrafael.core.entity.Product;
import dev.carmej.sanrafael.core.entity.Report;
import dev.carmej.sanrafael.core.port.HealthReportGateway;
import dev.carmej.sanrafael.core.port.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.Calendar;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@Service
public class StatusRequestService {

    private final ProductRepository productRepository;
    private final HealthReportGateway healthReportGateway;

    public StatusRequestService(ProductRepository productRepository, HealthReportGateway healthReportGateway) {
        this.productRepository = productRepository;
        this.healthReportGateway = healthReportGateway;

        // Calcular cuántos segundos faltan hasta la próxima medianoche
        Calendar manana = Calendar.getInstance();
        manana.add(Calendar.DAY_OF_YEAR, 1);
        manana.set(Calendar.HOUR_OF_DAY, 0);
        manana.set(Calendar.MINUTE, 0);
        manana.set(Calendar.SECOND, 0);
        manana.set(Calendar.MILLISECOND, 0);
        long segundosHastaMedianoche = (manana.getTimeInMillis() - System.currentTimeMillis()) / 1000;

        // Igual que el Beeper: programar la tarea con un delay inicial y repetirla cada 24h
        Runnable tarea = new Runnable() {
            @Override
            public void run() {
                requestStatusOfAllProducts();
            }
        };

        ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
        scheduler.scheduleAtFixedRate(tarea, segundosHastaMedianoche, 24 * 60 * 60, TimeUnit.SECONDS);
    }

    public void requestStatusOfAllProducts() {
        for (Product product : productRepository.findAllProducts()) {
            ReportDTO dto = healthReportGateway.getHealthReport(product.healthURL());
            Report report = new Report(
                    UUID.randomUUID().toString(),
                    dto.date(),
                    dto.events(),
                    dto.ramUsagePercentage(),
                    dto.diskUsagePercentage()
            );
            productRepository.addReportToProduct(product, report);
        }
    }
}
