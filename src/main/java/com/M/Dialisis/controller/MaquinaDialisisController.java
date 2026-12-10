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

import com.M.Dialisis.model.MaquinaDialisis;
import com.M.Dialisis.model.MaquinaDialisisService;

import jakarta.servlet.http.HttpServletResponse;

@RestController
public class MaquinaDialisisController {

    @Autowired
    private MaquinaDialisisService maquinaDialisisService;

    @GetMapping("/maquinasDialisis")
    public List<MaquinaDialisis> getMaquinasDialisis() {
        return maquinaDialisisService.getAllMaquinasDialisis();
    }

    @GetMapping("/maquinaDialisis/{id}")
    public MaquinaDialisis getMaquinaDialisis(@PathVariable("id") String id) {
        return maquinaDialisisService.getMaquinaDialisis(id);
    }

    @PostMapping(value = "/maquinaDialisis", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> saveMaquinaDialisisJson(@RequestBody MaquinaDialisis maquinaDialisis) {
        try {
            maquinaDialisisService.addMaquinaDialisis(maquinaDialisis);
            return ResponseEntity.ok().body("Una nueva maquina se ha añadido");
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("La maquina ya existe");
        }
    }

    @PostMapping(value = "/maquinaDialisis", consumes = "application/x-www-form-urlencoded")
    public ResponseEntity<?> saveMaquinaDialisis(
            @ModelAttribute("maquinaDialisis") MaquinaDialisis maquinaDialisis,
            @RequestParam(value = "dniPaciente", required = false) String dniPaciente,
            @RequestParam(value = "idPersonal", required = false) String idPersonal,
            @RequestParam(value = "idTecnico", required = false) String idTecnico,
            HttpServletResponse response) {
        try {
            maquinaDialisisService.addMaquinaDialisisConRelaciones(maquinaDialisis, dniPaciente, idPersonal, idTecnico);
            response.sendRedirect("/listMaquinaDialisis");
            return ResponseEntity.ok().body("Maquina creada correctamente");
        } catch (Exception er) {
            return ResponseEntity.status(500).body("Error creando la maquina: " + er.getMessage());
        }
    }

    @PutMapping(value = "/maquinaDialisis", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> updateMaquinaDialisisJson(@RequestBody MaquinaDialisis maquinaDialisis) {
        try {
            maquinaDialisisService.updateMaquinaDialisis(maquinaDialisis);
            return ResponseEntity.ok().body("La maquina se ha actualizado");
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error al actualizar la maquina");
        }
    }

    @PutMapping(value = "/maquinaDialisis", consumes = "application/x-www-form-urlencoded")
    public ResponseEntity<?> updateMaquinaDialisis(
            @ModelAttribute("maquinaDialisis") MaquinaDialisis maquinaDialisis,
            @RequestParam(value = "dniPaciente", required = false) String dniPaciente,
            @RequestParam(value = "idPersonal", required = false) String idPersonal,
            @RequestParam(value = "idTecnico", required = false) String idTecnico,
            HttpServletResponse response) {
        try {
            maquinaDialisisService.updateMaquinaDialisisConRelaciones(maquinaDialisis, dniPaciente, idPersonal, idTecnico);
            response.sendRedirect("/listMaquinaDialisis");
            return ResponseEntity.ok().body("Maquina actualizada correctamente");
        } catch (Exception er) {
            return ResponseEntity.status(500).body("Error actualizando la maquina: " + er.getMessage());
        }
    }

    @DeleteMapping("/maquinaDialisis/{id}")
    public ResponseEntity<?> deleteMaquinaDialisis(@PathVariable("id") String id, HttpServletResponse response) {
        try {
            maquinaDialisisService.removeMaquinaDialisisID(id);
            response.sendRedirect("/listMaquinaDialisis");
            return ResponseEntity.ok().body("Maquina eliminada correctamente");
        } catch (Exception er) {
            return ResponseEntity.status(500).body("Error eliminando la maquina: " + er.getMessage());
        }
    }
}