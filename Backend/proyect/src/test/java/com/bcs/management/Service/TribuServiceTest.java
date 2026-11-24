package com.bcs.management.Service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.bcs.management.DTO.Tribu.TribuRequest;
import com.bcs.management.Entity.Talento;
import com.bcs.management.Entity.Tribu;
import com.bcs.management.Repository.TalentoRepository;
import com.bcs.management.Repository.TribuRepository;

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
        var dto = new TribuRequest("tribu_prueba", 7L, "COD123");

        var liderSimulado = new Talento();
        liderSimulado.setId(7L);
        liderSimulado.setUsuario("usuario_lider");

        when(tRepo.existsByCodigo("COD123")).thenReturn(false);
        when(talentoRepo.findById(7L)).thenReturn(Optional.of(liderSimulado));
        when(tRepo.save(any(Tribu.class))).thenAnswer(invocation -> {
            Tribu tribu = invocation.getArgument(0);
            tribu.setId_tribu(1L);
            return tribu;
        });

        var resultado = tService.guardar(dto);

        assertThat(resultado).isNotNull();
        assertThat(resultado.id_tribu()).isEqualTo(1L);
        assertThat(resultado.nombre()).isEqualTo("tribu_prueba");
        assertThat(resultado.id_lider()).isEqualTo(7L);
        assertThat(resultado.Codigo()).isEqualTo("COD123");

        verify(talentoRepo).findById(7L);
        verify(tRepo).save(any(Tribu.class));
    }
}
