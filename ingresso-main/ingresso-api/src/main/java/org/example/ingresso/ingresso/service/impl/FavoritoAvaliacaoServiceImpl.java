package org.example.ingresso.ingresso.service.impl;

import org.example.ingresso.ingresso.model.Avaliacao;
import org.example.ingresso.ingresso.model.Favorito;
import org.example.ingresso.ingresso.model.Receita;
import org.example.ingresso.ingresso.model.Usuario;
import org.example.ingresso.ingresso.model.enums.PreparoStatus;
import org.example.ingresso.ingresso.model.enums.ReceitaStatus;
import org.example.ingresso.ingresso.repository.AvaliacaoRepository;
import org.example.ingresso.ingresso.repository.FavoritoRepository;
import org.example.ingresso.ingresso.repository.PreparoAgendadoRepository;
import org.example.ingresso.ingresso.repository.ReceitaRepository;
import org.example.ingresso.ingresso.repository.UsuarioRepository;
import org.example.ingresso.ingresso.service.FavoritoAvaliacaoService;
import org.example.ingresso.ingresso.service.dto.ReceitaContracts.RecipeView;
import org.example.ingresso.ingresso.service.exception.ApplicationServiceException;
import org.example.ingresso.ingresso.service.mapper.ReceitaViewMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FavoritoAvaliacaoServiceImpl implements FavoritoAvaliacaoService {

    private final FavoritoRepository favoritoRepository;
    private final AvaliacaoRepository avaliacaoRepository;
    private final PreparoAgendadoRepository preparoRepository;
    private final ReceitaRepository receitaRepository;
    private final UsuarioRepository usuarioRepository;

    public FavoritoAvaliacaoServiceImpl(
        FavoritoRepository favoritoRepository,
        AvaliacaoRepository avaliacaoRepository,
        PreparoAgendadoRepository preparoRepository,
        ReceitaRepository receitaRepository,
        UsuarioRepository usuarioRepository
    ) {
        this.favoritoRepository = favoritoRepository;
        this.avaliacaoRepository = avaliacaoRepository;
        this.preparoRepository = preparoRepository;
        this.receitaRepository = receitaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    @Transactional
    public void favoritar(Long usuarioId, Long receitaId) {
        Receita recipe = obterPublicada(receitaId);
        Usuario usuario = obterUsuario(usuarioId);
        if (favoritoRepository.findByUsuario_IdAndReceita_Id(usuarioId, receitaId).isEmpty()) {
            favoritoRepository.save(new Favorito(usuario, recipe));
        }
    }

    @Override
    @Transactional
    public void desfavoritar(Long usuarioId, Long receitaId) {
        favoritoRepository.findByUsuario_IdAndReceita_Id(usuarioId, receitaId)
            .ifPresent(favoritoRepository::delete);
    }

    @Override
    @Transactional(readOnly = true)
    public java.util.List<RecipeView> listarFavoritos(Long usuarioId) {
        return favoritoRepository.findByUsuario_Id(usuarioId).stream()
            .map(Favorito::getReceita)
            .filter(recipe -> recipe.getStatus() == ReceitaStatus.PUBLICADA)
            .map(ReceitaViewMapper::toView)
            .toList();
    }

    @Override
    @Transactional
    public void avaliar(Long usuarioId, Long receitaId, int nota) {
        if (nota < 1 || nota > 5) {
            throw new IllegalArgumentException("A avaliação deve ser um número entre 1 e 5");
        }
        Receita recipe = obterPublicada(receitaId);
        Usuario usuario = obterUsuario(usuarioId);
        boolean completed = preparoRepository.findByUsuario_IdAndStatusIn(
                usuarioId, java.util.List.of(PreparoStatus.CONCLUIDO)
            ).stream()
            .anyMatch(preparation -> preparation.getReceita().getId().equals(receitaId));
        if (!completed) {
            throw new IllegalArgumentException("Só é possível avaliar após concluir um preparo da receita");
        }
        if (avaliacaoRepository.findByUsuario_IdAndReceita_Id(usuarioId, receitaId).isPresent()) {
            throw new IllegalArgumentException("Você já avaliou esta receita");
        }
        avaliacaoRepository.save(new Avaliacao(usuario, recipe, nota));
    }

    private Receita obterPublicada(Long id) {
        return receitaRepository.findWithDetailsById(id)
            .filter(recipe -> recipe.getStatus() == ReceitaStatus.PUBLICADA)
            .orElseThrow(() -> new ApplicationServiceException(
                ApplicationServiceException.Code.NOT_FOUND, "Receita publicada não encontrada"
            ));
    }

    private Usuario obterUsuario(Long id) {
        return usuarioRepository.findById(id)
            .orElseThrow(() -> new ApplicationServiceException(
                ApplicationServiceException.Code.NOT_FOUND, "Usuário não encontrado"
            ));
    }
}
