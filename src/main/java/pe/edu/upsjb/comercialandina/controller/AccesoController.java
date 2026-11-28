package pe.edu.upsjb.comercialandina.controller;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
@RestController
public class AccesoController {
 @GetMapping("/api/acceso") public Map<String,String> acceso() { return Map.of("estado","autorizado"); }
}
