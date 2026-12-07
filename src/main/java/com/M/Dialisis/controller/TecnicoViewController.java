package com.M.Dialisis.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.M.Dialisis.model.Tecnico;
import com.M.Dialisis.model.TecnicoService;

@Controller
public class TecnicoViewController {

    @Autowired
    private TecnicoService tecnicoService;

    /*---Devuelve el formulario para añadir un nuevo técnico vacío---*/
    @GetMapping("/addTecnico")
    public String addTecnicoView(Model model) {
        model.addAttribute("tecnico", new Tecnico());
        return "addTecnico";
    }

    /*---Devuelve el formulario para listar los técnicos del sistema---*/
    @GetMapping("/listTecnico")
    public String listTecnicoView(Model model) {
        model.addAttribute("tecnicos", tecnicoService.getAllTecnicos());
        return "listTecnico";
    }

    /*---Devuelve el formulario para editar un Técnico---*/
    @GetMapping("/editTecnico/{id}")
    public String editTecnicoView(@PathVariable("id") String id, Model model) {
        model.addAttribute("tecnico", tecnicoService.getTecnico(id));
        return "updateTecnico";
    }
}