/*
 * @(#)SendModeController.java	29-Mar-2012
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

import com.api.remitGuru.component.controller.SendModeHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;

/**
*  Class Name:			SendModeController

*  Class Description:	This class acts as a <b>Web Controller</b> for SendMode, forwards any request to SessionBean.

*  Methods List:        
*  

    public int addSendMode(ArrayList sendModeInfo);
	
	public int checkSendModeExists(String sendModeCode);
	
	public ArrayList getActiveSendModeList();
	
	public ArrayList getSendModeDetails(String sendModeCode);
	
	public int modifySendMode(ArrayList formData);
	
	public int addCountryCurrencySendMode(ArrayList countryCurrencyInfo);
	
	public int checkCountryCurrencySendModeExists(String countryCode, String currencyCode, String sendModeCode);
	
	public ArrayList getCountryCurrencySendModeList();
	
	public ArrayList getCountryCurrencySendMode();
	
	public int modifyGroupCountryCurrencySendMode(ArrayList grpCtryCurrencyInfo);
	
	public int mapGroupCountryCurrencySendMode(ArrayList grpCntCurData);
	
	public int checkGroupCountryCurrencySendModeExists(String groupId, String countryCode, String currencyCode, String sendModeCode);
	
	public ArrayList getGroupCountryCurrencySendModeList(String groupId);
	
	public ArrayList getGroupCountryCurrencySendModeList(String groupId, String countryCode);
	
	public ArrayList getGroupCountryCurrencySendModeDtl(String groupId, String countryCode, String currencyCode, String sendModeCode);
	
	public ArrayList getGroupCountryCurrencySendMode(String groupId, String countryCode);

	public ArrayList getCorrBankGroupCountryCurrencySendModeList(String groupId,String bankId);

*  Method Description:	

*  List of JSPs associated with this class:	secure/admin/addSendModeAction.jsp

*  Version:				1.00, 29-Mar-2012

*  Author:				shankar  
*  
*/
public class SendModeController implements WebController {
	
	Context 		ctx  	= null;
	SendModeHandler	sh 		= null;	

	public void doLookUp() {

		if (sh == null) {
			
			try {
				//ctx = getContextObject(this);
				//sh = (SendModeHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				sh = HandlerBeanConfig.get(SendModeHandler.class);
			}
			catch(Throwable t) {
				
				Logger.log("Exception in doLookUp", "SendModeController.java", "Controller", t, Logger.ERROR);
			}
		}
	}	

	// Business Methods for Controller

    /**
	 * This method provides functionality to select all rows from the table SendMode
	 * 
 	 */
	
	public int addSendMode(ArrayList sendModeInfo) throws Throwable{
		
		if (sh == null) {
			doLookUp();
		}

		return sh.addSendMode(sendModeInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int checkSendModeExists(String sendModeCode, String groupId) throws Throwable{
		
		if (sh == null) {
			doLookUp();
		}

		return sh.checkSendModeExists(sendModeCode,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());	
	}
	
	public ArrayList getActiveSendModeList(String groupId) throws Throwable{
		
		if (sh == null) {
			doLookUp();
		}

		return sh.getActiveSendModeList(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getSendModeDetails(String sendModeCode, String groupId) throws Throwable{
		
		if (sh == null) {
			doLookUp();
		}

		return sh.getSendModeDetails(sendModeCode,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int modifySendMode(ArrayList formData) throws Throwable{
		
		if (sh == null) {
			doLookUp();
		}

		return sh.modifySendMode(formData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int addCountryCurrencySendMode(ArrayList countryCurrencyInfo)throws Throwable{
		
		if (sh == null) {
			doLookUp();
		}

		return sh.addCountryCurrencySendMode(countryCurrencyInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int checkCountryCurrencySendModeExists(String countryCode, String currencyCode, String sendModeCode, String groupId)throws Throwable{
		
		if (sh == null) {
			doLookUp();
		}

		return sh.checkCountryCurrencySendModeExists(countryCode,currencyCode,sendModeCode,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		
	}
	
	public ArrayList getCountryCurrencySendModeList(String groupId)throws Throwable{
		
		if (sh == null) {
			doLookUp();
		}

		return sh.getCountryCurrencySendModeList(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getCountryCurrencySendMode(String groupId)throws Throwable{
		
		if (sh == null) {
			doLookUp();
		}

		return sh.getCountryCurrencySendMode(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int modifyGroupCountryCurrencySendMode(ArrayList grpCtryCurrencyInfo)throws Throwable{
		
		if (sh == null) {
			doLookUp();
		}

		return sh.modifyGroupCountryCurrencySendMode(grpCtryCurrencyInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int mapGroupCountryCurrencySendMode(ArrayList grpCntCurData)throws Throwable{
		
		if (sh == null) {
			doLookUp();
		}

		return sh.mapGroupCountryCurrencySendMode(grpCntCurData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int checkGroupCountryCurrencySendModeExists(String groupId, String countryCode, String currencyCode, String sendModeCode)throws Throwable{
		
		if (sh == null) {
			doLookUp();
		}

		return sh.checkGroupCountryCurrencySendModeExists(groupId, countryCode, currencyCode, sendModeCode, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getGroupCountryCurrencySendModeList(String groupId)throws Throwable{
		
		if (sh == null) {
			doLookUp();
		}

		return sh.getGroupCountryCurrencySendModeList(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getGroupCountryCurrencySendModeList(String groupId, String countryCode)throws Throwable{
		
		if (sh == null) {
			doLookUp();
		}

		return sh.getGroupCountryCurrencySendModeList(groupId, countryCode, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getGroupCountryCurrencySendModeDtl(String groupId, String countryCode, String currencyCode, String sendModeCode)throws Throwable{
		
		if (sh == null) {
			doLookUp();
		}

		return sh.getGroupCountryCurrencySendModeDtl(groupId, countryCode, currencyCode, sendModeCode, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getGroupCountryCurrencySendMode(String groupId, String countryCode)throws Throwable{
		
		if (sh == null) {
			doLookUp();
		}

		return sh.getGroupCountryCurrencySendMode(groupId, countryCode, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getCorrBankGroupCountryCurrencySendModeList(String groupId,String bankId)throws Throwable{
		if (sh == null) {
			doLookUp();
		}

		return sh.getCorrBankGroupCountryCurrencySendModeList(groupId, bankId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getGroupSendModeProgramNameList(String groupId, String countryCode,String sendModeCode,String programCode)throws Throwable{
		if (sh == null) {
			doLookUp();
		}

		return sh.getGroupSendModeProgramNameList(groupId,countryCode,sendModeCode,programCode, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getSendModeProgramCodeList(ArrayList sendData)throws Throwable{
		if (sh == null) {
			doLookUp();
		}

		return sh.getSendModeProgramCodeList(sendData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	// Business Methods for Controller

	/**
     * Used to print the String representation of this object.
     *
     */
	public String toString() { 

		return "SendModeController -- WEB Contoller.";
	}	
}
