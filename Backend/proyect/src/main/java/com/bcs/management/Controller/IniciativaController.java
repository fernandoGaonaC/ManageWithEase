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

import com.bcs.management.DTO.IniciativaDTO;
import com.bcs.management.DTO.IniciativaResponseDTO;
import com.bcs.management.Service.IniciativaService;

@RestController
@RequestMapping("api/iniciativa")
public class IniciativaController {

    private final IniciativaService service;

    public IniciativaController(IniciativaService service) {
        this.service = service;
    }

    @GetMapping("/")
    public ResponseEntity<List<IniciativaResponseDTO>> listar() {
        return new ResponseEntity<>(service.getAllIniciativas(), HttpStatus.OK);
    }

    @GetMapping("/{idPlanview}")
    public ResponseEntity<IniciativaResponseDTO> buscarPorId(@PathVariable("idPlanview") long idPlanview) {
        return new ResponseEntity<>(service.getIniciativaById(idPlanview), HttpStatus.OK);
    }

    @PostMapping("/")
    public ResponseEntity<IniciativaResponseDTO> agregar(@RequestBody IniciativaDTO dto) {
        return new ResponseEntity<>(service.guardar(dto), HttpStatus.CREATED);
    }

    @PutMapping("/{idPlanview}")
    public ResponseEntity<IniciativaResponseDTO> actualizar(@PathVariable("idPlanview") long idPlanview,
                                                            @RequestBody IniciativaDTO dto) {
        return new ResponseEntity<>(service.actualizarIniciativa(idPlanview, dto), HttpStatus.OK);
    }

    @DeleteMapping("/{idPlanview}")
    public ResponseEntity<Void> eliminar(@PathVariable("idPlanview") long idPlanview) {
        service.eliminarIniciativa(idPlanview);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
