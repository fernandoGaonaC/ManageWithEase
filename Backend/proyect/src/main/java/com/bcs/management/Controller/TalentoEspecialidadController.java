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

import com.bcs.management.DTO.TalentoEspecialidad.TalentoEspecialRequest;
import com.bcs.management.DTO.TalentoEspecialidad.TalentoEspecialResponse;
import com.bcs.management.Service.TalentoEspecialidadService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/talento-especialidad")
public class TalentoEspecialidadController {

    private final TalentoEspecialidadService service;

    public TalentoEspecialidadController(TalentoEspecialidadService service) {
        this.service = service;
    }

    @GetMapping("/")
    public ResponseEntity<List<TalentoEspecialResponse>> listar() {
        return new ResponseEntity<>(service.obtenerTodos(), HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TalentoEspecialResponse> buscarPorId(@PathVariable Long id) {
        return new ResponseEntity<>(service.obtenerPorId(id), HttpStatus.OK);
    }

    @PostMapping("/")
    public ResponseEntity<TalentoEspecialResponse> guardar(@Valid @RequestBody TalentoEspecialRequest dto) {
        return new ResponseEntity<>(service.crear(dto), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TalentoEspecialResponse> actualizar(@PathVariable Long id,
                                                              @Valid @RequestBody TalentoEspecialRequest dto) {
        return new ResponseEntity<>(service.actualizar(id, dto), HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
