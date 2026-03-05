/*
 * @(#)EventHandlerBean.java	23-April-2012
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

import com.api.remitGuru.component.domain.Event;
import com.api.remitGuru.component.util.EJBThreadUtil;

/**
 * This class is a Stateless Session Bean for Event.java
 *
 *
 *
 * @author		Avenues
 * @version 	1.00, 23-April-2012
 */

@Stateless
@Remote(EventHandler.class)
public class EventHandlerBean implements EventHandler{
	
	private  SessionContext sessionContext = null;

	 Event  event = new  Event();
	 
	 public int addEventMaster(ArrayList eventMasterInfo,Map<String,String> threadAttributes){
			new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		 return event.addEventMaster(eventMasterInfo);
	 }
	 
	 public ArrayList getEventMasterDetails(String eventId, String groupId,Map<String,String> threadAttributes){
			new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		 return event.getEventMasterDetails(eventId, groupId); 
	 }
	 
	 public int modifyEvent(ArrayList eventMasterData,Map<String,String> threadAttributes){
			new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		 return event.modifyEvent(eventMasterData); 
	 }	 
	  
	 public ArrayList getEventMasterList(String groupId,Map<String,String> threadAttributes){
			new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		 return event.getEventMasterList(groupId);  
	 }
	 
	 public int addGroupEventMap(ArrayList groupInfo,Map<String,String> threadAttributes){
			new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		 return event.addGroupEventMap(groupInfo); 
	 }
	 
	 public int checkGroupEventMapExists(String groupId, String eventId,Map<String,String> threadAttributes){
			new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		 return event.checkGroupEventMapExists(groupId,eventId); 
	 }
	 
	 public int modifyGroupEventMap(ArrayList grpEventInfo,Map<String,String> threadAttributes){
			new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		 return event.modifyGroupEventMap(grpEventInfo);
	 }
	 
	 public ArrayList getGroupEventDetail(String groupId, String eventId,Map<String,String> threadAttributes){
			new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		 return event.getGroupEventDetail(groupId, eventId);
	 }
		
	 public int mapGroupEvent(ArrayList grpEventInfo,Map<String,String> threadAttributes){
			new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		 return event.mapGroupEvent(grpEventInfo);
	 }
	 
	 public ArrayList getGroupEventList(String groupId,Map<String,String> threadAttributes){
			new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		 return event.getGroupEventList(groupId);
	 }
	 
	 public ArrayList getGroupSmsProviderDetail(String groupId,String smsProviderId,String countryCode,Map<String,String> threadAttributes){
			new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		 return event.getGroupSmsProviderDetail(groupId,smsProviderId,countryCode);
	 }
	 
	 public int modifySmsServiceProvider(ArrayList smsServiceProviderData,Map<String,String> threadAttributes){
			new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		 return event.modifySmsServiceProvider(smsServiceProviderData);
	 }
	 
	 public ArrayList getSmsProviderDetails(String smsProviderId,String groupId,Map<String,String> threadAttributes){
			new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		 return event.getSmsProviderDetails(smsProviderId,groupId);
	 }
	 
	 public ArrayList getSmsServiceProviderData(String groupId,Map<String,String> threadAttributes){
			new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		 return event.getSmsServiceProviderData(groupId);
	 }
	 
	 public int addSmsServiceProviderData(ArrayList smsServiceProviderData,Map<String,String> threadAttributes){
			new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		 return event.addSmsServiceProviderData(smsServiceProviderData);
	 }
	 
	 public ArrayList getSmsServiceProviderList(String groupId,Map<String,String> threadAttributes){
			new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		 return event.getSmsServiceProviderList(groupId);
	 }
	 
	 public int mapGroupSms(ArrayList grpSmsInfo,Map<String,String> threadAttributes){
			new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		 return event.mapGroupSms(grpSmsInfo);
	 }
	 
	 public ArrayList getGroupSmsProviderList(String groupId,Map<String,String> threadAttributes){
			new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		 return event.getGroupSmsProviderList(groupId);
	 }
	 
	 public int modifyGroupSMSMap(ArrayList grpSmsInfo,Map<String,String> threadAttributes){
			new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		 return event.modifyGroupSMSMap(grpSmsInfo);
	 }
	 
	 public ArrayList getEventType(String groupId,Map<String,String> threadAttributes){
			new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		 return event.getEventType(groupId);
	 }

	 public ArrayList getActiveEventMasterList(ArrayList eventInfo,Map<String,String> threadAttributes){
			new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		 return event.getActiveEventMasterList(eventInfo);
	 }

	 public ArrayList getEventDetails(ArrayList eventInfo,Map<String,String> threadAttributes){
			new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		 return event.getEventDetails(eventInfo);
	 }
	 
	 public ArrayList getActiveGroupEventList(ArrayList eventInfo,Map<String,String> threadAttributes){
			new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		 return event.getActiveGroupEventList(eventInfo);
	 }
	 
	 public int addWAServiceProviderData(ArrayList waServiceProviderData,Map<String,String> threadAttributes){
			new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		 return event.addWAServiceProviderData(waServiceProviderData);
	 }

	 public ArrayList getWAServiceProviderData(String groupId,Map<String,String> threadAttributes){
			new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		 return event.getWAServiceProviderData(groupId);
	 }

	 public ArrayList getWAProviderDetails(String waProviderId,String groupId,Map<String,String> threadAttributes){
			new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		 return event.getWAProviderDetails(waProviderId, groupId);
	 }

	 public int modifyWAServiceProvider(ArrayList waServiceProviderData,Map<String,String> threadAttributes){
			new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		 return event.modifyWAServiceProvider(waServiceProviderData);
	 }

	 public ArrayList getGroupWAProviderDetail(String groupId,String waProviderId,String countryCode,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		 return event.getGroupWAProviderDetail(groupId, waProviderId, countryCode);
	 }

	 public ArrayList getWAServiceProviderList(String groupId,Map<String,String> threadAttributes){
			new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		 return event.getWAServiceProviderList(groupId);
	 }

	 public int mapGroupWA(ArrayList grpWAInfo,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		 return event.mapGroupWA(grpWAInfo);
	 }

	 public ArrayList getGroupWAProviderList(String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		 return event.getGroupWAProviderList(groupId);
	 }

	 public int modifyGroupWAMap(ArrayList grpWAInfo,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		 return event.modifyGroupWAMap(grpWAInfo);
	 }
	 
	 public int saveDLRResponseData(ArrayList<String> waDLRDataList,Map<String,String> threadAttributes){
			new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
 
		 return event.saveDLRResponseData(waDLRDataList);
	 }
	 
	 public int sendHealthDaemonMailSMS(String groupId, String mailBody, Map<String,String> threadAttributes){
			new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		 return event.sendHealthDaemonMailSMS(groupId,mailBody);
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

	        return "EventHandlerBean -- Stateless Session Bean.";
	    }
		
}
