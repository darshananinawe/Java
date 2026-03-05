package com.api.remitGuru.component.controller.onetier;

import java.util.Map;

import com.api.remitGuru.component.controller.StartOfDayHandler;
import com.api.remitGuru.component.domain.StartOfDayDaemon;

public class StartOfDayHandlerBean implements StartOfDayHandler {

	
	StartOfDayDaemon sodDaemon = new StartOfDayDaemon();
	
	public void proccessSOD(Map<String,String> threadAttributes) {
		
		sodDaemon.proccessSOD();
	}
	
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

        return "StartOfDayHandlerBean -- Stateless Session Bean.";
    }

}
