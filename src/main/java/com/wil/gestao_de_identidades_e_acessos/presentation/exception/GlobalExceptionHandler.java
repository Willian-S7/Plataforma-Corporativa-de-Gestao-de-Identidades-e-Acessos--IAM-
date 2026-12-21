package com.wil.gestao_de_identidades_e_acessos.presentation.exception;

import java.time.Instant;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.wil.gestao_de_identidades_e_acessos.domain.exception.departamentoException.DepartamentoInativoException;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.departamentoException.DepartamentoIsAtivoException;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.departamentoException.DepartamentoJaExistenteException;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.departamentoException.DepartamentoNotFoundException;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.grupoException.GrupoAtivoException;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.grupoException.GrupoInativoException;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.grupoException.GrupoJaAtribuidoUsuarioException;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.grupoException.GrupoJaExistsException;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.grupoException.GrupoNotFoundException;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.observabilidadeException.FiltroEventoAutenticacaoInvalidoException;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.roleException.PermissaoJaAtribuidaException;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.roleException.PermissaoNaoAtribuidaException;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.roleException.RoleCodigoInvalidoException;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.roleException.RoleInativaException;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.roleException.RoleJaExistenteException;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.roleException.RoleNaoEncontradaException;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.usuarioException.CredenciaisInvalidasException;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.usuarioException.SenhaAtualIncorretaException;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.usuarioException.UsuarioBloqueadoException;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.usuarioException.UsuarioEmailJaExisteException;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.usuarioException.UsuarioInativoException;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.usuarioException.UsuarioNotFoundException;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.usuarioException.UsuarioPendenteException;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.validationException.NovaSenhaIgualAnteriorException;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.validationException.RefreshTokenInvalidoException;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.validationException.RefreshTokenReutilizadoException;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.validationException.SenhaInvalidaException;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.validationException.SessaoInvalidaException;
import com.wil.gestao_de_identidades_e_acessos.domain.exception.validationException.TokenRecuperacaoSenhaInvalidoException;
import com.wil.gestao_de_identidades_e_acessos.presentation.dto.response.ErroResponse;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(DepartamentoNotFoundException.class)
    public ResponseEntity<ErroResponse> tratarDepartamentoNotFound(DepartamentoNotFoundException exception) {
        ErroResponse erro = new ErroResponse(
            HttpStatus.NOT_FOUND.value(), exception.getMessage(), Instant.now()
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(erro);
    }

    @ExceptionHandler({ DepartamentoJaExistenteException.class,
        DepartamentoInativoException.class, DepartamentoIsAtivoException.class })
    public ResponseEntity<ErroResponse> tratarConflitos(RuntimeException exception) {
        ErroResponse erro = new ErroResponse(
            HttpStatus.CONFLICT.value(), exception.getMessage(), Instant.now()
        );
        return ResponseEntity.status(HttpStatus.CONFLICT).body(erro);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroResponse> tratarMethodArgumentNotValidException(MethodArgumentNotValidException exception){

        String message = exception.getBindingResult().getFieldErrors().stream().map(erro -> erro.getField() + ": " + erro.getDefaultMessage()).collect(Collectors.joining("; "));

        ErroResponse erro = new ErroResponse(
            HttpStatus.BAD_REQUEST.value(), message, Instant.now()
        );

        return ResponseEntity.badRequest().body(erro);
    }

    @ExceptionHandler(UsuarioNotFoundException.class)
    public ResponseEntity<ErroResponse> tratarUsuarioNotFound(UsuarioNotFoundException exception) {
        ErroResponse erro = new ErroResponse(
            HttpStatus.NOT_FOUND.value(), exception.getMessage(), Instant.now()
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(erro);
    }

    @ExceptionHandler(UsuarioEmailJaExisteException.class)
    public ResponseEntity<ErroResponse> tratarUsuarioEmailJaExiste(UsuarioEmailJaExisteException exception) {
        ErroResponse erro = new ErroResponse(
            HttpStatus.CONFLICT.value(), exception.getMessage(), Instant.now()
        );
        return ResponseEntity.status(HttpStatus.CONFLICT).body(erro);
    }

    @ExceptionHandler(CredenciaisInvalidasException.class)
    public ResponseEntity<ErroResponse> TratarCredenciaisInvalidas(CredenciaisInvalidasException exception) {
        ErroResponse erro = new ErroResponse(
            HttpStatus.UNAUTHORIZED.value(), exception.getMessage(), Instant.now()
        );
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(erro);
    }

    @ExceptionHandler(UsuarioBloqueadoException.class)
    public ResponseEntity<ErroResponse> TratarUsuarioBloqueado(UsuarioBloqueadoException exception) {
        ErroResponse erro = new ErroResponse(
            HttpStatus.LOCKED.value(), exception.getMessage(), Instant.now()
        );
        return ResponseEntity.status(HttpStatus.LOCKED).body(erro);
    }
    
    @ExceptionHandler(UsuarioInativoException.class)
    public ResponseEntity<ErroResponse> TratarUsuarioInativo(UsuarioInativoException exception) {
        ErroResponse erro = new ErroResponse(
            HttpStatus.FORBIDDEN.value(), exception.getMessage(), Instant.now()
        );
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(erro);
    }

    @ExceptionHandler(UsuarioPendenteException.class)
    public ResponseEntity<ErroResponse> TratarUsuarioPendente(UsuarioPendenteException exception) {
        ErroResponse erro = new ErroResponse(
            HttpStatus.FORBIDDEN.value(), exception.getMessage(), Instant.now()
        );
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(erro);
    }

    @ExceptionHandler(SessaoInvalidaException.class)
    public ResponseEntity<ErroResponse> TratarSessaoInvalida(SessaoInvalidaException exception) {
        ErroResponse erro = new ErroResponse(
            HttpStatus.CONFLICT.value(), exception.getMessage(), Instant.now()
        );
        return ResponseEntity.status(HttpStatus.CONFLICT).body(erro);
    }

    @ExceptionHandler(GrupoAtivoException.class)
    public ResponseEntity<ErroResponse> TratarGrupoAtivo(GrupoAtivoException exception) {
        ErroResponse erro = new ErroResponse(
            HttpStatus.CONFLICT.value(), exception.getMessage(), Instant.now()
        );
        return ResponseEntity.status(HttpStatus.CONFLICT).body(erro);
    }

    @ExceptionHandler(GrupoNotFoundException.class)
    public ResponseEntity<ErroResponse> TratarGrupoNotFound(GrupoNotFoundException exception) {
        ErroResponse erro = new ErroResponse(
            HttpStatus.NOT_FOUND.value(), exception.getMessage(), Instant.now()
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(erro);
    }

    @ExceptionHandler(GrupoJaExistsException.class)
    public ResponseEntity<ErroResponse> TratarGrupoJaexists(GrupoJaExistsException exception) {
        ErroResponse erro = new ErroResponse(
            HttpStatus.CONFLICT.value(), exception.getMessage(), Instant.now()
        );
        return ResponseEntity.status(HttpStatus.CONFLICT).body(erro);
    }

    @ExceptionHandler(GrupoInativoException.class)
    public ResponseEntity<ErroResponse> TratarGrupoInativo(GrupoInativoException exception) {
        ErroResponse erro = new ErroResponse(
            HttpStatus.CONFLICT.value(), exception.getMessage(), Instant.now()
        );
        return ResponseEntity.status(HttpStatus.CONFLICT).body(erro);
    }

    @ExceptionHandler(RoleNaoEncontradaException.class)
    public ResponseEntity<ErroResponse> TratarRoleNotFound(RoleNaoEncontradaException exception) {
        ErroResponse erro = new ErroResponse(
            HttpStatus.NOT_FOUND.value(), exception.getMessage(), Instant.now()
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(erro);
    }
    
    @ExceptionHandler(RoleJaExistenteException.class)
    public ResponseEntity<ErroResponse> TratarRoleJaExistente(RoleJaExistenteException exception) {
        ErroResponse erro = new ErroResponse(
            HttpStatus.CONFLICT.value(), exception.getMessage(), Instant.now()
        );
        return ResponseEntity.status(HttpStatus.CONFLICT).body(erro);
    }

    @ExceptionHandler(RoleInativaException.class)
    public ResponseEntity<ErroResponse> TratarRoleInativa(RoleInativaException exception) {
        ErroResponse erro = new ErroResponse(
            HttpStatus.CONFLICT.value(), exception.getMessage(), Instant.now()
        );
        return ResponseEntity.status(HttpStatus.CONFLICT).body(erro);
    }

    @ExceptionHandler(PermissaoJaAtribuidaException.class)
    public ResponseEntity<ErroResponse> TratarPermissaoJaAtribuida(PermissaoJaAtribuidaException exception) {
        ErroResponse erro = new ErroResponse(
            HttpStatus.CONFLICT.value(), exception.getMessage(), Instant.now()
        );
        return ResponseEntity.status(HttpStatus.CONFLICT).body(erro);
    }

    @ExceptionHandler(PermissaoNaoAtribuidaException.class)
    public ResponseEntity<ErroResponse> TratarPermissaoNaoAtribuida(PermissaoNaoAtribuidaException exception) {
        ErroResponse erro = new ErroResponse(
            HttpStatus.CONFLICT.value(), exception.getMessage(), Instant.now()
        );
        return ResponseEntity.status(HttpStatus.CONFLICT).body(erro);
    }

    @ExceptionHandler(RoleCodigoInvalidoException.class)
    public ResponseEntity<ErroResponse> TratarRoleCodigoInvalido(RoleCodigoInvalidoException exception) {
        ErroResponse erro = new ErroResponse(
            HttpStatus.BAD_REQUEST.value(), exception.getMessage(), Instant.now()
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(erro);
    }

    @ExceptionHandler(GrupoJaAtribuidoUsuarioException.class)
    public ResponseEntity<ErroResponse> TratarGrupoJaAtribuido(GrupoJaAtribuidoUsuarioException exception) {
        ErroResponse erro = new ErroResponse(
            HttpStatus.CONFLICT.value(), exception.getMessage(), Instant.now()
        );
        return ResponseEntity.status(HttpStatus.CONFLICT).body(erro);
    }

    @ExceptionHandler(TokenRecuperacaoSenhaInvalidoException.class)
    public ResponseEntity<ErroResponse> TratarTokenRecuperacaoSenhaInvalido(TokenRecuperacaoSenhaInvalidoException exception) {
        ErroResponse erro = new ErroResponse(
            HttpStatus.BAD_REQUEST.value(), exception.getMessage(), Instant.now()
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(erro);
    }

    @ExceptionHandler(NovaSenhaIgualAnteriorException.class)
    public ResponseEntity<ErroResponse> TratarSenhaIgualAnterior(NovaSenhaIgualAnteriorException exception) {
        ErroResponse erro = new ErroResponse(
            HttpStatus.BAD_REQUEST.value(), exception.getMessage(), Instant.now()
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(erro);
    }

    @ExceptionHandler(SenhaInvalidaException.class)
    public ResponseEntity<ErroResponse> TratarSenhaInvalida(SenhaInvalidaException exception) {
        ErroResponse erro = new ErroResponse(
            HttpStatus.BAD_REQUEST.value(), exception.getMessage(), Instant.now()
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(erro);
    }

    @ExceptionHandler(SenhaAtualIncorretaException.class)
    public ResponseEntity<ErroResponse> TratarSenhaAtualIncorreta(SenhaAtualIncorretaException exception) {
        ErroResponse erro = new ErroResponse(
            HttpStatus.BAD_REQUEST.value(), exception.getMessage(), Instant.now()
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(erro);
    }

    @ExceptionHandler(RefreshTokenReutilizadoException.class)
    public ResponseEntity<ErroResponse> TratarTokenReutilizado(RefreshTokenReutilizadoException exception) {
        ErroResponse erro = new ErroResponse(
            HttpStatus.UNAUTHORIZED.value(), exception.getMessage(), Instant.now()
        );
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(erro);
    }

    @ExceptionHandler(RefreshTokenInvalidoException.class)
    public ResponseEntity<ErroResponse> TratarTokenInvalido(RefreshTokenInvalidoException exception) {
        ErroResponse erro = new ErroResponse(
            HttpStatus.UNAUTHORIZED.value(), exception.getMessage(), Instant.now()
        );
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(erro);
    }

    @ExceptionHandler(FiltroEventoAutenticacaoInvalidoException.class)
    public ResponseEntity<ErroResponse> TratarFiltroEventoInvalido(FiltroEventoAutenticacaoInvalidoException exception) {
        ErroResponse erro = new ErroResponse(
            HttpStatus.BAD_REQUEST.value(), exception.getMessage(), Instant.now()
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(erro);
    }
}