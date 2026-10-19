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
import com.bcs.management.Service.DetalleService;





@RestController 
@RequestMapping ("api/detalle")
public class DetalleController {

    private final DetalleService service ;
    
    public DetalleController(DetalleService service){
        this.service = service;
    }

@GetMapping("/")
public ResponseEntity<List<DetalleIniciativaDTO>> Listar() {
    List<DetalleIniciativaDTO> detalles = service.listarDetalles().stream()
        .map(service::toDTO)
        .toList();
    return new ResponseEntity<>(detalles, HttpStatus.OK);
}

@GetMapping("/iniciativa/{idPlanview}")
public ResponseEntity<List<DetalleIniciativaDTO>> listarPorIniciativa(@PathVariable Long idPlanview) {
    List<DetalleIniciativaDTO> detalles = service.listarPorIniciativa(idPlanview).stream()
        .map(service::toDTO)
        .toList();
    return new ResponseEntity<>(detalles, HttpStatus.OK);
}
@GetMapping("/conteo/{talento}")
public ResponseEntity<List<DetalleIniciativaDTO>> ListarporTalento(@PathVariable String talento) {
    List<DetalleIniciativaDTO> conteo = service.ListarporTalento(talento).stream()
                                                .map(service::toDTO) // Transforma DetalleIniciativa -> DetalleIniciativaDTO
                                                .toList();
    return ResponseEntity.ok(conteo);
}


@GetMapping("/{id}")
public ResponseEntity<DetalleIniciativaDTO> buscar(@PathVariable Long id) {
    return new ResponseEntity<>(service.toDTO(service.buscarPorId(id)), HttpStatus.OK);
}

@PostMapping("/")
public ResponseEntity<DetalleIniciativaDTO> agregar(@RequestBody DetalleIniciativaDTO dto) {
    return new ResponseEntity<>(service.toDTO(service.guardar(dto)), HttpStatus.CREATED);
}

@PutMapping("/{id}")
public ResponseEntity<DetalleIniciativaDTO> actualizar(@PathVariable Long id, @RequestBody DetalleIniciativaDTO dto) {
    return new ResponseEntity<>(service.toDTO(service.actualizar(id, dto)), HttpStatus.OK);
}

@DeleteMapping ("/{id}")
public ResponseEntity<Void> Eliminar(@PathVariable Long id){
    service.eliminar(id);
    return new  ResponseEntity<>(HttpStatus.NO_CONTENT);
}
}
