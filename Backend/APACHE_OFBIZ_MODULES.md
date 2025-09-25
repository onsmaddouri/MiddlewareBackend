# 🚀 Apache OFBiz - Modules et Connecteurs

## 📋 Modules Apache OFBiz Principaux

### **Gestion Commerciale**
- **Order Management** : Gestion des commandes
- **Catalog Management** : Gestion des catalogues
- **Marketing** : Marketing et promotions
- **Ecommerce** : Commerce électronique

### **Gestion Financière**
- **Accounting** : Comptabilité
- **Payment** : Gestion des paiements
- **Budget** : Gestion budgétaire
- **Tax** : Gestion des taxes

### **Gestion des Ressources**
- **Inventory** : Gestion des stocks
- **Manufacturing** : Production
- **Warehouse** : Gestion d'entrepôt
- **Facility** : Gestion des installations

### **Gestion RH**
- **Human Resources** : Ressources humaines
- **Payroll** : Paie
- **Recruitment** : Recrutement
- **Time Management** : Gestion du temps

### **Gestion Projet**
- **Project Management** : Gestion de projets
- **Work Effort** : Gestion des efforts
- **Service Management** : Gestion des services

## 🔌 Connecteurs Apache OFBiz

### **Connecteur Web Services**
```json
{
  "type": "APACHE_OFBIZ",
  "urlEndpoint": "https://ofbiz.company.com/webtools/control",
  "configuration": {
    "service_name": "createCustomer",
    "login": "admin",
    "modules": ["order", "inventory", "accounting"]
  }
}
```

### **Endpoints Spécifiques**
- `/webtools/control/` : Contrôle principal
- `/webtools/control/soap/` : Services SOAP
- `/webtools/control/rest/` : Services REST
- `/webtools/control/xmlrpc/` : Services XML-RPC

### **Mappings de Données**

#### Clients (Party)
```json
{
  "mapping": {
    "partyId": "KUNNR",
    "firstName": "NAME1",
    "lastName": "NAME2",
    "emailAddress": "EMAIL",
    "phoneNumber": "TELF1",
    "address1": "STRAS"
  }
}
```

#### Commandes (OrderHeader)
```json
{
  "mapping": {
    "orderId": "VBELN",
    "orderDate": "ERDAT",
    "grandTotal": "NETWR",
    "statusId": "VBELN_STATUS",
    "currencyUomId": "WAERS"
  }
}
```

#### Articles (Product)
```json
{
  "mapping": {
    "productId": "MATNR",
    "productName": "MAKTX",
    "description": "MAKTG",
    "unitOfMeasureId": "MEINS",
    "listPrice": "NETPR"
  }
}
```


