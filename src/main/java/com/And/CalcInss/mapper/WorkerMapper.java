package com.And.CalcInss.mapper;

import com.And.CalcInss.dtos.WorkerResponse;
import com.And.CalcInss.dtos.WorkerResquest;
import com.And.CalcInss.infraEstructure.Entity.Worker;

import java.util.List;

public class WorkerMapper {
    public static Worker toEntity(WorkerResquest workerResquest) {
        if (workerResquest == null) {
            return null;
        }
        return  Worker.builder()
                .name(workerResquest.getNome())
                .salario(workerResquest.getSalario())
                .build();

    }

    public static WorkerResponse toDto(Worker worker) {
        if (worker == null) {
            return null;
        }
        return WorkerResponse.builder()
                .id(worker.getId())
                .nome(worker.getName())
                .salario(worker.getSalario())
                .build();
    }
    public static List<WorkerResponse> toDtoList(List<Worker> workers) {
        if (workers == null) {
            return null;
        }
        return workers.stream()
                .map(WorkerMapper::toDto)
                .toList();
    }


}
