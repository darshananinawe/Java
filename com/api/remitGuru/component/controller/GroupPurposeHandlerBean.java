/*
 * @(#)GroupPurposeHandlerBean.java	04-May-2012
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

import com.api.remitGuru.component.domain.GroupPurpose;
import com.api.remitGuru.component.util.EJBThreadUtil;


/**
 * This class is a Stateless Session Bean for GroupPurpose.java
 *
 *
 *
 * @author		Avenues
 * @version 	1.00, 04-May-2012
 */
 
@Stateless
@Remote(GroupPurposeHandler.class)
public class GroupPurposeHandlerBean implements GroupPurposeHandler {
	
	private  SessionContext sessionContext = null;

	GroupPurpose groupPurpose = new GroupPurpose();
	
	public int addGroupPurpose(ArrayList purposeData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return groupPurpose.addGroupPurpose(purposeData);
	}
	
	public ArrayList getPurpose(String groupId,String countrycode, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return groupPurpose.getPurpose(groupId,countrycode);
	}
	
	public ArrayList getPurposeDetails(ArrayList purposeDtls, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return groupPurpose.getPurposeDetails(purposeDtls);
	}
	
	public int modifyGroupPurpose(ArrayList purposeData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return groupPurpose.modifyGroupPurpose(purposeData);
	}
	
	public int addGroupSubPurpose(ArrayList subPurposeData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return groupPurpose.addGroupSubPurpose(subPurposeData);
	}
	
	public ArrayList getSubPurpose(ArrayList recvData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return groupPurpose.getSubPurpose(recvData);
	}
	
	public ArrayList getSubPurposeDetails(ArrayList subPurposeDtls, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return groupPurpose.getSubPurposeDetails(subPurposeDtls);
	}
	
	public int modifyGroupSubPurpose(ArrayList subPurposeData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return groupPurpose.modifyGroupSubPurpose(subPurposeData);
	}
	
	public ArrayList getPurpose(String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return groupPurpose.getPurpose(groupId);
	}
	
	public ArrayList getDocCountryMapList(String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return groupPurpose.getDocCountryMapList(groupId);
	}
	
	public ArrayList getDocList(String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return groupPurpose.getDocList(groupId);
	}
	
	public int checkIfDataExists(ArrayList purposeInfo, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return groupPurpose.checkIfDataExists(purposeInfo);
	}
	
	public int addGroupPurposeLimitDocDtls(ArrayList purposeInfo, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return groupPurpose.addGroupPurposeLimitDocDtls(purposeInfo);
	}
	
	public int addGroupPurposeLimitDtls(ArrayList purposeInfo, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return groupPurpose.addGroupPurposeLimitDtls(purposeInfo);
	}
	
	public ArrayList getPurposeRange(String groupId,String currencyCode,String purposeId,String subPurposeId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return groupPurpose.getPurposeRange(groupId,currencyCode,purposeId,subPurposeId);
	}
	
	public String getMyDocList(String gplId,String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return groupPurpose.getMyDocList(gplId,groupId);
	}	
	
	public int modifyGroupPurposeLimit(ArrayList purposeData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return groupPurpose.modifyGroupPurposeLimit(purposeData);
	}
		
	public int deleteExisingDocList(String gplId,String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return groupPurpose.deleteExisingDocList(gplId,groupId);
	}
	
	public ArrayList getGroupPurposeLimitDetails(ArrayList purposeDtls, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return groupPurpose.getGroupPurposeLimitDetails(purposeDtls);
	}
	
	public ArrayList getGroupPurpose(ArrayList recvData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return groupPurpose.getGroupPurpose(recvData);
	}
	
	public ArrayList getGroupPurposeList(ArrayList recvData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return groupPurpose.getGroupPurposeList(recvData);
	}
	
	public ArrayList getGroupRegulatoryPurpose(ArrayList recvData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return groupPurpose.getGroupRegulatoryPurpose(recvData);
	}
	
	public ArrayList getGroupPurposeDataFromPurposeId(ArrayList recvData,Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return groupPurpose.getGroupPurposeDataFromPurposeId(recvData);
	}
	
	public ArrayList getPurposeFromPurposeId(String groupId, String purposeId,Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return groupPurpose.getPurposeFromPurposeId(groupId, purposeId);
	}
	
	public ArrayList getRBIPurposeFromPurposeId(ArrayList recvData,Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return groupPurpose.getRBIPurposeFromPurposeId(recvData);
	}
	
	public ArrayList getPurposeListForGroup(ArrayList recvData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return groupPurpose.getPurposeListForGroup(recvData);
	}
	
	public ArrayList getExtPurpose(String groupId,String countryCode,String purpose, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return groupPurpose.getExtPurpose(groupId,countryCode,purpose);
	}
	
   public ArrayList getGroupPurposeSenderReceiverSpecific(ArrayList recvData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return groupPurpose.getGroupPurposeSenderReceiverSpecific(recvData);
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

        return "GroupPurposeHandlerBean -- Stateless Session Bean.";
    }
	
}	