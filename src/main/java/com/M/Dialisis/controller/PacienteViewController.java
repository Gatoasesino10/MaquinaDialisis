package com.M.Dialisis.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.M.Dialisis.model.Paciente;
import com.M.Dialisis.model.PacienteService;

@Controller
public class PacienteViewController {

    @Autowired
    private PacienteService pacienteService;

    /*---Devuelve el formulario de index de diálisis---*/
    @GetMapping("/")
    public String indexDialisisView() {
        return "index";
    }

    /*---Devuelve el formulario para añadir un nuevo paciente con un paciente vacío---*/
    @GetMapping("/addPaciente")
    public String addPacienteView(Model model) {
        model.addAttribute("paciente", new Paciente());
        return "addPaciente";
    }

    /*---Devuelve el formulario para listar los pacientes del sistema---*/
    @GetMapping("/listPaciente")
    public String listPacienteView(Model model) {
        model.addAttribute("pacientes", pacienteService.getAllPacientes());
        return "listPaciente";
    }

    /*---Devuelve el formulario para editar un Paciente---*/
    @GetMapping("/editPaciente/{dni}")
    public String editPacienteView(@PathVariable("dni") String dni, Model model) {
        model.addAttribute("paciente", pacienteService.getPaciente(dni));
        return "updatePaciente";
    }
}