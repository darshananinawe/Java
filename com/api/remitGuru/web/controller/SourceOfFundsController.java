package com.api.remitGuru.web.controller;

import java.util.ArrayList;

import javax.naming.Context;

import com.api.remitGuru.component.controller.SourceOfFundsHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;

public class SourceOfFundsController implements WebController {

	Context 				ctx  	= null;
	SourceOfFundsHandler	sh 		= null;	

	public void doLookUp() {

		if (sh == null) {
			
			try {
				//ctx = getContextObject(this);
				//sh = (SourceOfFundsHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				sh = HandlerBeanConfig.get(SourceOfFundsHandler.class);
			}
			catch(Throwable t) {
				
				Logger.log("Exception in doLookUp", "SourceOfFundsController.java", "Controller", t, Logger.ERROR);
			}
		}
	}
	
	public int addSourceOfFunds(ArrayList srcFundsData) {
		
		if (sh == null) {
			doLookUp();
		}
		
		return sh.addSourceOfFunds(srcFundsData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int modifySourceOfFunds(ArrayList srcFundsData) {
		
		if (sh == null) {
			doLookUp();
		}
		
		return sh.modifySourceOfFunds(srcFundsData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getSourceOfFundsList(String groupId)throws Throwable {     

		if (sh == null) {
			doLookUp();
		}
	
		return sh.getSourceOfFundsList(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getGroupSourceOfFundsList(String groupId, String keyword)throws Throwable {     

		if (sh == null) {
			doLookUp();
		}
	
		return sh.getGroupSourceOfFundsList(groupId, keyword, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
}
