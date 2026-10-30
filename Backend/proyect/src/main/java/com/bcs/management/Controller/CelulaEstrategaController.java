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

import com.bcs.management.DTO.CelulaEstratega.C_EstrategaRequest;
import com.bcs.management.DTO.CelulaEstratega.C_EstrategaResponse;
import com.bcs.management.Service.CelulaEstrategaService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/celula-estratega")
public class CelulaEstrategaController {

    private final CelulaEstrategaService service;

    public CelulaEstrategaController(CelulaEstrategaService service) {
        this.service = service;
    }

    @GetMapping("/")
    public ResponseEntity<List<C_EstrategaResponse>> listar() {
        return new ResponseEntity<>(service.obtenerTodos(), HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<C_EstrategaResponse> buscarPorId(@PathVariable Long id) {
        return new ResponseEntity<>(service.obtenerPorId(id), HttpStatus.OK);
    }

    @PostMapping("/")
    public ResponseEntity<C_EstrategaResponse> guardar(@Valid @RequestBody C_EstrategaRequest dto) {
        return new ResponseEntity<>(service.crear(dto), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<C_EstrategaResponse> actualizar(@PathVariable Long id,
                                                          @Valid @RequestBody C_EstrategaRequest dto) {
        return new ResponseEntity<>(service.actualizar(id, dto), HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
