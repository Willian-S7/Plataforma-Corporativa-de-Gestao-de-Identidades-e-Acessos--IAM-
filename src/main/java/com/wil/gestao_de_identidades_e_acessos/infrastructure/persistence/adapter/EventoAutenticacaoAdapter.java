package com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.adapter;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;

import com.wil.gestao_de_identidades_e_acessos.application.dto.input.BuscarEventosAutenticacaoInput;
import com.wil.gestao_de_identidades_e_acessos.application.dto.output.PaginaOutput;
import com.wil.gestao_de_identidades_e_acessos.application.port.EventoAutenticacaoRepository;
import com.wil.gestao_de_identidades_e_acessos.domain.model.EventoAutenticacao;
import com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.entity.EventoAutenticacaoEntity;
import com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.mapper.EventoAutenticacaoMapper;
import com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.repository.EventoAutenticacaoJpaRepository;
import com.wil.gestao_de_identidades_e_acessos.infrastructure.persistence.specification.EventoAutenticacaoSpecification;

@Repository
public class EventoAutenticacaoAdapter implements EventoAutenticacaoRepository{

    private final EventoAutenticacaoJpaRepository eventoAutenticacaoJpaRepository;
    private final EventoAutenticacaoMapper eventoAutenticacaoMapper;

    public EventoAutenticacaoAdapter(EventoAutenticacaoJpaRepository eventoAutenticacaoJpaRepository, EventoAutenticacaoMapper eventoAutenticacaoMapper) {
        this.eventoAutenticacaoJpaRepository = eventoAutenticacaoJpaRepository;
        this.eventoAutenticacaoMapper = eventoAutenticacaoMapper;
    }

    @Override
    public EventoAutenticacao save(EventoAutenticacao eventoAutenticacao) {

        EventoAutenticacaoEntity entity = eventoAutenticacaoMapper.toEntity(eventoAutenticacao);
        EventoAutenticacaoEntity salvo = eventoAutenticacaoJpaRepository.save(entity);

        return eventoAutenticacaoMapper.toDomain(salvo);
    }

    @Override
    public PaginaOutput<EventoAutenticacao> buscarEventos(BuscarEventosAutenticacaoInput input) {
        Specification<EventoAutenticacaoEntity> specification = Specification.unrestricted();

        specification = specification.and(EventoAutenticacaoSpecification.porUsuarioId(input.usuarioId()));
        specification = specification.and(EventoAutenticacaoSpecification.porTipo(input.tipo()));
        specification = specification.and(EventoAutenticacaoSpecification.porDataInicio(input.dataInicio()));
        specification = specification.and(EventoAutenticacaoSpecification.porDataFim(input.dataFim()));

        Sort sort = Sort.by(Sort.Direction.DESC, "criadoEm", "id");
        Pageable pageable = PageRequest.of(input.page(), input.size(), sort);

        Page<EventoAutenticacaoEntity> lista = eventoAutenticacaoJpaRepository.findAll(specification, pageable);
        
        List<EventoAutenticacao> conteudo = lista.getContent().stream().map(evento  -> eventoAutenticacaoMapper.toDomain(evento)).toList();

        PaginaOutput<EventoAutenticacao> eventosPage = new PaginaOutput<>(conteudo, lista.getNumber(), lista.getSize(), lista.getTotalElements(), lista.getTotalPages()); 

        return eventosPage;
    }

}
