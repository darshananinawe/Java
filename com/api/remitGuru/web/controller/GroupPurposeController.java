/*
 * @(#)GroupPurposeController.java	14-May-2012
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

import com.api.remitGuru.component.controller.GroupPurposeHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;

/**
*  Class Name:			GroupPurposeController

*  Class Description:	This class acts as a <b>Web Controller</b> for Account, forwards any request to SessionBean.

*  Methods List:   
*  
*   
	public int addGroupPurpose(ArrayList purposeData);
	
	public ArrayList getPurpose(String groupId,String countrycode);
	
	public ArrayList getPurposeDetails(ArrayList purposeDtls);
	
	public int modifyGroupPurpose(ArrayList purposeData);
	
	public int addGroupSubPurpose(ArrayList subPurposeData);
	
	public ArrayList getSubPurpose(String groupId,String countrycode,String purposeId);
	
	public ArrayList getSubPurposeDetails(ArrayList subPurposeDtls);
	
	public int modifyGroupSubPurpose(ArrayList subPurposeData);
	
	public ArrayList getPurpose(String groupId);
	
	public ArrayList getSubPurpose(String groupId,String purposeId);
	
	public ArrayList getDocCountryMapList(String groupId);
	
	public ArrayList getDocList(String groupId);
	
	public int addGroupPurposeLimitDocDtls(ArrayList purposeInfo);
	
	public int addGroupPurposeLimitDtls(ArrayList purposeInfo);
	
	public ArrayList getPurposeRange(String groupId,String currencyCode,String purposeId,String subPurposeId);
	
	public String getMyDocList(String gplId,String groupId);
	
	public int deleteExisingDocList(String gplId,String groupId);
	
	public int modifyGroupPurposeLimit(ArrayList purposeData);
	
	public ArrayList getGroupPurposeLimitDetails(ArrayList purposeDtls);
						
*  Method Description:	

*  List of JSPs associated with this class:	secure/admin/addGroupPurposeAction.jsp

*  Version:				1.00, 16-Mar-2012

*  Author:				Shankar  
*  
*/
public class GroupPurposeController implements WebController {
	
	
	Context 		ctx  			= null;
	GroupPurposeHandler	gph 		= null;	

	public void doLookUp() {

		if (gph == null) {
			
			try {
				//ctx = getContextObject(this);
				//gph = (GroupPurposeHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				gph = HandlerBeanConfig.get(GroupPurposeHandler.class); // here class name should be handlername.class
			}
			catch(Throwable t) {
				
				Logger.log("Exception in doLookUp", "GroupPurposeController.java", "Controller", t, Logger.ERROR);
			}
		}
	}	

	// Business Methods for Controller

	
	public int addGroupPurpose(ArrayList purposeData)throws Throwable {     

		if (gph == null) {
			doLookUp();
		}
	
		return gph.addGroupPurpose(purposeData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getPurpose(String groupId,String countrycode)throws Throwable {     

		if (gph == null) {
			doLookUp();
		}
	
		return gph.getPurpose(groupId,countrycode, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getPurposeDetails(ArrayList purposeDtls)throws Throwable {     

		if (gph == null) {
			doLookUp();
		}
	
		return gph.getPurposeDetails(purposeDtls, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int modifyGroupPurpose(ArrayList purposeData)throws Throwable {     

		if (gph == null) {
			doLookUp();
		}
	
		return gph.modifyGroupPurpose(purposeData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int addGroupSubPurpose(ArrayList subPurposeData)throws Throwable {     

		if (gph == null) {
			doLookUp();
		}
	
		return gph.addGroupSubPurpose(subPurposeData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getSubPurposeDetails(ArrayList subPurposeDtls)throws Throwable {     

		if (gph == null) {
			doLookUp();
		}
	
		return gph.getSubPurposeDetails(subPurposeDtls, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int modifyGroupSubPurpose(ArrayList subPurposeData)throws Throwable {     

		if (gph == null) {
			doLookUp();
		}
	
		return gph.modifyGroupSubPurpose(subPurposeData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getPurpose(String groupId)throws Throwable {     

		if (gph == null) {
			doLookUp();
		}
	
		return gph.getPurpose(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getSubPurpose(ArrayList recvData)throws Throwable {     

		if (gph == null) {
			doLookUp();
		}
	
		return gph.getSubPurpose(recvData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getDocCountryMapList(String groupId)throws Throwable {     

		if (gph == null) {
			doLookUp();
		}
	
		return gph.getDocCountryMapList(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	public ArrayList getDocList(String groupId)throws Throwable {     

		if (gph == null) {
			doLookUp();
		}
	
		return gph.getDocList(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int addGroupPurposeLimitDocDtls(ArrayList purposeInfo)throws Throwable {     

		if (gph == null) {
			doLookUp();
		}
	
		return gph.addGroupPurposeLimitDocDtls(purposeInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int addGroupPurposeLimitDtls(ArrayList purposeInfo)throws Throwable {     

		if (gph == null) {
			doLookUp();
		}
	
		return gph.addGroupPurposeLimitDtls(purposeInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}	
	
	public String getMyDocList(String gplId,String groupId)throws Throwable {     

		if (gph == null) {
			doLookUp();
		}
	
		return gph.getMyDocList(gplId,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}	
	
	public ArrayList getPurposeRange(String groupId,String currencyCode,String purposeId,String subPurposeId)throws Throwable {     

		if (gph == null) {
			doLookUp();
		}
	
		return gph.getPurposeRange(groupId,currencyCode,purposeId,subPurposeId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int modifyGroupPurposeLimit(ArrayList purposeData)throws Throwable {     

		if (gph == null) {
			doLookUp();
		}
	
		return gph.modifyGroupPurposeLimit(purposeData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int deleteExisingDocList(String gplId,String groupId)throws Throwable {     

		if (gph == null) {
			doLookUp();
		}
	
		return gph.deleteExisingDocList(gplId,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getGroupPurposeLimitDetails(ArrayList purposeDtls)throws Throwable {     

		if (gph == null) {
			doLookUp();
		}
	
		return gph.getGroupPurposeLimitDetails(purposeDtls, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getGroupPurpose(ArrayList recvData)throws Throwable {     

		if (gph == null) {
			doLookUp();
		}
	
		return gph.getGroupPurpose(recvData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getGroupPurposeList(ArrayList recvData) throws Throwable {     

		if (gph == null) {
			doLookUp();
		}
	
		return gph.getGroupPurposeList(recvData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getGroupRegulatoryPurpose(ArrayList recvData)throws Throwable {     

		if (gph == null) {
			doLookUp();
		}
	
		return gph.getGroupRegulatoryPurpose(recvData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getGroupPurposeDataFromPurposeId(ArrayList recvData)throws Throwable {     

		if (gph == null) {
			doLookUp();
		}
	
		return gph.getGroupPurposeDataFromPurposeId(recvData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	 	
	public ArrayList getPurposeFromPurposeId(String groupId,String purposeId)throws Throwable {     

		if (gph == null) {
			doLookUp();
		}
	
		return gph.getPurposeFromPurposeId(groupId, purposeId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getRBIPurposeFromPurposeId(ArrayList recvData)throws Throwable {     

		if (gph == null) {
			doLookUp();
		}
	
		return gph.getRBIPurposeFromPurposeId(recvData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getPurposeListForGroup(ArrayList recvData) throws Throwable {     

		if (gph == null) {
			doLookUp();
		}
	
		return gph.getPurposeListForGroup(recvData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getExtPurpose(String groupId,String countryCode,String purpose)throws Throwable {     

		if (gph == null) {
			doLookUp();
		}
	
		return gph.getExtPurpose(groupId, countryCode, purpose, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	public ArrayList getGroupPurposeSenderReceiverSpecific(ArrayList recvData) throws Throwable {     

		if (gph == null) {
			doLookUp();
		}
	
		return gph.getGroupPurposeSenderReceiverSpecific(recvData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	// Business Methods for Controller

	/**
     * Used to print the String representation of this object.
     *
     */
	public String toString() { 

		return "GroupPurposeController -- WEB Contoller.";
	}
	
}