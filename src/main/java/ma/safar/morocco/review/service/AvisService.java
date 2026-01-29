package ma.safar.morocco.review.service;
import ma.safar.morocco.review.entity.Avis;
import ma.safar.morocco.review.repository.AvisRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AvisService {
    private final AvisRepository avisRepository;
    
    public Avis createAvis(Avis avis) {
        return avisRepository.save(avis);
    }
    
    public Avis getAvisById(Long id) {
        return avisRepository.findById(id).orElse(null);
    }
    
    public List<Avis> getAllAvis() {
        return avisRepository.findAll();
    }
    
    public List<Avis> getAvisByDestinationId(Long destinationId) {
        return avisRepository.findByDestinationId(destinationId);
    }
    
    public Avis updateAvis(Long id, Avis avis) {
        return avisRepository.findById(id).map(existing -> {
            existing.setNote(avis.getNote());
            existing.setCommentaire(avis.getCommentaire());
            existing.setUpdatedAt(System.currentTimeMillis());
            return avisRepository.save(existing);
        }).orElse(null);
    }
    
    public void deleteAvis(Long id) {
        avisRepository.deleteById(id);
    }
}