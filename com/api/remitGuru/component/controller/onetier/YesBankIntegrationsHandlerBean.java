package com.api.remitGuru.component.controller.onetier;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import com.api.remitGuru.component.controller.YesBankIntegrationsHandler;
import com.api.remitGuru.component.domain.YesBankIntegrations;
import com.api.remitGuru.component.util.EJBThreadUtil;


public class YesBankIntegrationsHandlerBean implements YesBankIntegrationsHandler {

	YesBankIntegrations Integrations = new YesBankIntegrations();
	
	public HashMap<String,String> getApiPropDetails(String groupId, String apiName, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return Integrations.getApiPropDetails(groupId, apiName);
	}
	
	public int insertSaveRemitDetails(ArrayList<String> insData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return Integrations.insertSaveRemitDetails(insData);
	}

	public int updateSaveRemitDetails(ArrayList<String> insData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return Integrations.updateSaveRemitDetails(insData);
	}
	
	public int insertTxnDetails(ArrayList<String> insData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return Integrations.insertTxnDetails(insData);
	}

	public int updateTxnDetails(ArrayList<String> insData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return Integrations.updateTxnDetails(insData);
	}
	
	public int updateCheckTxnDetails(ArrayList<String> insData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return Integrations.updateCheckTxnDetails(insData);
	}
	
	public int updateRemitterStatusDetails(ArrayList<String> insData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return Integrations.updateRemitterStatusDetails(insData);
	}
	
	public int updatePaymentNotificationDtls(ArrayList insData, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return Integrations.updatePaymentNotificationDtls(insData);
	}
	
	public int insertYesBankTransactionDtls(ArrayList<String> insData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return Integrations.insertYesBankTransactionDtls(insData);
	}
	
	//--------------- END OF BUSINESS METHODS ------------------------
	
		//Implementing SessionBeanInterface methods.....//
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

	        return "YesBankIntegrationsHandlerBean -- Stateless Session Bean.";
	    }
}
