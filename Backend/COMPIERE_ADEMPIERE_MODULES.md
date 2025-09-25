# 🚀 Compiere/ADempiere - Modules et Connecteurs

## 📋 Modules Compiere/ADempiere Principaux

### **Gestion Commerciale**
- **Sales Management** : Gestion des ventes
- **Customer Relationship** : Relation client
- **Marketing Campaign** : Campagnes marketing
- **Web Store** : Boutique en ligne

### **Gestion Financière**
- **Financial Management** : Gestion financière
- **Banking** : Gestion bancaire
- **Asset Management** : Gestion d'actifs
- **Tax Management** : Gestion des taxes

### **Gestion des Ressources**
- **Inventory Management** : Gestion des stocks
- **Purchase Management** : Gestion des achats
- **Manufacturing** : Production
- **Quality Management** : Contrôle qualité

### **Gestion RH**
- **Human Resources** : Ressources humaines
- **Payroll** : Paie
- **Recruitment** : Recrutement
- **Time & Attendance** : Présence

### **Gestion Projet**
- **Project Management** : Gestion de projets
- **Service Management** : Gestion des services
- **Maintenance** : Maintenance

## 🔌 Connecteurs Compiere/ADempiere

### **Connecteur Database Direct**
```json
{
  "type": "COMPIERE",
  "urlEndpoint": "jdbc:postgresql://compiere.company.com:5432/compiere",
  "configuration": {
    "database_type": "postgresql",
    "schema": "adempiere",
    "modules": ["sales", "purchase", "inventory", "financial"]
  }
}
```

### **Endpoints Spécifiques**
- `/adempiere/` : Interface web
- `/adempiere/api/` : API REST
- `/adempiere/ws/` : Services web
- `/adempiere/xml/` : Export XML

### **Mappings de Données**

#### Clients (C_BPartner)
```json
{
  "mapping": {
    "Value": "KUNNR",
    "Name": "NAME1",
    "Name2": "NAME2",
    "EMail": "EMAIL",
    "Phone": "TELF1",
    "Address1": "STRAS"
  }
}
```

#### Commandes (C_Order)
```json
{
  "mapping": {
    "DocumentNo": "VBELN",
    "DateOrdered": "ERDAT",
    "GrandTotal": "NETWR",
    "DocStatus": "VBELN_STATUS",
    "C_Currency_ID": "WAERS"
  }
}
```

#### Articles (M_Product)
```json
{
  "mapping": {
    "Value": "MATNR",
    "Name": "MAKTX",
    "Description": "MAKTG",
    "C_UOM_ID": "MEINS",
    "PriceList": "NETPR"
  }
}
```


