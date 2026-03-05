/*
 * @(#)GroupHandlerBean.java	29-Mar-2012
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

import com.api.remitGuru.component.domain.Group;
import com.api.remitGuru.component.util.EJBThreadUtil;

/**
 * This class is a Stateless Session Bean for Group.java
 *
 *
 *
 * @author		shankar
 * @version 	1.00, 29-Mar-2012
 */

@Stateless
@Remote(GroupHandler.class)
public class GroupHandlerBean implements GroupHandler {
	private  SessionContext sessionContext = null;
	
	Group group = new Group();
	
	public ArrayList getGroupList(String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return group.getGroupList(groupId);
	}
	
	public ArrayList getActiveGroupList(String groupId,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return group.getActiveGroupList(groupId);
	}
	
	public ArrayList getActiveGroupListForAdmin(String groupId,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return group.getActiveGroupListForAdmin(groupId);
	}
	
	public int addGroup(ArrayList groupInfo,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return group.addGroup(groupInfo);
	}
	
	public int checkGroupExists(ArrayList groupInfo,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return group.checkGroupExists(groupInfo);
	}
	
	public ArrayList getGroupDetails(String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return group.getGroupDetails(groupId);
	}
	
	public int modifyGroup(ArrayList formData,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return group.modifyGroup(formData);
	}
	
	public int checkGroupExists(String groupName, String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return group.checkGroupExists(groupName, groupId);
	}
	
	public ArrayList getGroupName(String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return group.getGroupName(groupId);
	}
	
	public int addGroupContact(ArrayList groupContactInfo,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return group.addGroupContact(groupContactInfo);
	}
	
   public int addGroupIpAddress(ArrayList groupIpAddressInfo,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return group.addGroupIpAddress(groupIpAddressInfo);
	}
	
	public int checkGroupIpAddressExists(String strGroupId,String hostAddress,String remark,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return group.checkGroupIpAddressExists(strGroupId,hostAddress,remark);
	}
	
	public ArrayList getGroupIpAddressList(String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return group.getGroupIpAddressList(groupId);
	}
	
	public int modifyGroupIpAddress(ArrayList grpIpAddressInfo,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return group.modifyGroupIpAddress(grpIpAddressInfo);
	}
	
	public int addGroupParam(ArrayList groupInfo,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return group.addGroupParam(groupInfo);
	}
	
	public ArrayList getGroupParamDetails(String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return group.getGroupParamDetails(groupId);
	}
	
	public int modifyGroupParam(ArrayList groupParamData,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return group.modifyGroupParam(groupParamData);
	}
	
	public ArrayList getGroupContactDetails(String groupId,String contactId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return group.getGroupContactDetails(groupId,contactId);
	}
	
	public ArrayList getContactList(String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return group.getContactList(groupId);
	}
	
	public int modifyGroupContact(ArrayList formData,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return group.modifyGroupContact(formData);
	}
	public int addgroupBank(ArrayList groupBankData,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return group.addgroupBank(groupBankData);
	}
	
	public ArrayList getGroupBankDetails(String groupId,String bankId,String countryCode,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return group.getGroupBankDetails(groupId,bankId,countryCode);
	}
	
	public int modifyGroupBank(ArrayList formData,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return group.modifyGroupBank(formData);
	}

	public ArrayList LoadGroupIdOnStartUp(String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return group.LoadGroupIdOnStartUp(groupId);
	}
	
	public String getLogs(String fileType, String logDate, String[] wordArr, String groupId, String selGrpLogFlag,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return group.getLogs(fileType, logDate, wordArr, groupId, selGrpLogFlag);
	}
	
	public String getRepositoryLogs(String fileType, String logDate, String[] wordArr, String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return group.getRepositoryLogs(fileType, logDate, wordArr, groupId);
	}
	
	public ArrayList getGroupServiceList(String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return group.getGroupServiceList(groupId);
	}
	
	public ArrayList getGroupServiceCorridorList(String groupId, Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return group.getGroupServiceCorridorList(groupId);
	}
	
	public double getNameMatchPercentage(String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return group.getNameMatchPercentage(groupId);
	}
	
	public ArrayList getTxnCount(String groupId, String date, String dateTo, Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return group.getTxnCount(groupId, date, dateTo);
	}
	
	public ArrayList getBannerList(String groupId, String countryCode, String position,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return group.getBannerList(groupId, countryCode, position);
	}
	
	public ArrayList getTickerData(String groupId, String countryCode, String position,String recvCountryCode, Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return group.getTickerData(groupId, countryCode, position, recvCountryCode);
	}
	
	public ArrayList getUserTickerData(String groupId, String countryCode, String position,String recvCountryCode, String userId, Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return group.getUserTickerData(groupId, countryCode, position, recvCountryCode, userId);
	}
	
	public ArrayList getTickerData(String groupId, String countryCode, String position, Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return group.getTickerData(groupId, countryCode, position);
	}
	
	public ArrayList getOTPData(String groupId,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return group.getOTPData(groupId);
	}
	
	public String getSqlDate(String groupId,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return group.getSqlDate(groupId);
	}
	
	public ArrayList verifyCaptchaToken(ArrayList captchaData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return group.verifyCatpchaToken(captchaData);
	}
		
	public double getRelationShipNameMatchPercentage(String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return group.getRelationShipNameMatchPercentage(groupId);
	}
	
	public double getTxnNameMatchPercentage(String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return group.getTxnNameMatchPercentage(groupId);
	}
	public ArrayList<String[]> getForceUpdate(String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return group.getForceUpdate(groupId);
	}

	public ArrayList getGroupServiceList(String groupId, String loginId, Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return group.getGroupServiceList(groupId, loginId);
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

        return "GroupHandlerBean -- Stateless Session Bean.";
    }
	
}
