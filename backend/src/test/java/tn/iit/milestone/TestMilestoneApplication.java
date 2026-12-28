package tn.iit.milestone;

import org.springframework.boot.SpringApplication;

public class TestMilestoneApplication {

	public static void main(String[] args) {
		SpringApplication.from(MilestoneApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
