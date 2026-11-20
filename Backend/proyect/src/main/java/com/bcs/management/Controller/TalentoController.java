package com.bcs.management.Controller;

import java.util.List;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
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

import com.bcs.management.DTO.Talento.TalentoRequest;
import com.bcs.management.DTO.Talento.TalentoResponse;
import com.bcs.management.DTO.Talento.TalentoSeguimiento;
import com.bcs.management.Service.TalentoService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/talentos")
public class TalentoController {
    private enum cargo {APRENDIZ, JUNIOR, SEMISENIOR, SENIOR, LIDER}
    private enum rol {SCRUM_MASTER, PRODUCT_OWNER, LIDER_TECNICO, DESARROLLADOR, QA, ANALISTA_DE_NEGOCIO}

    private final TalentoService talentoService;

    public TalentoController(TalentoService talentoService) {
        this.talentoService = talentoService;
    }

    @GetMapping("/cargo")
    public ResponseEntity<cargo[]> obtenerCargos() {
        return new ResponseEntity<>(cargo.values(), HttpStatus.OK);
    }

    @GetMapping("/rol")
    public ResponseEntity<rol[]> obtenerRoles() {   
        return new ResponseEntity<>(rol.values(), HttpStatus.OK);
    }

    @GetMapping("/")
    public ResponseEntity<List<TalentoResponse>> obtenerTalentos() {
        return new ResponseEntity<>(talentoService.getAllTalentos(), HttpStatus.OK);
    }
/**
 *     @GetMapping("/")
 *  public ResponseEntity<Page<TalentoResponse>> obtenerTalentos(
 *     @PageableDefault(size = 4, page = 0)
 *    Pageable pageable
 *  ) {
 *      return new ResponseEntity<>(talentoService.getAllTalentosPage(pageable), HttpStatus.OK);
 *  }
 * 
 * 
 * 
 */





    @GetMapping("/{id}")
    public ResponseEntity<TalentoResponse> obtenerTalentoPorId(@PathVariable("id") Long id) {
        return new ResponseEntity<>(talentoService.getTalentoById(id), HttpStatus.OK);
    }

    @PostMapping("/")
    public ResponseEntity<TalentoResponse> agregarTalentos(@Valid @RequestBody TalentoRequest dto) {
        return new ResponseEntity<>(talentoService.saveTalento(dto), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TalentoResponse> actualizarTalentos(@PathVariable("id") Long id,
                                                              @Valid @RequestBody TalentoRequest dto) {
        return new ResponseEntity<>(talentoService.updateTalento(id, dto), HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarTalentos(@PathVariable("id") Long id) {
        talentoService.deleteTalento(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

 @GetMapping("/seguimiento")
public ResponseEntity<Page<TalentoSeguimiento>> obtenerTalentosSeguimiento(
        @ParameterObject 
        @PageableDefault(size = 10, page = 0, sort = "ocupacion", direction = Sort.Direction.DESC) 
        Pageable pageable) {
    return new ResponseEntity<>(talentoService.getAllTalentosorganizados(pageable), HttpStatus.OK);    
}

}
