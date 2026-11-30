package pe.edu.solweb.contracts.service;

import pe.edu.solweb.contracts.dto.ContractRequest;
import pe.edu.solweb.contracts.dto.ContractResponse;
import pe.edu.solweb.contracts.dto.PageResponse;
import pe.edu.solweb.contracts.entity.Contract;
import pe.edu.solweb.contracts.entity.ContractStatus;
import pe.edu.solweb.contracts.entity.Validity;

public interface ContractService {

    PageResponse<ContractResponse> search(ContractStatus status, Long customerId, Validity validity, int page);

    ContractResponse get(Long id);

    ContractResponse create(ContractRequest request);

    ContractResponse update(Long id, ContractRequest request);

    void delete(Long id);

    Contract findReadyToSign(Long id);

    ContractResponse markAsSigned(Long id);
}
