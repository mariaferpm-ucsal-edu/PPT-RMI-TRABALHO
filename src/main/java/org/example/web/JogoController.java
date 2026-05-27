package org.example.web;

import org.springframework.ui.Model;
import jakarta.servlet.http.HttpSession;
import org.example.service.JogoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class JogoController {

    @Autowired
    JogoService jogoService;
    @Value("${app.modo}") private String modo;

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("modo", modo);
        return "index";
    }

    @PostMapping("/entrar")
    public String entrar(@RequestParam String nome, HttpSession session) throws Exception {
        session.setAttribute("nome", nome);
        jogoService.entrarNaSala(nome);
        return "redirect:/sala";
    }

    @GetMapping("/sala")
    public String sala(HttpSession session, Model model) {
        String nome = (String) session.getAttribute("nome");
        if (nome == null) return "redirect:/";
        model.addAttribute("nome", nome);
        model.addAttribute("modo", modo);
        return "sala";
    }

    @PostMapping("/jogar")
    @ResponseBody
    public String jogar(@RequestParam String jogada, HttpSession session) throws Exception {
        String nome = (String) session.getAttribute("nome");
        if (nome == null) return "sessao-expirada";
        jogoService.jogar(nome, jogada);
        return "ok";
    }

    @GetMapping("/resultado")
    @ResponseBody
    public String resultado(HttpSession session) {
        String nome = (String) session.getAttribute("nome");
        if (nome == null) return "";
        return jogoService.pegarResultado(nome);
    }

    @GetMapping("/fim")
    public String fim(@RequestParam String resultado, HttpSession session, Model model) {
        String nome = (String) session.getAttribute("nome");
        model.addAttribute("nome", nome != null ? nome : "");
        model.addAttribute("resultado", resultado);

        // Limpa o resultado após exibir para não reprocessar na próxima rodada
        if (nome != null) jogoService.limparResultado(nome);

        String status;
        if (resultado.contains("EMPATE")) {
            status = "EMPATE";
        } else if (nome != null && resultado.contains("VENCEDOR: " + nome)) {
            // BUG CORRIGIDO: removido o "Parabéns!!!!!" que nunca existia no resultado
            status = "VITORIA";
        } else {
            status = "DERROTA";
        }
        model.addAttribute("status", status);
        return "fim";
    }


    @PostMapping("/playAgain")
    public String playAgain(HttpSession session) throws Exception {
        String nome = (String) session.getAttribute("nome");
        if (nome != null) {
            jogoService.entrarNaSala(nome);
        }
        return "redirect:/sala";
    }

    @PostMapping("/sair")
    public String sair(HttpSession session) throws Exception {
        String nome = (String) session.getAttribute("nome");
        if (nome != null) jogoService.sair(nome);
        session.invalidate();
        return "redirect:/";
    }
}
