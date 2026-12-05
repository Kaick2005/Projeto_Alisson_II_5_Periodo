package org.example.ingresso.ingresso.service;

import org.example.ingresso.ingresso.service.dto.PreparoContracts.PreparationView;
import org.example.ingresso.ingresso.service.dto.PreparoContracts.ScheduleCommand;
import org.example.ingresso.ingresso.service.dto.PreparoContracts.UsageReport;
import java.util.List;

public interface PreparoService {
    PreparationView agendar(ScheduleCommand command, Long usuarioId);
    List<PreparationView> listar(Long usuarioId, String status);
    PreparationView obter(Long id, Long usuarioId);
    PreparationView iniciar(Long id, Long usuarioId);
    PreparationView concluir(Long id, Long usuarioId);
    void cancelar(Long id, Long usuarioId);
    UsageReport relatorio(Long actorId, boolean admin);
}
