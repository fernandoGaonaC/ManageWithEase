package com.bcs.managment.Controller;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.PathVariable; 
import com.bcs.managment.Service.TalentoService;
import com.bcs.managment.Entity.Talento;
import java.util.List;

@RestController 
@RequestMapping("/api/talentos")
public class TalentoController {

    private final TalentoService talentoService;

    public TalentoController(TalentoService talentoService) {
        this.talentoService = talentoService;
    }

    @RequestMapping(value = "/", method = RequestMethod.GET)
    public List<Talento> ObtenerTalentos() { 
        return talentoService.getAllTalentos();
    }

    @RequestMapping(value = "/", method = RequestMethod.POST)
    public Talento AgregarTalentos(@RequestBody Talento talento) {
        return talentoService.saveTalento(talento);
    }

    @RequestMapping(value = "/{id}", method = RequestMethod.PUT)
    public void ActualizarTalentos(@PathVariable String id) { 

    }

    @RequestMapping(value = "/{id}", method = RequestMethod.DELETE)
    public void EliminarTalentos(@PathVariable String id) {
         talentoService.deleteTalentoById(id);
    }
}
