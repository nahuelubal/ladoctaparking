@Repository
public interface EspacioRepository extends JpaRepository<Espacio, Long> {
    List<Espacio> findByEstado(Espacio.EstadoEspacio estado);
}
