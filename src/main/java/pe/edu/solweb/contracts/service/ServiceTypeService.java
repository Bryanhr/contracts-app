package pe.edu.solweb.contracts.service;

import pe.edu.solweb.contracts.dto.PageResponse;
import pe.edu.solweb.contracts.dto.ServiceTypeRequest;
import pe.edu.solweb.contracts.dto.ServiceTypeResponse;

public interface ServiceTypeService {
    PageResponse<ServiceTypeResponse> list(int page);

    ServiceTypeResponse get(Long id);

    ServiceTypeResponse create(ServiceTypeRequest request);

    ServiceTypeResponse update(Long id, ServiceTypeRequest request);

    void delete(Long id);
}
