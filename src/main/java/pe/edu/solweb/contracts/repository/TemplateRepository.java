package pe.edu.solweb.contracts.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.solweb.contracts.entity.Template;

import java.util.List;

public interface TemplateRepository extends JpaRepository<Template, Long> {

    boolean existsByName(String name);

    boolean existsByNameAndIdNot(String name, Long id);

    boolean existsByPlanId(Long planId);

    @Override
    @EntityGraph(attributePaths = "plan")
    Page<Template> findAll(Pageable pageable);

    @EntityGraph(attributePaths = "plan")
    Page<Template> findByPlanId(Long planId, Pageable pageable);

    List<Template> findByPlanId(Long planId);
}
