package com.M.Dialisis.controller;

import java.util.List;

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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.M.Dialisis.model.Historial;
import com.M.Dialisis.model.HistorialService;

import jakarta.servlet.http.HttpServletResponse;

@RestController
public class HistorialController {

    @Autowired
    private HistorialService historialService;

    @GetMapping("/historiales")
    public List<Historial> getHistoriales() {
        return historialService.getAllHistoriales();
    }

    @GetMapping("/historial/{id}")
    public Historial getHistorial(@PathVariable("id") Long id) {
        return historialService.getHistorial(id);
    }

    @PostMapping(value = "/historial", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> saveHistorialJson(@RequestBody Historial historial) {
        try {
            historialService.addHistorial(historial);
            return ResponseEntity.ok().body("Un nuevo informe se ha añadido al historial");
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error al guardar el informe");
        }
    }

    @PostMapping(value = "/historial", consumes = "application/x-www-form-urlencoded")
    public ResponseEntity<?> saveHistorial(
            @ModelAttribute("historial") Historial historial,
            @RequestParam(value = "dniPaciente", required = false) String dniPaciente,
            @RequestParam(value = "idMaquina", required = false) String idMaquina,
            HttpServletResponse response) {
        try {
            historialService.addHistorialConRelaciones(historial, dniPaciente, idMaquina);
            response.sendRedirect("/listHistorial");
            return ResponseEntity.ok().body("Historial creado correctamente");
        } catch (Exception er) {
            return ResponseEntity.status(500).body("Error creando el historial: " + er.getMessage());
        }
    }

    @PutMapping(value = "/historial", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> updateHistorialJson(@RequestBody Historial historial) {
        try {
            historialService.updateHistorial(historial);
            return ResponseEntity.ok().body("El informe se ha actualizado");
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error al actualizar el informe");
        }
    }

    @PutMapping(value = "/historial", consumes = "application/x-www-form-urlencoded")
    public ResponseEntity<?> updateHistorial(
            @ModelAttribute("historial") Historial historial,
            @RequestParam(value = "dniPaciente", required = false) String dniPaciente,
            @RequestParam(value = "idMaquina", required = false) String idMaquina,
            HttpServletResponse response) {
        try {
            historialService.updateHistorialConRelaciones(historial, dniPaciente, idMaquina);
            response.sendRedirect("/listHistorial");
            return ResponseEntity.ok().body("Historial actualizado correctamente");
        } catch (Exception er) {
            return ResponseEntity.status(500).body("Error actualizando el historial: " + er.getMessage());
        }
    }

    @DeleteMapping("/historial/{id}")
    public ResponseEntity<?> deleteHistorial(@PathVariable("id") Long id, HttpServletResponse response) {
        try {
            historialService.removeHistorialID(id);
            response.sendRedirect("/listHistorial");
            return ResponseEntity.ok().body("Historial eliminado correctamente");
        } catch (Exception er) {
            return ResponseEntity.status(500).body("Error eliminando el historial: " + er.getMessage());
        }
    }
}