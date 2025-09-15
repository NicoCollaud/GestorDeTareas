package app.todo.taskmanagement.ui.view;

import static com.vaadin.flow.spring.data.VaadinSpringDataHelpers.toSpringPageRequest;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Main;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.BeanValidationBinder;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.binder.ValidationException;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import app.todo.taskmanagement.domain.Person;
import app.todo.taskmanagement.service.PersonService;
import jakarta.annotation.security.PermitAll;

@Route("person-list")
@PageTitle("Person List")
@Menu(order = 0, icon = "vaadin:clipboard-check", title = "Person List")
@PermitAll
public class PersonListView extends Main {
    
    private final Binder<Person> binder = new BeanValidationBinder<>(Person.class);
    private final TextField apellido = new TextField("Apellido");
    private final TextField nombre = new TextField("Nombre");
    private final TextField dni = new TextField("DNI");
    private final Button edit = new Button("Nuevo");
    private final Button save = new Button("Guardar");
    private final Button cancel = new Button("Cancelar");
    private Grid<Person> personGrid; // Removido final
    private final PersonService personService;

    
    
    private Person currentPerson;
    
    public PersonListView(PersonService personService) {
        this.personService = personService;
        addClassName("person-form");
        
        configureBinder();
        configureComponents();
        configureLayout();
        configureGrid();
        configureEvents();
        
        clearForm();
    }
    
    private void configureBinder() {
        binder.bindInstanceFields(this);
    }
    
    private void configureComponents() {
        edit.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        cancel.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        
        setFieldsEnabled(false);
    }
    
    private void configureLayout() {
        H1 title = new H1("Administración de Personas");
        add(title);
        
        VerticalLayout content = new VerticalLayout();
        
        HorizontalLayout formLayout = new HorizontalLayout();
        formLayout.add(apellido, nombre, dni);
        
        HorizontalLayout buttonLayout = new HorizontalLayout();
        buttonLayout.add(edit, save, cancel);
        
        content.add(formLayout, buttonLayout);
        add(content);
    }
    
    private void configureGrid() {
        personGrid = new Grid<>(Person.class, false);
        personGrid.setItems(query -> personService.list(toSpringPageRequest(query)).stream());
        
        personGrid.addColumn(Person::getId).setHeader("ID").setWidth("80px");
        personGrid.addColumn(Person::getApellido).setHeader("Apellido");
        personGrid.addColumn(Person::getNombre).setHeader("Nombre");
        personGrid.addColumn(Person::getDni).setHeader("DNI");
        
        personGrid.addComponentColumn(person -> {
            HorizontalLayout actions = new HorizontalLayout();
            
            Button editButton = new Button("Editar");
            editButton.addThemeVariants(ButtonVariant.LUMO_SMALL);
            editButton.addClickListener(event -> editPerson(person));
            
            Button deleteButton = new Button("Eliminar");
            deleteButton.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_ERROR);
            deleteButton.addClickListener(event -> confirmDelete(person));
            
            actions.add(editButton, deleteButton);
            return actions;
        }).setHeader("Acciones").setAutoWidth(true);
        
        // Selección de fila
        personGrid.asSingleSelect().addValueChangeListener(event -> {
            if (event.getValue() != null) {
                editPerson(event.getValue());
            }
        });
        
        add(personGrid);
    }
    
    private void configureEvents() {
        edit.addClickListener(event -> newPerson());
        save.addClickListener(event -> savePerson());
        cancel.addClickListener(event -> clearForm());
    }
    
    private void newPerson() {
        currentPerson = new Person();
        binder.setBean(currentPerson);
        setFieldsEnabled(true);
        apellido.focus();
    }
    
    private void editPerson(Person person) {
        currentPerson = person;
        binder.setBean(currentPerson);
        setFieldsEnabled(true);
        apellido.focus();
    }
    
    private void savePerson() {
        if (currentPerson == null) {
            Notification.show("No hay persona seleccionada para guardar", 3000, Notification.Position.MIDDLE);
            return;
        }
        
        try {
            binder.writeBean(currentPerson);
            
            // Usar save en lugar de update
            if (currentPerson.getId() == null) {
                personService.save(currentPerson);
            } else {
                personService.save(currentPerson);
            }
            
            refreshGrid();
            clearForm();
            
            Notification.show("Persona guardada exitosamente", 3000, Notification.Position.BOTTOM_START);
            
        } catch (ValidationException e) {
            Notification.show("Por favor, corrija los errores en el formulario", 3000, Notification.Position.MIDDLE);
        } catch (Exception e) {
            Notification.show("Error al guardar la persona: " + e.getMessage(), 5000, Notification.Position.MIDDLE);
        }
    }
    
    private void confirmDelete(Person person) {
        ConfirmDialog dialog = new ConfirmDialog();
        dialog.setHeader("Confirmar eliminación");
        dialog.setText("¿Está seguro que desea eliminar a " + person.getNombre() + " " + person.getApellido() + "?");
        dialog.setCancelable(true);
        dialog.setRejectable(true);
        dialog.setRejectText("Cancelar");
        dialog.setConfirmText("Eliminar");
        dialog.setConfirmButtonTheme("error primary");
        
        dialog.addConfirmListener(event -> deletePerson(person));
        dialog.open();
    }
    
    private void deletePerson(Person person) {
        try {
            personService.deletePerson(person.getId());
            refreshGrid();
            clearForm();
            
            Notification.show("Persona eliminada exitosamente", 3000, Notification.Position.BOTTOM_START);
            
        } catch (Exception e) {
            Notification.show("Error al eliminar la persona: " + e.getMessage(), 5000, Notification.Position.MIDDLE);
        }
    }
    
    private void clearForm() {
        currentPerson = null;
        binder.setBean(null);
        setFieldsEnabled(false);
        personGrid.asSingleSelect().clear();
    }
    
    private void setFieldsEnabled(boolean enabled) {
        apellido.setReadOnly(!enabled);
        nombre.setReadOnly(!enabled);
        dni.setReadOnly(!enabled);
        save.setEnabled(enabled);
        cancel.setEnabled(enabled);
    }
    
    private void refreshGrid() {
        personGrid.getDataProvider().refreshAll();
    }
}

