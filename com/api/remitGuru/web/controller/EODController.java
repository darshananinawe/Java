package com.api.remitGuru.web.controller;

import javax.naming.Context;

import com.api.remitGuru.component.controller.EODHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;

/**
*  Class Name:			EODController

*  Class Description:	This class acts as a <b>Web Controller</b> for EOD, forwards any request to SessionBean.

*  Methods List:   
*  
*  public void proccessEOD();
*
*  Method Description:
*  
*/

public class EODController implements WebController {
	
	Context 		ctx  	= null;
	EODHandler		eodh	= null;
	
	public void doLookUp() {

		if (eodh == null) {
			
			try {
				//ctx = getContextObject(this);
				//eodh = (EODHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				eodh = HandlerBeanConfig.get(EODHandler.class); // here class name should be handlername.class
			}
			catch(Throwable t) {
				Logger.log("Exception in doLookUp", "EODController.java", "EODController", t, Logger.ERROR);
			}
		}
	}
	
	public void proccessEOD() throws Throwable {
		
		if (eodh == null) {
			doLookUp();
		}

		eodh.proccessEOD(new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int FERProgramCodeUpdate(String groupId, String rgtn) throws Throwable {
		
		if (eodh == null) {
			doLookUp();
		}

		return eodh.FERProgramCodeUpdate(groupId, rgtn, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int FERProgramCodeUpdate_hourly(String groupId, String rgtn) throws Throwable {
		
		if (eodh == null) {
			doLookUp();
		}

		return eodh.FERProgramCodeUpdate_hourly(groupId, rgtn, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int deadTansactionBox(String groupId) throws Throwable {
		
		if (eodh == null) {
			doLookUp();
		}

		return eodh.deadTansactionBox(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int deadTansactionBox_minutesDuration(String groupId) throws Throwable {
		
		if (eodh == null) {
			doLookUp();
		}

		return eodh.deadTansactionBox_minutesDuration(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int deactivateUserExchangeRateAlert(String groupId) throws Throwable {
		if (eodh == null) {
			doLookUp();
		}

		return eodh.deactivateUserExchangeRateAlert(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public static void main(String []args)
	{
		String methodName = "";
		String allowdMethod = "proccessEOD";

		if(args != null && args.length > 0)
		{
			try
			{
				methodName = (args[0] == null ?"" : args[0]);
				if(allowdMethod.equals(methodName))
				{
					EODController sod = new EODController();
					sod.proccessEOD();
				}
			}
			catch(Throwable t)
			{
				Logger.log("Some error occured while creating input param : "+t, "EODController.java", "EODController", t, Logger.CRITICAL);
			}
		}
	}
	
	/**
     * Used to print the String representation of this object.
     *
     */
	public String toString() { 

		return "EODController -- WEB Contoller.";
	}

}
