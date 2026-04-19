package br.edu.pedagogia.consumidorphc.repository;

import br.edu.pedagogia.consumidorphc.model.FasePHC;
import br.edu.pedagogia.consumidorphc.model.StatusVinculo;
import br.edu.pedagogia.consumidorphc.model.UsoPedagogicoIA;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UsoPedagogicoIARepository extends JpaRepository<UsoPedagogicoIA, Long> {
    List<UsoPedagogicoIA> findByFase(FasePHC fase);
    List<UsoPedagogicoIA> findByFerramentaId(Long ferramentaId);
    Optional<UsoPedagogicoIA>findByFerramentaIdAndFaseId(Long ferramentaId, Long faseId);
    List<UsoPedagogicoIA> findByStatus(StatusVinculo status);
    Page<UsoPedagogicoIA> findByStatus(StatusVinculo status, Pageable pageable);
}
