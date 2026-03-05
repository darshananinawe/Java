/*
 * @(#)StatusHandlerBean.java	23-April-2012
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

import com.api.remitGuru.component.domain.Status;
import com.api.remitGuru.component.util.EJBThreadUtil;

/**
 * This class is a Stateless Session Bean for Status.java
 *
 *
 *
 * @author		Avenues
 * @version 	1.00, 23-April-2012
 */

@Stateless
@Remote(StatusHandler.class)
public class StatusHandlerBean implements StatusHandler{
	
	private  SessionContext sessionContext = null;

	 Status  status = new  Status();
	 
	 public int addStatus(ArrayList statusInfo, Map<String,String> threadAttributes){
		 
		 new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		 return status.addStatus(statusInfo); 
	 }
	 
	 public int checkStatusExists(String statusCode, String groupId, Map<String,String> threadAttributes){
		 
		 new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		 return status.checkStatusExists(statusCode,groupId);
	 }
	 
	 public ArrayList getActiveStatusList(String groupId, Map<String,String> threadAttributes){
		 
		 new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		 return status.getActiveStatusList(groupId);
	 }
	 
	 public ArrayList getStatusDetails(String statusCode, String groupId, Map<String,String> threadAttributes){
		 
		 new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		 return status.getStatusDetails(statusCode,groupId);
	 }
	 
	 public int modifyStatus(ArrayList formData, Map<String,String> threadAttributes){
		 
		 new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		 return status.modifyStatus(formData); 
	 }
	 
	 public int addSubStatus(ArrayList statusInfo, Map<String,String> threadAttributes){
		 
		 new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		 return status.addSubStatus(statusInfo); 
	 }
	 
	 public int checkSubStatusExists(String subStatusCode, String groupId, Map<String,String> threadAttributes){
		 
		 new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		 return status.checkSubStatusExists(subStatusCode,groupId);
	 }
	 
	 public ArrayList getActiveSubStatusList(String groupId, Map<String,String> threadAttributes){
		 
		 new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		 return status.getActiveSubStatusList(groupId);
	 }
	 
	 public ArrayList getSubStatusDetails(String subStatusCode, String groupId, Map<String,String> threadAttributes){
		 
		 new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		 return status.getSubStatusDetails(subStatusCode,groupId); 
	 }
	 
	 public int modifySubStatus(ArrayList formData, Map<String,String> threadAttributes){
		 
		 new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		 return status.modifySubStatus(formData);
	 }
	 
	 public int addStatusMap(ArrayList mapInfo, Map<String,String> threadAttributes){
		 
		 new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		 return status.addStatusMap(mapInfo); 
	 }
	 
	 public int checkStatusMapExists(String statusCode,String subStatusCode, String groupId, Map<String,String> threadAttributes){
		 
		 new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		 return status.checkStatusMapExists(statusCode,subStatusCode,groupId);  
	 }
	 
	 public ArrayList getActiveSubStatus(String groupId, Map<String,String> threadAttributes){
		 
		 new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		 return status.getActiveSubStatus(groupId);  
	 }
	 
	 public ArrayList getActiveSubStatus(String statusCode,String groupId, Map<String,String> threadAttributes){
		 
		 new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		 return status.getActiveSubStatus(statusCode,groupId);  
	 }
	 
	 public ArrayList getSubStatusList(String groupId, Map<String,String> threadAttributes){
		 
		 new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		 return status.getSubStatusList(groupId);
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

	        return "ActivityHandlerBean -- Stateless Session Bean.";
	    }
		
}
