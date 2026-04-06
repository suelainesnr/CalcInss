package com.And.CalcInss.controller;

import com.And.CalcInss.business.WorkerService;
import com.And.CalcInss.dtos.WorkerResponse;
import com.And.CalcInss.dtos.WorkerResquest;
import com.And.CalcInss.infraEstructure.Entity.Worker;
import com.And.CalcInss.mapper.WorkerMapper;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/workers")
public class WorkerController {
    private final WorkerService workerService;

    public WorkerController(WorkerService workerService) {
        this.workerService = workerService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<WorkerResponse> buscarWorkerPorId(@PathVariable Long id) {
        Worker worker =workerService.buscarWorkerPorId(id);
            WorkerResponse workerResponse = WorkerMapper.toDto(worker);
        return ResponseEntity.ok(workerResponse);
    }
    @GetMapping
    public ResponseEntity <List<WorkerResponse>> listarTodosOsWorkers(){
        List<Worker> workers = workerService.listarTodosOsWorkers();
        return ResponseEntity.ok(WorkerMapper.toDtoList(workers));
    }

    @PostMapping
    @ResponseStatus(value = HttpStatus.CREATED)
    public ResponseEntity<WorkerResponse> salvarWorker(@RequestBody @Valid WorkerResquest workerResquest){
            Worker workerEntity = WorkerMapper.toEntity(workerResquest);
            Worker workerSalvo = workerService.salvarWorker(workerEntity);
            WorkerResponse workerResponse = WorkerMapper.toDto(workerSalvo);
            return ResponseEntity.created(null).body(workerResponse);
       // WorkerResponse workerResponse= WorkerMapper.toDto(workerService.salvarWorker(WorkerMapper.toEntity(worker)));
        //return ResponseEntity.created(null).build();
    }
    @PutMapping("/{id}")
    public ResponseEntity<WorkerResponse> atualizarWorkerPorId(@PathVariable Long id, @RequestBody @Valid WorkerResquest workerResquest) {
        Worker worker= workerService.atualizarWorkerPorId(id, WorkerMapper.toEntity(workerResquest));
        return ResponseEntity.ok().body(WorkerMapper.toDto(worker));
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletarWorkerPorId(@PathVariable Long id) {
        workerService.deletarWorkerPorId(id);
        return ResponseEntity.ok().build();
    }
    @GetMapping("/{id}/inss")
    public ResponseEntity<Double> calcularInss(@PathVariable Long id) {
        Worker worker = workerService.buscarWorkerPorId(id);
        double inss = worker.calcularINSS();
        return ResponseEntity.ok(inss);
    }


}
