package com.And.CalcInss.infraEstructure.Entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class WorkerTest {

    @Test
    void calcularINSS() {
        Worker worker = new Worker(1L,"João", 11000.00);
        double inss = worker.calcularINSS();
        System.out.println("INSS: " + inss);
        assertEquals(988.07, inss, 0.01);
    }
}