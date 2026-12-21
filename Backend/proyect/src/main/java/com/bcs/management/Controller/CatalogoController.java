package com.bcs.management.Controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.bcs.management.DTO.Catalogo.CatalogoRequest;
import com.bcs.management.DTO.Catalogo.CatalogoResponse;
import com.bcs.management.Entity.TipoCatalogo;
import com.bcs.management.Service.CatalogoService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/catalogos")
public class CatalogoController {

    private final CatalogoService service;

    public CatalogoController(CatalogoService service) {
        this.service = service;
    }

    @GetMapping({"", "/"})
    public ResponseEntity<List<CatalogoResponse>> listar(@RequestParam TipoCatalogo tipo) {
        return ResponseEntity.ok(service.listar(tipo));
    }

    @PostMapping({"", "/"})
    public ResponseEntity<CatalogoResponse> crear(@Valid @RequestBody CatalogoRequest dto) {
        return new ResponseEntity<>(service.crear(dto), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CatalogoResponse> actualizar(@PathVariable Long id,
                                                       @Valid @RequestBody CatalogoRequest dto) {
        return ResponseEntity.ok(service.actualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
