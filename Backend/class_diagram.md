# Diagramme de Classe - Middleware d'Intégration ERP

## Diagramme Mermaid

```mermaid
classDiagram
    %% Modèles principaux
    class User {
        -Long id
        -String username
        -String email
        -String password
        -Set~Role~ roles
        +User()
        +User(username, email, password)
    }

    class Role {
        -Integer id
        -ERole name
        +Role()
        +Role(name)
    }

    class ERP {
        -Long id
        -String nom
        -String description
        -String version
        -String logoUrl
        -Set~Connecteur~ connecteurs
    }

    class ERPModule {
        -Long id
        -String nom
        -String description
        -String typeModule
        -String schema
        -String endpoints
        -String configuration
        -Boolean actif
        -LocalDateTime dateCreation
        -LocalDateTime dateModification
        -ERP erp
        -Set~Flux~ fluxSource
        -Set~Flux~ fluxDestination
    }

    class ApplicationOpenSource {
        -Long id
        -String nom
        -String description
        -String version
        -String logoUrl
        -Set~Connecteur~ connecteurs
    }

    class ApplicationOpenSourceModule {
        -Long id
        -String nom
        -String description
        -String typeModule
        -String schema
        -String endpoints
        -String configuration
        -Boolean actif
        -LocalDateTime dateCreation
        -LocalDateTime dateModification
        -ApplicationOpenSource applicationOpenSource
        -Set~Flux~ fluxSource
        -Set~Flux~ fluxDestination
    }

    class Connecteur {
        -Long id
        -String nom
        -TypeConnecteur type
        -String configuration
        -String statut
        -String urlEndpoint
        -String protocole
        -String authentification
        -String credentials
        -Integer timeout
        -Integer maxRetries
        -Boolean actif
        -Date dateCreation
        -Date dateModification
        -String versionConnecteur
        -ApplicationOpenSource applicationOpenSource
        -ERP erp
        -Set~Flux~ fluxSource
        -Set~Flux~ fluxDestination
    }

    class Flux {
        -Long idFlux
        -String nomFlux
        -String typeFlux
        -Date dateCreation
        -StatutFlux statut
        -boolean archived
        -boolean validated
        -boolean cancelled
        -String modifiedBy
        -GenerateurFlux generateurFlux
        -ERPModule sourceErpModule
        -ApplicationOpenSourceModule sourceAppModule
        -ERPModule destinationErpModule
        -ApplicationOpenSourceModule destinationAppModule
        -Connecteur sourceConnecteur
        -Connecteur destinationConnecteur
        -String transformationConfig
        -Set~Notification~ notifications
        -Set~Log~ logs
        -Set~GestionErreur~ erreurs
    }

    class GenerateurFlux {
        -Long idGenerateur
        -String nom
        -String description
        -String source
        -String destination
        -String format
        -Date dateCreation
        -User utilisateur
        -Set~Flux~ flux
    }

    class Notification {
        -Long idNotification
        -String titre
        -String message
        -TypeNotification type
        -Date dateEnvoi
        -String statut
        -String source
        -Webhook webhook
        -Flux flux
    }

    class Log {
        -Long idLog
        -Date dateHeure
        -NiveauLog niveau
        -String message
        -String source
        -Flux flux
    }

    class GestionErreur {
        -Long idErreur
        -String codeErreur
        -String description
        -Date dateDetection
        -String fluxConcerne
        -String utilisateurResponsable
        -Flux flux
    }

    class Webhook {
        -Long idWebhook
        -String url
        -String methode
        -String headers
        -String corps
    }

    class NewsletterSubscriber {
        -Long id
        -String email
    }

    %% Enums
    class ERole {
        <<enumeration>>
        ROLE_USER
        ROLE_ADMIN
    }

    class TypeConnecteur {
        <<enumeration>>
        SAP_RFC
        SAP_ODATA
        ORACLE_ERP
        MICROSOFT_DYNAMICS
        SAGE
        ODOO_REST
        ERP_NEXT
        APACHE_OFBIZ
        COMPIERE
        ADEMPIERE
        REST_API
        SOAP_WEB_SERVICE
        FTP_SFTP
        DATABASE
        MESSAGE_QUEUE
        EDI
        CSV_IMPORT
        EXCEL_IMPORT
        JSON_API
        XML_API
    }

    class TypeNotification {
        <<enumeration>>
        ERREUR
        INFORMATION
        ALERTE
    }

    class StatutFlux {
        <<enumeration>>
        EN_ATTENTE
        EN_COURS
        SUCCES
        ERREUR
        TERMINE
        ECHEC
        ARCHIVE
    }

    class NiveauLog {
        <<enumeration>>
        INFO
        WARN
        ERROR
    }

    class TypeService {
        <<enumeration>>
        TRAITEMENT
        INTEGRATION
        NOTIFICATION
    }

    %% Services
    class IntegrationService {
        -FluxRepository fluxRepository
        -ERPModuleRepository erpModuleRepository
        -ApplicationOpenSourceModuleRepository appModuleRepository
        -ConnecteurService connecteurService
        -DataTransformationService transformationService
        -LogServiceImpl logService
        +executeFlux(fluxId) IntegrationResult
        -validateFlux(flux)
        -determineSource(flux) ModuleInfo
        -determineDestination(flux) ModuleInfo
        -extractData(sourceInfo, connecteur) List~Map~
        -insertData(destinationInfo, connecteur, data) IntegrationResult
        -updateFluxStatus(flux, result)
        -logIntegration(flux, result)
    }

    class IUserService {
        <<interface>>
        +saveUser(user) User
        +getAllUsers() List~User~
        +getUserById(id) User
        +deleteUser(id)
        +countAllUsers() long
    }

    class UserServiceImpl {
        -UserRepository userRepository
        +saveUser(user) User
        +getAllUsers() List~User~
        +getUserById(id) User
        +deleteUser(id)
        +countAllUsers() long
    }

    class IFluxService {
        <<interface>>
        +saveFlux(flux) Flux
        +getAllFlux() List~Flux~
        +getFluxById(id) Flux
        +deleteFlux(id)
    }

    class FluxServiceImpl {
        -FluxRepository fluxRepository
        +saveFlux(flux) Flux
        +getAllFlux() List~Flux~
        +getFluxById(id) Flux
        +deleteFlux(id)
        +archiveFlux(id, adminName)
        +validateFlux(id, adminName)
        +cancelFlux(id, adminName)
        +startFlux(id, adminName)
        +updateFlux(id, fluxDetails) Flux
        +countAllFlux() long
    }

    %% Contrôleurs
    class AuthController {
        -AuthenticationManager authenticationManager
        -UserRepository userRepository
        -RoleRepository roleRepository
        -PasswordEncoder encoder
        -JwtUtils jwtUtils
        +authenticateUser(loginRequest) ResponseEntity
        +registerUser(signUpRequest) ResponseEntity
    }

    class FluxController {
        -FluxServiceImpl fluxService
        -IntegrationService integrationService
        +getAll() List~Flux~
        +createFlux(flux) Flux
        +getFluxById(id) Flux
        +updateFlux(id, fluxDetails) Flux
        +deleteFlux(id)
        +archiveFlux(id, adminName)
        +validateFlux(id, adminName)
        +cancelFlux(id, adminName)
        +startFlux(id, adminName)
        +executeFlux(id) ResponseEntity
        +getFluxStatus(id) ResponseEntity
        +testFluxConnection(id) ResponseEntity
    }

    class ERPController {
        -ERPServiceImpl erpService
        +saveERP(erp) ERP
        +getAllERPs() List~ERP~
        +getERPById(id) ERP
        +deleteERP(id)
        +updateERP(id, erpDetails) ERP
        +countAllErps() long
    }

    %% Sécurité
    class WebSecurityConfig {
        -UserDetailsServiceImpl userDetailsService
        -AuthEntryPointJwt unauthorizedHandler
        +authenticationJwtTokenFilter() AuthTokenFilter
        +authenticationProvider() DaoAuthenticationProvider
        +authenticationManager(authConfig) AuthenticationManager
        +passwordEncoder() PasswordEncoder
        +filterChain(http) SecurityFilterChain
        +corsConfigurationSource() CorsConfigurationSource
    }

    class JwtUtils {
        -String jwtSecret
        -int jwtExpirationMs
        +generateJwtToken(authentication) String
        +getUserNameFromJwtToken(token) String
        +validateJwtToken(authToken) boolean
        -key() Key
    }

    %% Relations entre entités
    User ||--o{ Role : "many-to-many"
    User ||--o{ GenerateurFlux : "creates"
    
    ERP ||--o{ ERPModule : "contains"
    ERP ||--o{ Connecteur : "has"
    
    ApplicationOpenSource ||--o{ ApplicationOpenSourceModule : "contains"
    ApplicationOpenSource ||--o{ Connecteur : "has"
    
    ERPModule ||--o{ Flux : "source"
    ERPModule ||--o{ Flux : "destination"
    
    ApplicationOpenSourceModule ||--o{ Flux : "source"
    ApplicationOpenSourceModule ||--o{ Flux : "destination"
    
    Connecteur ||--o{ Flux : "source"
    Connecteur ||--o{ Flux : "destination"
    
    GenerateurFlux ||--o{ Flux : "generates"
    
    Flux ||--o{ Notification : "triggers"
    Flux ||--o{ Log : "generates"
    Flux ||--o{ GestionErreur : "has"
    
    Notification ||--|| Webhook : "uses"
    
    Role }o--|| ERole : "type"
    Connecteur }o--|| TypeConnecteur : "type"
    Notification }o--|| TypeNotification : "type"
    Flux }o--|| StatutFlux : "status"
    Log }o--|| NiveauLog : "level"
    
    %% Relations services
    UserServiceImpl ..|> IUserService : implements
    FluxServiceImpl ..|> IFluxService : implements
    
    AuthController --> UserRepository : uses
    AuthController --> RoleRepository : uses
    AuthController --> JwtUtils : uses
    
    FluxController --> FluxServiceImpl : uses
    FluxController --> IntegrationService : uses
    
    ERPController --> ERPServiceImpl : uses
    
    IntegrationService --> FluxRepository : uses
    IntegrationService --> ERPModuleRepository : uses
    IntegrationService --> ApplicationOpenSourceModuleRepository : uses
    IntegrationService --> ConnecteurService : uses
    IntegrationService --> DataTransformationService : uses
    IntegrationService --> LogServiceImpl : uses
    
    UserServiceImpl --> UserRepository : uses
    FluxServiceImpl --> FluxRepository : uses
    
    WebSecurityConfig --> UserDetailsServiceImpl : uses
    WebSecurityConfig --> AuthEntryPointJwt : uses
    WebSecurityConfig --> JwtUtils : uses
```

## Comment utiliser ce diagramme

### 1. **Mermaid Live Editor** (Recommandé)
- Allez sur https://mermaid.live/
- Copiez le code Mermaid ci-dessus
- Collez-le dans l'éditeur
- Le diagramme sera généré automatiquement

### 2. **GitHub**
- Créez un fichier `.md` dans votre repository
- Copiez le contenu de ce fichier
- GitHub affichera automatiquement le diagramme

### 3. **VS Code**
- Installez l'extension "Mermaid Preview"
- Ouvrez ce fichier `.md`
- Utilisez la commande "Mermaid Preview"

### 4. **Notion ou Obsidian**
- Copiez le code Mermaid
- Collez-le dans un bloc de code avec le langage "mermaid"

## Résumé de l'Architecture

Votre projet est un **middleware d'intégration ERP** avec l'architecture suivante :

### **Couches principales :**

1. **Modèles (Entités JPA)** : 
   - Gestion des utilisateurs et rôles
   - ERP et modules ERP
   - Applications open source et leurs modules
   - Connecteurs pour l'intégration
   - Flux de données avec statuts
   - Notifications, logs et gestion d'erreurs

2. **Services** :
   - `IntegrationService` : Service principal d'orchestration des flux
   - Services CRUD pour chaque entité
   - Services de transformation de données

3. **Contrôleurs REST** :
   - `AuthController` : Authentification JWT
   - `FluxController` : Gestion des flux d'intégration
   - `ERPController` : Gestion des ERP
   - Autres contrôleurs pour les différentes entités

4. **Sécurité** :
   - Configuration Spring Security
   - JWT pour l'authentification
   - Gestion des rôles (USER/ADMIN)

### **Fonctionnalités clés :**

- **Intégration multi-ERP** : Support des ERP commerciaux et open source
- **Connecteurs flexibles** : Support de multiples protocoles (REST, SOAP, FTP, etc.)
- **Gestion des flux** : Création, validation, exécution et monitoring des flux
- **Transformation de données** : Configuration flexible des transformations
- **Monitoring** : Logs, notifications et gestion d'erreurs
- **Sécurité** : Authentification JWT avec gestion des rôles

