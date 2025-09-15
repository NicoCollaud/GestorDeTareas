package app.todo.taskmanagement.ui.view;

import app.todo.base.ui.component.ViewToolbar;
import app.todo.taskmanagement.domain.Task;
import app.todo.taskmanagement.domain.Person;
import app.todo.taskmanagement.service.TaskService;
import app.todo.taskmanagement.service.PersonService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Main;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.theme.lumo.LumoUtility;
import jakarta.annotation.security.PermitAll;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Clock;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.Optional;

import static com.vaadin.flow.spring.data.VaadinSpringDataHelpers.toSpringPageRequest;

@Route("task-list")
@PageTitle("Task List")
@Menu(order = 0, icon = "vaadin:clipboard-check", title = "Task List")
@PermitAll
public class TaskListView extends Main {

    private final TaskService taskService;
    private final PersonService personService;

    final TextField description;
    final DatePicker dueDate;
    final ComboBox<Person> personComboBox;
    final Button createBtn;
    final Grid<Task> taskGrid;
    private static final Logger log = LoggerFactory.getLogger(TaskListView.class);

    public TaskListView(TaskService taskService, PersonService personService, Clock clock) {
        this.taskService = taskService;
        this.personService = personService;

        description = new TextField();
        description.setPlaceholder("What do you want to do?");
        description.setAriaLabel("Task description");
        description.setMaxLength(Task.DESCRIPTION_MAX_LENGTH);
        description.setMinWidth("20em");

        dueDate = new DatePicker();
        dueDate.setPlaceholder("Due date");
        dueDate.setAriaLabel("Due date");

        personComboBox = new ComboBox<>("Asignar a");
        personComboBox.setItemLabelGenerator(person -> person.getNombre());
        personComboBox.setItems(personService.findAll());

        createBtn = new Button("Create", event -> createTask());
        createBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        var dateTimeFormatter = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM)
                .withZone(clock.getZone())
                .withLocale(getLocale());
        var dateFormatter = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(getLocale());

        taskGrid = new Grid<>();
        taskGrid.setItems(query -> taskService.list(toSpringPageRequest(query)).stream());

        taskGrid.addComponentColumn(task -> {
            Checkbox checkbox = new Checkbox(task.isDone());
            checkbox.addValueChangeListener(event -> {
                try {
                    task.setDone(event.getValue());
                    taskService.updateTask(task);
                } catch (Exception e) {
                    log.error("Error updating task", e);
                    checkbox.setValue(!event.getValue());
                    Notification.show("Error al actualizar la tarea", 3000, Notification.Position.MIDDLE)
                            .addThemeVariants(NotificationVariant.LUMO_ERROR);
                }
            });
            return checkbox;
        }).setHeader("Done");

        taskGrid.addColumn(Task::getDescription).setHeader("Description");

        taskGrid.addColumn(task -> Optional.ofNullable(task.getDueDate()).map(dateFormatter::format).orElse("Never"))
                .setHeader("Due Date");

        taskGrid.addColumn(task -> dateTimeFormatter.format(task.getCreationDate()))
                .setHeader("Creation Date");

        taskGrid.addColumn(task -> {
            Person person = task.getAssignedPerson();
            return person != null ? person.getNombre() : "Sin asignar";
        }).setHeader("Asignado a");

        taskGrid.addComponentColumn(task -> {
            Button deleteButton = new Button(new Icon(VaadinIcon.TRASH), event -> {
                Dialog dialog = new Dialog();
                dialog.setHeaderTitle(String.format("Borrar tarea: \"%s\"?", task.getDescription()));
                dialog.add("¿Estás seguro de querer borrar esta tarea?");

                Button deleteDlgButton = new Button("Borrar", (e) -> {
                    try {
                        taskService.deleteTask(task.getId());
                        taskGrid.getDataProvider().refreshAll();
                        dialog.close();
                        Notification.show("Tarea eliminada", 2000, Notification.Position.BOTTOM_END)
                                .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                    } catch (Exception ex) {
                        log.error("Error deleting task", ex);
                        Notification.show("Error al eliminar la tarea", 3000, Notification.Position.MIDDLE)
                                .addThemeVariants(NotificationVariant.LUMO_ERROR);
                        dialog.close();
                    }
                });
                deleteDlgButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_ERROR);
                dialog.getFooter().add(deleteDlgButton);

                Button cancelButton = new Button("Cancelar", (e) -> dialog.close());
                cancelButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
                dialog.getFooter().add(cancelButton);

                dialog.open();
            });
            deleteButton.addThemeVariants(ButtonVariant.LUMO_ICON);
            deleteButton.setAriaLabel("Delete");
            deleteButton.setTooltipText("Eliminar tarea");
            return deleteButton;
        }).setHeader("Delete");

        taskGrid.setSizeFull();

        setSizeFull();
        addClassNames(LumoUtility.BoxSizing.BORDER, LumoUtility.Display.FLEX, LumoUtility.FlexDirection.COLUMN,
                LumoUtility.Padding.MEDIUM, LumoUtility.Gap.SMALL);

        add(new ViewToolbar("Task List", ViewToolbar.group(description, dueDate, personComboBox, createBtn)));
        add(taskGrid);
    }

    private void createTask() {
        String descriptionValue = description.getValue();
        if (descriptionValue == null || descriptionValue.trim().isEmpty()) {
            Notification.show("La descripción de la tarea no puede estar vacía", 3000, Notification.Position.MIDDLE)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
            return;
        }

        Person selectedPerson = personComboBox.getValue();
        if (selectedPerson == null) {
            Notification.show("Debe seleccionar una persona para asignar la tarea", 3000, Notification.Position.MIDDLE)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
            return;
        }

        try {
            taskService.createTask(descriptionValue.trim(), dueDate.getValue(), selectedPerson);
            taskGrid.getDataProvider().refreshAll();
            description.clear();
            dueDate.clear();
            personComboBox.clear();
            Notification.show("Tarea agregada exitosamente", 3000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
        } catch (Exception e) {
            log.error("Error creating task", e);
            Notification.show("Error al crear la tarea. Intenta nuevamente.", 3000, Notification.Position.MIDDLE)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }
}
