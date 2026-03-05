/*
 * @(#)SiteValidations.java	05-Mar-2012
 *
 * Copyright 2012 Avenues. All Rights Reserved.
 * 
 * This software is the proprietary information of Avenues.
 * Use is subject to license terms.
 * 
 */
	
package com.api.remitGuru.web.controller;


import java.net.InetAddress;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDate;
import java.time.Period;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Hashtable;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.Vector;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.commons.lang3.StringEscapeUtils;

import com.api.remitGuru.component.util.Base64Coder;
import com.api.remitGuru.component.util.CurrentThreadRequest;
import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RGUtil;
import com.api.remitGuru.component.util.RequestAttributeTypes;
import com.api.remitGuru.component.util.dao.SQLRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * This validation class is responsible for performing server-side validations of the form.
 * This class provides various functions for validating the values entered by the user
 * in the form.  After validating all the values, it prints the list of errors
 * as well as it highlights all the rows of the input fields, whose values
 * are invalid as per the validation rule.
 * 
 * @author		
 * @version 	1.00, 05-Mar-2012
 */


public class SiteValidations {
	
	private String actionMessage 	= null;	
	
	private Hashtable messageParam 	= null;	
	
	/**
	 * The LinkedHashMap will contain the token for each form which is passed
	 */
	private LinkedHashMap<String, String>  token = new LinkedHashMap<String, String>();
	
	/**
	 * This represents row color of the input field whose data is invalid.
	 */
	private String errorRowColor 		= null;
	
	/**
	 * This represents row color of the input field whose data is invalid.
	 */
	private String defaultRowColor 		= null;
	/**
	 * This represents text color of the error messages which will be printed if there
	 * are any errors.
	 */
	private String msgTxtColor 		= null;

	/**
	 * The Hastable will contain the name of the textbox which is passed
	 * as well as the error message for that text box.
	 */
	private LinkedHashMap errorMessages = null;

	/**
	 * This represents the list of the error messages which are to be printed after
	 * validating the form.  
	 */
	private Vector errorVector		= null;
	
	/**
	 * This represents count of number of errors which are encountered after
	 * validating the form.
	 */
	private  int errorCount;
	
	/**
	 * This represents day value which will be validated using isDate function.
	 */
	private  String day				= null;
	
	/**
	 * This represents month value which will be validated using isDate function.
	 * 
	 */
	private  String month			= null;
	
	/**
	 * This represents year value which will be validated using isDate function.
	 * 
	 */
	private  String year			= null;
	
	private  String locale			= null;
	
	/**
	 * To pass data as a map
	 * 
	 */
	private LinkedHashMap messageMap = null;
	
	//Constructor

	/**
	 * @return the locale
	 */
	public String getLocale() {
		return locale;
	}

	/**
	 * @param locale the locale to set
	 */
	public void setLocale(String locale) {
		this.locale = locale;
	}

	/**
	 * This is default constructor of the class
	 *
	 */
	public SiteValidations() {

	}
	
	/**
	 * @return the actionMessage
	 */
	public String getActionMessage() {
		return actionMessage;
	}

	/**
	 * @param actionMessage the actionMessage to set
	 */
	public void setActionMessage(String actionMessage) {
		this.actionMessage = actionMessage;
	}
	
	//Initialize and De-Initialize functions
	
	/**
	 * This method initializes all the class variables
	 *
 	 * @see SiteValidations#deInitializeValidation()
	 */
	public void initializeValidation() {
		
		messageParam		= new Hashtable(); 
		errorMessages 		= new LinkedHashMap();
		messageMap			= new LinkedHashMap();
		errorVector 		= new Vector();
		errorRowColor 		= "#E8E8E8";
		defaultRowColor 	= "#FFFFFF";
		msgTxtColor 		= "#CC0000";
		errorCount 			= 0;
		day					= "";
		month				= "";
		year				= "";
		actionMessage		= null;
		locale				= null;
	}
	
	/**
	 * This method de-initializes all the class variables
	 *
 	 * @see SiteValidations#initializeValidation()
	 */
	public void deInitializeValidation() {
	
		messageParam		= null;
		errorMessages 		= null;
		errorVector 		= null;
		errorRowColor 		= null;
		defaultRowColor 	= null;
		msgTxtColor 		= null;
		errorCount 			= 0;
		day					= null;
		month				= null;
		year				= null;
		actionMessage		= null;
		locale				= null;
		messageMap			= null;
	}
	
	//Processing Functions
	
	/**
	 * If the input data which is processed is invalid, this function is 
	 * used to record the error messages for the same.
	 *
	 * @param txtboxName String containing the name of the textbox for which the validations 
	 * is to be performed
	 * @param errMessage String containing the error message which has to be printed
	 * @param value TODO
	 * @see SiteValidations#returnErrorMessages()
	 */
	public void addErrorMessage(String txtboxName, String errMessage, String value)	{
		
		String msg = EnvProperties.getErrorMessage(errMessage, locale);
		if(!errorMessages.containsKey(txtboxName))  errorMessages.put(txtboxName, msg);
		errorCount++;
		errorVector.add(txtboxName + " - " + errMessage + " - " + value);	
	}
	
	public void addErrorMessage(String txtboxName, String errMessage, String paramName, String paramValue, String value)	{
		
		String msg = EnvProperties.getErrorMessage(errMessage, paramName, EnvProperties.getFieldName(paramValue, locale), locale);
		if(!errorMessages.containsKey(txtboxName))  errorMessages.put(txtboxName, msg);
		errorCount++;
		errorVector.add(txtboxName + " - " + errMessage + " - {" + paramName + "} - " + paramValue + " - " + value);	
	}
	
	public void addErrorMessage(String txtboxName, String errMessage, Map<String, String> paramValues, String value)	{
		
		if ((paramValues != null) && (paramValues.size() > 0))	 	{
	 		for (Map.Entry entry : paramValues.entrySet())
	 			paramValues.put((String)entry.getKey(), (String)(EnvProperties.getFieldName((String)entry.getValue(),locale)));
	 	}
		
		String msg = EnvProperties.getErrorMessage(errMessage, paramValues, locale);
		if(!errorMessages.containsKey(txtboxName))  errorMessages.put(txtboxName, msg);
		errorCount++;
		errorVector.add(txtboxName + " - " + errMessage + " - " + paramValues.toString() + " - " + value);	
	}
	
	
	/**
	 * This method returns an object of vector which contains all the error messages
	 * encountered.
	 *
	 */
	public Vector returnErrorMessages() {
	
		return errorVector;
	}
	
	public LinkedHashMap returnErrorMessageText() {
		
		return errorMessages;
	}	
	
	/**
	 * This method checks the input value which is passed to each validation function
	 * and if the value is null, it assigns a blank value to the string in order
	 * to avoid NullPointerException
	 *
	 * @param value String containing value to be checked for null
	 *
	 *
	 */
	private String checkInputValue(String value) {
	
		if(value == null || value.equals("null"))
			value="";
		//else
			//value=value.trim();
		
		return value;
	}
	
	public void addMessageParam(String paramName, String paramValue) {

		messageParam.put(paramName,paramValue);
	}

	public String getMessageParam(String paramName) {
		String val = "";
		paramName = (checkInputValue(paramName)).trim();
		
		if(messageParam != null){
			val = (checkInputValue(((String)messageParam.get(paramName)))).trim();
		}
		
		return val;
	}
	
	public Hashtable returnMessageParam() {
		
		return messageParam;
	}
	
	public LinkedHashMap getMessageMap() {
		return messageMap;
	}

	public void setMessageMap(LinkedHashMap messageMap) {
		this.messageMap = messageMap;
	}
	

	public void setParameterMap(LinkedHashMap messageMap) {
	
		if(null != this.messageMap)
			this.messageMap.putAll(messageMap);
		else
			this.messageMap = messageMap;
	}
	
	public void setParameter(String key, String value) 
	{
		if(null != this.messageMap) {
			this.messageMap.put(key, value);
		} else {
			this.messageMap = new LinkedHashMap();
			this.messageMap.put(key, value);
		}
	}
	
	public String getParameterEncoded()
	{
		String errJson = "";
		try
		{
			errJson = jsonFromObject(getMessageMap());
			Base64Coder bs = new Base64Coder();
			errJson = bs.encodeString(errJson);
		}
		catch(Throwable t) 
		{
			Logger.log("Error in getParameterEncoded while converting errorMessages to json :"+getMessageMap()+":", "SiteValidations.jsp", "SiteValidations", t, Logger.WARNING);
		}
		return errJson;
	}
	
	
	//  String Validation Methods

	/**
	 * This method provides functionality to check the blank value for mandatory textboxes
	 * If the value received from a mandatory textbox is null, or if the length of the string
	 * received is less than 1, then this method reports an error by calling addErrorMessage
	 * function.
	 *
	 * @param txtboxName String contains the name of the textbox which is passed to the method
	 * @param displayName String contains the display name of the field which has to be printed
	 * while printing the errors
	 * @param value String contains the value which the user has entered at the front-end.
	 *
	 */
	public boolean checkMandatoryTxtbox(String txtboxName, String displayName, String value) {
			
		int len= 0;
	
		value = (checkInputValue(value)).trim();
		
		len = value.length();
		if(len < 1) {

			addErrorMessage(txtboxName, "constraint.NotBlank.violated", "context" , displayName, value);
			return false;
		}
		
		return true;
	}
	
	/**
	 * This method provides functionality to check the blank value for mandatory select dropdown
	 * If the value received from a mandatory dropdown is null, or if the length of the string
	 * received is less than 1, then this method reports an error by calling addErrorMessage
	 * function.
	 *
	 * @param txtboxName String contains the name of the dropdown which is passed to the method
	 * @param displayName String contains the display name of the field which has to be printed
	 * while printing the errors
	 * @param value String contains the value which the user has entered at the front-end.
	 *
	 */
	public boolean checkMandatorySelectbox(String selectDropDownName, String displayName, String value) {
			
		int len= 0;
	
		value = (checkInputValue(value)).trim();
		
		len = value.length();
		if(len < 1) {

			addErrorMessage(selectDropDownName, "constraint.NotSelect.violated", "context" , displayName, value);
			return false;
		}
		
		return true;
	}
	
	
	/**
	 * This method provides functionality to check the blank value for mandatory textboxes
	 * If the value received from a mandatory textbox is null, or if the length of the string
	 * received is less than 1, then this method reports an error by calling addErrorMessage
	 * function.  Using this function provides the facility to print User Error messages.
	 *
	 * @param txtboxName String contains the name of the textbox which is passed to the method
	 * @param errMsg String contains the error message of the field which has to be printed
	 * while printing the errors
	 * @param value String contains the value which the user has entered at the front-end.
	 *
	 */
	public boolean checkMandatoryTxtboxUserMsg(String txtboxName, String errMsg, String value) {
	
		int len= 0;
		
		value = (checkInputValue(value)).trim();
		
		len = value.length();
		if(len < 1) {

			addErrorMessage(txtboxName, errMsg, value);
			return false;
		}
		
		return true;
	}
	
	/**
	 * This method checks for the validity of the email address passed to the function
	 * For the email address to be valid, it should contain "@" and "." to be present
	 * and it also takes care that the "." doesn't follow immediatly after "@" sign.
	 *
	 * @param txtboxName String contains the name of the textbox which is passed to the method
	 * @param value String contains the value which the user has entered at the front-end.
	 *
	 */
	public boolean validateEmailId(String txtboxName,String displayName, String value) {
		
		value = (checkInputValue(value)).trim();
		
		if (!value.equals(""))
		{
			if(!validateLength(txtboxName, displayName, value, 1, 50)) return false;	
			
			//below regex pattern checks that the password should have atleast one special character should be alphanumeric and cannot have 2 consecutive special charcters
			//Pattern p = Pattern.compile("(?=.*\\d)(?=.*[a-z])(?=.*[^A-Za-z0-9\\s]).");
			//Pattern p = Pattern.compile("^([A-Za-z0-9_-~+.])+(\\.[_A-Za-z0-9-]+)*@([A-Za-z0-9-])+(\\.[A-Za-z0-9-]+)*(\\.[A-Za-z]{2,4})$");
			Pattern p = Pattern.compile("^[A-Za-z0-9]([A-Za-z0-9._~+-]*[A-Za-z0-9])?@[A-Za-z0-9]([A-Za-z0-9.-]*[A-Za-z0-9])?\\.[A-Za-z]{2,4}$");

										//"^[_A-Za-z0-9-] +(\\.[_A-Za-z0-9-]+)*@ [A-Za-z0-9] +(\\.[A-Za-z0-9]+)*(\\.[A-Za-z]{2,})$";
			Matcher m = p.matcher(value);
	
			if (!m.find())
			{
				addErrorMessage(txtboxName, "constraint.Email.violated", "context", displayName, value);
				return false;
			}
			
			if(value.startsWith("_") || value.startsWith("-") || value.endsWith("-")) 
			{			
				addErrorMessage(txtboxName, "constraint.Email.violated", "context", displayName, value);
				return false;				
			}
			
			String validStr = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ@.-_~+0123456789";
	
			Map<String, String> map = new HashMap<String, String>();		
	
			int strLen = value.length();		
			char charArray[] = value.toCharArray();
	
			for(int i=0;i<strLen;i++) {
				
				if((validStr.indexOf(charArray[i]))== -1) {
					
					map.put("context", displayName);
					map.put("char", "" + charArray[i]);
					addErrorMessage(txtboxName, "constraint.SpecialCharacter.violated", map, value);
					map = null;
					return false;				
				}
			}
			
			validStr = null;	
			map = null;
		
		}
		
		return true;
	}
	
	public boolean validateStrictEmailFormat(String txtboxName, String displayName, String value) {
	    
	    value = (checkInputValue(value)).trim();

	    if (!value.equals("")) {

	        if (!validateLength(txtboxName, displayName, value, 1, 50)) return false;

	   //   Pattern p = Pattern.compile("^[A-Za-z0-9]+(?:\\.[A-Za-z0-9]+)*@[A-Za-z0-9]+(?:\\.[A-Za-z0-9]+)+$");
	        Pattern p = Pattern.compile("^[a-zA-Z0-9@._\\-(),+\\[\\]:]+@[A-Za-z0-9]+(?:\\.[A-Za-z0-9]+)+$");   // AC-1753

	        Matcher m = p.matcher(value);

	        if (!m.matches()) {
	            addErrorMessage(txtboxName, "Invalid email format", "context", displayName, value);
	            return false;
	        }

	        String[] parts = value.split("@");
	        if (parts.length != 2) {
	            addErrorMessage(txtboxName, "Invalid email format", "context", displayName, value);
	            return false;
	        }

	        String localPart = parts[0];
	        String domainPart = parts[1];

	        if (localPart.contains("..")) {
	            addErrorMessage(txtboxName, "Invalid email format", "context", displayName, value);
	            return false;
	        }

	        String[] domainSegments = domainPart.split("\\.");
	        if (domainSegments.length < 2) {
	            addErrorMessage(txtboxName, "Invalid email format", "context", displayName, value);
	            return false;
	        }

	        for (String segment : domainSegments) {
	            if (segment.length() < 2) {
	                addErrorMessage(txtboxName, "Invalid email format", "context", displayName, value);
	                return false;
	            }
	        }
	    }

	    return true;
	}


	
	public boolean validateEmailId(String txtboxName, String value) {
		
		
		return validateEmailId(txtboxName, "Email", value);		
	}
	
	public boolean validateDomain(String txtboxName, String value) {
		
		value = (checkInputValue(value)).trim();

		String hostName="",Ip="",hostname="";
		
		//commented as we don't have internet access from APP server		
		/*if (!value.equals(""))
		{
			try
			{
				String[] emailId= value.split("@");
				hostName= emailId[1];
				InetAddress addr = InetAddress.getByName(hostName);
				// Gets the fully qualified domain name for this IP address.
				Ip = addr.getHostAddress();
				hostname = addr.getHostName();
			}
			catch (Exception e)
			{
				try
				{
					InetAddress addr1 = InetAddress.getByName("www."+hostName);
					Ip = addr1.getHostAddress();
					hostname = addr1.getHostName();
				}
				catch(Exception ie)
				{
					return false;
				}
			}
			finally
			{
				hostName = null;
				Ip = null;
				hostname = null;
			}
		}*/
		
		return true;
	}	
	
	public boolean validateDomain2(String txtboxName, String value) {
		
		value = (checkInputValue(value)).trim();

		String hostName="",Ip="",hostname="";
		
		//commented as we don't have internet access from APP server		
		if (!value.equals(""))
		{
			try
			{
				String[] emailId= value.split("@");
				hostName= emailId[1];
				InetAddress addr = InetAddress.getByName(hostName);
				// Gets the fully qualified domain name for this IP address.
				Ip = addr.getHostAddress();
				hostname = addr.getHostName();
			}
			catch (Exception e)
			{
				try
				{
					InetAddress addr1 = InetAddress.getByName("www."+hostName);
					Ip = addr1.getHostAddress();
					hostname = addr1.getHostName();
				}
				catch(Exception ie)
				{
					return false;
				}
			}
			finally
			{
				hostName = null;
				Ip = null;
				hostname = null;
			}
		}
		
		return true;
	}

	/**
	 * @param txtboxName String contains the name of the textbox which is passed to the method
	 * @param displayName String contains the display name of the field which has to be printed
	 * while printing the errors
	 * @param value String contains the value which the user has entered at the front-end.
	 *
	 */
	public boolean checkAlphaNumeric(String txtboxName, String displayName, String value) {
	
		value = checkInputValue(value);
		char charArray[] = value.toCharArray();
		int asciiValue = 0, strLen = value.length();
		char errorFlag = 'N';
		Map<String, String> map = new HashMap<String, String>();
		
		for(int i=0;i<strLen;i++) {
			
			asciiValue = charArray[i];
			if((asciiValue < 48 || asciiValue > 57) && (asciiValue < 65 || asciiValue > 90) && (asciiValue < 97 || asciiValue > 122)) {
				
				map.put("context", displayName);
				map.put("char", "" + charArray[i]);
				addErrorMessage(txtboxName, "constraint.SpecialCharacter.violated", map, value);
				errorFlag = 'Y';
				return false;				
			}
		}

		boolean blnNumeric = false;
		boolean blnAlpha = false;

		for(int i = 0; i < charArray.length; i++)
		{
			if(charArray[i] >= '0' && charArray[i] <= '9')
			{
				blnNumeric = true;
				break;
			}
		}
	 
		for(int i=0; i<charArray.length; i++)
		{
			if((charArray[i] >= 'A' && charArray[i] <= 'Z') || (charArray[i] >= 'a' && charArray[i] <= 'z'))
			{
				blnAlpha = true;
				break;
			}
		}

		if((!blnAlpha && errorFlag == 'N') || (!blnNumeric && errorFlag == 'N'))
		{
			addErrorMessage(txtboxName, "constraint.AlphaNumeric.violated", "context", displayName, value);
		}
		
		map = null;
		return (blnNumeric && blnAlpha);
	}

	
	/**
	 * @param txtboxName String contains the name of the textbox which is passed to the method
	 * @param displayName String contains the display name of the field which has to be printed
	 * while printing the errors
	 * @param value String contains the value which the user has entered at the front-end.
	 *
	 */
	public boolean checkAlphaAndNumeric(String txtboxName, String displayName, String value) {
	
		value = checkInputValue(value);
		char charArray[] = value.toCharArray();
		int asciiValue = 0, strLen = value.length();
		char errorFlag = 'N';
		Map<String, String> map = new HashMap<String, String>();
		
		for(int i=0;i<strLen;i++) {
			
			asciiValue = charArray[i];
			if((asciiValue < 48 || asciiValue > 57) && (asciiValue < 65 || asciiValue > 90) && (asciiValue < 97 || asciiValue > 122)) {
				
				map.put("context", displayName);
				map.put("char", "" + charArray[i]);
				addErrorMessage(txtboxName, "constraint.SpecialCharacter.violated", map, value);
				errorFlag = 'Y';
				return false;				
			}
		}

		boolean blnNumeric = false;
		boolean blnAlpha = false;

		for(int i = 0; i < charArray.length; i++)
		{
			if(charArray[i] >= '0' && charArray[i] <= '9')
			{
				blnNumeric = true;
				break;
			}
		}
	 
		for(int i=0; i<charArray.length; i++)
		{
			if((charArray[i] >= 'A' && charArray[i] <= 'Z') || (charArray[i] >= 'a' && charArray[i] <= 'z'))
			{
				blnAlpha = true;
				break;
			}
		}

		if((!blnAlpha && errorFlag == 'N') && (!blnNumeric && errorFlag == 'N'))
		{
			addErrorMessage(txtboxName, "constraint.AlphaNumeric.violated", "context", displayName, value);
		}
		
		map = null;
		return (blnNumeric && blnAlpha);
	}

	/**
	 * @param txtboxName String contains the name of the textbox which is passed to the method
	 * @param errMsg String contains the error message of the field which has to be printed
	 * while printing the errors
	 * @param value String contains the value which the user has entered at the front-end.
	 *
	 */
	/*public boolean checkAlphaNumericUserMsg(String txtboxName, String errMsg, String value) {
	
		value = checkInputValue(value);
		char charArray[] = value.toCharArray();
		int asciiValue = 0, strLen = value.length();
		
		for(int i=0;i<strLen;i++) {
			
			asciiValue = charArray[i];
			if((asciiValue < 48 || asciiValue > 57) && (asciiValue < 65 || asciiValue > 90) && (asciiValue < 97 || asciiValue > 122)) {
			
				addErrorMessage(txtboxName, errMsg, value);
				return false;				
			}
		}
		return true;	
	}	*/
	


	/**
	 * This method checks that the value passed to it in the third parameter does not
	 * contain any special characters.  If it found any special characters in the value passed
	 * then it reports the error using the addErrorMessage Function
	 *
	 * @param txtboxName String contains the name of the textbox which is passed to the method
	 * @param displayName String contains the display name of the field which has to be printed
	 * while printing the errors
	 * @param value String contains the value which the user has entered at the front-end.
	 *
	 */
	public boolean validateAddress(String txtboxName, String displayName, String value)
	{
		value = checkInputValue(value);
		
		if(!checkSpaceValueEntered(txtboxName, displayName, value)) return false;
		
		if (!value.equals(""))
		{
			Map<String, String> map = new HashMap<String, String>();		
			String validStr = " abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ.0123456789/-?(),\"+#&_[]=':!*\n\r";
			int strLen = value.length();		
			char charArray[] = value.toCharArray();
	
			for(int i=0;i<strLen;i++) {
				
				if((validStr.indexOf(charArray[i]))== -1) {
					
					map.put("context", displayName);
					map.put("char", "" + charArray[i]);
					addErrorMessage(txtboxName, "constraint.SpecialCharacter.violated", map, value);
					map = null;
					return false;				
				}
			}
			
			validStr = null;	
			map = null;
		}
		
		return true;
	}
	
	public boolean validateName(String txtboxName, String displayName, String value)
	{
		value = checkInputValue(value);
		
		if(!checkSpaceValueEntered(txtboxName, displayName, value)) return false;
		
		if (!value.equals(""))
		{
			/*if(value.length() < 2)
			{
				Map<String, String> map1 = new HashMap<String, String>();
				map1.put("context", displayName);
				map1.put("min", "2");
				addErrorMessage(txtboxName, "constraint.Min.violated", map1, value);
				map1 = null;

				return false;
			}*/
			
			if(value.equalsIgnoreCase("First Name") || value.equalsIgnoreCase("FirstName"))
			{
				addErrorMessage(txtboxName, "constraint.AssertValid.violated", "context", displayName,value);
				return false;
			}
			
			if(value.equalsIgnoreCase("Last Name") || value.equalsIgnoreCase("LastName"))
			{
				addErrorMessage(txtboxName, "constraint.AssertValid.violated", "context", displayName,value);
				return false;
			}
			
			if(value.equalsIgnoreCase("Middle Name") || value.equalsIgnoreCase("MiddleName"))
			{
				addErrorMessage(txtboxName, "constraint.AssertValid.violated", "context", displayName,value);
				return false;
			}	
			
			/*if(value.startsWith(".")) 
			{		
				addErrorMessage(txtboxName, "constraint.StartEndDot.violated", "context", displayName, value);
				return false;			
			}
			else if (value.endsWith("."))
			{
				addErrorMessage(txtboxName, "constraint.StartEndDot.violated", "context", displayName, value);
				return false;	
			}*/

			Map<String, String> map = new HashMap<String, String>();
			value = (checkInputValue(value)).trim();
			String validStr = " abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ_.&";
			int strLen = value.length();		
			char charArray[] = value.toCharArray();
	
			for(int i=0;i<strLen;i++) {
				
				if((validStr.indexOf(charArray[i]))== -1) {
					
					map.put("context", displayName);
					map.put("char", "" + charArray[i]);
					addErrorMessage(txtboxName, "constraint.SpecialCharacter.violated", map, value);
					map = null;
					return false;				
				}
			}
			
			validStr = null;	
			map = null;
		
		}
		
		return true;
	}
	
	public boolean validateNameWithCharectors(String txtboxName, String displayName, String value)
	{
		value = checkInputValue(value);
		
		if(!checkSpaceValueEntered(txtboxName, displayName, value)) return false;
		
		if (!value.equals(""))
		{
			/*if(value.length() < 2)
			{
				Map<String, String> map1 = new HashMap<String, String>();
				map1.put("context", displayName);
				map1.put("min", "2");
				addErrorMessage(txtboxName, "constraint.Min.violated", map1, value);
				map1 = null;

				return false;
			}*/
			
			if(value.equalsIgnoreCase("First Name") || value.equalsIgnoreCase("FirstName"))
			{
				addErrorMessage(txtboxName, "constraint.AssertValid.violated", "context", displayName,value);
				return false;
			}
			
			if(value.equalsIgnoreCase("Last Name") || value.equalsIgnoreCase("LastName"))
			{
				addErrorMessage(txtboxName, "constraint.AssertValid.violated", "context", displayName,value);
				return false;
			}
			
			if(value.equalsIgnoreCase("Middle Name") || value.equalsIgnoreCase("MiddleName"))
			{
				addErrorMessage(txtboxName, "constraint.AssertValid.violated", "context", displayName,value);
				return false;
			}			

			Map<String, String> map = new HashMap<String, String>();
			value = (checkInputValue(value)).trim();
			String validStr = " abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";
			int strLen = value.length();		
			char charArray[] = value.toCharArray();
	
			for(int i=0;i<strLen;i++) {
				
				if((validStr.indexOf(charArray[i]))== -1) {
					
					map.put("context", displayName);
					map.put("char", "" + charArray[i]);
					addErrorMessage(txtboxName, "constraint.SpecialCharacter.violated", map, value);
					map = null;
					return false;				
				}
			}
			
			validStr = null;	
			map = null;
		
		}
		
		return true;
	}

	public boolean validateCityState(String txtboxName, String displayName, String value) 
	{
		
		value = (checkInputValue(value)).trim();
		
		if (!value.equals(""))
		{
			if(!checkSpaceValueEntered(txtboxName, displayName, value)) return false;
			
			Map<String, String> map = new HashMap<String, String>();
			String validStr = " abcdefghijklmnopqrstuvwxyz.ABCDEFGHIJKLMNOPQRSTUVWXYZ[],/()&1234567890-'";
			int strLen = value.length();		
			char charArray[] = value.toCharArray();
	
			for(int i=0;i<strLen;i++) 
			{
				
				if((validStr.indexOf(charArray[i]))== -1)
				{
					map.put("context", displayName);
					map.put("char", "" + charArray[i]);
					addErrorMessage(txtboxName, "constraint.SpecialCharacter.violated", map, value);
					map = null;
					return false;				
				}
			}
			
			validStr = null;	
			map = null;
		}
		
		return true;
	}
	
	public boolean checkAplhaOrNumeric(String txtboxName, String displayName, String value) {
		
		value = checkInputValue(value);

		if(!checkSpaceValueEntered(txtboxName, displayName, value)) return false;		
		
		Map<String, String> map = new HashMap<String, String>();
		
		if((value.length() > 100)) {
			
			map.put("context", displayName);
			map.put("max", "100");
			addErrorMessage(txtboxName, "constraint.Max.violated", map, value);
			map = null;
			return false;
		}
		
		if (!value.equals(""))
		{		
			String validStr = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
			int strLen = value.length();		
			char charArray[] = value.toCharArray();
	
			for(int i=0;i<strLen;i++) {
				
				if((validStr.indexOf(charArray[i]))== -1) {
				
					map.put("context", displayName);
					map.put("char", "" + charArray[i]);
					addErrorMessage(txtboxName, "constraint.SpecialCharacter.violated", map, value);
					map = null;
					return false;				
				}
			}
			
			validStr = null;
			map = null;
		}
		
		return true;
	}
		
	public boolean validateNickName(String txtboxName, String displayName, String value) {
		
		value = checkInputValue(value);

		if(!checkSpaceValueEntered(txtboxName, displayName, value)) return false;		
		
		Map<String, String> map = new HashMap<String, String>();
		
		if((value.length() > 100)) {
			
			map.put("context", displayName);
			map.put("max", "100");
			addErrorMessage(txtboxName, "constraint.Max.violated", map, value);
			map = null;
			return false;
		}
		
		if (!value.equals(""))
		{		
			String validStr = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ.0123456789_@";
			int strLen = value.length();		
			char charArray[] = value.toCharArray();
	
			for(int i=0;i<strLen;i++) {
				
				if((validStr.indexOf(charArray[i]))== -1) {
				
					map.put("context", displayName);
					map.put("char", "" + charArray[i]);
					addErrorMessage(txtboxName, "constraint.SpecialCharacter.violated", map, value);
					map = null;
					return false;				
				}
			}
			
			validStr = null;
			map = null;
		}
		
		return true;
	}
	
	public boolean validateNameWithSpace(String txtboxName, String displayName, String value) {
		
		value = checkInputValue(value);

		if(!checkSpaceValueEntered(txtboxName, displayName, value)) return false;		
		
		Map<String, String> map = new HashMap<String, String>();
		
		if((value.length() > 100)) {
			
			map.put("context", displayName);
			map.put("max", "100");
			addErrorMessage(txtboxName, "constraint.Max.violated", map, value);
			map = null;
			return false;
		}
		
		if (!value.equals(""))
		{		
			String validStr = " abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ.0123456789_@-";
			int strLen = value.length();		
			char charArray[] = value.toCharArray();
	
			for(int i=0;i<strLen;i++) {
				
				if((validStr.indexOf(charArray[i]))== -1) {
				
					map.put("context", displayName);
					map.put("char", "" + charArray[i]);
					addErrorMessage(txtboxName, "constraint.SpecialCharacter.violated", map, value);
					map = null;
					return false;				
				}
			}
			
			validStr = null;
			map = null;
		}
		
		return true;
	}


	public boolean validateZipCode(String txtboxName, String displayName, String value)
	{
		value = checkInputValue(value);
		
		if(!checkSpaceValueEntered(txtboxName, displayName, value)) return false;	
		
		if (!value.trim().equals(""))
		{
			
			Map<String, String> map = new HashMap<String, String>();
			value = value.trim();
			String validStr = " abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ-0123456789";
			int strLen = value.length();		
			char charArray[] = value.toCharArray();
	
			for(int i=0;i<strLen;i++) {
				
				if((validStr.indexOf(charArray[i]))== -1) {
				
					map.put("context", displayName);
					map.put("char", "" + charArray[i]);
					addErrorMessage(txtboxName, "constraint.SpecialCharacter.violated", map, value);
					map = null;
					return false;				
				}
			}
			
			validStr = null;	
			map = null;
		}
		
		return true;
	}
	
	public boolean validateZipCodeIndia(String txtboxName, String displayName, String value)
	{
		value = checkInputValue(value);
		
		if(!checkSpaceValueEntered(txtboxName, displayName, value)) return false;	
		
		if (!value.equals(""))
		{
			
			Map<String, String> map = new HashMap<String, String>();
			value = value.trim();
			String validStr = "0123456789";
			int strLen = value.length();		
			char charArray[] = value.toCharArray();
			
			for(int i=0;i<strLen;i++) {
				
				if((validStr.indexOf(charArray[i]))== -1) {
					
					map.put("context", displayName);
					map.put("char", "" + charArray[i]);
					addErrorMessage(txtboxName, "constraint.SpecialCharacter.violated", map, value);
					map = null;
					return false;				
				}
			}
			
			validStr = null;	
			map = null;
		}
		
		return true;
	}

	public boolean validatePhoneNo(String txtboxName, String displayName, String value, int minSize, int maxSize)
	{
		value = checkInputValue(value);
		
		if(!checkSpaceValueEntered(txtboxName, displayName, value)) return false;
				
		if (!value.equals("")) 
		{
			if(!checkSpaceValueEntered(txtboxName, displayName, value)) return false;
		
			if(value.equalsIgnoreCase("AREA CODE") || value.equalsIgnoreCase("AREACODE"))
			{
				addErrorMessage(txtboxName, "constraint.AssertValid.violated", "context", displayName,value);
				return false;
			}
			
			if(value.equalsIgnoreCase("PHONE NUMBER") || value.equalsIgnoreCase("PHONENUMBER"))
			{
				addErrorMessage(txtboxName, "constraint.AssertValid.violated", "context", displayName,value);
				return false;
			}
			
			if(value.equalsIgnoreCase("MOBILE NUMBER") || value.equalsIgnoreCase("MOBILENUMBER"))
			{
				addErrorMessage(txtboxName, "constraint.AssertValid.violated", "context", displayName,value);
				return false;
			}
			
			if(value.equalsIgnoreCase("COUNTRY CODE") || value.equalsIgnoreCase("COUNTRYCODE"))
			{
				addErrorMessage(txtboxName, "constraint.AssertValid.violated", "context", displayName,value);
				return false;
			}
			
			if(value.equalsIgnoreCase("ENTER MOBILE NO. WITHOUT CODE"))
			{
				addErrorMessage(txtboxName, "constraint.AssertValid.violated", "context", displayName,value);
				return false;
			}

			
			Map<String, String> map = new HashMap<String, String>();
			int strLen 				= value.length();
			
			if(strLen < 1 || minSize < 1) 
			{
				map.put("context", displayName);
				map.put("min", "2");
				addErrorMessage(txtboxName, "constraint.Min.violated", map, value);
				map = null;
				return false;				
			}
			
			if(value.indexOf("+")>1)
			{
				addErrorMessage(txtboxName,"constraint.AssertValid.violated" , "context", displayName, value);
				return false;	
			}
			
			/*if(value.indexOf("+") == 0)
			{
				value 	= value.substring(1);
				strLen 	= value.length();
			}*/
			
			if(minSize == maxSize) 
			{				
				if(strLen != minSize)
				{
					map.put("context", displayName);
					map.put("length", Integer.toString(minSize));
					addErrorMessage(txtboxName, "constraint.ExactLength.violated", map, value);
					map = null;
					return false;
				}
			}
			else 
			{
				if((strLen < minSize) || (strLen > maxSize)) 
				{
					map.put("context", displayName);
					map.put("min", Integer.toString(minSize));				
					map.put("max", Integer.toString(maxSize));
					addErrorMessage(txtboxName, "constraint.Length.violated", map, value);
					map = null;
					return false;
				}
			}
	
			String validStr = "-0123456789";
			char charArray[] = value.toCharArray();
	
			for(int i=0;i<strLen;i++) 
			{				
				if((validStr.indexOf(charArray[i]))== -1) 
				{				
					map.put("context", displayName);
					map.put("char", "" + charArray[i]);
					addErrorMessage(txtboxName, "constraint.SpecialCharacter.violated", map, value);
					map = null;
					return false;				
				}
			}
			
			validStr = null;
			map = null;
		}
		
		return true;
	}

		
	public boolean validateMessage(String txtboxName, String displayName, String value)
	{
		
		value = checkInputValue(value);
		
		if(!checkSpaceValueEntered(txtboxName, displayName, value)) return false;
		
		if (!value.equals(""))
		{
			Map<String, String> map = new HashMap<String, String>();
			value = value.trim();
			String validStr = " abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ.0123456789/-?(),\"+#&_[]@$%*:;!\n\r";
			int strLen = value.length();		
			char charArray[] = value.toCharArray();
	
			for(int i=0;i<strLen;i++) {
				
				if((validStr.indexOf(charArray[i]))== -1) {
				
					map.put("context", displayName);
					map.put("char", "" + charArray[i]);
					addErrorMessage(txtboxName, "constraint.SpecialCharacter.violated", map, value);
					map = null;
					return false;				
				}
			}
			
			validStr = null;
			map = null;
		}
		
		return true;
	}
	
	public boolean validateMessageWithSeparator(String txtboxName, String displayName, String value, String separator)
	{
		value = checkInputValue(value);
		
		if(!checkSpaceValueEntered(txtboxName, displayName, value)) return false;
		
		if (!value.equals(""))
		{
			Map<String, String> map = new HashMap<String, String>();
			value = value.trim();
			String validStr = " abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ.0123456789_" + separator;
			int strLen = value.length();		
			char charArray[] = value.toCharArray();
	
			for(int i=0;i<strLen;i++) {
				
				if((validStr.indexOf(charArray[i]))== -1) {
				
					map.put("context", displayName);
					map.put("char", "" + charArray[i]);
					addErrorMessage(txtboxName, "constraint.SpecialCharacter.violated", map, value);
					map = null;
					return false;				
				}
			}
			
			validStr = null;
			map = null;
		}
		
		return true;
	}
	
	public boolean validateUrl(String txtboxName, String displayName, String value) {
		
		value = checkInputValue(value);
		
		if(!checkSpaceValueEntered(txtboxName, displayName, value)) return false;
		
		if (!value.equals(""))
		{			
			Map<String, String> map = new HashMap<String, String>();
			value = value.trim();
			String validStr = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ.0123456789/?+&_@%:=-";
			int strLen = value.length();		
			char charArray[] = value.toCharArray();
	
			for(int i=0;i<strLen;i++) {
				
				if((validStr.indexOf(charArray[i]))== -1) {
				
					map.put("context", displayName);
					map.put("char", "" + charArray[i]);
					addErrorMessage(txtboxName, "constraint.SpecialCharacter.violated", map, value);
					map = null;
					return false;				
				}
			}
			
			validStr = null;
			map = null;
		}
		
		return true;
	}
	/**
	 * This method checks that the value passed should be Alphabet and Space with dot _ - for bank name and branch name*/



	public boolean validateBankName(String txtboxName, String displayName, String value) {
		
		value = checkInputValue(value);
		
		if(!checkSpaceValueEntered(txtboxName, displayName, value)) return false;
		
		if (!value.equals(""))
		{		
			Map<String, String> map = new HashMap<String, String>();
			String validStr = " abcdefghijklmnopqrstuvwxyz.-ABCDEFGHIJKLMNOPQRSTUVWXYZ_()[]/,&0123456789";
			int strLen = value.length();		
			char charArray[] = value.toCharArray();
	
			for(int i=0;i<strLen;i++) {
				
				if((validStr.indexOf(charArray[i]))== -1) {
				
					map.put("context", displayName);
					map.put("char", "" + charArray[i]);
					addErrorMessage(txtboxName, "constraint.SpecialCharacter.violated", map, value);	
					map = null;
					return false;				
				}
			}
			
			validStr = null;
			map = null;
		}
		
		return true;
	}

	/**
	 * This method checks that the value passed to it in the third parameter does not
	 * contain any special characters.  If it found any special characters in the value passed
	 * then it reports the error using the addErrorMessage Function
	 *
	 * @param txtboxName String contains the name of the textbox which is passed to the method
	 * @param errMsg String contains the error message of the field which has to be printed
	 * while printing the errors
	 * @param value String contains the value which the user has entered at the front-end.
	 *
	 */
	public boolean validateUserMsg(String txtboxName, String errMsg, String value) {
	
		value = checkInputValue(value);
		
		if(!checkSpaceValueEntered(txtboxName, errMsg, value)) return false;
		
		if (!value.equals(""))
		{			
			String validStr = " abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ.0123456789/-(),_";
			int strLen = value.length();		
			char charArray[] = value.toCharArray();
	
			for(int i=0;i<strLen;i++) {
				
				if((validStr.indexOf(charArray[i]))== -1) {
				
					addErrorMessage(txtboxName, errMsg, value);
					return false;				
				}
			}
			
			validStr = null;
		}
		
		return true;
	}
	
	/**
	 * This method checks that the value passed to it in the third parameter does not
	 * contain any characters, other than alphabets.  If it found any special characters in the value passed
	 * then it reports the error using the addErrorMessage Function
	 *
	 * @param txtboxName String contains the name of the textbox which is passed to the method
	 * @param displayName String contains the display name of the field which has to be printed
	 * while printing the errors
	 * @param value String contains the value which the user has entered at the front-end.
	 *
	 */
	public boolean checkStringValue(String txtboxName, String displayName, String value) {
	
		value = checkInputValue(value);
		
		if(!checkSpaceValueEntered(txtboxName, displayName, value)) return false;
		
		if (!value.equals(""))
		{			
			String validStr = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ ";
			int strLen = value.length();		
			char charArray[] = value.toCharArray();
	
			for(int i=0;i<strLen;i++) {
				
				if((validStr.indexOf(charArray[i]))== -1) {
				
					addErrorMessage(txtboxName, "constraint.Alpha.violated", "context" , displayName, value);
					return false;				
				}
			}
			
			validStr = null;
		} 	
		return true;
	}
	
	/**
	 * This method checks that the value passed to it in the third parameter does not
	 * contain any characters, other than numbers(0-9) and "-".  If it found any special characters in the value passed
	 * then it reports the error using the addErrorMessage Function
	 *
	 * @param txtboxName String contains the name of the textbox which is passed to the method
	 * @param displayName String contains the display name of the field which has to be printed
	 * while printing the errors
	 * @param value String contains the value which the user has entered at the front-end.
	 *
	 */
	
	public boolean checkStringRangeValueWithHyphen(String txtboxName, String displayName, String value) {
		
		value = checkInputValue(value);
		
		if(!checkSpaceValueEntered(txtboxName, displayName, value)) return false;
		
		if (!value.equals(""))
		{			
			String validStr = "0123456789-";
			int strLen = value.length();		
			char charArray[] = value.toCharArray();
	
			for(int i=0;i<strLen;i++) {
				
				if((validStr.indexOf(charArray[i]))== -1) {
				
					addErrorMessage(txtboxName, "constraint.Alpha.violated", "context" , displayName, value);
					return false;				
				}
			}
			
			validStr = null;
		} 	
		return true;
	}
	
	public boolean checkNumericValueWithHyphen(String txtboxName, String displayName, String value, int minSize, int maxSize) {
	    value = checkInputValue(value);

	    if (!checkSpaceValueEntered(txtboxName, displayName, value)) {
	        return false;
	    }

	    if (!value.equals("")) {
	        int length = value.length();

	        // Length validation
	        if (length < minSize || length > maxSize) {
	            addErrorMessage(txtboxName, "constraint.length.violated", "context", displayName, value);
	            return false;
	        }

	        // Only digits and hyphen allowed
	        if (!value.matches("[0-9\\-]+")) {
	            addErrorMessage(txtboxName, "constraint.numeric.hyphen.violated", "context", displayName, value);
	            return false;
	        }
	    }

	    return true;
	}
	
	public boolean validateExpectedPerTxnAmount(String txtboxName, String displayName, String value) {
	    value = checkInputValue(value).trim();

	    if (!checkSpaceValueEntered(txtboxName, displayName, value)) {
	        return false;
	    }

	    if (!value.equals("")) {

	        // Valid formats:
	        // 1. Numeric range: "123-456"
	        // 2. "Number and above" exactly (with space before 'and')
	        boolean matchesRange = value.matches("^[0-9]+-[0-9]+$");
	        boolean matchesAbove = value.matches("^[0-9]+ and above$");

	        if (!matchesRange && !matchesAbove) {
	            addErrorMessage(txtboxName, "constraint.perTxnAmount.violated", "context", displayName, value);
	            return false;
	        }
	    }

	    return true;
	}


	
	/**
	 * This method checks that the value passed to it in the third parameter does not
	 * contain any characters, other than alphabets.  If it found any special characters in the value passed
	 * then it reports the error using the addErrorMessage Function
	 *
	 * @param txtboxName String contains the name of the textbox which is passed to the method
	 * @param displayName String contains the display name of the field which has to be printed
	 * while printing the errors
	 * @param value String contains the value which the user has entered at the front-end.
	 *
	 */
	public boolean checkStringValueWithoutSpace(String txtboxName, String displayName, String value) {
	
		value = checkInputValue(value);
		
		if(!checkSpaceValueEntered(txtboxName, displayName, value)) return false;
		
		if (!value.equals(""))
		{			
			String validStr = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";
			int strLen = value.length();		
			char charArray[] = value.toCharArray();
	
			for(int i=0;i<strLen;i++) {
				
				if((validStr.indexOf(charArray[i]))== -1) {
				
					addErrorMessage(txtboxName, "constraint.Alpha.violated", "context" , displayName, value);
					return false;				
				}
			}
			
			validStr = null;
		} 	
		return true;
	}
	
	/**
	 * This method checks that the value passed to it in the third parameter does not
	 * contain any characters, other than Numbers and comma.  If it found any alphabets in the value passed
	 * then it reports the error using the addErrorMessage Function
	 *
	 * @param txtboxName String contains the name of the textbox which is passed to the method
	 * @param displayName String contains the display name of the field which has to be printed
	 * while printing the errors
	 * @param value String contains the value which the user has entered at the front-end.
	 *
	 */
	public boolean checkNumericValueWithComma(String txtboxName, String displayName, String value) {
	
		value = checkInputValue(value);
		
		if(!checkSpaceValueEntered(txtboxName, displayName, value)) return false;
		
		if (!value.equals(""))
		{			
			String validStr = "0123456789,";
			int strLen = value.length();		
			char charArray[] = value.toCharArray();
	
			for(int i=0;i<strLen;i++) {
				
				if((validStr.indexOf(charArray[i]))== -1) {
				
					addErrorMessage(txtboxName, "constraint.Alpha.violated", "context" , displayName, value);
					return false;				
				}
			}
			
			validStr = null;
		} 	
		return true;
	}

	/**
	 * This method checks that the values received in second and third parameter are same.
	 * It compares both the value and if the values differ, it reports an error by calling
	 * addErrorMessage function.
	 *
	 * @param txtboxName1 String contains the name of the first textbox which is passed to the method
	 * @param txtboxName2 String contains the name of the seoncd textbox which is passed to the method	 
	 * @param displayName1 String contains the display name of the first field which has to be printed
	 * while printing the errors
	 * @param displayName2 String contains the display name of the second field which has to be printed
	 * while printing the errors	 
	 * @param value String contains the value of the first textbox which the user has entered at the front-end.
	 * @param value String contains the value of the second textbox which the user has entered at the front-end.	 
	 *
	 */
	public boolean compareTextboxes(String txtboxName1, String txtboxName2, String displayName1, String displayName2, String value1, String value2) {
	
		Map<String, String> map = new HashMap<String, String>();
		value1 = checkInputValue(value1);
		value2 = checkInputValue(value2);
		
		if(!(value1.trim().equals(value2.trim()))) {
			
			map.put("context", displayName1);
			map.put("fieldName", displayName2);
			addErrorMessage(txtboxName1, "constraint.EqualToField.violated", map, value1 + " - " + value2);
			map = null;
			return false;			
		}
		
		map = null;
		return true;		
	}
	
	// Numeric Validation Functions
	
	/**
	 * This method provides the functionality to check whether input value recieved is numeric
	 * If the input value recieved is not numeric, it reports an error by calling addErrorMessage
	 * function.
	 *
	 * @param txtboxName String contains the name of the textbox which is passed to the method
	 * @param displayName String contains the display name of the field which has to be printed
	 * while printing the errors
	 * @param value String contains the value which the user has entered at the front-end.
	 *
	 */
	public boolean checkNumericValue(String txtboxName, String displayName, String value) {
	
		value = checkInputValue(value);
		value = value.trim();
		try
		{
			Double dblVal = Double.valueOf(value);
		}
		catch(NumberFormatException nfe)
		{
			addErrorMessage(txtboxName,"constraint.Number.violated" ,"context", displayName, value);
			return false;
		}
		return true;
	}
	
	public boolean checkNumberValue(String txtboxName, String displayName, String value) {
		
		value = checkInputValue(value);
		value = value.trim();
		
		String validStr = "0123456789";
		int strLen = value.length();		
		char charArray[] = value.toCharArray();

		for(int i=0;i<strLen;i++) {
			
			if((validStr.indexOf(charArray[i]))== -1) {
				
				addErrorMessage(txtboxName,"constraint.Number.violated" ,"context", displayName, value);
				return false;				
			}
		}
		
		validStr = null;
		return true;
	}
	
	public boolean validateRGTNLength(String txtboxName, String displayName, String value) {
	    value = checkInputValue(value);

	    if (!checkSpaceValueEntered(txtboxName, displayName, value)) return false;

	    int length = value.length();

	    if (length != 14) {
	        Map<String, String> map = new HashMap<>();
	        map.put("context", displayName);
	        map.put("length", "14");
	        addErrorMessage(txtboxName, " Length should be exactly 14 characters.", map, value);
	        return false;
	    }

	    return true;
	}


	/**
	 * This method provides the functionality to check whether input value recieved is numeric
	 * If the input value recieved is not numeric, it reports an error by calling addErrorMessage
	 * function. Using this function provides the facility to print User Error messages.
	 *
	 * @param txtboxName String contains the name of the textbox which is passed to the method
	 * @param errMsg String contains the error message of the field which has to be printed
	 * while printing the errors.
	 * @param value String contains the value which the user has entered at the front-end.
	 *
	 */
	public boolean checkNumericValueUserMsg(String txtboxName, String errMsg, String value) {
	
		value = checkInputValue(value);
		value = value.trim();
		String validStr = "0123456789";
		int strLen = value.length();		
		char charArray[] = value.toCharArray();

		for(int i=0;i<strLen;i++) {
			
			if((validStr.indexOf(charArray[i]))== -1) {
				
				addErrorMessage(txtboxName, errMsg, value);
				return false;				
			}
		}
		
		validStr = null;
	
		return true;
	}	


	/**
	 * This method provides the functionality to check whether input value recieved is decimal
	 * value. If the input value recieved is not decimal value or if the value does not contain
	 * required number of digits after decimal point, which is passed to the function as a parameter,
	 * then it reports an error by calling addErrorMessage.
	 * function.
	 *
	 * @param txtboxName String contains the name of the textbox which is passed to the method
	 * @param displayName String contains the display name of the field which has to be printed
	 * while printing the errors
	 * @param value String contains the value which the user has entered at the front-end.
	 * @param decimalPoints int contains the number of decimal points which will be allowed
	 * after the decimal points.
	 *
	 */
	public boolean checkDecimalValue(String txtboxName, String displayName, String value, int decimalPoints) {
		
		Map<String, String> map = new HashMap<String, String>();
		value = checkInputValue(value);
		
		if(!checkSpaceValueEntered(txtboxName, displayName, value)) return false;
		
		int decIndex = value.indexOf(".");
		String decValue = null;
		
		if(decIndex == -1) {
			addErrorMessage(txtboxName, "constraint.Decimal.violated", "context", displayName, value);
			return false;
		}
		else {
			
			decValue = value.substring((decIndex+1),value.length());
			
			decIndex = decValue.indexOf(".");
		
			if(decIndex != -1) {
				addErrorMessage(txtboxName, "constraint.Decimal.violated", "context", displayName, value);
				return false;
			}
			
			/*if(decValue.length() < decimalPoints) {
				map.put("context", displayName);
				map.put("min", ""+decimalPoints);				
				addErrorMessage(txtboxName, "constraint.DecimalMinLength.violated", map, value);
				map = null;
				return false;
			}*/
			
			if(decValue.length() > decimalPoints) {
				map.put("context", displayName);
				map.put("max", ""+decimalPoints);				
				addErrorMessage(txtboxName, "constraint.DecimalMaxLength.violated", map, value);
				map = null;
				return false;
			}
		}
		
		try
		{
			Float fltVal = Float.valueOf(value);
		}
		catch(NumberFormatException nfe)
		{
			addErrorMessage(txtboxName,"constraint.Number.violated" ,"context", displayName, value);
			return false;
		}
		finally
		{
			decValue = null;
		}
		
		map=null;
		
		return true;
	}


	/**
	 * This method provides the functionality to check whether input value recieved is decimal
	 * value. If the input value recieved is not decimal value or if the value does not contain
	 * required number of digits after decimal point, which is passed to the function as a parameter,
	 * then it reports an error by calling addErrorMessage.
	 *
	 * @param txtboxName String contains the name of the textbox which is passed to the method
	 * @param displayName String contains the display name of the field which has to be printed
	 * while printing the errors
	 * @param value String contains the value which the user has entered at the front-end.
	 * @param beforeDecimal int contains the maximum allowed digits before decimal point.
	 * @param decimalPoints int contains the number of decimal points which will be allowed
	 * after the decimal points.
	 *
	 */
	public boolean checkDecimalDigits(String txtboxName, String displayName, String value, int beforeDecimal, int afterDecimal) {
	
		Map<String, String> map = new HashMap<String, String>();
		value = checkInputValue(value);
		
		if(!checkSpaceValueEntered(txtboxName, displayName, value)) return false;
		
		int indexValue = 0, lastIndex = value.lastIndexOf("."), beforeLength = 0;
		if(checkDecimalValue(txtboxName, displayName, value, afterDecimal)) { 

			beforeLength = value.substring(0,lastIndex).length();
			if(beforeLength > beforeDecimal) {
				
				map.put("context", displayName);
				map.put("max", ""+beforeDecimal);				
				addErrorMessage(txtboxName, "constraint.DecimalMaxNumberLength.violated", map, value);
				map = null;
				return false;
			}
		}
		
		map= null;
		
		return true;
	}

	public boolean checkIntegerValue(String txtboxName, String displayName, String value) {
	
		value = checkInputValue(value);
		
		if(!checkSpaceValueEntered(txtboxName, displayName, value)) return false;
		
		try
		{
			Integer intVal = Integer.valueOf(value);
		}
		catch(NumberFormatException nfe)
		{
			addErrorMessage(txtboxName, "constraint.Number.violated", "context", displayName, value);
			return false;
		}
		return true;	
	}

	/**
	 * This method checks that the value passed to it in the third parameter is numeric
	 * and is a positive value.  IF the value passed to it is a negative value, it reports
	 * the error by calling addErrorMessage function.
	 *
	 * @param txtboxName String contains the name of the textbox which is passed to the method
	 * @param displayName String contains the display name of the field which has to be printed
	 * while printing the errors
	 * @param value String contains the value which the user has entered at the front-end.
	 *
	 */
	public boolean checkIsPositive(String txtboxName, String displayName, String value) {
	
		value = checkInputValue(value);
		
		if(!checkSpaceValueEntered(txtboxName, displayName, value)) return false;
		
		int intVal=0;
		Double fltObj = null;
		
		try
		{
			fltObj = new Double(value);
			intVal = fltObj.intValue();
			
			if(intVal < 0) {
				
				addErrorMessage(txtboxName, "constraint.NotNegative.violated", "context", displayName, value);
				return false;
			}
			
		}
		catch(NumberFormatException nfe)
		{
			addErrorMessage(txtboxName, "constraint.Number.violated", "context", displayName, value);
			return false;
		}
		finally
		{
			fltObj = null;
		}
		
		return true;
	}
	
	
	/**
	 * This function checks the value received, for it to be a valid date.  It returns true
	 * if the value received is a valid date. If the value received is not a valid date it reports
	 * error by calling addErrorMessage function. This function is called by isDate function.
	 *
	 * @see SiteValidations#isDate (String txtboxName, String displayName,String day, String month, String year)	 	 	 	 	 	 	 
	 *
	 */
	
	private boolean isDay() {
		int month = 0, day = 0, year = 0, currentyear = 0;
		GregorianCalendar gcal = new GregorianCalendar();
		
		try
		{
			month = Integer.valueOf(getMonth()).intValue();
			day = Integer.valueOf(getDate()).intValue();
			year = Integer.valueOf(getYear()).intValue();
		}
		catch(Exception e)
		{
			return false;
		}
		
		if(month == 2) {
		
			if(gcal.isLeapYear(year)){
			
				if(day < 1 || day > 29)
					return false;
			}
			else {
				
				if(day < 1 || day > 28)
					return false;
			}
		}
		
		if(month == 1 || month == 3 || month == 5 || month == 7 || month == 8 || month == 10 || month == 12) {
		
				if(day < 1 || day > 31)
					return false;
		}
		else {
		
				if(day < 1 || day > 30)
					return false;		
		}
		
		gcal = null;
		return true;
	}
	
	/**
	 * This function checks the value received, for it to be a valid month.  It returns true
	 * if the value received is a valid month. If the value received is not a valid month it reports
	 * error by calling addErrorMessage function. This function is called by isDate function.
	 *
	 * @see SiteValidations#isDate (String txtboxName, String displayName,String day, String month, String year)	 	 	 	 	 	 	 
	 *
	 */
	 
	private boolean isMonth() {
	
		int month = 0;
		try {
			month = Integer.valueOf(getMonth()).intValue();
		}
		catch(Exception e) {
			return false;
		}
		
		if((month < 1) || (month > 12))
			return false;
			
		return true;
	}
	
	/**
	 * This function checks the value received, for it to be a valid year.  It returns true
	 * if the value received is a valid year. If the value received is not a valid year it reports
	 * error by calling addErrorMessage function. This function is called by isDate function.
	 *
	 * @see SiteValidations#isDate (String txtboxName, String displayName,String day, String month, String year)	 	 	 	 	 	 	 
	 *
	 */
	 
	private boolean isYear () {
	
		int currentyear = 0, year = 0;
		
		try {
			year = (Integer.valueOf(getYear())).intValue();
		}
		catch(Exception e) {
			return false;
		}
		
		GregorianCalendar gcal = new GregorianCalendar();
		currentyear = gcal.get(Calendar.YEAR);
		
		if((year < (currentyear - 150)) || (year > (currentyear + 100)))
			return false;
		
		return true;
	}
	
	
	/**
	 * This function calls all the three date validation functions 
	 * such as isDay(), isMonth() and isYear()  If all these three functions return true, then only this function
	 * returns true, otherwise it reports an error by calling addErrorMessage function.
	 *
	 */
	 
	public boolean isDate (String txtboxName, String displayName,String day, String month, String year) {
	
		day = checkInputValue(day);
		month = checkInputValue(month);
		year = checkInputValue(year);
		
		if(!checkSpaceValueEntered(txtboxName, displayName, day)) return false;
		if(!checkSpaceValueEntered(txtboxName, displayName, month)) return false;
		if(!checkSpaceValueEntered(txtboxName, displayName, year)) return false;
		
		setDate(day);
		setMonth(month);
		setYear(year);
		
		if(!(isDay() && isMonth() && isYear())) {
			addErrorMessage(txtboxName,"constraint.AssertValid.violated", "context", displayName, day + "-" + month + "-" + year);
			return false;
		}
		else{
			
			return true;
		}
	}
	
	
	
	
	// LoginID and Password validation Functions

	/**
	 * This function is designed to validate the login Id of the site.  As per the RG Login ID validation
	 * a loginid should have length of minimum 3 andm maximum of 20 characters and it should start with an 
	 * alphabet. If the above conditions are satisfied then this functions returns true, otherwise it reports
	 *  an error by calling addErrorMessage function.
	 *
	 * @param txtboxName String contains the name of the textbox which is passed to the method
	 * @param displayName String contains the display name of the field which has to be printed
	 * while printing the errors
	 * @param value String contains the value which the user has entered at the front-end.
	 *
	 */
	 
	public boolean checkValidLoginID(String txtboxName, String displayName, String value) {
	
		Map<String, String> map = new HashMap<String, String>();
		value = checkInputValue(value);
		String validStr = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ@.-_~+0123456789";

		int strLen = 0;		
		char charArray[] = value.toCharArray();
			
		strLen = value.length();
		if((strLen < 3)) {
			
			map.put("context", displayName);
			map.put("min", "3");
			addErrorMessage(txtboxName, "constraint.Min.violated", map, value);
			map = null;
			return false;
		}		
		else if((strLen > 100)) {
			
			map.put("context", displayName);
			map.put("max", "100");
			addErrorMessage(txtboxName, "constraint.Max.violated", map, value);
			map = null;
			return false;
		}
		
		for(int i=0;i<strLen;i++) {
			
			if((validStr.indexOf(charArray[i]))== -1) {
			
				addErrorMessage(txtboxName, "constraint.AlphaNumericwithUnderscore.violated", "context", displayName, value);
				return false;				
			}
		}		
		
		validStr = null;
		map= null;
		
		return true;
	}
	
	/**
	 * This function is designed to validate the password of the site.  As per the RG password validation
	 * a password should have length of minimum 8 andm maximum of 20 characters. 
	 * If the above conditions are satisfied then this functions returns true, otherwise it reports
	 * an error by calling addErrorMessage function.
	 *
	 * @param txtboxName String contains the name of the textbox which is passed to the method
	 * @param displayName String contains the display name of the field which has to be printed
	 * while printing the errors
	 * @param value String contains the value which the user has entered at the front-end.
	 *
	 */
	 
	public boolean checkValidPassword(String txtboxName, String displayName, String value) {
		
		Map<String, String> map = new HashMap<String, String>();
		value = checkInputValue(value);
		int strLen = value.length();

		if(value.equals("") || strLen < 1)
		{
			addErrorMessage(txtboxName, "constraint.NotBlank.violated" , "context" , displayName, value);
			return false;	
		}
		
		if((strLen < 8) || (strLen > 20)) 
		{
			map.put("context", displayName);
			map.put("min", "8");				
			map.put("max", "20");
			addErrorMessage(txtboxName, "constraint.Length.violated", map, value);
			map = null;
			return false;
		}
		
		//String validStr = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ.0123456789([@#$%^&+=])";
		String validStr = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789@#$!";
		char charArray[] = value.toCharArray();
		
		for(int i=0;i<strLen;i++)
		{
			if((validStr.indexOf(charArray[i]))== -1)
			{
				map.put("context", displayName);
				//map.put("expression", "[@#\\$%^&+=]");		
				map.put("expression", "@#\\$!");		
				addErrorMessage(txtboxName, "constraint.SpecialCharacterAllowed.violated", map, value);
				map = null;
				return false;				
			}
		}

		//below regex pattern checks that the password should have atleast one special character should be alphanumeric and cannot have 2 consecutive special charcters
		//Pattern p = Pattern.compile("(?=.*\\d)(?=.*[A-Za-z])(?=.*[^A-Za-z0-9\\s]).");
		
		//below regex pattern checks that the password should have atleast one special character and one capital letter and should be alphanumeric and cannot have 2 consecutive special charcters
		Pattern p = Pattern.compile("(?=.*\\d)(?=.*[a-z])(?=.*[A-Z])(?=.*[^A-Za-z0-9\\s]).");
				
		Matcher m = p.matcher(value);

		if (!m.find())
		{
			addErrorMessage(txtboxName,"constraint.Password.violated", "context", displayName, value);
			return false;
		}
		
		//below regex captures any 2 consecutive special characters entered
		Pattern p1 =  Pattern.compile("[^A-Za-z0-9][^A-Za-z0-9!\\$@#]");
		Matcher m1 = p1.matcher(value);
		if(m1.find()) 
		{
			map.put("context", displayName);
			//map.put("expression", "[@#\\$%^&+=]");				
			map.put("expression", "@#\\$!");				
			addErrorMessage(txtboxName, "constraint.SpecialCharacterAllowed.violated", map, value);
			map = null;
			return false;				
		}

		map = null;
		
		return true;
	}	
	
	public boolean checkValidPasswordNew(String txtboxName, String displayName, String value) {
		
		Map<String, String> map = new HashMap<String, String>();
		value = checkInputValue(value);
		int strLen = value.length();

		if(value.equals("") || strLen < 1)
		{
			addErrorMessage(txtboxName, "constraint.NotBlank.violated" , "context" , displayName, value);
			return false;	
		}
		
		if((strLen < 10) || (strLen > 20)) 
		{
			map.put("context", displayName);
			map.put("min", "10");				
			map.put("max", "20");
			addErrorMessage(txtboxName, "constraint.Length.violated", map, value);
			map = null;
			return false;
		}
		
		//String validStr = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ.0123456789([@#$%^&+=])";
		String validStr = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789@#$!";
		char charArray[] = value.toCharArray();
		
		for(int i=0;i<strLen;i++)
		{
			if((validStr.indexOf(charArray[i]))== -1)
			{
				map.put("context", displayName);
				//map.put("expression", "[@#\\$%^&+=]");		
				map.put("expression", "@#\\$!");		
				addErrorMessage(txtboxName, "constraint.SpecialCharacterAllowed.violated", map, value);
				map = null;
				return false;				
			}
		}

		//below regex pattern checks that the password should have atleast one special character should be alphanumeric and cannot have 2 consecutive special charcters
		//Pattern p = Pattern.compile("(?=.*\\d)(?=.*[A-Za-z])(?=.*[^A-Za-z0-9\\s]).");
		
		//below regex pattern checks that the password should have atleast one special character and one capital letter and should be alphanumeric and cannot have 2 consecutive special charcters
		Pattern p = Pattern.compile("(?=.*\\d)(?=.*[a-z])(?=.*[A-Z])(?=.*[^A-Za-z0-9\\s]).");
				
		Matcher m = p.matcher(value);

		if (!m.find())
		{
			addErrorMessage(txtboxName,"constraint.Password.violated", "context", displayName, value);
			return false;
		}
		
		//below regex captures any 2 consecutive special characters entered
		Pattern p1 =  Pattern.compile("[^A-Za-z0-9][^A-Za-z0-9!\\$@#]");
		Matcher m1 = p1.matcher(value);
		if(m1.find()) 
		{
			map.put("context", displayName);
			//map.put("expression", "[@#\\$%^&+=]");				
			map.put("expression", "@#\\$!");				
			addErrorMessage(txtboxName, "constraint.SpecialCharacterAllowed.violated", map, value);
			map = null;
			return false;				
		}

		map = null;
		
		return true;
	}
	
	public boolean checkValidPasswordNewWithMinLength8(String txtboxName, String displayName, String value) {
		
		Map<String, String> map = new HashMap<String, String>();
		value = checkInputValue(value);
		int strLen = value.length();

		if(value.equals("") || strLen < 1)
		{
			addErrorMessage(txtboxName, "constraint.NotBlank.violated" , "context" , displayName, value);
			return false;	
		}
		
		if((strLen < 8) || (strLen > 35)) 
		{
			map.put("context", displayName);
			map.put("min", "8");				
			map.put("max", "35");
			addErrorMessage(txtboxName, "constraint.Length.violated", map, value);
			map = null;
			return false;
		}
		
		//String validStr = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ.0123456789([@#$%^&+=])";
		//String validStr = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789@#$!";
		String validStr = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789.~!@#$^&*_={}[]";
		
		char charArray[] = value.toCharArray();
		
		for(int i=0;i<strLen;i++)
		{
			if((validStr.indexOf(charArray[i]))== -1)
			{
				map.put("context", displayName);
				//map.put("expression", "[@#\\$%^&+=]");		
				//map.put("expression", "@#\\$!");
				map.put("expression", ".~!@#\\$^&*_={}[]");
				addErrorMessage(txtboxName, "constraint.SpecialCharacterAllowed.violated", map, value);
				map = null;
				return false;				
			}
		}

		//below regex pattern checks that the password should have atleast one special character should be alphanumeric and cannot have 2 consecutive special charcters
		//Pattern p = Pattern.compile("(?=.*\\d)(?=.*[A-Za-z])(?=.*[^A-Za-z0-9\\s]).");
		
		//below regex pattern checks that the password should have atleast one special character and one capital letter and should be alphanumeric and cannot have 2 consecutive special charcters
		Pattern p = Pattern.compile("(?=.*\\d)(?=.*[a-z])(?=.*[A-Z])(?=.*[^A-Za-z0-9\\s]).");
				
		Matcher m = p.matcher(value);

		if (!m.find())
		{
			addErrorMessage(txtboxName,"constraint.Password.violated", "context", displayName, value);
			return false;
		}
		
		//below regex captures any 2 consecutive special characters entered
		//Pattern p1 =  Pattern.compile("[^A-Za-z0-9][^A-Za-z0-9!\\$@#]");
		Pattern p1 =  Pattern.compile("[^A-Za-z0-9][^A-Za-z0-9.~!@#\\$^&*_={}\\[\\]]");
		Matcher m1 = p1.matcher(value);
		if(m1.find()) 
		{
			map.put("context", displayName);
			//map.put("expression", "[@#\\$%^&+=]");				
			//map.put("expression", "@#\\$!");
			map.put("expression", ".~!@#\\$^&*_={}[]");
			addErrorMessage(txtboxName, "constraint.SpecialCharacterAllowed.violated", map, value);
			map = null;
			return false;				
		}

		map = null;
		
		return true;
	}
	
	
	/**
	 * This function is designed to validate the password of the site.  As per the RG password validation
	 * a password should have length of minimum 8 andm maximum of 20 characters. 
	 * If the above conditions are satisfied then this functions returns true, otherwise it reports
	 * an error by calling addErrorMessage function.
	 *
	 * @param txtboxName String contains the name of the textbox which is passed to the method
	 * @param displayName String contains the display name of the field which has to be printed
	 * while printing the errors
	 * @param value String contains the value which the user has entered at the front-end.
	 *
	 */
	 
	public boolean checkValidPasswordForAdmin(String txtboxName, String displayName, String value) {
		
		Map<String, String> map = new HashMap<String, String>();
		value = checkInputValue(value);
		int strLen = value.length();

		if(value.equals("") || strLen < 1)
		{
			addErrorMessage(txtboxName, "constraint.NotBlank.violated" , "context" , displayName, value);
			return false;	
		}
		
		if((strLen < 10) || (strLen > 20)) 
		{
			map.put("context", displayName);
			map.put("min", "10");				
			map.put("max", "20");
			addErrorMessage(txtboxName, "constraint.Length.violated", map, value);
			map = null;
			return false;
		}
		
		//String validStr = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ.0123456789([@#$%^&+=])";
		String validStr = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789@#$!";
		String restrictStr = "'\"*<>+=-";
		char charArray[] = value.toCharArray();
		
		/*for(int i=0;i<strLen;i++)
		{
			if((validStr.indexOf(charArray[i]))== -1)
			{
				map.put("context", displayName);
				//map.put("expression", "[@#\\$%^&+=]");		
				map.put("expression", "@#\\$!");		
				addErrorMessage(txtboxName, "constraint.SpecialCharacterAllowed.violated", map, value);
				map = null;
				return false;				
			}
		}*/
		
		//check restricted values
		for(int i=0;i<strLen;i++)
		{
			if((restrictStr.indexOf(charArray[i])) > -1)
			{
				map.put("context", displayName);
	
				map.put("expression","'\"*<>+=-");		
				addErrorMessage(txtboxName, "constraint.SpecialCharacterRestricted.violated", map, value);
				map = null;
				return false;				
			}
		}

		//below regex pattern checks that the password should have atleast one special character should be alphanumeric and cannot have 2 consecutive special charcters
		//Pattern p = Pattern.compile("(?=.*\\d)(?=.*[A-Za-z])(?=.*[^A-Za-z0-9\\s]).");
		
		//below regex pattern checks that the password should have atleast one special character and one capital letter and should be alphanumeric and cannot have 2 consecutive special charcters
		Pattern p = Pattern.compile("(?=.*\\d)(?=.*[a-z])(?=.*[A-Z])(?=.*[^A-Za-z0-9\\s]).");
				
		Matcher m = p.matcher(value);

		if (!m.find())
		{
			addErrorMessage(txtboxName,"constraint.Password.violated", "context", displayName, value);
			return false;
		}
		
		//below regex captures any 2 consecutive special characters entered
		/*Pattern p1 =  Pattern.compile("[^A-Za-z0-9][^A-Za-z0-9!\\$@#]");
		Matcher m1 = p1.matcher(value);
		if(m1.find()) 
		{
			map.put("context", displayName);
			//map.put("expression", "[@#\\$%^&+=]");				
			map.put("expression", "@#\\$!");				
			addErrorMessage(txtboxName, "constraint.SpecialCharacterAllowed.violated", map, value);
			map = null;
			return false;				
		}*/

		map = null;
		
		return true;
	}
	

	/**
	 * This function is designed to validate the password of the site for login page.  As per the RG password validation
	 * a password should have length of minimum 8 andm maximum of 20 characters. 
	 * If the above conditions are satisfied then this functions returns true, otherwise it reports
	 * an error by calling addErrorMessage function.
	 *
	 * @param txtboxName String contains the name of the textbox which is passed to the method
	 * @param displayName String contains the display name of the field which has to be printed
	 * while printing the errors
	 * @param value String contains the value which the user has entered at the front-end.
	 *
	 * This method is to allow existing customer to login with thery old password polick
	 */
	
	public boolean checkValidLoginPassword(String txtboxName, String displayName, String value, String psType) {
		
		Map<String, String> map = new HashMap<String, String>();
		value = checkInputValue(value);
		int strLen = value.length();

		if(value.equals("") || strLen < 1)
		{
			addErrorMessage(txtboxName, "constraint.NotBlank.violated" , "context" , displayName, value);
			return false;	
		}
		
		if((strLen < 10) || (strLen > 20)) 
		{
			map.put("context", displayName);
			map.put("min", "10");				
			map.put("max", "20");
			
			if("OP".equals(psType))
				addErrorMessage(txtboxName, "constraint.oldpassword.violated", map, value);
			else
				addErrorMessage(txtboxName, "constraint.Length.violated", map, value);
			
			map = null;
			return false;
		}
		
		//String validStr = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ.0123456789([@#$%^&+=])";
		String validStr = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789@#$!%&*";
		char charArray[] = value.toCharArray();
		
		for(int i=0;i<strLen;i++)
		{
			if((validStr.indexOf(charArray[i]))== -1)
			{
				map.put("context", displayName);
				//map.put("expression", "[@#\\$%^&+=]");		
				map.put("expression", "@#\\$!%&*");		
				if("OP".equals(psType))
				{
					addErrorMessage(txtboxName,"constraint.Password.current", "context", displayName, value);
				}
				else
				{
					addErrorMessage(txtboxName, "constraint.SpecialCharacterAllowed.violated", map, value);
				}
				map = null;
				return false;				
			}
		}

		//below regex pattern checks that the password should have atleast one special character should be alphanumeric and cannot have 2 consecutive special charcters
		Pattern p = Pattern.compile("(?=.*\\d)(?=.*[A-Za-z])(?=.*[^A-Za-z0-9\\s]).");
		
		//below regex pattern checks that the password should have atleast one special character and one capital letter and should be alphanumeric and cannot have 2 consecutive special charcters
		//Pattern p = Pattern.compile("(?=.*\\d)(?=.*[a-z])(?=.*[A-Z])(?=.*[^A-Za-z0-9\\s]).");
				
		Matcher m = p.matcher(value);

		if (!m.find())
		{
			if("OP".equals(psType))
			{
				addErrorMessage(txtboxName,"constraint.Password.current", "context", displayName, value);
			}
			else
			{
				addErrorMessage(txtboxName,"constraint.Password.violated", "context", displayName, value);
			}
			
			return false;
		}
		
		//below regex captures any 2 consecutive special characters entered
		Pattern p1 =  Pattern.compile("[^A-Za-z0-9][^A-Za-z0-9!\\@#$!%&*]");
		Matcher m1 = p1.matcher(value);
		if(m1.find()) 
		{
			map.put("context", displayName);
			//map.put("expression", "[@#\\$%^&+=]");				
			map.put("expression", "@#\\$!%&*");				
			addErrorMessage(txtboxName, "constraint.SpecialCharacterAllowed.violated", map, value);
			map = null;
			return false;				
		}

		map = null;
		
		return true;
	}
	
	
	public boolean checkValidPasswordv0(String txtboxName, String displayName, String value) {
		
		Map<String, String> map = new HashMap<String, String>();
		value = checkInputValue(value);
		int strLen = value.length();

		if(value.equals("") || strLen < 1)
		{
			addErrorMessage(txtboxName, "constraint.NotBlank.violated" , "context" , displayName, value);
			return false;	
		}
		
		if((strLen < 8) || (strLen > 20)) 
		{
			map.put("context", displayName);
			map.put("min", "8");				
			map.put("max", "20");
			addErrorMessage(txtboxName, "constraint.Length.violated", map, value);
			map = null;
			return false;
		}
		
		String validStr = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ.0123456789([@#$%^&+=])";
		char charArray[] = value.toCharArray();
		
		for(int i=0;i<strLen;i++)
		{
			if((validStr.indexOf(charArray[i]))== -1)
			{
				map.put("context", displayName);
				map.put("expression", "[@#\\$%^&+=]");				
				addErrorMessage(txtboxName, "constraint.SpecialCharacterAllowed.violated", map, value);
				map = null;
				return false;				
			}
		}

		//below regex pattern checks that the password should have atleast one special character should be alphanumeric and cannot have 2 consecutive special charcters
		Pattern p = Pattern.compile("(?=.*\\d)(?=.*[A-Za-z])(?=.*[^A-Za-z0-9\\s]).");
		Matcher m = p.matcher(value);

		if (!m.find())
		{
			addErrorMessage(txtboxName,"constraint.Password.violated", "context", displayName, value);
			return false;
		}
		
		//below regex captures any 2 consecutive special characters entered
		Pattern p1 =  Pattern.compile("[^A-Za-z0-9][^A-Za-z0-9]");
		Matcher m1 = p1.matcher(value);
		if(m1.find()) 
		{
			map.put("context", displayName);
			map.put("expression", "[@#\\$%^&+=]");				
			addErrorMessage(txtboxName, "constraint.SpecialCharacterAllowed.violated", map, value);
			map = null;
			return false;				
		}

		map = null;
		
		return true;
	}

	/**
	 * This method validates (primary key types) ID fields, where only alphabets, numbers and 
	 * underscores are allowed as a input value.  If it contains any other characters apart
	 * from the one mentioned above, then it reports the error using the addErrorMessage Function
	 *
	 * @param txtboxName String contains the name of the textbox which is passed to the method
	 * @param displayName String contains the display name of the field which has to be printed
	 * while printing the errors
	 * @param value String contains the value which the user has entered at the front-end.
	 *
	 */
	public boolean checkIDValue(String txtboxName, String displayName, String value) {
	
		value = checkInputValue(value);
		String validStr = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789_";
		int strLen = value.length();		
		char charArray[] = value.toCharArray();

		for(int i=0;i<strLen;i++) {
			
			if((validStr.indexOf(charArray[i]))== -1) {
			
				addErrorMessage(txtboxName, "constraint.AlphaNumericwithUnderscore.violated", "context", displayName, value);
				return false;				
			}
		}
		
		validStr = null;
	
		return true;
	}
	
	/**
	 * This function is basically designed for multiple controls like checkboxes.  This validation function
	 * makes sure that atleast one checkbox is selected.  As this function receives values of checkboxes in a
	 * vector, it checks the values and if all the values are null, it reports an error by calling addErrorMessage.
	 *
	 * @param controlName String contains the name of the control which is passed to the method
	 * @param errMsg String contains the display name of the field which has to be printed
	 * while printing the errors
	 * @param value Vector contains the values of the controls which the user has selected.
	 *
	 */
	 
	 public boolean checkOneOfMultipleControls(String controlName,String errMsg, Vector value) {
	 
	 	int ctr = 0;

		for(int i=0;i<value.size();i++) {
			if(value.get(i)!=null) {
				ctr++;
				if(((String)value.get(i)).equals("null")) {
					ctr--;
				}				
			}
		}
		
		if(ctr <= 0) {
			addErrorMessage(controlName, errMsg, value.toString());
			return false;
		}
		
		return true;
	 }
	
	/**
	 * This function is basically designed for Checking if the value passes is 
	 * valid or invalid.
	 *
	 */
	public boolean checkCustomValidCharUserMsg(String txtboxName, String errMsg, String validString, String value)
    {
        value = checkInputValue(value);
        validString = checkInputValue(validString);
        int len = validString.length();
        if(len < 1)
        {
            addErrorMessage(txtboxName, "constraint.NotNull.violated", value);
            return false;
        }
        int strLen = value.length();
        char charArray[] = value.toCharArray();
        for(int i = 0; i < strLen; i++)
            if(validString.indexOf(charArray[i]) == -1)
            {
                addErrorMessage(txtboxName, errMsg, value);
                return false;
            }

        validString = null;
        return true;
    }

	/**
	 * This function is basically designed for Password and login Id entered cannot be the same 
	 *
	 */
	public boolean compareTextboxesNotSame(String txtboxName1, String txtboxName2, String displayName1, String displayName2, String value1, String value2) 
	{
		Map<String, String> map = new HashMap<String, String>();
		value1 = checkInputValue(value1);
		value2 = checkInputValue(value2);
		
		if((value1.trim().equals(value2.trim()))) {
			
			map.put("context", displayName1);
			map.put("fieldName", ""+displayName2);				
			addErrorMessage(txtboxName1, "constraint.NotEqualToField.violated", map, value1 + " - " + value2);
			map = null;
			return false;			
		}
		map = null;
		return true;		
	}
	
	/**
	 * This function is designed to check if user has entered a default non acceptable value
	 *
	 */
	public boolean checkValueEntered(String txtboxName, String displayName, String value, String defaultValue) {
	
		String value1 = checkInputValue(value);
		String value2 = checkInputValue(defaultValue);
		
		if((value1.trim().equalsIgnoreCase(value2.trim()))) {
		
			addErrorMessage(txtboxName, "constraint.AssertValid.violated", "context", displayName, value);
			return false;			
		}
		return true;
	}

	/**
	 * The toString method implementation for Partner Class
	 */
	public String toString() {
		return "No. of errors : "+errorCount;	
	
	}
	
	// Accessor Methods for SiteValidations Class
	
	public void setErrorRowColor(String errorRowColor) {
		this.errorRowColor = errorRowColor;	
	}

	public void setDefaultColor(String defaultRowColor) {
		this.defaultRowColor = defaultRowColor;	
	}
	
	public String getRowColor(String txtboxName) {
		txtboxName = (checkInputValue(txtboxName)).trim();
		if(errorMessages.containsKey(txtboxName))
			return this.errorRowColor;
		else
			return this.defaultRowColor;
	}
	
	public String getErrorMessage(String fieldName) {
		String val = "";
		fieldName = (checkInputValue(fieldName)).trim();
		
		if(errorMessages != null){
			val = checkInputValue((String)errorMessages.get(fieldName));
		}
		
		return val;
	}
	
	private void setDate(String day) {
		this.day = day;
	}
	
	private String getDate() {
		return day;
	}
	
	private void setMonth(String month) {
		this.month = month;
	}
	
	private String getMonth() {
		return month;
	}
	
	private void setYear(String year) {
		this.year = year;
	}
	
	private String getYear() {
		return year;
	}

	public void setMsgTxtColor(String txtColor) {
		this.msgTxtColor = txtColor;
	}
	
	public String getMsgTxtColor() {
		return msgTxtColor;
	}
	
	//Token related methods Used to add and remove and match form tokens
	public void setToken(String value) {
		this.token.put(value, value);
	}
	
	public void setToken(String groupId, String tokenId, String tokenVal) {
		RGUserController usrCntrl = new RGUserController();
		usrCntrl.setTokenValue(groupId, tokenId, tokenVal);
	}

	public String getToken(String value) {
		return (String)this.token.get(value);
	}
	
	public void removeToken(String value)
	{
		this.token.remove(value);
	}
	
	public void clearToken()
	{
		this.token.clear();
	}
	
	public boolean matchToken(String value)
	{
		if((String)this.token.get(value) != null)
		{
			removeToken(value);
			return true;
		}
		else
		{
			return false;
		}
	}
	
	public boolean matchToken(String groupId, String tokenId, String tokenVal)
	{
		RGUserController usrCntrl = new RGUserController();
		
		if(usrCntrl.matchTokenVal(groupId, tokenId, tokenVal))
		{
			return true;
		}
		else
		{
			return false;
		}
	}
	
	public String printToken()
	{
		return this.token.toString();
	}	
	//End Token related methods Used to add and remove and match form tokens
	
	/**
	 * This function is designed to check if user has entered a default non acceptable value
	 *
	 */
	public boolean checkSpaceValueEntered(String txtboxName, String displayName, String value) {
	
		value = checkInputValue(value);
		
		//if( (value.substring(0,1)).equalsIgnoreCase("") | (value.substring(value.length()-1,1)).equalsIgnoreCase("")) 
		if(value.startsWith(" ")) 
		{		
			addErrorMessage(txtboxName, "constraint.StartEndSpace.violated", "context", displayName, value);
			return false;			
		}
		else if (value.endsWith(" "))
		{
			addErrorMessage(txtboxName, "constraint.StartEndSpace.violated", "context", displayName, value);
			return false;	
		}

		return true;
	}
	
	public boolean checkWalletFormat(String txtboxName, String displayName, String value) {
	    
	    value = checkInputValue(value);

	    // WalletName~CountryCode-MobileNumber
	    String regex = "^[a-zA-Z0-9\\- ]+~\\d{1,4}-\\d{6,15}$";

	    if (!value.matches(regex)) {
	        addErrorMessage(txtboxName,"Invalid Wallet Format", "context",displayName,value);
	        return false;
	    }

	    return true;
	}
	
	// To validate whether the vpaName and VpaID are equal to the paymentDetails input i.e:- paymentDetails = vpaName~vpaId
	
	public boolean validatePaymentDetailsParts(String paymentDetails, String vpaName, String vpaId) {
	    
	    paymentDetails = checkInputValue(paymentDetails);
	    vpaName = checkInputValue(vpaName);
	    vpaId = checkInputValue(vpaId);

	    if (paymentDetails == null || !paymentDetails.contains("~")) {
	        addErrorMessage("paymentDetails", "Invalid Wallet Format , Please Contact Alfanow Support", "context", "Payment Details", paymentDetails);
	        return false;
	    }

	    String[] parts = paymentDetails.split("~", 2);

	    if (parts.length != 2) {
	        addErrorMessage("paymentDetails", "Invalid Wallet Format, Please Contact Alfanow Support", "context", "Payment Details", paymentDetails);
	        return false;
	    }

	    String extractedVpaName = parts[0].trim();
	    String extractedVpaId = parts[1].trim();

	    boolean valid = true;

	    if (!extractedVpaName.equals(vpaName)) {
	        addErrorMessage("vpaName", "vpaName mismatch with paymentDetails", "context", "vpaName", vpaName);
	        valid = false;
	    }

	    if (!extractedVpaId.equals(vpaId)) {
	        addErrorMessage("vpaId", "vpaId mismatch with paymentDetails", "context", "vpaId", vpaId);
	        valid = false;
	    }

	    return valid;
	}

	public boolean validateVpaIdFormatAndHandleError(String txtboxName,String displayName,String vpaId,int recvMinMobileNo,int recvMaxMobileNo) {
	    	  
		vpaId = checkInputValue(vpaId);
	    
	    // Check format: digits(1-3) - based on country master length defintion
	    String regex = "^\\d{1,3}-\\d+$";
	    if (!vpaId.matches(regex)) {
	        addErrorMessage(txtboxName, "Invalid vpaId format","context", displayName, vpaId);
	        return false;
	    }
	    
	    String[] parts = vpaId.split("-");
	    String countryCode = parts[0];
	    String numberPart = parts[1];
	    
	 // Validate country code length (should be between 1 and 3 digits)
	    if (countryCode.length() < 1 || countryCode.length() > 3) {
	        addErrorMessage(
	            txtboxName,
	            "Country code in vpaId should be between 1 and 3 digits.",
	            "context",
	            displayName,
	            countryCode
	        );
	        return false;
	    }

	    // Validate number part length against recvMinMobileNo and recvMaxMobileNo
	    if (numberPart.length() < recvMinMobileNo || numberPart.length() > recvMaxMobileNo) {
	        addErrorMessage(
	            txtboxName,
	            "Phone number in vpaId should be between " + recvMinMobileNo + " and " + recvMaxMobileNo + " digits",
	            "context",
	            displayName,
	            numberPart
	        );
	        return false;
	    }

	    
	    return true;

	}
	
	public boolean validatePercentage(String txtboxName, String displayName, String value, int minLength, int maxLength) {
	    value = checkInputValue(value);
	    if (value != null) {
	        value = value.trim();
	    }

	    if (value == null || value.length() < minLength || value.length() > maxLength) {
	        addErrorMessage(txtboxName, "Percentage must be between 0 and 100", "context", displayName, value);
	        return false;
	    }

	    try {
	        float percent = Float.parseFloat(value);
	        if (percent < 0 || percent > 100) {
	            addErrorMessage(txtboxName, "Percentage must be between 0 and 100", "context", displayName, value);
	            return false;
	        }
	    } catch (NumberFormatException e) {
	        addErrorMessage(txtboxName, "Invalid number format", "context", displayName, value);
	        return false;
	    }

	    return true;
	}


	
	public boolean checkValidColorCode(String txtboxName, String displayName, String value)
	{
		Map<String, String> map = new HashMap<String, String>();
		value = checkInputValue(value);
		String validStr = "#abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
		int strLen = value.length();		
		char charArray[] = value.toCharArray();

		for(int i=0;i<strLen;i++){			
			
			if((validStr.indexOf(charArray[i]))== -1){
				
				map.put("context", displayName);
				map.put("char", "" + charArray[i]);				
				addErrorMessage(txtboxName, "constraint.SpecialCharacter.violated", map, value);
				map = null;
				return false;				
			}
		}
		
		if(value.indexOf("#")>1){
			
			addErrorMessage(txtboxName, "constraint.AssertValid.violated", "context", displayName, value);	
			return false;	
		}

		if(value.indexOf("#")==-1){
			
			addErrorMessage(txtboxName, "constraint.FirstChar.violated", "context", displayName, value);	
			return false;
		}
		
		validStr = null;
		map = null;
	
		return true;
	}	
	
	public boolean validateGender(String txtboxName, String displayName, String value)
	{

		value = checkInputValue(value);
		
		if (value.trim().equals("")) 	return true;
	
		return checkStringValue(txtboxName, displayName, value);		
	}
	
	public boolean validateDOB(String dayTxtboxName, String monthTxtboxName, String yearTxtboxName, String dayDisplayName, String monthDisplayName, String yearDisplayName, String day, String month, String year)
	{
		Map<String, String> map = new HashMap<String, String>();
		day 	= checkInputValue(day);
		month 	= checkInputValue(month);
		year 	= checkInputValue(year);
		
		//Calendar userDate= Calendar.getInstance();		
		
		//Calendar currentDate= Calendar.getInstance();
		
		if (!day.equals("") && !month.equals("") && !year.equals(""))
		{	
			if(!isDate(dayTxtboxName, dayDisplayName, day, month, year)) return true;
			if(!checkNumericValueUserMsg(dayTxtboxName, dayDisplayName, day)) return false;		
			if(!checkNumericValueUserMsg(monthTxtboxName, monthDisplayName, month)) return false;		
			if(!checkNumericValueUserMsg(yearTxtboxName, yearDisplayName, year)) return false;
			
		/*	userDate.clear();
			userDate.set(Integer.parseInt(year),Integer.parseInt(month),Integer.parseInt(day));
			if(Math.round((userDate.getTimeInMillis()-currentDate.getTimeInMillis())/(86400000)) > -6575)
			{					
				map.put("context", yearDisplayName);
				map.put("min", "18");
				addErrorMessage(yearTxtboxName, "constraint.Age.violated", map, year);
				map = null;
				return false;
			}*/
			int age = -1;
			String dob = year + "-"+ month + "-"+ day;
			String dateFormat = "yyyy-MM-dd";
			try
			{
				SimpleDateFormat formatter = new SimpleDateFormat(dateFormat);
			    Date date = formatter.parse(dob);
				Instant instant = date.toInstant();
			    ZonedDateTime zone = instant.atZone(ZoneId.systemDefault());
			    LocalDate givenDate = zone.toLocalDate();
				
				//Calculating the difference between given date to current date.
			    Period period = Period.between(givenDate, LocalDate.now());
			    
			    //To get age
			    age = period.getYears();
			}
			catch(Throwable t)
			{
				Logger.log("Error in getAge", "SiteVaidations.java", "SiteVaidations", t, Logger.CRITICAL);
			}
			
			if(age < 18)
			{					
				map.put("context", yearDisplayName);
				map.put("min", "18");
				addErrorMessage(yearTxtboxName, "constraint.Age.violated", map, year);
				map = null;
				return false;
			}
		}		
		
		return true;
	}
	
	public boolean validateExpiryDate(String dayTxtboxName, String monthTxtboxName, String yearTxtboxName, String dayDisplayName, String monthDisplayName, String yearDisplayName, String day, String month, String year)
	{
		Map<String, String> map = new HashMap<String, String>();
		day 	= checkInputValue(day);
		month 	= checkInputValue(month);
		year 	= checkInputValue(year);
		
		
		if (!day.equals("") && !month.equals("") && !year.equals(""))
		{	
			if(!isDate(dayTxtboxName, dayDisplayName, day, month, year)) return true;
			if(!checkNumericValueUserMsg(dayTxtboxName, dayDisplayName, day)) return false;		
			if(!checkNumericValueUserMsg(monthTxtboxName, monthDisplayName, month)) return false;		
			if(!checkNumericValueUserMsg(yearTxtboxName, yearDisplayName, year)) return false;
			
			int days = -1;
			String expiryDate = year + "-"+ month + "-"+ day;
			String dateFormat = "yyyy-MM-dd";
			try
			{
				SimpleDateFormat formatter = new SimpleDateFormat(dateFormat);
			    Date date = formatter.parse(expiryDate);
				Instant instant = date.toInstant();
			    ZonedDateTime zone = instant.atZone(ZoneId.systemDefault());
			    LocalDate givenDate = zone.toLocalDate();
				
				//Calculating the difference between given date to current date.
			    Period period = Period.between(LocalDate.now(), givenDate);
			    //To get days
			    days = period.getDays();
			}
			catch(Throwable t)
			{
				Logger.log("Error in getDays", "SiteVaidations.java", "SiteVaidations", t, Logger.CRITICAL);
			}
			
			if(days < 1)
			{					
				map.put("context", dayDisplayName);
				map.put("min", "1");
				addErrorMessage(dayDisplayName, "constraint.expirydate.violated", map, day);
				map = null;
				return false;
			}
		}		
		
		return true;
	}
	
	public boolean validateLength(String txtboxName, String displayName, String value, int minSize, int maxSize)
	{
		value = checkInputValue(value);
		
		if(!checkSpaceValueEntered(txtboxName, displayName, value)) return false;
				
		if (!value.equals("")) 
		{
			Map<String, String> map = new HashMap<String, String>();
			int strLen 				= value.length();
			
			if(minSize == maxSize) 
			{				
				if(strLen != minSize)
				{
					map.put("context", displayName);
					map.put("length", Integer.toString(minSize));
					addErrorMessage(txtboxName, "constraint.ExactLength.violated", map, value);
					map = null;
					return false;
				}
			}
			else 
			{
				if((strLen < minSize) || (strLen > maxSize)) 
				{
					map.put("context", displayName);
					map.put("min", Integer.toString(minSize));				
					map.put("max", Integer.toString(maxSize));
					addErrorMessage(txtboxName, "constraint.Length.violated", map, value);
					map = null;
					return false;
				}
			}
		}
		
		return true;
	}
	
	public boolean validateNumericOrAlphaNumeric(String txtboxName, String displayName, String value, int minSize, int maxSize)
	{
		value = checkInputValue(value);
		
		if(!checkSpaceValueEntered(txtboxName, displayName, value)) return false;
		
		if (!value.equals("")) 
		{	
			Map<String, String> map = new HashMap<String, String>();
			int strLen 				= value.length();
			
			if(strLen < 1 || minSize < 1) 
			{
				map.put("context", displayName);
				map.put("min", "2");
				addErrorMessage(txtboxName, "constraint.Min.violated", map, value);
				map = null;
				return false;				
			}
			
			if(minSize == maxSize) 
			{				
				if(strLen != minSize)
				{
					map.put("context", displayName);
					map.put("length", Integer.toString(minSize));
					addErrorMessage(txtboxName, "constraint.ExactLength.violated", map, value);
					map = null;
					return false;
				}
			}
			else 
			{
				if((strLen < minSize) || (strLen > maxSize)) 
				{
					map.put("context", displayName);
					map.put("min", Integer.toString(minSize));				
					map.put("max", Integer.toString(maxSize));
					addErrorMessage(txtboxName, "constraint.Length.violated", map, value);
					map = null;
					return false;
				}
			}
			
			String validStr = " abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ-0123456789";
			String validStr1 = "0123456789";
			int num = -1;
			char charArray[] = value.toCharArray();

			for(int i=0;i<strLen;i++){			
				
				if((validStr.indexOf(charArray[i]))== -1){
					
					map.put("context", displayName);
					map.put("char", "" + charArray[i]);				
					addErrorMessage(txtboxName, "constraint.SpecialCharacter.violated", map, value);
					map = null;
					return false;				
				}
				
				if(validStr1.indexOf(charArray[i])>=0)
				{
					num++;
				}				
			}
			
			if (!(num >= 0))
			{
				addErrorMessage(txtboxName, "constraint.AlphaorNumeric.violated", "context", displayName, value);
				return false;
			}			
		}
		
		return true;
	}
	
	//function checks for exactLength max allowed
	public boolean validate_maxlength_allowed(String txtboxName,String displayName, String value,String msg,int maxSize)
	{
		value = checkInputValue(value);
		
		if(!checkSpaceValueEntered(txtboxName, displayName, value)) return false;
		
		if (!value.equals("")) 
		{
			Map<String, String> map = new HashMap<String, String>();
			int strLen 				= value.length();
			
			if(strLen>maxSize || strLen<maxSize)
			{
				map.put("context", displayName);
				map.put("length", Integer.toString(maxSize));
				addErrorMessage(txtboxName, "constraint.ExactLength.violated", map, value);
				map = null;
				return false;
			}
			
		}		

		return true;
	}
	
	//function checks for exactLength min allowed
	public boolean validate_minlength_allowed(String txtboxName,String displayName, String value,int minSize)
	{
		value = checkInputValue(value);
		
		if(!checkSpaceValueEntered(txtboxName, displayName, value)) return false;
		
		if (!value.equals("")) 
		{
			Map<String, String> map = new HashMap<String, String>();
			int strLen 				= value.length();
			
			if(strLen<minSize)
			{
				map.put("context", displayName);
				map.put("min", Integer.toString(minSize));
				addErrorMessage(txtboxName, "constraint.Min.violated", map, value);
				map = null;
				return false;
			}			
		}		

		return true;
	}
	
	//function checks for max length
	public boolean validate_maxlength(String txtboxName,String displayName, String value,String msg,int maxSize)
	{
		value = checkInputValue(value);
		
		if(!checkSpaceValueEntered(txtboxName, displayName, value)) return false;
		
		if (!value.equals("")) 
		{
			Map<String, String> map = new HashMap<String, String>();
			int strLen 				= value.length();
						
			if(strLen>maxSize)
			{
				map.put("context", displayName);
				map.put("max", Integer.toString(maxSize));
				addErrorMessage(txtboxName, "constraint.Max.violated", map, value);				
				map = null;
				return false;
			}
			
		}		

		return true;
	}
	
	public boolean validateYesOrNo(String txtboxName, String displayName, String value) 
	{
		value = checkInputValue(value);
		
		if(!checkSpaceValueEntered(txtboxName, displayName, value)) return false;
		
		if (!value.equals(""))
		{		
			Map<String, String> map = new HashMap<String, String>();
			String validStr = "YyNn";
			int strLen = value.length();		
			char charArray[] = value.toCharArray();
	
			for(int i=0;i<strLen;i++) {
				
				if((validStr.indexOf(charArray[i]))== -1) {
				
					map.put("context", displayName);
					map.put("expression should be either y/Y or n/N", "" +  charArray[i]);
					//map.put("char", "" + charArray[i]);
					addErrorMessage(txtboxName, "constraint.Assert.violated", map, value);	
					map = null;
					return false;
				}
			}
			
			validStr = null;
			map = null;
		}
		
		return true;
	}
	
	
	public boolean validateDate(String dayTxtboxName, String monthTxtboxName, String yearTxtboxName, String dayDisplayName, String monthDisplayName, String yearDisplayName, String day, String month, String year)
	{
		
		day 	= checkInputValue(day);
		month 	= checkInputValue(month);
		year 	= checkInputValue(year);
		
		if (!day.equals("") && !month.equals("") && !year.equals(""))
		{	
			if(!isDate(dayTxtboxName, dayDisplayName, day, month, year)) return true;
			if(!checkNumericValueUserMsg(dayTxtboxName, dayDisplayName, day)) return false;		
			if(!checkNumericValueUserMsg(monthTxtboxName, monthDisplayName, month)) return false;		
			if(!checkNumericValueUserMsg(yearTxtboxName, yearDisplayName, year)) return false;		
		}
		return true;
	}
	
	
	public boolean validateAccountNo(String txtboxName, String displayName, String value,int minSize)
	{
		value = checkInputValue(value);
		
		if(!checkSpaceValueEntered(txtboxName, displayName, value)) return false;
		
		if (!value.equals("")) 
		{	
			Map<String, String> map = new HashMap<String, String>();
			int strLen 				= value.length();
			
			checkNumericValueUserMsg(txtboxName,displayName,value);
			checkIntegerValue(txtboxName, displayName, value);
			validate_minlength_allowed(txtboxName, displayName, value,minSize);
			checkIsPositive(txtboxName, displayName, value);		
			validateLength(txtboxName, displayName, value, 5, 30);
		}
		
		return true;
	}

	public boolean validateCountryZipCode(String txtboxName, String displayName,String countryCode, String value)
	{
		value = checkInputValue(value);
		
		if(!checkSpaceValueEntered(txtboxName, displayName, value)) return false;	
		
		if (!value.equals(""))
		{			
			Map<String, String> map = new HashMap<String, String>();
			value = (value).trim();
			String validStr = " abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ-0123456789";
			String validAlph	= "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";
			String validNum	= "0123456789";

			boolean validAlphFlag = false;
			boolean validNumFlag = false;
			int strLen = value.length();		
			char charArray[] = value.toCharArray();
	
			for(int i=0;i<strLen;i++) {
				
				if(!(validAlph.indexOf(charArray[i]) == -1) && validAlphFlag == false)
				{
					validAlphFlag = true;
				}

				if(!(validNum.indexOf(charArray[i]) == -1) && validNumFlag == false)
				{
					validNumFlag = true;
				}
				
				// commented to accept spaces between 2 words
				//if(countryCode.equals("GB")) 
					//validStr = validStr.replace(" ","");
				
				if((validStr.indexOf(charArray[i]))== -1) {
					
					map.put("context", displayName);
					map.put("char", "" + charArray[i]);
					addErrorMessage(txtboxName, "constraint.SpecialCharacter.violated", map, value);
					map = null;
					return false;				
				}
			}
			
			int maxlen=0;
			if("IN".equals(countryCode) || "US".equals(countryCode) || "PH".equals(countryCode) || "BD".equals(countryCode) || "BH".equals(countryCode) || "KE".equals(countryCode)  || "AU".equals(countryCode) || "SG".equals(countryCode) || "CH".equals(countryCode) || "HK".equals(countryCode) || "AT".equals(countryCode) || "MY".equals(countryCode) || "LK".equals(countryCode) || "TH".equals(countryCode) || "ID".equals(countryCode) || "NP".equals(countryCode) || "NG".equals(countryCode) || "ZA".equals(countryCode) || "TR".equals(countryCode) || "VN".equals(countryCode) || "SE".equals(countryCode) || "CN".equals(countryCode) || "JP".equals(countryCode) || "AL".equals(countryCode) || "BY".equals(countryCode) || "BE".equals(countryCode) || "BA".equals(countryCode) || "BG".equals(countryCode) || "HR".equals(countryCode) || "CZ".equals(countryCode)  || "CY".equals(countryCode) || "DK".equals(countryCode) || "EE".equals(countryCode) || "FI".equals(countryCode) || "FR".equals(countryCode) || "DE".equals(countryCode) || "GR".equals(countryCode) || "HU".equals(countryCode) || "IS".equals(countryCode) || "IT".equals(countryCode) || "LV".equals(countryCode) || "LI".equals(countryCode) || "LT".equals(countryCode) || "LU".equals(countryCode) || "MK".equals(countryCode) || "NO".equals(countryCode) || "PL".equals(countryCode) || "PT".equals(countryCode) || "RO".equals(countryCode) || "RU".equals(countryCode) || "SM".equals(countryCode) || "SM".equals(countryCode) || "RS".equals(countryCode) || "SK".equals(countryCode) || "SI".equals(countryCode) || "ES".equals(countryCode) || "TN".equals(countryCode) || "TR".equals(countryCode) || "UA".equals(countryCode) || "MC".equals(countryCode) || "TZ".equals(countryCode)|| "ZW".equals(countryCode) || "UG".equals(countryCode) || "CM".equals(countryCode) || "EG".equals(countryCode) || "TH".equals(countryCode) || "PK".equals(countryCode) || "RW".equals(countryCode) )
			{				
				if(!checkNumberValue(txtboxName,displayName,value)) return false; 
			
				if(!checkIsPositive(txtboxName, displayName, value)) return false;					
				
				if(countryCode.equals("IN") || countryCode.equals("NG") || countryCode.equals("CN") || countryCode.equals("BY") || countryCode.equals("PL"))
					maxlen = 6;

				if(countryCode.equals("US") || countryCode.equals("NP") || countryCode.equals("BA") || countryCode.equals("HR") || countryCode.equals("EE") || countryCode.equals("FI") || countryCode.equals("FR") || countryCode.equals("DE") || countryCode.equals("GR") || countryCode.equals("IT") || countryCode.equals("TZ"))
					maxlen = 5;

				if(countryCode.equals("PH") || countryCode.equals("AL") || countryCode.equals("BE") || countryCode.equals("BG") || countryCode.equals("CY") || countryCode.equals("DK") || countryCode.equals("LV") || countryCode.equals("LI") || countryCode.equals("LU") || countryCode.equals("MK") || countryCode.equals("NO") || countryCode.equals("SI") || countryCode.equals("TN"))
					maxlen = 4;
				
				if(countryCode.equals("BH") || countryCode.equals("SG") || countryCode.equals("HK") || countryCode.equals("VN") || countryCode.equals("RO") || countryCode.equals("RU") || countryCode.equals("MC"))
					maxlen = 6;
				
				if( countryCode.equals("UG") || countryCode.equals("ZW") ||countryCode.equals("KE") || countryCode.equals("MY") || countryCode.equals("LK") || countryCode.equals("TH") || countryCode.equals("ID") || countryCode.equals("TR") || countryCode.equals("SE") || countryCode.equals("CZ") || countryCode.equals("LT") || countryCode.equals("SM") || countryCode.equals("RS") || countryCode.equals("SK") || countryCode.equals("ES") || countryCode.equals("TR") || countryCode.equals("UA") || countryCode.equals("CM") || countryCode.equals("EG") || countryCode.equals("PK") || countryCode.equals("RW"))
					maxlen = 5;
				
				if(countryCode.equals("AU") || countryCode.equals("CH") || (countryCode.equals("AT")) || (countryCode.equals("BD")) || (countryCode.equals("ZA")))
					maxlen = 4;
				
				if(countryCode.equals("IS"))
					maxlen = 3;
				
				if(countryCode.equals("PT") || countryCode.equals("JP"))
					maxlen = 7;

				if(strLen != maxlen)
				{
					map.put("context", displayName);
					map.put("length", "" + maxlen);
					addErrorMessage(txtboxName, "constraint.ExactLength.violated", map, value);
					map = null;
					return false;					
				}
			}
			else //Alpha Numeric
			{
				if(!(validAlphFlag == true && validNumFlag == true) && !countryCode.equals("AE"))
				{
					addErrorMessage(txtboxName, "constraint.AlphaNumeric.violated","context",displayName, value);
					return false;
				}

				int minlen=0;
				if(countryCode.equals("GB"))
				{
					minlen = 5;
					maxlen = 8;
				}
				else if(countryCode.equals("CA"))
				{
					minlen = 7;
					maxlen = 7;

					if(value.indexOf(" ") != 3)
					{
						addErrorMessage(txtboxName, "There must be a space after 3rd character in "+displayName,"context",displayName, value);
						return false;
					}
				}
				else if(countryCode.equals("EU"))
				{
					minlen = 4;
					maxlen = 7;
				}
				else if(countryCode.equals("AD"))
				{
					minlen = 5;
					maxlen = 5;
				}
				else if(countryCode.equals("NL") || countryCode.equals("MD"))
				{
					minlen = 6;
					maxlen = 6;
				}
				else if(countryCode.equals("MT") || countryCode.equals("IE"))
				{
					minlen = 7;
					maxlen = 7;
				}
				else if(countryCode.equals("AE"))
				{
					minlen = 3;
					maxlen = 15;
				}
				else
				{
					minlen = 3;
					maxlen = 8;
				}

				if(strLen < minlen || strLen > maxlen)
				{
					map.put("context", displayName);
					map.put("max", "" + maxlen);
					map.put("min", "" + minlen);
					addErrorMessage(txtboxName, "constraint.Range.violated", map, value);
					map = null;
					return false;				
				}
			}
			
			validStr = null;	
			map = null;
		}
		
		return true;
	}

	public boolean validateSIN(String txtboxName, String displayName,String value)
	{
		value = checkInputValue(value);
		
		if(!checkSpaceValueEntered(txtboxName, displayName, value)) return false;
		
		if(!checkNumericValueUserMsg(txtboxName, displayName, value)) return false;
				
		if (!value.equals(""))
		{			
			Map<String, String> map = new HashMap<String, String>();
			value = (value).trim();
			
			double sin = Double.parseDouble(value);		
			int multiplier = 121212121;
			int sum=0;
			int[] result = new int[9];		
			for(int i = 0; i<9; i++)
			{
				sum =0;
				int tempVar = ((int)(sin%10)) * (multiplier%10);			
				if(tempVar > 9)
				{
					for(int j=0;j<2;j++){
						sum = sum + (tempVar % 10);
						tempVar = tempVar /10;
					}
					result[i]=sum;				
				}
				else
					result[i]=tempVar;			
				sin = sin/10;			
				multiplier = multiplier/10;		
			}
			sum=0;
			for(int i=0;i<9;i++)
			{
				sum = sum + (result[i] % 10);
				result[i] = result[i] /10;
			}
			if(sum%10 != 0)
			{
				map.put("context", displayName);				
				addErrorMessage(txtboxName, "constraint.SINValid.violated", "context" , displayName, value);
				map = null;
				return false;		//invalid sin
			}	
			map = null;
		}
		return true;//valid sin
	}
	
	public int compareDate(String startDate, String endDate, String dateFormat, String separator)
	{
		String [] da_startDate	= startDate.split(separator);
		String [] da_endDate	= endDate.split(separator);
		String [] da_dateString	= dateFormat.split(separator);
		
		String DD_startDate = "";
		String DD_endDate = "";
		
		String MM_startDate = "";
		String MM_endDate = "";
		
		String YY_startDate = "";
		String YY_endDate = "";

		for (int i = 0; i < 3; i++) 
		{   
			if(da_dateString[i].equals("dd"))
			{
				DD_startDate = da_startDate[i];
				DD_endDate = da_endDate[i];
			}
			else if(da_dateString[i].equals("mm"))
			{
				MM_startDate=da_startDate[i];
				MM_endDate=da_endDate[i];
			} 
			else if((da_dateString[i].equals("yy"))  || (da_dateString[i].equals("yyyy")))
			{     
				YY_startDate=da_startDate[i];
				YY_endDate=da_endDate[i];
			}
		} 
		
		if(Integer.parseInt(YY_startDate) == Integer.parseInt(YY_endDate) && Integer.parseInt(MM_startDate) == Integer.parseInt(MM_endDate) && Integer.parseInt(DD_startDate) == Integer.parseInt(DD_endDate))
		{
			return 0;
		}
		if (Integer.parseInt(YY_endDate) > Integer.parseInt(YY_startDate))
		{
			return 1;
		}
		else if(Integer.parseInt(YY_endDate) == Integer.parseInt(YY_startDate))
		{		
			if(Integer.parseInt(MM_endDate) > Integer.parseInt(MM_startDate))
			{
				return 1;
			}
			else if(Integer.parseInt(MM_endDate) == Integer.parseInt(MM_startDate))
			{			
				if (Integer.parseInt(DD_endDate) > Integer.parseInt(DD_startDate))
				{
					return 1;
				}	
			}
		}	
		
		return -1;
	}
	
	public boolean checkForXSSError(ArrayList reqData,String groupId)
	{
		boolean isXSSCheckFlag = false;

		String[] blackList = {"--",";--",";","/*","*/","@",   "char","nchar","varchar","nvarchar",        "alter","begin","cast","create","cursor",        "declare","delete","drop","end","exec","execute",        "fetch","insert","kill","open",        "select", "sys","sysobjects","syscolumns",        "table","update"}; //"@@",- removed
	
		String[] htmlList = {"onunload","javascript","script","onerror","onabort" ,"onblur","onchange","onclick","ondblclick","onfocus","onkeydown","onkeypress","onkeyup","onload","onmousemove","onmousedown","onmouseout","onmouseover","onmouseup","onreset","onresize","onselect","onsubmit","onDragDrop","'","%27","%22","&#40","&#41","%3b","%3c","%3e","%3f","%60"};
		
		for(int i=0; i<reqData.size(); i++)
		{
			for (String  j : htmlList) 
			{ 
				if(((String)reqData.get(i)).indexOf(j) > -1)
				{
					isXSSCheckFlag = true;

					Logger.log("XSS Error  - Site Validation - " + new java.util.Date() +  " index : " + i + " requestData  : " + (String)reqData.get(i) + " word found : " + j, "xssErrorPage.jsp", "xssError", null, Logger.WARNING, groupId);
				}
			}		
				
			/*if(((String)reqData.get(i)).indexOf("onunload") > -1 || ((String)reqData.get(i)).indexOf("javascript")  > -1 || ((String)reqData.get(i)).indexOf("script")  > -1 || ((String)reqData.get(i)).indexOf("onerror")  > -1 || ((String)reqData.get(i)).indexOf("onabort")  > -1 || 
			((String)reqData.get(i)).indexOf("onblur")  > -1 || ((String)reqData.get(i)).indexOf("onchange")  > -1 || ((String)reqData.get(i)).indexOf("onclick")  > -1 || 
			((String)reqData.get(i)).indexOf("ondblclick")  > -1 || ((String)reqData.get(i)).indexOf("onfocus")  > -1 || ((String)reqData.get(i)).indexOf("onkeydown")  > -1 || 
			((String)reqData.get(i)).indexOf("onkeypress")  > -1 || ((String)reqData.get(i)).indexOf("onkeyup")  > -1 || ((String)reqData.get(i)).indexOf("onload")  > -1 || 
			((String)reqData.get(i)).indexOf("onmousedown")  > -1 || ((String)reqData.get(i)).indexOf("onmousemove")  > -1 || ((String)reqData.get(i)).indexOf("onmouseout")  > -1 || 
			((String)reqData.get(i)).indexOf("onmouseover")  > -1 || ((String)reqData.get(i)).indexOf("onmouseup")  > -1 || ((String)reqData.get(i)).indexOf("onreset")  > -1 || 
			((String)reqData.get(i)).indexOf("onresize")  > -1 || ((String)reqData.get(i)).indexOf("onselect")  > -1 || ((String)reqData.get(i)).indexOf("onsubmit")  > -1 || 
			((String)reqData.get(i)).indexOf("onDragDrop")  > -1 || ((String)reqData.get(i)).indexOf("onDblClick")  > -1 || ((String)reqData.get(i)).indexOf("onsubmit")  > -1 || ((String)reqData.get(i)).indexOf("'")  > -1 || ((String)reqData.get(i)).indexOf("%27")  > -1 || ((String)reqData.get(i)).indexOf("%27")  > -1 || ((String)reqData.get(i)).indexOf("%22")  > -1 || ((String)reqData.get(i)).indexOf("&#40")  > -1 || ((String)reqData.get(i)).indexOf("&#41")  > -1 || ((String)reqData.get(i)).indexOf("%3b")  > -1 || ((String)reqData.get(i)).indexOf("%3c")  > -1 || ((String)reqData.get(i)).indexOf("%3e")  > -1 || ((String)reqData.get(i)).indexOf("%3f")  > -1 || ((String)reqData.get(i)).indexOf("%60")  > -1)
			{
				isXSSCheckFlag = true;

				Logger.log("XSS Error  - Site Validation - " + new java.util.Date() +  " index : " + i + " requestData  : " + (String)reqData.get(i), "xssErrorPage.jsp", "xssError", null, Logger.WARNING, groupId);
			}*/

			for(int bCharLoop = 0; bCharLoop < blackList.length; bCharLoop++)
			{
				if(((String)reqData.get(i)).equalsIgnoreCase(blackList[bCharLoop]))
				{
					isXSSCheckFlag = true;

					Logger.log("XSS Error  - Site Validation - " + new java.util.Date() +  " index : " + i + " requestData  : " + (String)reqData.get(i) + " word found : " + blackList[bCharLoop], "xssErrorPage.jsp", "xssError", null, Logger.WARNING, groupId);
				}
			}			
		}

		return isXSSCheckFlag;
	}
	
	
	
	/*
	 the below function is used to check that National Insurance Number provided 
	 follows the correct format according to UK standards 
	 */
	
	public boolean validateNIN(String txtboxName, String displayName,String value)
	{
		
		value = checkInputValue(value);
		
		if(!checkSpaceValueEntered(txtboxName, displayName, value)) return false;	
		
		value = value.toUpperCase();
		if(!value.equals(""))
		{
			Pattern p = Pattern.compile("^[A-CEGHJ-PR-TW-Z][A-CEGHJ-NPR-TW-Z] ?[0-9]{2} ?[0-9]{2} ?[0-9]{2} ?[ABCD]?");

			Matcher m = p.matcher(value);
			
			if(!m.find())
			{
				Pattern p1 = Pattern.compile("^(GB)|^(BG)|^(NK)|^(KN)|^(TN)|^(NT)|^(ZZ)");
				 m = p1.matcher(value);
				if (!m.find()) 
				{
					addErrorMessage(txtboxName, "constraint.NationalInsuranceInvalid","context",displayName, value);
					
					return false;
				}
			}
		}
		
		return true;
	}
	
	/*
	 the below function is used to check that Driving License Number provided 
	 follows the correct format according to UK standards 
	 */
	
	public boolean validateDrivingNo(String txtboxName, String displayName,String lastName,String gender,String dob,String value)
	{
		value = checkInputValue(value);
		String result="";
		
		if(!checkSpaceValueEntered(txtboxName, displayName, value)) return false;	
		
		if(!value.equals(""))
		{
			 int strLen= lastName.length();
			 if(strLen>5)
			 {
				 
			 	if(!value.substring(0,5).equalsIgnoreCase(lastName.substring(0, 5)))
			 	{
			 		addErrorMessage(txtboxName, "constraint.DrivingNumberInvalid","context",displayName, value);
			 		return false;
			 		
			 	}
			 	
			 }
			 else
			 {
				  if(!(lastName.substring(0, strLen)).equalsIgnoreCase(value.substring(0, strLen)))
				 {
				 	addErrorMessage(txtboxName, "constraint.DrivingNumberInvalid","context",displayName, value);
					return false;
				 		
				 }
				  
			 }

			dob=dob.split("-")[0]+dob.split("-")[1]+dob.split("-")[2];				
			char d =dob.charAt(6);	
			char d2=dob.charAt(2);
			char d3=dob.charAt(3);
			char d4=dob.charAt(0);
			char d5=dob.charAt(1);	
			char d6=dob.charAt(7);
			if(gender.equals("F"))
			{
				result=""+d+d2+d3+(Character.getNumericValue(d4)+5)+d5+d6;
			}
			else
			{
				result=""+d+d2+d3+d4+d5+d6;
			}
			String c1= value.substring(5,11); 
			if(!c1.equals(result))
			{
				addErrorMessage(txtboxName, "constraint.DrivingNumberInvalid","context",displayName, value);
				return false;
			}
		}
		return true;
	}
	
	
	/*
	 the below function is used to check that MRZLINE  provided 
	 follows the correct format according to UK standards 
	 */
	
	public boolean validatePassport(String txtboxName, String displayName,String gender,String passportNo,String passportExpiryDate,String dob,String value)
	{
		int passportNoLength=  passportNo.length();
		
		if(passportNoLength ==9 && value.indexOf('<')==9)
		{
			passportNoLength= passportNoLength-1;
		}
		dob=dob.split("-")[2]+dob.split("-")[1]+dob.split("-")[0];		

		dob=dob.substring(2,4)+dob.substring(4, 6)+dob.substring(6, 8);
		passportExpiryDate=passportExpiryDate.substring(8, 10)+passportExpiryDate.substring(3, 5)+passportExpiryDate.substring(0, 2);

		if(value != null)
		{
			if (value.substring(0, passportNoLength).equals(passportNo)
			&& value.substring(13, 19).equals(dob)
			&& value.substring(20, 21).equals(gender)
			&& value.substring(21, 27).equals(passportExpiryDate)
			&& Character.isDigit(value.charAt(9))
			&& Character.isDigit(value.charAt(27)))
			{
				return true;
			} 
		}
		addErrorMessage(txtboxName, "constraint.MRZNumberInvalid","context",displayName, value);
		return false;
	}
	
	public boolean validateIP(String txtboxName, String displayName, String value) 
	{
		int i = 0;
		
		Map<String, String> map = new HashMap<String, String>();
		String[] tokens = value.split("\\.");
		if (tokens.length != 4) 
		{	
			map.put("context", displayName);
			addErrorMessage(txtboxName, "constraint.AssertValid.violated", map, value);
			map = null;
			return false;
		}
		
		for (String str : tokens) 
		{
			try
			{
				i = Integer.parseInt(str);
			}
			catch(Exception e)
			{
				map.put("context", displayName);
				addErrorMessage(txtboxName, "constraint.AssertValid.violated", map, value);
				map = null;
				return false;
			}
			if (str.length() < 1 || str.length() > 4) 
			{
				map.put("context", displayName);
				addErrorMessage(txtboxName, "constraint.AssertValid.violated", map, value);
				map = null;
				return false;
			}
		}
		
		return true;
	}

	public boolean validateIPv6(String txtboxName, String displayName, String value) 
	{
		
		String ipv4Pattern = "(([01]?\\d\\d?|2[0-4]\\d|25[0-5])\\.){3}([01]?\\d\\d?|2[0-4]\\d|25[0-5])";
		//Plain IPV6
		String ipv6Pattern1 = "([0-9a-f]{1,4}:){7}([0-9a-f]){1,4}";
		//IPV6 embedded IPV4
		String ipv6Pattern2 = "^((?:[0-9A-Fa-f]{1,4}(?::[0-9A-Fa-f]{1,4})*)?)::((?:[0-9A-Fa-f]{1,4}(?::[0-9A-Fa-f]{1,4})*)?)$";

		Pattern VALID_IPV4_PATTERN = Pattern.compile(ipv4Pattern, Pattern.CASE_INSENSITIVE);
		Pattern VALID_IPV6_PATTERN1 = Pattern.compile(ipv6Pattern1, Pattern.CASE_INSENSITIVE);
		Pattern VALID_IPV6_PATTERN2 = Pattern.compile(ipv6Pattern2, Pattern.CASE_INSENSITIVE);
		
		Matcher ipv4 = VALID_IPV4_PATTERN.matcher(value);
		Matcher ipv6 = VALID_IPV6_PATTERN1.matcher(value);
		Matcher ipv6_embedded_ipv4 = VALID_IPV6_PATTERN2.matcher(value);
		if (ipv4.matches() || ipv6.matches() || ipv6_embedded_ipv4.matches()) {
			return true;
		}
		return false;
	}
	
	public boolean validatePromoCode(String txtboxName, String displayName, String value)
	{
		value = checkInputValue(value);
		
		if(!checkSpaceValueEntered(txtboxName, displayName, value)) return false;	
		
		if (!value.trim().equals(""))
		{
			
			Map<String, String> map = new HashMap<String, String>();
			value = value.trim();
			if(value.length() > 30)
			{
				map.put("context", displayName);
				addErrorMessage(txtboxName, "constraint.AssertValid.violated", map, value);
				map = null;
				return false;
			}
			String validStr = " abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ-0123456789|~_@.";
			int strLen = value.length();		
			char charArray[] = value.toCharArray();
	
			for(int i=0;i<strLen;i++) {
				
				if((validStr.indexOf(charArray[i]))== -1) {
				
					map.put("context", displayName);
					map.put("char", "" + charArray[i]);
					addErrorMessage(txtboxName, "constraint.AssertValid.violated", map, value);
					map = null;
					return false;				
				}
			}
			
			validStr = null;	
			map = null;
		}
		
		return true;
	}
	
	public boolean validateAustralianTaxFileNumber(String txtboxName, String displayName, String value) 
	{
		int number =Integer.parseInt(value);
		
		int digit9 = (number%10)*10; 
		number=number/10;
		
		int digit8 = (number%10)*9;
		number=number/10;
		
		int digit7 = (number%10)*6;
		number=number/10;
		
		int digit6 = (number%10)*8;
		number=number/10;
		
		int digit5 = (number%10)*5;
		number=number/10;
		
		int digit4= (number%10)*7;
		number=number/10;
		
		int digit3= (number%10)*3;
		number=number/10;
		
		int digit2= (number%10)*4;
		number=number/10;
		
		int digit1= (number%10)*1;
		number=number/10;
		
		int sumOfDigits = digit1+digit2+digit3+digit4+digit5+digit6+digit7+digit8+digit9;
		
		if((sumOfDigits%11) ==0)
		{
			return true;
		
		}
		else
		{
			return false;
		}
	}
	
	public boolean validateSingaporeNRIC(String txtboxName, String displayName, String value) 
	{
		value = value.toUpperCase();
		
		int num = 0;
	  	try
	   	{
		    num = Integer.parseInt(value.substring(1, 8));
	  	}
	    catch(Exception e)
	    {
	    	Logger.log("Exception in validateSingaporeNRIC" + value, "popUpRiskScore.jsp", "validateSingaporeNRIC",e, Logger.INFO);
	    	return false;
	    }
	   int digit7 = num%10; num /= 10;
	   int digit6 = num%10; num /= 10;
	   int digit5 = num%10; num /= 10;
	   int digit4 = num%10; num /= 10;
	   int digit3 = num%10; num /= 10;
	   int digit2 = num%10; num /= 10;
	   int digit1 = num%10;

	   int step1 = digit1*2 + digit2*7 + digit3*6 + digit4*5 +
	               digit5*4 + digit6*3 + digit7*2;
	   int step2 = step1 % 11;
	   int step3 = 11 - step2;
	   
	   char code = ' ';
	   if((value.charAt(0))== 'S')
	   {
		   switch (step3) 
		   {	  
		      case 1: code = 'A'; break;
		      case 2: code = 'B'; break;
		      case 3: code = 'C'; break;
		      case 4: code = 'D'; break;
		      case 5: code = 'E'; break;
		      case 6: code = 'F'; break;
		      case 7: code = 'G'; break;
		      case 8: code = 'H'; break;
		      case 9: code = 'I'; break;
		      case 10: code = 'Z'; break;
		      case 11: code = 'J';
		   
		   }
	   }
	   else if((value.charAt(0))== 'T')
	   {
	   	 
		   switch (step3) 
		   {	  
		      case 1: code = 'H'; break;
		      case 2: code = 'I'; break;
		      case 3: code = 'Z'; break;
		      case 4: code = 'J'; break;
		      case 5: code = 'A'; break;
		      case 6: code = 'B'; break;
		      case 7: code = 'C'; break;
		      case 8: code = 'D'; break;
		      case 9: code = 'E'; break;
		      case 10: code = 'F'; break;
		      case 11: code = 'G';
		   
		   }  
	   }
	   else if((value.charAt(0))== 'F')
	   {
	   	 
		   switch (step3) 
		   {	  
		      case 1: code = 'K'; break;
		      case 2: code = 'L'; break;
		      case 3: code = 'M'; break;
		      case 4: code = 'N'; break;
		      case 5: code = 'P'; break;
		      case 6: code = 'Q'; break;
		      case 7: code = 'R'; break;
		      case 8: code = 'T'; break;
		      case 9: code = 'U'; break;
		      case 10: code = 'W'; break;
		      case 11: code = 'X';
		   
		   }
	   }
	   else if((value.charAt(0))== 'G')
	   {
	   	 
		   switch (step3) 
		   {	  
		      case 1: code = 'T'; break;
		      case 2: code = 'U'; break;
		      case 3: code = 'W'; break;
		      case 4: code = 'X'; break;
		      case 5: code = 'K'; break;
		      case 6: code = 'L'; break;
		      case 7: code = 'M'; break;
		      case 8: code = 'N'; break;
		      case 9: code = 'P'; break;
		      case 10: code = 'Q'; break;
		      case 11: code = 'R';
		   
		   }
	   }
	   if(code == value.charAt(8))
	   {
		   return true;
	   }
	   else
	   {
		   return false;
	   }
	}
	
	public boolean validateTextWithSeperator(String txtboxName, String displayName, String value,String separator,int noOfOccurence)
	{			
		Map<String, String> map = new HashMap<String, String>();
		value = value.trim();
		int strLen = value.length();
		char charArray[] = value.toCharArray();
		String validStr = "";
		
		if(noOfOccurence == 0)
		{
			validStr = " abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ.0123456789/-?(),\"+#&_[]@$%*:;\n\r" + separator;			
		}
		else if(value.indexOf(separator) != -1)
		{
			String[] temp = value.split(separator);
			
			if(temp.length != (noOfOccurence+1))
			{
				map.put("context", displayName);				
				addErrorMessage(txtboxName, "Invalid Data", map, value);				
				map = null;
				return false;
			}
			else	
			{	
				validStr = " abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ.0123456789/-?(),\"+#&_[]@$%*:;\n\r" + separator;
			}
		}
		else
		{
			map.put("context", displayName);			
			addErrorMessage(txtboxName, "Invalid Data", map, value);			
			map = null;
			return false;
		}
			
		for(int i=0;i<strLen;i++) 
		{
			if((validStr.indexOf(charArray[i]))== -1) 
			{
				map.put("context", displayName);
				map.put("char", "" + charArray[i]);
				addErrorMessage(txtboxName, "constraint.SpecialCharacter.violated", map, value);				
				map = null;
				return false;				
			}			
			
		}
		validStr = null;
		map = null;
		return true;
	}
	
	public boolean validateRGTN(String txtboxName, String displayName, String rgtn)
	{
		if(!rgtn.equals(""))
		{			
			if(!validateLength(txtboxName, displayName, rgtn, 7, 20)) return false;

			if(!checkSpaceValueEntered(txtboxName, displayName, rgtn)) return false;

			if(!validateNumericOrAlphaNumeric(txtboxName, displayName, rgtn, 7, 20)) return false;
		}
		return true;
	}
	
	public boolean validateRGTNWithUserID(String txtboxName, String displayName, String rgtn, String userId)
	{
		if(validateRGTN(txtboxName, displayName, rgtn) && !userId.equals(""))
		{
			if(rgtn.substring(0, 10).equals(userId))
				return true;
		}
		addErrorMessage(txtboxName, "constraint.AssertValid.violated", "context", displayName, rgtn);
		return false;
	}

	public boolean validateForSpecialCharacters(String txtboxName, String displayName, String value)
	{
		value = checkInputValue(value);		
		if(!checkSpaceValueEntered(txtboxName, displayName, value)) return false;	
		
		if (!value.trim().equals(""))
		{
			Map<String, String> map = new HashMap<String, String>();
			value = value.trim();
			String validStr = " abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ-0123456789~_/.,:";
			int strLen = value.length();		
			char charArray[] = value.toCharArray();

			for(int i=0;i<strLen;i++) {
				
				if((validStr.indexOf(charArray[i]))== -1) {
				
					map.put("context", displayName);
					map.put("char", "" + charArray[i]);
					addErrorMessage(txtboxName, "constraint.AssertValid.violated", map, value);
					map = null;
					return false;				
				}
			}
			
			validStr = null;	
			map = null;
		}
		return true;
	}
	
	public boolean validateBase64Format(String txtboxName, String displayName, String value) {
		
		value = checkInputValue(value);
		value = value.trim();
		
		try
		{
			com.api.remitGuru.component.util.Base64Coder base64  = new com.api.remitGuru.component.util.Base64Coder();

			String  decodeString = base64.decodeString(value);
		}
		catch(Exception nfe)
		{
			addErrorMessage(txtboxName,"constraint.base64.violated" ,"context", displayName, value);
			return false;
		}
		return true;
	}
	
	public boolean validateCorpKeyWord(String txtboxName, String displayName, String value) {

		value = (checkInputValue(value)).trim();
		
		if (!value.equals(""))
		{
			if(!checkSpaceValueEntered(txtboxName, displayName, value)) return false;
			
			SQLRepositoryController repository = new SQLRepositoryController();
			ArrayList<Object> params		= new ArrayList<Object>();
			ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
			StringBuffer query              = new StringBuffer();
			ArrayList result                = new ArrayList();
			String paramValue = "";
			String strGroupId = CurrentThreadRequest.get().get(RequestAttributeTypes.GROUPID);	

			try
			{
				query.append(" SELECT					");				
				query.append("		keyword,			");
				query.append("		keyWordDesc	        ");
				query.append(" FROM						");
				query.append("		keyword				");
				query.append(" WHERE					");
				query.append("		isActive = 'Y'	    ");
				
				query.append(" AND  (keyWord = ? OR keyWord = ?)  ");
				query.append(" ORDER BY keyword 		");		
				
				params.add(value);
				paramTypes.add(0);
				params.add(value);
				paramTypes.add(0);
				
				result = repository.getRepositoryItems(query,params, paramTypes, strGroupId);
			}
			catch(Throwable t)
			{
				Logger.log("Error in validateCorpKeyWord", "SiteValidations.java", "SiteValidations", t, Logger.CRITICAL, strGroupId);
			}
			finally
			{
				query = null;
			}			
			
			if(null != result && result.size() > 0)
			{
				Map<String, String> map = new HashMap<String, String>();
				paramValue = (String)((String[])result.get(0))[1];
				
				map.put("context", displayName);
				map.put("char", "" + paramValue);
				addErrorMessage(txtboxName, "constraint.SpecialCharacter.violated", map, value);
				map = null;
				return false;	
			}
		}
		
		return true;		
	}

	public ArrayList  validateCorpKeyWordMatch(String firstName,String lastName) {
			
		if (!firstName.equals("") || !lastName.equals("") )
		{			
			SQLRepositoryController repository = new SQLRepositoryController();
			ArrayList<Object> params		= new ArrayList<Object>();
			ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
			StringBuffer query              = new StringBuffer();
			ArrayList result                = new ArrayList();
			String strGroupId = CurrentThreadRequest.get().get(RequestAttributeTypes.GROUPID);	

			try
			{		 
				query.append(" SELECT					");				
				query.append("		keyword,			");
				query.append("		keyWordDesc	        ");
				query.append(" FROM						");
				query.append("		keyword				");
				query.append(" WHERE					");
				query.append("		isActive = 'Y'	    ");
				
				query.append(" AND (( ? like '%' + keyword+ '%' )   ");
				query.append("  OR ( ? like '%' + keyword+ '%'  )   ");
				
				query.append(" 	OR ( REPLACE( ? ,' ' ,'') like '%' + REPLACE(keyword, ' ' , '')+ '%' )		");
				query.append("  OR ( REPLACE( ? , ' ', '') like '%' + REPLACE(keyword, ' ' , '') + '%' )	");
				
				
				query.append("  OR ( keyword like '%' + ? + '%' )   ");
				query.append("  OR ( keyword like '%' + ?+ '%'  )   ");
				
				query.append(" 	OR ( REPLACE( keyword ,' ' ,'') like '%' + REPLACE(?, ' ' , '')+ '%' )		");
				query.append("  OR ( REPLACE( keyword , ' ', '') like '%' + REPLACE(?, ' ' , '') + '%' ))	");
				
				
				//query.append(" AND (( keyword like '%" + firstName+ "%' )   ");
				//query.append(" OR  (keyword like '%" + lastName + "%'))    	");
				query.append(" ORDER BY keyword 		");		
				
				params.add(firstName);
				paramTypes.add(0);
				params.add(lastName);
				paramTypes.add(0);
				
				params.add(firstName + " " + lastName);
				paramTypes.add(0);
				params.add(lastName + " " + firstName);
				paramTypes.add(0);
				
				
				params.add(firstName);
				paramTypes.add(0);
				params.add(lastName);
				paramTypes.add(0);
				
				params.add(firstName + " " + lastName);
				paramTypes.add(0);
				params.add(lastName + " " + firstName);
				paramTypes.add(0);
				
				result = repository.getRepositoryItems(query,params, paramTypes, strGroupId);
			}
			catch(Throwable t)
			{
				Logger.log("Error in validateCorpKeyWordMatch", "SiteValidations.java", "SiteValidations", t, Logger.CRITICAL, strGroupId);
			}
			finally
			{
				query = null;
			}			
			return result;
		}
		return null;
	}
	
	public ArrayList  validateCorpKeyWordMatch1(String firstName,String lastName) {
		
		if (!firstName.equals("") || !lastName.equals("") )
		{			
			SQLRepositoryController repository = new SQLRepositoryController();
			ArrayList<Object> params		= new ArrayList<Object>();
			ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
			StringBuffer query              = new StringBuffer();
			ArrayList result                = new ArrayList();
			String strGroupId = CurrentThreadRequest.get().get(RequestAttributeTypes.GROUPID);	

			try
			{
				query.append(" SELECT					");				
				query.append("		keyword,			");
				query.append("		keyWordDesc	        ");
				query.append(" FROM						");
				query.append("		keyword				");
				query.append(" WHERE					");
				query.append("		isActive = 'Y'	    ");
				
				query.append(" AND  (keyWord = ? OR keyWord = ?)  ");
				query.append(" ORDER BY keyword 		");		
				
				params.add(firstName);
				paramTypes.add(0);
				params.add(lastName);
				paramTypes.add(0);
				
				result = repository.getRepositoryItems(query,params, paramTypes, strGroupId);
			}
			catch(Throwable t)
			{
				Logger.log("Error in validateCorpKeyWordMatch", "SiteValidations.java", "SiteValidations", t, Logger.CRITICAL, strGroupId);
			}
			finally
			{
				query = null;
			}			
			return result;
		}
		return null;
	}
	
	public boolean isGroupProper(String txtboxName, String displayName, String value , String useInfoValue)
	{		
		if(!checkIDValue(txtboxName, displayName, value)) return false;

		if(!validateLength(txtboxName, displayName, value, 1, 12)) return false;

		if(!validGroupIds(txtboxName, displayName, value , useInfoValue)) return false;

		return true;
	}

	public boolean validGroupIds(String txtboxName, String displayName, String value , String useInfoValue)
	{
		com.api.remitGuru.web.controller.GroupController groupCntrl = new com.api.remitGuru.web.controller.GroupController();
		
		ArrayList groupData = new ArrayList();

		String validGroupIds = ",";

		try
		{
			groupData = groupCntrl.getActiveGroupListForAdmin(useInfoValue); 
		}
		catch(Throwable t)
		{	
			Logger.log("ERROR: Could Not Get Records By getActiveGroupFeeBreakUpList()  : "+t , "SiteValidation.java", "SiteValidation", t, Logger.WARNING, useInfoValue);
		}

		if(groupData != null && groupData.size() > 0)
		{
			for(int i=0; i<groupData.size();i++)
			{
				String temp [] = (String []) groupData.get(i);

				validGroupIds += temp[0] + ",";
			}
		}

		if(!"".equals(value) && !"".equals(validGroupIds) && validGroupIds.toUpperCase().indexOf("," + value.toUpperCase() + ",") > -1)
		{
			return true;	
		}
		else
		{
			addErrorMessage(txtboxName, "constraint.AssertValid.violated", "context" , displayName, value);
			return false;
		}
	}

	public void setErrorMessages(LinkedHashMap errorMessages) {
		this.errorMessages = errorMessages;
	}
	
	public String getErrorMessageJson()
	{
		String errJson = "";
		try
		{
			errJson = jsonFromObject(returnErrorMessageText());
		}
		catch(Throwable t) 
		{
			Logger.log("Error in getErrorMessageJson while converting errorMessages to json :"+returnErrorMessageText()+":", "SiteValidations.java", "SiteValidations", t, Logger.CRITICAL);
		}
		return errJson;
	}
	
	public String getErrorMessageJsonEncoded()
	{
		String errJson = "";
		try
		{
			errJson = jsonFromObject(returnErrorMessageText());
			Base64Coder bs = new Base64Coder();
			errJson = bs.encodeString(errJson);
		}
		catch(Throwable t) 
		{
			Logger.log("Error in getErrorMessageJsonEncoded while converting errorMessages to json :"+returnErrorMessageText()+":", "SiteValidations.java", "SiteValidations", t, Logger.WARNING);
		}
		return errJson;
	}
	
	public void setErrorMessagesJson(String json)
	{
		try
		{
			if(null != json && !"".equals(json))
			{
				LinkedHashMap msgMap = getObjectFromJson(json);
				
				if(null != msgMap && msgMap.size() >0) {
					this.errorMessages.putAll(msgMap);
				}
			}
		}
		catch(Throwable t) 
		{
			Logger.log("Error in setErrorMessagesJson while setting errorMessages from json :"+json+":", "SiteValidations.java", "SiteValidations", t, Logger.CRITICAL);
		}
	}
	
	public void setErrorMessagesEncodedJson(String json)
	{
		try
		{
			if(null != json && !"".equals(json))
			{
				Base64Coder bs = new Base64Coder();
				json = bs.decodeString(json);
				
				boolean xssResult = false;
				
				try
				{
					xssResult = checkForXSSError(json);
				}
				catch(Exception e)
				{
					Logger.log("Exception errCode : 2021 \nerrMsg : Error xssCheck json : " + json, "SiteValidations.java", "SiteValidations", e, Logger.CRITICAL);
				}

				if(!xssResult)
				{
					json = "{\"msg\":\"Invalid input\"}";
					Logger.log("errCode : 2021 \nerrMsg : xssCheck Fail json : " + json, "SiteValidations.java", "SiteValidations", null, Logger.CRITICAL);
				}				
				
				LinkedHashMap msgMap = getObjectFromJson(json);
				if(null != msgMap && msgMap.size() >0) {
					//this.errorMessages.putAll(msgMap);
					this.errorMessages = msgMap;
				}
			}
		}
		catch(Throwable t) 
		{
			Logger.log("Error in setErrorMessagesEncodedJson while setting errorMessages from json :"+json+":", "SiteValidations.java", "SiteValidations", t, Logger.CRITICAL);
		}
	}
	
	public String jsonFromObject(Object obj) throws JsonProcessingException
	{
		ObjectMapper objMap = new ObjectMapper();
		return objMap.writeValueAsString(obj);
	}
	
	public LinkedHashMap getObjectFromJson(String json) throws Throwable
	{
		ObjectMapper objMap = new ObjectMapper();
		return objMap.readValue(json, LinkedHashMap.class);
	}
	
	public LinkedHashMap getParameterDecoded(String json)
	{
		LinkedHashMap msgMap = new LinkedHashMap();
		try
		{
			if(null != json && !"".equals(json))
			{
				Base64Coder bs = new Base64Coder();
				json = bs.decodeString(json);
				
				boolean xssResult = false;
				
				try
				{
					xssResult = checkForXSSError(json);
				}
				catch(Exception e)
				{
					Logger.log("Exception errCode : 2021 \nerrMsg : Error xssCheck json : " + json, "RemitAPIRequestFilter.java", "RemitAPIRequestFilter", e, Logger.CRITICAL);
				}

				if(!xssResult)
				{
					msgMap.put("msg", "Invalid input");
					Logger.log("errCode : 2021 \nerrMsg : xssCheck Fail json : " + json, "RemitAPIRequestFilter.java", "RemitAPIRequestFilter", null, Logger.CRITICAL);
				}
				else	
					msgMap = getObjectFromJson(json);
			}
		}
		catch(Throwable t) 
		{
			Logger.log("Error in getParameterDecoded while setting msgMap from json :"+json+":", "SiteValidations.java", "SiteValidations", t, Logger.CRITICAL);
		}
		return msgMap;
	}
	
	public LinkedHashMap getParameterDecodedWithoutXSSCheck(String json)
	{
		LinkedHashMap msgMap = new LinkedHashMap();
		try
		{
			if(null != json && !"".equals(json))
			{
				Base64Coder bs = new Base64Coder();
				json = bs.decodeString(json);
				
				msgMap = getObjectFromJson(json);
			}
		}
		catch(Throwable t) 
		{
			Logger.log("Error in getParameterDecoded while setting msgMap from json :"+json+":", "SiteValidations.java", "SiteValidations", t, Logger.CRITICAL);
		}
		return msgMap;
	}
	
	public static boolean checkForXSSError(String reqData)
	{
		boolean isXSSCheckFlag = true;
		
		//,"@","end",   ";"  -- because of base 64 image  (\"data:image/png;base64,iV)   "sys"   "char",
		String[] blackList = {"--",";--","/*","*/",   "nchar","varchar","nvarchar",        "alter","begin","cast","create","cursor",        "declare","delete","drop","exec","execute",        "fetch","insert","kill%", "kill ","open",        "select","sysadmin", "sys.","sysobjects","syscolumns",        "table","update"}; //- "@@", -removed
		
		String[] htmlList = {"onunload","javascript","script","onerror","onabort" ,"onblur","onchange","onclick","ondblclick","onfocus","onkeydown","onkeypress","onkeyup","onload","onmousemove","onmousedown","onmouseout","onmouseover","onmouseup","onreset","onresize","onselect","onsubmit","onDragDrop","'","%27","%22","&#40","&#41","%3b","%3c","%3e","%3f","%60"};
		
		String tmpReqData = reqData.toLowerCase().replaceAll("\\<.*?\\>","").replaceAll("%3c.*?%3e","").replaceAll("\\<.*?%3e","").replaceAll("%3c.*?\\>","").replaceAll("alert[ ]*\\(.*?\\)", "");
		
		if(!tmpReqData.equals(reqData.toLowerCase()))
		{
			isXSSCheckFlag = false;
		
			Logger.log(StringEscapeUtils.escapeJava("XSS Error - Site Validation - c1 - " + new java.util.Date() + " requestData  : " + reqData), "xssErrorPage.jsp", "xssError", null, Logger.WARNING);
			
			return isXSSCheckFlag;
		}
		
		String XSS_WHITE_LIST		= EnvProperties.getPropertyValue("XSS_WHITE_LIST") == null ? "" : EnvProperties.getPropertyValue("XSS_WHITE_LIST");

		String XSS_FULL_WORD_CHECK	= EnvProperties.getPropertyValue("XSS_FULL_WORD_CHECK") == null ? "FALSE" : EnvProperties.getPropertyValue("XSS_FULL_WORD_CHECK");
		
		for(int bCharLoop = 0; bCharLoop < blackList.length; bCharLoop++)
		{
			if(reqData.indexOf(blackList[bCharLoop]) > - 1)
			{
				isXSSCheckFlag = false;

				String fullWord = RGUtil.getFullWord(reqData, blackList[bCharLoop]);
				
				Logger.log("fullWord :"+fullWord, "xssErrorPage.jsp", "xssError", null, Logger.WARNING);
				
				if("TRUE".equals(XSS_FULL_WORD_CHECK))
				{
					if(!fullWord.equalsIgnoreCase(blackList[bCharLoop]))
					{
						isXSSCheckFlag = true;
						continue;
					}
					else
					{
						Logger.log(StringEscapeUtils.escapeJava("full word XSS Error - Site Validation - XSS_FULL_WORD_CHECK - " + new java.util.Date() + " blackList[bCharLoop]  : " +blackList[bCharLoop] + " full word found : " + fullWord), "xssErrorPage.jsp", "xssError", null, Logger.WARNING);
					}
				}
				
				if((XSS_WHITE_LIST.toLowerCase()).indexOf(","+fullWord.toLowerCase()+",") > -1)
				{
					isXSSCheckFlag = true;
					Logger.log(StringEscapeUtils.escapeJava("white list XSS Error - Site Validation - c3 - " + new java.util.Date() + " requestData  : " + reqData + " whitelist word found : " + fullWord), "xssErrorPage.jsp", "xssError", null, Logger.WARNING);
					continue;
				}
					
				Logger.log(StringEscapeUtils.escapeJava("XSS Error - Site Validation - c3 - " + new java.util.Date() + " requestData  : " + reqData + " word found : " + blackList[bCharLoop]), "xssErrorPage.jsp", "xssError", null, Logger.WARNING);
				
				return isXSSCheckFlag;
			}
		}

		reqData = reqData.toLowerCase();
		
		for (String  j : htmlList) 
		{ 
			if(reqData.indexOf(j) > -1)
			{
				isXSSCheckFlag = false;

				String fullWord = RGUtil.getFullWord(reqData, j);
				
				Logger.log("fullWord :"+fullWord, "xssErrorPage.jsp", "xssError", null, Logger.WARNING);
				
				if("TRUE".equals(XSS_FULL_WORD_CHECK))
				{
					if(!fullWord.equalsIgnoreCase(j))
					{
						isXSSCheckFlag = true;
						continue;
					}
					else
					{
						Logger.log(StringEscapeUtils.escapeJava("full word XSS Error - Site Validation - XSS_FULL_WORD_CHECK - " + new java.util.Date() + " html j  : " +j+ " full word found : " + fullWord), "xssErrorPage.jsp", "xssError", null, Logger.WARNING);
					}
				}
				
				if((XSS_WHITE_LIST.toLowerCase()).indexOf(","+fullWord.toLowerCase()+",") > -1)
				{
					isXSSCheckFlag = true;
					Logger.log(StringEscapeUtils.escapeJava("white list XSS Error - Site Validation - c3 - " + new java.util.Date() + " requestData  : " + reqData + " whitelist word found : " + fullWord), "xssErrorPage.jsp", "xssError", null, Logger.WARNING);
					continue;
				}
				
				Logger.log("XSS Error  - Site Validation - " + new java.util.Date()  + " requestData  : " +reqData + " word found : " + j, "xssErrorPage.jsp", "xssError", null, Logger.WARNING);
			
				return isXSSCheckFlag;
			}
		}	
				
		/*if(reqData.indexOf("onunload") > -1 || reqData.indexOf("javascript")  > -1 || reqData.indexOf("script")  > -1 || 
		reqData.indexOf("onerror")  > -1 || reqData.indexOf("onabort")  > -1 || 
		reqData.indexOf("onblur")  > -1 || reqData.indexOf("onchange")  > -1 || reqData.indexOf("onclick")  > -1 || 
		reqData.indexOf("ondblclick")  > -1 || reqData.indexOf("onfocus")  > -1 || reqData.indexOf("onkeydown")  > -1 || 
		reqData.indexOf("onkeypress")  > -1 || reqData.indexOf("onkeyup")  > -1 || reqData.indexOf("onload")  > -1 || 
		reqData.indexOf("onmousedown")  > -1 || reqData.indexOf("onmousemove")  > -1 || reqData.indexOf("onmouseout")  > -1 || 
		reqData.indexOf("onmouseover")  > -1 || reqData.indexOf("onmouseup")  > -1 || reqData.indexOf("onreset")  > -1 || 
		reqData.indexOf("onresize")  > -1 || reqData.indexOf("onselect")  > -1 || reqData.indexOf("onsubmit")  > -1 || 
		reqData.indexOf("ondragdrop")  > -1 || reqData.indexOf("ondblclick")  > -1 || reqData.indexOf("onsubmit")  > -1 || 
		reqData.indexOf("'")  > -1 || reqData.indexOf("%27")  > -1 || reqData.indexOf("%27")  > -1 || reqData.indexOf("%22")  > -1 || 
		reqData.indexOf("&#40")  > -1 || reqData.indexOf("&#41")  > -1 || reqData.indexOf("%3b")  > -1 || reqData.indexOf("%3c")  > -1 || 
		reqData.indexOf("%3e")  > -1 || reqData.indexOf("%3f")  > -1 || reqData.indexOf("%60")  > -1)
		{
			isXSSCheckFlag = false;

			Logger.log(StringEscapeUtils.escapeJava("XSS Error - Site Validation - c2 - " + new java.util.Date() + " requestData  : " + reqData), "xssErrorPage.jsp", "xssError", null, Logger.WARNING);
			
			return isXSSCheckFlag;
		}*/
		
		return isXSSCheckFlag;
	}
	
	public int addSessionParam(String paramName, Object obj)
	{
		SQLRepositoryController repository = new SQLRepositoryController();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		            = -1;
		String strGroupId = CurrentThreadRequest.get().get(RequestAttributeTypes.GROUPID);
		String strUlid = CurrentThreadRequest.get().get(RequestAttributeTypes.ULID);
		String strUserId = CurrentThreadRequest.get().get(RequestAttributeTypes.USERID);
		String strSessionId = CurrentThreadRequest.get().get(RequestAttributeTypes.SESSIONID);
		String paramValue = "";
		
		//Logger.log("inside addSessionParam with object input", "SiteValidations.java", "SiteValidations", null, Logger.INFO, strGroupId);
		
		paramValue = new RGUtil().convertObjToString(obj, strGroupId);
		
		try
		{
			insQry.append(" INSERT INTO SessionParams (			");
			insQry.append("		groupId,						");
			insQry.append("		ulId,							");
			insQry.append("		sessionId,						");
			insQry.append("		paramName,						");
			insQry.append("		paramValue,						");
			insQry.append("		createdBy						");
			insQry.append("		) VALUES (				    	");
			insQry.append("		? , ? , ?, ? , ? , ?  )	    	");

			params.add(strGroupId);
			paramTypes.add(0);
			params.add(strUlid);
			paramTypes.add(0);
			params.add(strSessionId);
			paramTypes.add(0);
			params.add(paramName);
			paramTypes.add(0);
			params.add(paramValue);
			paramTypes.add(0);
			params.add(strUserId);
			paramTypes.add(0);
			
			insertResult = repository.executeQuery(insQry, params, paramTypes, strGroupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in addSessionParam", "SiteValidations.java", "SiteValidations", t, Logger.CRITICAL, strGroupId);
			insertResult = -1;
		}
		finally
		{
			params     = null;
			paramTypes = null;
			insQry     = null;
		}

		return insertResult;
	}
	
	/*public int addSessionParam(String paramName, String paramValue)
	{
		SQLRepositoryController repository = new SQLRepositoryController();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		            = -1;
		String strGroupId = CurrentThreadRequest.get().get(RequestAttributeTypes.GROUPID);
		String strUlid = CurrentThreadRequest.get().get(RequestAttributeTypes.ULID);
		String strUserId = CurrentThreadRequest.get().get(RequestAttributeTypes.USERID);
		
		Logger.log("inside addSessionParam with string input", "SiteValidations.java", "SiteValidations", null, Logger.INFO, strGroupId);
		
		try
		{
			insQry.append(" INSERT INTO SessionParams (			");
			insQry.append("		groupId,						");
			insQry.append("		ulId,							");
			insQry.append("		paramName,						");
			insQry.append("		paramValue,						");
			insQry.append("		createdBy						");
			insQry.append("		) VALUES (				    	");
			insQry.append("		? , ? , ?, ? , ?  )	    		");

			params.add(strGroupId);
			paramTypes.add(0);
			params.add(strUlid);
			paramTypes.add(0);
			params.add(paramName);
			paramTypes.add(0);
			params.add(paramValue);
			paramTypes.add(0);
			params.add(strUserId);
			paramTypes.add(0);
			
			insertResult = repository.executeQuery(insQry, params, paramTypes, strGroupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in addSessionParam", "SiteValidations.java", "SiteValidations", t, Logger.CRITICAL, strGroupId);
			insertResult = -1;
		}
		finally
		{
			params     = null;
			paramTypes = null;
			insQry     = null;
		}

		return insertResult;
	}*/
	
	public Object getSessionParam(String paramName)
	{
		SQLRepositoryController repository = new SQLRepositoryController();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();
		String paramValue;
		String strGroupId = CurrentThreadRequest.get().get(RequestAttributeTypes.GROUPID);
		String strUlid = CurrentThreadRequest.get().get(RequestAttributeTypes.ULID);
		String strSessionId = CurrentThreadRequest.get().get(RequestAttributeTypes.SESSIONID);

		try
		{
			if("ORACLE".equals(SQLRepository.getDatabaseType(strGroupId)))
				query.append(" SELECT				");
			else
				query.append(" SELECT TOP 1			");
			
			query.append("		paramName,			");
			query.append("		paramValue	        ");
			query.append(" FROM						");
			query.append("		SessionParams		");
			query.append(" WHERE					");
			query.append("		groupId = ?		    ");
			//query.append(" AND  sessionId = ?		");
			query.append(" AND  ulId = ?		    ");
			query.append(" AND  paramName = ?		");
			query.append(" ORDER BY createdDate desc");
			
			if("ORACLE".equals(SQLRepository.getDatabaseType(strGroupId)))
				query.append(" FETCH FIRST 1 ROWS ONLY	");
			
			params.add(strGroupId);
			paramTypes.add(0);
			//params.add(strSessionId);
			//paramTypes.add(0);
			params.add(strUlid);
			paramTypes.add(0);
			params.add(paramName);
			paramTypes.add(0);
			
			result = repository.getRepositoryItems(query,params, paramTypes, strGroupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getSessionParam", "SiteValidations.java", "SiteValidations", t, Logger.CRITICAL, strGroupId);
		}
		finally
		{
			query = null;
		}
		
		if(null != result && result.size() > 0)
		{
			paramValue = (String)((String[])result.get(0))[1];
			return new RGUtil().convertStrToObj(paramValue, strGroupId);
		}

		return null;
	}
	
	public int removeSessionParam(String paramName)
	{
		SQLRepositoryController repository = new SQLRepositoryController();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry             = new StringBuffer(1000);
		int delResult                = -1;
		String strGroupId = CurrentThreadRequest.get().get(RequestAttributeTypes.GROUPID);
		String strUlid = CurrentThreadRequest.get().get(RequestAttributeTypes.ULID);

		try
		{	   
			updQry.append(" DELETE FROM	SessionParams WHERE	");
			updQry.append(" 	groupId	= ?					");
			updQry.append(" AND	ulId	= ?					");
			updQry.append(" AND	paramName	= ?				");

			params.add(strGroupId);
			paramTypes.add(0);
			params.add(strUlid);
			paramTypes.add(0);
			params.add(paramName);
			paramTypes.add(0);

			delResult = repository.executeQuery(updQry, params, paramTypes, strGroupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in removeSessionParam", "SiteValidations.java", "SiteValidations", t, Logger.CRITICAL, strGroupId);
			delResult = -1;
		}
		finally
		{
			params     = null;
			paramTypes = null;
			updQry     = null;
		}

		return delResult;
	}
	
	public boolean validateMPINOTP(String txtboxName, String displayName,String value)
	{
	    boolean flag = true;
	    Set<Integer> set = new HashSet<>();
	  
	    try
	    {
	        checkIntegerValue(txtboxName, displayName, value);
	        checkIsPositive(txtboxName, displayName, value);
	       
	        if(value.length() != 6)
	        {       
	            addErrorMessage(txtboxName, "MPIN OTP length should be 6 digit", "context", displayName, value);
				flag = false;
	            return false;
	        }
	      
	        int[] numbers = new int[value.length()];
	        for (int i = 0; i < value.length(); i++) {
            	
	            numbers[i] = value.charAt(i) - '0';             
	         
	            if(!set.add(numbers[i])){
					addErrorMessage(txtboxName, "constraint.repeatMpins.violated", "context", displayName, value);
					//addErrorMessage(txtboxName, "MPIN should not be in repetative character", "context", displayName, value);
					flag = false;
	                return false;
	            }              
	        }     
	      
	        int ascending = 0;
	        for(int j = 0; j< numbers.length - 1 ; j++)
	        {              
	            if(numbers[j]+1 == numbers[j+1]){
	                ascending++;
	            }else{
	                ascending = 0;
	            }
	            if(ascending == 2)
	            {
	                addErrorMessage(txtboxName, "constraint.repeatMpins.violated", "context", displayName, value);
	               // addErrorMessage(txtboxName, "MPIN value should not be incremental", "context", displayName, value);
	                flag = false;
					return false;        
	            }
	        }          
	      
	        if(flag) {
	            ascending = 0;
	            for(int j = numbers.length - 1 ; j > 0  ; j--) {                   
	                if(numbers[j]+1 == numbers[j-1]){
	                    ascending++;
	                }else{
	                    ascending = 0;
	                }
	                if(ascending == 2)
	                {
	                    addErrorMessage(txtboxName, "constraint.repeatMpins.violated", "context", displayName, value);
	                   // addErrorMessage(txtboxName, "MPIN value should not be decremental", "context", displayName, value);

	                    flag = false;
						return false;                       
	                }
	            }            
	        }      
	    }
	    catch(Exception e)
	    {
	        flag = false;
			return false;
	    }  
	    
	    return true;
	}
	
	/**
	 * @param txtboxName String contains the name of the textbox which is passed to the method
	 * @param displayName String contains the display name of the field which has to be printed
	 * while printing the errors
	 * @param value String contains the value which the user has entered at the front-end.
	 *
	 */
	public boolean checkTxnRefNo(String txtboxName, String displayName, String value) {
	
		value = checkInputValue(value);
		
		if(!checkSpaceValueEntered(txtboxName, displayName, value)) return false;
		
		if(!validateLength(txtboxName, displayName, value, 7, 25)) return false;
		
		if (!value.equals(""))
		{
			Map<String, String> map = new HashMap<String, String>();
			value = value.trim();
			String validStr = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ-0123456789";
			int strLen = value.length();		
			char charArray[] = value.toCharArray();
	
			for(int i=0;i<strLen;i++) {
				
				if((validStr.indexOf(charArray[i]))== -1) {
				
					map.put("context", displayName);
					map.put("char", "" + charArray[i]);
					addErrorMessage(txtboxName, "constraint.SpecialCharacter.violated", map, value);
					map = null;
					return false;				
				}
			}
			
			validStr = null;
			map = null;
		}
		
		return true;
	}
	
	// for before login scenario ulid will be passed and not auto generated
	public int addSessionParam(String ulid, String paramName, Object obj)
	{
		SQLRepositoryController repository = new SQLRepositoryController();
		ArrayList<Object> params		= new ArrayList<>();
		ArrayList<Integer> paramTypes	= new ArrayList<>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		            = -1;
		String strGroupId = CurrentThreadRequest.get().get(RequestAttributeTypes.GROUPID);
		String strUlid = ulid;
		String strUserId = paramName;
		String strSessionId = CurrentThreadRequest.get().get(RequestAttributeTypes.SESSIONID);
		String paramValue = "";
		
		paramValue = new RGUtil().convertObjToString(obj, strGroupId);
		
		try
		{
			insQry.append(" INSERT INTO SessionParams (			");
			insQry.append("		groupId,						");
			insQry.append("		ulId,							");
			insQry.append("		sessionId,						");
			insQry.append("		paramName,						");
			insQry.append("		paramValue,						");
			insQry.append("		createdBy						");
			insQry.append("		) VALUES (				    	");
			insQry.append("		? , ? , ?, ? , ? , ?  )	    	");

			params.add(strGroupId);
			paramTypes.add(0);
			params.add(strUlid);
			paramTypes.add(0);
			params.add(strSessionId);
			paramTypes.add(0);
			params.add(paramName);
			paramTypes.add(0);
			params.add(paramValue);
			paramTypes.add(0);
			params.add(strUserId);
			paramTypes.add(0);
			
			insertResult = repository.executeQuery(insQry, params, paramTypes, strGroupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in addSessionParam", "SiteValidations.java", "SiteValidations", t, Logger.CRITICAL, strGroupId);
			insertResult = -1;
		}
		finally
		{
			params     = null;
			paramTypes = null;
			insQry     = null;
		}

		return insertResult;
	}

	public Object getSessionParam(String ulid, String paramName)
	{
		SQLRepositoryController repository = new SQLRepositoryController();
		ArrayList<Object> params		= new ArrayList<>();
		ArrayList<Integer> paramTypes	= new ArrayList<>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();
		String paramValue;
		String strGroupId = CurrentThreadRequest.get().get(RequestAttributeTypes.GROUPID);
		String strUlid = ulid;
		String strSessionId = CurrentThreadRequest.get().get(RequestAttributeTypes.SESSIONID);

		try
		{
			if("ORACLE".equals(SQLRepository.getDatabaseType(strGroupId)))
				query.append(" SELECT				");
			else
				query.append(" SELECT TOP 1			");
			
			query.append("		paramName,			");
			query.append("		paramValue	        ");
			query.append(" FROM						");
			query.append("		SessionParams		");
			query.append(" WHERE					");
			query.append("		groupId = ?		    ");
			//query.append(" AND  sessionId = ?		");
			query.append(" AND  ulId = ?		    ");
			query.append(" AND  paramName = ?		");
			query.append(" ORDER BY createdDate desc");
			
			if("ORACLE".equals(SQLRepository.getDatabaseType(strGroupId)))
				query.append(" FETCH FIRST 1 ROWS ONLY	");
			
			params.add(strGroupId);
			paramTypes.add(0);
			//params.add(strSessionId);
			//paramTypes.add(0);
			params.add(strUlid);
			paramTypes.add(0);
			params.add(paramName);
			paramTypes.add(0);
			
			result = repository.getRepositoryItems(query,params, paramTypes, strGroupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getSessionParam", "SiteValidations.java", "SiteValidations", t, Logger.CRITICAL, strGroupId);
		}
		finally
		{
			query = null;
		}
		
		if(null != result && result.size() > 0)
		{
			paramValue = (String)((String[])result.get(0))[1];
			return new RGUtil().convertStrToObj(paramValue, strGroupId);
		}

		return null;
	}
	
	public int removeSessionParam(String ulid, String paramName)
	{
		SQLRepositoryController repository = new SQLRepositoryController();
		ArrayList<Object> params		= new ArrayList<>();
		ArrayList<Integer> paramTypes	= new ArrayList<>();
		StringBuffer updQry             = new StringBuffer(1000);
		int delResult                = -1;
		String strGroupId = CurrentThreadRequest.get().get(RequestAttributeTypes.GROUPID);
		String strUlid = ulid;

		try
		{	   
			updQry.append(" DELETE FROM	SessionParams WHERE	");
			updQry.append(" 	groupId	= ?					");
			updQry.append(" AND	ulId	= ?					");
			updQry.append(" AND	paramName	= ?				");

			params.add(strGroupId);
			paramTypes.add(0);
			params.add(strUlid);
			paramTypes.add(0);
			params.add(paramName);
			paramTypes.add(0);

			delResult = repository.executeQuery(updQry, params, paramTypes, strGroupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in removeSessionParam", "SiteValidations.java", "SiteValidations", t, Logger.CRITICAL, strGroupId);
			delResult = -1;
		}
		finally
		{
			params     = null;
			paramTypes = null;
			updQry     = null;
		}

		return delResult;
	}

	public static void main(String[] args) 
	{
		/*SiteValidations sv = new SiteValidations();
		sv.initializeValidation();
		try {
			//sv.validateCountryZipCode("pExpDay", "label.common.passportExpDay","GB", "a34432");
			 //sv.isDate ("pExpDay", "label.common.passportExpDay","15", "10", "2000"); 
			 
			//sv.validateEmailId("", "test@te.st.com");
		} catch (Exception e) {
			
			// TODO Auto-generated catch block
		}
		*/
	}
	
	public boolean validateGroupID(String txtboxName, String displayName, String value)
	{
		value = checkInputValue(value);		
		if(!checkSpaceValueEntered(txtboxName, displayName, value)) return false;	
		
		if (!value.trim().equals(""))
		{
			Map<String, String> map = new HashMap<String, String>();
			value = value.trim();
			String validStr = " abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ-0123456789.";
			int strLen = value.length();		
			char charArray[] = value.toCharArray();

			for(int i=0;i<strLen;i++) {
				
				if((validStr.indexOf(charArray[i]))== -1) {
				
					map.put("context", displayName);
					map.put("char", "" + charArray[i]);
					addErrorMessage(txtboxName, "constraint.SpecialCharacter.violated", map, value);
					map = null;
					return false;				
				}
			}
			
			validStr = null;	
			map = null;
		}
		return true;
	}
	
	public static boolean validateAplhaOrAlphaNumeric(String txtboxName, String displayName, String value, int minSize, int maxSize) 
	{		
		if (!value.equals("")) 
		{	
			Map<String, String> map = new HashMap<String, String>();
			int strLen 				= value.length();
			
			if(strLen < 1 || minSize < 1) 
			{
				map.put("context", displayName);
				map.put("min", "2");
				map = null;
				return false;				
			}
			
			if(minSize == maxSize) 
			{				
				if(strLen != minSize)
				{
					map.put("context", displayName);
					map.put("length", Integer.toString(minSize));
					map = null;
					return false;
				}
			}
			else 
			{
				if((strLen < minSize) || (strLen > maxSize)) 
				{
					map.put("context", displayName);
					map.put("min", Integer.toString(minSize));				
					map.put("max", Integer.toString(maxSize));
					map = null;
					return false;
				}
			}
			
			String validStr = " abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ-0123456789";
			String validStr1 = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";
			int num = -1;
			char charArray[] = value.toCharArray();

			for(int i=0;i<strLen;i++){			
				
				if((validStr.indexOf(charArray[i]))== -1){
					
					map.put("context", displayName);
					map.put("char", "" + charArray[i]);				
					map = null;
					return false;				
				}
				
				if(validStr1.indexOf(charArray[i])>=0)
				{
					num++;
				}				
			}
			
			if (!(num >= 0))
			{
				return false;
			}			
		}
		
		return true;
	}
	
	public boolean isValidForAlphaOrAlphaNumeric(String txtboxName, String displayName, String value, int minSize, int maxSize) {
	    if (value == null || value.trim().isEmpty()) {
	        return false;
	    }

	    int length = value.length();

	    // Length check
	    if (length < minSize || length > maxSize) {
	        return false;
	    }

	    // Regex to allow only letters, digits, space, and hyphen
	    if (!value.matches("[a-zA-Z0-9\\- ]+")) {
	        return false;
	    }

	    // Ensure at least one letter exists
	    if (!value.matches(".*[a-zA-Z].*")) {
	        return false;
	    }

	    return true;
	}


	
	public boolean checkAlphaOrNumericOrSpaces(String txtboxName, String displayName, String value) {
	    value = checkInputValue(value);

	  //  if (!checkSpaceValueEntered(txtboxName, displayName, value)) return false;

	    Map<String, String> map = new HashMap<String, String>();

	    if ((value.length() > 100)) {
	        map.put("context", displayName);
	        map.put("max", "100");
	        addErrorMessage(txtboxName, "constraint.Max.violated", map, value);
	        map = null;
	        return false;
	    }

	    if (!value.equals("")) {
	        String validStr = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789 ";
	        int strLen = value.length();
	        char charArray[] = value.toCharArray();

	        for (int i = 0; i < strLen; i++) {
	            if ((validStr.indexOf(charArray[i])) == -1) {
	                map.put("context", displayName);
	                map.put("char", "" + charArray[i]);
	                addErrorMessage(txtboxName, "constraint.SpecialCharacter.violated", map, value);
	                map = null;
	                return false;
	            }
	        }

	        validStr = null;
	        map = null;
	    }

	    return true;
	}
	
	public boolean checkAlphaOrNumericOrSpacesWithLength(String txtboxName, String displayName, String value,int max) {
	    value = checkInputValue(value);

	  //  if (!checkSpaceValueEntered(txtboxName, displayName, value)) return false;

	    Map<String, String> map = new HashMap<String, String>();

	    if ((value.length() > max)) {
	        map.put("context", displayName);
	        map.put("max", Integer.toString(max));
	        addErrorMessage(txtboxName, "constraint.Max.violated", map, value);
	        map = null;
	        return false;
	    }

	    if (!value.equals("")) {
	        String validStr = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789 ";
	        int strLen = value.length();
	        char charArray[] = value.toCharArray();

	        for (int i = 0; i < strLen; i++) {
	            if ((validStr.indexOf(charArray[i])) == -1) {
	                map.put("context", displayName);
	                map.put("char", "" + charArray[i]);
	                addErrorMessage(txtboxName, "constraint.SpecialCharacter.violated", map, value);
	                map = null;
	                return false;
	            }
	        }

	        validStr = null;
	        map = null;
	    }

	    return true;
	}
	
	public boolean validateLengthWithSpaces(String txtboxName, String displayName, String value, int minSize, int maxSize)
	{
		value = checkInputValue(value);
		
		//if(!checkSpaceValueEntered(txtboxName, displayName, value)) return false;
				
		if (!value.equals("")) 
		{
			Map<String, String> map = new HashMap<String, String>();
			int strLen 				= value.length();
			
			if(minSize == maxSize) 
			{				
				if(strLen != minSize)
				{
					map.put("context", displayName);
					map.put("length", Integer.toString(minSize));
					addErrorMessage(txtboxName, "constraint.ExactLength.violated", map, value);
					map = null;
					return false;
				}
			}
			else 
			{
				if((strLen < minSize) || (strLen > maxSize)) 
				{
					map.put("context", displayName);
					map.put("min", Integer.toString(minSize));				
					map.put("max", Integer.toString(maxSize));
					addErrorMessage(txtboxName, "constraint.Length.violated", map, value);
					map = null;
					return false;
				}
			}
		}
		
		return true;
	}
	
	/**
	 * This method validates that the input contains only alphabets, numbers, or alphanumeric characters,
	 * with an optional parameter to allow specific special characters.
	 *
	 * @param txtboxName String contains the name of the textbox which is passed to the method
	 * @param displayName String contains the display name of the field which has to be printed
	 * while printing the errors
	 * @param value String contains the value which the user has entered at the front-end.
	 * @param allowedSpecialChars String containing special characters to be allowed (empty means no special chars allowed)
	 * @return boolean true if validation passes, false otherwise
	 */
	public boolean validateAlphaOrNumericOrAlphaNumericWithSpecialChars(String txtboxName, String displayName, String value, String allowedSpecialChars) {
	    value = checkInputValue(value);
	    
	    if(!checkSpaceValueEntered(txtboxName, displayName, value)) return false;
	    
	    if (value.equals("")) {
	        return true;
	    }
	    
	    Map<String, String> map = new HashMap<String, String>();
	    String validStr = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
	    
	    // Add allowed special characters if provided
	    if (allowedSpecialChars != null && !allowedSpecialChars.equals("")) {
	        validStr += allowedSpecialChars;
	    }
	    
	    int strLen = value.length();
	    char charArray[] = value.toCharArray();
	    
	    // Check for invalid characters
	    for(int i=0; i<strLen; i++) {
	        if((validStr.indexOf(charArray[i])) == -1) {
	            map.put("context", displayName);
	            map.put("char", "" + charArray[i]);
	            addErrorMessage(txtboxName, "constraint.SpecialCharacter.violated", map, value);
	            map = null;
	            return false;
	        }
	    }
	    
	    // Check if it's at least alphabetic or numeric (not required to be both)
	    boolean hasAlpha = false;
	    boolean hasNumeric = false;
	    
	    for(int i=0; i<charArray.length; i++) {
	        if(charArray[i] >= '0' && charArray[i] <= '9') {
	            hasNumeric = true;
	        } else if((charArray[i] >= 'A' && charArray[i] <= 'Z') || 
	                  (charArray[i] >= 'a' && charArray[i] <= 'z')) {
	            hasAlpha = true;
	        }
	        
	        // If we've found both, we can break early
	        if(hasAlpha && hasNumeric) {
	            break;
	        }
	    }
	    
	    // If it's neither alphabetic nor numeric (just special chars)
	    if(!hasAlpha && !hasNumeric) {
	        addErrorMessage(txtboxName, "constraint.AlphaOrNumeric.violated", "context", displayName, value);
	        return false;
	    }
	    
	    map = null;
	    return true;
	}
	
	public boolean checkDecimalValueAndLength(String txtboxName, String displayName, String value,
			Integer minLengthBeforeDecimal, Integer maxLengthBeforeDecimal, Integer maxLengthAfterDecimal) {

		// Handle null or empty input - return true as per requirement
		if (value == null || value.trim().isEmpty()) {
			return true;
		}

		value = value.trim();
		Map<String, String> map = new HashMap<>();

		try {
			// 1. Basic numeric format validation
			if (!value.matches("^-?\\d+(\\.\\d+)?$")) {
				addErrorMessage(txtboxName, "constraint.AssertValid.violated", "context", displayName, value);
				return false;
			}

			// 2. Check if it's negative (if needed)
			boolean isNegative = value.startsWith("-");
			String absoluteValue = isNegative ? value.substring(1) : value;

			// 3. Split into integer and decimal parts
			String[] parts = absoluteValue.split("\\.");
			String integerPart = parts[0];
			String decimalPart = parts.length > 1 ? parts[1] : null;

			// 4. Validate integer part length
			if (minLengthBeforeDecimal != null && integerPart.length() < minLengthBeforeDecimal) {
				map.put("context", displayName);
				map.put("min", minLengthBeforeDecimal.toString());
				map.put("current", String.valueOf(integerPart.length()));
				addErrorMessage(txtboxName, "The minimum length before the decimal violated the permissible limit.", map, value);
				return false;
			}

			if (maxLengthBeforeDecimal != null && integerPart.length() > maxLengthBeforeDecimal) {
				map.put("context", displayName);
				map.put("max", maxLengthBeforeDecimal.toString());
				map.put("current", String.valueOf(integerPart.length()));
				addErrorMessage(txtboxName, "The specified digits before the decimal exceeds the permissible limit.", map, value);
				return false;
			}

			// 5. Validate decimal part length (if decimal exists)
			if (decimalPart != null) {
				if (maxLengthAfterDecimal != null && decimalPart.length() > maxLengthAfterDecimal) {
					map.put("context", displayName);
					map.put("max", maxLengthAfterDecimal.toString());
					map.put("current", String.valueOf(decimalPart.length()));
					addErrorMessage(txtboxName, "The specified decimal part exceeds the permissible limit.", map, value);
					return false;
				}
			} else {
				// If no decimal part but one was expected, you could add validation here
			}

			// 6. Final numeric validation to ensure it's a valid number
			try {
				Double.parseDouble(value);
			} catch (NumberFormatException nfe) {
				addErrorMessage(txtboxName, "constraint.AssertValid.violated", "context", displayName, value);
				return false;
			}

			return true;

		} finally {
			map = null;
		}
	}


} ///:~
