package app.todo.taskmanagement.domain;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface PersonRepository extends JpaRepository<Person, Long> {
    
    // Método corregido - usa 'nombre' en lugar de 'name'
    List<Person> findByNombre(String nombre);
    
    // Otros métodos útiles basados en los campos de tu entidad
    List<Person> findByApellido(String apellido);
    
    List<Person> findByDni(String dni);
    
    Optional<Person> findByUsername(String username);
    
    // Búsquedas combinadas
    List<Person> findByNombreAndApellido(String nombre, String apellido);
    
    List<Person> findByNombreContainingIgnoreCase(String nombre);
    
    List<Person> findByApellidoContainingIgnoreCase(String apellido);
    
    // Si quieres mantener un método findByName usando consulta personalizada
    @Query("SELECT p FROM Person p WHERE p.nombre = :name")
    List<Person> findByName(@Param("name") String name);
    
    // Método para buscar por nombre completo (nombre + apellido)
    @Query("SELECT p FROM Person p WHERE CONCAT(p.nombre, ' ', p.apellido) LIKE %:fullName%")
    List<Person> findByFullNameContaining(@Param("fullName") String fullName);
    
    // Verificar si existe una persona con cierto DNI
    boolean existsByDni(String dni);
    
    // Verificar si existe un username
    boolean existsByUsername(String username);
}