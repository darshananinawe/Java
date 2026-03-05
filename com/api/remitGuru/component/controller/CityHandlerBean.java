/*
 * @(#)AccountHandlerBean.java	04-May-2012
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

import com.api.remitGuru.component.domain.City;
import com.api.remitGuru.component.util.EJBThreadUtil;


/**
 * This class is a Stateless Session Bean for Account.java
 *
 *
 *
 * @author		Avenues
 * @version 	1.00, 04-May-2012
 */

@Stateless
@Remote(CityHandler.class)
public class CityHandlerBean implements CityHandler{
	
	private  SessionContext sessionContext = null;

	City city = new City();
	
	
	
	public int addCity(ArrayList cityInfo,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return city.addCity(cityInfo);		
		
	}
	
	public int checkCityExists(String countryCode, String state, String strCity, String groupId,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
	
		return city.checkCityExists(countryCode, state, strCity,groupId);
		
	}
	
	public ArrayList getCityDetails(String countryCode,String state, String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return city.getCityDetails(countryCode,state,groupId);
	}
	
	public int modifyCity(ArrayList formData,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return city.modifyCity(formData);
	}
	
	public ArrayList getActiveCityDetails(String countryCode, String state, String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return city.getActiveCityDetails(countryCode,state,groupId);
	}
	
	public ArrayList getCityCodeDetails(String countryCode,String city1, String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return city.getCityCodeDetails(countryCode,city1,groupId);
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

        return "CityHandlerBean -- Stateless Session Bean.";
    }

}
