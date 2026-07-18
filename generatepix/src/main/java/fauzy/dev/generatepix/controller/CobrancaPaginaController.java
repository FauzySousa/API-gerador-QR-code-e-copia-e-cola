package fauzy.dev.generatepix.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import fauzy.dev.generatepix.dtos.request.CobrancaPixRequestDTO;
import io.swagger.v3.oas.annotations.Hidden;

@Controller
@Hidden 
public class CobrancaPaginaController {

    @GetMapping("/")
    public String exibirPagina(Model model) {
        
        model.addAttribute("cobrancaRequest", new CobrancaPixRequestDTO(null, null, null, null, null));
        model.addAttribute("cobrancaResponse", null);
        
        return "index";
    }
}