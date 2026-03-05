package com.api.remitGuru.component.controller.onetier;

import java.util.ArrayList;
import java.util.Map;

import com.api.remitGuru.component.controller.RPTransactionsHandler;
import com.api.remitGuru.component.domain.RPTransactions;
import com.api.remitGuru.component.util.EJBThreadUtil;

public class RPTransactionsHandlerBean implements RPTransactionsHandler{

	RPTransactions rpTransactions = new RPTransactions();
	
	public ArrayList repeatRemittance(String groupId , String rgtn, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return rpTransactions.repeatRemittance(groupId, rgtn);
	}
	
	public int checkRPTransactions(String groupId, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return rpTransactions.checkRPTransactions(groupId);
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

		        return "RPTransactionsHandlerBean -- Stateless Session Bean.";
		    }
}
