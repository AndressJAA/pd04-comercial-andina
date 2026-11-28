package pe.edu.upsjb.comercialandina.repository;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.upsjb.comercialandina.entity.Inventario;

public interface InventarioRepository extends JpaRepository<Inventario, Long> {
  Optional<Inventario> findByProductoId(Long productoId);

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("select i from Inventario i where i.producto.id = :productoId")
  Optional<Inventario> bloquearPorProducto(
      @org.springframework.data.repository.query.Param("productoId") Long productoId);
}
