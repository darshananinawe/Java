/*
 * @(#)ReferralController.java	12-July-2012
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

import com.api.remitGuru.component.controller.ReferralHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;

/**
*  Class Name:			ReferralController

*  Class Description:	This class acts as a <b>Web Controller</b> for Referral, forwards any request to SessionBean.

*  Methods List:   
*  
*   public ArrayList updateReferralDetails(String referralId,String groupId);
	
	public ArrayList getCreditPoints(ArrayList referralData);
	
	public ArrayList getReferralDetails(String refId,String emailId,String groupId);
	
	public ArrayList getReferralDetails(String referralId,String groupId);
	
	public ArrayList createReferrerStatement(ArrayList referrerInfo);
	
	public ArrayList getStmt(String groupId, String loginId);
	
	public int createReferral(ArrayList referralInfo);
	
	public int addReferralCreditPoints(ArrayList ReferralPoints);
	
	public ArrayList getReferralCreditPointsDetails(String groupId,String currencyCode,String eventType);
	
	public int modfifyReferralCreditPoints(ArrayList ReferralCreditPoints);
	
	public ArrayList referFriendPopDetails(String groupId, String loginId);

	public ArrayList getRORBalance(String loginId,String groupId);
	
	public ArrayList getReferralDetailsList(String referralId, String groupId);

	public int createReferralReg(ArrayList referralInfo);
	
						
*  Method Description:	

*  List of JSPs associated with this class:	secure/admin/.jsp

*  Version:				1.00, 12-July-2012

*  Author:				Shankar  
*  
*/

public class ReferralController implements WebController {
	
	
	Context 		ctx  	= null;
	ReferralHandler	rh 		= null;	

	public void doLookUp() {

		if (rh == null) {
			
			try {
				//ctx = getContextObject(this);
				//rh = (ReferralHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				rh = HandlerBeanConfig.get(ReferralHandler.class);
			}
			catch(Throwable t) {
				
				Logger.log("Exception in doLookUp", "ReferralController.java", "Controller", t, Logger.ERROR);
			}
		}
	}	

	// Business Methods for Controller

    /**
	 * This method provides functionality to select all rows from the table activity_mst
	 * 
 	 */
	
	public ArrayList updateReferralDetails(String referralId,String groupId)throws Throwable {     

		if (rh == null) {
			doLookUp();
		}

		return rh.updateReferralDetails(referralId,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getCreditPoints(ArrayList referralData)throws Throwable {     

		if (rh == null) {
			doLookUp();
		}

		return rh.getCreditPoints(referralData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getReferralDetails(String refId,String emailId,String groupId)throws Throwable {     

		if (rh == null) {
			doLookUp();
		}

		return rh.getReferralDetails(refId,emailId,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getReferralDetails(String referralId,String groupId)throws Throwable {     

		if (rh == null) {
			doLookUp();
		}

		return rh.getReferralDetails(referralId,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList createReferrerStatement(ArrayList referrerInfo)throws Throwable {     

		if (rh == null) {
			doLookUp();
		}

		return rh.createReferrerStatement(referrerInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getStmt(String groupId, String loginId)throws Throwable {     

		if (rh == null) {
			doLookUp();
		}

		return rh.getStmt(groupId,loginId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getUserRefEarnlists(ArrayList earnData)throws Throwable {     

		if (rh == null) {
			doLookUp();
		}

		return rh.getUserRefEarnlists(earnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
		
	public int createReferral(ArrayList referralInfo)throws Throwable {     

		if (rh == null) {
			doLookUp();
		}

		return rh.createReferral(referralInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int addReferralCreditPoints(ArrayList ReferralPoints)throws Throwable {     

		if (rh == null) {
			doLookUp();
		}

		return rh.addReferralCreditPoints(ReferralPoints, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getReferralCreditPointsDetails(String groupId,String currencyCode,String eventType,String sendCountryCode, String sendCurrencyCode, String recvCountryCode)throws Throwable {     

		if (rh == null) {
			doLookUp();
		}

		return rh.getReferralCreditPointsDetails(groupId,currencyCode,eventType,sendCountryCode,sendCurrencyCode,recvCountryCode, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int modfifyReferralCreditPoints(ArrayList ReferralCreditPoints)throws Throwable {     

		if (rh == null) {
			doLookUp();
		}

		return rh.modfifyReferralCreditPoints(ReferralCreditPoints, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList referFriendPopDetails(String groupId, String loginId,String rgtn)throws Throwable {     

		if (rh == null) {
			doLookUp();
		}

		return rh.referFriendPopDetails(groupId,loginId,rgtn, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getReferralPassbook(String groupId, String loginId) throws Throwable {     

		if (rh == null) {
			doLookUp();
		}

		return rh.getReferralPassbook(groupId,loginId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public boolean checkIsReferral(ArrayList userInfo)throws Throwable {     

		if (rh == null) {
			doLookUp();
		}

		return rh.checkIsReferral(userInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getReferralList(ArrayList referralDataParam) throws Throwable{
		
		if (rh == null) {
			doLookUp();
		}

		return rh.getReferralList(referralDataParam, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getRORBalance(String loginId,String groupId) throws Throwable {

		if (rh == null) {
			doLookUp();
		}
		return rh.getRORBalance(loginId, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getReferralDetailsList(String referralId, String groupId) throws Throwable {
		
		if (rh == null) {
			doLookUp();
		}
		 return rh.getReferralDetailsList(referralId, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int createReferralReg(ArrayList referralInfo)throws Throwable {     

		if (rh == null) {
			doLookUp();
		}

		return rh.createReferralReg(referralInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getReferralDetailsByToken(String groupId, String refId) throws Throwable {     

		if (rh == null) {
			doLookUp();
		}

		return rh.getReferralDetailsByToken(groupId,refId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getUserRedeemCheck(ArrayList redeemCheck) throws Throwable {     

		if (rh == null) {
			doLookUp();
		}

		return rh.getUserRedeemCheck(redeemCheck, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getReferralHoldPoints(String groupId, String userId) throws Throwable {     

		if (rh == null) {
			doLookUp();
		}

		return rh.getReferralHoldPoints(groupId,userId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	// Business Methods for Controller

		/**
	     * Used to print the String representation of this object.
	     *
	     */
	public String toString() { 

		return "ReferralController -- WEB Contoller.";
	}
	
}
