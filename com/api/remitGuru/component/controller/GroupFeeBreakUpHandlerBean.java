/*
 * @(#)GroupFeeBreakUpHandlerBean.java	24-April-2012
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

import com.api.remitGuru.component.domain.GroupFeeBreakUp;
import com.api.remitGuru.component.util.EJBThreadUtil;

/**
 * This class is a Stateless Session Bean for GroupFeeBreakUp.java
 *
 *
 *
 * @author		Avenues
 * @version 	1.00, 24-April-2012
 */

@Stateless
@Remote(GroupFeeBreakUpHandler.class)
public class GroupFeeBreakUpHandlerBean implements GroupFeeBreakUpHandler {
	
	private  SessionContext sessionContext = null;

	GroupFeeBreakUp groupFeeBreakUp = new GroupFeeBreakUp();
	
	public int addGroupFeeBreakUp(ArrayList groupcontactInfo, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return groupFeeBreakUp.addGroupFeeBreakUp(groupcontactInfo);
	}
	
	public int modifyGroupFeeChecker(ArrayList grpCtryCurrencyInfo, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return groupFeeBreakUp.modifyGroupFeeChecker(grpCtryCurrencyInfo);
	}
	
	public ArrayList getGroupFeeBreakUpData(ArrayList feeData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return groupFeeBreakUp.getGroupFeeBreakUpData(feeData);
	}
	
	public int modifyGroupFee(ArrayList grpCtryCurrencyInfo, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return groupFeeBreakUp.modifyGroupFee(grpCtryCurrencyInfo);
	}
	
	public ArrayList getGroupFeeBreakUp(ArrayList txnData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return groupFeeBreakUp.getGroupFeeBreakUp(txnData);
	}
	
	public String getRangeStatus(ArrayList rangeDetails, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return groupFeeBreakUp.getRangeStatus(rangeDetails);
	}
	
	public String getNextSlabId(String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return groupFeeBreakUp.getNextSlabId(groupId);
	}
	
	public int addGroupFeeBreakUpWithRangeCheck(ArrayList groupcontactInfo, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return groupFeeBreakUp.addGroupFeeBreakUpWithRangeCheck(groupcontactInfo);
	}

	public ArrayList getSendProgramFeeList(ArrayList feeData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return groupFeeBreakUp.getSendProgramFeeList(feeData);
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

        return "GroupFeeBreakUpHandlerBean -- Stateless Session Bean.";
    }
	
}

