# Dépendances pour l'Intégration Complète

## Dépendances Maven à ajouter dans pom.xml

### 1. Apache Commons Net (pour FTP/SFTP)
```xml
<dependency>
    <groupId>commons-net</groupId>
    <artifactId>commons-net</artifactId>
    <version>3.9.0</version>
</dependency>
```

### 2. JSch (pour SFTP)
```xml
<dependency>
    <groupId>com.jcraft</groupId>
    <artifactId>jsch</artifactId>
    <version>0.1.55</version>
</dependency>
```

### 3. JAX-WS (pour SOAP)
```xml
<dependency>
    <groupId>com.sun.xml.ws</groupId>
    <artifactId>jaxws-rt</artifactId>
    <version>4.0.1</version>
</dependency>
```

### 4. Apache CXF (alternative pour SOAP)
```xml
<dependency>
    <groupId>org.apache.cxf</groupId>
    <artifactId>cxf-spring-boot-starter-jaxws</artifactId>
    <version>4.0.3</version>
</dependency>
```

### 5. WebClient (alternative à RestTemplate)
```xml
<dependency>
    <groupId>org.springframework</groupId>
    <artifactId>spring-webflux</artifactId>
</dependency>
```

### 6. Jackson XML (pour parsing XML)
```xml
<dependency>
    <groupId>com.fasterxml.jackson.dataformat</groupId>
    <artifactId>jackson-dataformat-xml</artifactId>
</dependency>
```

## Configuration des Connecteurs

### Configuration ERP (SAP, Oracle, etc.)
```json
{
  "connection_type": "REST_API",
  "base_url": "https://api.erp.com",
  "auth_type": "API_KEY",
  "api_key": "your-api-key",
  "extract_endpoint": "/api/customers",
  "insert_endpoint": "/api/customers"
}
```

### Configuration Odoo
```json
{
  "app_type": "ODOO",
  "base_url": "https://odoo.example.com",
  "api_key": "your-odoo-api-key",
  "model": "res.partner",
  "fields": "name,email,phone"
}
```

### Configuration ERPNext
```json
{
  "app_type": "ERPNEXT",
  "base_url": "https://erpnext.example.com",
  "api_key": "your-api-key",
  "api_secret": "your-api-secret",
  "doctype": "Customer"
}
```

### Configuration SOAP
```json
{
  "wsdl_url": "https://service.example.com/service?wsdl",
  "service_name": "CustomerService",
  "operation_name": "getCustomers",
  "soap_action": "getCustomers",
  "auth_type": "BASIC",
  "username": "user",
  "password": "pass"
}
```

### Configuration FTP/SFTP
```json
{
  "host": "ftp.example.com",
  "port": 21,
  "username": "user",
  "password": "pass",
  "protocol": "FTP",
  "remote_path": "/data/",
  "file_name": "customers.csv",
  "file_format": "CSV"
}
```

## Exemples d'Utilisation

### 1. Intégration SAP → Odoo
```json
{
  "sourceErpModule": {
    "configuration": "{\"connection_type\":\"REST_API\",\"base_url\":\"https://sap.example.com\",\"auth_type\":\"API_KEY\",\"api_key\":\"sap-key\",\"extract_endpoint\":\"/api/customers\"}"
  },
  "destinationAppModule": {
    "configuration": "{\"app_type\":\"ODOO\",\"base_url\":\"https://odoo.example.com\",\"api_key\":\"odoo-key\",\"model\":\"res.partner\"}"
  },
  "transformationConfig": "{\"mapping\":{\"customer_name\":\"name\",\"customer_email\":\"email\"}}"
}
```

### 2. Intégration ERPNext → PrestaShop
```json
{
  "sourceAppModule": {
    "configuration": "{\"app_type\":\"ERPNEXT\",\"base_url\":\"https://erpnext.example.com\",\"api_key\":\"erpnext-key\",\"doctype\":\"Item\"}"
  },
  "destinationAppModule": {
    "configuration": "{\"app_type\":\"PRESTASHOP\",\"base_url\":\"https://prestashop.example.com\",\"api_key\":\"prestashop-key\",\"resource\":\"products\"}"
  }
}
```

## Tests de Connecteurs

### Test REST API
```bash
curl -X POST http://localhost:8080/api/connecteurs/1/test
```

### Test Database
```bash
curl -X POST http://localhost:8080/api/connecteurs/2/test
```

### Test SOAP
```bash
curl -X POST http://localhost:8080/api/connecteurs/3/test
```

### Test FTP
```bash
curl -X POST http://localhost:8080/api/connecteurs/4/test
```
