/*
 * @(#)ReceiveModeHandlerBean.java	29-Mar-2012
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

import com.api.remitGuru.component.domain.ReceiveMode;
import com.api.remitGuru.component.util.EJBThreadUtil;

/**
 * This class is a Stateless Session Bean for ReceiveMode.java
 *
 *
 *
 * @author		shankar
 * @version 	1.00, 29-Mar-2012
 */

@Stateless
@Remote(ReceiveModeHandler.class)
public class ReceiveModeHandlerBean implements ReceiveModeHandler{

	private  SessionContext sessionContext = null;
	
	ReceiveMode receiveMode = new ReceiveMode();
	
	public int addReceiveMode(ArrayList receiveModeInfo, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return receiveMode.addReceiveMode(receiveModeInfo);
	}
	
	public int checkReceiveModeExists(String receiveModeCode, String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return receiveMode.checkReceiveModeExists(receiveModeCode,groupId);
	}
	
	public ArrayList getReceiveModeDetails(String receiveModeCode, String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return receiveMode.getReceiveModeDetails(receiveModeCode,groupId);
	}
	
	public int modifyReceiveMode(ArrayList formData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return receiveMode.modifyReceiveMode(formData);
	}
	
	public ArrayList getReceiveModeList(String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return receiveMode.getReceiveModeList(groupId);
	}
	
	public int addCountryCurrencyReceiveMode(ArrayList countryCurrencyInfo, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return receiveMode.addCountryCurrencyReceiveMode(countryCurrencyInfo);
	}
	
	public int checkCountryCurrencyReceiveModeExists(String countryCode, String currencyCode, String receiveModeCode, String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return receiveMode.checkCountryCurrencyReceiveModeExists(countryCode, currencyCode, receiveModeCode,groupId);
	}
	
	public ArrayList getCountryCurrencyReceiveModeList(String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return receiveMode.getCountryCurrencyReceiveModeList(groupId);
	}
	
	public ArrayList getGroupCountryCurrencyReceiveModeList(String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return receiveMode.getGroupCountryCurrencyReceiveModeList(groupId);
	}
	
	public int mapGroupCountryCurrencyReceiveMode(ArrayList grpCntCurData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return receiveMode.mapGroupCountryCurrencyReceiveMode(grpCntCurData);
	}
	
	public int checkGroupCountryCurrencyReceiveModeExists(String groupId, String countryCode, String currencyCode,String receiveModeCode, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return receiveMode.checkGroupCountryCurrencyReceiveModeExists(groupId, countryCode, currencyCode, receiveModeCode);
	}
	
	public ArrayList getGroupCountryCurrencyReceiveModeList(String groupId, String recvCountryCode, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return receiveMode.getGroupCountryCurrencyReceiveModeList(groupId, recvCountryCode);
	}
	
	public ArrayList getGroupCountryCurrencyReceiveModeList(ArrayList countryData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return receiveMode.getGroupCountryCurrencyReceiveModeList(countryData);
	}
	
	public ArrayList getWalletMasterDataList(ArrayList countryData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return receiveMode.getWalletMasterDataList(countryData);
	}
	
	public int modifyGroupCountryCurrencyReceiveMode(ArrayList grpCtryCurrencyInfo, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return receiveMode.modifyGroupCountryCurrencyReceiveMode(grpCtryCurrencyInfo);
	}
	
	public ArrayList getGroupCountryCurrencyReceiveMode(String groupId,String countryCode, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return receiveMode.getGroupCountryCurrencyReceiveMode(groupId,countryCode);
	}
	
	public ArrayList getGroupCountryCurrencyReceiveModeDtl(String groupId ,String countryCode ,String currencyCode ,String receiveModeCode, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return receiveMode.getGroupCountryCurrencyReceiveModeDtl(groupId, countryCode, currencyCode, receiveModeCode);
	}
	
   public ArrayList getGroupCountryCurrencyTransactionType(ArrayList countryData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return receiveMode.getGroupCountryCurrencyTransactionType(countryData);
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

        return "ReceiveModeHandlerBean -- Stateless Session Bean.";
    }		
}
