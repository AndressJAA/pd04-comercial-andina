package pe.edu.upsjb.comercialandina.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.upsjb.comercialandina.entity.Cliente;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {}
