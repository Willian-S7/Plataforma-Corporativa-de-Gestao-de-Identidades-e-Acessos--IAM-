package com.wil.gestao_de_identidades_e_acessos.infrastructure.bootstrap;

import java.time.Instant;
import java.util.Locale;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import com.wil.gestao_de_identidades_e_acessos.application.port.DepartamentoRepository;
import com.wil.gestao_de_identidades_e_acessos.application.port.GrupoRepository;
import com.wil.gestao_de_identidades_e_acessos.application.port.PasswordHasherUsuario;
import com.wil.gestao_de_identidades_e_acessos.application.port.RoleRepository;
import com.wil.gestao_de_identidades_e_acessos.application.port.UsuarioRepository;
import com.wil.gestao_de_identidades_e_acessos.application.service.PoliticaSenhaService;
import com.wil.gestao_de_identidades_e_acessos.domain.enums.StatusUsuario;
import com.wil.gestao_de_identidades_e_acessos.domain.model.Departamento;
import com.wil.gestao_de_identidades_e_acessos.domain.model.Grupo;
import com.wil.gestao_de_identidades_e_acessos.domain.model.Role;
import com.wil.gestao_de_identidades_e_acessos.domain.model.Usuario;

import jakarta.transaction.Transactional;

@Component
@ConditionalOnProperty(prefix = "iam.admin", name = "enabled", havingValue = "true")
public class AdminInitializer implements CommandLineRunner{

    private final UsuarioRepository usuarioRepository;
    private final DepartamentoRepository departamentoRepository;
    private final GrupoRepository grupoRepository;
    private final RoleRepository roleRepository;
    private final PasswordHasherUsuario passwordHasherUsuario;
    private final PoliticaSenhaService politicaSenhaService;
    private final String email;
    private final String senha;

    public AdminInitializer(UsuarioRepository usuarioRepository, 
        DepartamentoRepository departamentoRepository, 
        GrupoRepository grupoRepository, 
        RoleRepository roleRepository, 
        PasswordHasherUsuario passwordHasherUsuario,
        PoliticaSenhaService politicaSenhaService, 
        @Value("${iam.admin.email}") String email,
        @Value("${iam.admin.password}") String senha) {
        this.usuarioRepository = usuarioRepository;
        this.departamentoRepository = departamentoRepository;
        this.grupoRepository = grupoRepository;
        this.roleRepository = roleRepository;
        this.passwordHasherUsuario = passwordHasherUsuario;
        this.politicaSenhaService = politicaSenhaService;
        this.email = email;
        this.senha = senha;
    }

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        if(email == null || email.isBlank()) {
            throw new IllegalStateException("Email do administrador não configurado");
        }

        if(usuarioRepository.existsByEmailIgnoreCase(email)) {
            return;
        }

        politicaSenhaService.validarSenha(senha);

        String senhaHash = passwordHasherUsuario.hash(senha);

        Instant agora = Instant.now();

        Departamento departamento = departamentoRepository.findByNomeIgnoreCase("Administração").orElse(null);

        if(departamento == null) {
            departamento = new Departamento();
            departamento.setNome("Administração");
            departamento.setDescricao("Departamento administrativo do sistema");
            departamento.setAtivo(true);
            departamento.setDataCriacao(agora);

            departamento = departamentoRepository.save(departamento);
        }

        if(!departamento.isAtivo()) {
            throw new IllegalStateException("Departamento administrativo inativo");
        }

        Role role = roleRepository.findByCodigo("ADMIN").orElse(null);

        if(role == null) {
            role = new Role();
            role.setCodigo("ADMIN");
            role.setNome("Administrador");
            role.setDescricao("Administrador geral do sistema");
            role.setAtivo(true);
            role.setDataCriacao(agora);
            
            role = roleRepository.save(role);
        }

        if(!role.isAtivo()){
            throw new IllegalStateException("Role Administrador inativo");
        }

        Grupo grupo = grupoRepository.findByNomeIgnoreCase("ADMINISTRADORES").orElse(null);

        if(grupo == null) {
            grupo = new Grupo();
            grupo.setNome("ADMINISTRADORES");
            grupo.setDescricao("Grupo geral dos administradores");
            grupo.setDataCriacao(agora);
            grupo.setAtivo(true);
            grupo.getRoles().add(role);
            grupo = grupoRepository.save(grupo);
        }

        if (!grupo.isAtivo()) {
            throw new IllegalStateException("Grupo administrativo inativo");
        }

        if (grupo.getRoles().stream().noneMatch(roles -> "ADMIN".equals(roles.getCodigo()))) {
            throw new IllegalStateException("Grupo administrativo sem role ADMIN");
        }

        Usuario usuario = new Usuario();
        usuario.setNome("Administrador");
        usuario.setEmail(email.trim().toLowerCase(Locale.ROOT));
        usuario.setSenhaHash(senhaHash);
        usuario.setStatus(StatusUsuario.ATIVO);
        usuario.setTentativasFalhas(0);
        usuario.setBloqueadoAte(null);
        usuario.setDataCriacao(agora);
        usuario.setDataAtualizacao(agora);
        usuario.setDepartamentoId(departamento.getId());

        usuario = usuarioRepository.save(usuario);

        usuarioRepository.adicionarGrupo(usuario.getId(), grupo.getId());
    }
}
