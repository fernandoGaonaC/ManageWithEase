package com.bcs.managment.Service;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import com.bcs.managment.Entity.Talento;
import com.bcs.managment.Repository.TalentoRepositor;

@Service
public class TalentoService {

    private TalentoRepositor talentoRepository;

    public TalentoService(TalentoRepositor talentoRepository) {
        this.talentoRepository = talentoRepository;
    }
    public List<Talento> getAllTalentos() {
        return talentoRepository.findAll();
    }
    @Transactional
    public Talento saveTalento(Talento talento) {
        return talentoRepository.save(talento);
    }
    @Transactional 
    public void deleteTalentoById(String id) {
        talentoRepository.deleteById(id);
    }
    @Transactional
    public Talento updateTalento(Talento talento) {
        return talentoRepository.save(talento);
    }
}