package pe.edu.solweb.contracts.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import pe.edu.solweb.contracts.dto.ContractRequest;
import pe.edu.solweb.contracts.dto.ContractResponse;
import pe.edu.solweb.contracts.dto.PageResponse;
import pe.edu.solweb.contracts.entity.Contract;
import pe.edu.solweb.contracts.entity.ContractStatus;
import pe.edu.solweb.contracts.entity.Customer;
import pe.edu.solweb.contracts.entity.Plan;
import pe.edu.solweb.contracts.entity.Validity;
import pe.edu.solweb.contracts.mappers.ContractMapper;
import pe.edu.solweb.contracts.repository.ContractRepository;
import pe.edu.solweb.contracts.service.ContractService;
import pe.edu.solweb.contracts.service.CustomerService;
import pe.edu.solweb.contracts.service.PlanService;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ContractServiceImpl implements ContractService {

    private final ContractRepository contracts;
    private final CustomerService customerService;
    private final PlanService planService;
    private final ContractMapper contractMapper;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ContractResponse> search(ContractStatus status, Long customerId, Validity validity, int page) {
        LocalDate today = LocalDate.now();
        List<ContractResponse> filtered = contracts.search(status, customerId).stream()
                .filter(contract -> validity == null || validity == contract.validityOn(today))
                .map(contract -> ContractResponse.from(contract, today))
                .toList();
        int size = PageResponse.SIZE;
        int safePage = Math.max(page, 0);
        int from = Math.min(safePage * size, filtered.size());
        int to = Math.min(from + size, filtered.size());
        List<ContractResponse> items = filtered.subList(from, to);
        int totalPages = filtered.isEmpty() ? 0 : (int) Math.ceil((double) filtered.size() / size);
        return new PageResponse<>(items, safePage, size, filtered.size(), totalPages);
    }

    @Override
    @Transactional(readOnly = true)
    public ContractResponse get(Long id) {
        Contract contract = contracts.findWithDetailsById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Contract " + id + " not found"));
        return ContractResponse.from(contract, LocalDate.now());
    }

    @Override
    @Transactional
    public ContractResponse create(ContractRequest request) {
        Customer customer = customerService.find(request.customerId());
        Plan plan = planService.find(request.planId());
        return ContractResponse.from(
                contracts.save(contractMapper.toEntity(request, customer, plan)), LocalDate.now());
    }

    @Override
    @Transactional
    public ContractResponse update(Long id, ContractRequest request) {
        Contract contract = contracts.findWithDetailsById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Contract " + id + " not found"));
        // ↓↓↓ NUEVO
        if (contract.getStatus() == ContractStatus.SIGNED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A signed contract cannot be modified");
        }
        // ↑↑↑ NUEVO
        Customer customer = customerService.find(request.customerId());
        Plan plan = planService.find(request.planId());
        contractMapper.update(contract, request, customer, plan);
        return ContractResponse.from(contracts.save(contract), LocalDate.now());
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Contract contract = contracts.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Contract " + id + " not found"));
        if (contract.getStatus() == ContractStatus.SIGNED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A signed contract cannot be deleted");
        }
        contracts.delete(contract);
    }

    @Override
    @Transactional(readOnly = true)
    public Contract findReadyToSign(Long id) {
        Contract contract = contracts.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Contract " + id + " not found"));
        if (LocalDate.now().isAfter(contract.getStartDate())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "The contract start date has already passed; update the start date before uploading the signed document");
        }
        return contract;
    }

    @Override
    @Transactional
    public ContractResponse markAsSigned(Long id) {
        Contract contract = contracts.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Contract " + id + " not found"));
        contract.setStatus(ContractStatus.SIGNED);
        contract.setSignedDate(LocalDate.now());
        return ContractResponse.from(contracts.save(contract), LocalDate.now());
    }
}
