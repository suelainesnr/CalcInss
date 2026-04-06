package com.And.CalcInss.infraEstructure.Repository;

import com.And.CalcInss.infraEstructure.Entity.Worker;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface WorkerRepository extends JpaRepository<Worker, Long> {
   Optional<Worker> findById(Long id);

}
