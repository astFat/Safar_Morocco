# Safar Morocco Spring Boot Backend - Comprehensive Reconstruction Plan

**Framework:** Spring Boot 4.0.1 | **Java:** 17 | **Database:** MySQL with JPA/Hibernate | **Port:** 9004

---

## 1. ENTITY CLASSES & RELATIONSHIPS

### 1.1 Core User Management Entities

#### `Utilisateur` (ma.safar.morocco.user.entity)
**Table:** `utilisateurs`
**Key Fields:**
- `id` (Long, PK, auto-increment)
- `email` (String, unique, not null)
- `prenom` (String)
- `nom` (String)
- `motDePasse` (String, not null)
- `role` (String, accepts "ADMIN" or "USER", default "USER")
- `telephone` (String)
- `adresse` (String)
- `ville` (String)
- `pays` (String)
- `codePostal` (String)
- `dateInscription` (LocalDateTime)
- `dateModification` (LocalDateTime)
- `estActif` (Boolean, default true)
- `googleId` (String, unique, nullable) - for OAuth2
- `photoProfil` (String) - URL/path to profile image

**Relationships:**
- OneToMany → Itineraire (user can have many itineraries)
- OneToMany → Avis (user can write many reviews)
- OneToMany → Evenement (user can create/organize events)
- OneToOne → TwoFactorAuth (TOTP secret storage)
- OneToMany → AuditLog (user actions logged)

**Indexes:** email, googleId, estActif

---

#### `TwoFactorAuth` (ma.safar.morocco.user.entity)
**Table:** `two_factor_auth`
**Key Fields:**
- `id` (Long, PK)
- `utilisateur_id` (Long, FK, unique, not null)
- `totpSecret` (String) - Base32 encoded TOTP secret
- `estActive` (Boolean, default false)
- `dateActivation` (LocalDateTime)
- `dateCreation` (LocalDateTime)

**Relationships:**
- ManyToOne → Utilisateur

**Security Note:** Store encrypted secret, provide backup codes in TwoFactorAuthService

---

#### `AuditLog` (ma.safar.morocco.security.entity)
**Table:** `audit_logs`
**Key Fields:**
- `id` (Long, PK, auto-increment)
- `utilisateur_id` (Long, FK, nullable)
- `action` (String) - e.g., "LOGIN", "CREATE_ITINERARY", "DELETE_REVIEW"
- `ressource` (String) - entity type affected
- `ressourceId` (Long)
- `anciennesValeurs` (String, JSON) - old values
- `nouvellesValeurs` (String, JSON) - new values
- `adresseIp` (String)
- `userAgent` (String)
- `dateAction` (LocalDateTime)
- `statut` (String) - "SUCCESS", "FAILURE"

**Relationships:**
- ManyToOne → Utilisateur

**Indexes:** dateAction, utilisateur_id

---

### 1.2 Destination Entities

#### `Destination` (ma.safar.morocco.destination.entity)
**Table:** `destinations`
**Key Fields:**
- `id` (Long, PK, auto-increment)
- `nom` (String, not null)
- `description` (String, long text)
- `ville` (String)
- `region` (String)
- `latitude` (Double)
- `longitude` (Double)
- `typeDestination` (String) - "CULTUREL", "NATUREL", "URBAIN", "PLAGE", "MONTAGNE"
- `meilleureEpoque` (String) - best season to visit
- `budgetEstime` (Double) - estimated budget per person
- `dureeRecommandee` (Integer) - days
- `niveauDifficulte` (String) - "FACILE", "MOYEN", "DIFFICILE"
- `attractions` (String, long text) - comma-separated or JSON
- `restaurantsLocaux` (String, long text)
- `hebergements` (String, long text)
- `fraisEntree` (Double)
- `horaires` (String)
- `dateCreation` (LocalDateTime)
- `dateModification` (LocalDateTime)
- `imageUrl` (String)
- `estActive` (Boolean, default true)

**Relationships:**
- OneToMany → Media (destination can have multiple photos/videos)
- OneToMany → Avis (destination can have many reviews)
- OneToMany → ItineraireDestination (destination can be in many itineraries)
- OneToMany → EvenementCulturel (cultural events at destination)

**Indexes:** nom, ville, region, estActive

---

### 1.3 Review/Avis Entities

#### `Avis` (ma.safar.morocco.review.entity)
**Table:** `avis`
**Key Fields:**
- `id` (Long, PK, auto-increment)
- `utilisateur_id` (Long, FK, not null)
- `destination_id` (Long, FK, not null)
- `titre` (String)
- `contenu` (String, long text)
- `notation` (Integer) - 1-5 stars
- `dateVisit` (LocalDate)
- `dateCreation` (LocalDateTime)
- `dateModification` (LocalDateTime)
- `nombreUtiles` (Integer, default 0) - upvote count
- `estVisiblePubliquement` (Boolean, default true)

**Relationships:**
- ManyToOne → Utilisateur
- ManyToOne → Destination

**Constraints:** Check constraint on notation: 1-5
**Indexes:** destination_id, utilisateur_id, dateCreation

---

### 1.4 Event/Événement Entities

#### `EvenementCulturel` (ma.safar.morocco.event.entity)
**Table:** `evenements_culturels`
**Key Fields:**
- `id` (Long, PK, auto-increment)
- `nom` (String, not null)
- `description` (String, long text)
- `destination_id` (Long, FK, not null)
- `organisateur_id` (Long, FK, not null)
- `typEvenement` (String) - "FESTIVAL", "MARCHE", "CÉRÉMONIE", "CONCERT", "EXPOSITION"
- `dateDebut` (LocalDateTime, not null)
- `dateFin` (LocalDateTime, not null)
- `lieu` (String)
- `latitude` (Double)
- `longitude` (Double)
- `capaciteMax` (Integer)
- `nombreParticipants` (Integer, default 0)
- `prixEntree` (Double)
- `description_culturelle` (String, long text)
- `langues` (String) - comma-separated
- `photographieAutorisee` (Boolean, default false)
- `dateCreation` (LocalDateTime)
- `dateModification` (LocalDateTime)
- `imageUrl` (String)
- `estActif` (Boolean, default true)

**Relationships:**
- ManyToOne → Destination
- ManyToOne → Utilisateur (organizer)
- OneToMany → Media (event photos/videos)
- ManyToMany → Utilisateur (via Participation, for attendees)

**Indexes:** dateDebut, destination_id, estActif

---

#### `EvenementParticipation` (ma.safar.morocco.event.entity)
**Table:** `evenement_participations`
**Key Fields:**
- `id` (Long, PK, auto-increment)
- `evenement_id` (Long, FK, not null)
- `utilisateur_id` (Long, FK, not null)
- `dateInscription` (LocalDateTime)
- `statut` (String) - "INSCRIT", "CONFIRME", "ANNULE"

**Relationships:**
- ManyToOne → EvenementCulturel
- ManyToOne → Utilisateur

**Constraints:** Unique(evenement_id, utilisateur_id)

---

### 1.5 Media Entities

#### `Media` (ma.safar.morocco.media.entity)
**Table:** `medias`
**Key Fields:**
- `id` (Long, PK, auto-increment)
- `nom` (String)
- `description` (String)
- `typeMedia` (String) - "IMAGE", "VIDEO", "AUDIO"
- `urlMedia` (String, not null)
- `tailleKo` (Long)
- `typeContenu` (String) - MIME type (image/jpeg, video/mp4, etc.)
- `destination_id` (Long, FK, nullable)
- `evenement_id` (Long, FK, nullable)
- `itineraire_id` (Long, FK, nullable)
- `utilisateur_id` (Long, FK, nullable)
- `dateUpload` (LocalDateTime)
- `dateModification` (LocalDateTime)
- `ordre` (Integer) - display order for galleries
- `estPublic` (Boolean, default true)

**Relationships:**
- ManyToOne → Destination (optional)
- ManyToOne → EvenementCulturel (optional)
- ManyToOne → Itineraire (optional)
- ManyToOne → Utilisateur (uploader)

**Indexes:** destination_id, evenement_id, itineraire_id, dateUpload

---

### 1.6 Itinerary Entities

#### `Itineraire` (ma.safar.morocco.itinerary.entity)
**Table:** `itineraires`
**Key Fields:**
- `id` (Long, PK, auto-increment)
- `utilisateur_id` (Long, FK, not null)
- `titre` (String, not null)
- `description` (String, long text)
- `dateDebut` (LocalDate, not null)
- `dateFin` (LocalDate, not null)
- `nombreJours` (Integer) - calculated from dateDebut - dateFin
- `budgetTotal` (Double)
- `budgetParPersonne` (Double)
- `nombreVoyageurs` (Integer)
- `typVoyage` (String) - "CULTUREL", "AVENTURE", "DETENTE", "FAMILLE", "LUNE_DE_MIEL"
- `transports` (String, long text) - modes of transport
- `budget_transports` (Double)
- `budget_hebergement` (Double)
- `budget_restaurants` (Double)
- `budget_activites` (Double)
- `notes` (String, long text)
- `dateCreation` (LocalDateTime)
- `dateModification` (LocalDateTime)
- `estPublic` (Boolean, default false)
- `estValide` (Boolean, default false)
- `statut` (String) - "PLANIFICATION", "CONFIRMÉ", "EN_COURS", "TERMINÉ"

**Relationships:**
- ManyToOne → Utilisateur
- OneToMany → ItineraireDestination (ordered list)
- OneToMany → Media

**Indexes:** utilisateur_id, dateDebut, estPublic

---

#### `ItineraireDestination` (ma.safar.morocco.itinerary.entity)
**Table:** `itineraire_destinations`
**Key Fields:**
- `id` (Long, PK, auto-increment)
- `itineraire_id` (Long, FK, not null)
- `destination_id` (Long, FK, not null)
- `ordre` (Integer, not null) - sequence number in itinerary
- `dateDebut` (LocalDate)
- `dateFin` (LocalDate)
- `nombreNuits` (Integer)
- `hebergementType` (String) - "HOTEL", "AUBERGE", "MAISON_HOTE", "CAMPING", "AUTRE"
- `hebergementNom` (String)
- `activites` (String, long text) - planned activities
- `notes` (String, long text) - personal notes

**Relationships:**
- ManyToOne → Itineraire
- ManyToOne → Destination

**Constraints:** Unique(itineraire_id, ordre)
**Indexes:** itineraire_id

---

### 1.7 Weather/Météo Entities (Read-Only)

#### `Meteo` (ma.safar.morocco.meteo.entity)
**Table:** `meteo` (external API cache)
**Key Fields:**
- `id` (Long, PK, auto-increment)
- `destination_id` (Long, FK)
- `date` (LocalDate)
- `temperature_min` (Double)
- `temperature_max` (Double)
- `precipitation` (Double) - mm
- `humidite` (Integer) - 0-100
- `vitesseVent` (Double) - km/h
- `condition` (String) - "ENSOLEILLE", "NUAGEUX", "PLUVIEUX", "NEIGE"
- `dateRecherche` (LocalDateTime)

**Relationships:**
- ManyToOne → Destination

**Note:** Data source from external weather API (cacheable)

---

## 2. REPOSITORY INTERFACES

### 2.1 User Repositories

#### `UtilisateurRepository` (ma.safar.morocco.user.repository)
```
interface extends JpaRepository<Utilisateur, Long>
Methods:
  - findByEmail(String email): Optional<Utilisateur>
  - findByGoogleId(String googleId): Optional<Utilisateur>
  - findByEstActifTrue(): List<Utilisateur>
  - findByRoleOrderByDateInscriptionDesc(String role): List<Utilisateur>
  - existsByEmail(String email): boolean
  - countByRole(String role): long
```

#### `TwoFactorAuthRepository` (ma.safar.morocco.user.repository)
```
interface extends JpaRepository<TwoFactorAuth, Long>
Methods:
  - findByUtilisateur(Utilisateur u): Optional<TwoFactorAuth>
  - findByUtilisateur_Id(Long userId): Optional<TwoFactorAuth>
  - findByEstActiveTrue(): List<TwoFactorAuth>
```

---

### 2.2 Security Repositories

#### `AuditLogRepository` (ma.safar.morocco.security.repository)
```
interface extends JpaRepository<AuditLog, Long>
Methods:
  - findByUtilisateur_IdOrderByDateActionDesc(Long userId): List<AuditLog>
  - findByActionOrderByDateActionDesc(String action): List<AuditLog>
  - findByDateActionBetween(LocalDateTime start, LocalDateTime end): List<AuditLog>
  - findByStatutAndDateActionGreaterThan(String statut, LocalDateTime date): List<AuditLog>
```

---

### 2.3 Destination Repositories

#### `DestinationRepository` (ma.safar.morocco.destination.repository)
```
interface extends JpaRepository<Destination, Long>
Methods:
  - findByEstActiveTrue(): List<Destination>
  - findByVilleIgnoreCase(String ville): List<Destination>
  - findByRegionIgnoreCase(String region): List<Destination>
  - findByTypeDestination(String type): List<Destination>
  - findByNomContainingIgnoreCase(String nom): List<Destination>
  - findByEstActiveTrueOrderByNom(): List<Destination>
```

---

### 2.4 Review Repositories

#### `AvisRepository` (ma.safar.morocco.review.repository)
```
interface extends JpaRepository<Avis, Long>
Methods:
  - findByDestination_IdOrderByDateCreationDesc(Long destId): List<Avis>
  - findByUtilisateur_Id(Long userId): List<Avis>
  - findByDestination_IdAndUtilisateur_Id(Long destId, Long userId): Optional<Avis>
  - findByEstVisiblePubliquementTrueAndDestination_IdOrderByNotationDesc(Long destId): List<Avis>
  - findByNotationAndDestination_IdOrderByDateCreationDesc(Integer rating, Long destId): List<Avis>
```

---

### 2.5 Event Repositories

#### `EvenementCulturelRepository` (ma.safar.morocco.event.repository)
```
interface extends JpaRepository<EvenementCulturel, Long>
Methods:
  - findByDestination_IdAndEstActifTrue(Long destId): List<EvenementCulturel>
  - findByDateDebutGreaterThanAndEstActifTrue(LocalDateTime date): List<EvenementCulturel>
  - findByDateDebutBetween(LocalDateTime start, LocalDateTime end): List<EvenementCulturel>
  - findByOrganisateur_Id(Long userId): List<EvenementCulturel>
  - findByTypEvenement(String type): List<EvenementCulturel>
  - findByEstActiveTrueOrderByDateDebut(): List<EvenementCulturel>
```

#### `EvenementParticipationRepository` (ma.safar.morocco.event.repository)
```
interface extends JpaRepository<EvenementParticipation, Long>
Methods:
  - findByUtilisateur_IdOrderByDateInscriptionDesc(Long userId): List<EvenementParticipation>
  - findByEvenement_Id(Long eventId): List<EvenementParticipation>
  - findByEvenement_IdAndUtilisateur_Id(Long eventId, Long userId): Optional<EvenementParticipation>
  - countByEvenement_Id(Long eventId): long
```

---

### 2.6 Media Repositories

#### `MediaRepository` (ma.safar.morocco.media.repository)
```
interface extends JpaRepository<Media, Long>
Methods:
  - findByDestination_IdOrderByOrdre(Long destId): List<Media>
  - findByEvenement_IdOrderByOrdre(Long eventId): List<Media>
  - findByItineraire_IdOrderByOrdre(Long itinId): List<Media>
  - findByUtilisateur_Id(Long userId): List<Media>
  - findByTypeMediaAndEstPublicTrue(String type): List<Media>
  - findByDestination_IdAndTypeMedia(Long destId, String type): List<Media>
```

---

### 2.7 Itinerary Repositories

#### `ItineraireRepository` (ma.safar.morocco.itinerary.repository)
```
interface extends JpaRepository<Itineraire, Long>
Methods:
  - findByUtilisateur_IdOrderByDateCreationDesc(Long userId): List<Itineraire>
  - findByUtilisateur_IdAndStatut(Long userId, String statut): List<Itineraire>
  - findByEstPublicTrueOrderByDateCreation(): List<Itineraire>
  - findByDateDebutGreaterThanAndDateFinLessThan(LocalDate start, LocalDate end): List<Itineraire>
  - findByTypVoyageAndEstPublicTrue(String type): List<Itineraire>
```

#### `ItineraireDestinationRepository` (ma.safar.morocco.itinerary.repository)
```
interface extends JpaRepository<ItineraireDestination, Long>
Methods:
  - findByItineraire_IdOrderByOrdre(Long itinId): List<ItineraireDestination>
  - findByDestination_Id(Long destId): List<ItineraireDestination>
  - findByItineraire_IdAndDestination_Id(Long itinId, Long destId): Optional<ItineraireDestination>
```

---

### 2.8 Meteo Repository

#### `MeteoRepository` (ma.safar.morocco.meteo.repository)
```
interface extends JpaRepository<Meteo, Long>
Methods:
  - findByDestination_IdAndDateOrderByDateRecherche(Long destId, LocalDate date): Optional<Meteo>
  - findByDestination_IdAndDateBetween(Long destId, LocalDate start, LocalDate end): List<Meteo>
  - deleteByDateRechercheLessThan(LocalDateTime date) // Cache cleanup
```

---

## 3. SERVICE CLASSES

### 3.1 User Services

#### `UtilisateurService` (ma.safar.morocco.user.service)
**Core Methods:**
```
// CRUD Operations
- UtilisateurDTO createUtilisateur(RegisterRequest request): UtilisateurDTO
- UtilisateurDTO getUtilisateurById(Long id): UtilisateurDTO
- UtilisateurDTO getUtilisateurByEmail(String email): UtilisateurDTO
- List<UtilisateurDTO> getAllUtilisateurs(Pageable pageable): List<UtilisateurDTO>
- UtilisateurDTO updateUtilisateur(Long id, UpdateProfileRequest request): UtilisateurDTO
- void deleteUtilisateur(Long id): void
- boolean existsByEmail(String email): boolean

// Role Management
- void assignRole(Long userId, String role): void
- List<UtilisateurDTO> getUtilisateursByRole(String role): List<UtilisateurDTO>

// Password Management
- void changePassword(Long userId, ChangePasswordRequest request): void
- void requestPasswordReset(String email): void
- void resetPassword(String token, String newPassword): void

// Account Status
- void deactivateAccount(Long userId): void
- void activateAccount(Long userId): void
- List<UtilisateurDTO> getActiveUsers(): List<UtilisateurDTO>

// OAuth2
- UtilisateurDTO getOrCreateGoogleUser(String googleId, String email, String nom, String prenom): UtilisateurDTO
```

---

#### `TwoFactorAuthService` (ma.safar.morocco.user.service)
**Core Methods:**
```
// 2FA Setup
- TwoFactorAuthDTO setupTwoFactor(Long userId): TwoFactorAuthDTO
- void completeTwoFactorSetup(Long userId, String code): void
- void disableTwoFactor(Long userId): void

// 2FA Verification
- boolean verifyTotpCode(Long userId, String code): boolean
- List<String> generateBackupCodes(Long userId): List<String>

// Status
- boolean isTwoFactorEnabled(Long userId): boolean
- LocalDateTime getTwoFactorActivationDate(Long userId): LocalDateTime
```

---

### 3.2 Security Services

#### `JwtService` (ma.safar.morocco.security)
**Core Methods:**
```
// Token Generation
- String generateAccessToken(UserDetails userDetails): String
- String generateRefreshToken(UserDetails userDetails): String

// Token Validation & Extraction
- boolean validateToken(String token): boolean
- String extractUsername(String token): String
- String extractRole(String token): String
- Claims extractAllClaims(String token): Claims
- boolean isTokenExpired(String token): boolean

// Token Refresh
- String refreshAccessToken(String refreshToken): String

// Configuration
- String getJwtSecret(): String
- long getAccessTokenExpiration(): long // milliseconds
- long getRefreshTokenExpiration(): long // milliseconds
```

---

#### `AuditService` (ma.safar.morocco.security.service)
**Core Methods:**
```
// Logging
- void logAction(Long userId, String action, String ressource, Long ressourceId, String statut): void
- void logAction(Long userId, String action, String ressource, Long ressourceId, String anciennesValeurs, String nouvellesValeurs, String statut): void

// Retrieval
- List<AuditLogDTO> getAuditLogsForUser(Long userId): List<AuditLogDTO>
- List<AuditLogDTO> getAuditLogsByAction(String action): List<AuditLogDTO>
- List<AuditLogDTO> getAuditLogsBetweenDates(LocalDateTime start, LocalDateTime end): List<AuditLogDTO>
- List<AuditLogDTO> getFailedLoginAttempts(LocalDateTime since): List<AuditLogDTO>

// Cleanup
- void deleteOldAuditLogs(int daysToKeep): void
```

---

#### `CustomUserDetailsService` (ma.safar.morocco.security)
**Core Methods:**
```
// Spring Security Integration
- UserDetails loadUserByUsername(String email): UserDetails
- boolean authenticate(String email, String password): boolean
```

---

### 3.3 Destination Services

#### `DestinationService` (ma.safar.morocco.destination.service)
**Core Methods:**
```
// CRUD
- DestinationDTO createDestination(DestinationRequest request): DestinationDTO
- DestinationDTO getDestinationById(Long id): DestinationDTO
- List<DestinationDTO> getAllDestinations(Pageable pageable): List<DestinationDTO>
- List<DestinationDTO> getActiveDestinations(): List<DestinationDTO>
- DestinationDTO updateDestination(Long id, DestinationRequest request): DestinationDTO
- void deleteDestination(Long id): void

// Search & Filter
- List<DestinationDTO> searchDestinations(String query): List<DestinationDTO>
- List<DestinationDTO> getDestinationsByCity(String ville): List<DestinationDTO>
- List<DestinationDTO> getDestinationsByRegion(String region): List<DestinationDTO>
- List<DestinationDTO> getDestinationsByType(String type): List<DestinationDTO>

// Enrichment
- DestinationDTO enrichDestinationWithWeather(Long destId): DestinationDTO
- DestinationDTO enrichDestinationWithReviews(Long destId): DestinationDTO
- DestinationDTO enrichDestinationWithEvents(Long destId): DestinationDTO
```

---

### 3.4 Review Services

#### `AvisService` (ma.safar.morocco.review.service)
**Core Methods:**
```
// CRUD
- AvisDTO createAvis(Long userId, Long destId, AvisRequest request): AvisDTO
- AvisDTO getAvisById(Long id): AvisDTO
- List<AvisDTO> getAvisByDestination(Long destId): List<AvisDTO>
- List<AvisDTO> getAvisByUser(Long userId): List<AvisDTO>
- AvisDTO updateAvis(Long id, AvisRequest request): AvisDTO
- void deleteAvis(Long id): void

// Analytics
- double getAverageRatingForDestination(Long destId): double
- long getTotalReviewsForDestination(Long destId): long
- List<AvisDTO> getReviewsByRating(Long destId, Integer rating): List<AvisDTO>

// Interactions
- void markAsUseful(Long avisId): void
- long getUsefulCount(Long avisId): long
```

---

### 3.5 Event Services

#### `EvenementCulturelService` (ma.safar.morocco.event.service)
**Core Methods:**
```
// CRUD
- EvenementCulturelDTO createEvenement(Long userId, EvenementRequest request): EvenementCulturelDTO
- EvenementCulturelDTO getEvenementById(Long id): EvenementCulturelDTO
- List<EvenementCulturelDTO> getAllEvenements(Pageable pageable): List<EvenementCulturelDTO>
- List<EvenementCulturelDTO> getUpcomingEvenements(): List<EvenementCulturelDTO>
- EvenementCulturelDTO updateEvenement(Long id, EvenementRequest request): EvenementCulturelDTO
- void deleteEvenement(Long id): void

// Search & Filter
- List<EvenementCulturelDTO> getEvenementsByDestination(Long destId): List<EvenementCulturelDTO>
- List<EvenementCulturelDTO> getEvenementsByType(String type): List<EvenementCulturelDTO>
- List<EvenementCulturelDTO> getEvenementsByDateRange(LocalDateTime start, LocalDateTime end): List<EvenementCulturelDTO>

// Participation
- void registerParticipant(Long eventId, Long userId): void
- void unregisterParticipant(Long eventId, Long userId): void
- List<UtilisateurDTO> getEventParticipants(Long eventId): List<UtilisateurDTO>
- long getParticipantCount(Long eventId): long
- boolean isUserRegistered(Long eventId, Long userId): boolean
```

---

### 3.6 Media Services

#### `MediaService` (ma.safar.morocco.media.service)
**Core Methods:**
```
// CRUD
- MediaDTO uploadMedia(MultipartFile file, MediaUploadRequest request): MediaDTO
- MediaDTO getMediaById(Long id): MediaDTO
- List<MediaDTO> getMediaByDestination(Long destId): List<MediaDTO>
- List<MediaDTO> getMediaByEvent(Long eventId): List<MediaDTO>
- List<MediaDTO> getMediaByItinerary(Long itinId): List<MediaDTO>
- MediaDTO updateMedia(Long id, MediaUpdateRequest request): MediaDTO
- void deleteMedia(Long id): void

// File Operations
- String saveFile(MultipartFile file): String
- void deleteFile(String filePath): void

// Gallery Management
- void reorderMedia(Long parentId, List<Long> mediaIds): void
- List<MediaDTO> getGallery(String parentType, Long parentId): List<MediaDTO>
```

---

### 3.7 Itinerary Services

#### `ItineraireService` (ma.safar.morocco.itinerary.service)
**Core Methods:**
```
// CRUD
- ItineraireDTO createItineraire(Long userId, ItineraireRequest request): ItineraireDTO
- ItineraireDTO getItineraireById(Long id): ItineraireDTO
- List<ItineraireDTO> getItinerairesByUser(Long userId): List<ItineraireDTO>
- List<ItineraireDTO> getPublicItineraires(Pageable pageable): List<ItineraireDTO>
- ItineraireDTO updateItineraire(Long id, ItineraireRequest request): ItineraireDTO
- void deleteItineraire(Long id): void

// Destination Management in Itinerary
- ItineraireDTO addDestinationToItineraire(Long itinId, Long destId, ItineraireDestinationRequest request): ItineraireDTO
- void removeDestinationFromItineraire(Long itinId, Long destId): void
- void reorderDestinations(Long itinId, List<Long> destIds): void
- List<ItineraireDestinationDTO> getDestinationsByItineraire(Long itinId): List<ItineraireDestinationDTO>

// Calculations
- double calculateTotalBudget(Long itinId): double
- Integer calculateTotalDays(Long itinId): Integer

// Search & Filter
- List<ItineraireDTO> getItinerairesByTravelType(String type): List<ItineraireDTO>
- List<ItineraireDTO> getItinerairesByDateRange(LocalDate start, LocalDate end): List<ItineraireDTO>

// Sharing
- void makeItinerairePublic(Long itinId): void
- void makeItinerairePrivate(Long itinId): void
```

---

### 3.8 Meteo Service

#### `MeteoService` (ma.safar.morocco.meteo.service)
**Core Methods:**
```
// Retrieval & Caching
- List<MeteoDTO> getWeatherForDestination(Long destId, LocalDate date): List<MeteoDTO>
- List<MeteoDTO> getWeatherForecast(Long destId, Integer days): List<MeteoDTO>
- MeteoDTO getWeatherForSpecificDate(Long destId, LocalDate date): MeteoDTO

// External API Integration
- void refreshWeatherData(Long destId): void
- void syncAllWeatherData(): void

// Cleanup
- void cleanExpiredCache(): void
```

---

## 4. CONTROLLER CLASSES & ENDPOINT SIGNATURES

### 4.1 Authentication Controller
#### `AuthController` (ma.safar.morocco.auth.controller)

**7 Endpoints (Authentication Package):**
```
1. POST /api/auth/register
   - Input: RegisterRequest (email, password, prenom, nom, telephone, adresse)
   - Output: AuthResponse (token, refreshToken, utilisateur, message)
   - Status: 201 CREATED

2. POST /api/auth/login
   - Input: LoginRequest (email, password)
   - Output: AuthResponse (token, refreshToken, utilisateur, message)
   - Status: 200 OK

3. POST /api/auth/refresh-token
   - Input: RefreshTokenRequest (refreshToken)
   - Output: AuthResponse (token, refreshToken, utilisateur, message)
   - Status: 200 OK
   - Auth: Required (Bearer token)

4. POST /api/auth/change-password
   - Input: ChangePasswordRequest (currentPassword, newPassword, confirmPassword)
   - Output: ResponseWrapper (success, message)
   - Status: 200 OK
   - Auth: Required

5. PUT /api/auth/profile
   - Input: UpdateProfileRequest (prenom, nom, telephone, adresse, ville, pays, codePostal, photoProfil)
   - Output: UtilisateurDTO
   - Status: 200 OK
   - Auth: Required

6. POST /api/auth/2fa-setup
   - Input: none
   - Output: TwoFactorAuthDTO (qrCode, secret, backupCodes)
   - Status: 200 OK
   - Auth: Required

7. POST /api/auth/2fa-verify
   - Input: TwoFactorVerifyRequest (code)
   - Output: ResponseWrapper (success, message)
   - Status: 200 OK
   - Auth: Required
```

---

### 4.2 User Management Controller
#### `UtilisateurController` (ma.safar.morocco.user.controller)

**15 Endpoints (User Management Package):**
```
1. GET /api/users/{id}
   - Params: id (path)
   - Output: UtilisateurDTO
   - Status: 200 OK

2. GET /api/users
   - Query: page, size, sort
   - Output: Page<UtilisateurDTO>
   - Status: 200 OK

3. GET /api/users/me
   - Output: UtilisateurDTO (current user)
   - Status: 200 OK
   - Auth: Required

4. GET /api/users/email/{email}
   - Params: email
   - Output: UtilisateurDTO
   - Status: 200 OK

5. GET /api/users/role/{role}
   - Params: role ("ADMIN" or "USER")
   - Output: List<UtilisateurDTO>
   - Status: 200 OK

6. GET /api/users/active
   - Output: List<UtilisateurDTO>
   - Status: 200 OK

7. PUT /api/users/{id}/profile
   - Params: id
   - Input: UpdateProfileRequest
   - Output: UtilisateurDTO
   - Status: 200 OK
   - Auth: Required (owner or admin)

8. DELETE /api/users/{id}
   - Params: id
   - Output: ResponseWrapper
   - Status: 200 OK
   - Auth: Required (admin)

9. POST /api/users/{id}/activate
   - Params: id
   - Output: ResponseWrapper
   - Status: 200 OK
   - Auth: Required (admin)

10. POST /api/users/{id}/deactivate
    - Params: id
    - Output: ResponseWrapper
    - Status: 200 OK
    - Auth: Required (admin)

11. PUT /api/users/{id}/role
    - Params: id
    - Input: RoleUpdateRequest (role)
    - Output: UtilisateurDTO
    - Status: 200 OK
    - Auth: Required (admin)

12. GET /api/users/search
    - Query: keyword
    - Output: List<UtilisateurDTO>
    - Status: 200 OK

13. GET /api/users/{id}/itineraires
    - Params: id
    - Output: List<ItineraireDTO>
    - Status: 200 OK

14. GET /api/users/{id}/avis
    - Params: id
    - Output: List<AvisDTO>
    - Status: 200 OK

15. GET /api/users/{id}/events
    - Params: id
    - Output: List<EvenementCulturelDTO>
    - Status: 200 OK
```

---

### 4.3 Two-Factor Auth Controller
#### `TwoFactorAuthController` (ma.safar.morocco.user.controller)

**Additional 2FA endpoints (part of user service):**
```
1. GET /api/2fa/status
   - Output: TwoFactorAuthDTO (isEnabled, activationDate)
   - Status: 200 OK
   - Auth: Required

2. POST /api/2fa/setup
   - Input: none
   - Output: TwoFactorAuthDTO (secret, qrCode, backupCodes)
   - Status: 200 OK
   - Auth: Required

3. POST /api/2fa/verify
   - Input: TwoFactorVerifyRequest (code)
   - Output: ResponseWrapper
   - Status: 200 OK
   - Auth: Required

4. POST /api/2fa/disable
   - Input: PasswordConfirmRequest (password)
   - Output: ResponseWrapper
   - Status: 200 OK
   - Auth: Required

5. POST /api/2fa/backup-codes
   - Input: PasswordConfirmRequest (password)
   - Output: List<String> (backup codes)
   - Status: 200 OK
   - Auth: Required
```

---

### 4.4 Audit Controller
#### `AuditController` (ma.safar.morocco.security.controller)

**9 Endpoints (Security/Audit Package):**
```
1. GET /api/audit/logs
   - Query: page, size, startDate, endDate, action
   - Output: Page<AuditLogDTO>
   - Status: 200 OK
   - Auth: Required (admin)

2. GET /api/audit/logs/user/{userId}
   - Params: userId
   - Query: startDate, endDate
   - Output: List<AuditLogDTO>
   - Status: 200 OK
   - Auth: Required (admin)

3. GET /api/audit/logs/action/{action}
   - Params: action
   - Output: List<AuditLogDTO>
   - Status: 200 OK
   - Auth: Required (admin)

4. GET /api/audit/logs/between
   - Query: startDate, endDate
   - Output: List<AuditLogDTO>
   - Status: 200 OK
   - Auth: Required (admin)

5. GET /api/audit/failed-logins
   - Query: since (hours)
   - Output: List<AuditLogDTO>
   - Status: 200 OK
   - Auth: Required (admin)

6. GET /api/audit/logs/{id}
   - Params: id
   - Output: AuditLogDTO
   - Status: 200 OK
   - Auth: Required (admin)

7. DELETE /api/audit/logs/{id}
   - Params: id
   - Output: ResponseWrapper
   - Status: 200 OK
   - Auth: Required (admin)

8. POST /api/audit/cleanup
   - Input: CleanupRequest (daysToKeep)
   - Output: ResponseWrapper (message: "Deleted X logs")
   - Status: 200 OK
   - Auth: Required (admin)

9. GET /api/audit/statistics
   - Query: startDate, endDate
   - Output: AuditStatisticsDTO (loginCount, createdResources, deletedResources, etc.)
   - Status: 200 OK
   - Auth: Required (admin)
```

---

### 4.5 Destination Controller
#### `DestinationController` (ma.safar.morocco.destination.controller)

**6 Endpoints (Destination Package):**
```
1. GET /api/destinations
   - Query: page, size, sort
   - Output: Page<DestinationDTO>
   - Status: 200 OK

2. GET /api/destinations/{id}
   - Params: id
   - Output: DestinationDTO (with weather, reviews, events)
   - Status: 200 OK

3. POST /api/destinations
   - Input: DestinationRequest (nom, description, ville, region, typeDestination, etc.)
   - Output: DestinationDTO
   - Status: 201 CREATED
   - Auth: Required (admin)

4. PUT /api/destinations/{id}
   - Params: id
   - Input: DestinationRequest
   - Output: DestinationDTO
   - Status: 200 OK
   - Auth: Required (admin)

5. DELETE /api/destinations/{id}
   - Params: id
   - Output: ResponseWrapper
   - Status: 200 OK
   - Auth: Required (admin)

6. GET /api/destinations/search
   - Query: keyword, ville, region, type
   - Output: List<DestinationDTO>
   - Status: 200 OK
```

---

### 4.6 Review Controller
#### `AvisController` (ma.safar.morocco.review.controller)

**7 Endpoints (Review Package):**
```
1. GET /api/destinations/{destId}/avis
   - Params: destId
   - Query: page, size, sortBy (notation, dateCreation)
   - Output: Page<AvisDTO>
   - Status: 200 OK

2. GET /api/avis/{id}
   - Params: id
   - Output: AvisDTO
   - Status: 200 OK

3. POST /api/destinations/{destId}/avis
   - Params: destId
   - Input: AvisRequest (titre, contenu, notation, dateVisit)
   - Output: AvisDTO
   - Status: 201 CREATED
   - Auth: Required

4. PUT /api/avis/{id}
   - Params: id
   - Input: AvisRequest
   - Output: AvisDTO
   - Status: 200 OK
   - Auth: Required (owner or admin)

5. DELETE /api/avis/{id}
   - Params: id
   - Output: ResponseWrapper
   - Status: 200 OK
   - Auth: Required (owner or admin)

6. POST /api/avis/{id}/useful
   - Params: id
   - Output: ResponseWrapper (usefulCount)
   - Status: 200 OK
   - Auth: Required

7. GET /api/destinations/{destId}/avis/rating/{rating}
   - Params: destId, rating (1-5)
   - Output: List<AvisDTO>
   - Status: 200 OK
```

---

### 4.7 Event Controller
#### `EvenementCulturelController` (ma.safar.morocco.event.controller)

**12 Endpoints (Event Package):**
```
1. GET /api/evenements
   - Query: page, size, sort, type, startDate, endDate
   - Output: Page<EvenementCulturelDTO>
   - Status: 200 OK

2. GET /api/evenements/{id}
   - Params: id
   - Output: EvenementCulturelDTO (with participants)
   - Status: 200 OK

3. POST /api/evenements
   - Input: EvenementRequest (nom, description, destination_id, typeEvenement, dateDebut, dateFin, lieu, etc.)
   - Output: EvenementCulturelDTO
   - Status: 201 CREATED
   - Auth: Required

4. PUT /api/evenements/{id}
   - Params: id
   - Input: EvenementRequest
   - Output: EvenementCulturelDTO
   - Status: 200 OK
   - Auth: Required (organizer or admin)

5. DELETE /api/evenements/{id}
   - Params: id
   - Output: ResponseWrapper
   - Status: 200 OK
   - Auth: Required (organizer or admin)

6. GET /api/destinations/{destId}/evenements
   - Params: destId
   - Output: List<EvenementCulturelDTO>
   - Status: 200 OK

7. GET /api/evenements/upcoming
   - Query: days (default 30)
   - Output: List<EvenementCulturelDTO>
   - Status: 200 OK

8. POST /api/evenements/{id}/register
   - Params: id
   - Input: none
   - Output: ResponseWrapper
   - Status: 200 OK
   - Auth: Required

9. POST /api/evenements/{id}/unregister
   - Params: id
   - Input: none
   - Output: ResponseWrapper
   - Status: 200 OK
   - Auth: Required

10. GET /api/evenements/{id}/participants
    - Params: id
    - Output: List<UtilisateurDTO>
    - Status: 200 OK

11. GET /api/evenements/{id}/participant-count
    - Params: id
    - Output: long
    - Status: 200 OK

12. GET /api/users/{userId}/registered-events
    - Params: userId
    - Output: List<EvenementCulturelDTO>
    - Status: 200 OK
```

---

### 4.8 Media Controller
#### `MediaController` (ma.safar.morocco.media.controller)

**9 Endpoints (Media Package):**
```
1. POST /api/media/upload
   - Input: MultipartFile (file), MediaUploadRequest (type, description, parentType, parentId)
   - Output: MediaDTO
   - Status: 201 CREATED
   - Auth: Required

2. GET /api/media/{id}
   - Params: id
   - Output: MediaDTO
   - Status: 200 OK

3. DELETE /api/media/{id}
   - Params: id
   - Output: ResponseWrapper
   - Status: 200 OK
   - Auth: Required (owner or admin)

4. GET /api/destinations/{destId}/media
   - Params: destId
   - Query: type (IMAGE, VIDEO, AUDIO)
   - Output: List<MediaDTO>
   - Status: 200 OK

5. GET /api/evenements/{eventId}/media
   - Params: eventId
   - Output: List<MediaDTO>
   - Status: 200 OK

6. GET /api/itineraires/{itinId}/media
   - Params: itinId
   - Output: List<MediaDTO>
   - Status: 200 OK

7. PUT /api/media/{id}/reorder
   - Params: id
   - Input: MediaReorderRequest (ordre)
   - Output: MediaDTO
   - Status: 200 OK
   - Auth: Required (owner or admin)

8. GET /api/users/{userId}/media
   - Params: userId
   - Output: List<MediaDTO>
   - Status: 200 OK

9. POST /api/media/batch-reorder
   - Input: BatchMediaReorderRequest (parentId, parentType, mediaIds [])
   - Output: List<MediaDTO>
   - Status: 200 OK
   - Auth: Required
```

---

### 4.9 Itinerary Controller
#### `ItineraireController` (ma.safar.morocco.itinerary.controller)

**9 Endpoints (Itinerary Package):**
```
1. GET /api/itineraires
   - Query: page, size, sort, type, estPublic
   - Output: Page<ItineraireDTO>
   - Status: 200 OK

2. GET /api/itineraires/{id}
   - Params: id
   - Output: ItineraireDTO (with all destinations and media)
   - Status: 200 OK

3. POST /api/itineraires
   - Input: ItineraireRequest (titre, description, dateDebut, dateFin, budgetTotal, typVoyage, etc.)
   - Output: ItineraireDTO
   - Status: 201 CREATED
   - Auth: Required

4. PUT /api/itineraires/{id}
   - Params: id
   - Input: ItineraireRequest
   - Output: ItineraireDTO
   - Status: 200 OK
   - Auth: Required (owner or admin)

5. DELETE /api/itineraires/{id}
   - Params: id
   - Output: ResponseWrapper
   - Status: 200 OK
   - Auth: Required (owner or admin)

6. GET /api/users/{userId}/itineraires
   - Params: userId
   - Output: List<ItineraireDTO>
   - Status: 200 OK

7. POST /api/itineraires/{id}/destinations
   - Params: id
   - Input: ItineraireDestinationRequest (destination_id, dateDebut, dateFin, nombreNuits, hebergementType, activites)
   - Output: ItineraireDTO
   - Status: 201 CREATED
   - Auth: Required (owner)

8. PUT /api/itineraires/{id}/public
   - Params: id
   - Input: none
   - Output: ItineraireDTO
   - Status: 200 OK
   - Auth: Required (owner)

9. PUT /api/itineraires/{id}/private
   - Params: id
   - Input: none
   - Output: ItineraireDTO
   - Status: 200 OK
   - Auth: Required (owner)
```

---

## 5. DTO CLASSES

### 5.1 Authentication DTOs

#### `RegisterRequest`
```
Fields:
- email: String (not null, valid email)
- password: String (not null, min 8 chars)
- confirmPassword: String
- prenom: String
- nom: String
- telephone: String
```

#### `LoginRequest`
```
Fields:
- email: String
- password: String
- totpCode: String (optional, for 2FA)
```

#### `RefreshTokenRequest`
```
Fields:
- refreshToken: String
```

#### `ChangePasswordRequest`
```
Fields:
- currentPassword: String
- newPassword: String
- confirmPassword: String
```

#### `UpdateProfileRequest`
```
Fields:
- prenom: String
- nom: String
- telephone: String
- adresse: String
- ville: String
- pays: String
- codePostal: String
- photoProfil: String (URL)
```

#### `AuthResponse`
```
Fields:
- token: String (JWT access token)
- refreshToken: String
- utilisateur: UtilisateurDTO
- message: String
- expiresIn: Long (milliseconds)
```

---

### 5.2 User DTOs

#### `UtilisateurDTO`
```
Fields:
- id: Long
- email: String
- prenom: String
- nom: String
- role: String
- telephone: String
- adresse: String
- ville: String
- pays: String
- codePostal: String
- photoProfil: String
- estActif: Boolean
- dateInscription: LocalDateTime
- dateModification: LocalDateTime
- twoFactorEnabled: Boolean
```

#### `TwoFactorAuthDTO`
```
Fields:
- id: Long
- totpSecret: String (QR code or Base32)
- qrCode: String (Base64 encoded image)
- backupCodes: List<String>
- estActive: Boolean
- dateActivation: LocalDateTime
```

#### `TwoFactorVerifyRequest`
```
Fields:
- code: String (6-digit TOTP code)
```

---

### 5.3 Destination DTOs

#### `DestinationDTO`
```
Fields:
- id: Long
- nom: String
- description: String
- ville: String
- region: String
- latitude: Double
- longitude: Double
- typeDestination: String
- meilleureEpoque: String
- budgetEstime: Double
- dureeRecommandee: Integer
- niveauDifficulte: String
- attractions: String
- restaurantsLocaux: String
- hebergements: String
- fraisEntree: Double
- horaires: String
- imageUrl: String
- estActive: Boolean
- dateCreation: LocalDateTime
- dateModification: LocalDateTime
- averageRating: Double (calculated)
- totalReviews: Long (calculated)
- meteo: List<MeteoDTO> (enrichment)
- avis: List<AvisDTO> (enrichment)
- evenements: List<EvenementCulturelDTO> (enrichment)
```

#### `DestinationRequest`
```
Fields: (same as DestinationDTO, excluding id and calculated fields)
```

---

### 5.4 Review DTOs

#### `AvisDTO`
```
Fields:
- id: Long
- utilisateur: UtilisateurDTO (minimal)
- destination: DestinationDTO (minimal)
- titre: String
- contenu: String
- notation: Integer (1-5)
- dateVisit: LocalDate
- dateCreation: LocalDateTime
- dateModification: LocalDateTime
- nombreUtiles: Long
- estVisiblePubliquement: Boolean
- isUserReview: Boolean (current user's review?)
```

#### `AvisRequest`
```
Fields:
- titre: String
- contenu: String
- notation: Integer
- dateVisit: LocalDate
- estVisiblePubliquement: Boolean
```

---

### 5.5 Event DTOs

#### `EvenementCulturelDTO`
```
Fields:
- id: Long
- nom: String
- description: String
- destination: DestinationDTO (minimal)
- organisateur: UtilisateurDTO (minimal)
- typeEvenement: String
- dateDebut: LocalDateTime
- dateFin: LocalDateTime
- lieu: String
- latitude: Double
- longitude: Double
- capaciteMax: Integer
- nombreParticipants: Long
- prixEntree: Double
- descriptionCulturelle: String
- langues: String
- photographieAutorisee: Boolean
- estActif: Boolean
- imageUrl: String
- dateCreation: LocalDateTime
- dateModification: LocalDateTime
- userRegistered: Boolean (current user registered?)
- participantCount: Long (calculated)
```

#### `EvenementRequest`
```
Fields: (same as EvenementCulturelDTO, excluding id and calculated fields)
```

---

### 5.6 Media DTOs

#### `MediaDTO`
```
Fields:
- id: Long
- nom: String
- description: String
- typeMedia: String (IMAGE, VIDEO, AUDIO)
- urlMedia: String
- tailleKo: Long
- typeContenu: String (MIME type)
- parentType: String (DESTINATION, EVENEMENT, ITINERAIRE, USER)
- parentId: Long
- ordre: Integer
- estPublic: Boolean
- dateUpload: LocalDateTime
- dateModification: LocalDateTime
- uploaderName: String (from utilisateur)
```

#### `MediaUploadRequest`
```
Fields:
- file: MultipartFile
- nom: String
- description: String
- typeMedia: String
- parentType: String
- parentId: Long
- ordre: Integer
- estPublic: Boolean
```

#### `MediaUpdateRequest`
```
Fields:
- nom: String
- description: String
- ordre: Integer
- estPublic: Boolean
```

---

### 5.7 Itinerary DTOs

#### `ItineraireDTO`
```
Fields:
- id: Long
- utilisateur: UtilisateurDTO (minimal)
- titre: String
- description: String
- dateDebut: LocalDate
- dateFin: LocalDate
- nombreJours: Integer
- budgetTotal: Double
- budgetParPersonne: Double
- nombreVoyageurs: Integer
- typVoyage: String
- transports: String
- budgetTransports: Double
- budgetHebergement: Double
- budgetRestaurants: Double
- budgetActivites: Double
- notes: String
- estPublic: Boolean
- estValide: Boolean
- statut: String
- destinations: List<ItineraireDestinationDTO> (ordered)
- medias: List<MediaDTO>
- dateCreation: LocalDateTime
- dateModification: LocalDateTime
```

#### `ItineraireRequest`
```
Fields: (same as ItineraireDTO, excluding id and calculated fields)
```

#### `ItineraireDestinationDTO`
```
Fields:
- id: Long
- destination: DestinationDTO (minimal)
- ordre: Integer
- dateDebut: LocalDate
- dateFin: LocalDate
- nombreNuits: Integer
- hebergementType: String
- hebergementNom: String
- activites: String
- notes: String
```

#### `ItineraireDestinationRequest`
```
Fields: (same as ItineraireDestinationDTO, excluding id)
```

---

### 5.8 Audit DTOs

#### `AuditLogDTO`
```
Fields:
- id: Long
- utilisateur: UtilisateurDTO (minimal)
- action: String
- ressource: String
- ressourceId: Long
- anciennesValeurs: String (JSON)
- nouvellesValeurs: String (JSON)
- adresseIp: String
- userAgent: String
- dateAction: LocalDateTime
- statut: String
```

#### `AuditStatisticsDTO`
```
Fields:
- totalActions: Long
- loginCount: Long
- createdCount: Long
- updatedCount: Long
- deletedCount: Long
- failedCount: Long
- topActions: Map<String, Long>
- topUsers: List<UserActionCount>
```

---

### 5.9 Common DTOs

#### `ResponseWrapper<T>`
```
Fields:
- success: Boolean
- message: String
- data: T (generic)
- timestamp: LocalDateTime
```

#### `ErrorResponse`
```
Fields:
- timestamp: LocalDateTime
- status: Integer (HTTP code)
- error: String
- message: String
- path: String
- details: Map<String, String> (field-level errors)
```

#### `MeteoDTO`
```
Fields:
- id: Long
- destination: DestinationDTO (minimal)
- date: LocalDate
- temperatureMin: Double
- temperatureMax: Double
- precipitation: Double
- humidite: Integer
- vitesseVent: Double
- condition: String
```

---

## 6. CONFIGURATION CLASSES

### 6.1 Security Configuration

#### `SecurityConfig` (ma.safar.morocco.config)
**Responsibilities:**
- Configure Spring Security bean
- JWT authentication filter registration
- CORS configuration
- HTTP security (endpoint protection)
- Password encoder bean
- Authentication manager bean
- OAuth2 login configuration (Google)
- HTTPS enforcement (production)
- CSRF protection settings

**Key Methods:**
```
- securityFilterChain(HttpSecurity http): SecurityFilterChain
- authenticationManager(AuthenticationConfiguration config): AuthenticationManager
- passwordEncoder(): PasswordEncoder
- corsConfigurationSource(): CorsConfigurationSource
```

---

#### `JwtConfig` (ma.safar.morocco.config)
**Responsibilities:**
- JWT secret key property
- Access token expiration (24 hours)
- Refresh token expiration (7 days)
- JWT algorithm (HS256)
- Token validation settings

**Fields:**
```
- jwtSecret: String (from application.properties)
- jwtAccessTokenExpiration: Long (milliseconds)
- jwtRefreshTokenExpiration: Long (milliseconds)
```

---

### 6.2 Database Configuration

#### `DatabaseConfig` (ma.safar.morocco.config)
**Responsibilities:**
- JPA/Hibernate configuration
- DataSource bean (MySQL)
- EntityManagerFactory customization (if needed)
- Lazy loading strategy
- Schema generation (if auto-creating)

---

#### `DataInitializer` (ma.safar.morocco.config)
**Responsibilities:**
- Load initial data on application startup
- Create default admin user
- Load sample destinations
- Load sample events
- Uses @PostConstruct or ApplicationRunner

**Key Methods:**
```
- initializeData(): void
- createAdminUser(): void
- loadSampleDestinations(): void
- loadSampleEvents(): void
```

---

### 6.3 Jackson Configuration

#### `JacksonConfig` (ma.safar.morocco.config)
**Responsibilities:**
- Custom serialization/deserialization
- LocalDateTime formatting (ISO 8601)
- LocalDate formatting
- Null handling strategy
- Module registration (e.g., Lombok, TOTP)

**Key Settings:**
```
- SerializationFeature.WRITE_DATES_AS_TIMESTAMPS = false
- DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES = false
- Timezone: UTC
- DateFormat: ISO8601
```

---

### 6.4 Async Configuration

#### `AsyncConfig` (ma.safar.morocco.config)
**Responsibilities:**
- Enable async processing (@EnableAsync)
- ThreadPoolTaskExecutor bean
- Configure thread pool size (core: 5, max: 20)
- Queue capacity: 100
- Thread name prefix

**Used For:**
- Sending emails asynchronously
- Heavy file uploads/downloads
- Weather data refresh in background
- Audit logging in background

---

### 6.5 Global Exception Handler

#### `GlobalExceptionHandler` (ma.safar.morocco.config)
**Responsibilities:**
- Handle all application exceptions
- Return standardized ErrorResponse
- Log exceptions appropriately

**Handled Exceptions:**
```
- EntityNotFoundException → 404
- InvalidCredentialsException → 401
- UnauthorizedException → 403
- DuplicateResourceException → 409
- ValidationException → 400
- Exception (generic) → 500
```

---

## 7. SECURITY & JWT CLASSES

### 7.1 JWT Service (detailed)

#### `JwtService` (ma.safar.morocco.security)
**Key Implementation Details:**
- Uses JJWT library (0.12.3)
- Algorithm: HS256 (HMAC-SHA256)
- Claims: username, role, userId, iat, exp
- Separate methods for access & refresh tokens
- Token validation checks: signature, expiration, integrity

---

### 7.2 JWT Authentication Filter

#### `JwtAuthenticationFilter` (ma.safar.morocco.security)
**Responsibilities:**
- Extract JWT from Authorization header (Bearer scheme)
- Validate JWT token
- Load UserDetails from token
- Set SecurityContext for request
- Skip filter for public endpoints
- Handle token expiration & refresh

**Filter Order:** Before UsernamePasswordAuthenticationFilter

---

### 7.3 Custom Authentication Provider

#### `CustomAuthenticationProvider` (ma.safar.morocco.security)
**Responsibilities:**
- Implement Spring's AuthenticationProvider
- Authenticate(Authentication auth)
- Load user by email from database
- Verify password with encoder
- Check if user is active
- Return Authentication with authorities

**Supports:**
- Email + Password authentication
- Authority extraction from role field

---

### 7.4 OAuth2 Success Handler

#### `OAuth2SuccessHandler` (ma.safar.morocco.security)
**Responsibilities:**
- Handle successful OAuth2 (Google) login
- Extract Google user info (email, name, picture)
- Create/update user in database (getOrCreateGoogleUser)
- Generate JWT token
- Redirect to frontend with token
- Handle 2FA setup for new users

**Endpoints:**
```
- Handles: /login/oauth2/code/google
- Redirects to: /auth-callback.html with token
```

---

## 8. UTILITY CLASSES

### 8.1 Custom Exceptions

#### Exception Hierarchy
```
RuntimeException
├── ResourceNotFoundException (404)
├── InvalidCredentialsException (401)
├── UnauthorizedException (403)
├── DuplicateResourceException (409)
├── BadRequestException (400)
├── TwoFactorAuthException (400/401)
└── ValidationException (400)
```

---

### 8.2 Helper Utilities (Optional but useful)

#### `DateUtil` (ma.safar.morocco.util)
```
Methods:
- LocalDateTime toLocalDateTime(Date date)
- Date toDate(LocalDateTime ldt)
- Integer getNumberOfDaysBetween(LocalDate start, LocalDate end)
```

#### `EncryptionUtil` (ma.safar.morocco.util)
```
Methods:
- String encrypt(String plaintext)
- String decrypt(String ciphertext)
```

---

## 9. ENTITY INHERITANCE & JPA ANNOTATIONS

### Base Entity (Optional but recommended)

#### `BaseEntity` (ma.safar.morocco.util)
```
@MappedSuperclass
Fields:
- id: Long (@Id, @GeneratedValue(strategy = IDENTITY))
- dateCreation: LocalDateTime (@CreationTimestamp)
- dateModification: LocalDateTime (@UpdateTimestamp)

Used by: Destination, Avis, EvenementCulturel, Itineraire, Media, Utilisateur, etc.
```

---

## 10. FILE STRUCTURE SUMMARY

```
src/main/java/ma/safar/morocco/
├── SafarMoroccoApplication.java
├── auth/
│   ├── controller/
│   │   └── AuthController.java
│   ├── dto/
│   │   ├── RegisterRequest.java
│   │   ├── LoginRequest.java
│   │   ├── RefreshTokenRequest.java
│   │   ├── ChangePasswordRequest.java
│   │   ├── UpdateProfileRequest.java
│   │   └── AuthResponse.java
│   └── service/
│       └── AuthService.java
├── user/
│   ├── controller/
│   │   ├── UtilisateurController.java
│   │   └── TwoFactorAuthController.java
│   ├── dto/
│   │   ├── UtilisateurDTO.java
│   │   ├── TwoFactorAuthDTO.java
│   │   └── TwoFactorVerifyRequest.java
│   ├── entity/
│   │   ├── Utilisateur.java
│   │   └── TwoFactorAuth.java
│   ├── repository/
│   │   ├── UtilisateurRepository.java
│   │   └── TwoFactorAuthRepository.java
│   └── service/
│       ├── UtilisateurService.java
│       ├── TwoFactorAuthService.java
│       └── CustomUserDetailsService.java
├── security/
│   ├── controller/
│   │   └── AuditController.java
│   ├── dto/
│   │   ├── AuditLogDTO.java
│   │   └── AuditStatisticsDTO.java
│   ├── entity/
│   │   └── AuditLog.java
│   ├── repository/
│   │   └── AuditLogRepository.java
│   ├── service/
│   │   └── AuditService.java
│   ├── JwtService.java
│   ├── JwtAuthenticationFilter.java
│   ├── CustomAuthenticationProvider.java
│   └── OAuth2SuccessHandler.java
├── destination/
│   ├── controller/
│   │   └── DestinationController.java
│   ├── dto/
│   │   ├── DestinationDTO.java
│   │   └── DestinationRequest.java
│   ├── entity/
│   │   └── Destination.java
│   ├── repository/
│   │   └── DestinationRepository.java
│   └── service/
│       └── DestinationService.java
├── review/
│   ├── controller/
│   │   └── AvisController.java
│   ├── dto/
│   │   ├── AvisDTO.java
│   │   └── AvisRequest.java
│   ├── entity/
│   │   └── Avis.java
│   ├── repository/
│   │   └── AvisRepository.java
│   └── service/
│       └── AvisService.java
├── event/
│   ├── controller/
│   │   └── EvenementCulturelController.java
│   ├── dto/
│   │   ├── EvenementCulturelDTO.java
│   │   └── EvenementRequest.java
│   ├── entity/
│   │   ├── EvenementCulturel.java
│   │   └── EvenementParticipation.java
│   ├── repository/
│   │   ├── EvenementCulturelRepository.java
│   │   └── EvenementParticipationRepository.java
│   └── service/
│       └── EvenementCulturelService.java
├── media/
│   ├── controller/
│   │   └── MediaController.java
│   ├── dto/
│   │   ├── MediaDTO.java
│   │   ├── MediaUploadRequest.java
│   │   └── MediaUpdateRequest.java
│   ├── entity/
│   │   └── Media.java
│   ├── repository/
│   │   └── MediaRepository.java
│   └── service/
│       └── MediaService.java
├── itinerary/
│   ├── controller/
│   │   └── ItineraireController.java
│   ├── dto/
│   │   ├── ItineraireDTO.java
│   │   ├── ItineraireRequest.java
│   │   ├── ItineraireDestinationDTO.java
│   │   └── ItineraireDestinationRequest.java
│   ├── entity/
│   │   ├── Itineraire.java
│   │   └── ItineraireDestination.java
│   ├── repository/
│   │   ├── ItineraireRepository.java
│   │   └── ItineraireDestinationRepository.java
│   └── service/
│       └── ItineraireService.java
├── meteo/
│   ├── entity/
│   │   └── Meteo.java
│   ├── repository/
│   │   └── MeteoRepository.java
│   └── service/
│       └── MeteoService.java
├── config/
│   ├── SecurityConfig.java
│   ├── JwtConfig.java
│   ├── DatabaseConfig.java
│   ├── DataInitializer.java
│   ├── JacksonConfig.java
│   ├── AsyncConfig.java
│   ├── GlobalExceptionHandler.java
│   └── ErrorResponse.java
├── util/
│   ├── DateUtil.java
│   ├── EncryptionUtil.java
│   ├── CustomExceptions.java (or separate files)
│   └── BaseEntity.java (optional)
└── web/
    └── (Thymeleaf templates mapping if needed)
```

---

## 11. KEY RELATIONSHIPS DIAGRAM

```
Utilisateur (1)
├─────────→ (1) TwoFactorAuth
├─────────→ (*) Itineraire
├─────────→ (*) Avis
├─────────→ (*) EvenementCulturel (as organizer)
├─────────→ (*) EvenementParticipation → EvenementCulturel
├─────────→ (*) AuditLog
└─────────→ (*) Media (as uploader)

Destination (1)
├─────────→ (*) Avis
├─────────→ (*) Media
├─────────→ (*) EvenementCulturel
├─────────→ (*) ItineraireDestination
└─────────→ (*) Meteo

Itineraire (1)
├─────────→ (*) ItineraireDestination (ordered)
└─────────→ (*) Media

ItineraireDestination (1)
└─────────→ (1) Destination

EvenementCulturel (1)
├─────────→ (*) EvenementParticipation
├─────────→ (*) Media
└─────────→ (1) Destination
```

---

## 12. IMPLEMENTATION PRIORITIES

**Phase 1 (Core):**
1. Entities (Utilisateur, Destination, Avis, Itineraire, Media)
2. Repositories
3. DTOs & Request/Response classes
4. Services (basic CRUD)
5. Controllers (basic endpoints)

**Phase 2 (Security):**
6. JWT configuration & JwtService
7. JwtAuthenticationFilter
8. SecurityConfig
9. AuthController & AuthService
10. CustomAuthenticationProvider

**Phase 3 (Advanced):**
11. OAuth2SuccessHandler
12. TwoFactorAuthService
13. AuditService & AuditController
14. GlobalExceptionHandler
15. AsyncConfig for background tasks

**Phase 4 (Enrichment):**
16. MeteoService
17. Media file handling
18. Data enrichment in services
19. Admin endpoints
20. Search & filter optimization

---

## 13. COMPILATION REQUIREMENTS

**Minimum for Compilation:**
✅ All entity classes with @Entity, @Table annotations
✅ All repositories extending JpaRepository
✅ All DTOs as plain POJOs
✅ All service classes with @Service annotation
✅ All controller classes with @RestController, endpoint methods
✅ Configuration classes with proper annotations
✅ Custom exceptions
✅ Application.properties configured

**Testing Compilation:**
✅ Run: `mvn clean compile`
✅ Target: No compilation errors on all 65 files
✅ All imports resolvable
✅ All class dependencies satisfied

---

This blueprint provides a complete roadmap for rebuilding all 65 Java files with clear structure, relationships, and dependencies. Each file has a defined purpose and all interactions are documented.

