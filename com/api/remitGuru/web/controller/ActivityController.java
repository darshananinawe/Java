/*
 * @(#)ActivityController.java	16-Mar-2012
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

import com.api.remitGuru.component.controller.ActivityHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;

/**
*  Class Name:			ActivityController

*  Class Description:	This class acts as a <b>Web Controller</b> for Activity, forwards any request to SessionBean.

* Methods List:         
    
    public int addActivity(ArrayList activityInfo);

	public int checkActivityExists(String activityName);
	
	public ArrayList getActivitiesList();
	
	public ArrayList getActiveActivitiesList();

	public ArrayList getActivityDetails(String activityId);

	public int modifyActivity(ArrayList formData);

	public int checkActivityExists(String activityName, String activityId);

	public ArrayList getActivitiesForWorkset(String worksetId, String groupId);

	public int mapActivitiesToWorkset(ArrayList activityData, String worksetId);

	public ArrayList getActivitiesForCategory(String categoryId, String groupId);
	
	public ArrayList getActivitiesNotMappedWithCategory(String groupId);

	public int mapActivitiesToCategory(ArrayList activityData, String categoryId);

	public String getActivityID(String activityURL);

	public ArrayList getGroupActivityList(String userId, String groupId);
	
	public ArrayList getGroupActivityList(String userId, String groupId, String roleId);
	
	public int addChart(ArrayList chartInfo);
	
	public int checkChartExists(String chartType);
	
	public ArrayList getChartResults(String queryName,String groupId,String criteria);
	
	public ArrayList getChartList();
	
	public ArrayList getChartDetails(String chartId);
	
	public ArrayList getActiveChartList();
	
	public int modifyChart(ArrayList formData);
	
	public ArrayList getUserId(String strgroupId,String strloginId);
	
	public ArrayList getAllCharts();
	
	public ArrayList getUserChartMapList(String groupId, String strloginId,String strUserId);
	
	public int mapChartsToUser(ArrayList chartData);
	
	public ArrayList getChartDetails(String groupId,String userId,String loginId);
	
	public ArrayList getMailPoolDetails(String eventId, String dateFrom,String dateTo);
	
	public int addUserActivityAuditLog(ArrayList auditData);

*  Method Description:	

*  List of JSPs associated with this class:	secure/admin/addActivityAction.jsp

*  Version:				1.00, 16-Mar-2012

*  Author:				Shankar  
*  
*/
public class ActivityController implements WebController{

	Context 		ctx  	= null;
	ActivityHandler	ah 		= null;	

	public void doLookUp() {

		if (ah == null) {
			
			try {
				
				//ctx = getContextObject(this);
				//ah = (ActivityHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				ah = HandlerBeanConfig.get(ActivityHandler.class); 
			}
			catch(Throwable t) {
				
				Logger.log("Exception in doLookUp", "ActivityController.java", "Controller", t, Logger.ERROR);
			}
		}
	}	

	// Business Methods for Controller

    /**
	 * This method provides functionality to select all rows from the table activity_mst
	 * 
 	 */
	
	public int addActivity(ArrayList activityInfo) throws Throwable {     

		if (ah == null) {
			doLookUp();
		}

		return ah.addActivity(activityInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int checkActivityExists(String activityName, String groupId) throws Throwable {  
		
		if (ah == null) {
			doLookUp();
		}

		return ah.checkActivityExists(activityName,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getActivitiesList(String groupId) throws Throwable {  
		
		if (ah == null) {
			doLookUp();
		}

		return ah.getActivitiesList(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getActiveActivitiesList(String groupId) throws Throwable {  
		
		if (ah == null) {
			doLookUp();
		}

		return ah.getActiveActivitiesList(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getActivityDetails(String activityId, String groupId) throws Throwable {  
		
		if (ah == null) {
			doLookUp();
		}

		return ah.getActivityDetails(activityId,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int modifyActivity(ArrayList formData) throws Throwable {  
		
		if (ah == null) {
			doLookUp();
		}

		return ah.modifyActivity(formData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}


	public int checkActivityExists(String activityName, String activityId, String groupId) throws Throwable {  

		if (ah == null) {
			doLookUp();
		}

		return ah.checkActivityExists(activityName, activityId,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getActivitiesForWorkset(String worksetId, String groupId) throws Throwable {  
		
		if (ah == null) {
			doLookUp();
		}

		return ah.getActivitiesForWorkset(worksetId,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int mapActivitiesToWorkset(ArrayList activityData, String worksetId) throws Throwable {  
		
		if (ah == null) {
			doLookUp();
		}

		return ah.mapActivitiesToWorkset(activityData,worksetId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getActivitiesForCategory(String categoryId, String groupId) throws Throwable {  
		
		if (ah == null) {
			doLookUp();
		}

		return ah.getActivitiesForCategory(categoryId,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());		
	}
	
	public ArrayList getActivitiesNotMappedWithCategory(String groupId)throws Throwable {  
		
		if (ah == null) {
			doLookUp();
		}

		return ah.getActivitiesNotMappedWithCategory(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());		
	}

	public int mapActivitiesToCategory(ArrayList activityData, String categoryId) throws Throwable {  
		
		if (ah == null) {
			doLookUp();
		}

		return ah.mapActivitiesToCategory(activityData,categoryId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public String getActivityID(String activityURL, String groupId) throws Throwable {  
		
		if (ah == null) {
			doLookUp();
		}

		return ah.getActivityID(activityURL,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());		
	}
	
	
	public String getActivityName(String activityURL, String groupId) throws Throwable {  
		
		if (ah == null) {
			doLookUp();
		}

		return ah.getActivityName(activityURL,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());		
	}

	
	public ArrayList getGroupActivityList(String userId, String groupId) throws Throwable {  
		
		if (ah == null) {
			doLookUp();
		}

		return ah.getGroupActivityList(userId,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getGroupActivityList(String userId, String groupId, String roleId)throws Throwable {  
		
		if (ah == null) {
			doLookUp();
		}

		return ah.getGroupActivityList(userId,groupId,roleId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
		
	public int addChart(ArrayList chartInfo)throws Throwable {  
		
		if (ah == null) {
			doLookUp();
		}

		return ah.addChart(chartInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int checkChartExists(String chartType, String groupId)throws Throwable {  
		
		if (ah == null) {
			doLookUp();
		}

		return ah.checkChartExists(chartType,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getChartResults(String queryName,String groupId,String criteria)throws Throwable {  
		
		if (ah == null) {
			doLookUp();
		}

		return ah.getChartResults(queryName,groupId,criteria, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getChartList(String groupId)throws Throwable {  
		
		if (ah == null) {
			doLookUp();
		}

		return ah.getChartList(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getChartDetails(String chartId, String groupId)throws Throwable {  
		
		if (ah == null) {
			doLookUp();
		}

		return ah.getChartDetails(chartId,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getActiveChartList(String groupId)throws Throwable {  
		
		if (ah == null) {
			doLookUp();
		}

		return ah.getActiveChartList(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int modifyChart(ArrayList formData)throws Throwable {  
		
		if (ah == null) {
			doLookUp();
		}

		return ah.modifyChart(formData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getUserId(String strgroupId,String strloginId)throws Throwable {  
		
		if (ah == null) {
			doLookUp();
		}

		return ah.getUserId(strgroupId,strloginId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getAllCharts(String groupId)throws Throwable {  
		
		if (ah == null) {
			doLookUp();
		}

		return ah.getAllCharts(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getUserChartMapList(String groupId, String strloginId,String strUserId)throws Throwable {  
		
		if (ah == null) {
			doLookUp();
		}

		return ah.getUserChartMapList(groupId,strloginId,strUserId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int mapChartsToUser(ArrayList chartData)throws Throwable {  
		
		if (ah == null) {
			doLookUp();
		}

		return ah.mapChartsToUser(chartData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getChartDetails(String groupId,String userId,String loginId) throws Throwable {  
		
		if (ah == null) {
			doLookUp();
		}

		return ah.getChartDetails(groupId,userId,loginId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int activityCategoryMap(ArrayList grpCategoryInfo) throws Throwable {  
		
		if (ah == null) {
			doLookUp();
		}

		return ah.activityCategoryMap(grpCategoryInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int modifyActivityCategory(ArrayList formData,String insertUpdateFlag){
		
		if (ah == null) {
			doLookUp();
		}

		return ah.modifyActivityCategory(formData,insertUpdateFlag, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getCategoryActivityMapDetails(String groupId,String activityId){
		
		if (ah == null) {
			doLookUp();
		}

		return ah.getCategoryActivityMapDetails(groupId,activityId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getMailPoolDetails(ArrayList mailPoolDetails){
		
		if (ah == null) {
			doLookUp();
		}

		return ah.getMailPoolDetails(mailPoolDetails, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int addUserActivityAuditLog(ArrayList auditData){
		
		if (ah == null) {
			doLookUp();
		}

		return ah.addUserActivityAuditLog(auditData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	// Business Methods for Controller

	/**
     * Used to print the String representation of this object.
     *
     */
	public String toString() { 

		return "ActivityController -- WEB Contoller.";
	}
}