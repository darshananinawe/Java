/*
 * @(#)GroupRiskLimitHandlerBean.java	24-April-2012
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

import com.api.remitGuru.component.domain.GroupRiskLimit;
import com.api.remitGuru.component.util.EJBThreadUtil;

/**
 * This class is a Stateless Session Bean for GroupRiskLimit.java
 *
 *
 *
 * @author		Avenues
 * @version 	1.00, 24-April-2012
 */

@Stateless
@Remote(GroupRiskLimitHandler.class)
public class GroupRiskLimitHandlerBean implements GroupRiskLimitHandler{
	
	private  SessionContext sessionContext = null;

	GroupRiskLimit groupRiskLimit = new GroupRiskLimit();
	
	
	
	public int addGroupRiskLimitRules(ArrayList groupcontactInfo, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return groupRiskLimit.addGroupRiskLimitRules(groupcontactInfo);
	}
		
	public int modifyGroupRiskChecker(ArrayList grpCtryCurrencyInfo, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return groupRiskLimit.modifyGroupRiskChecker(grpCtryCurrencyInfo);
	}
	
	public ArrayList getGroupRiskLimitRules(ArrayList riskData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return groupRiskLimit.getGroupRiskLimitRules(riskData);
	}
	
	public int modifyGroupRiskLimitRules(ArrayList grpCtryCurrencyInfo, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return groupRiskLimit.modifyGroupRiskLimitRules(grpCtryCurrencyInfo);
	}
	
	public String checkLimitApplicableFlag(String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return groupRiskLimit.checkLimitApplicableFlag(groupId);
	}
	
	public String getLimitWithFeeFlag(String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return groupRiskLimit.getLimitWithFeeFlag(groupId);
	}
	
	public ArrayList getRiskLimitRulesForCustomer(ArrayList reqData,  Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return groupRiskLimit.getRiskLimitRulesForCustomer(reqData);
	}
	
	public ArrayList getActiveBusinessRule(String groupId,String txnType , Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return groupRiskLimit.getActiveBusinessRule(groupId,txnType);
	}
	
	public ArrayList getActiveBusinessRuleConditions(String groupId,String txnType ,  Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return groupRiskLimit.getActiveBusinessRuleConditions(groupId,txnType);
	}
	
	public ArrayList getActiveBusinessRuleAction(String groupId, String txnType , Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return groupRiskLimit.getActiveBusinessRuleAction(groupId,txnType);
	}
	
	public ArrayList getActiveComplWhitelistRecords(ArrayList reqData,  Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return groupRiskLimit.getActiveComplWhitelistRecords(reqData);
	}
	
	public ArrayList getGroupRiskLimitRulesForAmount(ArrayList riskData,  Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return groupRiskLimit.getGroupRiskLimitRulesForAmount(riskData);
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

        return "GroupRiskLimitHandlerBean -- Stateless Session Bean.";
    }
	
}
