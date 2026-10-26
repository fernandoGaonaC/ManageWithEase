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

import com.bcs.management.DTO.CelulaDTO;
import com.bcs.management.DTO.CelulaResponseDTO;
import com.bcs.management.Service.CelulaService;

@RestController
@RequestMapping("/api/celula")
public class CelulaController {

    private final CelulaService service;

    public CelulaController(CelulaService service) {
        this.service = service;
    }

    @GetMapping("/")
    public ResponseEntity<List<CelulaResponseDTO>> listar() {
        return new ResponseEntity<>(service.getAllCelulas(), HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CelulaResponseDTO> buscarPorId(@PathVariable("id") long id) {
        return new ResponseEntity<>(service.getCelulaById(id), HttpStatus.OK);
    }

    @PostMapping("/")
    public ResponseEntity<CelulaResponseDTO> agregar(@RequestBody CelulaDTO dto) {
        return new ResponseEntity<>(service.guardar(dto), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CelulaResponseDTO> actualizar(@PathVariable("id") long id, @RequestBody CelulaDTO dto) {
        return new ResponseEntity<>(service.actualizar(id, dto), HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable("id") long id) {
        service.eliminarCelula(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
