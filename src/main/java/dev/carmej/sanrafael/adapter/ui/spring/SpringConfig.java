package dev.carmej.sanrafael.adapter.ui.spring;

import dev.carmej.sanrafael.core.entity.Product;
import dev.carmej.sanrafael.core.port.ProductRepository;
import dev.carmej.sanrafael.core.service.StatusRequestService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.net.URL;
import java.util.ArrayList;

@Configuration
public class SpringConfig {

    @Bean
    public CommandLineRunner seedData(ProductRepository repository, StatusRequestService service) {
        return args -> {
            repository.saveProduct(new Product("Citas en Línea",             new ArrayList<>(), new URL("http://localhost:8081/health")));
            repository.saveProduct(new Product("Resultados de Laboratorio",  new ArrayList<>(), new URL("http://localhost:8082/health")));
            repository.saveProduct(new Product("Resultados de Imágenes",     new ArrayList<>(), new URL("http://localhost:8083/health")));
            repository.saveProduct(new Product("Plataforma de Formación",    new ArrayList<>(), new URL("http://localhost:8084/health")));
            repository.saveProduct(new Product("ALMERA – Gestión Integrada", new ArrayList<>(), new URL("http://localhost:8085/health")));

            // Generar el primer reporte al arrancar para no esperar hasta medianoche
            service.requestStatusOfAllProducts();
        };
    }
}
