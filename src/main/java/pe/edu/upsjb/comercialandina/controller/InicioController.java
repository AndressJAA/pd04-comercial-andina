package pe.edu.upsjb.comercialandina.controller;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
@Controller
public class InicioController {
 @GetMapping("/") public String inicio() { return "redirect:/swagger-ui/index.html"; }
}
