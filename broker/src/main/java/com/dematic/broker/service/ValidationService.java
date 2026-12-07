package com.dematic.broker.service;

import com.dematic.broker.model.InboundMessage;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ValidationService {
    private static final List<String> TYPES = List.of(
            "INVENTORY_UPDATE", "SUPPLIER_UPDATE", "PURCHASE_ORDER", "STOCK_MOVEMENT");