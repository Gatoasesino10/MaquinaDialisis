package com.M.Dialisis.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.M.Dialisis.model.PersonalSanitario;
import com.M.Dialisis.model.PersonalSanitarioService;

@Controller
public class PersonalViewController {

    @Autowired
    private PersonalSanitarioService personalSanitarioService;

    /*---Devuelve el formulario para añadir un nuevo personal sanitario vacío---*/
    @GetMapping("/addPersonal")
    public String addPersonalView(Model model) {
        model.addAttribute("personal", new PersonalSanitario());
        return "addPersonal";
    }

    /*---Devuelve el formulario para listar el personal sanitario del sistema---*/
    @GetMapping("/listPersonal")
    public String listPersonalView(Model model) {
        model.addAttribute("personal", personalSanitarioService.getAllPersonalSanitario());
        return "listPersonal";
    }

    /*---Devuelve el formulario para editar un Personal Sanitario---*/
    @GetMapping("/editPersonal/{id}")
    public String editPersonalView(@PathVariable("id") String id, Model model) {
        model.addAttribute("personal", personalSanitarioService.getPersonalSanitario(id));
        return "updatePersonal";
    }
}