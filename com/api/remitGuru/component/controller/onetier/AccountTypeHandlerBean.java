package com.api.remitGuru.component.controller.onetier;

import java.util.ArrayList;
import java.util.Map;

import com.api.remitGuru.component.controller.AccountTypeHandler;
import com.api.remitGuru.component.domain.AccountType;
import com.api.remitGuru.component.util.EJBThreadUtil;

public class AccountTypeHandlerBean implements AccountTypeHandler {

	AccountType accountType = new AccountType();
	
	public ArrayList getAccountTypeFromConstCode(String groupId,String constCode,String subConstCode,Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return accountType.getAccountTypeFromConstCode(groupId,constCode,subConstCode);
	}
	
	public ArrayList getBeneStatusCode(String groupId,String statusCode,Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return accountType.getBeneStatusCode(groupId,statusCode);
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

        return "AccountHandlerBean -- Stateless Session Bean.";
    }
	
}	