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

import com.bcs.management.DTO.Talento.TalentoRequest;
import com.bcs.management.DTO.Talento.TalentoResponse;
import com.bcs.management.Service.TalentoService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/talentos")
public class TalentoController {

    private final TalentoService talentoService;

    public TalentoController(TalentoService talentoService) {
        this.talentoService = talentoService;
    }

    @GetMapping("/")
    public ResponseEntity<List<TalentoResponse>> obtenerTalentos() {
        return new ResponseEntity<>(talentoService.getAllTalentos(), HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TalentoResponse> obtenerTalentoPorId(@PathVariable("id") Long id) {
        return new ResponseEntity<>(talentoService.getTalentoById(id), HttpStatus.OK);
    }

    @PostMapping("/")
    public ResponseEntity<TalentoResponse> agregarTalentos(@Valid @RequestBody TalentoRequest dto) {
        return new ResponseEntity<>(talentoService.saveTalento(dto), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TalentoResponse> actualizarTalentos(@PathVariable("id") Long id,
                                                              @Valid @RequestBody TalentoRequest dto) {
        return new ResponseEntity<>(talentoService.updateTalento(id, dto), HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarTalentos(@PathVariable("id") Long id) {
        talentoService.deleteTalento(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
