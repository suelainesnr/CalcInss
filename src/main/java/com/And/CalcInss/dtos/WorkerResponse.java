package com.And.CalcInss.dtos;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class WorkerResponse {
    private Long id;
    private String nome;
    private Double salario;
}
