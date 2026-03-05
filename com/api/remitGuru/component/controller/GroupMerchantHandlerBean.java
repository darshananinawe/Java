/*
 * @(#)GroupMerchantHandlerBean.java	16-May-2012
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

import com.api.remitGuru.component.domain.GroupMerchant;
import com.api.remitGuru.component.util.EJBThreadUtil;



/**
 * This class is a Stateless Session Bean for GroupMerchant.java
 *
 *
 *
 * @author		Avenues
 * @version 	1.00, 16-May-2012
 */

@Stateless
@Remote(GroupMerchantHandler.class)
public class GroupMerchantHandlerBean implements GroupMerchantHandler{
	
	private  SessionContext sessionContext = null;

	GroupMerchant groupMerchant = new GroupMerchant();
	
	
	public ArrayList getActiveMerchantLoginList(String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
	
		return groupMerchant.getActiveMerchantLoginList(groupId);
	}
	
	public int addGroupMerchantChargesBreakUp(ArrayList groupMerchantChargesBreakUpInfo,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupMerchant.addGroupMerchantChargesBreakUp(groupMerchantChargesBreakUpInfo);
	}
	
	public int modifyGroupChargesBreakUpMaker(ArrayList grpChargesBreakUpInfo,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupMerchant.modifyGroupChargesBreakUpMaker(grpChargesBreakUpInfo);
	}
	
	public ArrayList getGroupMerchantChargesBreakUp(ArrayList currencyData,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupMerchant.getGroupMerchantChargesBreakUp(currencyData);
	}
	
	public int modifyMerchantChargesBreakUpChecker(ArrayList grpChargesBreakUpInfo,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupMerchant.modifyMerchantChargesBreakUpChecker(grpChargesBreakUpInfo);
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

        return "GroupMerchantHandlerBean -- Stateless Session Bean.";
    }
	
}
