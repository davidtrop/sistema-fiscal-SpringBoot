package com.github.davidtrop.sistema_notas.repository;

import com.github.davidtrop.sistema_notas.model.Fatura;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.Optional;

// Mudamos de JpaRepository para MongoRepository
public interface FaturaRepository extends MongoRepository<Fatura, String> {

    // Este método continua funcionando perfeitamente!
    Optional<Fatura> findByIdFaturaCliente(String idFaturaCliente);
}