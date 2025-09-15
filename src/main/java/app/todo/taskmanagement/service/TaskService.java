package app.todo.taskmanagement.service;

import app.todo.taskmanagement.domain.Task;
import app.todo.taskmanagement.domain.Person;
import app.todo.taskmanagement.domain.TaskRepository;
import app.todo.taskmanagement.domain.PersonRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;

@Service
public class TaskService {
    
    private final TaskRepository taskRepository;
    private final PersonRepository personRepository;
    
    public TaskService(TaskRepository taskRepository, PersonRepository personRepository) {
        this.taskRepository = taskRepository;
        this.personRepository = personRepository;
    }
    
    public Page<Task> list(Pageable pageable) {
        return taskRepository.findAll(pageable);
    }
    
    public void createTask(String description, LocalDate dueDate, Person assignedPerson) {
    Task task = new Task();
    task.setDescription(description);
    task.setDueDate(dueDate);
    task.setAssignedPerson(assignedPerson);
    task.setCreationDate(Instant.now());
    taskRepository.save(task);
}

    
    public Task updateTask(Task task) {
        return taskRepository.save(task);
    }
    
    public void deleteTask(Long taskId) {
        taskRepository.deleteById(taskId);
    }
}