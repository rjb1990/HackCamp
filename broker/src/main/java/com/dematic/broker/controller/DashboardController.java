package com.dematic.broker.controller;
// Controller for handling the dashboard view and attaching Grafana URL to the model.
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
// Handles requests to the root URL and prepares the dashboard view.
@Controller 
public class DashboardController {

    // Fields
    private final String grafanaUrl;

    // Constructor
    public DashboardController(@Value("${broker.grafana.url}") String grafanaUrl) 
    {
        // Removes blank space from URL
        this.grafanaUrl = grafanaUrl.replaceAll("/+$", "");
    }

    // Methods
    /**
     * Attaches grafana to the dashboard
     * 
     * @param model
     * @return index
     */
    @GetMapping("/")
    public String dashboard(Model model) 
    {
        model.addAttribute("grafanaUrl", grafanaUrl);
        return "index";
    }
}