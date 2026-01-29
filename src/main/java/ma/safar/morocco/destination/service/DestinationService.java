package ma.safar.morocco.destination.service;
import ma.safar.morocco.destination.entity.Destination;
import ma.safar.morocco.destination.repository.DestinationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DestinationService {
    private final DestinationRepository destinationRepository;
    
    public Destination createDestination(Destination destination) {
        return destinationRepository.save(destination);
    }
    
    public Destination getDestinationById(Long id) {
        return destinationRepository.findById(id).orElse(null);
    }
    
    public List<Destination> getAllDestinations() {
        return destinationRepository.findAll();
    }
    
    public List<Destination> getDestinationsByRegion(String region) {
        return destinationRepository.findByRegion(region);
    }
    
    public Destination updateDestination(Long id, Destination destination) {
        return destinationRepository.findById(id).map(existing -> {
            existing.setName(destination.getName());
            existing.setDescription(destination.getDescription());
            existing.setRegion(destination.getRegion());
            return destinationRepository.save(existing);
        }).orElse(null);
    }
    
    public void deleteDestination(Long id) {
        destinationRepository.deleteById(id);
    }
}