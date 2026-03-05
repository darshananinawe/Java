/*
 * @(#)CurrencyHandlerBean.java	29-Mar-2012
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

import com.api.remitGuru.component.domain.Currency;
import com.api.remitGuru.component.util.EJBThreadUtil;

/**
 * This class is a Stateless Session Bean for Currency.java
 *
 *
 *
 * @author		shankar
 * @version 	1.00, 29-Mar-2012
 */

@Stateless
@Remote(CurrencyHandler.class)
public class CurrencyHandlerBean implements CurrencyHandler {
	private  SessionContext sessionContext = null;
	
	Currency currency = new Currency();
	
	public int addCurrency(ArrayList currencyInfo,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
	
		return currency.addCurrency(currencyInfo);
	}

	public int checkCurrencyExists(String currencyCode, String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return currency.checkCurrencyExists(currencyCode,groupId);
	}
	
	public ArrayList getActiveCurrencyList(String groupId ,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return currency.getActiveCurrencyList(groupId);
	}
	
	public ArrayList getCurrencyDetails(String currencyCode, String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return currency.getCurrencyDetails(currencyCode,groupId);
	}
	
	public int modifyCurrency(ArrayList formData,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return currency.modifyCurrency(formData);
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

        return "CurrencyHandlerBean -- Stateless Session Bean.";
    }		
}
