package com.github.davidtrop.sistema_notas.repository;

import com.github.davidtrop.sistema_notas.model.Fatura;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.Optional;

public interface FaturaRepository extends MongoRepository<Fatura, String> {

    Optional<Fatura> findByIdFaturaCliente(String idFaturaCliente);
}