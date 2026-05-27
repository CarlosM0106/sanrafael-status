package dev.carmej.sanrafael.core.port;

import dev.carmej.sanrafael.core.entity.Event;
import dev.carmej.sanrafael.core.entity.Product;
import dev.carmej.sanrafael.core.entity.Report;

import java.util.List;

public interface ProductRepository {
    List<Product> findAllProducts();
    void saveProduct(Product product);

    void addReportToProduct(Product product, Report report);
    void deleteReport(String reportId);

    void addEventToReport(String reportId, Event event);
    void deleteEvent(String eventId);

    void deleteProduct(String name);
    void updateProduct(String name, String newName, java.net.URL newHealthUrl);
}
