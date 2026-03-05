package com.api.remitGuru.component.controller.onetier;

import java.util.Map;

import com.api.remitGuru.component.controller.ProcessTransactionSTPHandler;
import com.api.remitGuru.component.domain.ProcessTransactionSTP;
import com.api.remitGuru.component.util.EJBThreadUtil;

public class ProcessTransactionSTPHandlerBean implements ProcessTransactionSTPHandler{
ProcessTransactionSTP processTransactionSTP = new ProcessTransactionSTP();	
	
	public int processTransactionSTP(String rgtnList, String fromStatus, String toStatus, String processName, String groupId, Map<String,String> threadAttributes) {
		 
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return processTransactionSTP.processTransactionSTP(rgtnList, fromStatus, toStatus, processName, groupId);
			 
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

        return "ProcessTransactionSTPHandlerBean -- Stateless Session Bean.";
    }
}
