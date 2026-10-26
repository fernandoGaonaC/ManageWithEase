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

import com.bcs.management.DTO.TribuFacilitadorDTO;
import com.bcs.management.DTO.TribuFacilitadorResponseDTO;
import com.bcs.management.Service.TribuFacilitadorService;

@RestController
@RequestMapping("/api/tribu-facilitador")
public class TribuFacilitadoraController {

    private final TribuFacilitadorService service;

    public TribuFacilitadoraController(TribuFacilitadorService service) {
        this.service = service;
    }

    @GetMapping("/")
    public ResponseEntity<List<TribuFacilitadorResponseDTO>> listar() {
        return new ResponseEntity<>(service.obtenerTodos(), HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TribuFacilitadorResponseDTO> buscarPorId(@PathVariable Long id) {
        return new ResponseEntity<>(service.obtenerPorId(id), HttpStatus.OK);
    }

    @PostMapping("/")
    public ResponseEntity<TribuFacilitadorResponseDTO> guardar(@RequestBody TribuFacilitadorDTO dto) {
        return new ResponseEntity<>(service.crear(dto), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TribuFacilitadorResponseDTO> actualizar(@PathVariable Long id,
                                                                  @RequestBody TribuFacilitadorDTO dto) {
        return new ResponseEntity<>(service.actualizar(id, dto), HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
