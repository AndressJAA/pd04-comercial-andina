package pe.edu.upsjb.comercialandina.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.upsjb.comercialandina.entity.MovimientoKardex;

public interface MovimientoKardexRepository extends JpaRepository<MovimientoKardex, Long> {
  java.util.List<MovimientoKardex> findByProductoIdOrderByFechaAscIdAsc(Long productoId);
}
