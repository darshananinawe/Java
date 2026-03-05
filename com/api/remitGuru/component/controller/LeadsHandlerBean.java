/*
 * @(#)LeadsHandlerBean.java	03-Oct-2013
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

import com.api.remitGuru.component.domain.Leads;
import com.api.remitGuru.component.util.EJBThreadUtil;

/**
 * This class is a Stateless Session Bean for Leads.java
 *
 *
 *
 * @author		Avenues
 * @version 	1.00, 03-Oct-2012
 */

@Stateless
@Remote(LeadsHandler.class)
public class LeadsHandlerBean implements LeadsHandler {
	
	private  SessionContext sessionContext = null;
	
	Leads leads=new Leads();
	
	

	public ArrayList getLeadsAssignedToList(String groupId, String productId, Map<String,String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return leads.getLeadsAssignedToList(groupId, productId);
	}

	public int addLeadsUserMaster(ArrayList userMasterData, Map<String,String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return leads.addLeadsUserMaster(userMasterData);
	}

	public int addLeadsTrackerDtls(ArrayList leadsData, Map<String,String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return leads.addLeadsTrackerDtls(leadsData);
	}

	public int modifyLeadsDetailsAssignTo(ArrayList leadsData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return leads.modifyLeadsDetailsAssignTo(leadsData);
	}

	public ArrayList getLeadsBatchList(ArrayList leadsData, Map<String,String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return leads.getLeadsBatchList(leadsData);
	}

	public int insertLeads(ArrayList statusInfo, Map<String,String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return leads.insertLeads(statusInfo);
	}

	public ArrayList getLeadsTrackerStatus(String groupId, Map<String,String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return leads.getLeadsTrackerStatus(groupId);
	}

	public ArrayList getLeadsTrackerData(String groupId, String status, Map<String,String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return leads.getLeadsTrackerData(groupId, status);
	}

	public ArrayList getLeadsBatchDetails(ArrayList leadsData, Map<String,String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return leads.getLeadsBatchDetails(leadsData);
	}

	public int modifyLeadsDetails(ArrayList leadsData, Map<String,String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return leads.modifyLeadsDetails(leadsData);
	}

	public int updateLeadsTrackerDtlstComments(ArrayList addComments, Map<String,String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return leads.updateLeadsTrackerDtlstComments(addComments);
	}
	
	public ArrayList getCallingLeadsDetails(ArrayList leadsData, String strSummaryReport, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return leads.getCallingLeadsDetails(leadsData, strSummaryReport);
	}
	
	public int removeLeadsDetails(ArrayList leadsData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return leads.removeLeadsDetails(leadsData);
	}
	
	public ArrayList getLeadsSummaryReportDtls(ArrayList dtls, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return leads.getLeadsSummaryReportDtls(dtls);
	}
	
	public ArrayList getIntgUserDtls(String groupId, String productId, String groupLoginId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return leads.getIntgUserDtls(groupId,productId,groupLoginId);
	}
	
	public ArrayList getChatDetails(ArrayList chatListData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return leads.getChatDetails(chatListData);
	}
	
	public ArrayList getChatOperatorDetails(String groupId, Map<String,String> threadAttributes) { 
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return leads.getChatOperatorDetails(groupId);
	}
	
	public ArrayList getChatCountryDetails(String groupId, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return leads.getChatCountryDetails(groupId);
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

	        return "LeadsHandlerBean -- Stateless Session Bean.";
	    }

}
