package com.api.remitGuru.web.controller;

import java.util.ArrayList;

import javax.naming.Context;

import com.api.remitGuru.component.controller.ProcessingPartnerHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;

public class ProcessingPartnerController implements WebController{
	
	Context 				ctx  	= null;
	ProcessingPartnerHandler	mph 	= null;	

	public void doLookUp() {

		if (mph == null) {
			
			try {
				//ctx = getContextObject(this);
				//mph = (ProcessingPartnerHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				mph = HandlerBeanConfig.get(ProcessingPartnerHandler.class);
			}
			catch(Throwable t) {
				
				Logger.log("Exception in doLookUp", "MerchantPaymentController.java", "Controller", t, Logger.ERROR);
			}
		}
	}
	
	// Business Methods for Controller
	
		public ArrayList getCntCurProcessingPartnerDtls(ArrayList alReq)throws Throwable{
			
			if (mph == null) {
				doLookUp();
			}

			return mph.getCntCurProcessingPartnerDtls(alReq, new EJBThreadUtil().getThreadRequestAttributesAsMap());		
		}
		
		public String getProcPartnerFromRGTN(String groupId,String rgtn)throws Throwable{
			
			if (mph == null) {
				doLookUp();
			}

			return mph.getProcPartnerFromRGTN(groupId,rgtn, new EJBThreadUtil().getThreadRequestAttributesAsMap());		
		}
		
		public ArrayList getMapErrorCodeFromProcPartnerError(ArrayList alReq)throws Throwable{
			
			if (mph == null) {
				doLookUp();
			}

			return mph.getMapErrorCodeFromProcPartnerError(alReq, new EJBThreadUtil().getThreadRequestAttributesAsMap());		
		}
		
		public ArrayList<String[]> getErrorCodeMapDetails(String groupId, String procPartner, String errorCode, String errorDesc) 
		{
			if (mph == null) {
				doLookUp();
			}
			
			return mph.getErrorCodeMapDetails(groupId , procPartner , errorCode , errorDesc, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
       
		public ArrayList getAllProcessingPartnerRate(ArrayList alReq)throws Throwable{
			
			if (mph == null) {
				doLookUp();
			}

			return mph.getAllProcessingPartnerRate(alReq, new EJBThreadUtil().getThreadRequestAttributesAsMap());		
		}
}
