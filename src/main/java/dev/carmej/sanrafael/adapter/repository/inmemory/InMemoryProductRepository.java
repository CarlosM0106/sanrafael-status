package dev.carmej.sanrafael.adapter.repository.inmemory;

import dev.carmej.sanrafael.core.entity.Event;
import dev.carmej.sanrafael.core.entity.Product;
import dev.carmej.sanrafael.core.entity.Report;
import dev.carmej.sanrafael.core.port.ProductRepository;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

@Repository
public class InMemoryProductRepository implements ProductRepository {
    private final List<Product> products = new ArrayList<>();

    @Override
    public List<Product> findAllProducts() {
        return products;
    }

    @Override
    public void saveProduct(Product product) {
        products.add(product);
    }

    @Override
    public void addReportToProduct(Product product, Report report) {
        for (Product p : products) {
            if (p.equals(product)) {
                p.reports().add(report);
                break;
            }
        }
    }

    @Override
    public void deleteReport(String reportId) {
        for (Product p : products) {
            p.reports().removeIf(report -> report.id().equals(reportId));
        }
    }

    @Override
    public void addEventToReport(String reportId, Event event) {
        for (Product p : products) {
            for (Report r : p.reports()) {
                if (r.id().equals(reportId)) {
                    r.events().add(event);
                    return;
                }
            }
        }
    }

    @Override
    public void deleteEvent(String eventId) {
        for (Product p : products) {
            for (Report r : p.reports()) {
                r.events().removeIf(event -> event.id().equals(eventId));
            }
        }
    }

    @Override
    public void deleteProduct(String name) {
        products.removeIf(p -> p.name().equals(name));
    }

    @Override
    public void updateProduct(String name, String newName, java.net.URL newHealthUrl) {
        for (int i = 0; i < products.size(); i++) {
            if (products.get(i).name().equals(name)) {
                Product old = products.get(i);
                products.set(i, new Product(newName, old.reports(), newHealthUrl));
                return;
            }
        }
    }
}
