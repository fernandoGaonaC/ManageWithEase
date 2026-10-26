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

import com.bcs.management.DTO.CelulaConteoDTO;
import com.bcs.management.DTO.TalentoCelulaDTO;
import com.bcs.management.DTO.TalentoCelulaResponseDTO;
import com.bcs.management.Service.TalentoCelulaService;

@RestController
@RequestMapping("api/talentoCel")
public class TalentoCelulaController {

    private final TalentoCelulaService service;

    public TalentoCelulaController(TalentoCelulaService service) {
        this.service = service;
    }

    @GetMapping("/")
    public ResponseEntity<List<TalentoCelulaResponseDTO>> listar() {
        return new ResponseEntity<>(service.listarTodo(), HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TalentoCelulaResponseDTO> obtenerPorId(@PathVariable Long id) {
        return new ResponseEntity<>(service.buscarPorId(id), HttpStatus.OK);
    }

    @PostMapping("/")
    public ResponseEntity<TalentoCelulaResponseDTO> agregar(@RequestBody TalentoCelulaDTO dto) {
        return new ResponseEntity<>(service.agregar(dto), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TalentoCelulaResponseDTO> actualizar(@PathVariable Long id,
                                                               @RequestBody TalentoCelulaDTO dto) {
        return new ResponseEntity<>(service.actualizar(id, dto), HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @GetMapping("/conteo/")
    public ResponseEntity<List<CelulaConteoDTO>> generarConteo() {
        return ResponseEntity.ok(service.obtenerConteo());
    }

    @GetMapping("/celula/{idCelula}")
    public ResponseEntity<List<TalentoCelulaResponseDTO>> obtenerPorCelula(@PathVariable Long idCelula) {
        return ResponseEntity.ok(service.obtenerPorCelula(idCelula));
    }
}
