# 🚀 Guide Simple - Middleware d'Intégration

## ✅ **PROJET SIMPLIFIÉ SANS DEVOPS**

Votre projet est maintenant **simple et fonctionnel** avec seulement l'essentiel !

## 🎯 **CE QUI RESTE (L'ESSENTIEL)**

### **1. 🔌 Vraies Connexions**
- ✅ **FTP/SFTP** avec Apache Commons Net et JSch
- ✅ **SOAP** avec JAX-WS
- ✅ **REST API** avec RestTemplate
- ✅ **Base de données** avec JPA/Hibernate

### **2. 📊 Configuration Simple**
- ✅ **Un seul fichier** : `application.properties`
- ✅ **Base de données** MySQL
- ✅ **JWT** pour l'authentification
- ✅ **Email** pour les notifications
- ✅ **CORS** configuré

### **3. 🏗️ Architecture Propre**
- ✅ **ConnecteurService** avec vraies implémentations
- ✅ **IntegrationService** pour orchestrer les flux
- ✅ **DataTransformationService** avec SpEL
- ✅ **Controllers** REST pour l'API

## 🚀 **UTILISATION SIMPLE**

### **1. Lancer l'Application**
```bash
mvn spring-boot:run
```
**L'application démarre sur** : `http://localhost:8080`

### **2. API Disponibles**
- `POST /api/auth/signin` - Connexion
- `POST /api/auth/signup` - Inscription
- `GET /api/connecteurs` - Lister les connecteurs
- `POST /api/connecteurs` - Créer un connecteur
- `POST /api/flux/execute/{id}` - Exécuter un flux

### **3. Configuration des Connecteurs**

#### **Connecteur FTP :**
```json
{
  "nom": "FTP Customer Export",
  "type": "FTP_SFTP",
  "configuration": "{
    \"protocol\": \"FTP\",
    \"host\": \"ftp.company.com\",
    \"port\": 21,
    \"username\": \"ftp_user\",
    \"password\": \"ftp_password\",
    \"remote_path\": \"/data/export\",
    \"file_name\": \"customers.csv\",
    \"file_format\": \"CSV\"
  }"
}
```

#### **Connecteur SOAP :**
```json
{
  "nom": "SOAP Customer Service",
  "type": "SOAP",
  "configuration": "{
    \"wsdl_url\": \"https://service.company.com/service?wsdl\",
    \"service_name\": \"CustomerService\",
    \"operation_name\": \"GetCustomers\",
    \"namespace\": \"http://company.com/services\",
    \"auth_type\": \"BASIC\",
    \"username\": \"soap_user\",
    \"password\": \"soap_password\"
  }"
}
```

#### **Connecteur REST :**
```json
{
  "nom": "REST API Connector",
  "type": "REST_API",
  "configuration": "{
    \"base_url\": \"https://api.company.com\",
    \"extract_endpoint\": \"/api/customers\",
    \"insert_endpoint\": \"/api/customers\",
    \"auth_type\": \"API_KEY\",
    \"api_key\": \"your_api_key\"
  }"
}
```

## 🔧 **CONFIGURATION**

### **Base de Données**
```properties
# Dans application.properties
spring.datasource.url=jdbc:mysql://localhost:3306/Middleware
spring.datasource.username=root
spring.datasource.password=
```

### **JWT**
```properties
# Dans application.properties
bezkoder.app.jwtSecret= =================Middleware======================
bezkoder.app.jwtExpirationMs=86400000
```

### **Email**
```properties
# Dans application.properties
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=onsmaddouri23@gmail.com
spring.mail.password=hznd vvoy bbxk dleu
```

## 📝 **EXEMPLE D'UTILISATION**

### **1. Créer un Connecteur FTP**
```bash
curl -X POST http://localhost:8080/api/connecteurs \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -d '{
    "nom": "FTP Customer Export",
    "type": "FTP_SFTP",
    "configuration": "{\"protocol\":\"FTP\",\"host\":\"ftp.company.com\",\"port\":21,\"username\":\"ftp_user\",\"password\":\"ftp_password\",\"remote_path\":\"/data/export\",\"file_name\":\"customers.csv\",\"file_format\":\"CSV\"}"
  }'
```

### **2. Créer un Flux d'Intégration**
```bash
curl -X POST http://localhost:8080/api/flux \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -d '{
    "nomFlux": "Customer Integration",
    "description": "Intégration des clients depuis FTP vers Odoo",
    "sourceConnecteurId": 1,
    "destinationConnecteurId": 2,
    "transformationConfig": "{\"rules\":[{\"field\":\"name\",\"operation\":\"copy\",\"target_field\":\"name\"},{\"field\":\"email\",\"operation\":\"copy\",\"target_field\":\"email\"}]}"
  }'
```

### **3. Exécuter le Flux**
```bash
curl -X POST http://localhost:8080/api/flux/execute/1 \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

## 🎯 **FONCTIONNALITÉS DISPONIBLES**

### **✅ Connecteurs Supportés**
- **FTP** - Téléchargement/upload de fichiers
- **SFTP** - Transfert sécurisé de fichiers
- **SOAP** - Appels de services web SOAP
- **REST API** - Appels d'API REST
- **Base de données** - Connexion directe aux bases

### **✅ Transformations de Données**
- **Mapping** de champs
- **Formatage** de dates
- **Calculs** avec SpEL
- **Validation** des données
- **Filtrage** conditionnel

### **✅ Gestion des Flux**
- **Exécution** manuelle des flux
- **Suivi** du statut
- **Gestion** des erreurs
- **Logs** d'intégration

## 🚨 **IMPORTANT**

### **1. Base de Données**
- Créez la base de données `Middleware` dans MySQL
- L'application créera automatiquement les tables

### **2. Authentification**
- Utilisez `/api/auth/signup` pour créer un compte
- Utilisez `/api/auth/signin` pour obtenir un token JWT
- Incluez le token dans l'header `Authorization: Bearer TOKEN`

### **3. Connecteurs**
- Configurez vos connecteurs avec les vraies informations
- Testez les connexions avant de créer les flux

## 🎉 **RÉSULTAT FINAL**

**Votre middleware est maintenant :**
- ✅ **Simple** à utiliser et maintenir
- ✅ **Fonctionnel** avec de vraies connexions
- ✅ **Sécurisé** avec JWT
- ✅ **Flexible** avec configuration JSON
- ✅ **Prêt** pour l'intégration réelle

**Plus de complexité DevOps - juste l'essentiel pour intégrer vos systèmes ! 🚀**
