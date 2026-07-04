package com.atm.repository;

import com.atm.entity.AtmMachine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AtmMachineRepository extends JpaRepository<AtmMachine, Long> {
    Optional<AtmMachine> findByMachineCode(String machineCode);
    boolean existsByMachineCode(String machineCode);
}