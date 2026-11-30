package pe.edu.solweb.contracts.service;

import pe.edu.solweb.contracts.dto.PageResponse;
import pe.edu.solweb.contracts.dto.PlanServiceAddRequest;
import pe.edu.solweb.contracts.dto.PlanServiceResponse;
import pe.edu.solweb.contracts.dto.PlanServiceUpdateRequest;

public interface PlanSupportServiceService {
    PageResponse<PlanServiceResponse> list(Long planId, int page);

    PlanServiceResponse add(Long planId, PlanServiceAddRequest request);

    PlanServiceResponse update(Long planId, Long supportServiceId, PlanServiceUpdateRequest request);

    void remove(Long planId, Long supportServiceId);
}
