package com.joysistvi.printingapp.repository;

import com.joysistvi.printingapp.model.Service;
import com.joysistvi.printingapp.model.ServiceOption;
import java.util.List;

public interface ServiceRepository {
    boolean saveService(Service service);
    boolean updateService(Service service);
    Service findServiceById(int id);
    List<Service> findAllActive();
    boolean archiveService(int id);
    boolean restoreService(int id);
    boolean saveOption(ServiceOption serviceOption);
    boolean updateOption(ServiceOption serviceOption);
    ServiceOption findOptionById(int id);
    List<ServiceOption> findOptionsByServiceAndType(int serviceId, String type);
    boolean archiveOption(int id);
    boolean restoreOption(int id);
}
