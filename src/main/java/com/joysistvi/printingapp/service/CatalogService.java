package com.joysistvi.printingapp.service;

import com.joysistvi.printingapp.model.Service;
import com.joysistvi.printingapp.model.ServiceOption;
import java.util.List;
import java.math.BigDecimal;

public interface CatalogService {
    boolean addService(String name, BigDecimal basePrice, BigDecimal baseCost);

    boolean updateService(int id, String name, BigDecimal basePrice, BigDecimal baseCost);

    boolean addOption(int serviceId, String type, String name, BigDecimal addPrice, BigDecimal addCost);

    boolean updateOption(int id, String name, BigDecimal addPrice, BigDecimal addCost);

    Service getService(int id);

    ServiceOption getOption(int id);

    List<Service> listServices();

    List<ServiceOption> listOptions(int serviceId, String type);

    boolean archiveService(int id);

    boolean restoreService(int id);

    boolean archiveOption(int id);

    boolean restoreOption(int id);
}
