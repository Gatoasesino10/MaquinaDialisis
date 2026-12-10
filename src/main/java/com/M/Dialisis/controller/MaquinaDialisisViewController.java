package com.M.Dialisis.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.M.Dialisis.model.MaquinaDialisis;
import com.M.Dialisis.model.MaquinaDialisisService;
import com.M.Dialisis.model.PacienteService;
import com.M.Dialisis.model.PersonalSanitarioService;
import com.M.Dialisis.model.TecnicoService;

@Controller
public class MaquinaDialisisViewController {

    @Autowired
    private MaquinaDialisisService maquinaDialisisService;

    @Autowired
    private PacienteService pacienteService;

    @Autowired
    private PersonalSanitarioService personalSanitarioService;

    @Autowired
    private TecnicoService tecnicoService;

    /*---Devuelve el formulario para añadir una nueva máquina con una máquina vacía---*/
    @GetMapping("/addMaquinaDialisis")
    public String addMaquinaView(Model model) {
        model.addAttribute("maquinaDialisis", new MaquinaDialisis());
        model.addAttribute("pacientes", pacienteService.getAllPacientes());
        model.addAttribute("personales", personalSanitarioService.getAllPersonalSanitario());
        model.addAttribute("tecnicos", tecnicoService.getAllTecnicos());
        return "addMaquina";
    }

    /*---Devuelve el formulario para listar las máquinas del sistema---*/
    @GetMapping("/listMaquinaDialisis")
    public String listMaquinaView(Model model) {
        model.addAttribute("maquinasDialisis", maquinaDialisisService.getAllMaquinasDialisis());
        return "listMaquina";
    }

    /*---Devuelve el formulario para editar una Máquina---*/
    @GetMapping("/editMaquinaDialisis/{id}")
    public String editMaquinaView(@PathVariable("id") String id, Model model) {
        MaquinaDialisis maquina = maquinaDialisisService.getMaquinaDialisis(id);
        model.addAttribute("maquinaDialisis", maquina);
        model.addAttribute("pacientes", pacienteService.getAllPacientes());
        model.addAttribute("personales", personalSanitarioService.getAllPersonalSanitario());
        model.addAttribute("tecnicos", tecnicoService.getAllTecnicos());
        model.addAttribute("dniPacienteActual", (maquina != null && maquina.getPaciente() != null) ? maquina.getPaciente().getDni() : "");
        model.addAttribute("idPersonalActual", (maquina != null && maquina.getPersonalSanitario() != null) ? maquina.getPersonalSanitario().getId() : "");
        model.addAttribute("idTecnicoActual", (maquina != null && maquina.getTecnico() != null) ? maquina.getTecnico().getId() : "");
        return "updateMaquina";
    }
}