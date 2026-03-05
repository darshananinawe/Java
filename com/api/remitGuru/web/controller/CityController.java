/*
 * @(#)CityController.java	07-June-2012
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

import com.api.remitGuru.component.controller.CityHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;

/**
*  Class Name:			CityController

*  Class Description:	This class acts as a <b>Web Controller</b> for City, forwards any request to SessionBean.

*  Methods List:   
*  
*   
						

*  Method Description:	

*  List of JSPs associated with this class:	secure/admin/addCityAction.jsp

*  Version:				1.00, 07-June-2012

*  Author:				Shankar  
*  
*/

public class CityController implements WebController {
	
	Context 	ctx  	= null;
	CityHandler	ch 		= null;	

	public void doLookUp() {

		if (ch == null) {
			
			try {
				//ctx = getContextObject(this);
				//ch = (CityHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				ch = HandlerBeanConfig.get(CityHandler.class);
			}
			catch(Throwable t) {
				Logger.log("Exception in doLookUp", "CityController", "Controller", t, Logger.ERROR);
			}
		}
	}	

	// Business Methods for Controller

    /**
	 * This method provides functionality to select all rows from the table activity_mst
	 * 
 	 */
	
	
	public int addCity(ArrayList cityInfo)throws Throwable {     

		if (ch == null) {
			doLookUp();
		}

		return ch.addCity(cityInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int checkCityExists(String countryCode,String state,String city, String groupId)throws Throwable {     

		if (ch == null) {
			doLookUp();
		}

		return ch.checkCityExists(countryCode,state,city,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getCityDetails(String countryCode,String state, String groupId)throws Throwable {     

		if (ch == null) {
			doLookUp();
		}

		return ch.getCityDetails(countryCode,state,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int modifyCity(ArrayList formData)throws Throwable {     

		if (ch == null) {
			doLookUp();
		}

		return ch.modifyCity(formData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getActiveCityDetails(String countryCode, String state, String groupId)throws Throwable {     

		if (ch == null) {
			doLookUp();
		}

		return ch.getActiveCityDetails(countryCode,state,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getCityCodeDetails(String countryCode, String city, String groupId)throws Throwable {     

		if (ch == null) {
			doLookUp();
		}

		return ch.getCityCodeDetails(countryCode,city,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	// Business Methods for Controller

	/**
     * Used to print the String representation of this object.
     *
     */
	public String toString() { 

		return "CityController -- WEB Contoller.";
	}
	
}
