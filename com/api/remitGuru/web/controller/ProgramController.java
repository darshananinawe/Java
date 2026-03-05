/*
 * @(#)ProgramController.java	22-May-2012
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

import com.api.remitGuru.component.controller.ProgramHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;

/**
*  Class Name:			ProgramController

*  Class Description:	This class acts as a <b>Web Controller</b> for Program, forwards any request to SessionBean.

*  Methods List: 
  
  
    public int addProgram(ArrayList programInfo);
	
	public int checkProgramExists(String programCode);
	
	public ArrayList getProgramList();
	
	public ArrayList getProgramDetails(String programCode);
	
	public int modifyProgram(ArrayList formData);
	
	public int addCountryCurrencySendModeProgram(ArrayList countryCurrencyInfo);
	
	public int checkCountryCurrencySendModeProgramExists(String countryCode, String currencyCode, String sendModeCode, String programCode);
	
	public ArrayList getCountryCurrencySendModeProgramList();
	
	public int mapGroupCountryCurrencySendModeProgram(ArrayList grpCntCurData);
	
	public int checkGroupCountryCurrencySendModeProgramExists(String groupId, String countryCode, String currencyCode, String sendModeCode, String programCode);
	
	public ArrayList getGroupCountryCurrencySendModeProgramList(String groupId);
	
	public int modifyGroupCountryCurrencySendModeProgram(ArrayList grpCtryCurrencyInfo);
	      

*  Method Description:	

*  List of JSPs associated with this class:	secure/admin/addProgramAction.jsp

*  Version:				1.00, 22-May-2012

*  Author:				shankar  
*  
*/

public class ProgramController implements WebController {
	
	Context 		   ctx  	= null;
	ProgramHandler	   ph 		= null;	

	public void doLookUp() {

		if (ph == null) {
			
			try {
				//ctx = getContextObject(this);
				//ph = (ProgramHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				ph = HandlerBeanConfig.get(ProgramHandler.class); 
			}
			catch(Throwable t) {
				
				Logger.log("Exception in doLookUp", "ProgramController.java", "Controller", t, Logger.ERROR);
			}
		}
	}	

	// Business Methods for Controller

    /**
	 * This method provides functionality to select all rows from the table Program
	 * 
 	 */
	
	public int addProgram(ArrayList programInfo)throws Throwable {     

		if (ph == null) {
			doLookUp();
		}

		return ph.addProgram(programInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int checkProgramExists(String programCode, String groupId)throws Throwable {     

		if (ph == null) {
			doLookUp();
		}

		return ph.checkProgramExists(programCode,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getProgramList(String groupId)throws Throwable {     

		if (ph == null) {
			doLookUp();
		}

		return ph.getProgramList(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getProgramDetails(String programCode, String groupId)throws Throwable {     

		if (ph == null) {
			doLookUp();
		}

		return ph.getProgramDetails(programCode,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int modifyProgram(ArrayList formData)throws Throwable {     

		if (ph == null) {
			doLookUp();
		}

		return ph.modifyProgram(formData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int addCountryCurrencySendModeProgram(ArrayList countryCurrencyInfo)throws Throwable {     

		if (ph == null) {
			doLookUp();
		}

		return ph.addCountryCurrencySendModeProgram(countryCurrencyInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int checkCountryCurrencySendModeProgramExists(String countryCode, String currencyCode, String sendModeCode, String programCode, String groupId)throws Throwable {     

		if (ph == null) {
			doLookUp();
		}

		return ph.checkCountryCurrencySendModeProgramExists(countryCode,currencyCode,sendModeCode,programCode,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getCountryCurrencySendModeProgramList(String groupId)throws Throwable {     

		if (ph == null) {
			doLookUp();
		}

		return ph.getCountryCurrencySendModeProgramList(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int mapGroupCountryCurrencySendModeProgram(ArrayList grpCntCurData)throws Throwable {     

		if (ph == null) {
			doLookUp();
		}

		return ph.mapGroupCountryCurrencySendModeProgram(grpCntCurData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int checkGroupCountryCurrencySendModeProgramExists(String groupId, String countryCode, String currencyCode, String sendModeCode, String programCode)throws Throwable {     

		if (ph == null) {
			doLookUp();
		}

		return ph.checkGroupCountryCurrencySendModeProgramExists(groupId,countryCode,currencyCode,sendModeCode,programCode, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int modifyGroupCountryCurrencySendModeProgram(ArrayList grpCtryCurrencyInfo)throws Throwable {     

		if (ph == null) {
			doLookUp();
		}

		return ph.modifyGroupCountryCurrencySendModeProgram(grpCtryCurrencyInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getGroupCountryCurrencySendModeProgramList(String groupId)throws Throwable {     

		if (ph == null) {
			doLookUp();
		}

		return ph.getGroupCountryCurrencySendModeProgramList(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	 public ArrayList getGroupCountryCurrencySendModeProgramList(String groupId, String countryCode)throws Throwable {     

		if (ph == null) {
			doLookUp();
		}

		return ph.getGroupCountryCurrencySendModeProgramList(groupId, countryCode, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	 
	
	 public ArrayList getGroupCountryCurrencySendModeProgramList(String groupId, String countryCode, String channelId)throws Throwable {     

		if (ph == null) {
			doLookUp();
		}

		return ph.getGroupCountryCurrencySendModeProgramList(groupId, countryCode, channelId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	 
	 public ArrayList getGroupCountryCurrencySendModeProgram(String groupId, String countryCode)throws Throwable {     

			if (ph == null) {
				doLookUp();
			}

			return ph.getGroupCountryCurrencySendModeProgram(groupId, countryCode, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
	 
	 public ArrayList getGroupCountryCurrencySendModeProgramChannelList( String groupId,String countryCode, String channelId)throws Throwable {     

			if (ph == null) {
				doLookUp();
			}

			return ph.getGroupCountryCurrencySendModeProgramChannelList(groupId,countryCode,channelId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
	

	// Business Methods for Controller

	/**
     * Used to print the String representation of this object.
     *
     */
	public String toString() { 

		return "ProgramController -- WEB Controller.";
	}
	
}
