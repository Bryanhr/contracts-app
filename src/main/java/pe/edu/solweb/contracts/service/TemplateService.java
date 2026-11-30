package pe.edu.solweb.contracts.service;

import pe.edu.solweb.contracts.dto.PageResponse;
import pe.edu.solweb.contracts.dto.TemplateRequest;
import pe.edu.solweb.contracts.dto.TemplateResponse;

public interface TemplateService {

    PageResponse<TemplateResponse> list(Long planId, int page);

    TemplateResponse create(TemplateRequest request);

    TemplateResponse update(Long id, TemplateRequest request);

    void delete(Long id);
}
