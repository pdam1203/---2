package com.example.demo.model.repository;

import com.example.demo.model.domain.TestDB;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TestRepository extends JpaRepository<TestDB, Long> {
    List<TestDB> findByNameOrderByIdAsc(String name);
}
