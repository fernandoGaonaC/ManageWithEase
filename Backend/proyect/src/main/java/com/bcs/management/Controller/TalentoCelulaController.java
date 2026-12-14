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
import com.bcs.management.DTO.TalentoCelula.TalentoCelulaRequest;
import com.bcs.management.DTO.TalentoCelula.TalentoCelulaResponse;
import com.bcs.management.Entity.TipoCatalogo;
import com.bcs.management.Service.CatalogoService;
import com.bcs.management.Service.TalentoCelulaService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("api/talentoCel")
public class TalentoCelulaController {

    private final TalentoCelulaService service;
    private final CatalogoService catalogoService;

    public TalentoCelulaController(TalentoCelulaService service, CatalogoService catalogoService) {
        this.service = service;
        this.catalogoService = catalogoService;
    }

    @GetMapping("/rolCelula")
    public ResponseEntity<List<String>> obtenerRoles() {
        return new ResponseEntity<>(
                catalogoService.listarValores(TipoCatalogo.ROL), HttpStatus.OK);
    }

    @GetMapping("/")
    public ResponseEntity<List<TalentoCelulaResponse>> listar() {
        return new ResponseEntity<>(service.listarTodo(), HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TalentoCelulaResponse> obtenerPorId(@PathVariable Long id) {
        return new ResponseEntity<>(service.buscarPorId(id), HttpStatus.OK);
    }

    @PostMapping("/")
    public ResponseEntity<TalentoCelulaResponse> agregar(@Valid @RequestBody TalentoCelulaRequest dto) {
        return new ResponseEntity<>(service.agregar(dto), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TalentoCelulaResponse> actualizar(@PathVariable Long id,@Valid @RequestBody TalentoCelulaRequest dto) {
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
    public ResponseEntity<List<TalentoCelulaResponse>> obtenerPorCelula(@PathVariable Long idCelula) {
        return ResponseEntity.ok(service.obtenerPorCelula(idCelula));
    }
}
