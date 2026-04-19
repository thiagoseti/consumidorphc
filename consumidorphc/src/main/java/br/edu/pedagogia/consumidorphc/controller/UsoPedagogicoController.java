package br.edu.pedagogia.consumidorphc.controller;

import br.edu.pedagogia.consumidorphc.model.FasePHC;
import br.edu.pedagogia.consumidorphc.model.StatusVinculo;
import br.edu.pedagogia.consumidorphc.model.UsoPedagogicoIA;
import br.edu.pedagogia.consumidorphc.model.Usuario;
import br.edu.pedagogia.consumidorphc.repository.FasePHCRepository;
import br.edu.pedagogia.consumidorphc.repository.UsoPedagogicoIARepository;
import br.edu.pedagogia.consumidorphc.repository.UsuarioRepository;
import br.edu.pedagogia.consumidorphc.service.ApiService;
import br.edu.pedagogia.consumidorphc.service.UsoPedagogicoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/uso")
public class UsoPedagogicoController {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private UsoPedagogicoIARepository usoRepository;

    @Autowired
    private ApiService apiService;

    @Autowired
    private FasePHCRepository faseRepository;

    @Autowired
    private UsoPedagogicoService usoService;

    @GetMapping({"/form", "/novo"})
    public String novo(Model model) {

        model.addAttribute("ferramentas", apiService.listarFerramentas());
        model.addAttribute("fases", faseRepository.findAll());

        // MUITO IMPORTANTE
        model.addAttribute("usosPorFase", new HashMap<Long, UsoPedagogicoIA>());
        model.addAttribute("usoFerramenta", new UsoPedagogicoIA());

        return "uso-form";
    }


    @PostMapping("/salvar-multiplo")
    public String salvarMultiplo(
            @RequestParam Long ferramentaId,
            @RequestParam String conceitoIA,
            @RequestParam(required = false) List<Long> faseIds,
            @RequestParam(required = false) List<String> explicacoes,
            @RequestParam(required = false) List<String> exemplos) {

        if (faseIds == null) return "redirect:/uso/novo";

        // Busca o nome real para evitar o "IA Tool"
        String nomeReal = apiService.listarFerramentas().stream()
                .filter(f -> f.getId().equals(ferramentaId))
                .map(f -> f.getNome()).findFirst().orElse("IA");

        // IMPORTANTE: Buscamos todas as fases para sincronizar com os índices dos textareas
        List<FasePHC> todasFases = faseRepository.findAll();

        for (Long idMarcado : faseIds) {
            int indiceNaTela = -1;
            for (int i = 0; i < todasFases.size(); i++) {
                if (todasFases.get(i).getId().equals(idMarcado)) {
                    indiceNaTela = i;
                    break;
                }
            }

            if (indiceNaTela != -1) {
                // Busca se já existe para atualizar, senão cria novo
                UsoPedagogicoIA uso = usoService.buscarPorFerramentaEFase(ferramentaId, idMarcado)
                        .orElse(new UsoPedagogicoIA());

                uso.setFerramentaId(ferramentaId);
                uso.setNomeFerramenta(nomeReal);
                uso.setConceitoIA(conceitoIA);
                uso.setFase(todasFases.get(indiceNaTela));

                // AQUI O TEXTO LONGO É CAPTURADO:
                // Pegamos o texto exatamente na posição que ele ocupa na lista total da tela
                uso.setExplicacaoPedagogica(explicacoes.get(indiceNaTela));
                uso.setExemploAplicacao(exemplos.get(indiceNaTela));

                usoService.salvar(uso);
            }
        }
        return "redirect:/uso/listar";
    }



    /*@GetMapping("/listar")
    public String listar(Model model) {
        model.addAttribute("usos", usoService.listarTodos());
        return "uso-lista";
    }*/

    @GetMapping("/listar")
    public String listar(
            @RequestParam(defaultValue = "0") int page,
            Model model) {

        Pageable pageable = PageRequest.of(page, 4);

        // CORREÇÃO: Agora filtramos por STATUS APROVADO para a lista geral
        Page<UsoPedagogicoIA> pagina = usoRepository.findByStatus(StatusVinculo.APROVADO, pageable);

        model.addAttribute("usos", pagina.getContent());
        model.addAttribute("paginaAtual", page);
        model.addAttribute("totalPaginas", pagina.getTotalPages());

        return "uso-lista";
    }

    @GetMapping("/excluir/{id}")
    public String excluir(@PathVariable Long id) {
        usoService.excluir(id);
        return "redirect:/uso/listar";
    }

    @GetMapping("/editar/{ferramentaId}")
    public String editar(@PathVariable Long ferramentaId, Model model) {

        // Lista todas as ferramentas (select)
        model.addAttribute("ferramentas", apiService.listarFerramentas());

        // Lista todas as fases
        List<FasePHC> fases = faseRepository.findAll();
        model.addAttribute("fases", fases);

        // Busca todos os usos pedagógicos dessa ferramenta
        List<UsoPedagogicoIA> usos = usoService.buscarPorFerramentaId(ferramentaId);

        // Monta um MAPA: faseId -> uso
        Map<Long, UsoPedagogicoIA> usosPorFase = new HashMap<>();
        for (UsoPedagogicoIA uso : usos) {
            usosPorFase.put(uso.getFase().getId(), uso);
        }

        model.addAttribute("usosPorFase", usosPorFase);

        // Dados gerais da ferramenta (pega do primeiro uso)
        if (!usos.isEmpty()) {
            model.addAttribute("usoFerramenta", usos.get(0));
        }

        return "uso-form";
    }


    /*@PostMapping("/salvar")
    public String salvarEdicao(@ModelAttribute UsoPedagogicoIA uso) {
        usoService.salvar(uso);
        return "redirect:/uso/listar";
    }*/

    @GetMapping("/pendentes")
    @PreAuthorize("hasRole('MODERADOR')")
    public String listarPendentes(Model model){

        List<UsoPedagogicoIA> pendentes =
                usoRepository.findByStatus(StatusVinculo.PENDENTE);

        model.addAttribute("usos", pendentes);

        return "uso-pendentes";
    }

    public UsoPedagogicoIA salvar(UsoPedagogicoIA uso) {

        Authentication auth = SecurityContextHolder
                .getContext()
                .getAuthentication();

        Usuario usuario = usuarioRepository
                .findByUsername(auth.getName())
                .orElseThrow();

        uso.setUsuario(usuario);

        if (usuario.getRole().name().equals("MODERADOR")) {
            uso.setStatus(StatusVinculo.APROVADO);
        } else {
            uso.setStatus(StatusVinculo.PENDENTE);
        }

        return usoRepository.save(uso);
    }

    /*@GetMapping("/aprovar/{id}")
    public String aprovar(@PathVariable Long id) {
        UsoPedagogicoIA uso = usoRepository.findById(id).orElseThrow();
        uso.setStatus(StatusVinculo.APROVADO);
        usoRepository.save(uso);
        return "redirect:/uso/pendentes";
    }*/

    @GetMapping("/aprovar/{id}")
    @PreAuthorize("hasRole('MODERADOR')")
    public String aprovar(@PathVariable Long id){

        UsoPedagogicoIA uso =
                usoRepository.findById(id).orElseThrow();

        uso.setStatus(StatusVinculo.APROVADO);

        usoRepository.save(uso);

        return "redirect:/uso/pendentes";
    }

    @GetMapping("/rejeitar/{id}")
    @PreAuthorize("hasRole('MODERADOR')")
    public String rejeitar(@PathVariable Long id) {
        usoService.excluir(id);
        return "redirect:/uso/pendentes";
    }

    @GetMapping("/fases")
    public String listarFases(Model model) {
        // Buscamos as fases. Se o banco estiver vazio, o findAll() retorna uma lista vazia, não null.
        List<FasePHC> fases = faseRepository.findAll();

        // Adicionamos ao model. O nome deve ser exatamente "fases" para bater com o th:each
        model.addAttribute("fases", fases);

        // Retorna o nome do arquivo conforme aparece na sua imagem image_2b915d.png
        return "fases";
    }

}
