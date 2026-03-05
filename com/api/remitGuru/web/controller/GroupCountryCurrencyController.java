/*
 * @(#)GroupCountryCurrencyController.java	23-April-2012
 *
 * Copyright 2012 Avenues. All Rights Reserved.
 * 
 * This software is the proprietary information of Avenues.
 * Use is subject to license terms.
 * 
 */

package com.api.remitGuru.web.controller;

import java.util.ArrayList;
import java.util.HashSet;

import javax.naming.Context;

import com.api.remitGuru.component.controller.GroupCountryCurrencyHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;

/**
*  Class Name:			GroupCountryCurrencyController

*  Class Description:	This class acts as a <b>Web Controller</b> for GroupCountryCurrency, forwards any request to SessionBean.

* Methods List:         
  
   public int mapGroupCountryCurrency(ArrayList grpCntCurData);
	
	public int checkGroupCountryCurrencyExists(String groupId, String countryCode, String currencyCode);
	
	public ArrayList getGroupCountryCurrency(String groupId);
	
	public int modifyGroupCountryCurrency(ArrayList grpCtryCurrencyInfo);
	
	public int mapGroupRecvCountryCurrency(ArrayList grpCntCurData);
	
	public int checkGroupRecvCountryCurrencyExists(String groupId, String countryCode, String currencyCode);
	
	public ArrayList getGroupRecvCountryCurrency(String groupId);
	
	public int modifyGroupRecvCountryCurrency(ArrayList grpCtryCurrencyInfo);
	
	public int mapGroupReceivingCountryCurrency(ArrayList grpCntCurData);
	
	public int checkGroupReceivingCountryCurrencyExists(String groupId, String sendCountryCode, String sendCurrencyCode, String recvCountryCode,String recvCurrencyCode);
	
	public int modifyGroupCountryCurrencyReceivingCountryCurrency(ArrayList grpCtryCurrencyInfo);
	
	public ArrayList getGroupCountryCurrency(String groupId,String countryCode);
	
	public ArrayList getGroupCountryCurrencyReceivingList(String groupId,String countryCode);
	
	public ArrayList getGroupRecvCountryCurrency(String groupId,String countryCode);
	
	public ArrayList getActiveGroupCountryCurrencyForProgramCode(String groupId,String programCode);
	
*  Method Description:	

*  List of JSPs associated with this class:	secure/admin/addGroupCountryCurrencyAction.jsp

*  Version:				1.00, 23-April-2012

*  Author:				Avenues  
*  
*/

public class GroupCountryCurrencyController implements WebController {
	
	Context 		            ctx     = null;
	GroupCountryCurrencyHandler	gh 		= null;	

	public void doLookUp() {

		if (gh == null) {
			
			try {
				//ctx = getContextObject(this);
				//gh = (GroupCountryCurrencyHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				gh = HandlerBeanConfig.get(GroupCountryCurrencyHandler.class); // here class name should be handlername.class
			}
			catch(Throwable t) {
				Logger.log("Exception in doLookUp", "GroupCountryCurrencyController.java", "Controller", t, Logger.ERROR);
			}
		}
	}	

	// Business Methods for Controller

    /**
	 * This method provides functionality to select all rows from the table GroupCountryCurrency
	 * 
 	 */
	
	public int mapGroupCountryCurrency(ArrayList grpCntCurData) throws Throwable{
		if (gh == null) {
			doLookUp();
		}
		
		return gh.mapGroupCountryCurrency(grpCntCurData, new EJBThreadUtil().getThreadRequestAttributesAsMap());	
	}
	
	public int checkGroupCountryCurrencyExists(String groupId, String countryCode, String currencyCode)throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}
		
		return gh.checkGroupCountryCurrencyExists(groupId,countryCode,currencyCode, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getGroupCountryCurrency(String groupId)throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}
		
		return gh.getGroupCountryCurrency(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getActiveGroupCountryCurrency(String groupId)throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}
		
		return gh.getActiveGroupCountryCurrency(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getActiveCountryWiseGroupCountryCurrency(String groupId,String sendCountry)throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}
		
		return gh.getActiveCountryWiseGroupCountryCurrency(groupId, sendCountry, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int modifyGroupCountryCurrency(ArrayList grpCtryCurrencyInfo)throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}
		
		return gh.modifyGroupCountryCurrency(grpCtryCurrencyInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
		
	public int mapGroupRecvCountryCurrency(ArrayList grpCntCurData)throws Throwable{

		if (gh == null) {
			doLookUp();
		}
		
		return gh.mapGroupRecvCountryCurrency(grpCntCurData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int checkGroupRecvCountryCurrencyExists(String groupId, String countryCode, String currencyCode)throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}
		
		return gh.checkGroupRecvCountryCurrencyExists(groupId,countryCode,currencyCode, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getGroupRecvCountryCurrency(String groupId)throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}
		
		return gh.getGroupRecvCountryCurrency(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int modifyGroupRecvCountryCurrency(ArrayList grpCtryCurrencyInfo)throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}
		
		return gh.modifyGroupRecvCountryCurrency(grpCtryCurrencyInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int mapGroupReceivingCountryCurrency(ArrayList grpCntCurData)throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}
		
		return gh.mapGroupReceivingCountryCurrency(grpCntCurData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int checkGroupReceivingCountryCurrencyExists(String groupId, String sendCountryCode, String sendCurrencyCode, String recvCountryCode,String recvCurrencyCode)throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}
		
		return gh.checkGroupReceivingCountryCurrencyExists(groupId,sendCountryCode,sendCurrencyCode,recvCountryCode,recvCurrencyCode, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int modifyGroupCountryCurrencyReceivingCountryCurrency(ArrayList grpCtryCurrencyInfo)throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}
		
		return gh.modifyGroupCountryCurrencyReceivingCountryCurrency(grpCtryCurrencyInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getGroupCountryCurrencyReceivingList(String groupId)throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}
		
		return gh.getGroupCountryCurrencyReceivingList(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getGroupCountryCurrency(String groupId,String countryCode)throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}
		
		return gh.getGroupCountryCurrency(groupId,countryCode, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getGroupCountryCurrencyReceivingList(String groupId,String countryCode)throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}
		
		return gh.getGroupCountryCurrencyReceivingList(groupId,countryCode, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getGroupRecvCountryCurrency(String groupId,String countryCode)throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}
		
		return gh.getGroupRecvCountryCurrency(groupId,countryCode, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getActiveGroupCountryCurrencyForProgramCode(String groupId,String programCode)throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}
		
		return gh.getActiveGroupCountryCurrencyForProgramCode(groupId,programCode, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getActiveGroupRecvCountryCurrency(String groupId)throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}
		
		return gh.getActiveGroupRecvCountryCurrency(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getActiveGroupRecvCountryCurrency(String groupId, String sendCountryCode,String agencyId,String roleId) throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}
		
		return gh.getActiveGroupRecvCountryCurrency(groupId, sendCountryCode,agencyId,roleId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	public ArrayList getActiveGroupRecvCountryCurrency(String groupId, String sendCountryCode,String gCifId,String cifId,String channelId,String recvCountry) throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}
		
		return gh.getActiveGroupRecvCountryCurrency(groupId, sendCountryCode,gCifId,cifId,channelId,recvCountry, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	public ArrayList getActiveGroupRecvCountryCurrency(String groupId, String sendCountryCode) throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}
		
		return gh.getActiveGroupRecvCountryCurrency(groupId, sendCountryCode, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	// Business Methods for Controller

	public ArrayList getProgramCodeDetails(String groupId, String countryCode, String currencyCode, String sendModeCode, String programCode)throws Throwable{

		if (gh == null) {
			doLookUp();
		}

		return gh.getProgramCodeDetails(groupId, countryCode, currencyCode, sendModeCode, programCode, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public String getActiveMandates(String groupId)throws Throwable{

		if (gh == null) {
			doLookUp();
		}

		return gh.getActiveMandates(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public HashSet<String> getGroupCountryWiseMandte(String groupId, String mandateType)throws Throwable{

		if (gh == null) {
			doLookUp();
		}

		return gh.getGroupCountryWiseMandte(groupId, mandateType, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	/**
     * Used to print the String representation of this object.
     *
     */

	public String toString() {

		return "GroupCountryCurrencyController -- WEB Contoller.";
	}
	
}
