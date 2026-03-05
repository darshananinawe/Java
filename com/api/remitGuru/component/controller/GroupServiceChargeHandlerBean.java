/*
 * @(#)ActiveHandlerBean.java	24-April-2012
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

import com.api.remitGuru.component.domain.GroupServiceCharge;
import com.api.remitGuru.component.util.EJBThreadUtil;

/**
 * This class is a Stateless Session Bean for GroupServiceCharge.java
 *
 *
 *
 * @author		Avenues
 * @version 	1.00, 24-April-2012
 */

@Stateless
@Remote(GroupServiceChargeHandler.class)
public class GroupServiceChargeHandlerBean implements GroupServiceChargeHandler{
	
	private  SessionContext sessionContext = null;

	GroupServiceCharge groupServiceCharge = new GroupServiceCharge();
	
	public int addgroupServiceChargeBreakUp(ArrayList serviceChargeInfo, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return groupServiceCharge.addgroupServiceChargeBreakUp(serviceChargeInfo);
	}
	
	public ArrayList getGroupServiceChargeBreakUp(String groupId, String sendCountry, String sendCurrency, String recvCountry, String recvCurrency, String receiveModeCode, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return groupServiceCharge.getGroupServiceChargeBreakUp(groupId,sendCountry,sendCurrency,recvCountry,recvCurrency,receiveModeCode);	
	}
	
	public int modifyGroupServiceChargeMaker(ArrayList grpCtryCurrencyInfo, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return groupServiceCharge.modifyGroupServiceChargeMaker(grpCtryCurrencyInfo);
	}
	
	public int modifyGroupServiceChargeChecker(ArrayList grpCtryCurrencyInfo, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return groupServiceCharge.modifyGroupServiceChargeChecker(grpCtryCurrencyInfo);
	}
	
	public ArrayList getGroupUserBackendCharges(String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return groupServiceCharge.getGroupUserBackendCharges(groupId);	
	}
	
	public ArrayList getBackendChargesDtls(ArrayList selBKCDtlsData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return groupServiceCharge.getBackendChargesDtls(selBKCDtlsData);	
	}
	
	public ArrayList getGroupUserBackendChargesData(ArrayList txnData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return groupServiceCharge.getGroupUserBackendChargesData(txnData);	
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

        return "GroupServiceChargeHandlerBean -- Stateless Session Bean.";
    }
	
}
