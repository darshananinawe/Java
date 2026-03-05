/*
 * @(#)ReferralHandlerBean.java	12-July-2012
 *
 * Copyright 2012 Auenues. All Rights Reserved.
 * 
 * This software is the proprietary information of Avenues.
 * Use is subject to license terms.
 */
 
package com.api.remitGuru.component.controller;

import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.Map;

import javax.ejb.Remote;
import javax.ejb.SessionContext;
import javax.ejb.Stateless;

import com.api.remitGuru.component.domain.Referral;
import com.api.remitGuru.component.util.EJBThreadUtil;


/**
 * This class is a Stateless Session Bean for Referral.java
 *
 *
 *
 * @author		Shankar
 * @version 	1.00, 12-July-2012
 */

@Stateless
@Remote(ReferralHandler.class)
public class ReferralHandlerBean implements ReferralHandler{
	
	private  SessionContext sessionContext = null;

	Referral referral = new Referral();
	
	public ArrayList updateReferralDetails(String referralId, String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return referral.updateReferralDetails(referralId, groupId);
	}
	
	public ArrayList getCreditPoints(ArrayList referralData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return referral.getCreditPoints(referralData);
	}
	
	public ArrayList getReferralDetails(String refId,String emailId, String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return referral.getReferralDetails(refId,emailId, groupId);
	}
	
	public ArrayList getReferralDetails(String referralId, String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return referral.getReferralDetails(referralId, groupId);
	}
	
	public ArrayList createReferrerStatement(ArrayList referrerInfo, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return referral.createReferrerStatement(referrerInfo);
	}
	
	public ArrayList getStmt(String groupId, String loginId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return referral.getStmt(groupId,loginId);
	}
	
	public ArrayList getUserRefEarnlists(ArrayList earnData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return referral.getUserRefEarnlists(earnData);
	}
	
	public int createReferral(ArrayList referralInfo, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return referral.createReferral(referralInfo);
	}
	
	public int addReferralCreditPoints(ArrayList ReferralPoints, Map<String,String> threadAttributes){
	
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return referral.addReferralCreditPoints(ReferralPoints);
	}
	
	public ArrayList getReferralCreditPointsDetails(String groupId,String currencyCode,String eventType,String sendCountryCode, String sendCurrencyCode, String recvCountryCode, Map<String,String> threadAttributes){
	
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return referral.getReferralCreditPointsDetails(groupId,currencyCode,eventType,sendCountryCode, sendCurrencyCode, recvCountryCode);
	}

	public int modfifyReferralCreditPoints(ArrayList ReferralCreditPoints, Map<String,String> threadAttributes){
	
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return referral.modfifyReferralCreditPoints(ReferralCreditPoints);
	
	}

	public ArrayList referFriendPopDetails(String groupId, String loginId,String rgtn, Map<String,String> threadAttributes){
	
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return referral.referFriendPopDetails(groupId,loginId,rgtn);
	
	}
		
	public ArrayList getReferralPassbook(String groupId, String loginId, Map<String,String> threadAttributes){
	
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return referral.getReferralPassbook(groupId,loginId);
	}
	
	public boolean checkIsReferral(ArrayList userInfo, Map<String,String> threadAttributes){
	
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return referral.checkIsReferral(userInfo);
	}

	public ArrayList getReferralList(ArrayList referralDataParam, Map<String,String> threadAttributes){

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return referral.getReferralList(referralDataParam);
	}

	public ArrayList getRORBalance(String loginId,String groupId, Map<String,String> threadAttributes)	{

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return referral.getRORBalance( loginId, groupId);

	}
	
	public ArrayList getReferralDetailsList(String referralId,String groupId, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return referral.getReferralDetailsList(referralId,groupId);
	}

	public int createReferralReg(ArrayList referralInfo, Map<String,String> threadAttributes){
	
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return referral.createReferralReg(referralInfo);
	}
	
	public ArrayList getReferralDetailsByToken(String groupId, String refId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return referral.getReferralDetailsByToken(groupId,refId);
	}
	
	public ArrayList getUserRedeemCheck(ArrayList redeemCheck, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return referral.getUserRedeemCheck(redeemCheck);
	}
	
	public ArrayList getReferralHoldPoints(String groupId, String userId, Map<String,String> threadAttributes)	{
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return referral.getReferralHoldPoints(groupId,userId);
	}
	
	//--------------- END OF BUSINESS METHODS ------------------------
	
	//Implementing SessionBeanInterface methods.....//
	public void setSessionContext(SessionContext sessionCtx) throws javax.ejb.EJBException, RemoteException	{
		this.sessionContext = sessionCtx;
	}	
	
	//Serialization of BeanObject is to be done here.....//
	private void writeObject(java.io.ObjectOutputStream out) throws java.io.IOException {
		//write non-serializable attributes here
		out.defaultWriteObject();
	}

	private void readObject(java.io.ObjectInputStream in) throws java.io.IOException, ClassNotFoundException {
		//read non-serializable attributes here
		in.defaultReadObject();
	}
	// serialization done //

	/**
	 * Used to print the String representation of this object.
	 *
	 */
	public String toString () {

		return "ReferralHandlerBean -- Stateless Session Bean.";
	}
	
}
