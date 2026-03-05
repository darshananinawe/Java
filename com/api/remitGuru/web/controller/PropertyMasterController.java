/*
 * @(#)PropertyMasterController.java	03-July-2025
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

import com.api.remitGuru.component.controller.PropertyMasterHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;
/**
*  Class Name:			PropertyMasterController

*  Class Description:	This class acts as a <b>Web Controller</b> for City, forwards any request to SessionBean.

*  Methods List:   
*  
*   
						

*  Method Description:	

*  List of JSPs associated with this class:	secure/admin/PropertyManageAction.jsp

*  Version:				1.00, 03-July-2025

*  Author:				Darshana Ninawe  
*  
*/

public class PropertyMasterController implements WebController {
	
	Context 	ctx  	= null;
	PropertyMasterHandler	ph 		= null;	

	public void doLookUp() {

		if (ph == null) {
			
			try {
				//ctx = getContextObject(this);
				//ph = (PropertyMasterHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				ph = HandlerBeanConfig.get(PropertyMasterHandler.class);
			}
			catch(Throwable t) {
				Logger.log("Exception in doLookUp", "PropertyMasterController", "PropertyMasterController", t, Logger.ERROR);
			}
		}
	}	

	// Business Methods for Controller

    /**
	 * This method provides functionality to select all rows from the table activity_mst
	 * 
 	 */

	public int addPropertyDtls(ArrayList propData)throws Throwable {     

		if (ph == null) {
			doLookUp();
		}

		return ph.addPropertyDtls(propData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int modifyPropertyDtls(ArrayList propData)throws Throwable {     

		if (ph == null) {
			doLookUp();
		}

		return ph.modifyPropertyDtls(propData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	// Business Methods for Controller

	/**
     * Used to print the String representation of this object.
     *
     */
	public String toString() { 

		return "PropertyMasterController -- WEB Contoller.";
	}
}
