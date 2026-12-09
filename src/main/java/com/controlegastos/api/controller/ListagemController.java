package com.controlegastos.api.controller;

import com.controlegastos.api.model.Gasto;
import com.controlegastos.api.repository.GastoRepository;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// Módulo de listagem: GET de todos e GET por ID
@RestController
@RequestMapping("/gastos")
public class ListagemController {

    private final GastoRepository repository;

    public ListagemController(GastoRepository repository) {
        this.repository = repository;
    }

    // GET http://localhost:8080/gastos (mais recentes primeiro)
    @GetMapping
    public List<Gasto> listarTodos() {
        return repository.findAll(Sort.by(Sort.Direction.DESC, "data"));
    }

    // GET http://localhost:8080/gastos/1
    @GetMapping("/{id}")
    public ResponseEntity<Gasto> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.of(repository.findById(id)); // 200 se achar, 404 se não
    }
}
