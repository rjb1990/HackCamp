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
    // Fields
    private final DataFeederService feeder;

    // Constructor
    public FeederController(DataFeederService feeder) 
    {
        this.feeder = feeder;
    }

    // Methods
    /**
     * Retrives the status of the feeder.
     * 
     * @return FeederStatus
     */
    @GetMapping("/status")
    public DataFeederService.FeederStatus status() 
    {
        return feeder.status();
    }

    /**
     * Starts the feeder.
     * 
     * @return Feederstatus
     */
    @PostMapping("/start")
    public DataFeederService.FeederStatus start() 
    {
        feeder.start();
        return feeder.status();
    }

    /**
     * Stops the feeder.
     * 
     * @return FeederStatus
     */
    @PostMapping("/stop")
    public DataFeederService.FeederStatus stop() 
    {
        feeder.stop();
        return feeder.status();
    }

    /**
     * Generates just one message.
     * 
     * @return ProcessingResult
     */
    @PostMapping("/generate")
    public ProcessingResult generate() 
    {
        return feeder.generateOne();
    }

    /**
     * Generates a batch of messages based off the given request.
     * Size of batch has to be between 1 and 50.
     * 
     * @param request
     * @return List
     */
    @PostMapping("/batch")
    public List<ProcessingResult> batch(@RequestBody BatchRequest request) 
    {
        return feeder.generateBatch(request.count());
    }

    /**
     * Creates a message that has an error and
     * injects it into the system to test whether
     * it can be caught.
     * 
     * @param request
     * @return ProcessingResult
     */
    @PostMapping("/inject-error")
    public ProcessingResult injectError(@RequestBody(required = false) ErrorRequest request) 
    {
        return feeder.injectError(request == null ? null : request.kind());
    }

    /**
     * Allows configuring the feeder to change the
     * rate that it feeds data and the rate of errors
     * to be made as well.
     * 
     * @param request
     * @return FeederConfig
     */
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