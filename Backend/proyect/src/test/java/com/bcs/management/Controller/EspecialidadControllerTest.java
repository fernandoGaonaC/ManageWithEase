package com.bcs.management.Controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.bcs.management.DTO.Especialidad.EspecialidadRequest;
import com.bcs.management.DTO.Especialidad.EspecialidadResponse;
import com.bcs.management.Service.EspecialidadService;

@WebMvcTest(EspecialidadController.class)
class EspecialidadControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EspecialidadService especialidadService;

    @Test
    void testCrear() throws Exception {
        when(especialidadService.crear(any(EspecialidadRequest.class)))
                .thenReturn(new EspecialidadResponse(1L, "Backend", "Tecnología"));

        var jsonRequestBody = """
                {
                  "nombre": "Backend",
                  "area": "Tecnología"
                }
                """;

        mockMvc.perform(post("/api/especialidades/")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequestBody))
                .andExpect(status().isCreated());
    }
}
