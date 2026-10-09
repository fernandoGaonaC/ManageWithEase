package com.bcs.managment.Controller;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.bcs.managment.DTO.IniciativaDTO;
import com.bcs.managment.Entity.Iniciativa;
import com.bcs.managment.Service.IniciativaService;

@RestController 
@RequestMapping("api/iniciativa")
public class IniciativaController {
    
    private final IniciativaService service;

    public IniciativaController(IniciativaService service){
        this.service = service;
    }

    
    @GetMapping("/")
    public ResponseEntity<List<Iniciativa>> listar(){
        List<Iniciativa> iniciativas = service.getAllIniciativas();
        return new ResponseEntity<>(iniciativas, HttpStatus.OK);
    }

    
    @GetMapping("/{id}")
    public ResponseEntity<Iniciativa> buscarPorId(@PathVariable("id") long id){
        Iniciativa iniciativa = service.getIniciativaById(id); 
        return new ResponseEntity<>(iniciativa, HttpStatus.OK);
    }

   
    @PostMapping("/")
    public ResponseEntity<Iniciativa> agregar(@RequestBody IniciativaDTO iniciativa){
        Iniciativa res = service.guardar(iniciativa);
        return new ResponseEntity<>(res, HttpStatus.CREATED); // Retorna código 201
    }

  
    @PutMapping("/{id}")
    public ResponseEntity<Iniciativa> actualizar(@PathVariable("id") long id, @RequestBody IniciativaDTO iniciativaDTO){
        Iniciativa actualizada = service.actualizarIniciativa(id, iniciativaDTO); 
        return new ResponseEntity<>(actualizada, HttpStatus.OK);
    }

    
    @DeleteMapping("/{id}") // Cambiado por la anotación moderna directa
    public ResponseEntity<Void> eliminar(@PathVariable("id") long id){
        service.eliminarIniciativa(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT); 
    }
}
