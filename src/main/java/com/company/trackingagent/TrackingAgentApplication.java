package com.company.trackingagent;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import org.springframework.scheduling.annotation.EnableScheduling;
import com.company.trackingagent.service.TrackerService;
import org.springframework.boot.CommandLineRunner;

@EnableScheduling
@SpringBootApplication
public class TrackingAgentApplication implements CommandLineRunner {

	private final TrackerService trackerService;

	public TrackingAgentApplication(TrackerService trackerService){
		this.trackerService = trackerService;
	}

	public static void main(String[] args) {
		SpringApplication.run(TrackingAgentApplication.class, args);
	}

	@Override
	public void run(String... args){
		trackerService.start();
	}

}
