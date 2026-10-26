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

import com.bcs.management.DTO.DetalleIniciativaDTO;
import com.bcs.management.DTO.DetalleIniciativaResponseDTO;
import com.bcs.management.Service.DetalleService;

@RestController
@RequestMapping("api/detalle")
public class DetalleController {

    private final DetalleService service;

    public DetalleController(DetalleService service) {
        this.service = service;
    }

    @GetMapping("/")
    public ResponseEntity<List<DetalleIniciativaResponseDTO>> listar() {
        return new ResponseEntity<>(service.listarDetalles(), HttpStatus.OK);
    }

    @GetMapping("/iniciativa/{idPlanview}")
    public ResponseEntity<List<DetalleIniciativaResponseDTO>> listarPorIniciativa(@PathVariable Long idPlanview) {
        return new ResponseEntity<>(service.listarPorIniciativa(idPlanview), HttpStatus.OK);
    }

    @GetMapping("/conteo/{usuario}")
    public ResponseEntity<List<DetalleIniciativaResponseDTO>> listarPorTalento(@PathVariable String usuario) {
        return new ResponseEntity<>(service.listarPorTalento(usuario), HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DetalleIniciativaResponseDTO> buscar(@PathVariable Long id) {
        return new ResponseEntity<>(service.buscarPorId(id), HttpStatus.OK);
    }

    @PostMapping("/")
    public ResponseEntity<DetalleIniciativaResponseDTO> agregar(@RequestBody DetalleIniciativaDTO dto) {
        return new ResponseEntity<>(service.guardar(dto), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<DetalleIniciativaResponseDTO> actualizar(@PathVariable Long id,
                                                                   @RequestBody DetalleIniciativaDTO dto) {
        return new ResponseEntity<>(service.actualizar(id, dto), HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
