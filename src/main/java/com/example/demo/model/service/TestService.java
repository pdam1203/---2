package com.example.demo.model.service;

import com.example.demo.model.domain.TestDB;
import com.example.demo.model.repository.TestRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class TestService {
    private final TestRepository repository;

    public TestService(TestRepository repository) {
        this.repository = repository;
    }

    public Optional<TestDB> findByName(String name) {
        return repository.findByNameOrderByIdAsc(name).stream().findFirst();
    }

    public List<TestDB> findAll() {
        return repository.findAll(Sort.by("id"));
    }
}
