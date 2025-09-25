# Mapping des Types de Connecteurs

## 📋 Correspondance Enum ↔ Services

### **Connecteurs Génériques (ConnecteurService)**

| Enum Value | ConnecteurService | IntegrationService | Description |
|------------|-------------------|-------------------|-------------|
| `REST_API` | ✅ `REST_API` | ✅ `"REST_API"` | API REST générique |
| `SOAP` | ✅ `SOAP` | ✅ `"SOAP"` | Services SOAP |
| `DATABASE` | ✅ `DATABASE` | ✅ `"DATABASE"` | Connexion base de données |
| `FTP_SFTP` | ✅ `FTP_SFTP` | ✅ `"FTP_SFTP"` | Transfert de fichiers |

### **Applications Open Source (IntegrationService)**

| Enum Value | IntegrationService | Description |
|------------|-------------------|-------------|
| `ODOO` | ✅ `"ODOO"` | Odoo ERP/CRM |
| `ERPNEXT` | ✅ `"ERPNEXT"` | ERPNext Open Source ERP |
| `PRESTASHOP` | ✅ `"PRESTASHOP"` | PrestaShop E-commerce |
| `MAGENTO` | ✅ `"MAGENTO"` | Magento E-commerce |

### **ERP Commerciaux (Futur)**

| Enum Value | Usage | Description |
|------------|-------|-------------|
| `SAP_RFC` | 🔄 Futur | SAP Remote Function Call |
| `SAP_ODATA` | 🔄 Futur | SAP OData Services |
| `ORACLE_ERP` | 🔄 Futur | Oracle Enterprise Resource Planning |
| `MICROSOFT_DYNAMICS` | 🔄 Futur | Microsoft Dynamics ERP |
| `SAGE` | 🔄 Futur | Sage ERP |

### **Autres Applications (Futur)**

| Enum Value | Usage | Description |
|------------|-------|-------------|
| `APACHE_OFBIZ` | 🔄 Futur | Apache OFBiz Web Services |
| `COMPIERE` | 🔄 Futur | Compiere ERP |
| `ADEMPIERE` | 🔄 Futur | ADempiere ERP |

### **Connecteurs Spécialisés (Futur)**

| Enum Value | Usage | Description |
|------------|-------|-------------|
| `MESSAGE_QUEUE` | 🔄 Futur | Message Queue Systems |
| `EDI` | 🔄 Futur | Electronic Data Interchange |
| `CSV_IMPORT` | 🔄 Futur | CSV File Import/Export |
| `EXCEL_IMPORT` | 🔄 Futur | Excel File Import/Export |
| `JSON_API` | 🔄 Futur | JSON-based API |
| `XML_API` | 🔄 Futur | XML-based API |

## 🔧 Utilisation dans le Code

### **ConnecteurService (Switch sur TypeConnecteur)**
```java
switch (connecteur.getType()) {
    case REST_API:
        return extractDataViaREST(connecteur, moduleInfo);
    case SOAP:
        return extractDataViaSOAP(connecteur, moduleInfo);
    case DATABASE:
        return extractDataViaDatabase(connecteur, moduleInfo);
    case FTP_SFTP:
        return extractDataViaFTP(connecteur, moduleInfo);
    default:
        throw new UnsupportedOperationException("Type de connecteur non supporté: " + connecteur.getType());
}
```

### **IntegrationService (Switch sur String)**
```java
// Pour ERP
switch (connectionType) {
    case "REST_API":
        return extractFromERPRest(erpModule, config);
    case "SOAP":
        return extractFromERPSOAP(erpModule, config);
    case "DATABASE":
        return extractFromERPDatabase(erpModule, config);
}

// Pour Applications Open Source
switch (appType) {
    case "ODOO":
        return extractFromOdoo(appModule, config);
    case "ERPNEXT":
        return extractFromERPNext(appModule, config);
    case "PRESTASHOP":
        return extractFromPrestaShop(appModule, config);
    case "MAGENTO":
        return extractFromMagento(appModule, config);
}
```

## 📝 Configuration JSON

### **Connecteur Générique**
```json
{
  "type": "REST_API",
  "configuration": "{\"base_url\":\"https://api.example.com\",\"auth_type\":\"API_KEY\",\"api_key\":\"key\"}"
}
```

### **Module ERP**
```json
{
  "configuration": "{\"connection_type\":\"REST_API\",\"base_url\":\"https://erp.example.com\",\"auth_type\":\"API_KEY\",\"api_key\":\"erp-key\"}"
}
```

### **Module Application Open Source**
```json
{
  "configuration": "{\"app_type\":\"ODOO\",\"base_url\":\"https://odoo.example.com\",\"api_key\":\"odoo-key\",\"model\":\"res.partner\"}"
}
```

## ✅ Statut de Correspondance

- ✅ **Connecteurs Génériques** : Parfaitement alignés
- ✅ **Applications Open Source** : Parfaitement alignés  
- 🔄 **ERP Commerciaux** : Prêts pour implémentation future
- 🔄 **Connecteurs Spécialisés** : Prêts pour implémentation future

## 🚀 Prochaines Étapes

1. **Implémenter les ERP commerciaux** (SAP, Oracle, etc.)
2. **Ajouter les connecteurs spécialisés** (EDI, Message Queue, etc.)
3. **Créer des interfaces spécifiques** pour chaque type
4. **Ajouter des tests unitaires** pour chaque connecteur
