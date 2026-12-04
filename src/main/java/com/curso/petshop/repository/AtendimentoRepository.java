package com.curso.petshop.repository;
import com.curso.petshop.domain.Atendimento;
import org.springframework.data.jpa.repository.JpaRepository;
public interface AtendimentoRepository extends JpaRepository<Atendimento, Long> {
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select a from Atendimento a where a.id = :id")
    java.util.Optional<Atendimento> buscarParaConclusao(@org.springframework.data.repository.query.Param("id") Long id);
    boolean existsByCodigo(String codigo);
}
