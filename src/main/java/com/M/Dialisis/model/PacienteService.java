package com.M.Dialisis.model;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PacienteService {

    @Autowired
    RepositoryPaciente repositoryPaciente;

    @Autowired
    RepositoryMaquinaDialisis repositoryMaquinaDialisis;

    @Autowired
    RepositoryPersonalSanitario repositoryPersonalSanitario;

    public List<Paciente> getAllPacientes() {
        return repositoryPaciente.findAll();
    }

    public Paciente getPaciente(String dni) {
        return repositoryPaciente.getReferenceById(dni);
    }

    public Paciente addPaciente(Paciente p) {
        return repositoryPaciente.saveAndFlush(p);
    }

    public void updatePaciente(Paciente p) {
        Paciente paciente = repositoryPaciente.getReferenceById(p.getDni());
        paciente.setPesoSeco(p.getPesoSeco());
        paciente.setPeso(p.getPeso());
        paciente.setAltura(p.getAltura());
        paciente.setEdad(p.getEdad());
        paciente.setSexo(p.getSexo());
        paciente.setRutinaActual(p.getRutinaActual());
        paciente.setDialisisEnCurso(p.isDialisisEnCurso());
        if (p.getHistoriales() != null) {
            paciente.setHistoriales(p.getHistoriales());
        }
        repositoryPaciente.saveAndFlush(paciente);
    }

    @Transactional
    public void removePaciente(Paciente p) {
        if (p != null && p.getDni() != null) {
            removePacienteID(p.getDni());
        }
    }

    @Transactional
    public void removePacienteID(String dni) {
        Paciente paciente = repositoryPaciente.findById(dni).orElse(null);
        if (paciente != null) {
            // 1. Desasignar el paciente de cualquier Máquina de Diálisis que lo tenga
            for (MaquinaDialisis maquina : repositoryMaquinaDialisis.findAll()) {
                if (maquina.getPaciente() != null && maquina.getPaciente().getDni().equals(dni)) {
                    maquina.setPaciente(null);
                    repositoryMaquinaDialisis.saveAndFlush(maquina);
                }
            }

            // 2. Desvincular de sus Historiales
            if (paciente.getHistoriales() != null) {
                for (Historial h : paciente.getHistoriales()) {
                    h.setPaciente(null);
                }
                paciente.getHistoriales().clear();
            }

            // 3. Quitar de la lista de Personal Sanitario si estuviera asignado
            for (PersonalSanitario ps : repositoryPersonalSanitario.findAll()) {
                if (ps.getPacientes() != null && ps.getPacientes().removeIf(p -> p.getDni().equals(dni))) {
                    repositoryPersonalSanitario.saveAndFlush(ps);
                }
            }
            paciente.setPersonalSanitario(null);

            repositoryPaciente.saveAndFlush(paciente);
            repositoryPaciente.delete(paciente);
        }
    }
}