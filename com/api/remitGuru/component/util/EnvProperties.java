/*
 * @(#)EnvProperties.java	01-Jan-2012
 *
 * Copyright 2012. All Rights Reserved.
 *
 * This software is the proprietary information of Avenue.
 * Use is subject to license terms.
 *
 */

package com.api.remitGuru.component.util;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.ResourceBundle;
import java.util.concurrent.TimeUnit;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

import com.api.remitGuru.component.environment.Constants;

/**
 * <BR> Used for retrieving the common properties for the project.
 * <BR> Retrieves data from an properties file -- remit.properties.
 * <BR>
 * <BR> This keeps the classes decoupled from the environment settings,
 *      for porting accross environments.
 * <BR>
 * @author		********
 * @version 	1.00, 01-Jan-2012
 */

public class EnvProperties {

	/*
     * Constructors
     */
	private EnvProperties () {
    }
	
	static SystemEnvProperties systemEnvProperties = new SystemEnvProperties();
//	static Document doc;
//	static Document XMLdocument;
	
	private static final String GLOBAL_REMIT_XML = "globalremit.xml";
	private static CustomMultiKeyMap<String, String, String>  remitXMLMap = new CustomMultiKeyMap<>();
	
	static String reloadGroupIdFlag ;
	static String reloadGroupId;
	
	static String reloadLocale;
	static ResourceBundle rb;		
	
//	static HashMap<String, Document> map = new HashMap<String, Document>();
	public static HashMap<String, List<String>> globalProps 	= new HashMap<String, List<String>>();
	
	static List<String> tempProps = null;
	
	static HashMap<String, ResourceBundle> locale_map = new HashMap<String, ResourceBundle>();
	
	static HashMap<String, String> propertiesMapFileWise = new HashMap<String, String>(); 
	public static Properties remitProperties = new Properties();  //AppInitializer
//	static HashMap<String, String> propertiesMap = new HashMap<String, String>(); 
//	static long lastModTime = 0;
	
	static long lastModTimeFileWise = 0;
	static HashMap<String, Long> timestampMapFileWise = new HashMap<String, Long>();
	
	static {
		initialise(Constants.configFilePath + GLOBAL_REMIT_XML, GLOBAL_REMIT_XML);
		
		System.out.println("***** WEB_NAME : " + EnvProperties.getValue("WEB_NAME"));
	}

	public static void initialise(final String filePath, final String masterKey) {

		System.out.println("******************Initialise Env Properties**************");
		System.out.println("***** configFilePath I : " + Constants.configFilePath + " - " + masterKey);
		System.out.println("***** enabledLogs I : " + Constants.enabledLogs);

		try (FileInputStream file = new FileInputStream(filePath)) {
			InputSource source = new InputSource(file);

			DocumentBuilderFactory dbf = RGUtil.getDocumentBuilderFactory();
			DocumentBuilder parser = dbf.newDocumentBuilder();
			Document xmlDocument = parser.parse(source);

			xmlDocument.getDocumentElement().normalize();

			Element root = xmlDocument.getDocumentElement();
			NodeList nodeList = root.getChildNodes();

			for (int i = 0; i < nodeList.getLength(); i++) {
				Node node = nodeList.item(i);

				if (node.getNodeType() == Node.ELEMENT_NODE) {
					// System.out.println("Key: " + node.getNodeName() + " | Value: " + node.getTextContent().trim());
					remitXMLMap.put(masterKey, node.getNodeName(), node.getTextContent().trim());
				}
			}

		} catch (Exception e) {
			System.out.println("******************Error In Fetch Properties**************\n" + filePath + " | " + masterKey + "\n" + e.getMessage());
		}
	}
	
	/************************************************
	 * <br> Function Name: getValue(String strName,String groupId)
	 * <br> param  : strName
	 * <br> return : String
	 * <br> Description: gets the value for given attribute from xml file
	 ******************************************/
	
	public static String getValue(String strName, String groupId) 
	{
		if(groupId==null || groupId.equalsIgnoreCase("null") || groupId.equals(""))
		{
			Logger.log("INFO EnvProperties.java groupId is NULL NodeNme = " + strName, "EnvProperties.java", "EnvProperties", null, Logger.INFO, groupId);
			return getValue(strName);			
		}
		else
		{
			if(checkGroupId(groupId))
				groupId = groupId.toLowerCase();
			else
			{
				Logger.log("Error EnvProperties.java Not a valid groupId = " + groupId + " for strNme = " + strName, "EnvProperties.java", "EnvProperties", null, Logger.CRITICAL, groupId);
				return null;
			}
		}
	
		// First preference to system Env (Injected through secret store/keyVault)
		if (systemEnvProperties.isPropertyFound(groupId +"_"+ strName)) {
			return systemEnvProperties.getSystemProperty(groupId +"_"+ strName);
		}
		
		final String groupRemitXML =  groupId + "remit.xml";
		if (remitXMLMap.containsFirstKey(groupRemitXML)) {
			if (reloadGroupId != null && reloadGroupId.toLowerCase().equals(groupId)) {
				initialise(Constants.configFilePath + groupRemitXML, groupRemitXML);
				reloadGroupId = "";
			}
		} else {
			initialise(Constants.configFilePath + groupRemitXML, groupRemitXML);
		}

		String str = null;
		if (remitXMLMap != null && !remitXMLMap.isEmpty() && remitXMLMap.containsKeys(groupRemitXML, strName)) {
			str = remitXMLMap.get(groupRemitXML, strName);
		} else {
			Logger.log("INFO EnvProperties.java XML or TAG not Found  " + groupId + "remit.xml , NodeNme = " + strName, "EnvProperties.java", "EnvProperties", null, Logger.INFO, groupId);
		}
		
		return str;
	}

	/************************************************
	 * <br> Function Name: getValue
	 * <br> param  : strName
	 * <br> return : String
	 * <br> Description: gets the value for given attribute from xml file
	 ******************************************/

	public static String getValue(String strName) {
		// First preference to system Env (Injected through secret store/keyVault)
		if (systemEnvProperties.isPropertyFound(strName)) {
			return systemEnvProperties.getSystemProperty(strName);
		}
		
		// Only one element will be returned.
		String str = null;
		try
		{
			//System.out.println("In GetValue ... " + strName);
			if (remitXMLMap == null || remitXMLMap.isEmpty()) {
				initialise(Constants.configFilePath + GLOBAL_REMIT_XML, GLOBAL_REMIT_XML);
			}

			str = remitXMLMap.get(GLOBAL_REMIT_XML, strName);
			//System.out.println("In GetValue ... strName = " + strName + " Value : " + str);
		}
		catch (Exception e)
		{
			str = null;	
			Logger.log("In getValue(): Node not found in globalremit.xml for "+strName, "EnvProperties.java", "MissingNode", e, Logger.CRITICAL);
		}

		return (str != null ? str.trim() : str);
	}

	/**********************************************************************************************
	 * Method Description: This method reads the property file and return the value of
	 * the given property.
	 * Method List: Properties#getProperty(java.lang.String)
	 * Created Date: 01-Jan-2012
	 * Created By:  
	 * Version:	1.00
	 *********************************************************************************************/
	
	public static String getPropertyValue(String propName) {
		// First preference to system Env (Injected through secret store/keyVault)
		if (systemEnvProperties.isPropertyFound(propName)) {
			return systemEnvProperties.getSystemProperty(propName);
		}

		if (remitProperties != null && !remitProperties.isEmpty()) {
			if(remitProperties.containsKey(propName)) return remitProperties.getProperty(propName);
			else return "";
		} else {
			Path propertyFilePath = Paths.get(Constants.configFilePath + "remit.properties");
			try (FileInputStream fileInputStream = new FileInputStream(propertyFilePath.toFile())) {
				remitProperties.load(fileInputStream);
				 Constants.enabledLogs = remitProperties.getProperty("loglevel");
				 System.out.println("***** enabledLogs : " + Constants.enabledLogs + " : " + propName);
			} catch (IOException ioe) {
				System.out.println("Error in getPropertyValue : loading file " + ioe.getMessage());
				return null;
			}
			return remitProperties.getProperty(propName);
		}
	}
	
	/**********************************************************************************************
	 * Method Description: This method reads the given property file and return the value of
	 * the given property.
	 * Method List: Properties#getProperty(java.lang.String, java.lang.String)
	 * Created Date: 01-Jan-2012
	 * Created By:  
	 * Version:	1.00
	 *********************************************************************************************/
	
	public static String getPropertyValue(String fileName, String propName)
	{
		Properties props = new Properties();
		String propValue = null;

		try
		{
			//Logger.log("in getPropertyValue file : " + fileName + " propNme : " + propName, "EnvProperties.java", "EnvProperties", null, Logger.CONF);
			
			File propertyFile = new File(fileName);
			String strFileName = propertyFile.getName();
			long modTime = propertyFile.lastModified();
			long lastModTimeFileWise = 0;
			if(timestampMapFileWise.get(strFileName+"~lastModified") != null)
				lastModTimeFileWise = timestampMapFileWise.get(strFileName+"~lastModified");
			
			if(modTime != lastModTimeFileWise)
			{
				timestampMapFileWise.put(strFileName+"~lastModified", modTime);
				propertiesMapFileWise.clear();
			}
			if(propertiesMapFileWise.get(strFileName+"~"+propName) != null)
				return propertiesMapFileWise.get(strFileName+"~"+propName);
			
			FileInputStream fis = new FileInputStream(propertyFile);
			props.load(fis);

			if(props.getProperty(propName) != null)
			{
				propValue = props.getProperty(propName);
				propertiesMapFileWise.put(strFileName+"~"+propName, propValue);
			}
			else
				propertiesMapFileWise.put(strFileName+"~"+propName, null);
			
			fis.close();			
			fis = null;
		}
		catch(IOException ioe)
		{
		   System.out.println("Error in getPropertyValue : loading property map file wise " + ioe.getMessage());
		   return null;
		}
		
		props = null;
		
		return propValue;
	}
	
	public static void reloadreloadGroupIdFlag(String reloadGroupIdFlag, String reloadGroupId) 
	{
		EnvProperties.reloadGroupIdFlag	= reloadGroupId; 
		
		if(reloadGroupIdFlag != null && reloadGroupIdFlag.equals("reloadpartner"))
			EnvProperties.reloadGroupId 	= reloadGroupId; 
		
		System.out.println("reloadGroupIdFlag : " + reloadGroupIdFlag + " reloadGroupId : " + reloadGroupId) ;
	}
	
	/*
     * This is used for validation of group Id
     *
     */
	public static boolean checkGroupId(String value) {
		
		boolean isGroupIdProper = true;
		
		String validStr = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ1234567890";
		int strLen = value.length();		
		char charArray[] = value.toCharArray();
		
		if(value.length() > 12)
		{
			return isGroupIdProper = false;
		}
		
		for(int i=0;i<strLen;i++) {
			
			if((validStr.indexOf(charArray[i]))== -1) {
								
				return isGroupIdProper = false;
			}
		}
		
		validStr = null;
	
		return isGroupIdProper;
	}

	//Code For Internationalization
	/************************************************
	 * <br> Function Name: getProperties(String groupId)
	 * <br> param  : strName
	 * <br> return : String
	 * <br> Description: gets the value for given attribute from xml file
	 * 
	 * Methods :
	 * public static String getFieldName(String strName, String locale); 
	 * public static String getPageHeader(String strName, String locale); 
	 * public static String getMessage(String strName, String locale);
     * public static String getMenuPanelMessage(String strName, String locale);
     * 
     * public static String getErrorMessage(String strName, String locale); 
     * public static String getErrorMessage(String strName, String paramName, String paramValue, String locale); 
	 * public static String getErrorMessage(String strName, Map<String, ?> paramValues, String locale);
	 ******************************************/

	public static void getLocaleProperties(String fileName, Locale locale)
	{
		try 
		{	
			Logger.log("in getLocaleProperties Reading locale file : " + fileName + " locale : " + locale, "EnvProperties.java", "EnvProperties", null, Logger.INFO);
			File file = new File(Constants.configFilePath + "messages");   
			URL[] urls = {file.toURI().toURL()};   
			ClassLoader loader = new URLClassLoader(urls);   
			rb = ResourceBundle.getBundle(fileName, locale, loader);  

			//rb		= ResourceBundle.getBundle(Constants.configFilePath + "messages\\" + fileName, locale);
		}
		catch (Throwable t) 
		{
			Logger.log("Error in reading locale file method: getLocaleProperties(fileNme, locale) for fileNme : " + fileName + " locale : " + locale, "EnvProperties.java", "EnvProperties", t, Logger.ERROR);
			rb = null;
		}
	}
	
	/************************************************
	 * <br> Function Name: getFieldName(String strName,String locale)
	 * <br> param  : strName
	 * <br> return : String
	 * <br> Description: gets the value for given attribute from FieldNames locale
	 ******************************************/
	
	public static String getFieldName(String strName, String locale) 
	{
		if(locale == null || locale.equalsIgnoreCase("null") || locale.equals(""))
		{
			Logger.log("INFO getFieldNme EnvProperties.java locale is NULL KeyNme = " + strName, "EnvProperties.java", "EnvProperties", null, Logger.INFO);
			return getFieldName(strName,"en");			
		}
		else if(strName.indexOf("label.") == -1)
		{
			Logger.log("INFO getFieldNme KEY Value without label. locale is : " + locale + " KeyNme = " + strName, "EnvProperties.java", "EnvProperties", null, Logger.INFO);
			return strName;
		}
		else
		{
			if(checkLocale(locale))
				locale = locale.toLowerCase();
			else
			{
				Logger.log("Error getFieldNme EnvProperties.java Not a valid locale = " + locale + " for KeyNme = " + strName, "EnvProperties.java", "EnvProperties", null, Logger.CRITICAL);
				return "";
			}
		}
		
		if(locale_map.containsKey("FieldNames_" + locale))
		{
			if(reloadLocale != null && reloadLocale.equals("FieldNames_" + locale))
			{				
				getLocaleProperties("FieldNames",new Locale(locale));
				if(rb != null)
					locale_map.put("FieldNames_" + locale, rb);

				reloadLocale = "";
			}
			else
			{
				rb	= (ResourceBundle)locale_map.get("FieldNames_" + locale);
			}
		}
		else
		{	
			getLocaleProperties("FieldNames",new Locale(locale));

			if(rb != null)
				locale_map.put("FieldNames_" + locale, rb);
			else
				Logger.log("INFO getFieldNme EnvProperties.java locale_map containsKey not matching locale  :  " + locale + "   rb : " + rb, "EnvProperties.java", "EnvProperties", null, Logger.INFO);
		}

		String str = null;
		
		try
		{
			if(rb != null)
			{
				str = rb.getString(strName);
			}
			else
			{
				str = strName;
				Logger.log("INFO getFieldNme EnvProperties.java KEY not Found  "+ locale + ", strNme = " + strName, "EnvProperties.java", "EnvProperties", null, Logger.INFO);
			}
		}
		catch (Throwable t) 
		{
			Logger.log("Error getFieldNme in reading FieldNmes_ key value for strNme : " + strName + " locale : " + locale, "EnvProperties.java", "EnvProperties", t, Logger.ERROR);
			str = strName;
		}
		
		if(str == null)
			str = strName;
		
		if(str == null)
			str = "";
		
		return str.trim();
	}	
	
	/************************************************
	 * <br> Function Name: getPageHeader(String strName,String locale)
	 * <br> param  : strName
	 * <br> return : String
	 * <br> Description: gets the value for given attribute from PageHeaders locale
	 ******************************************/
	
	public static String getPageHeader(String strName, String locale) 
	{
		if(locale == null || locale.equalsIgnoreCase("null") || locale.equals(""))
		{
			Logger.log("INFO getPageHeader EnvProperties.java locale is NULL KeyNme = " + strName, "EnvProperties.java", "EnvProperties", null, Logger.INFO);
			return getPageHeader(strName,"en");			
		}
		else
		{
			if(checkLocale(locale))
				locale = locale.toLowerCase();
			else
			{
				Logger.log("Error getPageHeader EnvProperties.java Not a valid locale = " + locale + " for KeyNme = " + strName, "EnvProperties.java", "EnvProperties", null, Logger.CRITICAL);
				return "";
			}
		}
	
		if(locale_map.containsKey("PageHeaders_" + locale))
		{
			if(reloadLocale != null && reloadLocale.equals("PageHeaders_" + locale))
			{
				getLocaleProperties("PageHeaders",new Locale(locale));
				if(rb != null)
					locale_map.put("PageHeaders_" + locale, rb);

				reloadLocale = "";
			}
			else
			{
				rb	= (ResourceBundle)locale_map.get("PageHeaders_" + locale);
			}
		}
		else
		{
			getLocaleProperties("PageHeaders",new Locale(locale));

			if(rb != null)
				locale_map.put("PageHeaders_" + locale, rb);
			else
				Logger.log("INFO getPageHeader EnvProperties.java locale_map containsKey not matching locale  :  " + locale + "   rb : " + rb, "EnvProperties.java", "EnvProperties", null, Logger.INFO);
		}

		String str = null;
		
		try
		{
			if(rb != null)
			{
				str = rb.getString(strName);
			}
			else
			{
				str = strName;
				Logger.log("INFO getPageHeader EnvProperties.java KEY not Found  "+ locale + ", strNme = " + strName, "EnvProperties.java", "EnvProperties", null, Logger.INFO);
			}
		}
		catch (Throwable t) 
		{
			Logger.log("Error getPageHeader in reading PageHeaders_ key value for strNme : " + strName + " locale : " + locale, "EnvProperties.java", "EnvProperties", t, Logger.ERROR);
			str = strName;
		}
		
		if(str == null)
			str = strName;
		
		if(str == null)
			str = "";
		
		return str.trim();
	}
	
	/************************************************
	 * <br> Function Name: getMessage(String strName,String locale)
	 * <br> param  : strName
	 * <br> return : String
	 * <br> Description: gets the value for given attribute from Messages locale
	 ******************************************/
	
	public static String getMessage(String strName, String locale) 
	{
		if(locale == null || locale.equalsIgnoreCase("null") || locale.equals(""))
		{
			Logger.log("INFO getMessage EnvProperties.java locale is NULL KeyNme = " + strName, "EnvProperties.java", "EnvProperties", null, Logger.INFO);
			return getMessage(strName,"en");			
		}
		else
		{
			if(checkLocale(locale))
				locale = locale.toLowerCase();
			else
			{
				Logger.log("Error getMessage EnvProperties.java Not a valid locale = " + locale + " for KeyNme = " + strName, "EnvProperties.java", "EnvProperties", null, Logger.CRITICAL);
				return "";
			}
		}
	
		if(locale_map.containsKey("Messages_" + locale))
		{
			if(reloadLocale != null && reloadLocale.equals("Messages_" + locale))
			{
				getLocaleProperties("Messages",new Locale(locale));
				if(rb != null)
					locale_map.put("Messages_" + locale, rb);

				reloadLocale = "";
			}
			else
			{
				rb	= (ResourceBundle)locale_map.get("Messages_" + locale);
			}
		}
		else
		{
			getLocaleProperties("Messages",new Locale(locale));

			if(rb != null)
				locale_map.put("Messages_" + locale, rb);
			else
				Logger.log("INFO getMessage EnvProperties.java locale_map containsKey not matching locale  :  " + locale + "   rb : " + rb, "EnvProperties.java", "EnvProperties", null, Logger.INFO);
		}

		String str = null;
		
		try
		{
			if(rb != null)
			{
				str = rb.getString(strName);
			}
			else
			{
				str = strName;
				Logger.log("INFO getMessage EnvProperties.java KEY not Found  "+ locale + ", strNme = " + strName, "EnvProperties.java", "EnvProperties", null, Logger.INFO);
			}
		}
		catch (Throwable t) 
		{
			Logger.log("Error getMessage in reading Messages_ key value for strNme : " + strName + " locale : " + locale, "EnvProperties.java", "EnvProperties", t, Logger.ERROR);
			str = strName;
		}
		
		if(str == null)
			str = strName;
		
		if(str == null)
			str = "";
		
		return str.trim();
	}
	
	/************************************************
	 * <br> Function Name: getMenuPanelMessage(String strName,String locale)
	 * <br> param  : strName
	 * <br> return : String
	 * <br> Description: gets the value for given attribute from Messages locale
	 ******************************************/
	
	public static String getMenuPanelMessage(String strName, String locale) 
	{
		if(locale == null || locale.equalsIgnoreCase("null") || locale.equals(""))
		{
			Logger.log("INFO getMenuPanelMessage EnvProperties.java locale is NULL KeyNme = " + strName, "EnvProperties.java", "EnvProperties", null, Logger.INFO);
			return getMenuPanelMessage(strName,"en");			
		}
		else
		{
			if(checkLocale(locale))
				locale = locale.toLowerCase();
			else
			{
				Logger.log("Error getMenuPanelMessage EnvProperties.java Not a valid locale = " + locale + " for KeyNme = " + strName, "EnvProperties.java", "EnvProperties", null, Logger.CRITICAL);
				return "";
			}
		}
	
		if(locale_map.containsKey("MenuPanelMessages_" + locale))
		{
			if(reloadLocale != null && reloadLocale.equals("MenuPanelMessages_" + locale))
			{
				getLocaleProperties("MenuPanelMessages",new Locale(locale));
				if(rb != null)
					locale_map.put("MenuPanelMessages_" + locale, rb);

				reloadLocale = "";
			}
			else
			{
				rb	= (ResourceBundle)locale_map.get("MenuPanelMessages_" + locale);
			}
		}
		else
		{
			getLocaleProperties("MenuPanelMessages",new Locale(locale));

			if(rb != null)
				locale_map.put("MenuPanelMessages_" + locale, rb);
			else
				Logger.log("INFO getMenuPanelMessage EnvProperties.java locale_map containsKey not matching locale  :  " + locale + "   rb : " + rb, "EnvProperties.java", "EnvProperties", null, Logger.INFO);
		}

		String str = null;
		
		try
		{
			if(rb != null)
			{
				str = rb.getString(strName);
			}
			else
			{
				str = strName;
				Logger.log("INFO getMenuPanelMessage EnvProperties.java KEY not Found  "+ locale + ", strNme = " + strName, "EnvProperties.java", "EnvProperties", null, Logger.INFO);
			}
		}
		catch (Throwable t) 
		{
			Logger.log("Error getMenuPanelMessage in reading Messages_ key value for strNme : " + strName + " locale : " + locale, "EnvProperties.java", "EnvProperties", t, Logger.ERROR);
			str = strName;
		}
		
		if(str == null)
			str = strName;
		
		if(str == null)
			str = "";
		
		return str.trim();
	}
	
	
	/************************************************
	 * <br> Function Name: getErrorMessage(String strName,String locale)
	 * <br> param  : strName
	 * <br> return : String
	 * <br> Description: gets the value for given attribute from ErrorMessages locale
	 ******************************************/
	
	public static String getErrorMessage(String strName, String locale) 
	{
		if(locale == null || locale.equalsIgnoreCase("null") || locale.equals(""))
		{
			Logger.log("INFO getErrorMessage2 EnvProperties.java locale is NULL KeyNme = " + strName, "EnvProperties.java", "EnvProperties", null, Logger.INFO);
			return getErrorMessage(strName,"en");			
		}
		else
		{
			if(checkLocale(locale))
				locale = locale.toLowerCase();
			else
			{
				Logger.log("Error getErrorMessage2 EnvProperties.java Not a valid locale = " + locale + " for KeyNme = " + strName, "EnvProperties.java", "EnvProperties", null, Logger.CRITICAL);
				return "";
			}
		}
	
		if(locale_map.containsKey("ErrorMessages_" + locale))
		{
			if(reloadLocale != null && reloadLocale.equals("ErrorMessages_" + locale))
			{
				getLocaleProperties("ErrorMessages",new Locale(locale));
				if(rb != null)
					locale_map.put("ErrorMessages_" + locale, rb);

				reloadLocale = "";
			}
			else
			{
				rb	= (ResourceBundle)locale_map.get("ErrorMessages_" + locale);
			}
		}
		else
		{
			getLocaleProperties("ErrorMessages",new Locale(locale));

			if(rb != null)
				locale_map.put("ErrorMessages_" + locale, rb);
			else
				Logger.log("INFO getErrorMessage2 EnvProperties.java locale_map containsKey not matching locale  :  " + locale + "   rb : " + rb, "EnvProperties.java", "EnvProperties", null, Logger.INFO);
		}

		String str = null;
		
		try
		{
			if(rb != null)
			{
				str = rb.getString(strName);
			}
			else
			{
				str = strName;
				Logger.log("INFO getErrorMessage2 EnvProperties.java KEY not Found  "+ locale + ", strNme = " + strName, "EnvProperties.java", "EnvProperties", null, Logger.INFO);
			}
		}
		catch (Throwable t) 
		{
			Logger.log("Error getErrorMessage2 in reading ErrorMessages_ key value for strNme : " + strName + " locale : " + locale, "EnvProperties.java", "EnvProperties", t, Logger.ERROR);
			str = strName;
		}
		
		if(str == null)
			str = strName;
		
		if(str == null)
			str = "";
		
		return str.trim();
	}	
	
	/************************************************
	 * <br> Function Name: getErrorMessage(String strName, String paramName, String paramValue, String locale)
	 * <br> param  : strName
	 * <br> return : String
	 * <br> Description: gets the value for given attribute from ErrorMessages locale
	 ******************************************/
	
	public static String getErrorMessage(String strName, String paramName, String paramValue, String locale) 
	{
		if(locale == null || locale.equalsIgnoreCase("null") || locale.equals(""))
		{
			Logger.log("INFO getErrorMessage4 EnvProperties.java locale is NULL KeyNme = " + strName, "EnvProperties.java", "EnvProperties", null, Logger.INFO);
			return getErrorMessage(strName,paramName,paramValue,"en");			
		}
		else
		{
			if(checkLocale(locale))
				locale = locale.toLowerCase();
			else
			{
				Logger.log("Error getErrorMessage4 EnvProperties.java Not a valid locale = " + locale + " for KeyNme = " + strName, "EnvProperties.java", "EnvProperties", null, Logger.CRITICAL);
				return "";
			}
		}
	
		if(locale_map.containsKey("ErrorMessages_" + locale))
		{
			if(reloadLocale != null && reloadLocale.equals("ErrorMessages_" +locale))
			{
				getLocaleProperties("ErrorMessages",new Locale(locale));
				if(rb != null)
					locale_map.put("ErrorMessages_" + locale, rb);

				reloadLocale = "";
			}
			else
			{
				rb	= (ResourceBundle)locale_map.get("ErrorMessages_" + locale);
			}
		}
		else
		{
			getLocaleProperties("ErrorMessages",new Locale(locale));

			if(rb != null)
				locale_map.put("ErrorMessages_" + locale, rb);
			else
				Logger.log("INFO getErrorMessage4 EnvProperties.java locale_map containsKey not matching locale  :  " + locale + "   rb : " + rb, "EnvProperties.java", "EnvProperties", null, Logger.INFO);
		}

		String str = null;
		
		try
		{
			if(rb != null)
			{
				str = rb.getString(strName);

				str = TemplateFormatter.renderMessage(str, paramName, paramValue);
			}
			else
			{
				str = strName;
				Logger.log("INFO getErrorMessage4 EnvProperties.java KEY not Found  "+ locale + ", strNme = " + strName, "EnvProperties.java", "EnvProperties", null, Logger.INFO);
			}
		}
		catch (Throwable t) 
		{
			Logger.log("Error getErrorMessage4 in reading ErrorMessages_ key value for strNme : " + strName + " locale : " + locale, "EnvProperties.java", "EnvProperties", t, Logger.ERROR);
			str = strName;
		}
		
		if(str == null)
			str = strName;
		
		if(str == null)
			str = "";
		
		return str.trim();
	}
	
	/************************************************
	 * <br> Function Name: getErrorMessage(String strName, Map<String, ?> paramValues, String locale)
	 * <br> param  : strName
	 * <br> return : String
	 * <br> Description: gets the value for given attribute from ErrorMessages locale
	 ******************************************/
	
	public static String getErrorMessage(String strName, Map<String, ?> paramValues, String locale) 
	{
		if(locale == null || locale.equalsIgnoreCase("null") || locale.equals(""))
		{
			Logger.log("INFO getErrorMessage3 EnvProperties.java locale is NULL KeyNme = " + strName, "EnvProperties.java", "EnvProperties", null, Logger.INFO);
			return getErrorMessage(strName,paramValues,"en");			
		}
		else
		{
			if(checkLocale(locale))
				locale = locale.toLowerCase();
			else
			{
				Logger.log("Error getErrorMessage3 EnvProperties.java Not a valid locale = " + locale + " for KeyNme = " + strName, "EnvProperties.java", "EnvProperties", null, Logger.CRITICAL);
				return "";
			}
		}
	
		if(locale_map.containsKey("ErrorMessages_" + locale))
		{
			if(reloadLocale != null && reloadLocale.equals("ErrorMessages_" +locale))
			{
				getLocaleProperties("ErrorMessages",new Locale(locale));
				if(rb != null)
					locale_map.put("ErrorMessages_" + locale, rb);

				reloadLocale = "";
			}
			else
			{
				rb	= (ResourceBundle)locale_map.get("ErrorMessages_" + locale);
			}
		}
		else
		{
			getLocaleProperties("ErrorMessages",new Locale(locale));

			if(rb != null)
				locale_map.put("ErrorMessages_" + locale, rb);
			else
				Logger.log("INFO getErrorMessage3 EnvProperties.java locale_map containsKey not matching locale  :  " + locale + "   rb : " + rb, "EnvProperties.java", "EnvProperties", null, Logger.INFO);
		}

		String str = null;
		
		try
		{
			if(rb != null)
			{
				str = rb.getString(strName);

				str = TemplateFormatter.renderMessage(str, paramValues);
			}
			else
			{
				str = strName;
				Logger.log("INFO getErrorMessage3 EnvProperties.java KEY not Found  "+ locale + ", strNme = " + strName, "EnvProperties.java", "EnvProperties", null, Logger.INFO);
			}
		}
		catch (Throwable t) 
		{
			Logger.log("Error getErrorMessage3 in reading ErrorMessages_ key value for strNme : " + strName + " locale : " + locale, "EnvProperties.java", "EnvProperties", t, Logger.ERROR);
			str = strName;
		}
		
		if(str == null)
			str = strName;
		
		if(str == null)
			str = "";
		
		return str.trim();
	}
	
	/*
     * This is used for validation of group Id
     *
     */
	public static boolean checkLocale(String locale) {
		
		boolean isLocaleProper = true;
		
		String validStr = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ_";
		int strLen = locale.length();	
		
		if(locale.length() > 12)
		{
			return isLocaleProper = false;
		}
		
		char charArray[] = locale.toCharArray();

		for(int i=0;i<strLen;i++) {
			
			if((validStr.indexOf(charArray[i]))== -1) {
								
				return isLocaleProper = false;
			}
		}
		
		validStr = null;
	
		return isLocaleProper;
	}
	
	public static void reloadreloadLocaleFlag(String reloadGroupIdFlag, String reloadLocale) 
	{
		if(reloadGroupIdFlag != null && reloadGroupIdFlag.equals("reloadpartner"))
			EnvProperties.reloadLocale 	= reloadLocale; 
		
		System.out.println("reloadGroupIdFlag : " + reloadGroupIdFlag + " reloadLocale : " + reloadLocale) ;
	}
	//End Code For Internationalization
	
	
	//Property Form Database
	/**********************************************************************************************
	 * Method Description: This method reads the property and return the value of
	 * the given property based on Default group Id.
	 * Method List: EnvProperties#getPropertyValue(java.lang.String)
	 * Created Date: 01-Jan-2012
	 * Created By:  
	 * Modified By : Pravin More
	 * Modified Date : 14-Dec-2018
	 * Version:	1.00
	 *********************************************************************************************/
	public static String getKeyValue(String propName, String groupId)
	{
		String propValue = null;
		try
		{
			if(globalProps != null && globalProps.size() > 0)
			{
				if(globalProps.containsKey(propName))
				{
					String lsPropAddTime = globalProps.get(propName).get(1);
					
					if(isPropertyExpired(lsPropAddTime,propName,groupId) == false)
						return globalProps.get(propName).get(0);
				}
			}
			
			if(groupId == null || groupId.equals(""))
				groupId 	= EnvProperties.getValue("DEFAULT_GROUPID") == null ? "" : EnvProperties.getValue("DEFAULT_GROUPID");//For Property Master
			
			propValue 		= getKeyValueFromDB(propName, groupId);
			
			if(propValue != null)
			{
				if(propValue.equals(""))
					propValue = null;
				
				//Logger.log("Property fetched from database....", "EnvProperties.java", "EnvProperties", null, Logger.INFO);
			}
		}
		catch(Exception e)
		{
			Logger.log("Error in get Property Value....", "EnvProperties.java", "EnvProperties", e, Logger.CRITICAL, groupId);
		}
		
		if(propValue != null)
		{
			try
			{
				tempProps = new ArrayList<String>();
				tempProps.add(propValue);
				tempProps.add(getCurrentTime());
				globalProps.put(propName, tempProps);
				
				//Logger.log("Property added in Global HashMap...."+propName, "EnvProperties.java", "EnvProperties", null, Logger.INFO);
			}
			catch (Exception e) 
			{
				Logger.log("Error in add value in global HashMap....", "EnvProperties.java", "EnvProperties", e, Logger.CRITICAL, groupId);
			}
		}
		
		return propValue;
	}
	
	/**********************************************************************************************
	 * Method Description: This method reads the property based on groupId and return the value of
	 * the given property.
	 * Method List: PropertyManager#getPropertyValue(java.lang.String, java.lang.String)
	 * Created Date: 14-Dec-2018
	 * Created By: Pravin More 
	 * Version:	1.00
	 *********************************************************************************************/
	
	private static String getKeyValueFromDB(String propName, String groupId)
	{
		String propValue = null;
		boolean isActive = true; 
		try
		{
			if(groupId == null || groupId.trim().equals(""))
				return propValue;
			
			PropertyManager propObj = new PropertyManager();
			propValue = propObj.getPropertyValue(propName, groupId, isActive);
			
		}
		catch(Exception e)
		{
			System.out.println("Error in getKeyValueFromDB : get property value " + e.getMessage());
		}
		
		return propValue;
	}
	
	public static String getCurrentTime()
    {
    	String currentTime = "";
    	try
    	{
    		Date toDayDate = new Date();
    		SimpleDateFormat format = new SimpleDateFormat("HH:mm:ss");
    		currentTime = format.format(toDayDate);
    	}
    	catch (Exception e) 
    	{
			System.out.println("Error in get date" + e.getMessage());
		}
    	return currentTime;
    }
    
    public static boolean isPropertyExpired(String asPropAddTime,String asPropName,String groupId)
    {
    	boolean isExpired = false;
    	try
    	{
    		 SimpleDateFormat lsTimeFormat = new SimpleDateFormat("HH:mm:ss");
    		 Date lsCurrTime = lsTimeFormat.parse(getCurrentTime());
    		 Date lsPropTime = lsTimeFormat.parse(asPropAddTime);
    		 long lsTimediff = lsCurrTime.getTime() - lsPropTime.getTime();
    		 lsTimediff = TimeUnit.MILLISECONDS.toMinutes(lsTimediff);
    		 
    		 
    		 //if(propertyRefreshTime == null || propertyRefreshTime.equals(""))    		 
    		 	 String propertyRefreshTime = getValue("PROPERTY_REFRESH_TIME");
    			 propertyRefreshTime = (propertyRefreshTime == null ? "60" : propertyRefreshTime);
    		 
    		 int refreshTime = Integer.parseInt(propertyRefreshTime);
    		 
    		 if(lsTimediff > refreshTime || lsTimediff < 0)
    		 {
    			 isExpired = true;
    			 Logger.log(asPropName +" Property Expired && Time Difference is : "+ lsTimediff + " minute", "EnvProperties.java", "EnvProperties", null, Logger.INFO, groupId);
    		 }
    		 
    	}
    	catch (Exception e) 
    	{
    		Logger.log("Error in isPropertyExpired...Exception >>", "EnvProperties.java", "EnvProperties", e, Logger.CRITICAL, groupId);
    	}
    	
    	return isExpired;
    }
	//Property From Database 
	
	/*public static Properties appEnvProperties;

    static {

        try {

			appEnvProperties = new Properties();
            InputStream configStream = Class.forName("com.api.remitGuru.component.util.EnvProperties").getResourceAsStream("/config/remit.properties");
            appEnvProperties.load(configStream);
        }
        catch (Exception e) {
            System.out.println("Exception .. "+e);
        }
    }*/

    /**
     * Returns the value for the property from the xml property file.
     *
     */
    /*public static String getValue(String prop) {

		return appEnvProperties.getProperty(prop);
    }*/


    /**
     * Used to print the String representation of this object.
     *
     */
    public String toString () {

        return "This is EnvProperties File -- remit.properties";
    }


    /*
     * This is used for unit testing of this class.
     *
     */

	/*public static void main(String args[]) {

		try{
			String str = EnvProperties.getPropertyValue("project-name");
			System.out.println(str.trim());
			//str = EnvProperties.getValue("BaseURL");
			//System.out.println(str.trim());
			
			EnvProperties.reloadreloadLocaleFlag("reloadpartner", "FieldNames_en") ;
			
			str = EnvProperties.getFieldName("test1","en");
			System.out.println(str.trim());
			
			System.out.println(EnvProperties.getFieldName("test", "en"));
			
			System.out.println(getErrorMessage("constraint.NotBlank.violated","en"));
			
			JBossManagedConnectionPoolStatistics js = new JBossManagedConnectionPoolStatistics();
			System.out.println(" js.getName()   "  +  js.getName());
			
			JBossManagedConnectionPool js1 =  new JBossManagedConnectionPool();
			js1.flush();
		}
		catch(Exception e)
		{
			System.out.println("Exception e :" +e);
		}		
	}*/


}