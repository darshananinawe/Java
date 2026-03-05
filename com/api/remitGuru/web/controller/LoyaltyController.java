package com.api.remitGuru.web.controller;

import java.util.ArrayList;

import javax.naming.Context;

import com.api.remitGuru.component.controller.LoyaltyHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;

public class LoyaltyController implements WebController {
	Context ctx  = null;
	LoyaltyHandler ly = null;	

	public void doLookUp() {

		if (ly == null) {
			
			try {
				//ctx = getContextObject(this);
				//ly = (LoyaltyHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				ly = HandlerBeanConfig.get(LoyaltyHandler.class); // here class name should be handlername.class
			}
			catch(Throwable t) {
				
				Logger.log("Exception in doLookUp", "LoyaltyController.java", "LoyaltyController", t, Logger.ERROR);
			}
		}
	}
	
	// Business Methods for Controller
	

	public int addTxnLoyaltyDtls(ArrayList loyaltyDtls) {
		if (ly == null) {
			doLookUp();
		}
	
		return ly.addTxnLoyaltyDtls(loyaltyDtls, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getLoyaltyType(String groupId,String loginId,String userId) {
		if (ly == null) {
			doLookUp();
		}
	
		return ly.getLoyaltyType(groupId, loginId, userId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getDetailsRewards(String groupId,String userId) {
		if (ly == null) {
			doLookUp();
		}
	
		return ly.getDetailsRewards(groupId, userId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	

	public ArrayList getTotalBalancePoints(String groupId,String userId) {
		
		if (ly == null) {
			doLookUp();
		}
	
		return ly.getTotalBalancePoints(groupId, userId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public String getCategeryWiseLoyalyValues(ArrayList valueData) {
		
		if (ly == null) {
			doLookUp();
		}
	
		return ly.getCategeryWiseLoyalyValues(valueData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
}
