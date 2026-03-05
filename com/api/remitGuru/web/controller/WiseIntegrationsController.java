package com.api.remitGuru.web.controller;

import java.util.ArrayList;
import java.util.HashMap;

import javax.naming.Context;

import com.api.remitGuru.component.controller.WiseIntegrationsHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;


public class WiseIntegrationsController implements WebController {
	
	Context ctx = null;
	WiseIntegrationsHandler	dh = null;	

	public void doLookUp() {

		if (dh == null) {
			
			try {
				//ctx = getContextObject(this);
				//dh = (WiseIntegrationsHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				dh = HandlerBeanConfig.get(WiseIntegrationsHandler.class);
			}
			catch(Throwable t) {
				
				Logger.log("Exception in doLookUp", "WiseIntegrationsController.java", "WiseIntegrationsController", t, Logger.ERROR);
			}
		}
	}
	
	public HashMap<String,String> getApiPropDetails(String groupId, String apiName) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.getApiPropDetails(groupId, apiName, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertTxnWiseDetails(ArrayList insData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.insertTxnWiseDetails(insData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateTxnWiseDetails(ArrayList updData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateTxnWiseDetails(updData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public String getUserRefreshToken(String groupId, String userId) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.getUserRefreshToken(groupId,userId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public String getUserWiseProfile(String groupId, String userId) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.getUserWiseProfile(groupId,userId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public String getWiseReceiverId(String groupId, String userId,String nickName) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.getWiseReceiverId(groupId,userId, nickName, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateReceiverWiseId(ArrayList updData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateReceiverWiseId(updData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateSenderProfileId(ArrayList updData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateSenderProfileId(updData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateSenderRegistrationCode(ArrayList updData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateSenderRegistrationCode(updData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateWiseTransactionId(ArrayList updData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateWiseTransactionId(updData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getWiseDetails(String groupId, String userId)throws Throwable {
		if (dh == null) {
			doLookUp();
		}
	
		return dh.getWiseDetails(groupId,userId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public String getWiseTransactionId(String groupId, String userId, String rgtn)throws Throwable{
		if (dh == null) {
			doLookUp();
		}

		return dh.getWiseTransactionId(groupId, userId, rgtn, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateTransactionStatus(ArrayList updData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateTransactionStatus(updData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateTransactionStatusAU(ArrayList updData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateTransactionStatusAU(updData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int closeDocumentUploadRequest(ArrayList updData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.closeDocumentUploadRequest(updData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateTransactionStatusOEQ(ArrayList updData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateTransactionStatusOEQ(updData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateTransactionViAmericaDetails(ArrayList updData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateTransactionViAmericaDetails(updData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public String getUserAccessToken(String groupId, String userId) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.getUserAccessToken(groupId,userId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateSenderAccessToken(ArrayList updData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateSenderAccessToken(updData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateSenderWiseAddressId(ArrayList updData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateSenderWiseAddressId(updData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getWiseReceiverIdList(String groupId, String userId) throws Throwable {

		if (dh == null) {
			doLookUp();
		}

		return dh.getWiseReceiverIdList(groupId, userId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int syncSenderProfileDetails(ArrayList updData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.syncSenderProfileDetails(updData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateWiseExistingUserStatus(ArrayList updData) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateWiseExistingUserStatus(updData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public String getWiseExistingUserStatus(String groupId, String userId) throws Throwable {     

		if (dh == null) {
			doLookUp();
		}
	
		return dh.getWiseExistingUserStatus(groupId,userId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public String getRgtnForWiseTransactionId(String groupId, String userId, String wiseTxnId)throws Throwable{
		if (dh == null) {
			doLookUp();
		}

		return dh.getRgtnForWiseTransactionId(groupId, userId, wiseTxnId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int insertWebhookDetails(ArrayList<String> insData) {
		if (dh == null) {
			doLookUp();
		}

		return dh.insertWebhookDetails(insData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateWebhookDetails(ArrayList<String> insData) {
		if (dh == null) {
			doLookUp();
		}

		return dh.updateWebhookDetails(insData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int insertWiseWebhookKycReview(ArrayList<String> insData) {
		if (dh == null) {
			doLookUp();
		}

		return dh.insertWiseWebhookKycReview(insData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateWiseWebhookKycReview(ArrayList<String> insData) {
		if (dh == null) {
			doLookUp();
		}

		return dh.updateWiseWebhookKycReview(insData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getWebhookKycReviewDtls(ArrayList userData) {
		if (dh == null) {
			doLookUp();
		}

		return dh.getWebhookKycReviewDtls(userData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getWiseWebhookKycReview(ArrayList userData) {
		if (dh == null) {
			doLookUp();
		}

		return dh.getWiseWebhookKycReview(userData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int insertWiseWebhookTransferState(ArrayList<String> insData) {
		if (dh == null) {
			doLookUp();
		}

		return dh.insertWiseWebhookTransferState(insData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int insertWiseWebhookTransferSuspension(ArrayList<String> insData) {
		if (dh == null) {
			doLookUp();
		}

		return dh.insertWiseWebhookTransferSuspension(insData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int insertwebhookTransferSuspension(ArrayList<String> insData) {
		if (dh == null) {
			doLookUp();
		}

		return dh.insertwebhookTransferSuspension(insData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updatewebhookTransferSuspension(ArrayList<String> updData) {
		if (dh == null) {
			doLookUp();
		}

		return dh.updatewebhookTransferSuspension(updData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int insertwiseWebhookTransferPayoutFailure(ArrayList<String> insData) {
		if (dh == null) {
			doLookUp();
		}

		return dh.insertwiseWebhookTransferPayoutFailure(insData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateWiseInvoiceData(ArrayList userData) {
		if (dh == null) {
			doLookUp();
		}

		return dh.updateWiseInvoiceData(userData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int insertTxnStatusQueueWiseWebhook(ArrayList<String> insData) {
		if (dh == null) {
			doLookUp();
		}

		return dh.insertTxnStatusQueueWiseWebhook(insData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getTxnStatusQueueWiseWebhook(ArrayList<String> insData) {
		if (dh == null) {
			doLookUp();
		}

		return dh.getTxnStatusQueueWiseWebhook(insData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateTxnStatusQueueWiseWebhook(ArrayList<String> updTxnData) {
		if (dh == null) {
			doLookUp();
		}

		return dh.updateTxnStatusQueueWiseWebhook(updTxnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}	
}
