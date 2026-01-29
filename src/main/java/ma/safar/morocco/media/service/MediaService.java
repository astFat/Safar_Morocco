package ma.safar.morocco.media.service;

import lombok.RequiredArgsConstructor;
import ma.safar.morocco.media.entity.Media;
import ma.safar.morocco.media.repository.MediaRepository;
import ma.safar.morocco.destination.entity.Destination;
import ma.safar.morocco.destination.repository.DestinationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MediaService {
    
    private final MediaRepository mediaRepository;
    private final DestinationRepository destinationRepository;
    private static final String UPLOAD_DIR = "uploads/media";
    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024; 
    
    
    public List<Media> findByDestinationId(Long destinationId) {
        return mediaRepository.findByDestinationId(destinationId);
    }
    
    
    public Optional<Media> findById(Long id) {
        return mediaRepository.findById(id);
    }
    
    
    public List<Media> findAll() {
        return mediaRepository.findAll();
    }
    
    
    @Transactional
    public Media create(Long destinationId, Media media) {
        Destination destination = destinationRepository.findById(destinationId)
                .orElseThrow(() -> new RuntimeException("Destination non trouvée"));
        
        media.setDestination(destination);
        return mediaRepository.save(media);
    }
    
    
    @Transactional
    public Media uploadMedia(Long destinationId, MultipartFile file, String description) throws IOException {
        
        Destination destination = destinationRepository.findById(destinationId)
                .orElseThrow(() -> new RuntimeException("Destination non trouvée"));
        
        
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new RuntimeException("Fichier trop volumineux. Taille maximale: 10 MB");
        }
        
        
        Path uploadPath = Paths.get(UPLOAD_DIR);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }
        
        
        String filename = UUID.randomUUID() + "_" + file.getOriginalFilename();
        Path filePath = uploadPath.resolve(filename);
        
        
        Files.copy(file.getInputStream(), filePath);
        
        
        String type = determineMediaType(file.getContentType());
        Media media = Media.builder()
                .url("/uploads/media/" + filename)
                .type(type)
                .description(description)
                .destination(destination)
                .build();
        
        return mediaRepository.save(media);
    }
    
    
    @Transactional
    public Media update(Long id, Media updated) {
        Media existing = mediaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Média non trouvé"));
        
        existing.setDescription(updated.getDescription());
        if (updated.getType() != null) {
            existing.setType(updated.getType());
        }
        
        return mediaRepository.save(existing);
    }
    
    
    @Transactional
    public void delete(Long id) {
        Media media = mediaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Média non trouvé"));
        
        
        try {
            Path filePath = Paths.get(media.getUrl().replace("/uploads/media/", UPLOAD_DIR + "/"));
            Files.deleteIfExists(filePath);
        } catch (IOException e) {
            
            System.err.println("Erreur lors de la suppression du fichier: " + e.getMessage());
        }
        
        mediaRepository.deleteById(id);
    }
    
    
    private String determineMediaType(String contentType) {
        if (contentType == null) return "OTHER";
        
        if (contentType.startsWith("image/")) return "IMAGE";
        if (contentType.startsWith("video/")) return "VIDEO";
        if (contentType.startsWith("audio/")) return "AUDIO";
        
        return "OTHER";
    }
    
    
    public List<Media> findByType(String type) {
        return mediaRepository.findAll().stream()
                .filter(m -> m.getType().equals(type))
                .toList();
    }
    
    
    public long countByDestinationId(Long destinationId) {
        return mediaRepository.findByDestinationId(destinationId).size();
    }
}
