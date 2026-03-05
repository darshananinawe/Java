/*
 * @(#)GroupCountryCurrencyHandlerBean.java	23-April-2012
 *
 * Copyright 2012 Auenues. All Rights Reserved.
 * 
 * This software is the proprietary information of Avenues.
 * Use is subject to license terms.
 */
 
package com.api.remitGuru.component.controller;

import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Map;

import javax.ejb.Remote;
import javax.ejb.SessionContext;
import javax.ejb.Stateless;

import com.api.remitGuru.component.domain.GroupCountryCurrency;
import com.api.remitGuru.component.util.EJBThreadUtil;

/**
 * This class is a Stateless Session Bean for GroupCountryCurrency.java
 *
 *
 *
 * @author		Avenues
 * @version 	1.00, 23-April-2012
 */

@Stateless
@Remote(GroupCountryCurrencyHandler.class)
public class GroupCountryCurrencyHandlerBean implements GroupCountryCurrencyHandler{
	
	private  SessionContext sessionContext = null;

	GroupCountryCurrency  groupCountryCurrency = new  GroupCountryCurrency();
	
	
	public int mapGroupCountryCurrency(ArrayList grpCntCurData,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		 return groupCountryCurrency.mapGroupCountryCurrency(grpCntCurData);
	}
	
	public int checkGroupCountryCurrencyExists(String groupId, String countryCode, String currencyCode,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		 return groupCountryCurrency.checkGroupCountryCurrencyExists(groupId,countryCode,currencyCode);
	}
	
	public ArrayList getGroupCountryCurrency(String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCountryCurrency.getGroupCountryCurrency(groupId);
	}
	
	public ArrayList getActiveGroupCountryCurrency(String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCountryCurrency.getActiveGroupCountryCurrency(groupId);
	}
	
	public ArrayList getActiveCountryWiseGroupCountryCurrency(String groupId,String sendCountry,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCountryCurrency.getActiveCountryWiseGroupCountryCurrency(groupId,sendCountry);
	}
	
	public int modifyGroupCountryCurrency(ArrayList grpCtryCurrencyInfo,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCountryCurrency.modifyGroupCountryCurrency(grpCtryCurrencyInfo);
	}	
	
	public int mapGroupRecvCountryCurrency(ArrayList grpCntCurData,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCountryCurrency.mapGroupRecvCountryCurrency(grpCntCurData);
	}
	
	public int checkGroupRecvCountryCurrencyExists(String groupId, String countryCode, String currencyCode,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCountryCurrency.checkGroupRecvCountryCurrencyExists(groupId,countryCode,currencyCode);
	}
	
	public ArrayList getGroupRecvCountryCurrency(String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCountryCurrency.getGroupRecvCountryCurrency(groupId);
	}
	
	public int modifyGroupRecvCountryCurrency(ArrayList grpCtryCurrencyInfo,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCountryCurrency.modifyGroupRecvCountryCurrency(grpCtryCurrencyInfo);
	}
	
	public int mapGroupReceivingCountryCurrency(ArrayList grpCntCurData,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCountryCurrency.mapGroupReceivingCountryCurrency(grpCntCurData);
	}
	
	public int checkGroupReceivingCountryCurrencyExists(String groupId, String sendCountryCode, String sendCurrencyCode, String recvCountryCode,String recvCurrencyCode,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCountryCurrency.checkGroupReceivingCountryCurrencyExists(groupId,sendCountryCode,sendCurrencyCode,recvCountryCode,recvCurrencyCode);
	}
	
	public int modifyGroupCountryCurrencyReceivingCountryCurrency(ArrayList grpCtryCurrencyInfo,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCountryCurrency.modifyGroupCountryCurrencyReceivingCountryCurrency(grpCtryCurrencyInfo);
	}
	
	public ArrayList getGroupCountryCurrencyReceivingList(String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCountryCurrency.getGroupCountryCurrencyReceivingList(groupId);
	}
	
	public ArrayList getGroupCountryCurrency(String groupId,String countryCode,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCountryCurrency.getGroupCountryCurrency(groupId,countryCode);
	}
	
	public ArrayList getGroupCountryCurrencyReceivingList(String groupId,String countryCode,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
	
		return groupCountryCurrency.getGroupCountryCurrencyReceivingList(groupId,countryCode);
	}
	
	public ArrayList getGroupRecvCountryCurrency(String groupId,String countryCode,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCountryCurrency.getGroupRecvCountryCurrency(groupId,countryCode);
	}
	
	public ArrayList getActiveGroupCountryCurrencyForProgramCode(String groupId,String programCode,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCountryCurrency.getActiveGroupCountryCurrencyForProgramCode(groupId,programCode);
	}
	
	public ArrayList getActiveGroupRecvCountryCurrency(String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCountryCurrency.getActiveGroupRecvCountryCurrency(groupId);
	}

	public ArrayList getActiveGroupRecvCountryCurrency(String groupId, String sendCountryCode,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCountryCurrency.getActiveGroupRecvCountryCurrency(groupId, sendCountryCode);
	}
	
	public ArrayList getActiveGroupRecvCountryCurrency(String groupId, String sendCountryCode, String agencyId,  String roleId, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		
		return groupCountryCurrency.getActiveGroupRecvCountryCurrency(groupId, sendCountryCode, agencyId, roleId);
	}
	
	public ArrayList getActiveGroupRecvCountryCurrency(String groupId, String sendCountryCode, String gCifId,  String cifId,String channelId,String recvCCountry, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		
		return groupCountryCurrency.getActiveGroupRecvCountryCurrency(groupId, sendCountryCode, gCifId, cifId,channelId,recvCCountry);
	}
	public ArrayList getProgramCodeDetails(String groupId, String countryCode, String currencyCode, String sendModeCode, String programCode, Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return groupCountryCurrency.getProgramCodeDetails(groupId, countryCode, currencyCode, sendModeCode, programCode);
	}

	public String getActiveMandates(String groupId, Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return groupCountryCurrency.getActiveMandates(groupId);
	}

	public HashSet<String> getGroupCountryWiseMandte(String groupId, String mandateType, Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return groupCountryCurrency.getGroupCountryWiseMandte(groupId, mandateType);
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

        return "GroupCountryCurrencyHandlerBean -- Stateless Session Bean.";
    }
	
}
