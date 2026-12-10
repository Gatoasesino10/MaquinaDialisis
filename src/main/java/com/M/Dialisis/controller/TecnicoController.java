package com.M.Dialisis.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.M.Dialisis.model.Tecnico;
import com.M.Dialisis.model.TecnicoService;

import jakarta.servlet.http.HttpServletResponse;

@RestController
public class TecnicoController {

    @Autowired
    private TecnicoService tecnicoService;

    @GetMapping("/tecnicos")
    public List<Tecnico> getTecnicos() {
        return tecnicoService.getAllTecnicos();
    }

    @GetMapping("/tecnico/{id}")
    public Tecnico getTecnico(@PathVariable("id") String id) {
        return tecnicoService.getTecnico(id);
    }

    @PostMapping(value = "/tecnico", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> saveTecnicoJson(@RequestBody Tecnico tecnico) {
        try {
            tecnicoService.addTecnico(tecnico);
            return ResponseEntity.ok().body("Un nuevo técnico se ha añadido");
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("El técnico ya existe");
        }
    }

    @PostMapping(value = "/tecnico", consumes = "application/x-www-form-urlencoded")
    public ResponseEntity<?> saveTecnico(@ModelAttribute("tecnico") Tecnico tecnico, HttpServletResponse response) {
        try {
            tecnicoService.addTecnico(tecnico);
            response.sendRedirect("/listTecnico");
            return ResponseEntity.ok().body("Tecnico creado correctamente");
        } catch (Exception er) {
            return ResponseEntity.status(500).body("Error creando el tecnico: " + er.getMessage());
        }
    }

    @PutMapping(value = "/tecnico", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> updateTecnicoJson(@RequestBody Tecnico tecnico) {
        try {
            tecnicoService.updateTecnico(tecnico);
            return ResponseEntity.ok().body("El técnico se ha actualizado");
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error al actualizar el técnico");
        }
    }

    @PutMapping(value = "/tecnico", consumes = "application/x-www-form-urlencoded")
    public ResponseEntity<?> updateTecnico(@ModelAttribute("tecnico") Tecnico tecnico, HttpServletResponse response) {
        try {
            tecnicoService.updateTecnico(tecnico);
            response.sendRedirect("/listTecnico");
            return ResponseEntity.ok().body("Tecnico actualizado correctamente");
        } catch (Exception er) {
            return ResponseEntity.status(500).body("Error actualizando el tecnico: " + er.getMessage());
        }
    }

    @DeleteMapping("/tecnico/{id}")
    public ResponseEntity<?> deleteTecnico(@PathVariable("id") String id, HttpServletResponse response) {
        try {
            tecnicoService.removeTecnicoID(id);
            response.sendRedirect("/listTecnico");
            return ResponseEntity.ok().body("Tecnico eliminado correctamente");
        } catch (Exception er) {
            return ResponseEntity.status(500).body("Error eliminando el tecnico: " + er.getMessage());
        }
    }

    @GetMapping("/tecnico/{id}/validar")
    public Map<String, Object> validarMaquinaDeTecnico(@PathVariable("id") String id) {
        Tecnico t = tecnicoService.getTecnico(id);
        boolean estadoValido = validarEstado(t.isEstadoVia(), t.isAlimentacionOk());

        Map<String, Object> resultado = new HashMap<>();
        resultado.put("tecnicoResponsable", t.getId());
        resultado.put("maquinaRevisada", t.getIdMaquinaAsignada());
        resultado.put("validaParaUsoClinico", estadoValido);
        resultado.put("mensaje", estadoValido ? "Máquina operativa y calibrada" : "Requiere reparación en taller");
        return resultado;
    }

    private boolean validarEstado(boolean estadoVia, boolean alimentacionOk) {
        return estadoVia && alimentacionOk;
    }
}