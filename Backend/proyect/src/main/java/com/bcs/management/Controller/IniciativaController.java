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

import com.bcs.management.DTO.Iniciativa.IniciativaFiltro;
import com.bcs.management.DTO.Iniciativa.IniciativaRequest;
import com.bcs.management.DTO.Iniciativa.IniciativaResponse;
import com.bcs.management.Service.IniciativaService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("api/iniciativa")
public class IniciativaController {

    private final IniciativaService service;

    public IniciativaController(IniciativaService service) {
        this.service = service;
    }

    @GetMapping("/")
    public ResponseEntity<List<IniciativaResponse>> listar() {
        return new ResponseEntity<>(service.getAllIniciativas(), HttpStatus.OK);
    }

    @GetMapping("/paginado")
    public ResponseEntity<Page<IniciativaResponse>> listarPaginado(
            @ParameterObject @PageableDefault(size = 10, page = 0, sort = "id", direction = Sort.Direction.ASC) Pageable pageable,
            @RequestParam(name = "q", required = false) String q,
            @RequestParam(name = "estado", required = false) List<String> estado,
            @RequestParam(name = "celula", required = false) Long celula,
            @RequestParam(name = "lider", required = false) Long lider,
            @RequestParam(name = "avanceMin", required = false) Double avanceMin,
            @RequestParam(name = "avanceMax", required = false) Double avanceMax) {
        IniciativaFiltro filtro = new IniciativaFiltro(
                q, estado, celula, lider, avanceMin, avanceMax);
        return new ResponseEntity<>(service.getAllIniciativas(pageable, filtro), HttpStatus.OK);
    }

    @GetMapping("/{idPlanview}")
    public ResponseEntity<IniciativaResponse> buscarPorId(@PathVariable("idPlanview") long idPlanview) {
        return new ResponseEntity<>(service.getIniciativaById(idPlanview), HttpStatus.OK);
    }

    @PostMapping("/")
    public ResponseEntity<IniciativaResponse> agregar(@Valid @RequestBody IniciativaRequest dto) {
        return new ResponseEntity<>(service.guardar(dto), HttpStatus.CREATED);
    }

    @PutMapping("/{idPlanview}")
    public ResponseEntity<IniciativaResponse> actualizar(@PathVariable("idPlanview") long idPlanview,
                                                         @Valid @RequestBody IniciativaRequest dto) {
        return new ResponseEntity<>(service.actualizarIniciativa(idPlanview, dto), HttpStatus.OK);
    }

    @DeleteMapping("/{idPlanview}")
    public ResponseEntity<Void> eliminar(@PathVariable("idPlanview") long idPlanview) {
        service.eliminarIniciativa(idPlanview);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
