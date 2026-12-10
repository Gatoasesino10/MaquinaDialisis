package com.M.Dialisis.model;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class HistorialService {

    @Autowired
    private RepositoryHistorial historialRepository;

    @Autowired
    private RepositoryMaquinaDialisis maquinaDialisisRepository;

    @Autowired
    private RepositoryPaciente pacienteRepository;

    public List<Historial> getAllHistoriales() {
        return historialRepository.findAll();
    }

    public Historial getHistorial(Long id) {
        return historialRepository.findById(id).orElse(null);
    }

    public Historial addHistorial(Historial historial) {
        return historialRepository.saveAndFlush(historial);
    }

    @Transactional
    public Historial addHistorialConRelaciones(Historial historial, String dniPaciente, String idMaquina) {
        Historial guardado = historialRepository.saveAndFlush(historial);
        asociarRelaciones(guardado, dniPaciente, idMaquina);
        return guardado;
    }

    public Historial updateHistorial(Historial historial) {
        Historial existente = historialRepository.getReferenceById(historial.getIdSesion());
        existente.setFecha(historial.getFecha());
        existente.setDuracion(historial.getDuracion());
        existente.setGraficasEvolucion(historial.getGraficasEvolucion());
        existente.setResponsableInterrupcion(historial.getResponsableInterrupcion());
        if (historial.getPaciente() != null) {
            existente.setPaciente(historial.getPaciente());
        }
        if (historial.getMaquinaDialisis() != null) {
            existente.setMaquinaDialisis(historial.getMaquinaDialisis());
        }
        return historialRepository.saveAndFlush(existente);
    }

    @Transactional
    public void updateHistorialConRelaciones(Historial historial, String dniPaciente, String idMaquina) {
        Historial existente = historialRepository.findById(historial.getIdSesion()).orElse(null);
        if (existente != null) {
            existente.setFecha(historial.getFecha());
            existente.setDuracion(historial.getDuracion());
            existente.setGraficasEvolucion(historial.getGraficasEvolucion());
            existente.setResponsableInterrupcion(historial.getResponsableInterrupcion());
            historialRepository.saveAndFlush(existente);
            asociarRelaciones(existente, dniPaciente, idMaquina);
        }
    }

    private void asociarRelaciones(Historial historial, String dniPaciente, String idMaquina) {
        if (dniPaciente != null) {
            for (Paciente p : pacienteRepository.findAll()) {
                if (p.getHistoriales() != null && p.getHistoriales().removeIf(h -> h.getIdSesion().equals(historial.getIdSesion()))) {
                    pacienteRepository.saveAndFlush(p);
                }
            }
            if (!dniPaciente.isEmpty()) {
                Paciente paciente = pacienteRepository.findById(dniPaciente).orElse(null);
                if (paciente != null) {
                    historial.setPaciente(paciente);
                    if (paciente.getHistoriales() == null) {
                        paciente.setHistoriales(new ArrayList<>());
                    }
                    paciente.getHistoriales().add(historial);
                    pacienteRepository.saveAndFlush(paciente);
                }
            } else {
                historial.setPaciente(null);
            }
            historialRepository.saveAndFlush(historial);
        }

        if (idMaquina != null) {
            for (MaquinaDialisis m : maquinaDialisisRepository.findAll()) {
                if (m.getHistoriales() != null && m.getHistoriales().removeIf(h -> h.getIdSesion().equals(historial.getIdSesion()))) {
                    maquinaDialisisRepository.saveAndFlush(m);
                }
            }
            if (!idMaquina.isEmpty()) {
                MaquinaDialisis maquina = maquinaDialisisRepository.findById(idMaquina).orElse(null);
                if (maquina != null) {
                    historial.setMaquinaDialisis(maquina);
                    if (maquina.getHistoriales() == null) {
                        maquina.setHistoriales(new ArrayList<>());
                    }
                    maquina.getHistoriales().add(historial);
                    maquinaDialisisRepository.saveAndFlush(maquina);
                }
            } else {
                historial.setMaquinaDialisis(null);
            }
            historialRepository.saveAndFlush(historial);
        }
    }

    @Transactional
    public void removeHistorialID(Long id) {
        Historial historial = historialRepository.findById(id).orElse(null);
        if (historial != null) {
            for (MaquinaDialisis maquina : maquinaDialisisRepository.findAll()) {
                if (maquina.getHistoriales() != null && maquina.getHistoriales().removeIf(h -> h.getIdSesion().equals(id))) {
                    maquinaDialisisRepository.saveAndFlush(maquina);
                }
            }
            for (Paciente paciente : pacienteRepository.findAll()) {
                if (paciente.getHistoriales() != null && paciente.getHistoriales().removeIf(h -> h.getIdSesion().equals(id))) {
                    pacienteRepository.saveAndFlush(paciente);
                }
            }
            historialRepository.delete(historial);
            historialRepository.flush();
        }
    }
}