package com.api.remitGuru.web.controller;

import javax.naming.Context;

import com.api.remitGuru.component.controller.StartOfDayHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;

/**
*  Class Name:			SODController

*  Class Description:	This class acts as a <b>Web Controller</b> for SOD, forwards any request to SessionBean.

*  Methods List:   
*  
*  public void proccessSOD();
*
*  Method Description:
*  
*/

public class StartOfDayController implements WebController {

	Context 		ctx  	= null;
	StartOfDayHandler sodH 	= null;
	
	public void doLookUp() {

		if (sodH == null) {
			
			try {
				//ctx = getContextObject(this);
				//sodH = (StartOfDayHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				sodH = HandlerBeanConfig.get(StartOfDayHandler.class);
			}
			catch(Throwable t) {
				
				Logger.log("Exception in doLookUp", "StartOfDayController.java", "StartOfDayController", t, Logger.ERROR);
			}
		}
	}
	
	public void proccessSOD() throws Throwable {
		
		if (sodH == null) {
			doLookUp();
		}

		sodH.proccessSOD(new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public static void main(String []args)
	{
		String methodName = "";
		String allowdMethod = "proccessSOD";

		if(args != null && args.length > 0)
		{
			try
			{
				methodName = (args[0] == null ?"" : args[0]);
				if(allowdMethod.equals(methodName))
				{
					StartOfDayController sod = new StartOfDayController();
					sod.proccessSOD();
				}
			}
			catch(Throwable t)
			{
				Logger.log("Some error occured while creating input param : "+t, "StartOfDayController.java", "StartOfDayController", t, Logger.CRITICAL);
			}
		}
	}
	
	/**
     * Used to print the String representation of this object.
     *
     */
	public String toString() { 

		return "StartOfDayController -- WEB Contoller.";
	}
	
}
