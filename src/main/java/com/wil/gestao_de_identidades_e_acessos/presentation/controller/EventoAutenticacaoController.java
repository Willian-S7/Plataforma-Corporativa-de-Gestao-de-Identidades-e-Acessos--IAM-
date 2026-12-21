package com.wil.gestao_de_identidades_e_acessos.presentation.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.wil.gestao_de_identidades_e_acessos.application.dto.input.BuscarEventosAutenticacaoInput;
import com.wil.gestao_de_identidades_e_acessos.application.dto.output.PaginaOutput;
import com.wil.gestao_de_identidades_e_acessos.application.usecase.usuarioUseCases.BuscarEventosAutenticacaoUseCase;
import com.wil.gestao_de_identidades_e_acessos.domain.model.EventoAutenticacao;
import com.wil.gestao_de_identidades_e_acessos.presentation.dto.request.BuscarEventosRequest;
import com.wil.gestao_de_identidades_e_acessos.presentation.dto.response.EventoAutenticacaoResponse;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/eventos-autenticacao")
public class EventoAutenticacaoController {

    private final BuscarEventosAutenticacaoUseCase buscarEventosAutenticacaoUseCase;

    public EventoAutenticacaoController(BuscarEventosAutenticacaoUseCase buscarEventosAutenticacaoUseCase) {
        this.buscarEventosAutenticacaoUseCase = buscarEventosAutenticacaoUseCase;
    }

    private EventoAutenticacaoResponse toDTO(EventoAutenticacao evento){
        EventoAutenticacaoResponse response = new EventoAutenticacaoResponse(
            evento.getId(), evento.getUsuarioId(), evento.getSessaoId(),evento.getTipo(),
            evento.getIpOrigem(), evento.getUserAgent(), evento.getCriadoEm()
        );

        return response;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('AUDITORIA_READ')")
    public ResponseEntity<PaginaOutput<EventoAutenticacaoResponse>> buscarEventos(@ModelAttribute @Valid BuscarEventosRequest request) {

        int page = request.page() != null ? request.page() : 0;

        int size = request.size() != null ? request.size() : 20;

        BuscarEventosAutenticacaoInput input = new BuscarEventosAutenticacaoInput(
            request.usuarioId(), request.tipo(), request.dataInicio(), request.dataFim(), page, size);

        PaginaOutput<EventoAutenticacao> eventos = buscarEventosAutenticacaoUseCase.buscarEventos(input);

        PaginaOutput<EventoAutenticacaoResponse> response = eventos.map(evento -> toDTO(evento));
        return ResponseEntity.ok(response);  
    }
}
