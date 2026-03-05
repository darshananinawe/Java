package com.api.remitGuru.component.controller;

import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import javax.ejb.Remote;
import javax.ejb.SessionContext;
import javax.ejb.Stateless;

import com.api.remitGuru.component.domain.WiseIntegrations;
import com.api.remitGuru.component.util.EJBThreadUtil;


@Stateless
@Remote(WiseIntegrationsHandler.class)
public class WiseIntegrationsHandlerBean implements WiseIntegrationsHandler {
	
	private  SessionContext sessionContext = null;

	WiseIntegrations wiseIntegrations = new WiseIntegrations();
	
	public HashMap<String,String> getApiPropDetails(String groupId, String apiName, Map<String,String> threadAttributes) {
			
			new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
			return wiseIntegrations.getApiPropDetails(groupId, apiName);
	}
	
	public int insertTxnWiseDetails(ArrayList insData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return wiseIntegrations.insertTxnWiseDetails(insData);
	}
	
   public int updateTxnWiseDetails(ArrayList updData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return wiseIntegrations.updateTxnWiseDetails(updData);
	} 
   
   public String getUserRefreshToken(String groupId, String userId, Map<String,String> threadAttributes)
   {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return wiseIntegrations.getUserRefreshToken(groupId,userId);
	} 
   
   public String getUserWiseProfile(String groupId, String userId, Map<String,String> threadAttributes)
   {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return wiseIntegrations.getUserWiseProfile(groupId,userId);
	} 
   
   public String getWiseReceiverId(String groupId, String userId, String nickName,Map<String,String> threadAttributes)
   {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return wiseIntegrations.getWiseReceiverId(groupId,userId,nickName);
	} 
   
   public int updateReceiverWiseId(ArrayList updData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return wiseIntegrations.updateReceiverWiseId(updData);
	} 
  
   public int updateSenderProfileId(ArrayList updData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return wiseIntegrations.updateSenderProfileId(updData);
	}
   
   public int updateSenderRegistrationCode(ArrayList updData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return wiseIntegrations.updateSenderRegistrationCode(updData);
	}
   
   
   
   public int updateWiseTransactionId(ArrayList updData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return wiseIntegrations.updateWiseTransactionId(updData);
	}
	
	public ArrayList getWiseDetails(String groupId, String userId,
			Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return wiseIntegrations.getWiseDetails(groupId,userId);
	} 
	
	public String getWiseTransactionId(String groupId, String userId,String rgtn,
			Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return wiseIntegrations.getWiseTransactionId(groupId,userId,rgtn);
	} 
	
	public int updateTransactionStatus(ArrayList updData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return wiseIntegrations.updateTransactionStatus(updData);
	}
	
	public int updateTransactionStatusAU(ArrayList updData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return wiseIntegrations.updateTransactionStatusAU(updData);
	}
	
	public int closeDocumentUploadRequest(ArrayList updData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return wiseIntegrations.closeDocumentUploadRequest(updData);
	}
	
	public int updateTransactionStatusOEQ(ArrayList updData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return wiseIntegrations.updateTransactionStatusOEQ(updData);
	}
	
	public int updateTransactionViAmericaDetails(ArrayList updData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return wiseIntegrations.updateTransactionViAmericaDetails(updData);
	}
	
	public String getUserAccessToken(String groupId, String userId, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return wiseIntegrations.getUserAccessToken(groupId, userId);
	}

	public int updateSenderAccessToken(ArrayList updData, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return wiseIntegrations.updateSenderAccessToken(updData);
	}
	
	 public int updateSenderWiseAddressId(ArrayList updData, Map<String,String> threadAttributes) {
			
			new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
			return wiseIntegrations.updateSenderWiseAddressId(updData);
		}	
	 
		public ArrayList getWiseReceiverIdList(String groupId, String userId, Map<String, String> threadAttributes) {
			new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
			return wiseIntegrations.getWiseReceiverIdList(groupId, userId);
		}
	
		public int syncSenderProfileDetails(ArrayList updData, Map<String, String> threadAttributes) {

			new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
			return wiseIntegrations.syncSenderProfileDetails(updData);
		}
	
	public int updateWiseExistingUserStatus(ArrayList updData, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return wiseIntegrations.updateWiseExistingUserStatus(updData);
	}

	public String getWiseExistingUserStatus(String groupId, String userId, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return wiseIntegrations.getWiseExistingUserStatus(groupId, userId);
	}
	
	public String getRgtnForWiseTransactionId(String groupId, String userId,String wiseTxnId,
			Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return wiseIntegrations.getRgtnForWiseTransactionId(groupId,userId,wiseTxnId);
	}

	public int insertWebhookDetails(ArrayList<String> insData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return wiseIntegrations.insertWebhookDetails(insData);
	}
	
	public int updateWebhookDetails(ArrayList<String> insData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return wiseIntegrations.updateWebhookDetails(insData);
	}
	
	public int insertWiseWebhookKycReview(ArrayList<String> insData,
			Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return wiseIntegrations.insertWiseWebhookKycReview(insData);
	}

	public int updateWiseWebhookKycReview(ArrayList<String> insData,
			Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return wiseIntegrations.updateWiseWebhookKycReview(insData);
	}
	
	public ArrayList getWebhookKycReviewDtls(ArrayList userData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return wiseIntegrations.getWebhookKycReviewDtls(userData);
	}
	
	public ArrayList getWiseWebhookKycReview(ArrayList userData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return wiseIntegrations.getWiseWebhookKycReview(userData);
	}
	
	public int insertWiseWebhookTransferState(ArrayList<String> insData,
			Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return wiseIntegrations.insertWiseWebhookTransferState(insData);
	}

	public int insertWiseWebhookTransferSuspension(ArrayList<String> insData,Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return wiseIntegrations.insertWiseWebhookTransferSuspension(insData);
	}
	
	public int insertwebhookTransferSuspension(ArrayList<String> insData,
			Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return wiseIntegrations.insertwebhookTransferSuspension(insData);
	}

	public int updatewebhookTransferSuspension(ArrayList<String> updData,
			Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return wiseIntegrations.updatewebhookTransferSuspension(updData);
	}
	
	public int insertwiseWebhookTransferPayoutFailure(ArrayList<String> insData,
			Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return wiseIntegrations.insertwiseWebhookTransferPayoutFailure(insData);
	}

	public int updateWiseInvoiceData(ArrayList userData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return wiseIntegrations.updateWiseInvoiceData(userData);
	}

	public int insertTxnStatusQueueWiseWebhook(ArrayList<String> insData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return wiseIntegrations.insertTxnStatusQueueWiseWebhook(insData);
	}

	public ArrayList getTxnStatusQueueWiseWebhook(ArrayList<String> insData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return wiseIntegrations.getTxnStatusQueueWiseWebhook(insData);
	}
	
	public int updateTxnStatusQueueWiseWebhook(ArrayList<String> updTxnData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return wiseIntegrations.updateTxnStatusQueueWiseWebhook(updTxnData);
	}
	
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



}
