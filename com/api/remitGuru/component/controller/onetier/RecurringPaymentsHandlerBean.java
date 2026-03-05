package com.api.remitGuru.component.controller.onetier;

import java.util.ArrayList;
import java.util.Map;

import com.api.remitGuru.component.controller.RecurringPaymentsHandler;
import com.api.remitGuru.component.domain.RecurringPayments;
import com.api.remitGuru.component.util.EJBThreadUtil;

public class RecurringPaymentsHandlerBean implements RecurringPaymentsHandler{
RecurringPayments recurringPayments = new RecurringPayments();
	
	public ArrayList getRecurringPaymentsList(ArrayList recData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return recurringPayments.getRecurringPaymentsList(recData);
	}
	
	public int[] addRecurringPayments(ArrayList payments, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return recurringPayments.addRecurringPayments(payments);
	}
	
	public ArrayList getRecurringPaymentsTransactionsList(String sendGroupId,ArrayList fileInfo, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return recurringPayments.getRecurringPaymentsTransactionsList(sendGroupId,fileInfo);
	}
	
	public ArrayList getScheduleTxnReminderDetail(String sendGroupId, String sendUserId, String sendLoginId, String sendRoleId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return recurringPayments.getScheduleTxnReminderDetail(sendGroupId, sendUserId, sendLoginId, sendRoleId);
	}
	
	public int addSchedulePayments(ArrayList payments, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return recurringPayments.addSchedulePayments(payments);
	}
	
	public int updateSchedulePaymentSender(String senderGroupId,String senderUserID,String senderloginID,String strId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return recurringPayments.updateSchedulePaymentSender(senderGroupId,senderUserID,senderloginID,strId);
	}
	
	public int updateRecurringPaymentDetails(ArrayList recurringDetails, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return recurringPayments.updateRecurringPaymentDetails(recurringDetails);
	}
	
	public ArrayList getRecurringPaymentsDetail(String sendGroupId, String sendUserId, String rpId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return recurringPayments.getRecurringPaymentsDetail(sendGroupId, sendUserId, rpId);
	}
	
	public int addFavouriteScheduleTxn(ArrayList favData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return recurringPayments.addFavouriteScheduleTxn(favData);
	}
	
	public ArrayList getRecurringPaymentsStatus(String sendGroupId, String rpId, String userId, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return recurringPayments.getRecurringPaymentsStatus(sendGroupId,rpId,userId);
	}

	public ArrayList getReccurringTransactionDtls(String rgtn, String groupId, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return recurringPayments.getReccurringTransactionDtls(rgtn,groupId);
	}
	
	public int cancelRecurringPaymentDetails(ArrayList recurringDetails, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return recurringPayments.cancelRecurringPaymentDetails(recurringDetails);
	}
	
	public ArrayList isCancellationTimeValid(String groupId,String rpId,String uniqueRefNo, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return recurringPayments.isCancellationTimeValid(groupId,rpId,uniqueRefNo);
	}
	public ArrayList<String> getRpId(String uniqueRefNo, String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return recurringPayments.getRpId(uniqueRefNo, groupId);
	}
	//--------------- END OF BUSINESS METHODS ------------------------
	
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

	        return "RecurringPaymentsHandlerBean -- Stateless Session Bean.";
	    }
}
