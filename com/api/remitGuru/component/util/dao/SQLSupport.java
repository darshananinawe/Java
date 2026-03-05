/*
 * @(#)SQLSupport.java	01-Jan-2012
 *
 * Copyright 2012. All Rights Reserved.
 *
 * This software is the proprietary information of Avenue.
 * Use is subject to license terms.
 *
 */

package com.api.remitGuru.component.util.dao;

import java.util.ArrayList;

/**
 * @author  *****
 */
public interface SQLSupport {
    
    /**
     * Following are the constants for Prepared Statement
     * These identify which data type is the parameters passed 
     */
    public static final int STRING_TYPE   = 0;
    public static final int INTEGER_TYPE  = 1;
    public static final int DATE_TYPE     = 2;
    public static final int FLOAT_TYPE    = 3;
    public static final int DOUBLE_TYPE   = 4;
    public static final int FILE_TYPE	  = 5;
    public static final int CLOB_TYPE     = 6;
    public static final int LONG_TYPE     = 7;
    public static final int UNICODE_STRING_TYPE = 8;
    
    public ArrayList<String[]> getRepositoryItems(StringBuffer sql,String groupId) throws Throwable;
    public ArrayList<String[]> getRepositoryItems(StringBuffer sql, ArrayList<Object> params, ArrayList<Integer> paramTypes,String groupId) throws Throwable;
    public ArrayList<Object[]> getRepositoryItems2(StringBuffer sql, ArrayList<Object> params, ArrayList<Integer> paramTypes,String groupId) throws Throwable;
    public ArrayList<String[]> getRepositoryItemsWithHeader(StringBuffer sql, ArrayList<Object> params, ArrayList<Integer> paramTypes,String groupId) throws Throwable;
    
    public int executeQuery(StringBuffer sql,String groupId) throws Throwable;
    public int executeQuery(StringBuffer sql, ArrayList<Object> params, ArrayList<Integer> paramTypes,String groupId) throws Throwable;
    
    public int retrieveIdentity(StringBuffer sql,String groupId) throws Throwable;
	public long retrieveIdentity2(StringBuffer sql,String groupId) throws Throwable;
    public int retrieveIdentity(StringBuffer sql, ArrayList<Object> params,ArrayList<Integer> paramTypes,String groupId) throws Throwable;
    public long retrieveIdentity2(StringBuffer sql, ArrayList<Object> params,ArrayList<Integer> paramTypes,String groupId) throws Throwable;
    
    public int executeBatch(ArrayList<String> values,String groupId)throws Throwable;   
    public int executeBatch(ArrayList sql,ArrayList<ArrayList<Object>> paramsList,ArrayList<ArrayList<Integer>> paramTypesList,String groupId) throws Throwable;
    
    public int GetNewSeqVal_SEQ_UserMaster_userId(String groupId) throws Throwable;
    
    public ArrayList<String[]> getRepositoryItemsFromFile(String queryName, ArrayList<Object> params, ArrayList<Integer> paramTypes,String groupId) throws Throwable;
    
    public ArrayList<String[]> getRepositoryItemsFromFileWithoutHeader(String queryName, ArrayList<Object> params, ArrayList<Integer> paramTypes,String groupId) throws Throwable;
    
    public int executeQueryFromFile(String queryName, ArrayList<Object> params, ArrayList<Integer> paramTypes,String groupId) throws Throwable;
    
    public int logErrorInDB(String logType, String logText, String groupId) throws Throwable;
	
	public int GetRandomGenId_Transactions_txnRefNo(String countryCode,String groupId) throws Throwable;
   
    public int GetRandomGenId_Transactions_txnRefNo_GroupWise(String countryCode,String groupId) throws Throwable;
	
	public int executeBatch2(ArrayList sql,ArrayList<ArrayList<Object>> paramsList,ArrayList<ArrayList<Integer>> paramTypesList,String groupId) throws Throwable;
    
    public int executeBatch4(ArrayList sql,ArrayList<ArrayList<Object>> paramsList,ArrayList<ArrayList<Integer>> paramTypesList,int batchSize,String groupId) throws Throwable;
    
    public ArrayList<String> checkAndUpdateBalance(ArrayList<String> bookingData, String groupId) throws Throwable;
    
}
