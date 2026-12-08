package com.dematic.broker.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dematic.broker.model.FeederConfig;
import com.dematic.broker.model.ProcessingResult;
import com.dematic.broker.service.DataFeederService;

@RestController
@RequestMapping("/api/feeder")
public class FeederController 
{
    private final DataFeederService feeder;

    public FeederController(DataFeederService feeder) 
    {
        this.feeder = feeder;
    }

    @GetMapping("/status")
    public DataFeederService.FeederStatus status() 
    {
        return feeder.status();
    }

    @PostMapping("/start")
    public DataFeederService.FeederStatus start() 
    {
        feeder.start();
        return feeder.status();
    }

    @PostMapping("/stop")
    public DataFeederService.FeederStatus stop() 
    {
        feeder.stop();
        return feeder.status();
    }

    @PostMapping("/generate")
    public ProcessingResult generate() 
    {
        return feeder.generateOne();
    }

    @PostMapping("/batch")
    public List<ProcessingResult> batch(@RequestBody BatchRequest request) 
    {
        return feeder.generateBatch(request.count());
    }

    @PostMapping("/inject-error")
    public ProcessingResult injectError(@RequestBody(required = false) ErrorRequest request) 
    {
        return feeder.injectError(request == null ? null : request.kind());
    }

    @PutMapping("/config")
    public FeederConfig config(@RequestBody ConfigRequest request) 
    {
        return feeder.configure(request.intervalSeconds(), request.errorPercent());
    }

    public record BatchRequest(int count) 
    {

    }
    public record ErrorRequest(String kind) 
    {

    }
    public record ConfigRequest(int intervalSeconds, int errorPercent) 
    {

    }
}