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

import com.bcs.management.DTO.Tribu.TribuRequest;
import com.bcs.management.DTO.Tribu.TribuResponse;
import com.bcs.management.Service.TribuService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/tribu")
public class TribuController {

    private final TribuService tribuService;

    public TribuController(TribuService tribuService) {
        this.tribuService = tribuService;
    }

    @GetMapping("/")
    public ResponseEntity<List<TribuResponse>> obtenerTribus() {
        return new ResponseEntity<>(tribuService.getAllTribus(), HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TribuResponse> obtenerTribuPorId(@PathVariable("id") Long id) {
        return new ResponseEntity<>(tribuService.getTribuById(id), HttpStatus.OK);
    }

    @PostMapping("/")
    public ResponseEntity<TribuResponse> agregarTribu(@Valid @RequestBody TribuRequest dto) {
        return new ResponseEntity<>(tribuService.guardar(dto), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TribuResponse> actualizarTribu(@PathVariable("id") Long id,
                                                         @Valid @RequestBody TribuRequest dto) {
        return new ResponseEntity<>(tribuService.actualizarTribu(id, dto), HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarTribu(@PathVariable("id") Long id) {
        tribuService.eliminarTribu(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
