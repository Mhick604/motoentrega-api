package br.com.motoentrega.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import br.com.motoentrega.model.Comanda;

@Repository
public interface ComandaRepository extends JpaRepository<Comanda, Long> {
    
    // Traz todas as entregas que a loja AINDA DEVE ao motoboy
    List<Comanda> findByRepasseMotoboyFalse();
    
    // Traz o histórico de tudo que JÁ FOI PAGO ao motoboy
    List<Comanda> findByRepasseMotoboyTrue();
}