/*
 * @(#)SendModeHandlerBean.java	29-Mar-2012
 *
 * Copyright 2012 Auenues. All Rights Reserved.
 * 
 * This software is the proprietary information of Avenues.
 * Use is subject to license terms.
 */
 
package com.api.remitGuru.component.controller;

import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.Map;

import javax.ejb.Remote;
import javax.ejb.SessionContext;
import javax.ejb.Stateless;

import com.api.remitGuru.component.domain.SendMode;
import com.api.remitGuru.component.util.EJBThreadUtil;

/**
 * This class is a Stateless Session Bean for SendMode.java
 *
 *
 *
 * @author		shankar
 * @version 	1.00, 29-Mar-2012
 */

@Stateless
@Remote(SendModeHandler.class)
public class SendModeHandlerBean implements SendModeHandler{
	
	private  SessionContext sessionContext = null;
	
	SendMode sendMode = new SendMode();
	
	public int addSendMode(ArrayList sendModeInfo, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return sendMode.addSendMode(sendModeInfo);
	}
	
	public int checkSendModeExists(String sendModeCode, String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return sendMode.checkSendModeExists(sendModeCode, groupId);
	}
	
	public ArrayList getActiveSendModeList(String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return sendMode.getActiveSendModeList(groupId);
	}
	
	public ArrayList getSendModeDetails(String sendModeCode, String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return sendMode.getSendModeDetails(sendModeCode, groupId);
	}
	
	public int modifySendMode(ArrayList formData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return sendMode.modifySendMode(formData);
	}
	
	public int addCountryCurrencySendMode(ArrayList countryCurrencyInfo, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return sendMode.addCountryCurrencySendMode(countryCurrencyInfo);
	}
	
	public int checkCountryCurrencySendModeExists(String countryCode, String currencyCode, String sendModeCode, String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return sendMode.checkCountryCurrencySendModeExists(countryCode,currencyCode,sendModeCode, groupId);	
	}
	
	public ArrayList getCountryCurrencySendModeList(String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return sendMode.getCountryCurrencySendModeList(groupId);
	}
	
	public ArrayList getCountryCurrencySendMode(String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return sendMode.getCountryCurrencySendMode(groupId);
	}
	
	public int modifyGroupCountryCurrencySendMode(ArrayList grpCtryCurrencyInfo, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return sendMode.modifyGroupCountryCurrencySendMode(grpCtryCurrencyInfo);
	}
	
	public int mapGroupCountryCurrencySendMode(ArrayList grpCntCurData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return sendMode.mapGroupCountryCurrencySendMode(grpCntCurData);
	}
	
	public int checkGroupCountryCurrencySendModeExists(String groupId, String countryCode, String currencyCode, String sendModeCode, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return sendMode.checkGroupCountryCurrencySendModeExists(groupId, countryCode, currencyCode, sendModeCode);
	}
	
	public ArrayList getGroupCountryCurrencySendModeList(String groupId, Map<String,String> threadAttributes){
		
		return sendMode.getGroupCountryCurrencySendModeList(groupId);
	}
	
	public ArrayList getGroupCountryCurrencySendModeList(String groupId, String countryCode, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return sendMode.getGroupCountryCurrencySendModeList(groupId, countryCode);
	}
	
	public ArrayList getGroupCountryCurrencySendModeDtl(String groupId, String countryCode, String currencyCode, String sendModeCode, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return sendMode.getGroupCountryCurrencySendModeDtl(groupId, countryCode, currencyCode, sendModeCode);
	}
	
	public ArrayList getGroupCountryCurrencySendMode(String groupId, String countryCode, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return sendMode.getGroupCountryCurrencySendMode(groupId, countryCode);
	}
	
	public ArrayList getCorrBankGroupCountryCurrencySendModeList(String groupId,String bankId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return sendMode.getCorrBankGroupCountryCurrencySendModeList(groupId,bankId);
	}
	
	public ArrayList getGroupSendModeProgramNameList(String groupId, String countryCode,String sendModeCode,String programCode, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return sendMode.getGroupSendModeProgramNameList(groupId,countryCode,sendModeCode,programCode);
	}
	
	public ArrayList getSendModeProgramCodeList(ArrayList sendData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return sendMode.getSendModeProgramCodeList(sendData);
	}
	//--------------- END OF BUSINESS METHODS ------------------------
	
	//Implementing SessionBeanInterface methods.....//
	public void setSessionContext(SessionContext sessionCtx) throws javax.ejb.EJBException, RemoteException	{
		
		this.sessionContext = sessionCtx;
	}	
	
	//Serialization of BeanObject is to be done here.....//
	private void writeObject(java.io.ObjectOutputStream out) throws java.io.IOException {
		//write non-serializable attributes here
		out.defaultWriteObject();
	}

	private void readObject(java.io.ObjectInputStream in) throws java.io.IOException, ClassNotFoundException {
		//read non-serializable attributes here
		in.defaultReadObject();
	}
	// serialization done //

	/**
     * Used to print the String representation of this object.
     *
     */
	public String toString () {

        return "SendModeHandlerBean -- Stateless Session Bean.";
    }			
}

