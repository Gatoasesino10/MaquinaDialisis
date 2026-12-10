package com.M.Dialisis.model;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TecnicoService {

    @Autowired
    RepositoryTecnico repositoryTecnico;

    public List<Tecnico> getAllTecnicos() {
        return repositoryTecnico.findAll();
    }

    public Tecnico getTecnico(String id) {
        return repositoryTecnico.getReferenceById(id);
    }

    public Tecnico addTecnico(Tecnico t) {
        return repositoryTecnico.saveAndFlush(t);
    }

    public void updateTecnico(Tecnico t) {
        Tecnico tecnico = repositoryTecnico.getReferenceById(t.getId());
        tecnico.setIdMaquinaAsignada(t.getIdMaquinaAsignada());
        tecnico.setEstadoVia(t.isEstadoVia());
        tecnico.setAlimentacionOk(t.isAlimentacionOk());
        repositoryTecnico.saveAndFlush(tecnico);
    }

    @Transactional
    public void removeTecnico(Tecnico t) {
        if (t != null && t.getId() != null) {
            removeTecnicoID(t.getId());
        }
    }

    @Transactional
    public void removeTecnicoID(String id) {
        Tecnico tecnico = repositoryTecnico.findById(id).orElse(null);
        if (tecnico != null) {
            if (tecnico.getMaquinas() != null) {
                for (MaquinaDialisis m : tecnico.getMaquinas()) {
                    m.setTecnico(null);
                }
                tecnico.getMaquinas().clear();
                repositoryTecnico.saveAndFlush(tecnico);
            }
            repositoryTecnico.delete(tecnico);
        }
    }
}