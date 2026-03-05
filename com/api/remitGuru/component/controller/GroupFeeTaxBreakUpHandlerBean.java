/*
 * @(#)GroupFeeTaxBreakUpHandlerBean.java	04-May-2012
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

import com.api.remitGuru.component.domain.GroupFeeTaxBreakUp;
import com.api.remitGuru.component.util.EJBThreadUtil;


/**
 * This class is a Stateless Session Bean for GroupFeeTaxBreakUp.java
 *
 *
 *
 * @author		Avenues
 * @version 	1.00, 04-May-2012
 */
 
@Stateless
@Remote(GroupFeeTaxBreakUpHandler.class)
public class GroupFeeTaxBreakUpHandlerBean implements GroupFeeTaxBreakUpHandler {
	
	private  SessionContext sessionContext = null;

	GroupFeeTaxBreakUp groupFeeTaxBreakUp = new GroupFeeTaxBreakUp();
	
	public int addGroupFeeTaxBreakUp(ArrayList groupFeeTaxBreakUpData,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		
		return groupFeeTaxBreakUp.addGroupFeeTaxBreakUp(groupFeeTaxBreakUpData);
	}	
	
	public ArrayList getGroupFeeBreakUpMaker(String groupId, String sendCountry, String sendCurrency, String recvCountry, String recvCurrency,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupFeeTaxBreakUp.getGroupFeeBreakUpMaker(groupId,sendCountry,sendCurrency,recvCountry,recvCurrency);
	}
	
	public int modifyGroupFeeTaxBreakUpMaker(ArrayList grpCtryCurrencyInfo,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupFeeTaxBreakUp.modifyGroupFeeTaxBreakUpMaker(grpCtryCurrencyInfo);
	}
	
	public ArrayList getGroupFeeTaxBreakUpChk(String groupId, String sendCountry, String sendCurrency, String recvCountry, String recvCurrency,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupFeeTaxBreakUp.getGroupFeeTaxBreakUpChk(groupId,sendCountry,sendCurrency,recvCountry,recvCurrency);
	}
	
	public int modifyGroupFeeTaxChecker(ArrayList grpFeeTaxBreakUpData,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupFeeTaxBreakUp.modifyGroupFeeTaxChecker(grpFeeTaxBreakUpData);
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

        return "GroupFeeTaxBreakUpHandlerBean -- Stateless Session Bean.";
    }
	
}	