package com.fiis.vprm.service;

import com.fiis.vprm.model.AsistenciaPuesto;
import com.fiis.vprm.model.Estudiante;
import com.fiis.vprm.model.Sesion;
import com.fiis.vprm.repository.AsistenciaPuestoRepository;
import com.fiis.vprm.repository.EstudianteRepository;
import com.fiis.vprm.repository.SesionRepository;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class AsistenciaService {

    private final SesionRepository sesionRepository;
    private final EstudianteRepository estudianteRepository;
    private final AsistenciaPuestoRepository puestoRepository;
    private final SimpMessagingTemplate messagingTemplate;

    private boolean sesionActiva = false;
    private Integer idSesionActual = null;

    public AsistenciaService(SesionRepository sesionRepository, EstudianteRepository estudianteRepository,
                             AsistenciaPuestoRepository puestoRepository, SimpMessagingTemplate messagingTemplate) {
        this.sesionRepository = sesionRepository;
        this.estudianteRepository = estudianteRepository;
        this.puestoRepository = puestoRepository;
        this.messagingTemplate = messagingTemplate;
    }

    public Sesion iniciarSesion(String nombre, Integer duracion) {
        Sesion nuevaSesion = new Sesion();
        nuevaSesion.setNombreSesion(nombre);
        nuevaSesion.setDuracionMinutos(duracion);
        nuevaSesion.setHoraInicio(LocalDateTime.now());
        Sesion guardada = sesionRepository.save(nuevaSesion);

        this.idSesionActual = guardada.getIdSesion();
        this.sesionActiva = true;

        // Inicializar los 2 módulos del prototipo como "Disponible" (Rojo)
        for (int i = 1; i <= 2; i++) {
            AsistenciaPuesto puesto = new AsistenciaPuesto();
            puesto.setSesion(guardada);
            puesto.setIdModulo(i);
            puesto.setEstadoActual("Disponible");
            puestoRepository.save(puesto);
        }

        notificarCambioPuestos();
        return guardada;
    }

    public Sesion finalizarSesion() {
        if (idSesionActual == null) return null;
        Optional<Sesion> sesionOpt = sesionRepository.findById(idSesionActual);
        if (sesionOpt.isPresent()) {
            Sesion sesion = sesionOpt.get();
            sesion.setHoraFin(LocalDateTime.now());
            Sesion finalizada = sesionRepository.save(sesion);
            
            this.sesionActiva = false;
            this.idSesionActual = null;
            
            notificarCambioPuestos();
            return finalizada;
        }
        return null;
    }

    public void registrarHuellaEnPuesto(Integer moduloId, Integer huellaId) {
        if (!sesionActiva) return;

        Optional<AsistenciaPuesto> puestoOpt = puestoRepository.findBySesionIdSesionAndIdModulo(idSesionActual, moduloId);
        if (puestoOpt.isPresent()) {
            AsistenciaPuesto puesto = puestoOpt.get();

            // Bloqueo: Si ya hay un alumno en este módulo, no permite cambios
            if (puesto.getEstudiante() != null) return;

            Optional<Estudiante> estudianteOpt = estudianteRepository.findByHuellaId(huellaId);
            if (estudianteOpt.isPresent()) {
                puesto.setEstudiante(estudianteOpt.get());
                puesto.setEstadoActual("Presente");
                puesto.setHoraRegistroHuella(LocalDateTime.now());
                puestoRepository.save(puesto);
                notificarCambioPuestos();
            }
        }
    }

    public void actualizarPresenciaSensor(Integer moduloId, boolean detectado) {
        if (!sesionActiva) return;

        Optional<AsistenciaPuesto> puestoOpt = puestoRepository.findBySesionIdSesionAndIdModulo(idSesionActual, moduloId);
        if (puestoOpt.isPresent()) {
            AsistenciaPuesto puesto = puestoOpt.get();
            
            // Solo actualiza si ya hay un estudiante registrado por huella
            if (puesto.getEstudiante() == null) return;

            String nuevoEstado = detectado ? "Presente" : "Ausencia temporal";
            if (!puesto.getEstadoActual().equals(nuevoEstado)) {
                puesto.setEstadoActual(nuevoEstado);
                puestoRepository.save(puesto);
                notificarCambioPuestos();
            }
        }
    }

    // Cronómetro en segundo plano: corre cada 1 segundo para acumular los tiempos exactos
    @Scheduled(fixedRate = 1000)
    public void acumularTiempos() {
        if (!sesionActiva) return;

        List<AsistenciaPuesto> puestos = puestoRepository.findBySesionIdSesion(idSesionActual);
        for (AsistenciaPuesto puesto : puestos) {
            if (puesto.getEstudiante() == null) continue;

            if ("Presente".equals(puesto.getEstadoActual())) {
                puesto.setTiempoPresenteSeg(puesto.getTiempoPresenteSeg() + 1);
            } else if ("Ausencia temporal".equals(puesto.getEstadoActual())) {
                puesto.setTiempoAusenciaSeg(puesto.getTiempoAusenciaSeg() + 1);
            }
            puestoRepository.save(puesto);
        }
        notificarCambioPuestos();
    }

    public List<AsistenciaPuesto> obtenerPuestosActuales() {
        if (idSesionActual == null) return List.of();
        return puestoRepository.findBySesionIdSesion(idSesionActual);
    }

    private void notificarCambioPuestos() {
        messagingTemplate.convertAndSend("/topic/puestos", obtenerPuestosActuales());
    }

    public boolean isSesionActiva() { return sesionActiva; }
}