/*
 * @(#)ActiveHandlerBean.java	16-Mar-2012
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

import javax.ejb.SessionContext;
import javax.ejb.Remote;
import javax.ejb.Stateless;

import com.api.remitGuru.component.domain.Activity;
import com.api.remitGuru.component.util.EJBThreadUtil;

/**
 * This class is a Stateless Session Bean for Active.java
 *
 *
 *
 * @author		Avenues
 * @version 	1.00, 16-Mar-2012
 */

@Stateless
@Remote(ActivityHandler.class)
public class ActivityHandlerBean implements ActivityHandler {

	private  SessionContext sessionContext = null;

	Activity activity = new Activity();

	public int addActivity(ArrayList activityInfo,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return activity.addActivity(activityInfo);
	}

	public int checkActivityExists(String activityName, String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return activity.checkActivityExists(activityName,groupId);
	}
	
	public ArrayList getActivitiesList(String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return activity.getActivitiesList(groupId);
	}
	
	public ArrayList getActiveActivitiesList(String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return activity.getActiveActivitiesList(groupId);
	}
	
	public ArrayList getActivityDetails(String activityId,String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return activity.getActivityDetails(activityId,groupId);
	}

	public int modifyActivity(ArrayList formData,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return activity.modifyActivity(formData);
	}

	public int checkActivityExists(String activityName, String activityId,String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return activity.checkActivityExists(activityName, activityId,groupId);
	}
	
	public ArrayList getActivitiesForWorkset(String worksetId, String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return activity.getActivitiesForWorkset(worksetId,groupId);
	}

	public int mapActivitiesToWorkset(ArrayList activityData, String worksetId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return activity.mapActivitiesToWorkset(activityData,worksetId);
	}
	
	public ArrayList getActivitiesForCategory(String categoryId, String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return activity.getActivitiesForCategory(categoryId,groupId);		
	}
	
	public ArrayList getActivitiesNotMappedWithCategory(String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return activity.getActivitiesNotMappedWithCategory(groupId);		
	}
	
	public int mapActivitiesToCategory(ArrayList activityData, String categoryId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return activity.mapActivitiesToCategory(activityData,categoryId);
	}

	public String getActivityID(String activityURL, String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return activity.getActivityID(activityURL,groupId);		
	}
	
	public String getActivityName(String activityURL, String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return activity.getActivityName(activityURL,groupId);		
	}
	
	public ArrayList getGroupActivityList(String userId, String groupId ,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return activity.getGroupActivityList(userId,groupId);
	}
	
	public ArrayList getGroupActivityList(String userId, String groupId, String roleId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return activity.getGroupActivityList(userId,groupId,roleId);
	}
	
	public int addChart(ArrayList chartInfo,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return activity.addChart(chartInfo);
	}
	
	public int checkChartExists(String chartType, String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return activity.checkChartExists(chartType,groupId);
	}
	
	public ArrayList getChartResults(String queryName,String groupId,String criteria,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return activity.getChartResults(queryName,groupId,criteria);
	}
	
	public ArrayList getChartList(String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return activity.getChartList(groupId);
	}
	
	public ArrayList getChartDetails(String chartId, String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return activity.getChartDetails(chartId,groupId);
	}
	
	public ArrayList getActiveChartList(String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return activity.getActiveChartList(groupId);
	}
	
	public int modifyChart(ArrayList formData,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return activity.modifyChart(formData);
	}
	
	public ArrayList getUserId(String strgroupId,String strloginId ,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return activity.getUserId(strgroupId,strloginId);
	}
	
	public ArrayList getAllCharts(String groupId ,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return activity.getAllCharts(groupId);
	}
	
	public ArrayList getUserChartMapList(String groupId, String strloginId,String strUserId ,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return activity.getUserChartMapList(groupId,strloginId,strUserId);
	}
	
	public int mapChartsToUser(ArrayList chartData,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return activity.mapChartsToUser(chartData);
	}
	
	public ArrayList getChartDetails(String groupId,String userId,String loginId ,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return activity.getChartDetails(groupId,userId,loginId);
	}
	
	public int activityCategoryMap(ArrayList grpCategoryInfo ,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return activity.activityCategoryMap(grpCategoryInfo);
	}
	
	public int modifyActivityCategory(ArrayList formData,String insertUpdateFlag ,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return activity.modifyActivityCategory(formData,insertUpdateFlag);
	}
	
	public ArrayList getCategoryActivityMapDetails(String groupId,String activityId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return activity.getCategoryActivityMapDetails(groupId,activityId);
	}
	
	public ArrayList getMailPoolDetails(ArrayList mailPoolDetails ,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return activity.getMailPoolDetails(mailPoolDetails);
	}
	
	public int addUserActivityAuditLog(ArrayList auditData ,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return activity.addUserActivityAuditLog(auditData);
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

        return "ActivityHandlerBean -- Stateless Session Bean.";
    }	
}
