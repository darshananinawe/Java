package com.api.remitGuru.web.controller;

import java.util.ArrayList;

import javax.naming.Context;

import com.api.remitGuru.component.controller.AgencyHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;

public class AgencyController implements WebController {

	Context 		ctx  	= null;
	AgencyHandler	ah 	= null;	

	public void doLookUp() {

		if (ah == null) {
			
			try {
				//ctx = getContextObject(this);
				//ah = (AgencyHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				
				ah = HandlerBeanConfig.get(AgencyHandler.class);
			}
			catch(Throwable t) {
				
				Logger.log("Exception in doLookUp", "SwiftMasterController.java", "Controller", t, Logger.ERROR);
			}
		}
	}	

	// Business Methods for Controller

    /**
	 * This method provides functionality to select all rows from the table swiftMaster
	 * 
 	 */
	
	public int checkAgencyExists(String groupId, String agencyName) throws Throwable {     

		if (ah == null) {
			doLookUp();
		}
		return ah.checkAgencyExists(groupId, agencyName, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int createAgency(ArrayList formData) throws Throwable {     

		if (ah == null) {
			doLookUp();
		}
		return ah.createAgency(formData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getAgencyList(String groupId) {
		
		if (ah == null) {
			doLookUp();
		}
		return ah.getAgencyList(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getBranchList(String groupId, String agencyId, String isActive) {
		
		if (ah == null) {
			doLookUp();
		}
		return ah.getBranchList(groupId, agencyId, isActive, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
public ArrayList getAgencyDts(String groupId,String agencyId, String recordStatus,String isActive) {
		
		if (ah == null) {
			doLookUp();
		}
		return ah.getAgencyDts(groupId, agencyId,recordStatus, isActive, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
}
