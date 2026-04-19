package br.edu.pedagogia.consumidorphc.service;

import br.edu.pedagogia.consumidorphc.model.Role;
import br.edu.pedagogia.consumidorphc.model.StatusVinculo;
import br.edu.pedagogia.consumidorphc.model.UsoPedagogicoIA;
import br.edu.pedagogia.consumidorphc.model.Usuario;
import br.edu.pedagogia.consumidorphc.repository.UsoPedagogicoIARepository;
import br.edu.pedagogia.consumidorphc.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;


import java.util.List;
import java.util.Optional;

@Service
public class UsoPedagogicoService {
    @Autowired
    private UsoPedagogicoIARepository usoRepository; // Padronizado para apenas um

    @Autowired
    private UsuarioRepository usuarioRepository;

    public List<UsoPedagogicoIA> listarTodos() {
        return usoRepository.findAll();
    }

    public UsoPedagogicoIA buscarPorId(Long id) {
        return usoRepository.findById(id).orElseThrow(() -> new RuntimeException("Vínculo não encontrado"));
    }

    public void excluir(Long id) {
        usoRepository.deleteById(id);
    }

    public List<UsoPedagogicoIA> buscarPorFerramentaId(Long ferramentaId) {
        return usoRepository.findByFerramentaId(ferramentaId);
    }

    public Optional<UsoPedagogicoIA> buscarPorFerramentaEFase(Long ferramentaId, Long faseId) {
        return usoRepository.findByFerramentaIdAndFaseId(ferramentaId, faseId);
    }

    // LISTAGEM PÚBLICA: Agora apenas os aprovados aparecem na página principal
    public Page<UsoPedagogicoIA> listarPaginado(Pageable pageable){
        // A lista principal agora só mostra o que o moderador já deu OK
        return usoRepository.findByStatus(StatusVinculo.APROVADO, pageable);
    }

    public UsoPedagogicoIA salvar(UsoPedagogicoIA uso) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Usuario usuario = usuarioRepository.findByUsername(auth.getName()).orElseThrow();

        uso.setUsuario(usuario);

        // Se for Moderador, aprova na hora. Se for Professor, fica Pendente.
        if (usuario.getRole().name().equals("MODERADOR")) {
            uso.setStatus(StatusVinculo.APROVADO);
        } else {
            uso.setStatus(StatusVinculo.PENDENTE);
        }

        return usoRepository.save(uso);
    }

}
