package org.example.ingresso.ingresso.service.impl;

import org.example.ingresso.ingresso.model.CategoriaReceita;
import org.example.ingresso.ingresso.model.IngredienteReceita;
import org.example.ingresso.ingresso.model.Receita;
import org.example.ingresso.ingresso.model.Usuario;
import org.example.ingresso.ingresso.model.enums.ReceitaStatus;
import org.example.ingresso.ingresso.model.enums.UsuarioPerfil;
import org.example.ingresso.ingresso.repository.CategoriaReceitaRepository;
import org.example.ingresso.ingresso.repository.ReceitaRepository;
import org.example.ingresso.ingresso.repository.UsuarioRepository;
import org.example.ingresso.ingresso.service.ReceitaService;
import org.example.ingresso.ingresso.service.dto.PageQuery;
import org.example.ingresso.ingresso.service.dto.PageResult;
import org.example.ingresso.ingresso.service.dto.ReceitaContracts.IngredientCommand;
import org.example.ingresso.ingresso.service.dto.ReceitaContracts.RecipeCommand;
import org.example.ingresso.ingresso.service.dto.ReceitaContracts.RecipeView;
import org.example.ingresso.ingresso.service.exception.ApplicationServiceException;
import org.example.ingresso.ingresso.service.mapper.ReceitaViewMapper;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;

@Service
public class ReceitaServiceImpl implements ReceitaService {

    private final ReceitaRepository receitaRepository;
    private final CategoriaReceitaRepository categoriaRepository;
    private final UsuarioRepository usuarioRepository;

    public ReceitaServiceImpl(
        ReceitaRepository receitaRepository,
        CategoriaReceitaRepository categoriaRepository,
        UsuarioRepository usuarioRepository
    ) {
        this.receitaRepository = receitaRepository;
        this.categoriaRepository = categoriaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResult<RecipeView> listarPublicadas(
        String nome,
        String categoria,
        Integer tempoMaximo,
        PageQuery query
    ) {
        List<RecipeView> filtered = receitaRepository.findByStatus(ReceitaStatus.PUBLICADA).stream()
            .filter(recipe -> nome == null || normalizar(recipe.getNome()).contains(normalizar(nome)))
            .filter(recipe -> categoria == null || normalizar(recipe.getCategoria().getNome())
                .equals(normalizar(categoria)))
            .filter(recipe -> tempoMaximo == null || recipe.getTempoPreparoMinutos() <= tempoMaximo)
            .map(ReceitaViewMapper::toView)
            .toList();
        return paginar(filtered, query);
    }

    @Override
    @Transactional(readOnly = true)
    public RecipeView obterPublicada(Long id) {
        Receita recipe = receitaRepository.findWithDetailsById(id)
            .filter(item -> item.getStatus() == ReceitaStatus.PUBLICADA)
            .orElseThrow(() -> notFound("Receita não encontrada"));
        return ReceitaViewMapper.toView(recipe);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResult<RecipeView> listarDoChef(Long actorId, boolean admin, PageQuery query) {
        List<RecipeView> results = (admin
            ? receitaRepository.findAll()
            : receitaRepository.findByAutor_Id(actorId)).stream()
            .map(ReceitaViewMapper::toView)
            .toList();
        return paginar(results, query);
    }

    @Override
    @Transactional
    public RecipeView criar(RecipeCommand command, Long actorId) {
        Usuario actor = usuarioRepository.findWithLockById(actorId)
            .orElseThrow(() -> notFound("Usuário não encontrado"));
        if (!actor.getPerfis().contains(UsuarioPerfil.CHEF) && !actor.getPerfis().contains(UsuarioPerfil.ADMIN)) {
            throw forbidden("Somente CHEF ou ADMIN pode criar receitas");
        }
        rejeitarDuplicada(actorId, command.name(), null);
        Receita recipe = new Receita(
            actor,
            obterCategoria(command.category()),
            command.name().trim(),
            command.description(),
            command.portions(),
            command.instructions(),
            command.preparationMinutes(),
            command.difficulty().trim()
        );
        adicionarIngredientes(recipe, command.ingredients());
        return ReceitaViewMapper.toView(receitaRepository.save(recipe));
    }

    @Override
    @Transactional
    public RecipeView atualizar(Long id, RecipeCommand command, Long actorId, boolean admin) {
        Receita recipe = obterParaGerenciar(id, actorId, admin);
        rejeitarDuplicada(recipe.getAutor().getId(), command.name(), id);
        recipe.atualizar(
            obterCategoria(command.category()),
            command.name().trim(),
            command.description(),
            command.portions(),
            command.instructions(),
            command.preparationMinutes(),
            command.difficulty().trim(),
            criarIngredientes(command.ingredients())
        );
        return ReceitaViewMapper.toView(receitaRepository.save(recipe));
    }

    @Override
    @Transactional
    public RecipeView publicar(Long id, Long actorId, boolean admin) {
        Receita recipe = obterParaGerenciar(id, actorId, admin);
        recipe.publicar();
        return ReceitaViewMapper.toView(receitaRepository.save(recipe));
    }

    @Override
    @Transactional
    public void inativar(Long id, Long actorId, boolean admin) {
        Receita recipe = obterParaGerenciar(id, actorId, admin);
        recipe.inativar();
        receitaRepository.save(recipe);
    }

    private Receita obterParaGerenciar(Long id, Long actorId, boolean admin) {
        Receita recipe = receitaRepository.findWithLockById(id)
            .orElseThrow(() -> notFound("Receita não encontrada"));
        if (!admin && !recipe.getAutor().getId().equals(actorId)) {
            throw forbidden("Você não pode alterar receitas de outro autor");
        }
        return recipe;
    }

    private CategoriaReceita obterCategoria(String name) {
        String normalized = name.trim();
        return categoriaRepository.findByNomeIgnoreCase(normalized)
            .orElseGet(() -> categoriaRepository.save(new CategoriaReceita(normalized)));
    }

    private static void adicionarIngredientes(Receita recipe, List<IngredientCommand> commands) {
        criarIngredientes(commands).forEach(recipe::adicionarIngrediente);
    }

    private static List<IngredienteReceita> criarIngredientes(List<IngredientCommand> commands) {
        List<IngredienteReceita> items = commands.stream()
            .map(item -> new IngredienteReceita(item.name().trim(), item.quantity(), item.unit().trim()))
            .toList();
        long distinct = items.stream().map(item -> normalizar(item.getNome())).distinct().count();
        if (distinct != items.size()) {
            throw new IllegalArgumentException("A receita não pode conter ingredientes repetidos");
        }
        return items;
    }

    private void rejeitarDuplicada(Long authorId, String name, Long ignoredId) {
        String normalized = normalizar(name);
        boolean exists = receitaRepository.findByAutor_Id(authorId).stream()
            .anyMatch(recipe -> !recipe.getId().equals(ignoredId)
                && normalizar(recipe.getNome()).equals(normalized));
        if (exists) {
            throw new IllegalArgumentException("Já existe uma receita com esse nome para este autor");
        }
    }

    private static String normalizar(String value) {
        return Normalizer.normalize(value, Normalizer.Form.NFD)
            .replaceAll("\\p{M}", "")
            .toLowerCase(Locale.ROOT)
            .trim();
    }

    private static PageResult<RecipeView> paginar(List<RecipeView> values, PageQuery query) {
        int page = Math.max(0, query.pageNumber());
        int size = Math.min(100, Math.max(1, query.pageSize()));
        var comparator = java.util.Comparator.comparing(RecipeView::id);
        for (var order : query.sort()) {
            java.util.Comparator<RecipeView> next = switch (order.property()) {
                case "nome" -> java.util.Comparator.comparing(RecipeView::name, String.CASE_INSENSITIVE_ORDER);
                case "categoria" -> java.util.Comparator.comparing(RecipeView::category, String.CASE_INSENSITIVE_ORDER);
                case "tempoPreparoMinutos", "preparationMinutes" ->
                    java.util.Comparator.comparingInt(RecipeView::preparationMinutes);
                case "status" -> java.util.Comparator.comparing(RecipeView::status);
                default -> java.util.Comparator.comparing(RecipeView::id);
            };
            comparator = comparator.thenComparing(order.ascending() ? next : next.reversed());
        }
        List<RecipeView> ordered = values.stream().sorted(comparator).toList();
        int start = Math.min(page * size, ordered.size());
        int end = Math.min(start + size, ordered.size());
        return new PageResult<>(ordered.subList(start, end), page, size, ordered.size(), query.sort());
    }

    private static ApplicationServiceException notFound(String message) {
        return new ApplicationServiceException(ApplicationServiceException.Code.NOT_FOUND, message);
    }

    private static ApplicationServiceException forbidden(String message) {
        return new ApplicationServiceException(ApplicationServiceException.Code.FORBIDDEN, message);
    }
}
