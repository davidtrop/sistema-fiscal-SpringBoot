package com.github.davidtrop.sistema_notas.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class FaturaDTO {
    @NotBlank(message = "O ID da fatura é obrigatório")
    private String idFaturaCliente;

    @NotBlank(message = "O CNPJ é obrigatório")
    @Pattern(regexp = "^(?!^(\\d)\\1{13}$)\\d{2}\\.\\d{3}\\.\\d{3}/\\d{4}-\\d{2}$", message = "CNPJ inválido")
    private String cnpjCliente;

    @NotNull(message = "O valor total é obrigatório")
    @Positive(message = "O valor total deve ser positivo")
    private BigDecimal valorTotal;

    @NotBlank(message = "A descrição é obrigatória")
    @Size(min = 5, max = 200)
    private String descricao;
}