package com.bezkoder.springjwt.models;

public enum TypeConnecteur {
    // ==================== CONNECTEURS GÉNÉRIQUES ====================
    REST_API("REST API", "RESTful Web Services"),
    SOAP("SOAP Web Service", "SOAP Web Services"),
    DATABASE("Database", "Direct Database Connection"),
    FTP_SFTP("FTP/SFTP", "File Transfer Protocol"),
    
    // ==================== APPLICATIONS OPEN SOURCE ====================
    ODOO("Odoo", "Odoo ERP/CRM"),
    ERPNEXT("ERPNext", "ERPNext Open Source ERP"),
    PRESTASHOP("PrestaShop", "PrestaShop E-commerce"),
    MAGENTO("Magento", "Magento E-commerce"),
    
    // ==================== ERP COMMERCIAUX ====================
    SAP_RFC("SAP RFC", "SAP Remote Function Call"),
    SAP_ODATA("SAP OData", "SAP OData Services"),
    ORACLE_ERP("Oracle ERP", "Oracle Enterprise Resource Planning"),
    MICROSOFT_DYNAMICS("Microsoft Dynamics", "Microsoft Dynamics ERP"),
    SAGE("Sage", "Sage ERP"),
    
    // ==================== AUTRES APPLICATIONS ====================
    APACHE_OFBIZ("Apache OFBiz", "Apache OFBiz Web Services"),
    COMPIERE("Compiere", "Compiere ERP"),
    ADEMPIERE("ADempiere", "ADempiere ERP"),
    
    // ==================== CONNECTEURS SPÉCIALISÉS ====================
    MESSAGE_QUEUE("Message Queue", "Message Queue Systems"),
    EDI("EDI", "Electronic Data Interchange"),
    CSV_IMPORT("CSV Import", "CSV File Import/Export"),
    EXCEL_IMPORT("Excel Import", "Excel File Import/Export"),
    JSON_API("JSON API", "JSON-based API"),
    XML_API("XML API", "XML-based API");
    
    private final String displayName;
    private final String description;
    
    TypeConnecteur(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    public String getDescription() {
        return description;
    }
}

