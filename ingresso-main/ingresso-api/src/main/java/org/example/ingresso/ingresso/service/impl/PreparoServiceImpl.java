package org.example.ingresso.ingresso.service.impl;

import org.example.ingresso.ingresso.model.PreparoAgendado;
import org.example.ingresso.ingresso.model.Receita;
import org.example.ingresso.ingresso.model.Usuario;
import org.example.ingresso.ingresso.model.enums.PreparoStatus;
import org.example.ingresso.ingresso.model.enums.ReceitaStatus;
import org.example.ingresso.ingresso.model.enums.UsuarioPerfil;
import org.example.ingresso.ingresso.repository.PreparoAgendadoRepository;
import org.example.ingresso.ingresso.repository.ReceitaRepository;
import org.example.ingresso.ingresso.repository.UsuarioRepository;
import org.example.ingresso.ingresso.service.PreparoService;
import org.example.ingresso.ingresso.service.dto.PreparoContracts.PreparationView;
import org.example.ingresso.ingresso.service.dto.PreparoContracts.RecipeUsage;
import org.example.ingresso.ingresso.service.dto.PreparoContracts.ScheduleCommand;
import org.example.ingresso.ingresso.service.dto.PreparoContracts.UsageReport;
import org.example.ingresso.ingresso.service.exception.ApplicationServiceException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class PreparoServiceImpl implements PreparoService {

    private static final ZoneId ZONE = ZoneId.of("America/Sao_Paulo");
    private static final List<PreparoStatus> ACTIVE_STATUSES = List.of(
        PreparoStatus.AGENDADO,
        PreparoStatus.EM_PREPARO
    );

    private final PreparoAgendadoRepository preparoRepository;
    private final ReceitaRepository receitaRepository;
    private final UsuarioRepository usuarioRepository;

    public PreparoServiceImpl(
        PreparoAgendadoRepository preparoRepository,
        ReceitaRepository receitaRepository,
        UsuarioRepository usuarioRepository
    ) {
        this.preparoRepository = preparoRepository;
        this.receitaRepository = receitaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    @Transactional
    public PreparationView agendar(ScheduleCommand command, Long usuarioId) {
        Usuario usuario = usuarioRepository.findWithLockById(usuarioId)
            .orElseThrow(() -> notFound("Usuário não encontrado"));
        if (!usuario.getPerfis().contains(UsuarioPerfil.COZINHEIRO)) {
            throw forbidden("Somente COZINHEIRO pode agendar preparos");
        }
        Receita receita = receitaRepository.findWithDetailsById(command.recipeId())
            .filter(item -> item.getStatus() == ReceitaStatus.PUBLICADA)
            .orElseThrow(() -> notFound("Receita publicada não encontrada"));

        Instant now = Instant.now();
        if (command.start() == null || !command.start().isAfter(now)) {
            throw new IllegalArgumentException("A data e hora do preparo devem estar no futuro");
        }

        LocalDate scheduledDay = command.start().atZone(ZONE).toLocalDate();
        Instant dayStart = scheduledDay.atStartOfDay(ZONE).toInstant();
        Instant nextDay = scheduledDay.plusDays(1).atStartOfDay(ZONE).toInstant();
        long dailyCount = preparoRepository.findByUsuario_IdAndStatusAndInicioGreaterThanEqualAndInicioLessThan(
            usuarioId, PreparoStatus.AGENDADO, dayStart, nextDay
        ).size();
        if (dailyCount >= 5) {
            throw new IllegalArgumentException("O limite é de 5 preparos agendados por dia");
        }

        Instant end = command.start().plusSeconds((long) receita.getTempoPreparoMinutos() * 60);
        List<PreparoAgendado> activePreparations =
            preparoRepository.findByUsuario_IdAndStatusIn(usuarioId, ACTIVE_STATUSES);
        if (activePreparations.stream().anyMatch(active ->
            active.getReceita().getId().equals(receita.getId())
                && active.getInicio().equals(command.start())
        )) {
            throw new IllegalArgumentException("A mesma receita já está agendada para este horário");
        }
        for (PreparoAgendado active : activePreparations) {
            Instant activeEnd = active.getInicio().plusSeconds(
                (long) active.getReceita().getTempoPreparoMinutos() * 60
            );
            if (command.start().isBefore(activeEnd) && active.getInicio().isBefore(end)) {
                throw new IllegalArgumentException("Este horário conflita com outro preparo agendado");
            }
        }

        return toView(preparoRepository.save(
            new PreparoAgendado(usuario, receita, command.start(), command.portions())
        ));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PreparationView> listar(Long usuarioId, String status) {
        List<PreparoAgendado> preparations = preparoRepository.findByUsuario_IdOrderByInicioDesc(usuarioId);
        if (status == null || status.isBlank()) {
            return preparations.stream().map(PreparoServiceImpl::toView).toList();
        }
        PreparoStatus selected;
        try {
            selected = PreparoStatus.valueOf(status.trim().toUpperCase());
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("Filtro de status inválido");
        }
        return preparations.stream()
            .filter(preparation -> preparation.getStatus() == selected)
            .map(PreparoServiceImpl::toView)
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PreparationView obter(Long id, Long usuarioId) {
        return toView(obterDoUsuario(id, usuarioId));
    }

    @Override
    @Transactional
    public PreparationView iniciar(Long id, Long usuarioId) {
        PreparoAgendado preparation = obterDoUsuario(id, usuarioId);
        preparation.iniciar();
        return toView(preparoRepository.save(preparation));
    }

    @Override
    @Transactional
    public PreparationView concluir(Long id, Long usuarioId) {
        PreparoAgendado preparation = obterDoUsuario(id, usuarioId);
        preparation.concluir();
        return toView(preparoRepository.save(preparation));
    }

    @Override
    @Transactional
    public void cancelar(Long id, Long usuarioId) {
        PreparoAgendado preparation = obterDoUsuario(id, usuarioId);
        if (preparation.getStatus() != PreparoStatus.AGENDADO) {
            throw new IllegalArgumentException("Somente preparos AGENDADOS podem ser cancelados");
        }
        if (Instant.now().isAfter(preparation.getInicio().minusSeconds(60 * 60))) {
            throw new IllegalArgumentException("O cancelamento só é permitido até 60 minutos antes do início");
        }
        preparation.cancelar();
        preparoRepository.save(preparation);
    }

    @Override
    @Transactional(readOnly = true)
    public UsageReport relatorio(Long actorId, boolean admin) {
        List<PreparoAgendado> preparations = preparoRepository.findAll().stream()
            .filter(preparation -> admin || preparation.getReceita().getAutor().getId().equals(actorId))
            .toList();
        Map<PreparoStatus, Long> totals = preparations.stream()
            .collect(Collectors.groupingBy(PreparoAgendado::getStatus, Collectors.counting()));
        long duration = preparations.stream()
            .filter(preparation -> preparation.getStatus() != PreparoStatus.CANCELADO)
            .mapToLong(preparation -> preparation.getReceita().getTempoPreparoMinutos())
            .sum();
        List<RecipeUsage> mostScheduled = preparations.stream()
            .collect(Collectors.groupingBy(
                preparation -> preparation.getReceita(),
                Collectors.counting()
            ))
            .entrySet().stream()
            .map(entry -> new RecipeUsage(entry.getKey().getId(), entry.getKey().getNome(), entry.getValue()))
            .sorted(Comparator.comparingLong(RecipeUsage::totalAgendamentos).reversed())
            .limit(10)
            .toList();
        return new UsageReport(
            totals.getOrDefault(PreparoStatus.AGENDADO, 0L),
            totals.getOrDefault(PreparoStatus.EM_PREPARO, 0L),
            totals.getOrDefault(PreparoStatus.CONCLUIDO, 0L),
            totals.getOrDefault(PreparoStatus.CANCELADO, 0L),
            duration,
            mostScheduled
        );
    }

    private PreparoAgendado obterDoUsuario(Long id, Long usuarioId) {
        PreparoAgendado preparation = preparoRepository.findById(id)
            .orElseThrow(() -> notFound("Preparo não encontrado"));
        if (!preparation.getUsuario().getId().equals(usuarioId)) {
            throw forbidden("Você não pode acessar preparos de outro usuário");
        }
        return preparation;
    }

    private static PreparationView toView(PreparoAgendado preparation) {
        return new PreparationView(
            preparation.getId(),
            preparation.getReceita().getId(),
            preparation.getReceita().getNome(),
            preparation.getReceita().getTempoPreparoMinutos(),
            preparation.getInicio(),
            preparation.getPorcoes(),
            preparation.getStatus().name()
        );
    }

    private static ApplicationServiceException notFound(String message) {
        return new ApplicationServiceException(ApplicationServiceException.Code.NOT_FOUND, message);
    }

    private static ApplicationServiceException forbidden(String message) {
        return new ApplicationServiceException(ApplicationServiceException.Code.FORBIDDEN, message);
    }
}
