# 🚀 Comment Fonctionne l'Application - Guide Complet

## 📋 **VUE D'ENSEMBLE DE L'APPLICATION**

Votre application est un **Middleware d'Intégration ERP** qui permet de connecter différents systèmes ERP avec des applications open-source.

### **🎯 Objectif Principal**
- **Connecter** des ERP (SAP, Oracle, Dynamics) avec des applications (Odoo, ERPNext, PrestaShop)
- **Transformer** les données entre les systèmes
- **Automatiser** les flux de données
- **Gérer** les erreurs et les logs

## 👥 **SYSTÈME DE RÔLES ET PERMISSIONS**

### **🔐 Rôles Disponibles**
```java
public enum ERole {
  ROLE_USER,    // Utilisateur standard
  ROLE_ADMIN    // Administrateur
}
```

### **⚠️ PROBLÈME ACTUEL : SÉCURITÉ DÉSACTIVÉE**

**ATTENTION !** Actuellement, **TOUS les endpoints sont accessibles sans authentification** :

```java
// Dans WebSecurityConfig.java
.requestMatchers("/api/**").permitAll()  // ❌ TOUT EST PERMIS !
```

### **✅ CE QUE L'ADMIN PEUT FAIRE (Actuellement)**

**OUI, l'admin peut ajouter des connecteurs** car :

1. **Tous les endpoints sont ouverts** (`/api/**` permitAll)
2. **Pas de vérification de rôle** sur les endpoints de connecteurs
3. **N'importe qui peut** créer, modifier, supprimer des connecteurs

### **🔧 ENDPOINTS DISPONIBLES POUR LES CONNECTEURS**

```http
POST   /api/connecteurs/add              # Créer un connecteur
GET    /api/connecteurs/all              # Lister tous les connecteurs
GET    /api/connecteurs/{id}             # Récupérer un connecteur
PUT    /api/connecteurs/{id}             # Modifier un connecteur
DELETE /api/connecteurs/delete/{id}      # Supprimer un connecteur
POST   /api/connecteurs/{id}/test        # Tester un connecteur
GET    /api/connecteurs/type/{type}      # Connecteurs par type
GET    /api/connecteurs/active           # Connecteurs actifs
PUT    /api/connecteurs/{id}/activate    # Activer un connecteur
PUT    /api/connecteurs/{id}/deactivate  # Désactiver un connecteur
```

## 🏗️ **ARCHITECTURE DE L'APPLICATION**

### **1. 📊 Modèles (Models)**
```
User                    # Utilisateurs
Role                    # Rôles (USER, ADMIN)
Connecteur             # Connecteurs (FTP, SOAP, REST, etc.)
Flux                   # Flux de données
ERP                    # Systèmes ERP
ERPModule              # Modules ERP
ApplicationOpenSource  # Applications open-source
ApplicationOpenSourceModule # Modules d'applications
```

### **2. 🔌 Types de Connecteurs Supportés**
```java
public enum TypeConnecteur {
    // Connexions génériques
    REST_API,           # API REST
    SOAP,               # Service SOAP
    DATABASE,           # Base de données
    FTP_SFTP,           # FTP/SFTP
    
    // ERP spécifiques
    SAP_ERP,            # SAP ERP
    ORACLE_ERP,         # Oracle ERP
    MICROSOFT_DYNAMICS, # Microsoft Dynamics
    
    // Applications open-source
    ODOO,               # Odoo
    ERP_NEXT,           # ERPNext
    PRESTASHOP,         # PrestaShop
    MAGENTO             # Magento
}
```

### **3. 🔄 Flux de Données**
```
ERP Source → Connecteur → Transformation → Connecteur → Application Destination
```

## 🎮 **FONCTIONNEMENT PRATIQUE**

### **1. 👤 Création d'un Utilisateur Admin**
```http
POST /api/auth/signup
{
  "username": "admin",
  "email": "admin@company.com",
  "password": "admin123",
  "role": ["admin"]
}
```

### **2. 🔌 Création d'un Connecteur FTP**
```http
POST /api/connecteurs/add
{
  "nom": "FTP Customer Export",
  "type": "FTP_SFTP",
  "configuration": "{\"host\":\"ftp.company.com\",\"port\":21,\"username\":\"user\",\"password\":\"pass\"}",
  "timeout": 30000,
  "maxRetries": 3,
  "actif": true
}
```

### **3. 🔄 Création d'un Flux**
```http
POST /api/flux/addflux
{
  "nom": "Export Customers SAP to Odoo",
  "description": "Export des clients SAP vers Odoo",
  "sourceConnecteur": {"id": 1},
  "destinationConnecteur": {"id": 2},
  "transformationConfig": "{\"mappings\":[{\"source\":\"KUNNR\",\"target\":\"name\"}]}"
}
```

### **4. ▶️ Exécution d'un Flux**
```http
POST /api/flux/{id}/execute
```

## 🔧 **SERVICES PRINCIPAUX**

### **1. 🔌 ConnecteurService (Unifié)**
- **CRUD** des connecteurs
- **Connexions réelles** (FTP, SOAP, REST, Database)
- **Test de connexion**
- **Validation** des données

### **2. 🔄 IntegrationService**
- **Exécution** des flux
- **Transformation** des données
- **Gestion** des erreurs
- **Logging** des opérations

### **3. 🔄 DataTransformationService**
- **Mapping** des champs
- **Transformation** des données
- **Validation** des formats
- **Calculs** avec SpEL

## 📝 **EXEMPLE COMPLET D'UTILISATION**

### **Étape 1 : Créer un Admin**
```bash
curl -X POST http://localhost:8080/api/auth/signup \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "email": "admin@company.com", 
    "password": "admin123",
    "role": ["admin"]
  }'
```

### **Étape 2 : Se Connecter**
```bash
curl -X POST http://localhost:8080/api/auth/signin \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "password": "admin123"
  }'
```

### **Étape 3 : Créer un Connecteur SAP**
```bash
curl -X POST http://localhost:8080/api/connecteurs/add \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -d '{
    "nom": "SAP Production",
    "type": "SAP_ERP",
    "configuration": "{\"host\":\"sap.company.com\",\"port\":8000,\"client\":\"100\"}",
    "actif": true
  }'
```

### **Étape 4 : Créer un Connecteur Odoo**
```bash
curl -X POST http://localhost:8080/api/connecteurs/add \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -d '{
    "nom": "Odoo Production",
    "type": "ODOO",
    "configuration": "{\"url\":\"https://odoo.company.com\",\"database\":\"prod\"}",
    "actif": true
  }'
```

### **Étape 5 : Tester les Connecteurs**
```bash
curl -X POST http://localhost:8080/api/connecteurs/1/test \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

## ⚠️ **PROBLÈMES ACTUELS À CORRIGER**

### **1. 🔐 Sécurité Désactivée**
- **Tous les endpoints sont ouverts**
- **Pas de vérification de rôle**
- **N'importe qui peut tout faire**

### **2. 🔧 Solution Recommandée**
```java
// Dans WebSecurityConfig.java - À CORRIGER
.authorizeHttpRequests(auth -> 
    auth.requestMatchers("/api/auth/**").permitAll()
        .requestMatchers("/api/connecteurs/**").hasRole("ADMIN")  // ✅ Admin seulement
        .requestMatchers("/api/flux/**").hasRole("ADMIN")         // ✅ Admin seulement
        .requestMatchers("/api/users/**").hasRole("ADMIN")        // ✅ Admin seulement
        .anyRequest().authenticated()
);
```

### **3. 🛡️ Ajouter la Sécurité aux Endpoints**
```java
// Dans ConnecteurController.java - À AJOUTER
@PostMapping("/add")
@PreAuthorize("hasRole('ADMIN')")
public Connecteur saveConnecteur(@RequestBody Connecteur connecteur) {
    return connecteurService.saveConnecteur(connecteur);
}
```

## 🎯 **RÉPONSE À VOTRE QUESTION**

### **❓ "Est-ce que l'admin peut ajouter des connecteurs ?"**

### **✅ RÉPONSE : OUI, MAIS...**

**Actuellement :**
- ✅ **OUI**, l'admin peut ajouter des connecteurs
- ✅ **OUI**, n'importe qui peut ajouter des connecteurs (problème de sécurité)
- ✅ **OUI**, tous les endpoints fonctionnent

**Problème :**
- ❌ **Pas de sécurité** - tout le monde peut tout faire
- ❌ **Pas de vérification de rôle** sur les endpoints
- ❌ **Configuration de sécurité désactivée**

**Solution :**
- 🔧 **Activer la sécurité** dans `WebSecurityConfig`
- 🔧 **Ajouter `@PreAuthorize`** sur les endpoints sensibles
- 🔧 **Restreindre l'accès** aux admins seulement

## 🚀 **PROCHAINES ÉTAPES RECOMMANDÉES**

1. **🔐 Activer la sécurité** pour les endpoints sensibles
2. **🛡️ Ajouter `@PreAuthorize`** sur les endpoints admin
3. **🧪 Tester** les connexions réelles
4. **📊 Créer** des flux d'intégration
5. **🔄 Exécuter** les flux et vérifier les logs

**Votre application fonctionne, mais elle a besoin de sécurité ! 🔒**
