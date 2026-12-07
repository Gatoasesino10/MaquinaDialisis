package com.M.Dialisis.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;

@Entity
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class PersonalSanitario {

    @Id
    private String id; 

    private Float ultimaTemperatura;
    private Boolean aireDetectado;
    private Boolean dialisisActiva;
    private Boolean ambulanciaEnCamino;

    @OneToMany
    @JsonIgnore
    private List<Paciente> pacientes;

    @OneToMany
    @JsonIgnore
    private List<MaquinaDialisis> maquinas;

    public PersonalSanitario() {
        ultimaTemperatura = 0.0f;
        aireDetectado = false;
        dialisisActiva = false;
        ambulanciaEnCamino = false;
    }

    public PersonalSanitario(String id, Float ultimaTemperatura, Boolean aireDetectado,
                             Boolean dialisisActiva, Boolean ambulanciaEnCamino) {
        this.id = id;
        this.ultimaTemperatura = ultimaTemperatura;
        this.aireDetectado = aireDetectado;
        this.dialisisActiva = dialisisActiva;
        this.ambulanciaEnCamino = ambulanciaEnCamino;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public float getUltimaTemperatura() { return ultimaTemperatura; }
    public void setUltimaTemperatura(Float ultimaTemperatura) { this.ultimaTemperatura = ultimaTemperatura; }

    public boolean isAireDetectado() { return aireDetectado; }
    public void setAireDetectado(Boolean aireDetectado) { this.aireDetectado = aireDetectado; }

    public boolean isDialisisActiva() { return dialisisActiva; }
    public void setDialisisActiva(Boolean dialisisActiva) { this.dialisisActiva = dialisisActiva; }

    public boolean isAmbulanciaEnCamino() { return ambulanciaEnCamino; }
    public void setAmbulanciaEnCamino(Boolean ambulanciaEnCamino) { this.ambulanciaEnCamino = ambulanciaEnCamino; }

    public List<Paciente> getPacientes() { return pacientes; }
    public void setPacientes(List<Paciente> pacientes) { this.pacientes = pacientes; }

    public List<MaquinaDialisis> getMaquinas() { return maquinas; }
    public void setMaquinas(List<MaquinaDialisis> maquinas) { this.maquinas = maquinas; }
}