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

import com.M.Dialisis.model.PersonalSanitario;
import com.M.Dialisis.model.PersonalSanitarioService;

import jakarta.servlet.http.HttpServletResponse;

@RestController
public class PersonalController {

    @Autowired
    private PersonalSanitarioService personalSanitarioService;

    @GetMapping("/personalSanitarios")
    public List<PersonalSanitario> getPersonalSanitarios() {
        return personalSanitarioService.getAllPersonalSanitario();
    }

    @GetMapping("/personalSanitario/{id}")
    public PersonalSanitario getPersonalSanitario(@PathVariable("id") String id) {
        return personalSanitarioService.getPersonalSanitario(id);
    }

    @PostMapping(value = "/personalSanitario", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> savePersonalSanitarioJson(@RequestBody PersonalSanitario personal) {
        try {
            personalSanitarioService.addPersonalSanitario(personal);
            return ResponseEntity.ok().body("Un nuevo miembro del personal sanitario se ha añadido");
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("El personal sanitario ya existe");
        }
    }

    @PostMapping(value = "/personalSanitario", consumes = "application/x-www-form-urlencoded")
    public ResponseEntity<?> savePersonalSanitario(@ModelAttribute("personal") PersonalSanitario personal, HttpServletResponse response) {
        try {
            personalSanitarioService.addPersonalSanitario(personal);
            response.sendRedirect("/listPersonal");
            return ResponseEntity.ok().body("Personal sanitario creado correctamente");
        } catch (Exception er) {
            return ResponseEntity.status(500).body("Error creando el personal sanitario: " + er.getMessage());
        }
    }

    @PutMapping(value = "/personalSanitario", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> updatePersonalSanitarioJson(@RequestBody PersonalSanitario personal) {
        try {
            personalSanitarioService.updatePersonalSanitario(personal);
            return ResponseEntity.ok().body("El personal sanitario se ha actualizado");
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error al actualizar el personal");
        }
    }

    @PutMapping(value = "/personalSanitario", consumes = "application/x-www-form-urlencoded")
    public ResponseEntity<?> updatePersonalSanitario(@ModelAttribute("personal") PersonalSanitario personal, HttpServletResponse response) {
        try {
            personalSanitarioService.updatePersonalSanitario(personal);
            response.sendRedirect("/listPersonal");
            return ResponseEntity.ok().body("Personal sanitario actualizado correctamente");
        } catch (Exception er) {
            return ResponseEntity.status(500).body("Error actualizando el personal sanitario: " + er.getMessage());
        }
    }

    @DeleteMapping("/personalSanitario/{id}")
    public ResponseEntity<?> deletePersonalSanitario(@PathVariable("id") String id, HttpServletResponse response) {
        try {
            personalSanitarioService.removePersonalSanitarioID(id);
            response.sendRedirect("/listPersonal");
            return ResponseEntity.ok().body("Personal sanitario eliminado correctamente");
        } catch (Exception er) {
            return ResponseEntity.status(500).body("Error eliminando el personal sanitario: " + er.getMessage());
        }
    }

    @GetMapping("/personalSanitario/{id}/interrumpir")
    public Map<String, Object> interrumpirDialisisEndpoint(@PathVariable("id") String id) {
        PersonalSanitario p = personalSanitarioService.getPersonalSanitario(id);
        p.setDialisisActiva(false);
        personalSanitarioService.updatePersonalSanitario(p);

        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put("accionEjecutadaPor", p.getId());
        respuesta.put("dialisisInterrumpida", true);
        respuesta.put("estadoSesion", "DETENIDA_POR_MEDICO");
        return respuesta;
    }

    @GetMapping("/personalSanitario/{id}/ambulancia")
    public Map<String, Object> llamarAmbuEndpoint(@PathVariable("id") String id) {
        PersonalSanitario p = personalSanitarioService.getPersonalSanitario(id);
        p.setAmbulanciaEnCamino(true);
        personalSanitarioService.updatePersonalSanitario(p);

        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put("solicitadoPor", p.getId());
        respuesta.put("ambulanciaEnviada", true);
        respuesta.put("mensaje", "Alerta de emergencia transmitida al servicio externo de ambulancias.");
        return respuesta;
    }
}