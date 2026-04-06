package com.And.CalcInss.infraEstructure.Entity;

import com.And.CalcInss.exceptions.SalarioNegatigoException;
import com.And.CalcInss.exceptions.WorkerException;
import jakarta.persistence.*;
import lombok.*;

import java.security.PrivilegedActionException;

@Entity
@Table(name = "tb_workers")
@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Worker {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;
    private String name;
    private Double salario;



    public  double calcularINSS() {
        if(salario == 0.0){
            throw new WorkerException("Salário não pode ser zero");
        }

        verifiqueSalarioNegativo();

        double inss = 0.0;

        if (salario <= 1621.00) {
            inss = salario * 0.075;

        } else if (salario <= 2902.84) {
            inss = getCalculoBase() +
                    ((salario - 1621.00) * 0.09);

        } else if (salario <= 4354.27) {
            inss = (1621.00 * 0.075) +
                    ((2902.85 - 1621.00) * 0.09) +
                    ((salario - 2902.85) * 0.12);

        } else if (salario <= 8475.55){
            inss = (1621.00 * 0.075) +
                    ((2902.84 - 1621.00) * 0.09) +
                    ((4354.27 - 2902.85) * 0.12) +
                    ((salario - 4354.28) * 0.14);
        }else{
            inss= 988.07;
        }

        return inss;


    }

    public void verifiqueSalarioNegativo() {
        if(salario <0.0){
            throw new SalarioNegatigoException("Salário não pode ser negativo");
        }
    }

    private static double getCalculoBase() {
        return 1621.01 * 0.075;
    }
}
