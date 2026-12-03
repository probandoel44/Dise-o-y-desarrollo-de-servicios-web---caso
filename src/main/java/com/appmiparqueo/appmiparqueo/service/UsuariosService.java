package com.appmiparqueo.appmiparqueo.service;

import com.appmiparqueo.appmiparqueo.model.Fidelizacion;
import com.appmiparqueo.appmiparqueo.model.Usuarios;
import com.appmiparqueo.appmiparqueo.repository.FidelizacionRepository;
import com.appmiparqueo.appmiparqueo.repository.UsuariosRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuariosService {
    private final UsuariosRepository usuariosRepository;
    private final FidelizacionRepository fidelizacionRepository;

    public UsuariosService(UsuariosRepository usuariosRepository, FidelizacionRepository fidelizacionRepository) {
        this.usuariosRepository = usuariosRepository;
        this.fidelizacionRepository = fidelizacionRepository;
    }

    @Transactional
    public Usuarios crearCuenta(Usuarios usuario) {
        Usuarios saved = usuariosRepository.save(usuario);
        fidelizacionRepository.findByUsuario(saved).orElseGet(() -> {
            Fidelizacion fidelizacion = new Fidelizacion();
            fidelizacion.setUsuario(saved);
            fidelizacion.setPuntosAcumulados(0);
            fidelizacion.setNivel("basico");
            return fidelizacionRepository.save(fidelizacion);
        });
        return saved;
    }
}
