/*
 * @(#)GroupRiskLimitController.java	24-April-2012
 *
 * Copyright 2012 Avenues. All Rights Reserved.
 * 
 * This software is the proprietary information of Avenues.
 * Use is subject to license terms.
 * 
 */

package com.api.remitGuru.web.controller;

import java.util.ArrayList;

import javax.naming.Context;

import com.api.remitGuru.component.controller.GroupRiskLimitHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;

/**
*  Class Name:			GroupRiskLimitController

*  Class Description:	This class acts as a <b>Web Controller</b> for GroupRiskLimit, forwards any request to SessionBean.

*  Methods List:         
  
  
    public int addGroupRiskLimitRules(ArrayList groupcontactInfo);
	
	public int modifyGroupRiskChecker(ArrayList grpCtryCurrencyInfo);
	
	public ArrayList getGroupRiskLimitRules(ArrayList riskData);
	
	public int modifyGroupRiskLimitRules(ArrayList grpCtryCurrencyInfo);
	
	public String checkLimitApplicableFlag(String groupId);
	

*  Method Description:	

*  List of JSPs associated with this class:	secure/admin/addGroupRiskLimitAction.jsp

*  Version:				1.00, 24-April-2012

*  Author:				Avenues  
*  
*/
public class GroupRiskLimitController implements WebController {
	
	Context 		       ctx  	= null;
	GroupRiskLimitHandler	gh 		= null;	

	public void doLookUp() {

		if (gh == null) {
			
			try {
				//ctx = getContextObject(this);
				//gh = (GroupRiskLimitHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				gh = HandlerBeanConfig.get(GroupRiskLimitHandler.class); // here class name should be handlername.class
			}
			catch(Throwable t) {
				
				Logger.log("Exception in doLookUp", "GroupRiskLimitController.java", "Controller", t, Logger.ERROR);
			}
		}
	}	

	// Business Methods for Controller

    /**
	 * This method provides functionality to select all rows from the table GroupRiskLimitRules
	 * 
 	 */
	
	public int addGroupRiskLimitRules(ArrayList groupcontactInfo){
		
		if (gh == null) {
			doLookUp();
		}

		return gh.addGroupRiskLimitRules(groupcontactInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int modifyGroupRiskChecker(ArrayList grpCtryCurrencyInfo){
		
		if (gh == null) {
			doLookUp();
		}

		return gh.modifyGroupRiskChecker(grpCtryCurrencyInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getGroupRiskLimitRules(ArrayList riskData){
		
		if (gh == null) {
			doLookUp();
		}

		return gh.getGroupRiskLimitRules(riskData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int modifyGroupRiskLimitRules(ArrayList grpCtryCurrencyInfo){
		
		if (gh == null) {
			doLookUp();
		}

		return gh.modifyGroupRiskLimitRules(grpCtryCurrencyInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public String checkLimitApplicableFlag(String groupId){
		
		if (gh == null) {
			doLookUp();
		}

		return gh.checkLimitApplicableFlag(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public String getLimitWithFeeFlag(String groupId){
		
		if (gh == null) {
			doLookUp();
		}

		return gh.getLimitWithFeeFlag(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getRiskLimitRulesForCustomer(ArrayList reqData){
		
		if (gh == null) {
			doLookUp();
		}

		return gh.getRiskLimitRulesForCustomer(reqData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getActiveBusinessRule(String groupId,String txnType){
		
		if (gh == null) {
			doLookUp();
		}

		return gh.getActiveBusinessRule(groupId,txnType, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getActiveBusinessRuleConditions(String groupId,String txnType){
		
		if (gh == null) {
			doLookUp();
		}

		return gh.getActiveBusinessRuleConditions(groupId,txnType, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getActiveBusinessRuleAction(String groupId,String txnType){
		
		if (gh == null) {
			doLookUp();
		}

		return gh.getActiveBusinessRuleAction(groupId,txnType, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getActiveComplWhitelistRecords(ArrayList reqData){
		
		if (gh == null) {
			doLookUp();
		}

		return gh.getActiveComplWhitelistRecords(reqData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getGroupRiskLimitRulesForAmount(ArrayList riskData){
		
		if (gh == null) {
			doLookUp();
		}

		return gh.getGroupRiskLimitRulesForAmount(riskData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	// Business Methods for Controller

	/**
     * Used to print the String representation of this object.
     *
     */
	
	public String toString() { 

		return "GroupRiskLimitController -- WEB Contoller.";
	}
	
}
