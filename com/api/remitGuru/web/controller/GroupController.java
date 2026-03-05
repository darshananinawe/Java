/*
 * @(#)GroupController.java	29-Mar-2012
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

import com.api.remitGuru.component.controller.GroupHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;

/**
*  Class Name:			GroupController

*  Class Description:	This class acts as a <b>Web Controller</b> for Group, forwards any request to SessionBean.

* Methods List:         

    public ArrayList getGroupList();
	
	public ArrayList getActiveGroupList();
	
	public int addGroup(ArrayList groupInfo);
	
	public int checkGroupExists(String groupId);
	
	public ArrayList getGroupDetails(String groupId);
	
	public int modifyGroup(ArrayList formData);
	
	public int checkGroupExists(String groupId, String groupName);
	
	public ArrayList getGroupName(String groupId);
	
	public int addGroupContact(ArrayList groupContactInfo);
	
	public int addGroupIpAddress(ArrayList groupIpAddressInfo);
	
	public int checkGroupIpAddressExists(String strGroupId,String hostAddress,String remark);
	
	public ArrayList getGroupIpAddressList(String groupId);
	
	public int modifyGroupIpAddress(ArrayList grpIpAddressInfo);
	
	public int addGroupParam(ArrayList groupInfo);
	
	public ArrayList getGroupParamDetails(String groupId);
	
	public int modifyGroupParam(ArrayList groupParamData);
	
	public ArrayList getGroupContactDetails(String groupId,String contactId);
	
	public ArrayList getContactList();
	
	public int modifyGroupContact(ArrayList formData);
	
	public int addgroupBank(ArrayList groupBankData);
	
	public ArrayList getGroupBankDetails(String groupId,String bankId,String countryCode);
	
	public int modifyGroupBank(ArrayList formData);
	
	public ArrayList LoadGroupIdOnStartUp();	
	
	public String getLogs(String fileType, String logDate, String[] wordArr, String groupId);
	
	public ArrayList getGroupServiceList(String groupId);
	
	public ArrayList getGroupServiceCorridorList(String groupId)
	
	public double getNameMatchPercentage(String groupId);
	
	public ArrayList getBannerList(String groupId, String countryCode, String position);
	
	public ArrayList getTickerData(String groupId, String countryCode, String position);

*  Method Description:	

*  List of JSPs associated with this class:	

*  Version:				1.00, 29-Mar-2012

*  Author:				shankar  
*  
*/

public class GroupController implements WebController {
	
	Context 		ctx  	= null;
	GroupHandler	gh 		= null;	

	public void doLookUp() {

		if (gh == null) {
			
			try {
				//ctx = getContextObject(this);
				//gh = (GroupHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				gh = HandlerBeanConfig.get(GroupHandler.class); // here class name should be handlername.class
			}
			catch(Throwable t) {
				
				Logger.log("Exception in doLookUp", "GroupController.java", "Controller", t, Logger.ERROR);
			}
		}
	}	

	// Business Methods for Controller

    /**
	 * This method provides functionality to select all rows from the table Group
	 * 
 	 */
	 public ArrayList getGroupList(String groupId) throws Throwable {
			
		if (gh == null) {
			doLookUp();
		}

		return gh.getGroupList(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	 }
	
	 public ArrayList getActiveGroupList(String groupId) throws Throwable {
		
		if (gh == null) {
			doLookUp();
		}

		return gh.getActiveGroupList(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	 }
	 
	 public ArrayList getActiveGroupListForAdmin(String groupId)  throws Throwable {
			
		if (gh == null) {
			doLookUp();
		}

		return gh.getActiveGroupListForAdmin(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	 }
	 
	public int addGroup(ArrayList groupInfo)throws Throwable {
		
		if (gh == null) {
			doLookUp();
		}
		
		int result = gh.addGroup(groupInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		
		try
		{
			if (result>-1) {
				FrontController.loadGroupIds();
			}
		}
		catch(Throwable t)
		{
			Logger.log("Exception in addGroup : loadGroupIds", "GroupController.java", "Controller", t, Logger.ERROR, (String)groupInfo.get(2));
		}
		
		return result;
	}
	
	public int checkGroupExists(ArrayList groupInfo)throws Throwable {
		
		if (gh == null) {
			doLookUp();
		}

		return gh.checkGroupExists(groupInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getGroupDetails(String groupId)throws Throwable {
		
		if (gh == null) {
			doLookUp();
		}

		return gh.getGroupDetails(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int modifyGroup(ArrayList formData)throws Throwable {
		
		if (gh == null) {
			doLookUp();
		}
		
		int result = gh.modifyGroup(formData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		
		
		try
		{
			if (result>-1) {
				FrontController.loadGroupIds();
			}
		}
		catch(Throwable t)
		{
			Logger.log("Exception in modifyGroup : loadGroupIds", "GroupController.java", "Controller", t, Logger.ERROR, (String)formData.get(1));
		}
		
		return result;
	}
	
	public int checkGroupExists(String groupName, String groupId)throws Throwable {
		
		if (gh == null) {
			doLookUp();
		}

		return gh.checkGroupExists(groupName, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getGroupName(String groupId)throws Throwable {
		
		if (gh == null) {
			doLookUp();
		}

		return gh.getGroupName(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int addGroupContact(ArrayList groupContactInfo){
		
		if (gh == null) {
			doLookUp();
		}

		return gh.addGroupContact(groupContactInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int addGroupIpAddress(ArrayList groupIpAddressInfo)throws Throwable {     

		if (gh == null) {
			doLookUp();
		}

		return gh.addGroupIpAddress(groupIpAddressInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int checkGroupIpAddressExists(String strGroupId,String hostAddress,String remark)throws Throwable {     

		if (gh == null) {
			doLookUp();
		}

		return gh.checkGroupIpAddressExists(strGroupId,hostAddress,remark, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getGroupIpAddressList(String groupId)throws Throwable {     

		if (gh == null) {
			doLookUp();
		}

		return gh.getGroupIpAddressList(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int modifyGroupIpAddress(ArrayList grpIpAddressInfo)throws Throwable {     

		if (gh == null) {
			doLookUp();
		}

		return gh.modifyGroupIpAddress(grpIpAddressInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int addGroupParam(ArrayList groupInfo)throws Throwable {     

		if (gh == null) {
			doLookUp();
		}

		return gh.addGroupParam(groupInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getGroupParamDetails(String groupId)throws Throwable {     

		if (gh == null) {
			doLookUp();
		}

		return gh.getGroupParamDetails(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int modifyGroupParam(ArrayList groupParamData)throws Throwable {     

		if (gh == null) {
			doLookUp();
		}

		return gh.modifyGroupParam(groupParamData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getGroupContactDetails(String groupId,String contactId)throws Throwable {     

		if (gh == null) {
			doLookUp();
		}

		return gh.getGroupContactDetails(groupId,contactId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getContactList(String groupId)throws Throwable {     

		if (gh == null) {
			doLookUp();
		}

		return gh.getContactList(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int modifyGroupContact(ArrayList formData)throws Throwable {     

		if (gh == null) {
			doLookUp();
		}

		return gh.modifyGroupContact(formData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int addgroupBank(ArrayList groupBankData)throws Throwable {     

		if (gh == null) {
			doLookUp();
		}

		return gh.addgroupBank(groupBankData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getGroupBankDetails(String groupId,String bankId,String countryCode)throws Throwable {     

		if (gh == null) {
			doLookUp();
		}

		return gh.getGroupBankDetails(groupId,bankId,countryCode, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int modifyGroupBank(ArrayList formData)throws Throwable {     

		if (gh == null) {
			doLookUp();
		}

		return gh.modifyGroupBank(formData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList LoadGroupIdOnStartUp(String groupId)throws Throwable {     
		
		if (gh == null) {
			doLookUp();
		}
		
		return gh.LoadGroupIdOnStartUp(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public String getLogs(String fileType, String logDate, String[] wordArr, String groupId, String selGrpLogFlag) throws Throwable {
		
		if (gh == null) {
			doLookUp();
		}
		
		return gh.getLogs(fileType, logDate, wordArr, groupId, selGrpLogFlag, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public String getRepositoryLogs(String fileType, String logDate, String[] wordArr, String groupId) throws Throwable {
		
		if (gh == null) {
			doLookUp();
		}
		
		return gh.getRepositoryLogs(fileType, logDate, wordArr, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getGroupServiceList(String groupId) throws Throwable {
		
		if (gh == null) {
			doLookUp();
		}
		
		return gh.getGroupServiceList(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getGroupServiceCorridorList(String groupId) throws Throwable {
		
		if (gh == null) {
			doLookUp();
		}
		
		return gh.getGroupServiceCorridorList(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public double getNameMatchPercentage(String groupId) throws Throwable {
		
		if (gh == null) {
			doLookUp();
		}
		
		return gh.getNameMatchPercentage(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getTxnCount(String groupId, String dateFrom, String dateTo) throws Throwable {
		
		if (gh == null) {
			doLookUp();
		}
		
		return gh.getTxnCount(groupId, dateFrom,dateTo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getBannerList(String groupId, String countryCode, String position) throws Throwable {
		
		if (gh == null) {
			doLookUp();
		}
		
		return gh.getBannerList(groupId, countryCode, position, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getTickerData(String groupId, String countryCode, String position, String recvCountryCode) throws Throwable {
		
		if (gh == null) {
			doLookUp();
		}
		
		return gh.getTickerData(groupId, countryCode, position, recvCountryCode, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getUserTickerData(String groupId, String countryCode, String position, String recvCountryCode, String userId) throws Throwable {
		
		if (gh == null) {
			doLookUp();
		}
		
		return gh.getUserTickerData(groupId, countryCode, position, recvCountryCode,userId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getTickerData(String groupId, String countryCode, String position) throws Throwable {
		
		if (gh == null) {
			doLookUp();
		}
		
		return gh.getTickerData(groupId, countryCode, position, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	

	public ArrayList getOTPData(String groupId)throws Throwable {
		
		if (gh == null) {
			doLookUp();
		}
		
		return gh.getOTPData(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	
	public String getSqlDate(String groupId)throws Throwable {
		
		if (gh == null) {
			doLookUp();
		}
		
		return gh.getSqlDate(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	
	public ArrayList verifyCaptchaToken(ArrayList captchaData)
	{
		if (gh == null) {
			doLookUp();
		}
	
		return gh.verifyCaptchaToken(captchaData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public double getRelationShipNameMatchPercentage(String groupId) throws Throwable {
		
		if (gh == null) {
			doLookUp();
		}
		
		return gh.getRelationShipNameMatchPercentage(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public double getTxnNameMatchPercentage(String groupId) throws Throwable {
		
		if (gh == null) {
			doLookUp();
		}
		
		return gh.getTxnNameMatchPercentage(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList<String[]> getForceUpdate(String groupId)throws Throwable {

		if (gh == null) {
			doLookUp();
		}

		return gh.getForceUpdate(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getGroupServiceList(String groupId, String loginId)throws Throwable {

		if (gh == null) {
			doLookUp();
		}

		return gh.getGroupServiceList(groupId, loginId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	// Business Methods for Controller

	/**
     * Used to print the String representation of this object.
     *
     */
	public String toString() { 

		return "GroupController -- WEB Controller.";
	}
	
}
