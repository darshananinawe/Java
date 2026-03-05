package com.api.remitGuru.component.controller.onetier;

import java.util.ArrayList;
import java.util.Map;

import com.api.remitGuru.component.controller.PropertyMasterHandler;
import com.api.remitGuru.component.domain.PropertyMaster;
import com.api.remitGuru.component.util.EJBThreadUtil;

public class PropertyMasterHandlerBean implements PropertyMasterHandler{
PropertyMaster pm = new PropertyMaster();
	
	public int addPropertyDtls(ArrayList propData,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return pm.addPropertyDtls(propData);		
		
	}
	
	public int modifyPropertyDtls(ArrayList propData,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return pm.modifyPropertyDtls(propData);		
		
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

        return "PropertyMasterHandlerBean -- Stateless Session Bean.";
    }
}
