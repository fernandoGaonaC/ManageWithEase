package com.bcs.managment.Controller;

import java.util.ArrayList;
import java.util.List;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bcs.managment.Entity.Iniciativa;
import org.springframework.web.bind.annotation.RequestMethod;
import com.bcs.managment.Service.IniciativaService;
@RestController 
@RequestMapping("api/iniciativa")
public class IniciativaController {
    private final  IniciativaService service;

public IniciativaController(IniciativaService service){
this.service=service;
}


    @RequestMapping(value = "/", method = RequestMethod.GET)
    public List<Iniciativa>listar(@RequestBody Iniciativa iniciativa){
        return service.getAllIniciativas();
    }

     @RequestMapping(value = "/", method = RequestMethod.POST)
    public Iniciativa  agregar(@RequestBody Iniciativa iniciativa){
        return service.guardar(iniciativa);
}

    @RequestMapping(value = "/{id}", method = RequestMethod.DELETE)
    public void  Eliminar(@PathVariable  long id){
        service.eliminarIniciativa(id);
}
}