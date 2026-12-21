package com.wil.gestao_de_identidades_e_acessos.application.dto.output;

import java.util.List;
import java.util.function.Function;

public record PaginaOutput<T>(
    List<T> conteudo,
    int pagina,
    int tamanho,
    long totalElementos,
    int totalPaginas
) {
    public <R> PaginaOutput<R> map(Function<? super T, ? extends R> mapper) {

        List<R> conteudoConvertido = conteudo.stream().<R>map(mapper).toList();

        return new PaginaOutput<>(
            conteudoConvertido, pagina, tamanho, totalElementos, totalPaginas);
    }
}