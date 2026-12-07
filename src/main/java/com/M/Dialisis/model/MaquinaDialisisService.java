package com.M.Dialisis.model;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MaquinaDialisisService {

    @Autowired
    RepositoryMaquinaDialisis repositoryMaquinaDialisis;

    @Autowired
    RepositoryPaciente repositoryPaciente;

    @Autowired
    RepositoryPersonalSanitario repositoryPersonalSanitario;

    @Autowired
    RepositoryTecnico repositoryTecnico;

    public List<MaquinaDialisis> getAllMaquinasDialisis() {
        return repositoryMaquinaDialisis.findAll();
    }

    public MaquinaDialisis getMaquinaDialisis(String id) {
        return repositoryMaquinaDialisis.getReferenceById(id);
    }

    public MaquinaDialisis addMaquinaDialisis(MaquinaDialisis m) {
        return repositoryMaquinaDialisis.saveAndFlush(m);
    }

    @Transactional
    public MaquinaDialisis addMaquinaDialisisConRelaciones(MaquinaDialisis m, String dniPaciente, String idPersonal, String idTecnico) {
        MaquinaDialisis guardada = repositoryMaquinaDialisis.saveAndFlush(m);
        asociarRelaciones(guardada, dniPaciente, idPersonal, idTecnico);
        return guardada;
    }

    public void updateMaquinaDialisis(MaquinaDialisis m) {
        MaquinaDialisis maquina = repositoryMaquinaDialisis.getReferenceById(m.getId());
        maquina.setEstadoVia(m.isEstadoVia());
        maquina.setAlimentacionOk(m.isAlimentacionOk());
        maquina.setNivelAgua(m.getNivelAgua());
        maquina.setTemperatura(m.getTemperatura());
        maquina.setFlujoSanguineo(m.getFlujoSanguineo());
        maquina.setAireDetectado(m.isAireDetectado());
        maquina.setEnFuncionamiento(m.isEnFuncionamiento());
        if (m.getHistoriales() != null) {
            maquina.setHistoriales(m.getHistoriales());
        }
        repositoryMaquinaDialisis.saveAndFlush(maquina);
    }

    @Transactional
    public void updateMaquinaDialisisConRelaciones(MaquinaDialisis m, String dniPaciente, String idPersonal, String idTecnico) {
        MaquinaDialisis maquina = repositoryMaquinaDialisis.findById(m.getId()).orElse(null);
        if (maquina != null) {
            maquina.setEstadoVia(m.isEstadoVia());
            maquina.setAlimentacionOk(m.isAlimentacionOk());
            maquina.setNivelAgua(m.getNivelAgua());
            maquina.setTemperatura(m.getTemperatura());
            maquina.setFlujoSanguineo(m.getFlujoSanguineo());
            maquina.setAireDetectado(m.isAireDetectado());
            maquina.setEnFuncionamiento(m.isEnFuncionamiento());
            repositoryMaquinaDialisis.saveAndFlush(maquina);
            asociarRelaciones(maquina, dniPaciente, idPersonal, idTecnico);
        }
    }

    private void asociarRelaciones(MaquinaDialisis maquina, String dniPaciente, String idPersonal, String idTecnico) {
        if (dniPaciente != null) {
            if (!dniPaciente.isEmpty()) {
                // Como es @OneToOne, desasignamos ese paciente de cualquier otra máquina
                for (MaquinaDialisis otra : repositoryMaquinaDialisis.findAll()) {
                    if (!otra.getId().equals(maquina.getId()) && otra.getPaciente() != null
                            && otra.getPaciente().getDni().equals(dniPaciente)) {
                        otra.setPaciente(null);
                        repositoryMaquinaDialisis.saveAndFlush(otra);
                    }
                }
                Paciente paciente = repositoryPaciente.findById(dniPaciente).orElse(null);
                maquina.setPaciente(paciente);
            } else {
                maquina.setPaciente(null);
            }
        }

        if (idPersonal != null) {
            for (PersonalSanitario ps : repositoryPersonalSanitario.findAll()) {
                if (ps.getMaquinas() != null && ps.getMaquinas().removeIf(maq -> maq.getId().equals(maquina.getId()))) {
                    repositoryPersonalSanitario.saveAndFlush(ps);
                }
            }
            if (!idPersonal.isEmpty()) {
                PersonalSanitario personal = repositoryPersonalSanitario.findById(idPersonal).orElse(null);
                maquina.setPersonalSanitario(personal);
                if (personal != null) {
                    if (personal.getMaquinas() == null) {
                        personal.setMaquinas(new ArrayList<>());
                    }
                    personal.getMaquinas().add(maquina);
                    repositoryPersonalSanitario.saveAndFlush(personal);
                }
            } else {
                maquina.setPersonalSanitario(null);
            }
        }

        if (idTecnico != null) {
            for (Tecnico t : repositoryTecnico.findAll()) {
                if (t.getMaquinas() != null && t.getMaquinas().removeIf(maq -> maq.getId().equals(maquina.getId()))) {
                    repositoryTecnico.saveAndFlush(t);
                }
            }
            if (!idTecnico.isEmpty()) {
                Tecnico tecnico = repositoryTecnico.findById(idTecnico).orElse(null);
                maquina.setTecnico(tecnico);
                if (tecnico != null) {
                    if (tecnico.getMaquinas() == null) {
                        tecnico.setMaquinas(new ArrayList<>());
                    }
                    tecnico.getMaquinas().add(maquina);
                    repositoryTecnico.saveAndFlush(tecnico);
                }
            } else {
                maquina.setTecnico(null);
            }
        }

        repositoryMaquinaDialisis.saveAndFlush(maquina);
    }

    @Transactional
    public void removeMaquinaDialisis(MaquinaDialisis m) {
        if (m != null && m.getId() != null) {
            removeMaquinaDialisisID(m.getId());
        }
    }

    @Transactional
    public void removeMaquinaDialisisID(String id) {
        MaquinaDialisis maquina = repositoryMaquinaDialisis.findById(id).orElse(null);
        if (maquina != null) {
            if (maquina.getHistoriales() != null) {
                for (Historial h : maquina.getHistoriales()) {
                    h.setMaquinaDialisis(null);
                }
                maquina.getHistoriales().clear();
            }
            for (PersonalSanitario ps : repositoryPersonalSanitario.findAll()) {
                if (ps.getMaquinas() != null && ps.getMaquinas().removeIf(maq -> maq.getId().equals(id))) {
                    repositoryPersonalSanitario.saveAndFlush(ps);
                }
            }
            for (Tecnico t : repositoryTecnico.findAll()) {
                if (t.getMaquinas() != null && t.getMaquinas().removeIf(maq -> maq.getId().equals(id))) {
                    repositoryTecnico.saveAndFlush(t);
                }
            }
            maquina.setPaciente(null);
            maquina.setPersonalSanitario(null);
            maquina.setTecnico(null);
            repositoryMaquinaDialisis.saveAndFlush(maquina);
            repositoryMaquinaDialisis.delete(maquina);
        }
    }
}