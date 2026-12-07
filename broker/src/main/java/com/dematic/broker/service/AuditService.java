package com.dematic.broker.service;

import com.dematic.broker.model.AuditRecord;
import com.dematic.broker.repository.AuditRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class AuditService {
    private final AuditRepository repository;