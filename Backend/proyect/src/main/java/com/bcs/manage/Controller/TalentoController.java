package com.bcs.manage.Controller;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import com.bcs.manage.Service.TalentoService;
import com.bcs.manage.Entity.Talento;


@RestController 
@RequestMapping("/api/talentos")
public class TalentoController {
    private  TalentoService TalentoService;
@RequestMapping(value = "/", method = RequestMethod.GET)
public String ObtenerTalentos() {
    return TalentoService.getAllTalentos().toString();
}
@RequestMapping(value = "/", method = RequestMethod.POST)
public String AgregarTalentos(@RequestBody Talento talento) {
    return new String();
}
@RequestMapping(value = "/{id}", method = RequestMethod.PUT)
public String ActualizarTalentos(@RequestParam String param) {
    return new String();
}
@RequestMapping(value = "/{id}", method = RequestMethod.DELETE)
public String EliminarTalentos(@RequestParam String param) {
    return new String();
}






}
