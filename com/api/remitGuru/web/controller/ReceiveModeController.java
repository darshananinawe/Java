/*
 * @(#)ReceiveModeController.java	29-Mar-2012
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

import com.api.remitGuru.component.controller.ReceiveModeHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;

/**
*  Class Name:			ReceiveModeController

*  Class Description:	This class acts as a <b>Web Controller</b> for ReceiveMode, forwards any request to SessionBean.

*  Methods List:         
 
 
    public int addReceiveMode(ArrayList receiveModeInfo);
	
	public int checkReceiveModeExists(String receiveModeCode);
	
	public ArrayList getReceiveModeDetails(String receiveModeCode);
	
	public int modifyReceiveMode(ArrayList formData);
	
	public ArrayList getReceiveModeList();
	
	public int addCountryCurrencyReceiveMode(ArrayList countryCurrencyInfo);
	
	public int checkCountryCurrencyReceiveModeExists(String countryCode, String currencyCode, String receiveModeCode);
	
	public ArrayList getCountryCurrencyReceiveModeList();
	
	public ArrayList getGroupCountryCurrencyReceiveModeList(String groupId);
	
	public int mapGroupCountryCurrencyReceiveMode(ArrayList grpCntCurData);
	
	public int checkGroupCountryCurrencyReceiveModeExists(String groupId, String countryCode, String currencyCode,String receiveModeCode);
	
	public int modifyGroupCountryCurrencyReceiveMode(ArrayList grpCtryCurrencyInfo);
	
	public ArrayList getGroupCountryCurrencyReceiveMode(String groupId,String countryCode);
	
	public ArrayList getGroupCountryCurrencyReceiveModeDtl(String groupId ,String countryCode ,String currencyCode ,String receiveModeCode);
	
*  Method Description:	

*  List of JSPs associated with this class:	secure/admin/addReceiveModeAction.jsp

*  Version:				1.00, 29-Mar-2012

*  Author:				shankar  
*  
*/

public class ReceiveModeController implements WebController {
	
	Context 		    ctx  	= null;
	ReceiveModeHandler	rh 		= null;	

	public void doLookUp() {

		if (rh == null) {
			
			try {
				//ctx = getContextObject(this);
				//rh = (ReceiveModeHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				rh = HandlerBeanConfig.get(ReceiveModeHandler.class);
			}
			catch(Throwable t) {
				
				Logger.log("Exception in doLookUp", "ReceiveModeController.java", "Controller", t, Logger.ERROR);
			}
		}
	}	

	// Business Methods for Controller

    /**
	 * This method provides functionality to select all rows from the table ReceiveMode
	 * 
 	 */
	
	public int addReceiveMode(ArrayList receiveModeInfo) throws Throwable{
		
		if (rh == null) {
			doLookUp();
		}

		return rh.addReceiveMode(receiveModeInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int checkReceiveModeExists(String receiveModeCode, String groupId) throws Throwable{
		
		if (rh == null) {
			doLookUp();
		}

		return rh.checkReceiveModeExists(receiveModeCode,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getReceiveModeDetails(String receiveModeCode, String groupId) throws Throwable{
		
		if (rh == null) {
			doLookUp();
		}

		return rh.getReceiveModeDetails(receiveModeCode,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int modifyReceiveMode(ArrayList formData) throws Throwable{
		
		if (rh == null) {
			doLookUp();
		}

		return rh.modifyReceiveMode(formData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getReceiveModeList(String groupId) throws Throwable{
		
		if (rh == null) {
			doLookUp();
		}

		return rh.getReceiveModeList(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int addCountryCurrencyReceiveMode(ArrayList countryCurrencyInfo) throws Throwable{
		
		if (rh == null) {
			doLookUp();
		}

		return rh.addCountryCurrencyReceiveMode(countryCurrencyInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int checkCountryCurrencyReceiveModeExists(String countryCode, String currencyCode, String receiveModeCode,String groupId) throws Throwable{
		
		if (rh == null) {
			doLookUp();
		}

		return rh.checkCountryCurrencyReceiveModeExists(countryCode, currencyCode, receiveModeCode,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getCountryCurrencyReceiveModeList(String groupId) throws Throwable{
		
		if (rh == null) {
			doLookUp();
		}

		return rh.getCountryCurrencyReceiveModeList(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getGroupCountryCurrencyReceiveModeList(String groupId) throws Throwable{
		
		if (rh == null) {
			doLookUp();
		}

		return rh.getGroupCountryCurrencyReceiveModeList(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int mapGroupCountryCurrencyReceiveMode(ArrayList grpCntCurData) throws Throwable{
		
		if (rh == null) {
			doLookUp();
		}

		return rh.mapGroupCountryCurrencyReceiveMode(grpCntCurData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int checkGroupCountryCurrencyReceiveModeExists(String groupId, String countryCode, String currencyCode,String receiveModeCode) throws Throwable{
		
		if (rh == null) {
			doLookUp();
		}

		return rh.checkGroupCountryCurrencyReceiveModeExists(groupId, countryCode, currencyCode, receiveModeCode, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getGroupCountryCurrencyReceiveModeList(String groupId, String recvCountryCode)throws Throwable{
		
		if (rh == null) {
			doLookUp();
		}

		return rh.getGroupCountryCurrencyReceiveModeList(groupId,recvCountryCode, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getGroupCountryCurrencyReceiveModeList(ArrayList countryData)throws Throwable{
		
		if (rh == null) {
			doLookUp();
		}

		return rh.getGroupCountryCurrencyReceiveModeList(countryData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getWalletMasterDataList(ArrayList countryData)throws Throwable{
		
		if (rh == null) {
			doLookUp();
		}

		return rh.getWalletMasterDataList(countryData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int modifyGroupCountryCurrencyReceiveMode(ArrayList grpCtryCurrencyInfo)throws Throwable{
		
		if (rh == null) {
			doLookUp();
		}

		return rh.modifyGroupCountryCurrencyReceiveMode(grpCtryCurrencyInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getGroupCountryCurrencyReceiveMode(String groupId,String countryCode)throws Throwable{
		
		if (rh == null) {
			doLookUp();
		}

		return rh.getGroupCountryCurrencyReceiveMode(groupId,countryCode, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getGroupCountryCurrencyReceiveModeDtl(String groupId ,String countryCode ,String currencyCode ,String receiveModeCode) throws Throwable{
		
		if (rh == null) {
			doLookUp();
		}

		return rh.getGroupCountryCurrencyReceiveModeDtl(groupId, countryCode, currencyCode, receiveModeCode, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getGroupCountryCurrencyTransactionType(ArrayList countryData)throws Throwable{
		
		if (rh == null) {
			doLookUp();
		}

		return rh.getGroupCountryCurrencyTransactionType(countryData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	

	// Business Methods for Controller

	/**
     * Used to print the String representation of this object.
     *
     */
	public String toString() { 

		return "ReceiveModeController -- WEB Controller.";
	}
}
