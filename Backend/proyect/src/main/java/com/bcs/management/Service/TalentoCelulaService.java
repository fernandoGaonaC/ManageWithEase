package com.bcs.management.Service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.bcs.management.DTO.CelulaConteoDTO;
import com.bcs.management.DTO.TalentoCelulaDTO;
import com.bcs.management.Entity.Celula;
import com.bcs.management.Entity.Talento;
import com.bcs.management.Entity.TalentoCelula;
import com.bcs.management.Repository.CelulaRepository;
import com.bcs.management.Repository.TalentoCelulaRepository;
import com.bcs.management.Repository.TalentoRepository;


@Service
public class TalentoCelulaService {
    private final TalentoCelulaRepository t_repo;
    private final TalentoRepository ta_repo;
    private final CelulaRepository c_repo;

    public TalentoCelulaService(TalentoCelulaRepository t_repo, 
                                TalentoRepository ta_repo, 
                                CelulaRepository c_repo) {
        this.t_repo = t_repo;
        this.ta_repo = ta_repo;
        this.c_repo = c_repo;
    }


    public List<TalentoCelula> listarTodo() {
        return t_repo.findAll();
    }

    public TalentoCelula agregar(TalentoCelulaDTO dto) {
        Celula cel = c_repo.findById(dto.getId_celula())
                .orElseThrow(() -> new RuntimeException("No se pudo encontrar la célula"));
        Talento tal = ta_repo.findById(dto.getId_talento())
                .orElseThrow(() -> new RuntimeException("No se ha encontrado el talento asignado"));

        TalentoCelula talentoc = new TalentoCelula();
        talentoc.setCelula(cel);
        talentoc.setTalento(tal);
        return t_repo.save(talentoc);
    }

    public TalentoCelula buscarPorId(long id) {

        return t_repo.findById(id)
                .orElseThrow(() -> new RuntimeException("No se ha encontrado este dato"));
    }

    public void eliminar(Long id) {
        t_repo.deleteById(id);
    }

    public TalentoCelula actualizar(Long id, TalentoCelulaDTO dto) {

        TalentoCelula tal_c = t_repo.findById(id)
                .orElseThrow(() -> new RuntimeException("No se encuentra el registro a editar"));

        Celula cel = c_repo.findById(dto.getId_celula())
                .orElseThrow(() -> new RuntimeException("No se pudo encontrar la nueva célula"));
        Talento tal = ta_repo.findById(dto.getId_talento())
                .orElseThrow(() -> new RuntimeException("No se ha encontrado el nuevo talento asignado"));

        tal_c.setCelula(cel);
        tal_c.setTalento(tal);

        return t_repo.save(tal_c);
    }
     public List<CelulaConteoDTO>ObtenerConteo () {
        return t_repo.obtenerConteoPorTodasLasCelulas();
    }

    public List<TalentoCelula> obtenerPorCelula(Long idCelula) {
        return t_repo.findByCelulaIdCelula(idCelula);
    }
}

