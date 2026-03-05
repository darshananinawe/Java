/*
 * @(#)SQLRepositoryController.java	18-September-2014
 *
 * Copyright 2014 Avenues. All Rights Reserved.
 * 
 * This software is the proprietary information of Avenues.
 * Use is subject to license terms.
 * 
 */

package com.api.remitGuru.web.controller;

import java.util.ArrayList;
import java.util.Properties;

import javax.naming.Context;
import javax.naming.InitialContext;

import com.api.remitGuru.component.controller.SQLRepositoryHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.dao.SQLRepository;

/**
*  Class Name:			SQLRepositoryController

*  Class Description:	This class acts as a <b>Web Controller</b> for SQLRepository, forwards any request to SQLRepository.

*  Methods List:   
*  
*   public ArrayList<String[]> getRepositoryItems(StringBuffer sql);

    public ArrayList<String[]> getRepositoryItems(StringBuffer sql, ArrayList<Object> params, ArrayList<Integer> paramTypes);

    public ArrayList<String[]> getRepositoryItemsWithHeader(StringBuffer sql, ArrayList<Object> params, ArrayList<Integer> paramTypes);
    
    public int executeQuery(StringBuffer sql);
    
    public int executeQuery(StringBuffer sql, ArrayList<Object> params, ArrayList<Integer> paramTypes);
    
    public int retrieveIdentity(StringBuffer sql);

	public long retrieveIdentity2(StringBuffer sql);

    public int retrieveIdentity(StringBuffer sql, ArrayList<Object> params,ArrayList<Integer> paramTypes);
    
    public long retrieveIdentity2(StringBuffer sql, ArrayList<Object> params,ArrayList<Integer> paramTypes);
    
    public int executeBatch(ArrayList<String> values)throws Throwable;   

    public int executeBatch(ArrayList sql,ArrayList<ArrayList<Object>> paramsList,ArrayList<ArrayList<Integer>> paramTypesList);
    
    public int GetNewSeqVal_SEQ_UserMaster_userId(String groupId);
    
    public ArrayList<String[]> getRepositoryItemsFromFile(String queryName, ArrayList<Object> params, ArrayList<Integer> paramTypes);
    
    public ArrayList<String[]> getRepositoryItemsFromFileWithoutHeader(String queryName, ArrayList<Object> params, ArrayList<Integer> paramTypes);
    
    public int executeQueryFromFile(String queryName, ArrayList<Object> params, ArrayList<Integer> paramTypes,String groupId);
    
    public int logErrorInDB(String logType, String logText);
	
						
*  Method Description:	

*  List of JSPs associated with this class:	none

*  Version:				1.00, 18-September-2014

*  Author:				Nikhil Sawant
*  
*/

public class SQLRepositoryController extends SQLRepository implements WebController {
	
	
	Context 		ctx  	 = null;
	SQLRepositoryHandler srh = null;	

	public void doLookUp() {

		if (srh == null) {
			
			try {
				//ctx = getContextObject(this);
				//srh = (SQLRepositoryHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				srh = HandlerBeanConfig.get(SQLRepositoryHandler.class);
			}
			catch(Throwable t) {
				
				Logger.log("Exception in doLookUp", "SQLRepositoryController.java", "Controller", t, Logger.ERROR);
			}
		}
	}	

	// Business Methods for Controller
	
	public ArrayList<String[]> getRepositoryItems(StringBuffer sql,String groupId) throws Throwable {
		
		if (srh == null) {
			doLookUp();
		}
		
		return srh.getRepositoryItems(sql,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList<String[]> getRepositoryItems(StringBuffer sql, ArrayList<Object> params, ArrayList<Integer> paramTypes,String groupId) throws Throwable {
		
		if (srh == null) {
			doLookUp();
		}
		
		return srh.getRepositoryItems(sql, params, paramTypes,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList<Object[]> getRepositoryItems2(StringBuffer sql, ArrayList<Object> params, ArrayList<Integer> paramTypes,String groupId)  throws Throwable {
		
		if (srh == null) {
			doLookUp();
		}
		
		return srh.getRepositoryItems2(sql, params, paramTypes,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList<String[]> getRepositoryItemsWithHeader(StringBuffer sql, ArrayList<Object> params, ArrayList<Integer> paramTypes,String groupId) throws Throwable {
		
		if (srh == null) {
			doLookUp();
		}
		
		return srh.getRepositoryItemsWithHeader(sql, params, paramTypes,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
    
    public int executeQuery(StringBuffer sql,String groupId) throws Throwable {
    	
    	if (srh == null) {
			doLookUp();
		}
    	
    	return srh.executeQuery(sql,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
    }

    public int executeQuery(StringBuffer sql, ArrayList<Object> params, ArrayList<Integer> paramTypes,String groupId) throws Throwable {
    	
    	if (srh == null) {
			doLookUp();
		}
    	
    	return srh.executeQuery(sql, params, paramTypes,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
    }
    
    public int retrieveIdentity(StringBuffer sql,String groupId) throws Throwable {
    	
    	if (srh == null) {
			doLookUp();
		}
    	
    	return srh.retrieveIdentity(sql,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
    }

	 public long retrieveIdentity2(StringBuffer sql,String groupId) throws Throwable {
    	
    	if (srh == null) {
			doLookUp();
		}
    	
    	return srh.retrieveIdentity2(sql,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
    }

    public int retrieveIdentity(StringBuffer sql, ArrayList<Object> params,ArrayList<Integer> paramTypes,String groupId) throws Throwable {
    	
    	if (srh == null) {
			doLookUp();
		}
    	
    	return srh.retrieveIdentity(sql, params, paramTypes,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
    }
   
   public long retrieveIdentity2(StringBuffer sql, ArrayList<Object> params,ArrayList<Integer> paramTypes,String groupId) throws Throwable {
   	
   	if (srh == null) {
			doLookUp();
		}
   	
   	return srh.retrieveIdentity2(sql, params, paramTypes,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
   }
    
    public int executeBatch(ArrayList<String> values,String groupId) throws Throwable {
    	
    	if (srh == null) {
			doLookUp();
		}
    	
    	return srh.executeBatch(values,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
    }

    public int executeBatch(ArrayList sql,ArrayList<ArrayList<Object>> paramsList,ArrayList<ArrayList<Integer>> paramTypesList,String groupId) throws Throwable {
    	
    	if (srh == null) {
			doLookUp();
		}
    	
    	return srh.executeBatch(sql, paramsList, paramTypesList,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
    }
    
    public int GetNewSeqVal_SEQ_UserMaster_userId(String groupId) throws Throwable {
    	
    	if (srh == null) {
			doLookUp();
		}
    	
    	return srh.GetNewSeqVal_SEQ_UserMaster_userId(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
    }
    
    public ArrayList<String[]> getRepositoryItemsFromFile(String queryName, ArrayList<Object> params, ArrayList<Integer> paramTypes,String groupId) throws Throwable {
    	
    	if (srh == null) {
			doLookUp();
		}
    	
    	return srh.getRepositoryItemsFromFile(queryName, params, paramTypes,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
    }
    
    public ArrayList<String[]> getRepositoryItemsFromFileWithoutHeader(String queryName, ArrayList<Object> params, ArrayList<Integer> paramTypes,String groupId) throws Throwable {
    	
    	if (srh == null) {
			doLookUp();
		}
    	
    	return srh.getRepositoryItemsFromFileWithoutHeader(queryName, params, paramTypes,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
    }
    
    public int executeQueryFromFile(String queryName, ArrayList<Object> params, ArrayList<Integer> paramTypes,String groupId) throws Throwable {
    	
    	if (srh == null) {
			doLookUp();
		}
    	
    	return srh.executeQueryFromFile(queryName, params, paramTypes,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
    }
    
    
    public int retrieveIdentityOracle(StringBuffer sql, ArrayList<Object> params,ArrayList<Integer> paramTypes,String groupId,String [] returnCols) throws Throwable {
    	
    	if (srh == null) {
			doLookUp();
		}
    	
    	return srh.retrieveIdentityOracle(sql, params, paramTypes,groupId,returnCols, new EJBThreadUtil().getThreadRequestAttributesAsMap());
    }
    
    public long retrieveIdentityOracle2(StringBuffer sql, ArrayList<Object> params,ArrayList<Integer> paramTypes,String groupId,String [] returnCols) throws Throwable {
    	
    	if (srh == null) {
			doLookUp();
		}
    	
    	return srh.retrieveIdentityOracle2(sql, params, paramTypes,groupId,returnCols, new EJBThreadUtil().getThreadRequestAttributesAsMap());
    }
    
    public int logErrorInDB(String logType, String logText, String groupId) throws Throwable {
    	
    	Context 		ctxLog  	 = null;
    	SQLRepositoryHandler srhLog = null;
    	
		try {
			Properties props = new Properties();
			String strContextFactory	= EnvProperties.getValue("EJBCONTEXTFACTORY");
			props.put(Context.INITIAL_CONTEXT_FACTORY,  strContextFactory);
			String strProviderUrl		= EnvProperties.getValue("EJBPROVIDERURL");
			props.put(Context.PROVIDER_URL, strProviderUrl);
			
			props.put(Context.SECURITY_PRINCIPAL, EnvProperties.getValue("EJBSECPRINCIPAL"));
			props.put(Context.SECURITY_CREDENTIALS, EnvProperties.getValue("EJBSECCREDENTIALS"));
			
			ctxLog = new InitialContext(props);				
			String strContextUrl		= EnvProperties.getValue("EJBCONTEXTURL");
			
			String myURL = "SQLRepositoryHandlerBean!com.api.remitGuru.component.controller.SQLRepositoryHandler";
			srhLog	    = (SQLRepositoryHandler) ctxLog.lookup(strContextUrl + myURL);
			
			/*java.util.Hashtable envLog	= new java.util.Hashtable();
			String strContextFactory	= EnvProperties.getValue("EJBCONTEXTFACTORY");
			envLog.put(Context.INITIAL_CONTEXT_FACTORY,strContextFactory);
			String strProviderUrl		= EnvProperties.getValue("EJBPROVIDERURL");
			envLog.put(Context.PROVIDER_URL,strProviderUrl);
			String myURL				= "SQLRepositoryHandlerBean/remote";	
			ctxLog		= new InitialContext(envLog);
			srhLog		= (SQLRepositoryHandler) ctxLog.lookup(myURL);	*/
		}
		catch(Throwable t) {
			Logger.log("Exception in doLookUp", "SQLRepositoryController.java", "Controller", t, Logger.CRITICAL);
		}
    	
    	return srhLog.logErrorInDB(logType, logText, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
    }
    
    
    public int executeBatch2(ArrayList sql,ArrayList<ArrayList<Object>> paramsList,ArrayList<ArrayList<Integer>> paramTypesList,String groupId) throws Throwable {
    	
    	if (srh == null) {
			doLookUp();
		}
    	
    	return srh.executeBatch2(sql, paramsList, paramTypesList, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
    }
    
    public int executeBatch4(ArrayList sql,ArrayList<ArrayList<Object>> paramsList,ArrayList<ArrayList<Integer>> paramTypesList,int batchSize,String groupId) throws Throwable {
    	
    	if (srh == null) {
			doLookUp();
		}
    	
    	return srh.executeBatch4(sql, paramsList, paramTypesList, batchSize, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
    }
    
    public ArrayList<String> checkAndUpdateBalance(ArrayList<String> bookingData, String groupId) throws Throwable {
    	
    	if (srh == null) {
			doLookUp();
		}
    	
    	return srh.checkAndUpdateBalance(bookingData, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
    }
    
    
    public String checkAndUpdateAgentBalance(ArrayList<String> bookingData, String groupId) throws Throwable {
    	
    	if (srh == null) {
			doLookUp();
		}
    	
    	return srh.checkAndUpdateAgentBalance(bookingData, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
    }
    
    public ArrayList getGroupAgentBalance(ArrayList bookingData) throws Throwable {
    	
    	if (srh == null) {
			doLookUp();
		}
    	
    	return srh.getGroupAgentBalance(bookingData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
    }
    
	// Business Methods for Controller

	/**
	 * Used to print the String representation of this object.
	 *
	 */
	public String toString() { 

		return "SQLRepositoryController -- WEB Contoller.";
	}
}