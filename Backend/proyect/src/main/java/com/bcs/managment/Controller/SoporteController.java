package com.bcs.managment.Controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import com.bcs.managment.DTO.SoporteDTO;
import com.bcs.managment.Entity.Soporte;
import com.bcs.managment.Service.SoporteService;

@RestController 
@RequestMapping("api/soporte")
public class SoporteController {
    
    private final SoporteService service;
    
    public SoporteController(SoporteService service) {
        this.service = service;
    }
    @GetMapping("/")
    public ResponseEntity<List<Soporte>> listar() {
        List<Soporte> soportes = service.getAllSoporte();
        return new ResponseEntity<>(soportes, HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Soporte> obtenerPorId(@PathVariable("id") Long id) {
        Soporte soporte = service.getSoporteById(id); 
        return new ResponseEntity<>(soporte, HttpStatus.OK);
    }

    @PostMapping("/")
    public ResponseEntity<Soporte> crear(@RequestBody SoporteDTO soporteDTO) {
        Soporte nuevoSoporte = service.createSoporte(soporteDTO);
        return new ResponseEntity<>(nuevoSoporte, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Soporte> actualizar(@PathVariable("id") Long id, @RequestBody SoporteDTO soporteDTO) {
        Soporte soporteActualizado = service.updateSoporte(id, soporteDTO);
        return new ResponseEntity<>(soporteActualizado, HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable("id") Long id) {
        service.deleteSoporte(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
