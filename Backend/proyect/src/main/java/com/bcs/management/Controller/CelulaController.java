package com.bcs.management.Controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

import com.bcs.management.DTO.CelulaDTO;
import com.bcs.management.Entity.Celula;
import com.bcs.management.Service.CelulaService;

@RestController 
@RequestMapping("/api/celula")
public class CelulaController {
    
    private final CelulaService service;

    public CelulaController(CelulaService service){
        this.service = service;
    }

    @GetMapping("/")
    public ResponseEntity<List<Celula>> listar(){
        List<Celula> celulas = service.getAllCelulas();
        return new ResponseEntity<>(celulas, HttpStatus.OK);
    }

 
    @GetMapping("/{id}")
    public ResponseEntity<Celula> buscarPorId(@PathVariable("id") long id){
        Celula cel = service.getCelulaById(id);
        return new ResponseEntity<>(cel, HttpStatus.OK);
    }

 
    @PostMapping("/")
    public ResponseEntity<Celula> agregar(@RequestBody CelulaDTO cel){
        Celula res = service.guardar(cel);
        return new ResponseEntity<>(res, HttpStatus.CREATED);
    }

   
    @PutMapping("/{id}")
    public ResponseEntity<Celula> actualizar(@PathVariable("id") long id, @RequestBody CelulaDTO dto){
        Celula celulaActualizada = service.actualizar(id, dto);
        return new ResponseEntity<>(celulaActualizada, HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable("id") long id){
        service.eliminarCelula(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT); 
    }
}
