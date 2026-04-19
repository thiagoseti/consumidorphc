package br.edu.pedagogia.consumidorphc.controller;

import br.edu.pedagogia.consumidorphc.model.FasePHC;
import br.edu.pedagogia.consumidorphc.repository.FasePHCRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/fases")
public class FasePHCController {
    @Autowired
    private FasePHCRepository repository;

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("fases", repository.findAll());
        return "fases";
    }

    @GetMapping("/nova")
    public String nova(Model model) {
        model.addAttribute("fase", new FasePHC());
        return "fase-form";
    }

    @PostMapping("/salvar")
    public String salvar(FasePHC fase) {
        repository.save(fase);
        return "redirect:/fases";
    }
}
