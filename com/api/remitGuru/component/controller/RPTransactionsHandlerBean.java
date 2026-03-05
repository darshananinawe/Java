/*
 * @(#)RPTransactionsHandlerBean.java	30-Jun-2014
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

import com.api.remitGuru.component.domain.RPTransactions;
import com.api.remitGuru.component.util.EJBThreadUtil;

/**
 * This class is a Stateless Session Bean for RPTransactions.java
 *
 *
 *
 * @author		Avenues
 * @version 	1.00, 30-Jun-2014
 */

@Stateless
@Remote(RPTransactionsHandler.class)
public class RPTransactionsHandlerBean implements RPTransactionsHandler{

	private  SessionContext sessionContext = null;
	
	RPTransactions rpTransactions = new RPTransactions();
	
	public ArrayList repeatRemittance(String groupId , String rgtn, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return rpTransactions.repeatRemittance(groupId, rgtn);
	}
	
	public int checkRPTransactions(String groupId, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return rpTransactions.checkRPTransactions(groupId);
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

		        return "RPTransactionsHandlerBean -- Stateless Session Bean.";
		    }
}
