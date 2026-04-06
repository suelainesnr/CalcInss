package com.And.CalcInss.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class WorkerResquest {
    @NotBlank(message = "O nome é obrigatório")
    @Size(min = 3, max = 120, message = "nome deve ter entre 3 e 120 caracteres")
    private String nome;
    @NotNull(message = "O salário é obrigatório")
    @Positive(message = "O salário deve ser maior que zero")
    private Double salario;

}
