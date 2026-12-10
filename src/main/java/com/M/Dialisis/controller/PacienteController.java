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

import com.M.Dialisis.model.MaquinaDialisis;
import com.M.Dialisis.model.MaquinaDialisisService;
import com.M.Dialisis.model.Paciente;
import com.M.Dialisis.model.PacienteService;

import jakarta.servlet.http.HttpServletResponse;

@RestController
public class PacienteController {

    @Autowired
    private PacienteService pacienteService;

    @Autowired
    private MaquinaDialisisService maquinaDialisisService;

    // --- CONSULTAS JSON ---
    @GetMapping("/pacientes")
    public List<Paciente> obtenerTodosLosPacientes() {
        return pacienteService.getAllPacientes();
    }

    @GetMapping("/paciente/{dni}")
    public Paciente obtenerPacientePorDni(@PathVariable String dni) {
        return pacienteService.getPaciente(dni);
    }

    // --- CREAR: JSON y HTML ---
    @PostMapping(value = "/paciente", consumes = MediaType.APPLICATION_JSON_VALUE)
    public Paciente crearPacienteJson(@RequestBody Paciente nuevoPaciente) {
        return pacienteService.addPaciente(nuevoPaciente);
    }

    @PostMapping(value = "/paciente", consumes = "application/x-www-form-urlencoded")
    public ResponseEntity<?> savePaciente(@ModelAttribute("paciente") Paciente paciente, HttpServletResponse response) {
        try {
            pacienteService.addPaciente(paciente);
            response.sendRedirect("/listPaciente");
            return ResponseEntity.ok().body("Paciente creado correctamente");
        } catch (Exception er) {
            return ResponseEntity.status(500).body("Error creando el paciente: " + er.getMessage());
        }
    }

    // --- ACTUALIZAR: JSON y HTML ---
    @PutMapping(value = "/paciente", consumes = MediaType.APPLICATION_JSON_VALUE)
    public String actualizarPacienteJson(@RequestBody Paciente pacienteActualizado) {
        pacienteService.updatePaciente(pacienteActualizado);
        return "Paciente con DNI " + pacienteActualizado.getDni() + " actualizado.";
    }

    @PutMapping(value = "/paciente", consumes = "application/x-www-form-urlencoded")
    public ResponseEntity<?> updatePaciente(@ModelAttribute("paciente") Paciente paciente, HttpServletResponse response) {
        try {
            pacienteService.updatePaciente(paciente);
            response.sendRedirect("/listPaciente");
            return ResponseEntity.ok().body("Paciente actualizado correctamente");
        } catch (Exception er) {
            return ResponseEntity.status(500).body("Error actualizando el paciente: " + er.getMessage());
        }
    }

    // --- ELIMINAR ---
    @DeleteMapping("/paciente/{dni}")
    public ResponseEntity<?> deletePaciente(@PathVariable("dni") String dni, HttpServletResponse response) {
        try {
            pacienteService.removePacienteID(dni);
            response.sendRedirect("/listPaciente");
            return ResponseEntity.ok().body("Paciente eliminado correctamente");
        } catch (Exception er) {
            return ResponseEntity.status(500).body("Error eliminando el paciente: " + er.getMessage());
        }
    }

    // --- ENDPOINTS CLÍNICOS ---
    @GetMapping("/paciente/{dni}/rutina/{modo}")
    public Map<String, Object> escogerRutina(@PathVariable String dni, @PathVariable String modo) {
        Paciente p = pacienteService.getPaciente(dni);
        String modoNormalizado = modo.toUpperCase();
        boolean valido = modoNormalizado.equals("RAPIDO") || modoNormalizado.equals("LENTO");

        if (valido && p != null) {
            p.setRutinaActual(modoNormalizado);
            pacienteService.updatePaciente(p);
        }

        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put("dni", dni);
        respuesta.put("rutinaValida", valido);
        respuesta.put("modoSeleccionado", p.getRutinaActual());
        return respuesta;
    }

    @GetMapping("/paciente/{dni}/comenzar")
    public Map<String, Object> comenzarDialisisEndpoint(@PathVariable String dni) {
        Paciente p = pacienteService.getPaciente(dni);
        boolean viaConectada = true;
        int nivelAguaActual = verAgua();

        if (viaConectada && nivelAguaActual >= 20) {
            p.setDialisisEnCurso(true);
            pacienteService.updatePaciente(p);
        }

        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put("dni", dni);
        respuesta.put("nivelAguaMaquina", nivelAguaActual);
        respuesta.put("dialisisIniciada", p.isDialisisEnCurso());
        respuesta.put("rutina", p.getRutinaActual());
        return respuesta;
    }

    @GetMapping("/paciente/{dni}/detener")
    public Map<String, Object> detenerDialisisEndpoint(@PathVariable String dni) {
        Paciente p = pacienteService.getPaciente(dni);
        p.setDialisisEnCurso(false);
        pacienteService.updatePaciente(p);

        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put("dni", dni);
        respuesta.put("dialisisDetenida", true);
        respuesta.put("estadoActual", "DETENIDA_POR_PACIENTE");
        return respuesta;
    }

    public int verAgua() {
        List<MaquinaDialisis> maquinas = maquinaDialisisService.getAllMaquinasDialisis();
        if (maquinas != null && !maquinas.isEmpty()) {
            return (int) maquinas.get(0).getNivelAgua();
        }
        return 0;
    }
}