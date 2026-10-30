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
import org.springframework.web.bind.annotation.RestController;

import com.bcs.management.DTO.Soporte.SoporteRequest;
import com.bcs.management.DTO.Soporte.SoporteResponse;
import com.bcs.management.Service.SoporteService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("api/soporte")
public class SoporteController {

    private final SoporteService service;

    public SoporteController(SoporteService service) {
        this.service = service;
    }

    @GetMapping("/")
    public ResponseEntity<List<SoporteResponse>> listar() {
        return new ResponseEntity<>(service.getAllSoporte(), HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<SoporteResponse> obtenerPorId(@PathVariable Long id) {
        return new ResponseEntity<>(service.getSoporteById(id), HttpStatus.OK);
    }

    @PostMapping("/")
    public ResponseEntity<SoporteResponse> crear(@Valid @RequestBody SoporteRequest dto) {
        return new ResponseEntity<>(service.createSoporte(dto), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<SoporteResponse> actualizar(@PathVariable Long id,
                                                      @Valid @RequestBody SoporteRequest dto) {
        return new ResponseEntity<>(service.updateSoporte(id, dto), HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.deleteSoporte(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
