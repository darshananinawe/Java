package com.api.remitGuru.component.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public interface WiseIntegrationsHandler {
	
	public HashMap<String,String> getApiPropDetails(String groupId, String apiName, Map<String, String> requestThreadAttributes);
	
	public int insertTxnWiseDetails(ArrayList insData, Map<String, String> requestThreadAttributes);
	
	public int updateTxnWiseDetails(ArrayList updData, Map<String, String> requestThreadAttributes);
	
	public String getUserRefreshToken(String groupId, String userId, Map<String, String> requestThreadAttributes);
	
	public String getUserWiseProfile(String groupId, String userId, Map<String, String> requestThreadAttributes);
	
	public String getWiseReceiverId(String groupId, String userId, String nickName,Map<String, String> requestThreadAttributes);
	
	public int updateReceiverWiseId(ArrayList updData, Map<String, String> requestThreadAttributes);
	
	public int updateSenderProfileId(ArrayList updData, Map<String, String> requestThreadAttributes);
	
	public int updateSenderRegistrationCode(ArrayList updData, Map<String, String> requestThreadAttributes);
	
	public int updateWiseTransactionId(ArrayList updData, Map<String, String> requestThreadAttributes);

	public ArrayList getWiseDetails(String groupId, String userId, Map<String, String> threadRequestAttributesAsMap);
	
	public String getWiseTransactionId(String groupId, String userId, String rgtn, Map<String, String> threadRequestAttributesAsMap);
	
	public int updateTransactionStatus(ArrayList updData, Map<String, String> requestThreadAttributes);
	
	public int updateTransactionStatusAU(ArrayList updData, Map<String, String> requestThreadAttributes);
	
	public int closeDocumentUploadRequest(ArrayList updData, Map<String, String> requestThreadAttributes);
	
	public int updateTransactionStatusOEQ(ArrayList updData, Map<String, String> requestThreadAttributes);

	public int updateTransactionViAmericaDetails(ArrayList updData, Map<String, String> requestThreadAttributes);
	
	public String getUserAccessToken(String groupId, String userId, Map<String, String> requestThreadAttributes) ;

	public int updateSenderAccessToken(ArrayList updData, Map<String, String> requestThreadAttributes);
	
	public int updateSenderWiseAddressId(ArrayList updData, Map<String, String> requestThreadAttributes);
	
	public ArrayList getWiseReceiverIdList(String groupId, String userId, Map<String, String> threadRequestAttributesAsMap);
	
	public int syncSenderProfileDetails(ArrayList updData, Map<String, String> requestThreadAttributes);
	
	public int updateWiseExistingUserStatus(ArrayList updData, Map<String, String> requestThreadAttributes);
	
	public String getWiseExistingUserStatus(String groupId, String userId, Map<String, String> requestThreadAttributes) ;
	
	public String getRgtnForWiseTransactionId(String groupId, String userId, String wseTxnId, Map<String, String> threadRequestAttributesAsMap);

	public int insertWebhookDetails(ArrayList<String> insData, Map<String, String> requestThreadAttributes);

	public int updateWebhookDetails(ArrayList<String> insData, Map<String, String> requestThreadAttributes);

	public int insertWiseWebhookKycReview(ArrayList<String> insData, Map<String, String> requestThreadAttributes);

	public int updateWiseWebhookKycReview(ArrayList<String> insData, Map<String, String> requestThreadAttributes);

	public ArrayList getWebhookKycReviewDtls(ArrayList userData, Map<String, String> requestThreadAttributes);

	public ArrayList getWiseWebhookKycReview(ArrayList userData, Map<String, String> requestThreadAttributes);

	public int insertWiseWebhookTransferState(ArrayList<String> insData,Map<String, String> requestThreadAttributes);

	public int insertWiseWebhookTransferSuspension(ArrayList<String> insData,Map<String, String> requestThreadAttributes);

	public int insertwebhookTransferSuspension(ArrayList<String> insData,Map<String, String> requestThreadAttributes);

	public int updatewebhookTransferSuspension(ArrayList<String> updData,Map<String, String> requestThreadAttributes);

	public int insertwiseWebhookTransferPayoutFailure(ArrayList<String> insData,Map<String, String> requestThreadAttributes);

	public int updateWiseInvoiceData(ArrayList userData, Map<String, String> requestThreadAttributes);

	public int insertTxnStatusQueueWiseWebhook(ArrayList<String> insData, Map<String, String> requestThreadAttributes);

	public ArrayList getTxnStatusQueueWiseWebhook(ArrayList<String> insData, Map<String, String> requestThreadAttributes);

	public int updateTxnStatusQueueWiseWebhook(ArrayList<String> updTxnData, Map<String, String> requestThreadAttributes);	
}
