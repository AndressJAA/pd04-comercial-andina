package pe.edu.upsjb.comercialandina.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.upsjb.comercialandina.entity.Producto;

public interface ProductoRepository extends JpaRepository<Producto, Long> {}
