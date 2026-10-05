package com.bcs.managment.Service;
import org.springframework.stereotype.Service;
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

    public Talento saveTalento(Talento talento) {
        return talentoRepository.save(talento);
    }
    public void deleteTalentoById(String id) {
        talentoRepository.deleteById(id);
    }
    public Talento updateTalento(Talento talento) {
        return talentoRepository.save(talento);
    }
}