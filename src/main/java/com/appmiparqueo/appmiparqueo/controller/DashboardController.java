package com.appmiparqueo.appmiparqueo.controller;

import com.appmiparqueo.appmiparqueo.repository.AlertaRepository;
import com.appmiparqueo.appmiparqueo.repository.MovimientoRepository;
import com.appmiparqueo.appmiparqueo.repository.PagoRepository;
import com.appmiparqueo.appmiparqueo.repository.PuestoRepository;
import com.appmiparqueo.appmiparqueo.service.ParqueaderoService;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class DashboardController {

    private final PuestoRepository puestoRepository;
    private final MovimientoRepository movimientoRepository;
    private final PagoRepository pagoRepository;
    private final AlertaRepository alertaRepository;
    private final ParqueaderoService parqueaderoService;

    public DashboardController(PuestoRepository puestoRepository, MovimientoRepository movimientoRepository,
            PagoRepository pagoRepository, AlertaRepository alertaRepository, ParqueaderoService parqueaderoService) {
        this.puestoRepository = puestoRepository;
        this.movimientoRepository = movimientoRepository;
        this.pagoRepository = pagoRepository;
        this.alertaRepository = alertaRepository;
        this.parqueaderoService = parqueaderoService;
    }

    @GetMapping("/dashboard")
    public String showDashboard(Model model) {
        parqueaderoService.reconciliarEstadosEspacios();
        model.addAttribute("title", "Dashboard");
        model.addAttribute("description", "Resumen general de la operación del parqueadero.");
        model.addAttribute("puestosDisponibles", puestoRepository.countByEstado("disponible"));
        model.addAttribute("puestosOcupados", puestoRepository.countByEstado("ocupado"));
        model.addAttribute("puestosReservados", puestoRepository.countByEstado("reservado"));
        model.addAttribute("ingresosActivos", movimientoRepository.countByFechaSalidaIsNull());
        model.addAttribute("alertasPendientes", alertaRepository.countByResueltaFalse());
        model.addAttribute("recaudo", pagoRepository.findTop100ByOrderByIdDesc().stream()
            .filter(pago -> "pagado".equalsIgnoreCase(pago.getEstadoPago())).map(pago -> pago.getMonto())
            .reduce(BigDecimal.ZERO, BigDecimal::add));
        model.addAttribute("movimientos", movimientoRepository.findTop100ByOrderByFechaIngresoDesc().stream().limit(10).toList());
        return "dashboard";
    }

    @GetMapping("/dashboard/estado-espacios")
    @ResponseBody
    public Map<String, Object> getEstadoEspacios() {
        parqueaderoService.reconciliarEstadosEspacios();
        Map<String, Object> estado = new LinkedHashMap<>();
        estado.put("puestosOcupados", puestoRepository.countByEstado("ocupado"));
        estado.put("puestosReservados", puestoRepository.countByEstado("reservado"));
        estado.put("puestosDisponibles", puestoRepository.countByEstado("disponible"));
        estado.put("ingresosActivos", movimientoRepository.countByFechaSalidaIsNull());
        estado.put("alertasPendientes", alertaRepository.countByResueltaFalse());
        estado.put("recaudo", pagoRepository.findTop100ByOrderByIdDesc().stream()
                .filter(pago -> "pagado".equalsIgnoreCase(pago.getEstadoPago()))
                .map(pago -> pago.getMonto())
                .reduce(BigDecimal.ZERO, BigDecimal::add));
        estado.put("movimientos", movimientoRepository.findTop100ByOrderByFechaIngresoDesc().stream()
                .limit(10)
                .map(movimiento -> {
                    Map<String, Object> dato = new LinkedHashMap<>();
                    dato.put("placa", movimiento.getPlaca());
                    dato.put("tipoVehiculo", movimiento.getTipoVehiculo());
                    dato.put("fechaIngreso", movimiento.getFechaIngreso() == null ? null : movimiento.getFechaIngreso().toString());
                    dato.put("puestoCodigo", movimiento.getPuestoCodigo());
                    dato.put("estado", movimiento.getEstado());
                    return dato;
                })
                .collect(java.util.stream.Collectors.toList()));
        return estado;
    }
}
