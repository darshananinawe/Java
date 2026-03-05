package com.api.remitGuru.web.controller;

import java.util.ArrayList;

import javax.naming.Context;

import com.api.remitGuru.component.controller.LeadsHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;

/**
*  Class Name:			LeadsController

*  Class Description:	This class acts as a <b>Web Controller</b> for Leads, forwards any request to SessionBean.

*  Methods List:   

	public ArrayList getLeadsAssignedToList(String groupId,String productId);
	
	public int addLeadsUserMaster(ArrayList userMasterData);
	
	public int addLeadsTrackerDtls(ArrayList leadsData);
	
	public int modifyLeadsDetailsAssignTo(ArrayList leadsData);
	
	public ArrayList getLeadsBatchList(ArrayList leadsData);
	
	public int insertLeads(ArrayList statusInfo);
	
	public ArrayList getLeadsTrackerStatus(String groupId);

	public ArrayList getLeadsTrackerData(String groupId,String status);
	
	public ArrayList getLeadsBatchDetails(ArrayList leadsData);
	
	public int modifyLeadsDetails(ArrayList leadsData);
	
	public int updateLeadsTrackerDtlstComments(ArrayList addComments);
	
	public ArrayList getCallingLeadsDetails(ArrayList leadsData, String strSummaryReport)
	
	public int removeLeadsDetails(ArrayList leadsData)
	
	public ArrayList getLeadsSummaryReportDtls(ArrayList dtls)
	
	public ArrayList getIntgUserDtls(String groupId, String productId, String groupLoginId)
	
	public ArrayList getChatDetails(ArrayList chatListData)
	
	public ArrayList getChatOperatorDetails()
	
	public ArrayList getChatCountryDetails()

						
*  Method Description:	

*  List of JSPs associated with this class:	secure/admin/addLeadsBatch.jsp

*  Version:				1.00, 03-Oct-2013

*  Author:				  
*  
*/

public class LeadsController implements WebController {
	
	Context ctx=null;
	LeadsHandler lh=null;
	
	public  void doLookUp() {

		if(lh==null)
		{
			try {
				//ctx = getContextObject(this);
				//lh = (LeadsHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				lh = HandlerBeanConfig.get(LeadsHandler.class);
			} 
			catch (Throwable t) {
				
				Logger.log("Exception in doLookUp", "LeadsController.java", "Controller", t, Logger.ERROR);
			}
		}
	}
	
	// Business Methods for Controller

    /**
	 * This method provides functionality to select all rows from the table activity_mst
	 * 
 	 */
	
	public ArrayList getLeadsAssignedToList(String groupId, String productId) throws Throwable {

		if(lh == null){
			doLookUp();
		}
		
		return lh.getLeadsAssignedToList(groupId, productId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int addLeadsUserMaster(ArrayList userMasterData) throws Throwable {
		
		if(lh == null){
			doLookUp();
		}
		
		return lh.addLeadsUserMaster(userMasterData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int addLeadsTrackerDtls(ArrayList leadsData) throws Throwable {
		
		if(lh == null){
			doLookUp();
		}
		
		return lh.addLeadsTrackerDtls(leadsData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int modifyLeadsDetailsAssignTo(ArrayList leadsData) throws Throwable {
		
		if(lh == null){
			doLookUp();
		}
		
		return lh.modifyLeadsDetailsAssignTo(leadsData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getLeadsBatchList(ArrayList leadsData) throws Throwable {
		
		if(lh == null){
			doLookUp();
		}
		
		return lh.getLeadsBatchList(leadsData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int insertLeads(ArrayList statusInfo) throws Throwable {
		
		if(lh == null){
			doLookUp();
		}
		
		return lh.insertLeads(statusInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getLeadsTrackerStatus(String groupId) throws Throwable {
		
		if(lh == null){
			doLookUp();
		}
		
		return lh.getLeadsTrackerStatus(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getLeadsTrackerData(String groupId, String status) throws Throwable {
		
		if(lh == null){
			doLookUp();
		}
		
		return lh.getLeadsTrackerData(groupId, status, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getLeadsBatchDetails(ArrayList leadsData) throws Throwable {
		
		if(lh == null){
			doLookUp();
		}
		
		return lh.getLeadsBatchDetails(leadsData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int modifyLeadsDetails(ArrayList leadsData) throws Throwable {

		if(lh == null){
			doLookUp();
		}
		
		return lh.modifyLeadsDetails(leadsData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateLeadsTrackerDtlstComments(ArrayList addComments) throws Throwable {
		
		if(lh == null){
			doLookUp();
		}
		
		return lh.updateLeadsTrackerDtlstComments(addComments, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getCallingLeadsDetails(ArrayList leadsData, String strSummaryReport) throws Throwable {
		
		if(lh == null){
			doLookUp();
		}
		
		return lh.getCallingLeadsDetails(leadsData, strSummaryReport, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int removeLeadsDetails(ArrayList leadsData) throws Throwable {
		
		if(lh == null){
			doLookUp();
		}
		
		return lh.removeLeadsDetails(leadsData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getLeadsSummaryReportDtls(ArrayList dtls) throws Throwable {
		
		if(lh == null){
			doLookUp();
		}
		
		return lh.getLeadsSummaryReportDtls(dtls, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getIntgUserDtls(String groupId, String productId, String groupLoginId) throws Throwable {
		
		if(lh == null){
			doLookUp();
		}
		
		return lh.getIntgUserDtls(groupId,productId,groupLoginId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getChatDetails(ArrayList chatListData) {
		
		if(lh == null){
			doLookUp();
		}
		
		return lh.getChatDetails(chatListData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getChatOperatorDetails(String groupId) { 
		
		if(lh == null){
			doLookUp();
		}
		
		return lh.getChatOperatorDetails(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getChatCountryDetails(String groupId) { 
		
		if(lh == null){
			doLookUp();
		}
		
		return lh.getChatCountryDetails(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	// Business Methods for Controller

		/**
	     * Used to print the String representation of this object.
	     *
	     */
	
	public String toString()
	{
		return "LeadsController -- WEB Contoller.";
	}
}
