/*
 * @(#)AccountHandlerBean.java	03-July-2025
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
import com.api.remitGuru.component.domain.PropertyMaster;
import com.api.remitGuru.component.util.EJBThreadUtil;


/**
 * This class is a Stateless Session Bean for PropertyMaster.java
 *
 *
 *
 * @author		Avenues
 * @version 	1.00, 03-July-2025
 */

@Stateless
@Remote(PropertyMasterHandler.class)
public class PropertyMasterHandlerBean implements PropertyMasterHandler{
	
	private  SessionContext sessionContext = null;

	PropertyMaster pm = new PropertyMaster();
	
	public int addPropertyDtls(ArrayList propData,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return pm.addPropertyDtls(propData);		
		
	}
	
	public int modifyPropertyDtls(ArrayList propData,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return pm.modifyPropertyDtls(propData);		
		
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

        return "PropertyMasterHandlerBean -- Stateless Session Bean.";
    }

}
