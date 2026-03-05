/*
 * @(#)GroupServiceTaxHandlerBean.java	15-May-2012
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

import com.api.remitGuru.component.domain.GroupServiceTax;
import com.api.remitGuru.component.util.EJBThreadUtil;


/**
 * This class is a Stateless Session Bean for GroupServiceTax.java
 *
 *
 *
 * @author		shankar
 * @version 	1.00, 15-May-2012
 */

@Stateless
@Remote(GroupServiceTaxHandler.class)
public class GroupServiceTaxHandlerBean implements GroupServiceTaxHandler{
	
	private  SessionContext sessionContext = null;
	
	GroupServiceTax groupServiceTax = new GroupServiceTax();
	
	public int addgroupServiceTaxBreakUp(ArrayList serviceTaxInfo, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return groupServiceTax.addgroupServiceTaxBreakUp(serviceTaxInfo);
	}
	
	public ArrayList getGroupServiceTaxBreakUp(String groupId, String sendCountry, String sendCurrency, String recvCountry, String recvCurrency, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return groupServiceTax.getGroupServiceTaxBreakUp(groupId,sendCountry,sendCurrency,recvCountry,recvCurrency);
	}
	
	public int modifyGroupServiceTaxMaker(ArrayList grpCtryCurrencyInfo, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return groupServiceTax.modifyGroupServiceTaxMaker(grpCtryCurrencyInfo);
	}
	
	public int modifyGroupServiceTaxChecker(ArrayList grpCtryCurrencyInfo, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return groupServiceTax.modifyGroupServiceTaxChecker(grpCtryCurrencyInfo);
	}
	
	public String calServiceTax(String amtReceived, String groupId, Map<String,String> threadAttributes)
	{
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return groupServiceTax.calServiceTax(amtReceived, groupId);
	}
	
	public String computeServiceTax(ArrayList serviceTaxList, Map<String,String> threadAttributes)
	{
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return groupServiceTax.computeServiceTax(serviceTaxList);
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

       return "GroupServiceTaxHandlerBean -- Stateless Session Bean.";
   }
	
}
