package com.controlegastos.api.controller;

import com.controlegastos.api.model.Gasto;
import com.controlegastos.api.repository.GastoRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

// Módulo de cadastro/remoção: POST, PUT e DELETE
@RestController
@RequestMapping("/gastos")
public class CadastroController {

    private final GastoRepository repository;

    public CadastroController(GastoRepository repository) {
        this.repository = repository;
    }

    // POST http://localhost:8080/gastos
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED) // 201
    public Gasto cadastrar(@Valid @RequestBody Gasto gasto) {
        gasto.setId(null); // sempre cria um novo, nunca sobrescreve um existente
        return repository.save(gasto);
    }

    // PUT http://localhost:8080/gastos/1 (usado pelo botão "Editar" do Angular)
    @PutMapping("/{id}")
    public ResponseEntity<Gasto> atualizar(@PathVariable Long id, @Valid @RequestBody Gasto gasto) {
        if (!repository.existsById(id)) {
            return ResponseEntity.notFound().build(); // 404
        }
        gasto.setId(id);
        return ResponseEntity.ok(repository.save(gasto));
    }

    // DELETE http://localhost:8080/gastos/1
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT) // 204
    public void remover(@PathVariable Long id) {
        repository.deleteById(id);
    }
}
