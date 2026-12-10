package com.M.Dialisis.model;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PersonalSanitarioService {

    @Autowired
    RepositoryPersonalSanitario repositoryPersonalSanitario;

    public List<PersonalSanitario> getAllPersonalSanitario() {
        return repositoryPersonalSanitario.findAll();
    }

    public PersonalSanitario getPersonalSanitario(String id) {
        return repositoryPersonalSanitario.getReferenceById(id);
    }

    public PersonalSanitario addPersonalSanitario(PersonalSanitario p) {
        return repositoryPersonalSanitario.saveAndFlush(p);
    }

    public void updatePersonalSanitario(PersonalSanitario p) {
        PersonalSanitario personal = repositoryPersonalSanitario.getReferenceById(p.getId());
        personal.setUltimaTemperatura(p.getUltimaTemperatura());
        personal.setAireDetectado(p.isAireDetectado());
        personal.setDialisisActiva(p.isDialisisActiva());
        personal.setAmbulanciaEnCamino(p.isAmbulanciaEnCamino());
        repositoryPersonalSanitario.saveAndFlush(personal);
    }

    @Transactional
    public void removePersonalSanitario(PersonalSanitario p) {
        if (p != null && p.getId() != null) {
            removePersonalSanitarioID(p.getId());
        }
    }

    @Transactional
    public void removePersonalSanitarioID(String id) {
        PersonalSanitario personal = repositoryPersonalSanitario.findById(id).orElse(null);
        if (personal != null) {
            if (personal.getPacientes() != null) {
                for (Paciente p : personal.getPacientes()) {
                    p.setPersonalSanitario(null);
                }
                personal.getPacientes().clear();
            }
            if (personal.getMaquinas() != null) {
                for (MaquinaDialisis m : personal.getMaquinas()) {
                    m.setPersonalSanitario(null);
                }
                personal.getMaquinas().clear();
            }
            repositoryPersonalSanitario.saveAndFlush(personal);
            repositoryPersonalSanitario.delete(personal);
        }
    }
}