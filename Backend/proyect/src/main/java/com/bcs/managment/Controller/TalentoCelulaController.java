package com.bcs.managment.Controller;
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
import org.springframework.web.bind.annotation.RequestParam;

import com.bcs.managment.Service.TalentoCelulaService;
import lombok.RequiredArgsConstructor;

import com.bcs.managment.DTO.TalentoCelulaDTO;
import com.bcs.managment.Entity.TalentoCelula;

@RequestMapping ("api/TalentoCel")
@RequiredArgsConstructor 
public class TalentoCelulaController {
  private final TalentoCelulaService t_service;
    
  @GetMapping("/")
  public ResponseEntity<List<TalentoCelula>> listar() {
    List<TalentoCelula>lista =t_service.listarTodo();
      return new ResponseEntity<>(lista,HttpStatus.OK);
  }
  @GetMapping("/{id}")
  public String getMethodName(@RequestParam String param) {
      return new String();
  }
  @PostMapping("/")
  public String postMethodName(@RequestBody  TalentoCelulaDTO dto) {
      t_service.Agregar(dto);
      
      return entity;
  }
  @PutMapping("/{id}")
  public String actualizar(@PathVariable String id, @RequestBody String entity) {
      //TODO: process PUT request
      
      return entity;
  }

  @DeleteMapping ("/{id}")
  public ResponseEntity eliminar(){
    return new  ResponseEntity<>(HttpStatus.NO_CONTENT);
  }
  
  
}
