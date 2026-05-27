package dev.carmej.sanrafael.core.service;

import dev.carmej.sanrafael.core.constant.Condition;
import dev.carmej.sanrafael.core.dto.HistoryEntryDTO;
import dev.carmej.sanrafael.core.entity.Event;
import dev.carmej.sanrafael.core.entity.Product;
import dev.carmej.sanrafael.core.entity.Report;
import dev.carmej.sanrafael.core.port.ProductRepository;
import org.springframework.stereotype.Service;

import java.net.MalformedURLException;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

@Service
public class StatusService {

    private final ProductRepository productRepository;

    public StatusService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<Product> findAllProducts() {
        return productRepository.findAllProducts();
    }

    public Product findProductByName(String name) {
        for (Product product : productRepository.findAllProducts()) {
            if (product.name().equals(name)) {
                return product;
            }
        }
        return null;
    }

    public void saveProduct(String name, String healthUrl) throws MalformedURLException {
        productRepository.saveProduct(new Product(name, new ArrayList<>(), new URL(healthUrl)));
    }

    public void deleteProduct(String name) {
        productRepository.deleteProduct(name);
    }

    public void updateProduct(String name, String newName, String newHealthUrl) throws MalformedURLException {
        productRepository.updateProduct(name, newName, new URL(newHealthUrl));
    }

    public List<HistoryEntryDTO> getAllReportsOrderedByDate() {
        List<HistoryEntryDTO> entries = new ArrayList<>();
        for (Product product : productRepository.findAllProducts()) {
            for (Report report : product.reports()) {
                entries.add(new HistoryEntryDTO(product.name(), report));
            }
        }
        Collections.sort(entries, new Comparator<HistoryEntryDTO>() {
            @Override
            public int compare(HistoryEntryDTO a, HistoryEntryDTO b) {
                return b.report().date().compareTo(a.report().date());
            }
        });
        return entries;
    }

    public void addEventToReport(String reportId, Event event) {
        productRepository.addEventToReport(reportId, event);
    }

    public void deleteEvent(String eventId) {
        productRepository.deleteEvent(eventId);
    }

    public Condition calculateGlobalCondition() {
        Condition globalCondition = Condition.CONDITION_ACTIVE;
        for (Product product : productRepository.findAllProducts()) {
            Condition productCondition = product.calculateCurrentCondition();
            if (productCondition == Condition.CONDITION_ERROR) {
                return Condition.CONDITION_ERROR;
            }
            if (productCondition == Condition.CONDITION_WARNING) {
                globalCondition = Condition.CONDITION_WARNING;
            }
        }
        return globalCondition;
    }
}
