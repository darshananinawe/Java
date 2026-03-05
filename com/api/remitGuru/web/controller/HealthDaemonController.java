package com.api.remitGuru.web.controller;

import java.util.ArrayList;

import javax.naming.Context;

import com.api.remitGuru.component.controller.HealthDaemonHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;

/**
*  Class Name:			HealthDaemonController

*  Class Description:	This class acts as a <b>Web Controller</b> for Group, forwards any request to SessionBean.

* Methods List:         

    public ArrayList getGroupList();	

*  Version:				5.00, 03-OCT-2025

*  Author:				Darshana Ninawe  
*  
*/

public class HealthDaemonController implements WebController {
	
	Context 		ctx  			= null;
	HealthDaemonHandler	hdh 		= null;	

	public void doLookUp() {

		if (hdh == null) {
			
			try {
				//ctx = getContextObject(this);
				//hdh = (HealthDaemonHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				hdh = HandlerBeanConfig.get(HealthDaemonHandler.class); // here class name should be handlername.class
			}
			catch(Throwable t) {
				
				Logger.log("Exception in doLookUp", "HealthDaemonController.java", "Controller", t, Logger.ERROR);
			}
		}
	}	
	
	// Business Methods for Controller

    /**
	 * This method provides functionality to select all rows from the table Group
	 * 
 	 */
	public ArrayList getHealthQueriesList(String groupId) throws Throwable {
			
		if (hdh == null) {
			doLookUp();
		}

		return hdh.getHealthQueriesList(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	 }
	
	public int getQueryDataList(String groupId, String strQuery) throws Throwable {
		
		if (hdh == null) {
			doLookUp();
		}

		return hdh.getQueryDataList(groupId,strQuery, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	 }
	 
	public int updateDaemonLastRunDate(String daemonId, int mailSendCount, String groupId) {
		
		if (hdh == null) {
			doLookUp();
		}

		return hdh.updateDaemonLastRunDate(daemonId,mailSendCount,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	 }

	// Business Methods for Controller

		/**
	     * Used to print the String representation of this object.
	     *
	     */
		public String toString() { 

			return "HealthDaemonController -- WEB Controller.";
		}
}
