package com.dematic.broker;
// Main application class for the Broker application
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
// This class initializes the application and ensures the data directory exists before starting the Spring Boot application.
@SpringBootApplication // Marks this class as a Spring Boot application
public class BrokerApplication // Main class for the Broker application
{

	public static void main(String[] args) // Entry point for the application
	{
		try	
		{
			Files.createDirectories(Path.of(first: "data")); 
			// Ensure the "data" directory exists before starting the application
		} 
		catch (IOException e)  
		// Handle any IO exceptions that occur while creating the data directory
		{
			throw new IllegalStateException("Failed to create data directory", e); 
			// Rethrow as an unchecked exception to stop application startup
		}
		SpringApplication.run(BrokerApplication.class, args); // Start the Spring Boot application
	}

} // End of BrokerApplication class
