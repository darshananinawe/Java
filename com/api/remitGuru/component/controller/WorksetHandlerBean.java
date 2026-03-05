/*
 * @(#)WorksetHandlerBean.java	16-Mar-2012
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

import javax.ejb.SessionContext;
import javax.ejb.Stateless;
import javax.ejb.Remote;

import com.api.remitGuru.component.domain.Workset;
import com.api.remitGuru.component.util.EJBThreadUtil;

/**
 * This class is a Stateless Session Bean for Workset.java
 *
 *
 *
 * @author		Avenues
 * @version 	1.00, 16-Mar-2012
 */

@Stateless
@Remote(WorksetHandler.class)
public class WorksetHandlerBean implements WorksetHandler {

	private  SessionContext sessionContext = null;
	Workset workset = new Workset();
	
	//---------- Business Methods -----------

    /**
	 * This method provides functionality to insert in the table role_mst
	 * 
 	 */

	public int addWorkset(ArrayList WorksetInfo, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return workset.addWorkset(WorksetInfo);
	}
	
	public int checkWorksetExists(String worksetName, String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return workset.checkWorksetExists(worksetName,groupId);
	}
	
	public ArrayList getWorksetsList(String groupId, Map<String,String> threadAttributes){

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return workset.getWorksetsList(groupId);
	}

	public ArrayList getActiveWorksetsList(String groupId, Map<String,String> threadAttributes){

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return workset.getActiveWorksetsList(groupId);
	}

	public ArrayList getWorksetDetails(String worksetId, String groupId, Map<String,String> threadAttributes){

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return workset.getWorksetDetails(worksetId,groupId);
	}	

	public int modifyWorkset(ArrayList formData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return workset.modifyWorkset(formData);
	}

	public int checkWorksetExists(String worksetName, String worksetId, String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return workset.checkWorksetExists(worksetName, worksetId,groupId);
	}	

	public int deleteWorkset(String worksetId, String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return workset.deleteWorkset(worksetId,groupId);
	}
	
	public int mapWorksetToRole(ArrayList worksetData, String roleId, Map<String,String> threadAttributes)  {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return workset.mapWorksetToRole(worksetData, roleId);
	}
	
	public ArrayList getWorksetsForRole(String roleId, String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return workset.getWorksetsForRole(roleId, groupId);
	}
	
	//--------------- END OF BUSINESS METHODS ------------------------
	
	//Implementing SessionBeanInterface methods.....//
	public void setSessionContext(SessionContext sessionCtx) throws javax.ejb.EJBException, RemoteException	
	{
		this.sessionContext = sessionCtx;
	}	
	
	//Serialization of BeanObject is to be done here.....//
	private void writeObject(java.io.ObjectOutputStream out) throws java.io.IOException 
	{
		//write non-serializable attributes here
		out.defaultWriteObject();
	}

	private void readObject(java.io.ObjectInputStream in) throws java.io.IOException, ClassNotFoundException
	{
		//read non-serializable attributes here
		in.defaultReadObject();
	}
	// serialization done //

	/**
     * Used to print the String representation of this object.
     *
     */
    public String toString () 
    {
        return "WorksetHandlerBean -- Stateless Session Bean.";
    }	
	
} 