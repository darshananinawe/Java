package com.api.remitGuru.component.controller.onetier;

import java.util.Map;

import com.api.remitGuru.component.controller.AlfanowTransferKiaDataDaemonHandler;
import com.api.remitGuru.component.domain.AlfanowTransferKiaData;
import com.api.remitGuru.component.util.EJBThreadUtil;

public class AlfanowTransferKiaDataDaemonHandlerBean implements  AlfanowTransferKiaDataDaemonHandler{

	AlfanowTransferKiaData AlfanowTransferKiaData = new AlfanowTransferKiaData();
	
	//--------------- Start OF BUSINESS METHODS ------------------------
	
	public String processTransferKiaData(String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return AlfanowTransferKiaData.processTransferKiaData(groupId);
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

	        return "AlfanowTransferKiaDataDaemonHandlerBean -- Stateless Session Bean.";
	    }	



}
