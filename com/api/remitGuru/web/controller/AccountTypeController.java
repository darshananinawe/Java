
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

import com.api.remitGuru.component.controller.AccountTypeHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;

/**
*  Class Name:			AccountTypeController

*  Class Description:	This class acts as a <b>Web Controller</b> for Account, forwards any request to SessionBean.

*  Methods List:   
*  
*   
	public int getAccountTypeFromConstCode(String groupId, String constCode);
	

*  
*/
public class AccountTypeController implements WebController {
	
	
	Context 		ctx  			= null;
	AccountTypeHandler	gph 		= null;	

	public void doLookUp() {

		if (gph == null) {
			
			try {
				//ctx = getContextObject(this);
				//gph = (AccountTypeHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				gph = HandlerBeanConfig.get(AccountTypeHandler.class); 
			}
			catch(Throwable t) {
				
				Logger.log("Exception in doLookUp", "AccountTypeController.java", "Controller", t, Logger.ERROR);
			}
		}
	}	

	// Business Methods for Controller
	
	public ArrayList getAccountTypeFromConstCode(String groupId, String constCode,String subConstCode)throws Throwable {     

		if (gph == null) {
			doLookUp();
		}
	
		return gph.getAccountTypeFromConstCode(groupId,constCode,subConstCode, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getBeneStatusCode(String groupId, String statusCode)throws Throwable {     

		if (gph == null) {
			doLookUp();
		}
	
		return gph.getBeneStatusCode(groupId,statusCode, new EJBThreadUtil().getThreadRequestAttributesAsMap());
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