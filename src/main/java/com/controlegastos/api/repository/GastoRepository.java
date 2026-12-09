package com.controlegastos.api.repository;

import com.controlegastos.api.model.Gasto;
import org.springframework.data.jpa.repository.JpaRepository;

// O Spring cria a implementação sozinho: findAll, findById, save, deleteById...
public interface GastoRepository extends JpaRepository<Gasto, Long> {
}
