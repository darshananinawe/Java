package com.api.remitGuru.component.controller.onetier;

/*
 * @(#)HealthDaemonHandlerBean.java	05-OCT-2025
 *
 * Copyright 2012 Auenues. All Rights Reserved.
 * 
 * This software is the proprietary information of Avenues.
 * Use is subject to license terms.
 */

import java.util.ArrayList;
import java.util.Map;

import com.api.remitGuru.component.controller.HealthDaemonHandler;
import com.api.remitGuru.component.domain.HealthDaemon;
import com.api.remitGuru.component.util.EJBThreadUtil;

public class HealthDaemonHandlerBean implements HealthDaemonHandler {

	HealthDaemon healthDaemon = new HealthDaemon();
	
	public ArrayList getHealthQueriesList(String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return healthDaemon.getHealthQueriesList(groupId);
	}
	
	public int getQueryDataList(String groupId, String strQuery,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return healthDaemon.getQueryDataList(groupId,strQuery);
	}
	
	public int updateDaemonLastRunDate(String daemonId, int mailSendCount, String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return healthDaemon.updateDaemonLastRunDate(daemonId,mailSendCount,groupId);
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

	        return "HealthDaemonHandler -- Stateless Session Bean.";
	    }
}
