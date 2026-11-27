package controller;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import service.LaboratorioService;

/** CU04: captura y registro de órdenes de laboratorio desde el navegador. */
@Controller
public class OrdenWebController {
    private final LaboratorioService service;
    public OrdenWebController(LaboratorioService service) { this.service=service; }

    @GetMapping("/ordenes")
    public String inicio(Model model) {
        if (!model.containsAttribute("orden")) model.addAttribute("orden", new OrdenFormulario());
        cargar(model);
        return "ordenes";
    }

    @PostMapping("/ordenes")
    public String registrar(@Valid @ModelAttribute("orden") OrdenFormulario orden,
                            BindingResult errores, Model model, RedirectAttributes flash) {
        if (!errores.hasErrors()) {
            try {
                if (!service.existePacienteParaOrden(orden.getIdPaciente()))
                    errores.rejectValue("idPaciente","inexistente","El paciente no existe.");
                if (!service.existeMedicoParaOrden(orden.getIdMedico()))
                    errores.rejectValue("idMedico","inexistente","El médico no existe.");
            } catch (DataAccessException ex) {
                model.addAttribute("errorConsulta","No se pudieron comprobar paciente y médico.");
                cargar(model);
                return "ordenes";
            }
        }
        if (errores.hasErrors()) { cargar(model); return "ordenes"; }
        try {
            int id=service.registrarOrden(orden.getIdPaciente(),orden.getIdMedico(),orden.getTipoExamen());
            flash.addFlashAttribute("exito","Orden registrada. Código: "+id);
            return "redirect:/ordenes";
        } catch (Exception ex) {
            // No reintentar automáticamente: el SP podría haber persistido la orden.
            model.addAttribute("errorRegistro","No se pudo confirmar el registro. Revisa el listado antes de reintentar.");
            cargar(model);
            return "ordenes";
        }
    }

    private void cargar(Model model) {
        try { model.addAttribute("ordenes",service.listarOrdenes()); }
        catch (DataAccessException ex) {
            model.addAttribute("ordenes", List.of());
            model.addAttribute("errorConsulta","No se pudo consultar MySQL. Revisa la conexión y el esquema.");
        }
    }
}
