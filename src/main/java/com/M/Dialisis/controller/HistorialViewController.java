package com.M.Dialisis.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.M.Dialisis.model.Historial;
import com.M.Dialisis.model.HistorialService;
import com.M.Dialisis.model.MaquinaDialisis;
import com.M.Dialisis.model.MaquinaDialisisService;
import com.M.Dialisis.model.Paciente;
import com.M.Dialisis.model.PacienteService;

@Controller
public class HistorialViewController {

    @Autowired
    private HistorialService historialService;

    @Autowired
    private PacienteService pacienteService;

    @Autowired
    private MaquinaDialisisService maquinaDialisisService;

    /*---Devuelve el formulario para añadir un nuevo historial vacío---*/
    @GetMapping("/addHistorial")
    public String addHistorialView(Model model) {
        model.addAttribute("historial", new Historial());
        model.addAttribute("pacientes", pacienteService.getAllPacientes());
        model.addAttribute("maquinas", maquinaDialisisService.getAllMaquinasDialisis());
        return "addHistorial";
    }

    /*---Devuelve el formulario para listar los historiales del sistema---*/
    @GetMapping("/listHistorial")
    public String listHistorialView(Model model) {
        model.addAttribute("historiales", historialService.getAllHistoriales());
        return "listHistorial";
    }

    /*---Devuelve el formulario para editar un Historial---*/
    @GetMapping("/editHistorial/{id}")
    public String editHistorialView(@PathVariable("id") Long id, Model model) {
        Historial historial = historialService.getHistorial(id);
        model.addAttribute("historial", historial);
        model.addAttribute("pacientes", pacienteService.getAllPacientes());
        model.addAttribute("maquinas", maquinaDialisisService.getAllMaquinasDialisis());

        String dniPacienteActual = "";
        if (historial != null && historial.getPaciente() != null) {
            dniPacienteActual = historial.getPaciente().getDni();
        } else {
            for (Paciente p : pacienteService.getAllPacientes()) {
                if (p.getHistoriales() != null && p.getHistoriales().stream().anyMatch(h -> h.getIdSesion().equals(id))) {
                    dniPacienteActual = p.getDni();
                    break;
                }
            }
        }

        String idMaquinaActual = "";
        if (historial != null && historial.getMaquinaDialisis() != null) {
            idMaquinaActual = historial.getMaquinaDialisis().getId();
        } else {
            for (MaquinaDialisis m : maquinaDialisisService.getAllMaquinasDialisis()) {
                if (m.getHistoriales() != null && m.getHistoriales().stream().anyMatch(h -> h.getIdSesion().equals(id))) {
                    idMaquinaActual = m.getId();
                    break;
                }
            }
        }

        model.addAttribute("dniPacienteActual", dniPacienteActual);
        model.addAttribute("idMaquinaActual", idMaquinaActual);
        return "updateHistorial";
    }
}