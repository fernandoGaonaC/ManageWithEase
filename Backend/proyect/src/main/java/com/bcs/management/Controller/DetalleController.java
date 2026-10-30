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

import com.bcs.management.DTO.Detalle.DetalleRequest;
import com.bcs.management.DTO.Detalle.DetalleResponse;
import com.bcs.management.Service.DetalleService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("api/detalle")
public class DetalleController {

    private final DetalleService service;

    public DetalleController(DetalleService service) {
        this.service = service;
    }

    @GetMapping("/")
    public ResponseEntity<List<DetalleResponse>> listar() {
        return new ResponseEntity<>(service.listarDetalles(), HttpStatus.OK);
    }

    @GetMapping("/iniciativa/{idPlanview}")
    public ResponseEntity<List<DetalleResponse>> listarPorIniciativa(@PathVariable Long idPlanview) {
        return new ResponseEntity<>(service.listarPorIniciativa(idPlanview), HttpStatus.OK);
    }

    @GetMapping("/talento/{idTalento}")
    public ResponseEntity<List<DetalleResponse>> listarPorTalento(@PathVariable Long idTalento) {
        return new ResponseEntity<>(service.listarPorTalento(idTalento), HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DetalleResponse> buscar(@PathVariable Long id) {
        return new ResponseEntity<>(service.buscarPorId(id), HttpStatus.OK);
    }

    @PostMapping("/")
    public ResponseEntity<DetalleResponse> agregar(@Valid @RequestBody DetalleRequest dto) {
        return new ResponseEntity<>(service.guardar(dto), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<DetalleResponse> actualizar(@PathVariable Long id,
                                                      @Valid @RequestBody DetalleRequest dto) {
        return new ResponseEntity<>(service.actualizar(id, dto), HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
