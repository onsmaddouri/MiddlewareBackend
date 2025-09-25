# 🚀 ERPNext - Modules et Connecteurs

## 📋 Modules ERPNext Principaux

### **Gestion Commerciale**
- **Selling** : Gestion des ventes
- **CRM** : Gestion de la relation client
- **Shopping Cart** : Panier d'achat
- **Website** : Site web

### **Gestion Financière**
- **Accounting** : Comptabilité
- **Banking** : Gestion bancaire
- **Asset Management** : Gestion d'actifs
- **Tax** : Gestion des taxes

### **Gestion des Ressources**
- **Stock** : Gestion des stocks
- **Buying** : Gestion des achats
- **Manufacturing** : Production
- **Quality** : Contrôle qualité

### **Gestion RH**
- **HR** : Ressources humaines
- **Payroll** : Paie
- **Recruitment** : Recrutement
- **Employee Self Service** : Portail employé

### **Gestion Projet**
- **Project** : Gestion de projets
- **Support** : Support client
- **Maintenance** : Maintenance

## 🔌 Connecteurs ERPNext

### **Connecteur REST API**
```json
{
  "type": "ERP_NEXT",
  "urlEndpoint": "https://erpnext.company.com",
  "configuration": {
    "api_key": "your_api_key",
    "api_secret": "your_api_secret",
    "modules": ["Selling", "Buying", "Stock", "Accounting"]
  }
}
```

### **Endpoints Spécifiques**
- `/api/resource/` : API ressources
- `/api/method/` : API méthodes
- `/api/v1/` : API REST v1
- `/api/v2/` : API REST v2

### **Mappings de Données**

#### Clients (Customer)
```json
{
  "mapping": {
    "customer_name": "NAME1",
    "customer_type": "KTOKD",
    "customer_group": "KONDA",
    "territory": "LAND1",
    "email_id": "EMAIL",
    "phone": "TELF1"
  }
}
```

#### Commandes (Sales Order)
```json
{
  "mapping": {
    "customer": "KUNNR",
    "transaction_date": "ERDAT",
    "delivery_date": "VDATU",
    "grand_total": "NETWR",
    "status": "VBELN_STATUS"
  }
}
```

#### Articles (Item)
```json
{
  "mapping": {
    "item_name": "MAKTX",
    "item_code": "MATNR",
    "description": "MAKTG",
    "stock_uom": "MEINS",
    "standard_rate": "NETPR"
  }
}
```


