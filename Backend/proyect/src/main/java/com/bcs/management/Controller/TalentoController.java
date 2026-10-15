package com.bcs.management.Controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import com.bcs.management.Service.TalentoService;
import com.bcs.management.DTO.TalentoDTO;
import com.bcs.management.Entity.Talento;
import java.util.List;

@RestController 
@RequestMapping("/api/talentos")
public class TalentoController {

    private final TalentoService talentoService;

    public TalentoController(TalentoService talentoService) {
        this.talentoService = talentoService;
    }

    @GetMapping("/")
    public ResponseEntity<List<Talento>> obtenerTalentos() { 
        List<Talento> talentos = talentoService.getAllTalentos();
        return new ResponseEntity<>(talentos, HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Talento> obtenerTalentoPorId(@PathVariable("id") String id) { 
        Talento talento = talentoService.getTalentoById(id);
        return new ResponseEntity<>(talento, HttpStatus.OK);
    }

    @PostMapping("/")
    public ResponseEntity<Talento> agregarTalentos(@RequestBody TalentoDTO talento) {
        Talento nuevoTalento = talentoService.saveTalento(talento);
        return new ResponseEntity<>(nuevoTalento, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Talento> actualizarTalentos(@PathVariable("id") String id, @RequestBody TalentoDTO talentoDTO) { 
        Talento talentoActualizado = talentoService.updateTalento(id, talentoDTO);
        return new ResponseEntity<>(talentoActualizado, HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarTalentos(@PathVariable("id") String id) {
        talentoService.deleteTalentoById(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
