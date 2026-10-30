package com.bcs.management.Controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController 
@RequestMapping("/api/kpi") 
public class KPIController {
   
    public ResponseEntity obtenerKpi(){
        return new ResponseEntity<>("null",HttpStatus.OK);
    }



}
