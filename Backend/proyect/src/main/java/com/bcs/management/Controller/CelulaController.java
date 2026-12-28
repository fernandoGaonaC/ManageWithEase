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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.bcs.management.DTO.Celula.CelulaFiltro;
import com.bcs.management.DTO.Celula.CelulaRequest;
import com.bcs.management.DTO.Celula.CelulaResponse;
import com.bcs.management.Service.CelulaService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/celula")
public class CelulaController {

    private final CelulaService service;

    public CelulaController(CelulaService service) {
        this.service = service;
    }

    @GetMapping("/")
    public ResponseEntity<List<CelulaResponse>> listar() {
        return new ResponseEntity<>(service.getAllCelulas(), HttpStatus.OK);
    }

    @GetMapping("/paginado")
    public ResponseEntity<Page<CelulaResponse>> listarPaginado(
            @ParameterObject @PageableDefault(size = 10, page = 0, sort = "id_celula", direction = Sort.Direction.ASC) Pageable pageable,
            @RequestParam(name = "q", required = false) String q,
            @RequestParam(name = "tribu", required = false) Long tribu,
            @RequestParam(name = "lider", required = false) Long lider,
            @RequestParam(name = "talentoRequeridoMin", required = false) Integer talentoRequeridoMin,
            @RequestParam(name = "talentoRequeridoMax", required = false) Integer talentoRequeridoMax) {
        CelulaFiltro filtro = new CelulaFiltro(q, tribu, lider, talentoRequeridoMin, talentoRequeridoMax);
        return new ResponseEntity<>(service.getAllCelulas(pageable, filtro), HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CelulaResponse> buscarPorId(@PathVariable("id") long id) {
        return new ResponseEntity<>(service.getCelulaById(id), HttpStatus.OK);
    }

    @PostMapping("/")
    public ResponseEntity<CelulaResponse> agregar(@Valid @RequestBody CelulaRequest dto) {
        return new ResponseEntity<>(service.guardar(dto), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CelulaResponse> actualizar(@PathVariable("id") long id,
                                                     @Valid @RequestBody CelulaRequest dto) {
        return new ResponseEntity<>(service.actualizar(id, dto), HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable("id") long id) {
        service.eliminarCelula(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
