package com.appmiparqueo.appmiparqueo.controller;

import com.appmiparqueo.appmiparqueo.model.Puesto;
import com.appmiparqueo.appmiparqueo.repository.PuestoRepository;
import com.appmiparqueo.appmiparqueo.service.ParqueaderoService;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class OcupacionController {

    private final PuestoRepository puestoRepository;
    private final ParqueaderoService parqueaderoService;

    public OcupacionController(PuestoRepository puestoRepository, ParqueaderoService parqueaderoService) {
        this.puestoRepository = puestoRepository;
        this.parqueaderoService = parqueaderoService;
    }

    @GetMapping("/ocupacion")
    public String showOcupacion(Model model) {
        parqueaderoService.reconciliarEstadosEspacios();
        model.addAttribute("title", "Estado de Ocupación");
        model.addAttribute("description", "Consulta en tiempo real la disponibilidad de cupos del parqueadero.");
        var puestos = puestoRepository.findAllByOrderByCodigoAsc();
        model.addAttribute("puestos", puestos);
        model.addAttribute("totalPuestos", puestos.size());
        model.addAttribute("puestosDisponibles", puestoRepository.countByEstado("disponible"));
        model.addAttribute("puestosOcupados", puestoRepository.countByEstado("ocupado"));
        model.addAttribute("puestosReservados", puestoRepository.countByEstado("reservado"));
        return "ocupacion";
    }

    @GetMapping("/ocupacion/estado-puestos")
    @ResponseBody
    public Map<String, Object> getEstadoPuestos() {
        parqueaderoService.reconciliarEstadosEspacios();
        var puestos = puestoRepository.findAllByOrderByCodigoAsc();
        Map<String, Object> estado = new LinkedHashMap<>();
        estado.put("totalPuestos", puestos.size());
        estado.put("puestosDisponibles", puestoRepository.countByEstado("disponible"));
        estado.put("puestosOcupados", puestoRepository.countByEstado("ocupado"));
        estado.put("puestosReservados", puestoRepository.countByEstado("reservado"));
        estado.put("puestos", puestos.stream().map(puesto -> {
            Map<String, Object> dato = new LinkedHashMap<>();
            dato.put("codigo", puesto.getCodigo());
            dato.put("estado", puesto.getEstado());
            dato.put("zona", puesto.getZona());
            dato.put("id", puesto.getId());
            return dato;
        }).toList());
        return estado;
    }

    @PostMapping("/ocupacion/estado")
    public String updateEstado(@RequestParam Integer id, @RequestParam String estado, RedirectAttributes redirectAttributes) {
        Puesto puesto = puestoRepository.findById(id).orElse(null);
        if (puesto == null || !Arrays.asList("disponible", "reservado", "mantenimiento").contains(estado)) {
            redirectAttributes.addFlashAttribute("error", "No se pudo actualizar el puesto.");
            return "redirect:/ocupacion";
        }
        if ("ocupado".equalsIgnoreCase(puesto.getEstado())) {
            redirectAttributes.addFlashAttribute("error", "Un puesto ocupado solo se libera registrando la salida del vehículo.");
            return "redirect:/ocupacion";
        }
        puesto.setEstado(estado);
        puestoRepository.save(puesto);
        redirectAttributes.addFlashAttribute("mensaje", "Disponibilidad del puesto actualizada.");
        return "redirect:/ocupacion";
    }
}
