package com.bcs.management.Controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import java.util.List;

import com.bcs.management.DTO.TribuDTO;
import com.bcs.management.Entity.Tribu;
import com.bcs.management.Service.TribuService;

@RestController 
@RequestMapping("/api/tribu")
@CrossOrigin(origins = "https://literate-carnival-r499vqw4gx4xcxvpp-4200.app.github.dev/")
public class TribuController {
    
    private final TribuService tribuService;

    public TribuController(TribuService tribuService) {
        this.tribuService = tribuService;
    }

    @GetMapping("/")
    public ResponseEntity<List<Tribu>> obtenerTribus() { 
        List<Tribu> tribus = tribuService.getAllTribus();
        return new ResponseEntity<>(tribus, HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Tribu> obtenerTribuPorId(@PathVariable("id") Long id) { 
        Tribu tribu = tribuService.getTribuById(id);
        return new ResponseEntity<>(tribu, HttpStatus.OK);
    }

    @PostMapping("/")
    public ResponseEntity<Tribu> agregarTribu(@RequestBody TribuDTO tribu) {
        Tribu nuevaTribu = tribuService.guardar(tribu);
        return new ResponseEntity<>(nuevaTribu, HttpStatus.CREATED); 
    }

    @PutMapping("/{id}")
    public ResponseEntity<Tribu> actualizarTribu(@PathVariable("id") Long id, @RequestBody TribuDTO tribuDTO) { 
        Tribu tribuActualizada = tribuService.actualizarTribu(id, tribuDTO);
        return new ResponseEntity<>(tribuActualizada, HttpStatus.OK);
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarTribu(@PathVariable("id") Long id) {
        
         tribuService.eliminarTribu(id);
         return new ResponseEntity<>(HttpStatus.NO_CONTENT); 
    }
}
