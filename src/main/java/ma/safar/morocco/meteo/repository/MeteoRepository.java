package ma.safar.morocco.meteo.repository;
import ma.safar.morocco.meteo.entity.Meteo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MeteoRepository extends JpaRepository<Meteo, Long> {}