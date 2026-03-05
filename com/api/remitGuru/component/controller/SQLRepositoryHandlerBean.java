/*
 * @(#)SQLRepositoryHandlerBean.java	18-September-2014
 *
 * Copyright 2014 Auenues. All Rights Reserved.
 * 
 * This software is the proprietary information of Avenues.
 * Use is subject to license terms.
 */
 
package com.api.remitGuru.component.controller;

import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.Map;

import javax.ejb.Remote;
import javax.ejb.SessionContext;
import javax.ejb.Stateless;

import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.dao.SQLRepository;

/**
 * This class is a Stateless Session Bean for SQLRepository.java
 *
 * @author		Nikhil Sawant
 * @version 	1.00, 18-September-2014
 */

@Stateless
@Remote(SQLRepositoryHandler.class)
public class SQLRepositoryHandlerBean implements SQLRepositoryHandler {
	
	private SessionContext sessionContext = null;

	SQLRepository sqlRepository = new SQLRepository();
	
	public ArrayList<String[]> getRepositoryItems(StringBuffer sql,String groupId, Map<String,String> threadAttributes) throws Throwable {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return sqlRepository.getRepositoryItems(sql,groupId);
	}

	public ArrayList<String[]> getRepositoryItems(StringBuffer sql, ArrayList<Object> params, ArrayList<Integer> paramTypes,String groupId, Map<String,String> threadAttributes) throws Throwable {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return sqlRepository.getRepositoryItems(sql, params, paramTypes,groupId);
	}
	
	public ArrayList<Object[]> getRepositoryItems2(StringBuffer sql, ArrayList<Object> params, ArrayList<Integer> paramTypes,String groupId, Map<String,String> threadAttributes)  throws Throwable {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return sqlRepository.getRepositoryItems2(sql, params, paramTypes,groupId);
	}
	
	public ArrayList<String[]> getRepositoryItemsWithHeader(StringBuffer sql, ArrayList<Object> params, ArrayList<Integer> paramTypes,String groupId, Map<String,String> threadAttributes) throws Throwable {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return sqlRepository.getRepositoryItemsWithHeader(sql, params, paramTypes,groupId);
	}
    
    public int executeQuery(StringBuffer sql,String groupId, Map<String,String> threadAttributes) throws Throwable {
    	
    	new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
    	return sqlRepository.executeQuery(sql,groupId);
    }

    public int executeQuery(StringBuffer sql, ArrayList<Object> params, ArrayList<Integer> paramTypes,String groupId, Map<String,String> threadAttributes) throws Throwable {
    	
    	new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
    	return sqlRepository.executeQuery(sql, params, paramTypes,groupId);
    }
    
    public int retrieveIdentity(StringBuffer sql,String groupId, Map<String,String> threadAttributes) throws Throwable {
    	
    	new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
    	return sqlRepository.retrieveIdentity(sql,groupId);
    }

	public long retrieveIdentity2(StringBuffer sql,String groupId, Map<String,String> threadAttributes) throws Throwable {
    	
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
    	return sqlRepository.retrieveIdentity2(sql,groupId);
    }

    public int retrieveIdentity(StringBuffer sql, ArrayList<Object> params,ArrayList<Integer> paramTypes,String groupId, Map<String,String> threadAttributes) throws Throwable {
    	
    	new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
    	return sqlRepository.retrieveIdentity(sql, params, paramTypes,groupId);
    }
    
    public long retrieveIdentity2(StringBuffer sql, ArrayList<Object> params,ArrayList<Integer> paramTypes,String groupId, Map<String,String> threadAttributes) throws Throwable {
    	
    	new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
    	return sqlRepository.retrieveIdentity2(sql, params, paramTypes,groupId);
    }
    
    public int executeBatch(ArrayList<String> values,String groupId, Map<String,String> threadAttributes) throws Throwable {
    	
    	new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
    	return sqlRepository.executeBatch(values,groupId);
    }

    public int executeBatch(ArrayList sql,ArrayList<ArrayList<Object>> paramsList,ArrayList<ArrayList<Integer>> paramTypesList,String groupId, Map<String,String> threadAttributes) throws Throwable {
    	
    	new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
    	return sqlRepository.executeBatch(sql, paramsList, paramTypesList,groupId);
    }
    
    public int GetNewSeqVal_SEQ_UserMaster_userId(String groupId, Map<String,String> threadAttributes) throws Throwable {
    	
    	new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
    	return sqlRepository.GetNewSeqVal_SEQ_UserMaster_userId(groupId);
    }
    
    public ArrayList<String[]> getRepositoryItemsFromFile(String queryName, ArrayList<Object> params, ArrayList<Integer> paramTypes,String groupId, Map<String,String> threadAttributes) throws Throwable {
    	
    	new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
    	return sqlRepository.getRepositoryItemsFromFile(queryName, params, paramTypes,groupId);
    }
    
    public ArrayList<String[]> getRepositoryItemsFromFileWithoutHeader(String queryName, ArrayList<Object> params, ArrayList<Integer> paramTypes,String groupId, Map<String,String> threadAttributes) throws Throwable {
    	
    	new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
    	return sqlRepository.getRepositoryItemsFromFileWithoutHeader(queryName, params, paramTypes,groupId);
    }
    
    public int executeQueryFromFile(String queryName, ArrayList<Object> params, ArrayList<Integer> paramTypes,String groupId, Map<String,String> threadAttributes) throws Throwable {
    	
    	new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
    	return sqlRepository.executeQueryFromFile(queryName, params, paramTypes, groupId);
    }
    
    public int logErrorInDB(String logType, String logText, String groupId, Map<String,String> threadAttributes) throws Throwable {
    	
    	new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
    	return sqlRepository.logErrorInDB(logType, logText, groupId);
    }
	
	
    public int retrieveIdentityOracle(StringBuffer sql, ArrayList<Object> params,ArrayList<Integer> paramTypes,String groupId,String [] returnCols, Map<String,String> threadAttributes) throws Throwable {
    	
    	new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
    	return sqlRepository.retrieveIdentityOracle(sql, params, paramTypes, groupId, returnCols);
    }
    
    public long retrieveIdentityOracle2(StringBuffer sql, ArrayList<Object> params,ArrayList<Integer> paramTypes,String groupId,String [] returnCols, Map<String,String> threadAttributes) throws Throwable {
    	
    	new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
    	return sqlRepository.retrieveIdentityOracle2(sql, params, paramTypes, groupId, returnCols);
    }
    
    public int executeBatch2(ArrayList sql,ArrayList<ArrayList<Object>> paramsList,ArrayList<ArrayList<Integer>> paramTypesList,String groupId, Map<String,String> threadAttributes) throws Throwable {
    	
    	new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
    	return sqlRepository.executeBatch2(sql, paramsList, paramTypesList, groupId);
    }
    
    public int executeBatch4(ArrayList sql,ArrayList<ArrayList<Object>> paramsList,ArrayList<ArrayList<Integer>> paramTypesList,int batchSize,String groupId, Map<String,String> threadAttributes) throws Throwable {
    	
    	new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
    	return sqlRepository.executeBatch4(sql, paramsList, paramTypesList, batchSize, groupId);
    }
    
    public ArrayList<String> checkAndUpdateBalance(ArrayList<String> bookingData, String groupId, Map<String,String> threadAttributes) throws Throwable {
    	
    	new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
    	return sqlRepository.checkAndUpdateBalance(bookingData, groupId);
    }
    
    public String checkAndUpdateAgentBalance(ArrayList<String> bookingData, String groupId, Map<String,String> threadAttributes) throws Throwable {
    	
    	new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
    	return sqlRepository.checkAndUpdateAgentBalance(bookingData, groupId);
    }
    
    public ArrayList getGroupAgentBalance(ArrayList bookingData, Map<String,String> threadAttributes) throws Throwable {
    	
    	new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
    	return sqlRepository.getGroupAgentBalance(bookingData);
    }
	//--------------- END OF BUSINESS METHODS ------------------------
	
	//Implementing SessionBeanInterface methods.....//
	public void setSessionContext(SessionContext sessionCtx) throws javax.ejb.EJBException, RemoteException	{
		this.sessionContext = sessionCtx;
	}	
	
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

		return "SQLRepositoryHandlerBean -- Stateless Session Bean.";
	}
	
}