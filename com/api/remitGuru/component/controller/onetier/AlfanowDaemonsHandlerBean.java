package com.api.remitGuru.component.controller.onetier;

import java.util.Map;
import com.api.remitGuru.component.controller.AlfanowDaemonsHandler;
import com.api.remitGuru.component.domain.AlfanowDaemons;
import com.api.remitGuru.component.util.EJBThreadUtil;


public class AlfanowDaemonsHandlerBean implements  AlfanowDaemonsHandler {

	AlfanowDaemons AlfanowDaemons = new AlfanowDaemons();
	
	//--------------- Start OF BUSINESS METHODS ------------------------
	
	public String callGetTxnHistoryCount(String groupId,int durationInMins,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return AlfanowDaemons.callGetTxnHistoryCount(groupId,durationInMins);
	}
	
	public String compalianceTxnAlertSms(String groupId,int durationInMins,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return AlfanowDaemons.compalianceTxnAlertSms(groupId,durationInMins);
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

	        return "AlfanowDaemonsHandlerBean -- Stateless Session Bean.";
	    }	

}
