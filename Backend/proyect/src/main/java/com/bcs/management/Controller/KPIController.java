package com.bcs.management.Controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bcs.management.DTO.Kpi.KpiResponse;
import com.bcs.management.DTO.Kpi.OcupacionEmpresaResumenResponse;
import com.bcs.management.Service.KPIService;

@RestController
@RequestMapping("/api/kpi")
public class KPIController {

    private final KPIService service;

    public KPIController(KPIService service) {
        this.service = service;
    }

    @GetMapping({ "", "/" })
    public ResponseEntity<List<KpiResponse>> obtenerKpis() {
        return new ResponseEntity<>(service.obtenerKpis(), HttpStatus.OK);
    }

    @GetMapping("/ocupacion-empresa")
    public ResponseEntity<OcupacionEmpresaResumenResponse> obtenerOcupacionPorEmpresa() {
        return new ResponseEntity<>(service.obtenerOcupacionPorEmpresa(), HttpStatus.OK);
    }
}
