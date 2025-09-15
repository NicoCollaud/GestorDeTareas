package app.todo.taskmanagement.service;

import app.todo.taskmanagement.domain.Person;
import app.todo.taskmanagement.domain.PersonRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class PersonService {
    
    private final PersonRepository personRepository;
    
    @Autowired
    public PersonService(PersonRepository personRepository) {
        this.personRepository = personRepository;
    }
    
    // Método corregido - ahora usa findByNombre
    public List<Person> findByNombre(String nombre) {
        return personRepository.findByNombre(nombre);
    }
    
    // Otros métodos útiles
    public List<Person> findByApellido(String apellido) {
        return personRepository.findByApellido(apellido);
    }
    
    public List<Person> findByDni(String dni) {
        return personRepository.findByDni(dni);
    }
    
    public Optional<Person> findByUsername(String username) {
        return personRepository.findByUsername(username);
    }
    
    public List<Person> findByNombreAndApellido(String nombre, String apellido) {
        return personRepository.findByNombreAndApellido(nombre, apellido);
    }
    
    public List<Person> searchByNombre(String nombre) {
        return personRepository.findByNombreContainingIgnoreCase(nombre);
    }
    
    public List<Person> searchByApellido(String apellido) {
        return personRepository.findByApellidoContainingIgnoreCase(apellido);
    }
    
    public List<Person> findByFullName(String fullName) {
        return personRepository.findByFullNameContaining(fullName);
    }
    
    // CRUD básico
    public List<Person> findAll() {
        return personRepository.findAll();
    }
    
    public Page<Person> list(Pageable pageable) {
        return personRepository.findAll(pageable);
    }
    
    public Optional<Person> findById(Long id) {
        return personRepository.findById(id);
    }
    
    public Person save(Person person) {
        validatePerson(person);
        return personRepository.save(person);
    }
    
    private void validatePerson(Person person) {
        if (person.getDni() == null || person.getDni().trim().isEmpty()) {
            throw new IllegalArgumentException("El DNI es obligatorio");
        }
        if (person.getApellido() == null || person.getApellido().trim().isEmpty()) {
            throw new IllegalArgumentException("El apellido es obligatorio");
        }
        if (person.getNombre() == null || person.getNombre().trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre es obligatorio");
        }
    }
    
    public void deleteById(Long id) {
        personRepository.deleteById(id);
    }
    
    public void delete(Person person) {
        personRepository.delete(person);
    }
    
    public void deletePerson(Long id) {
        if (!personRepository.existsById(id)) {
            throw new IllegalArgumentException("No existe una persona con el ID: " + id);
        }
        personRepository.deleteById(id);
    }
    
    // Métodos de validación
    public boolean existsByDni(String dni) {
        return personRepository.existsByDni(dni);
    }
    
    public boolean existsByUsername(String username) {
        return personRepository.existsByUsername(username);
    }
    
    // Método para crear una nueva persona con validaciones
    public Person createPerson(String dni, String nombre, String apellido, String username) {
        // Validar campos obligatorios
        if (dni == null || dni.trim().isEmpty()) {
            throw new IllegalArgumentException("El DNI es obligatorio");
        }
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre es obligatorio");
        }
        if (apellido == null || apellido.trim().isEmpty()) {
            throw new IllegalArgumentException("El apellido es obligatorio");
        }
        
        // Limpiar espacios en blanco
        dni = dni.trim();
        nombre = nombre.trim();
        apellido = apellido.trim();
        
        // Validar que el DNI no exista
        if (existsByDni(dni)) {
            throw new IllegalArgumentException("Ya existe una persona con el DNI: " + dni);
        }
        
        // Validar que el username no exista (si se proporciona)
        if (username != null && !username.trim().isEmpty()) {
            username = username.trim();
            if (existsByUsername(username)) {
                throw new IllegalArgumentException("Ya existe una persona con el username: " + username);
            }
        }
        
        Person person = new Person();
        person.setDni(dni);
        person.setNombre(nombre);
        person.setApellido(apellido);
        person.setUsername(username);
        
        return save(person);
    }
    
    // Método para actualizar una persona existente
    public Person updatePerson(Long id, String dni, String nombre, String apellido, String username) {
        Person person = findById(id)
            .orElseThrow(() -> new IllegalArgumentException("No se encontró la persona con ID: " + id));
        
        // Validar campos obligatorios
        if (dni == null || dni.trim().isEmpty()) {
            throw new IllegalArgumentException("El DNI es obligatorio");
        }
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre es obligatorio");
        }
        if (apellido == null || apellido.trim().isEmpty()) {
            throw new IllegalArgumentException("El apellido es obligatorio");
        }
        
        // Limpiar espacios en blanco
        dni = dni.trim();
        nombre = nombre.trim();
        apellido = apellido.trim();
        
        // Validar que el DNI no exista en otra persona
        if (!person.getDni().equals(dni) && existsByDni(dni)) {
            throw new IllegalArgumentException("Ya existe otra persona con el DNI: " + dni);
        }
        
        // Validar que el username no exista en otra persona (si se proporciona)
        if (username != null && !username.trim().isEmpty()) {
            username = username.trim();
            if ((person.getUsername() == null || !person.getUsername().equals(username)) && existsByUsername(username)) {
                throw new IllegalArgumentException("Ya existe otra persona con el username: " + username);
            }
        }
        
        person.setDni(dni);
        person.setNombre(nombre);
        person.setApellido(apellido);
        person.setUsername(username);
        
        return save(person);
    }
}