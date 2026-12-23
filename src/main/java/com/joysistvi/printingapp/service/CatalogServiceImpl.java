package com.joysistvi.printingapp.service;

import com.joysistvi.printingapp.model.Service;
import com.joysistvi.printingapp.model.ServiceOption;
import com.joysistvi.printingapp.repository.ServiceRepository;
import java.util.List;
import java.math.BigDecimal;

public class CatalogServiceImpl implements CatalogService {
    private final ServiceRepository serviceRepository;

    public CatalogServiceImpl(ServiceRepository serviceRepository) {
        this.serviceRepository = serviceRepository;
    }

    private boolean validMoney(BigDecimal value) {
        return value != null && value.signum() >= 0 && value.stripTrailingZeros().scale() <= 2
                && value.compareTo(new BigDecimal("99999999.99")) <= 0;
    }

    private boolean valid(String name, int limit, BigDecimal price, BigDecimal cost) {
        if (name == null || name.isBlank() || name.trim().length() > limit) {
            return invalid("Enter a name of 1 to " + limit + " characters.");
        }
        if (!validMoney(price) || !validMoney(cost)) {
            return invalid("Use nonnegative prices and costs up to 99999999.99 with at most two decimals.");
        }
        return true;
    }

    @Override
    public boolean addService(String name, BigDecimal basePrice, BigDecimal baseCost) {
        if (!valid(name, 100, basePrice, baseCost)) return false;
        return serviceRepository.saveService(new Service(0, name.trim(), basePrice, baseCost, false));
    }

    @Override
    public boolean updateService(int id, String name, BigDecimal basePrice, BigDecimal baseCost) {
        if (id <= 0) return invalid("Invalid service ID.");
        if (!valid(name, 100, basePrice, baseCost)) return false;
        return serviceRepository.updateService(new Service(id, name.trim(), basePrice, baseCost, false));
    }

    @Override
    public boolean addOption(int serviceId, String type, String name, BigDecimal addPrice, BigDecimal addCost) {
        Service item = getService(serviceId);
        if (item == null || item.isArchived()) return invalid("Choose an active service.");
        if (!"SIZE".equals(type) && !"MATERIAL".equals(type) && !"PRINT_TYPE".equals(type)) {
            return invalid("Choose SIZE, MATERIAL or PRINT_TYPE.");
        }
        if (!valid(name, 50, addPrice, addCost)) return false;
        return serviceRepository.saveOption(new ServiceOption(0, serviceId, type, name.trim(), addPrice, addCost, false));
    }

    @Override
    public boolean updateOption(int id, String name, BigDecimal addPrice, BigDecimal addCost) {
        ServiceOption option = getOption(id);
        if (option == null || option.isArchived()) return invalid("Choose an active option.");
        if (!valid(name, 50, addPrice, addCost)) return false;
        return serviceRepository.updateOption(new ServiceOption(id, option.getServiceId(),
                option.getOptionType(), name.trim(), addPrice, addCost, false));
    }

    @Override
    public Service getService(int id) {
        return serviceRepository.findServiceById(id);
    }

    @Override
    public ServiceOption getOption(int id) {
        return serviceRepository.findOptionById(id);
    }

    @Override
    public List<Service> listServices() {
        return serviceRepository.findAllActive();
    }

    @Override
    public List<ServiceOption> listOptions(int serviceId, String type) {
        return serviceRepository.findOptionsByServiceAndType(serviceId, type);
    }

    @Override
    public boolean archiveService(int id) {
        return id > 0 ? serviceRepository.archiveService(id) : invalid("Invalid ID.");
    }

    @Override
    public boolean restoreService(int id) {
        return id > 0 ? serviceRepository.restoreService(id) : invalid("Invalid ID.");
    }

    @Override
    public boolean archiveOption(int id) {
        return id > 0 ? serviceRepository.archiveOption(id) : invalid("Invalid ID.");
    }

    @Override
    public boolean restoreOption(int id) {
        return id > 0 ? serviceRepository.restoreOption(id) : invalid("Invalid ID.");
    }

    private boolean invalid(String message) {
        System.out.println("Validation Error: " + message);
        return false;
    }
}
