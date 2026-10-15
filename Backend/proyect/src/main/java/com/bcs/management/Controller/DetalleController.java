package com.bcs.management.Controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bcs.management.DTO.DetalleIniciativaDTO;
import com.bcs.management.Entity.DetalleIniciativa;
import com.bcs.management.Service.DetalleService;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PutMapping;




@RestController 
@RequestMapping ("api/detalle")
public class DetalleController {

    private final DetalleService service ;
    
    public DetalleController(DetalleService service){
        this.service = service;
    }

@GetMapping("/")
public ResponseEntity<List<DetalleIniciativa>> Listar() {
    List<DetalleIniciativa> init=service.listarDetalles();
    return new ResponseEntity<>(init,HttpStatus.OK);
}
@GetMapping("/{id}")
public ResponseEntity<DetalleIniciativa> buscar(@PathVariable Long id) {
    DetalleIniciativa init=service.buscarPorId(id);
    return new ResponseEntity<>(init,HttpStatus.OK);
}
@PostMapping("/")
public ResponseEntity<DetalleIniciativa> agregar(@RequestBody DetalleIniciativaDTO dto) {
    DetalleIniciativa det=service.guardar(dto);
    return new ResponseEntity<>(det,HttpStatus.CREATED);
}
@PutMapping("/{id}")
public ResponseEntity<DetalleIniciativa> actualizar(@PathVariable Long id, @RequestBody DetalleIniciativaDTO dto) {
    return new ResponseEntity<>(service.actualizar(id, dto),HttpStatus.ACCEPTED);
}
@DeleteMapping ("/{id}")
public ResponseEntity<Void> Eliminar(@PathVariable Long id){
    service.eliminar(id);
    return new  ResponseEntity<>(HttpStatus.NO_CONTENT);
}
}
