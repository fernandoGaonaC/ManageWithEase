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

import com.bcs.management.Service.TalentoCelulaService;
import com.bcs.management.DTO.CelulaConteoDTO;
import com.bcs.management.DTO.TalentoCelulaDTO;
import com.bcs.management.DTO.CelulaConteoDTO;
import com.bcs.management.Entity.TalentoCelula;
import org.springframework.web.bind.annotation.RequestParam;


@RestController
@RequestMapping("api/talentoCel")

public class TalentoCelulaController {

    private final TalentoCelulaService t_service;
public TalentoCelulaController (TalentoCelulaService t_service){
    this.t_service=t_service;
}

    @GetMapping("/")
    public ResponseEntity<List<TalentoCelula>> listar() {
        List<TalentoCelula> lista = t_service.listarTodo();
        return new ResponseEntity<>(lista, HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TalentoCelula> obtenerPorId(@PathVariable Long id) {
        // Nota: Asegúrate de tener este método en tu servicio. Ajusta el tipo de dato (Long/String) según tu Entidad.
        TalentoCelula talento = t_service.buscarPorId(id); 
        return new ResponseEntity<>(talento, HttpStatus.OK);
    }

    @PostMapping("/")
    public ResponseEntity<Void> agregar(@RequestBody TalentoCelulaDTO dto) {
        t_service.agregar(dto);
        return new ResponseEntity<>(HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Void> actualizar(@PathVariable Long id, @RequestBody TalentoCelulaDTO dto) {
        // Nota: Asegúrate de implementar la lógica de actualización en tu servicio pasando el ID y el DTO
        t_service.actualizar(id, dto);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        t_service.eliminar(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
    @GetMapping("/conteo/")
    public ResponseEntity<List<CelulaConteoDTO>> generarConteo() {
        List<CelulaConteoDTO> estadisticas = t_service.ObtenerConteo();
          return ResponseEntity.ok(estadisticas);
    }

    @GetMapping("/celula/{idCelula}")
    public ResponseEntity<List<TalentoCelula>> obtenerPorCelula(@PathVariable Long idCelula) {
        List<TalentoCelula> lista = t_service.obtenerPorCelula(idCelula);
        return ResponseEntity.ok(lista);
    }
}
