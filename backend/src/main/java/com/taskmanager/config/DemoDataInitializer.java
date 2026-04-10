package com.taskmanager.config;

import com.taskmanager.dto.CreateProjectRequest;
import com.taskmanager.dto.CreateTaskRequest;
import com.taskmanager.dto.CreateUserRequest;
import com.taskmanager.dto.ProjectSummaryDto;
import com.taskmanager.service.ProjectService;
import com.taskmanager.service.TaskService;
import com.taskmanager.service.UserService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDate;

@Configuration
public class DemoDataInitializer {

    @Bean
    CommandLineRunner seedDemoData(UserService userService, ProjectService projectService, TaskService taskService) {
        return args -> {
            if (!userService.list().isEmpty()) {
                return;
            }

            var alice = userService.create(new CreateUserRequest("Alice Martin", "alice@taskmanager.dev"));
            var bob = userService.create(new CreateUserRequest("Bob Bernard", "bob@taskmanager.dev"));
            userService.create(new CreateUserRequest("Claire Robert", "claire@taskmanager.dev"));

            ProjectSummaryDto project = projectService.createProject(
                new CreateProjectRequest(
                    "Task Manager Demo",
                    "Board de demonstration pour tester drag & drop et collaboration.",
                    alice.id()
                )
            );

            var board = projectService.getBoard(project.id());
            if (board.columns().size() >= 2) {
                Long backlogId = board.columns().get(0).id();
                Long inProgressId = board.columns().get(1).id();

                taskService.createTask(
                    backlogId,
                    new CreateTaskRequest(
                        "Definir le scope MVP",
                        "Lister les fonctionnalites indispensables avant sprint 1.",
                        alice.id(),
                        LocalDate.now().plusDays(2)
                    )
                );

                taskService.createTask(
                    backlogId,
                    new CreateTaskRequest(
                        "Mettre en place la base MySQL",
                        "Creer schema initial et conventions de nommage.",
                        bob.id(),
                        LocalDate.now().plusDays(4)
                    )
                );

                taskService.createTask(
                    inProgressId,
                    new CreateTaskRequest(
                        "Construire le board Angular",
                        "Integrer CDK drag and drop + appels API.",
                        bob.id(),
                        LocalDate.now().plusDays(5)
                    )
                );
            }
        };
    }
}
