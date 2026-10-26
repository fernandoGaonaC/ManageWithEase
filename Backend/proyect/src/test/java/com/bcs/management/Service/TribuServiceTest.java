package com.bcs.management.Service;

import com.bcs.management.Entity.Talento;
import com.bcs.management.Entity.Tribu;
import com.bcs.management.Repository.TalentoRepository;
import com.bcs.management.Repository.TribuRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class) 
public class TribuServiceTest {

    @Mock 
    private TribuRepository tRepo;

    @Mock
    private TalentoRepository talentoRepo; 

    @InjectMocks 
    private TribuService tService;

    @Test 
    void guardar_DeberiaCrearTribuExitosamente_CuandoLosDatosSonValidos() {
   
        var dto = new TribuDTO(11111L, "tribu_prueba", "usuario_lider");
        
        var liderSimulado = new Talento();
        liderSimulado.setUsuario("usuario_lider");

        var tribuSimulada = new Tribu();
        tribuSimulada.setId_tribu(dto.id_tribu());
        tribuSimulada.setNombre(dto.nombre());
        tribuSimulada.setLider(liderSimulado);

   
        when(tRepo.existsById(dto.id_tribu())).thenReturn(false);
        when(talentoRepo.findByUsuario("usuario_lider")).thenReturn(Optional.of(liderSimulado));
        when(tRepo.save(any(Tribu.class))).thenReturn(tribuSimulada);
   
        var resultado = tService.guardar(dto);

        assertThat(resultado).isNotNull();
        assertThat(resultado.id_tribu()).isEqualTo(11111L);
        assertThat(resultado.nombre()).isEqualTo("tribu_prueba");
        assertThat(resultado.id_lider()).isEqualTo("usuario_lider");

        verify(tRepo, times(1)).existsById(dto.id_tribu());
        verify(talentoRepo, times(1)).findByUsuario("usuario_lider");
        verify(tRepo, times(1)).save(any(Tribu.class));
    }
}
