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

import com.bcs.management.DTO.TalentoDTO;
import com.bcs.management.DTO.TalentoResponseDTO;
import com.bcs.management.Service.TalentoService;

@RestController
@RequestMapping("/api/talentos")
public class TalentoController {

    private final TalentoService talentoService;

    public TalentoController(TalentoService talentoService) {
        this.talentoService = talentoService;
    }

    @GetMapping("/")
    public ResponseEntity<List<TalentoResponseDTO>> obtenerTalentos() {
        return new ResponseEntity<>(talentoService.getAllTalentos(), HttpStatus.OK);
    }

    @GetMapping("/{usuario}")
    public ResponseEntity<TalentoResponseDTO> obtenerTalentoPorUsuario(@PathVariable("usuario") String usuario) {
        return new ResponseEntity<>(talentoService.getTalentoByUsuario(usuario), HttpStatus.OK);
    }

    @PostMapping("/")
    public ResponseEntity<TalentoResponseDTO> agregarTalentos(@RequestBody TalentoDTO dto) {
        return new ResponseEntity<>(talentoService.saveTalento(dto), HttpStatus.CREATED);
    }

    @PutMapping("/{usuario}")
    public ResponseEntity<TalentoResponseDTO> actualizarTalentos(@PathVariable("usuario") String usuario,
                                                                 @RequestBody TalentoDTO dto) {
        return new ResponseEntity<>(talentoService.updateTalento(usuario, dto), HttpStatus.OK);
    }

    @DeleteMapping("/{usuario}")
    public ResponseEntity<Void> eliminarTalentos(@PathVariable("usuario") String usuario) {
        talentoService.deleteTalentoByUsuario(usuario);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
