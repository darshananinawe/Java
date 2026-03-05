/*
 * @(#)EventController.java	23-April-2012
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

import com.api.remitGuru.component.controller.EventHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;

/**
*  Class Name:			EventController

*  Class Description:	This class acts as a <b>Web Controller</b> for Event, forwards any request to SessionBean.

*  Methods List:         
  
    public int addEventMaster(ArrayList eventMasterInfo);
	
	public int checkEventMasterExists(String eventName, String groupId);
	
	public ArrayList getEventMasterDetails(String eventId, String groupId);
	
	public int modifyEvent(ArrayList eventMasterData);
	
	public ArrayList getEventMasterList(String groupId);
	
	public int addGroupEventMap(ArrayList groupInfo);
	
	public int checkGroupEventMapExists(String groupId, String eventId);
	
	public int modifyGroupEventMap(ArrayList grpEventInfo);

	public ArrayList getGroupEventDetail(String groupId, String eventId);
	
	public int mapGroupEvent(ArrayList grpEventInfo);
	
	public ArrayList getGroupEventList(String groupId);
	
	public ArrayList getSmsServiceProviderList();
	 
	public int mapGroupSms(ArrayList grpSmsInfo);

	public ArrayList getEventType(String groupId);

	public ArrayList getActiveEventMasterList(ArrayList eventInfo);

	public ArrayList getEventDetails(ArrayList eventInfo);
	
	public ArrayList getActiveGroupEventList(ArrayList eventInfo);

*  Method Description:	

*  List of JSPs associated with this class:	secure/admin/addEventAction.jsp

*  Version:				1.00, 23-April-2012

*  Author:				Avenues  
*  
*/
public class EventController implements WebController {
	
	Context 		ctx  	= null;
  EventHandler	    eh 		= null;	

	public void doLookUp() {

		if (eh == null) {
			
			try {
				//ctx = getContextObject(this);
				//eh = (EventHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				eh = HandlerBeanConfig.get(EventHandler.class); // here class name should be handlername.class
			}
			catch(Throwable t) {
				Logger.log("Exception in doLookUp", "EventController.java", "Controller", t, Logger.ERROR);
			}
		}
	}	

	// Business Methods for Controller

    /**
	 * This method provides functionality to select all rows from the table Event
	 * 
 	 */
	
	public int addEventMaster(ArrayList eventMasterInfo) throws Throwable{
		
		if (eh == null) {
			doLookUp();
		}
		
		return eh.addEventMaster(eventMasterInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());	
	}
	
	public ArrayList getEventMasterDetails(String eventId, String groupId) throws Throwable{
		
		if (eh == null) {
			doLookUp();
		}
		
		return eh.getEventMasterDetails(eventId, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int modifyEvent(ArrayList eventMasterData) throws Throwable{
		
		if (eh == null) {
			doLookUp();
		}
		
		return eh.modifyEvent(eventMasterData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getEventMasterList(String groupId) throws Throwable{
		
		if (eh == null) {
			doLookUp();
		}
		
		return eh.getEventMasterList(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int addGroupEventMap(ArrayList groupInfo) throws Throwable{
		
		if (eh == null) {
			doLookUp();
		}
		
		return eh.addGroupEventMap(groupInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int checkGroupEventMapExists(String groupId, String eventId) throws Throwable{
		
		if (eh == null) {
			doLookUp();
		}
		
		return eh.checkGroupEventMapExists(groupId,eventId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int modifyGroupEventMap(ArrayList grpEventInfo) throws Throwable{
		
		if (eh == null) {
			doLookUp();
		}
		
		return eh.modifyGroupEventMap(grpEventInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getGroupEventDetail(String groupId, String eventId) throws Throwable{
		
		if (eh == null) {
			doLookUp();
		}
		
		return eh.getGroupEventDetail(groupId, eventId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
		
	 public int mapGroupEvent(ArrayList grpEventInfo) throws Throwable{
		
		if (eh == null) {
			doLookUp();
		}
		
		return eh.mapGroupEvent(grpEventInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	 
	 public ArrayList getGroupEventList(String groupId) throws Throwable{
		
		if (eh == null) {
			doLookUp();
		}
		
		return eh.getGroupEventList(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	 public ArrayList getGroupSmsProviderDetail(String groupId,String smsProviderId,String countryCode) throws Throwable{
			
			if (eh == null) {
				doLookUp();
			}
			
			return eh.getGroupSmsProviderDetail(groupId,smsProviderId,countryCode, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	} 
	 
	 public int modifySmsServiceProvider(ArrayList smsServiceProviderData) throws Throwable{
			
			if (eh == null) {
				doLookUp();
			}
			
			return eh.modifySmsServiceProvider(smsServiceProviderData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	 
	 public ArrayList getSmsProviderDetails(String smsProviderId, String groupId) throws Throwable{
			
			if (eh == null) {
				doLookUp();
			}
			
			return eh.getSmsProviderDetails(smsProviderId,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	 
	 public ArrayList getSmsServiceProviderData(String groupId) throws Throwable{
			
			if (eh == null) {
				doLookUp();
			}
			
			return eh.getSmsServiceProviderData(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	 
	 public int addSmsServiceProviderData(ArrayList smsServiceProviderData) throws Throwable{
			
			if (eh == null) {
				doLookUp();
			}
			
			return eh.addSmsServiceProviderData(smsServiceProviderData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	 
	 public ArrayList getSmsServiceProviderList(String groupId)throws Throwable{
			
			if (eh == null) {
				doLookUp();
			}
			
			return eh.getSmsServiceProviderList(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	 
	 public int mapGroupSms(ArrayList grpSmsInfo)throws Throwable{
			
			if (eh == null) {
				doLookUp();
			}
			
			return eh.mapGroupSms(grpSmsInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	 
	 public ArrayList getGroupSmsProviderList(String groupId)throws Throwable{
			
			if (eh == null) {
				doLookUp();
			}
			
			return eh.getGroupSmsProviderList(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	 
	 public int modifyGroupSMSMap(ArrayList grpSmsInfo)throws Throwable{
			
			if (eh == null) {
				doLookUp();
			}
			
			return eh.modifyGroupSMSMap(grpSmsInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	 
	public ArrayList getEventType(String groupId)throws Throwable{
			
			if (eh == null) {
				doLookUp();
			}
			
			return eh.getEventType(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getActiveEventMasterList(ArrayList eventInfo)throws Throwable{
		
			if (eh == null) {
				doLookUp();
			}
			
			return eh.getActiveEventMasterList(eventInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getEventDetails(ArrayList eventInfo)throws Throwable{
		
			if (eh == null) {
				doLookUp();
			}
			
			return eh.getEventDetails(eventInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	 
	public ArrayList getActiveGroupEventList(ArrayList eventInfo)throws Throwable{
		
			if (eh == null) {
				doLookUp();
			}
			
			return eh.getActiveGroupEventList(eventInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int addWAServiceProviderData(ArrayList waServiceProviderData)throws Throwable{
		
		if (eh == null) {
			doLookUp();
		}
		
		return eh.addWAServiceProviderData(waServiceProviderData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getWAServiceProviderData(String groupId)throws Throwable{
		
		if (eh == null) {
			doLookUp();
		}
		
		return eh.getWAServiceProviderData(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getWAProviderDetails(String waProviderId,String groupId)throws Throwable{
		
		if (eh == null) {
			doLookUp();
		}
		
		return eh.getWAProviderDetails(waProviderId, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int modifyWAServiceProvider(ArrayList waServiceProviderData)throws Throwable{
		
		if (eh == null) {
			doLookUp();
		}
		
		return eh.modifyWAServiceProvider(waServiceProviderData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getGroupWAProviderDetail(String groupId,String waProviderId,String countryCode)throws Throwable{
		
		if (eh == null) {
			doLookUp();
		}
		
		return eh.getGroupWAProviderDetail(groupId, waProviderId, countryCode, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getWAServiceProviderList(String groupId)throws Throwable{
		
		if (eh == null) {
			doLookUp();
		}
		
		return eh.getWAServiceProviderList(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int mapGroupWA(ArrayList grpWAInfo)throws Throwable{
		
		if (eh == null) {
			doLookUp();
		}
		
		return eh.mapGroupWA(grpWAInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getGroupWAProviderList(String groupId)throws Throwable{
		
		if (eh == null) {
			doLookUp();
		}
		
		return eh.getGroupWAProviderList(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int modifyGroupWAMap(ArrayList grpWAInfo)throws Throwable{
		
		if (eh == null) {
			doLookUp();
		}
		
		return eh.modifyGroupWAMap(grpWAInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	 public int saveDLRResponseData(ArrayList<String> waDLRDataList)throws Throwable{
			
			if (eh == null) {
				doLookUp();
			}
			
			return eh.saveDLRResponseData(waDLRDataList, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}

  public int sendHealthDaemonMailSMS(String groupId,String mailBody)throws Throwable{
		
		if (eh == null) {
			doLookUp();
		}
		
		return eh.sendHealthDaemonMailSMS(groupId, mailBody, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	// Business Methods for Controller

	/**
     * Used to print the String representation of this object.
     *
     */
	
	public String toString() { 

		return "EventController -- WEB Contoller.";
	}
	
}
