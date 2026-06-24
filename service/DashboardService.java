package com.bitrx.sistemachamados.service;

import com.bitrx.sistemachamados.repository.ChamadoRepository;
import com.bitrx.sistemachamados.dto.*;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class DashboardService {

    private final ChamadoRepository chamadoRepository;

    public DashboardService(ChamadoRepository chamadoRepository) {
        this.chamadoRepository = chamadoRepository;
    }

    public List<ChamadosPorDiaDTO> chamadosPorDia(LocalDateTime inicio, LocalDateTime fim){
        return chamadoRepository.chamadosPorDia(inicio, fim);
    }

    public List<DashboardPizzaDTO> tipoAtendimento(LocalDateTime inicio, LocalDateTime fim){
        return chamadoRepository.chamadosPorTipoAtendimento(inicio,fim);
    }

    public List<DashboardPizzaDTO> tipoSolicitacao(LocalDateTime inicio, LocalDateTime fim){
        return chamadoRepository.chamadosPorTipoSolicitacao(inicio,fim);
    }
}