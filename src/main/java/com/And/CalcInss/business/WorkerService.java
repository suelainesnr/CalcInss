package com.And.CalcInss.business;

import com.And.CalcInss.exceptions.WorkerNotFoundException;
import com.And.CalcInss.infraEstructure.Entity.Worker;
import com.And.CalcInss.infraEstructure.Repository.WorkerRepository;
import lombok.Builder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Builder
public class WorkerService {
    private final WorkerRepository workerRepository;


  public Worker salvarWorker(Worker worker){
        worker.verifiqueSalarioNegativo();
       return workerRepository.saveAndFlush(worker);

    }

    public Worker buscarWorkerPorId(Long id){
        return workerRepository.findById(id).orElseThrow(() -> new WorkerNotFoundException("Worker não encontrado"));
    }
    public Worker deletarWorkerPorId(Long id){
        Worker worker = buscarWorkerPorId(id);
        try {
            workerRepository.deleteById(id);
        } catch (Exception e) {
            throw new RuntimeException("Erro ao deletar Worker: " + e.getMessage());
        }
        workerRepository.deleteById(id);
        return worker;
    }
    public Worker atualizarWorkerPorId(Long id, Worker worker) {
        worker.verifiqueSalarioNegativo();
        Worker workerEntity = buscarWorkerPorId(id);
        Worker workerAtualizado = Worker.builder()
                .name(worker.getName() != null ? worker.getName() : workerEntity.getName())
                .salario(worker.getSalario() != null ? worker.getSalario() : workerEntity.getSalario())
                .id(workerEntity.getId())
                .build();
       return workerRepository.saveAndFlush(workerAtualizado);
    }
    public List<Worker> listarTodosOsWorkers() {
        return workerRepository.findAll();
    }





    
}
