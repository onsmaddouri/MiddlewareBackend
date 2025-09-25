# 🚀 Odoo - Modules et Connecteurs

## 📋 Modules Odoo Principaux

### **Gestion Commerciale**
- **Sales** : Gestion des ventes et devis
- **CRM** : Gestion de la relation client
- **Marketing** : Campagnes marketing
- **Website** : Site web e-commerce

### **Gestion Financière**
- **Accounting** : Comptabilité générale
- **Invoicing** : Facturation
- **Banking** : Gestion bancaire
- **Tax** : Gestion des taxes

### **Gestion des Ressources**
- **Inventory** : Gestion des stocks
- **Purchase** : Gestion des achats
- **Manufacturing** : Production
- **Quality** : Contrôle qualité

### **Gestion RH**
- **HR** : Ressources humaines
- **Payroll** : Paie
- **Recruitment** : Recrutement
- **Time Off** : Congés

### **Gestion Projet**
- **Project** : Gestion de projets
- **Timesheet** : Feuilles de temps
- **Helpdesk** : Support client

## 🔌 Connecteurs Odoo

### **Connecteur REST API**
```json
{
  "type": "ODOO_REST",
  "urlEndpoint": "https://odoo.company.com",
  "configuration": {
    "database": "company_prod",
    "api_endpoint": "/xmlrpc/2/object",
    "modules": ["sale", "purchase", "inventory", "accounting"]
  }
}
```

### **Endpoints Spécifiques**
- `/xmlrpc/2/object` : API principale
- `/xmlrpc/2/common` : Authentification
- `/api/v1/sales` : API REST vente
- `/api/v1/purchases` : API REST achats
- `/api/v1/inventory` : API REST stock

### **Mappings de Données**

#### Clients (res.partner)
```json
{
  "mapping": {
    "name": "NAME1",
    "email": "EMAIL",
    "phone": "TELF1",
    "street": "STRAS",
    "city": "ORT01",
    "country_id": "LAND1"
  }
}
```

#### Commandes (sale.order)
```json
{
  "mapping": {
    "partner_id": "KUNNR",
    "date_order": "ERDAT",
    "amount_total": "NETWR",
    "state": "VBELN_STATUS"
  }
}
```

#### Articles (product.product)
```json
{
  "mapping": {
    "name": "MAKTX",
    "default_code": "MATNR",
    "list_price": "NETPR",
    "standard_price": "STPRS"
  }
}
```


