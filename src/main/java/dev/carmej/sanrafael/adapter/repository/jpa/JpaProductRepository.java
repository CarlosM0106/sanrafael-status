package dev.carmej.sanrafael.adapter.repository.jpa;

import dev.carmej.sanrafael.core.entity.Event;
import dev.carmej.sanrafael.core.entity.Product;
import dev.carmej.sanrafael.core.entity.Report;
import dev.carmej.sanrafael.core.port.ProductRepository;

import java.net.URL;
import java.util.List;

/**
 * Implementación JPA del repositorio de productos.
 * Pendiente de implementar con base de datos relacional.
 */
public class JpaProductRepository implements ProductRepository {

    @Override
    public List<Product> findAllProducts() {
        throw new UnsupportedOperationException("JpaProductRepository no implementado");
    }

    @Override
    public void saveProduct(Product product) {
        throw new UnsupportedOperationException("JpaProductRepository no implementado");
    }

    @Override
    public void deleteProduct(String name) {
        throw new UnsupportedOperationException("JpaProductRepository no implementado");
    }

    @Override
    public void addReportToProduct(Product product, Report report) {
        throw new UnsupportedOperationException("JpaProductRepository no implementado");
    }

    @Override
    public void addEventToReport(String reportId, Event event) {
        throw new UnsupportedOperationException("JpaProductRepository no implementado");
    }

    @Override
    public void deleteEvent(String eventId) {
        throw new UnsupportedOperationException("JpaProductRepository no implementado");
    }

    @Override
    public void updateProduct(String name, String newName, URL newHealthUrl) {
        throw new UnsupportedOperationException("JpaProductRepository no implementado");
    }

    @Override
    public void deleteReport(String reportId) {
        throw new UnsupportedOperationException("JpaProductRepository no implementado");
    }
}
