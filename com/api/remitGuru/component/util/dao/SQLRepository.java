/*
 * @(#)SQLRepository.java	01-Jan-2012
 *
 * Copyright 2012. All Rights Reserved.
 *
 * This software is the proprietary information of Avenue.
 * Use is subject to license terms.
 *
 */

package com.api.remitGuru.component.util.dao;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.StringReader;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.math.BigDecimal;

import javax.naming.InitialContext;
import javax.sql.DataSource;

import com.api.remitGuru.component.environment.Constants;
import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.EventHandler;
import com.api.remitGuru.component.util.Logger;

/**
 * This class is used as access point to SQL databases
 */
public class SQLRepository implements SQLSupport {
    
     public SQLRepository() { 
    	 
     }
    
     private static HashMap<String,DataSource> groupDBMap = new HashMap<String, DataSource>();
     public static HashMap<String,String> groupDBTypeMap = new HashMap<String, String>();
     
	 private static boolean initialized = false;
     //private DataSource dataSource;
     //private String s[];
     //private ArrayList<String[]> result = null;
     //private int columnCount = 0;
     //private int updateCount = -1;
     //private Vector rsmdData = null;
     //private int rowCount = 0;
     
     /**
      * This method is used to set the connection to the database
      * it looks up the data source from APP and creates connection and sets in class-level field
      */

	public void init() {

		try {

			InitialContext ictx = null;
			java.util.Hashtable props = new java.util.Hashtable();

			String strConnectionFactory		= EnvProperties.getValue("EJBCONTEXTFACTORY"); //"org.jnp.interfaces.NamingContextFactory"; //
			props.put("java.naming.factory.initial", strConnectionFactory);
			String strProviderUrl			= EnvProperties.getValue("EJBPROVIDERURL"); //"jnp://IP:1099"; //
			props.put("java.naming.provider.url", strProviderUrl);					
			String strDs					= EnvProperties.getValue("DATASOURCE"); //"remitGuruDS"; //

			//ictx 		= new InitialContext(props);
			ictx 		= new InitialContext();
			DataSource dataSource 	= (DataSource) ictx.lookup(strDs);

			//////System.out.println("Got jdbc conn.... groupDBMap for RG = " + strDs);
			groupDBMap.put("RG", dataSource);
			initialized =true;	

		} catch (Throwable  t){        

			System.out.println("Error in DS Lookup :" + t);
			Logger.log("Unable to set connection ", "Repository.java", "Repository", t, Logger.CRITICAL);
		}
	}
	
	public void init(String groupId) {

		try {
			
			//System.out.println("inside init with schema groupId : " + groupId);
			
			InitialContext ictx = null;
			java.util.Hashtable props = new java.util.Hashtable();

			String strConnectionFactory		= EnvProperties.getValue("EJBCONTEXTFACTORY"); //"org.jnp.interfaces.NamingContextFactory"; //
			//////System.out.println("strConnectionFactory : " + strConnectionFactory);
			
			props.put("java.naming.factory.initial", strConnectionFactory);
			
			String strProviderUrl			= EnvProperties.getValue("EJBPROVIDERURL"); //"jnp://IP:1099"; //
			//////System.out.println("strProviderUrl : " + strProviderUrl);
			
			props.put("java.naming.provider.url", strProviderUrl);	
			
			groupId = (groupId == null  ? "" : groupId);	
			
			String activeGroupIds = EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST");
			
			if(!(activeGroupIds.contains("," + groupId + ",")))
			{
				System.out.println("invalid groupId in DB Lookup :" + groupId);
				Logger.log("invalid groupId in DB Lookup :" + groupId, "Repository.java", "RepositoryGroupIdInvalid", null, Logger.INFO, groupId);
			}
			//String strDs	= EnvProperties.getValue("DATASOURCE"); //"remitGuruDS"; //

			//String strDs	= EnvProperties.getValue(groupId + "DATASOURCE") == null ? EnvProperties.getValue("DATASOURCE")  : EnvProperties.getValue(groupId + "DATASOURCE") ; //"remitGuruDS"; //
			
			String strDs	= EnvProperties.getValue(groupId + "_DATASOURCE") == null ? EnvProperties.getValue("DATASOURCE") : EnvProperties.getValue(groupId + "_DATASOURCE") ; //"remitGuruDS"; //
			
			//////System.out.println("strDs : " + strDs);
			
			//ictx 		= new InitialContext(props);
			ictx 		= new InitialContext();
			//////System.out.println("Got jdbc ictx...."+ictx);
			DataSource dataSource 	= (DataSource) ictx.lookup(strDs);

			//////System.out.println("Got jdbc conn...."+strDs);
			//////System.out.println("groupDBMap for " + groupId + " : " + strDs);
			groupDBMap.put(groupId, dataSource);
			
			initialized =true;	

			setDBTypeForGroup(groupId); // logic for setting DB type
			
		} catch (Throwable  t){        

			System.out.println("Error in DS groupId Lookup :" + t);
			Logger.log("Unable to set groupId connection " + groupId, "Repository.java", "Repository_"+groupId, t, Logger.CRITICAL, groupId);
		}
	}
	
	private void setDBTypeForGroup(String groupId) {
		try {
			String dbType	= EnvProperties.getValue(groupId + "_DB_TYPE") == null ? "SQL" : EnvProperties.getValue(groupId + "_DB_TYPE") ;
			groupDBTypeMap.put(groupId, dbType);
		} catch (Exception e) {
			Logger.log("Unable to set database type (setDBTypeForGroup) for group " + groupId, "Repository.java", "Repository_"+groupId, e, Logger.CRITICAL, groupId);
		}
	} 
	
	// use this method to get the database type - replace SQLRepository.getDatabaseType(groupId) with SQLRepository.getDatabaseType(groupId);
	public static String getDatabaseType(String groupId) {
		if (groupId!= null && !SQLRepository.groupDBTypeMap.isEmpty() && SQLRepository.groupDBTypeMap.containsKey(groupId)) {
			return SQLRepository.groupDBTypeMap.get(groupId);
		} else {
			return "SQL";
		}
	}
	
	public static String getDateFormat(String groupId) {
		
		String dateFormat = "";
		
		if (groupId!= null && !SQLRepository.groupDBTypeMap.isEmpty() && SQLRepository.groupDBTypeMap.containsKey(groupId)) {
			switch (SQLRepository.groupDBTypeMap.get(groupId)) {
			case "ORACLE":
				dateFormat = "120";
				break;
			default: // SQL 
				dateFormat = "120";
				break;
			}
			return dateFormat;
		} else {
			return "120";
		}
	}
	
	public static String getSqlWithDate2(String groupId,StringBuffer sql) {
		
		String finalSql = sql.toString();
		if("IUK".equals(groupId) || "ICA".equals(groupId)  || "ISG".equals(groupId) || "IUS".equals(groupId))
			finalSql = sql.toString().replaceAll("GETDATE", "dbo.GETDATE2").replaceAll("CURRENT_TIMESTAMP", "dbo.GETDATE2()");
		//else if("AU".equals(groupId) && "ORACLE".equals(getDatabaseType(groupId)))
			//finalSql = sql.toString().replaceAll("GETDATE", "GETDATE2").replaceAll("CURRENT_TIMESTAMP", "GETDATE2()").replaceAll("LOCALTIMESTAMP", "GETDATE2()").replaceAll("SYSDATE", "GETDATE2()");
		
		return finalSql;
	}
	
	public static String getDBLanguage(String groupId) {

		String getDBLang = "";
		
		if (groupId!= null && !SQLRepository.groupDBTypeMap.isEmpty() && SQLRepository.groupDBTypeMap.containsKey(groupId)) {
			switch (SQLRepository.groupDBTypeMap.get(groupId)) {
			case "ORACLE":
				getDBLang = "en";
				break;
			default: // SQL 
				getDBLang = "en";
				break;
			}

			return getDBLang;
		} else {
			return "en";
		}
	}
	
	public static String getConcateOperand(String groupId) {

		String getConcOp = "";
		
		if (groupId!= null && !SQLRepository.groupDBTypeMap.isEmpty() && SQLRepository.groupDBTypeMap.containsKey(groupId)) {
			switch (SQLRepository.groupDBTypeMap.get(groupId)) {
			case "ORACLE":
				getConcOp = "||";
				break;
			default: // SQL 
				getConcOp = "+";
				break;
			}
			return getConcOp;
		} else {
			return "+";
		}
	}

	public static String getNullCheck(String groupId) {

		String getNuCheck = "";
		
		if (groupId!= null && !SQLRepository.groupDBTypeMap.isEmpty() && SQLRepository.groupDBTypeMap.containsKey(groupId)) {
			switch (SQLRepository.groupDBTypeMap.get(groupId)) {
			case "ORACLE":
				getNuCheck = "NVL";
				break;
			default: // SQL 
				getNuCheck = "ISNULL";
				break;
			}
			return getNuCheck;
		} else {
			return "ISNULL";
		}
	}

	public static String getCurrentDatetime(String groupId) {

		String getCuDateTime = "";
		
		if (groupId!= null && !SQLRepository.groupDBTypeMap.isEmpty() && SQLRepository.groupDBTypeMap.containsKey(groupId)) {
			switch (SQLRepository.groupDBTypeMap.get(groupId)) {
			case "ORACLE":
				getCuDateTime = "LOCALTIMESTAMP";
				break;
			case "POSTGRE":
				getCuDateTime = "CURRENT_TIMESTAMP";
				break;
			default: // SQL 
				getCuDateTime = "GETDATE()";
				break;
			}
			return getCuDateTime;
		} else {
			return "GETDATE()";
		}
	}

	
	public Connection setRepositoryConnection(String groupId) throws Exception {

		Connection conn = null;
		//System.out.println("groupId : "+groupId+" dataSource object : " +  groupDBMap.get(groupId));
		if (!initialized || groupDBMap.get(groupId) == null){
			System.out.println("************ initializing " + initialized + " DataSource for groupId " +  groupId  + " Map : "+ groupDBMap.get(groupId) + " ************");	
			init(groupId);
		}
		try {

			if (conn == null) {
				
				DataSource dataSource 	= (DataSource) groupDBMap.get(groupId);
				//System.out.println("datasource for " + groupId);
				conn = dataSource.getConnection();
			}
		}catch (java.sql.SQLException sqle){
			
			//System.out.println("Error in setRepositoryConnection :" + sqle);
			//Logger.log("Error in setRepositoryConnection", "Repository.java", "Repository_"+groupId, sqle, Logger.CRITICAL, groupId);
			throw(sqle);
		}catch (Exception  e){

			//System.out.println("Error in setRepositoryConnection. :" + e);
			//Logger.log("Error in setRepositoryConnection.", "Repository.java", "Repository_"+groupId, e, Logger.CRITICAL, groupId);
			throw(e);
		}
		
		return conn;
	}

    /* public Connection setRepositoryConnection() {

		String driverName 	= EnvProperties.getPropertyValue("DriverName"); //"com.mysql.jdbc.Driver"; //"oracle.jdbc.driver.OracleDriver";
		String url 			= EnvProperties.getPropertyValue("URLProvider"); //"jdbc:mysql://{IP}:{port}/test"; 
		String username		= EnvProperties.getPropertyValue("UserName"); //"rxxx";
		String password 	= EnvProperties.getPropertyValue("Password"); //"xxxxxxxx";			
		
		Connection conn = null;		

		try
		{
			if (conn == null)
			{
				Class.forName(driverName);
				conn=DriverManager.getConnection(url, username, password); 
				System.out.println("DB Connection Created >>");
			}
		} 
        catch (Throwable t){        
			System.out.println("error in setRepositoryConnection Unable to set connection : " + t);
			Logger.log("Unable to set connection ", "Repository.java", "Repository", t, Logger.CRITICAL);
		}

		return conn;
	}    */
    
    /**
     * This method closes the database connection 
     */
	public void closeRepositoryConnection(Connection conn) throws Throwable {

		try{

			if(conn!=null){

				conn.close();
				System.out.println("DB Connection Closed <<");
			}
		}
		catch (SQLException sqle){
			System.out.println("error in closeRepositoryConnection Unable to close connection : " + sqle);
			Logger.log("Exception occured while closing the connection ", "Repository.java", "Repository", sqle, Logger.CRITICAL);
        }
		catch(Exception e){

			System.out.println("error in closeRepositoryConnection Unable to close connection : " + e);
			Logger.log("Exception occured while closing the connection ", "Repository.java", "Repository", e, Logger.CRITICAL);
		}
	}
	
	public void closesDataBaseObjects(StringBuffer sql, String groupId, Connection conn, Statement stmt, PreparedStatement pstmt, CallableStatement cstmt, ResultSet rs)
	{
		try{
			if(null != rs)
				rs.close();
		}
		catch(Exception e) {
			
			System.out.println("Exception occured in getRepositoryItems While closing RESULTSET : " + e);
			Logger.log("Exception occured in getRepositoryItems While closing RESULTSET : "+(sql == null ? "null" :  sql.toString()).trim().replaceAll("\\s+", " "), "Repository.java", "Repository_"+groupId, e, Logger.CRITICAL, groupId);
		}
		rs=null;
		
		try{
			if(null != stmt)
				stmt.close();
		}
		catch(Exception e) {
			
			System.out.println("Exception occured in getRepositoryItems While closing STATEMENT : " + e);
			Logger.log("Exception occured in getRepositoryItems While closing STATEMENT : "+(sql == null ? "null" : sql.toString()).trim().replaceAll("\\s+", " "), "Repository.java", "Repository_"+groupId, e, Logger.CRITICAL, groupId);
		}			
		stmt=null;
		
		try{
			if(null != pstmt)
				pstmt.close();
		}
		catch(Exception e) {
			
			System.out.println("Exception occured in getRepositoryItems While closing STATEMENT : " + e);
			Logger.log("Exception occured in getRepositoryItems While closing STATEMENT : "+(sql == null ? "null" : sql.toString()).trim().replaceAll("\\s+", " "), "Repository.java", "Repository_"+groupId, e, Logger.CRITICAL, groupId);
		}			
		pstmt=null;
		
		try{
			if(null != cstmt)
				cstmt.close();
		}
		catch(Exception e) {
			
			System.out.println("Exception occured in getRepositoryItems While closing STATEMENT : " + e);
			Logger.log("Exception occured in getRepositoryItems While closing STATEMENT : "+(sql == null ? "null" : sql.toString()).trim().replaceAll("\\s+", " "), "Repository.java", "Repository_"+groupId, e, Logger.CRITICAL, groupId);
		}			
		cstmt=null;
		
		try{
			if(null != conn)
				conn.close();
		}
		catch(Exception e) {
			
			System.out.println("Exception occured in getRepositoryItems While closing CONNECTION : " + e);
			Logger.log("Exception occured in getRepositoryItems While closing CONNECTION : "+(sql == null ? "null" : sql.toString()).trim().replaceAll("\\s+", " "), "Repository.java", "Repository_"+groupId, e, Logger.CRITICAL, groupId);
		}
	}

    /**
     * This method sets autoCommit property to false
     */
    private Connection setAutoCommitFalse(String groupId) throws Throwable {
    	Connection conn=null;
    	conn = setRepositoryConnection(groupId);
    	
        try {

            conn.setAutoCommit(false);
        }
        catch (Exception e) {		
            //Logger.log("Error in setAutoCommitFalse","Repository.java", "Repository_"+groupId, e, Logger.CRITICAL, groupId);
        	throw(e);
        }
        
        return conn;
    } 
   
    /**
     * This method will be used for SELECT statements
     * this uses normal java.sql.Statement object
     * @param sql The SQL query string
     */
	public ArrayList<String[]> getRepositoryItems(StringBuffer sql,String groupId) throws Throwable {
		
		//Logger.log("groupId : " + groupId + "\nsql : " + (sql == null ? "null" : sql.toString()).trim().replaceAll("\\s+", " "), "Repository.java", "Queries_" + groupId, null, Logger.SQL);
		
		String finalSql = SQLRepository.getSqlWithDate2(groupId, sql);
		
		long startTime = System.currentTimeMillis();
		long connTime = System.currentTimeMillis();
		long execTime = System.currentTimeMillis();
		long releaseTime = System.currentTimeMillis();
		
		Connection conn=null;
		Statement stmt = null;
        ResultSet rs = null;
        ResultSetMetaData rsmd = null;
        ArrayList<String[]> result 		= new ArrayList<String[]>();
        int columnCount = 0;
        
    	try {
    		
    		conn = setRepositoryConnection(groupId);

        	connTime = (System.currentTimeMillis() - startTime);
			
			stmt 		= conn.createStatement();
			rs 			= stmt.executeQuery(finalSql);
			rsmd 		= rs.getMetaData();
			columnCount = rsmd.getColumnCount();

			while(rs.next()){
				
				String s[] = new String[columnCount];	   
				for(int i=1; i<=columnCount; i++){

					s[i-1] = rs.getString(i);
				}

				result.add(s);
			}			
			
			execTime = (System.currentTimeMillis() - connTime);
		}
		catch (SQLException sqle)
		{
			Logger.log("Exception occured in getRepositoryItems Err-Code : " +sqle.getErrorCode() + "\n Query : " +(sql == null ? "null" : finalSql).trim().replaceAll("\\s+", " "), "Repository.java", "Repository_"+groupId, sqle, Logger.CRITICAL, groupId);
			result = null;
        }
		catch(Exception e) {

			System.out.println("Exception occured in getRepositoryItems : " + e);
			Logger.log("Exception occured in getRepositoryItems "+(sql == null ? "null" : finalSql).trim().replaceAll("\\s+", " "), "Repository.java", "Repository_"+groupId, e, Logger.CRITICAL, groupId);
			result = null;
		}
		finally {
			
			closesDataBaseObjects(sql, groupId, conn, stmt, null, null, rs);
			
			releaseTime = (System.currentTimeMillis() - execTime);
		}	
		
    	long elapsedTime = System.currentTimeMillis() - startTime;
    	
		//Logger.log("Elapsed Time : " + connTime + " : " + releaseTime + ":" + elapsedTime + "\nsql : " + (sql == null ? "null" : finalSql).trim().replaceAll("\\s+", " "), "Repository.java", "Queries_"+groupId, null, Logger.SQL, groupId);

		long MAX_ELAPSED_TIME = EnvProperties.getValue("MAX_ELAPSED_TIME",groupId) == null ? (EnvProperties.getValue("MAX_ELAPSED_TIME") == null ? 1000 : Long.parseLong(EnvProperties.getValue("MAX_ELAPSED_TIME"))) : Long.parseLong(EnvProperties.getValue("MAX_ELAPSED_TIME",groupId));

	    if(elapsedTime > MAX_ELAPSED_TIME)
	    {
			Logger.log("Elapsed Time : " + connTime + " : " + releaseTime + ":" + elapsedTime + "\nsql : " + (sql == null ? "null" : finalSql).trim().replaceAll("\\s+", " "), "MAX_Repository.java", "MAX_Queries_"+groupId, null, Logger.SQL, groupId);
	    }
	    
		return result;
	}
    
    /**
     * This method will be used for SELECT statements
     * It will use java.sql.PreparedStatements for execution
     * This should be used for queries that are fired repeatedly
     * @param sql The Prepared SQL query string
     * @param params The parameters to be used in the prepared SQL
     * @param paramTypes The parameter types of the params
     */
    public ArrayList<String[]> getRepositoryItems(StringBuffer sql, ArrayList<Object> params, ArrayList<Integer> paramTypes,String groupId) throws Throwable {
    	
    	//Logger.log("groupId : " + groupId + "\nPreparedStatement getRepositoryItems  :  \nsql : " + (sql == null ? "null" : sql.toString()).trim().replaceAll("\\s+", " ") + " \nparams  : " + params + " \nparamTypes : " + paramTypes, "Repository.java", "Repository_" + groupId, null, Logger.SQL);
    	
		String finalSql = SQLRepository.getSqlWithDate2(groupId, sql);

    	long startTime = System.currentTimeMillis();
    	
    	ArrayList<String[]> result = new ArrayList<String[]>();
        int paramCnt = params.size();
        int paramTypeCnt = paramTypes.size();
        
        if(paramCnt != paramTypeCnt){
        	
            Logger.log("Parameter and Type mismatch inside getRepositoryItems  :  \nsql : " + (sql == null ? "null" : finalSql).trim().replaceAll("\\s+", " ") + " \nparams  : " + params + " \nparamTypes : " + paramTypes, "Repository.java", "Repository_"+groupId, null, Logger.CRITICAL, groupId);
            return result;
        }
        
        Connection conn=null;
    	PreparedStatement pstmt = null;
        ResultSet rs = null;
        ResultSetMetaData rsmd = null;
        int columnCount = 0;
         
        try {
            
    	    conn 	= setRepositoryConnection(groupId);
    		pstmt 	= conn.prepareStatement(finalSql);
            
			int datatype = 0;
    			
    		for(int i=0; i<paramCnt; i++) {

				Object aVal = null;
				datatype = Integer.parseInt(""+paramTypes.get(i));

				switch(datatype) {
					case STRING_TYPE:
						aVal = (String)params.get(i);
						pstmt.setString(i+1, (String)params.get(i));
                        break;
					case INTEGER_TYPE:
                        aVal = Integer.parseInt(""+params.get(i));
						pstmt.setInt(i+1, ((Integer)aVal).intValue());
                        break;
					case DATE_TYPE:
						aVal = (String)params.get(i);
						java.text.SimpleDateFormat dateFormat = new java.text.SimpleDateFormat("yyyy-MM-dd"); 
					    java.util.Date convertedDate = dateFormat.parse(""+params.get(i));
						//Logger.log("executeBatch PreparedStatement  convertedDate : " + convertedDate, "Repository.java", "Repository_"+groupId, null, Logger.SQL);
						pstmt.setDate(i+1, new java.sql.Date(convertedDate.getTime()));
                        break;
                    case FLOAT_TYPE:
                        aVal = (Float)params.get(i);
						pstmt.setFloat(i+1, ((Float)aVal).floatValue());
                        break;
                    case DOUBLE_TYPE:
                        aVal = (Double)params.get(i);
						pstmt.setDouble(i+1, ((Double)aVal).doubleValue());
                        break;
				}
            }
    			  
    		rs = pstmt.executeQuery();
    		rsmd = rs.getMetaData();
    		columnCount = rsmd.getColumnCount();
            
    		while(rs.next()){
    		    
    			String s[] = new String[columnCount];

    			for(int i=1; i<=columnCount; i++)	{
    		        s[i-1] = rs.getString(i);
    			}
    			
                result.add(s);
            }
    	}
        catch (SQLException sqle){
        	Logger.log("Exception occured in getRepositoryItems - PreparedStmt  : Err-Code : " +sqle.getErrorCode() + "\nsql : " + (sql == null ? "null" : finalSql).trim().replaceAll("\\s+", " ") + " \nparams  : " + params + " \nparamTypes : " + paramTypes, "Repository.java", "Repository_"+groupId, sqle, Logger.CRITICAL, groupId);
        }
        catch(Exception e) {
            Logger.log("Exception occured in getRepositoryItems - PreparedStmt  :  \nsql : " + (sql == null ? "null" : finalSql).trim().replaceAll("\\s+", " ") + " \nparams  : " + params + " \nparamTypes : " + paramTypes, "Repository.java", "Repository_"+groupId, e, Logger.CRITICAL, groupId);
	    }
	    finally {
	    	closesDataBaseObjects(sql, groupId, conn, null, pstmt, null, rs);
  	    }
	    
        long elapsedTime =  System.currentTimeMillis() - startTime;

	    Logger.log("Elapsed Time : " + elapsedTime + "\nPreparedStatement getRepositoryItems  :  \nsql : " + (sql == null ? "null" : finalSql).trim().replaceAll("\\s+", " ") + " \nparams  : " + params + " \nparamTypes : " + paramTypes, "Repository.java", "Repository_"+groupId, null, Logger.SQL, groupId);
	    
	    long MAX_ELAPSED_TIME = EnvProperties.getValue("MAX_ELAPSED_TIME",groupId) == null ? (EnvProperties.getValue("MAX_ELAPSED_TIME") == null ? 1000 : Long.parseLong(EnvProperties.getValue("MAX_ELAPSED_TIME"))) : Long.parseLong(EnvProperties.getValue("MAX_ELAPSED_TIME",groupId));

	    if(elapsedTime > MAX_ELAPSED_TIME)
	    {
		    Logger.log("Elapsed Time : " + elapsedTime + "\nPreparedStatement getRepositoryItems2  :  \nsql : " + (sql == null ? "null" : finalSql).trim().replaceAll("\\s+", " ") + " \nparams  : " + params + " \nparamTypes : " + paramTypes, "MAX_Repository.java", "MAX_Repository_"+groupId, null, Logger.SQL, groupId);
	    }
	    
        return result;
    }
    
    //method for getting files data as Object from database 
    public ArrayList<Object[]> getRepositoryItems2(StringBuffer sql, ArrayList<Object> params, ArrayList<Integer> paramTypes,String groupId) throws Throwable {
    	
    	//Logger.log("groupId : " + groupId + "\nPreparedStatement getRepositoryItems2  :  \nsql : " + (sql == null ? "null" : sql.toString()).trim().replaceAll("\\s+", " ") + " \nparams  : " + params + " \nparamTypes : " + paramTypes, "Repository.java", "Repository_" + groupId, null, Logger.SQL);
    	String finalSql = SQLRepository.getSqlWithDate2(groupId, sql);
    	
    	long startTime = System.currentTimeMillis();
    	
    	ArrayList<Object[]> result = new ArrayList<Object[]>();
        int paramCnt = params.size();
        int paramTypeCnt = paramTypes.size();
        
        if(paramCnt != paramTypeCnt){
        	
            Logger.log("Parameter and Type mismatch inside getRepositoryItems2  :  \nsql : " + (finalSql == null ? "null" : finalSql.toString()).trim().replaceAll("\\s+", " ") + " \nparams  : " + params + " \nparamTypes : " + paramTypes, "Repository.java", "Repository_"+groupId, null, Logger.CRITICAL, groupId);
            return result;
        }
        
        Connection conn=null;
    	PreparedStatement pstmt = null;
        ResultSet rs = null;
        ResultSetMetaData rsmd = null;
        int columnCount = 0;
         
        try {
            
    	    conn 	= setRepositoryConnection(groupId);
    		pstmt 	= conn.prepareStatement(finalSql);
            
			int datatype = 0;
    			
    		for(int i=0; i<paramCnt; i++) {

				Object aVal = null;
				datatype = Integer.parseInt(""+paramTypes.get(i));

				switch(datatype) {
					case STRING_TYPE:
						aVal = (String)params.get(i);
						pstmt.setString(i+1, (String)params.get(i));
                        break;
					case INTEGER_TYPE:
                        aVal = Integer.parseInt(""+params.get(i));
						pstmt.setInt(i+1, ((Integer)aVal).intValue());
                        break;
					case DATE_TYPE:
						aVal = (String)params.get(i);
						java.text.SimpleDateFormat dateFormat = new java.text.SimpleDateFormat("yyyy-MM-dd"); 
					    java.util.Date convertedDate = dateFormat.parse(""+params.get(i));
						//Logger.log("executeBatch PreparedStatement  convertedDate : " + convertedDate, "Repository.java", "Repository_"+groupId, null, Logger.SQL);
						pstmt.setDate(i+1, new java.sql.Date(convertedDate.getTime()));
                        break;
                    case FLOAT_TYPE:
                        aVal = (Float)params.get(i);
						pstmt.setFloat(i+1, ((Float)aVal).floatValue());
                        break;
                    case DOUBLE_TYPE:
                        aVal = (Double)params.get(i);
						pstmt.setDouble(i+1, ((Double)aVal).doubleValue());
                        break;
				}
            }
    			  
    		rs = pstmt.executeQuery();
    		rsmd = rs.getMetaData();
    		columnCount = rsmd.getColumnCount();
            
    		while(rs.next()){
    		    
    			Object s[] = new Object[columnCount];

    			for(int i=1; i<=columnCount; i++)	{
    				
    				int colType = rsmd.getColumnType(i);
    				switch(colType) {
	    				case 2004:
	    					/*InputStream is = rs.getBinaryStream(i);
	    					ByteArrayOutputStream buffer = new ByteArrayOutputStream();

	    					int nRead;
	    					byte[] data = new byte[16384];

	    					while ((nRead = is.read(data, 0, data.length)) != -1) {
	    					  buffer.write(data, 0, nRead);
	    					}*/	    					
	    					s[i-1] = rs.getBytes(i); //buffer.toByteArray();
	    					break;
	    				default:
	    					s[i-1] = rs.getString(i);
	    					break;
    				}
    			}
    			
                result.add(s);
            }
    	}
        catch (SQLException sqle){
        	Logger.log("Exception occured in getRepositoryItems2 - PreparedStmt  : Err-Code : " +sqle.getErrorCode() + "\nsql : " + (sql == null ? "null" : finalSql).trim().replaceAll("\\s+", " ") + " \nparams  : " + params + " \nparamTypes : " + paramTypes, "Repository.java", "Repository_"+groupId, sqle, Logger.CRITICAL, groupId);
        }
        catch(Exception e) {
            Logger.log("Exception occured in getRepositoryItems2 - PreparedStmt  :  \nsql : " + (sql == null ? "null" : finalSql).trim().replaceAll("\\s+", " ") + " \nparams  : " + params + " \nparamTypes : " + paramTypes, "Repository.java", "Repository_"+groupId, e, Logger.CRITICAL, groupId);
	    }
	    finally {
	    	closesDataBaseObjects(sql, groupId, conn, null, pstmt, null, rs);
  	    }
	    
        long elapsedTime =  System.currentTimeMillis() - startTime;
	    Logger.log("Elapsed Time : " + elapsedTime + "\nPreparedStatement getRepositoryItems2  :  \nsql : " + (sql == null ? "null" : finalSql).trim().replaceAll("\\s+", " ") + " \nparams  : " + params + " \nparamTypes : " + paramTypes, "Repository.java", "Repository_"+groupId, null, Logger.SQL, groupId);
	    
	    long MAX_ELAPSED_TIME = EnvProperties.getValue("MAX_ELAPSED_TIME",groupId) == null ? (EnvProperties.getValue("MAX_ELAPSED_TIME") == null ? 1000 : Long.parseLong(EnvProperties.getValue("MAX_ELAPSED_TIME"))) : Long.parseLong(EnvProperties.getValue("MAX_ELAPSED_TIME",groupId));

	    if(elapsedTime > MAX_ELAPSED_TIME)
	    {
		    Logger.log("Elapsed Time : " + elapsedTime + "\nPreparedStatement getRepositoryItems2  :  \nsql : " + (sql == null ? "null" : finalSql).trim().replaceAll("\\s+", " ") + " \nparams  : " + params + " \nparamTypes : " + paramTypes, "MAX_Repository.java", "MAX_Repository_"+groupId, null, Logger.SQL, groupId);
	    }
	    	
        return result;
    }
    
    public ArrayList<String[]> getRepositoryItemsWithHeader(StringBuffer sql, ArrayList<Object> params, ArrayList<Integer> paramTypes,String groupId) throws Throwable {
        
    	//Logger.log("groupId : " + groupId + "\nPreparedStatement getRepositoryItemsWithHeader  :  \nsql : " + (sql == null ? "null" : sql.toString()).trim().replaceAll("\\s+", " ") + " \nparams  : " + params + " \nparamTypes : " + paramTypes, "Repository.java", "Repository_" + groupId, null, Logger.SQL);
    	
    	String finalSql = SQLRepository.getSqlWithDate2(groupId, sql);

    	long startTime = System.currentTimeMillis();
    	
    	ArrayList<String[]> result = new ArrayList<String[]>();
        int paramCnt = params.size();
        int paramTypeCnt = paramTypes.size();
        
        if(paramCnt != paramTypeCnt){
        	
            Logger.log("Parameter and Type mismatch inside getRepositoryItemsWithHeader  :  \nsql : " + (finalSql == null ? "null" : finalSql).trim().replaceAll("\\s+", " ") + " \nparams  : " + params + " \nparamTypes : " + paramTypes, "Repository.java", "Repository_"+groupId, null, Logger.CRITICAL, groupId);
            return result;
        }
        
        Connection conn=null;
    	PreparedStatement pstmt = null;
        ResultSet rs = null;
        ResultSetMetaData rsmd = null;
        int columnCount = 0;
         
        try {
            
    	    conn 	= setRepositoryConnection(groupId);
    		pstmt 	= conn.prepareStatement(finalSql);
            
			int datatype = 0;
    			
    		for(int i=0; i<paramCnt; i++) {

				Object aVal = null;
				datatype = Integer.parseInt(""+paramTypes.get(i));

				switch(datatype) {
					case STRING_TYPE:
						aVal = (String)params.get(i);
						pstmt.setString(i+1, (String)params.get(i));
                        break;
					case INTEGER_TYPE:
                        aVal = Integer.parseInt(""+params.get(i));
						pstmt.setInt(i+1, ((Integer)aVal).intValue());
                        break;
					case DATE_TYPE:
						aVal = (String)params.get(i);
						java.text.SimpleDateFormat dateFormat = new java.text.SimpleDateFormat("yyyy-MM-dd"); 
					    java.util.Date convertedDate = dateFormat.parse(""+params.get(i));
						//Logger.log("executeBatch PreparedStatement  convertedDate : " + convertedDate, "Repository.java", "Repository_"+groupId, null, Logger.SQL);
						pstmt.setDate(i+1, new java.sql.Date(convertedDate.getTime()));
                        break;
                    case FLOAT_TYPE:
                        aVal = (Float)params.get(i);
						pstmt.setFloat(i+1, ((Float)aVal).floatValue());
                        break;
                    case DOUBLE_TYPE:
                        aVal = (Double)params.get(i);
						pstmt.setDouble(i+1, ((Double)aVal).doubleValue());
                        break;                         
				}
            }
    			  
    		rs = pstmt.executeQuery();
    		rsmd = rs.getMetaData();
    		columnCount = rsmd.getColumnCount();

			String h[] = new String[columnCount];
            
			for(int i=1; i<=columnCount; i++)	{
				h[i-1] = rsmd.getColumnName(i);
			}

			result.add(h);

    		while(rs.next()){
    		    
    			String s[] = new String[columnCount];

    			for(int i=1; i<=columnCount; i++)	{
    		        s[i-1] = rs.getString(i);
    			}
    			
                result.add(s);
            }
    	}
        catch (SQLException sqle){
        	Logger.log("Exception occured in getRepositoryItemsWithHeader - PreparedStmt  : Err-Code : " +sqle.getErrorCode() + "\nsql : " + (sql == null ? "null" : finalSql).trim().replaceAll("\\s+", " ") + " \nparams  : " + params + " \nparamTypes : " + paramTypes, "Repository.java", "Repository_"+groupId, sqle, Logger.CRITICAL, groupId);
        }
        catch(Exception e) {
            Logger.log("Exception occured in getRepositoryItemsWithHeader - PreparedStmt  :  \nsql : " + (sql == null ? "null" : finalSql).trim().replaceAll("\\s+", " ") + " \nparams  : " + params + " \nparamTypes : " + paramTypes, "Repository.java", "Repository_"+groupId, e, Logger.CRITICAL, groupId);
	    }
	    finally {
	    	closesDataBaseObjects(sql, groupId, conn, null, pstmt, null, rs);
  	    }
        
        long elapsedTime =  System.currentTimeMillis() - startTime;
        
	    Logger.log("Elapsed Time : " + elapsedTime + "\nPreparedStatement getRepositoryItemsWithHeader  :  \nsql : " + (sql == null ? "null" : finalSql).trim().replaceAll("\\s+", " ") + " \nparams  : " + params + " \nparamTypes : " + paramTypes, "Repository.java", "Repository_"+groupId, null, Logger.SQL, groupId);

	    long MAX_ELAPSED_TIME = EnvProperties.getValue("MAX_ELAPSED_TIME",groupId) == null ? (EnvProperties.getValue("MAX_ELAPSED_TIME") == null ? 1000 : Long.parseLong(EnvProperties.getValue("MAX_ELAPSED_TIME"))) : Long.parseLong(EnvProperties.getValue("MAX_ELAPSED_TIME",groupId));

	    if(elapsedTime > MAX_ELAPSED_TIME)
	    {
		    Logger.log("Elapsed Time : " + elapsedTime + "\nPreparedStatement getRepositoryItemsWithHeader  :  \nsql : " + (sql == null ? "null" : finalSql).trim().replaceAll("\\s+", " ") + " \nparams  : " + params + " \nparamTypes : " + paramTypes, "MAX_Repository.java", "MAX_Repository_"+groupId, null, Logger.SQL, groupId);
	    }
	    
        return result;
    }
    
    /**
     * This method will be used for INSERT/UPDATE/DELETE statements
     * this uses normal java.sql.Statement object
     * @param sql The SQL query string
     */
    public int executeQuery(StringBuffer sql,String groupId) throws Throwable {
		
    	//Logger.log("groupId : " + groupId + "\nexecuteQuery  :  \nsql : " + (sql == null ? "null" : sql.toString()).trim().replaceAll("\\s+", " "), "Repository.java", "Queries_" + groupId, null, Logger.SQL);
    	String finalSql = SQLRepository.getSqlWithDate2(groupId, sql);
    	
    	long startTime = System.currentTimeMillis();    	
    	
    	Connection conn=null;
    	Statement stmt = null;
    	int updateCount = -1;
    	
        try {
            
			conn 		= setRepositoryConnection(groupId);
			stmt 		= conn.createStatement();
			updateCount = stmt.executeUpdate(finalSql);
			
			if(updateCount == 0) {
				
			    updateCount = -1;	
			}
        }
        catch (SQLException sqle){
        	Logger.log("Exception occured in executeQuery : Err-Code : " +sqle.getErrorCode() + "\n Query : " + (sql == null ? "null" : finalSql).trim().replaceAll("\\s+", " "), "Repository.java", "Repository_"+groupId, sqle, Logger.CRITICAL, groupId);
        }
        catch(Exception e) {
        	
            Logger.log("Exception occured in executeQuery : " + (sql == null ? "null" : finalSql).trim().replaceAll("\\s+", " "), "Repository.java", "Repository_"+groupId, e, Logger.CRITICAL, groupId);
	    }
		finally {
		    closesDataBaseObjects(sql, groupId, conn, stmt, null, null, null);
		}
		
        long elapsedTime = System.currentTimeMillis() - startTime;
		//Logger.log("Elapsed Time : " + elapsedTime + "\nexecuteQuery  :  \nsql : " + (sql == null ? "null" : finalSql).trim().replaceAll("\\s+", " "), "Repository.java", "Queries_"+groupId, null, Logger.SQL, groupId);
		
		long MAX_ELAPSED_TIME = EnvProperties.getValue("MAX_ELAPSED_TIME",groupId) == null ? (EnvProperties.getValue("MAX_ELAPSED_TIME") == null ? 1000 : Long.parseLong(EnvProperties.getValue("MAX_ELAPSED_TIME"))) : Long.parseLong(EnvProperties.getValue("MAX_ELAPSED_TIME",groupId));

	    if(elapsedTime > MAX_ELAPSED_TIME)
	    {
			Logger.log("Elapsed Time : " + elapsedTime + "\nexecuteQuery  :  \nsql : " + (sql == null ? "null" : finalSql).trim().replaceAll("\\s+", " "), "MAX_Repository.java", "MAX_Queries_"+groupId, null, Logger.SQL, groupId);
	    }
	    
        return updateCount;
	 }
        
    /**
     * This method will be used for INSERT statements
     * this uses normal java.sql.Statement object. 
	 * SCOPE_IDENTITY() is use to return the last identity value generated on the current connection
     * @param sql The SQL query string
     */		
	  public int retrieveIdentity(StringBuffer sql,String groupId) throws Throwable {
		  
		  //Logger.log("groupId : " + groupId + "\nsql : " + (sql == null ? "null" : sql.toString()).trim().replaceAll("\\s+", " "), "Repository.java", "Queries_" + groupId, null, Logger.SQL);
		  String finalSql = SQLRepository.getSqlWithDate2(groupId, sql);
		  
		  long startTime = System.currentTimeMillis();
		  
		  Connection conn 	= null;
		  Statement stmt 	= null;
		  ResultSet rs 		= null;
		  int identityId 	= -1;

		  try {

			  conn = setRepositoryConnection(groupId);
			  stmt = conn.createStatement();
			  identityId = stmt.executeUpdate(finalSql);			
		
			  if(identityId == 0) {
				  identityId = -1;	
			  }
			  else{
				  rs = stmt.executeQuery("SELECT SCOPE_IDENTITY()");
				  rs.next();
				  identityId = rs.getInt(1);
			  }
		  }
		  catch (SQLException sqle){
			  	identityId = -1;
	            Logger.log("Exception occured in retrieveIdentity : Err-Code : " +sqle.getErrorCode() + "\n Query : " + (sql == null ? "null" : finalSql).trim().replaceAll("\\s+", " "), "Repository.java", "Repository_"+groupId, sqle, Logger.CRITICAL, groupId);
	      }
		  catch(Exception e) {

				identityId = -1;
	            Logger.log("Exception occured in retrieveIdentity : " + (sql == null ? "null" : finalSql).trim().replaceAll("\\s+", " "), "Repository.java", "Repository_"+groupId, e, Logger.CRITICAL, groupId);
		  }
		  finally {
			  	closesDataBaseObjects(sql, groupId, conn, stmt, null, null, rs);
		  }
		  
		  long elapsedTime = System.currentTimeMillis() - startTime;
		 
		  Logger.log("Elapsed Time : " + elapsedTime + "\nsql : " + (sql == null ? "null" : finalSql).trim().replaceAll("\\s+", " "), "Repository.java", "Queries_"+groupId, null, Logger.SQL, groupId);
		
		  long MAX_ELAPSED_TIME = EnvProperties.getValue("MAX_ELAPSED_TIME",groupId) == null ? (EnvProperties.getValue("MAX_ELAPSED_TIME") == null ? 1000 : Long.parseLong(EnvProperties.getValue("MAX_ELAPSED_TIME"))) : Long.parseLong(EnvProperties.getValue("MAX_ELAPSED_TIME",groupId));

		  if(elapsedTime > MAX_ELAPSED_TIME)
		  {
			  Logger.log("Elapsed Time : " + elapsedTime + "\nsql : " + (sql == null ? "null" : finalSql).trim().replaceAll("\\s+", " "), "MAX_Repository.java", "MAX_Queries_"+groupId, null, Logger.SQL, groupId);
		  }
		    
		  return identityId;
	 }

	 /**
	 * This method will be used for INSERT statements
	 * this uses normal java.sql.Statement object. 
	 * SCOPE_IDENTITY() is use to return the last identity value generated on the current connection
	 * @param sql The SQL query string
	 */
	 public long retrieveIdentity2(StringBuffer sql,String groupId) throws Throwable {
		  
		  long startTime = System.currentTimeMillis();
		  String finalSql = SQLRepository.getSqlWithDate2(groupId, sql);
		  
		  Connection conn 	= null;
		  Statement stmt 	= null;
		  ResultSet rs 		= null;
		  long identityId 	= -1;

		  try {

			  conn = setRepositoryConnection(groupId);
			  stmt = conn.createStatement();
			  identityId = stmt.executeUpdate(finalSql);			
		
			  if(identityId == 0) {
				  identityId = -1;	
			  }
			  else{
				  rs = stmt.executeQuery("SELECT SCOPE_IDENTITY()");
				  rs.next();
				  identityId = rs.getLong(1);
			  }
		  }
		  catch (SQLException sqle){
			  	identityId = -1;
	            Logger.log("Exception occured in retrieveIdentity2 : Err-Code : " +sqle.getErrorCode() + "\n Query : " + (sql == null ? "null" : finalSql).trim().replaceAll("\\s+", " "), "Repository.java", "Repository_"+groupId, sqle, Logger.CRITICAL, groupId);
	      }
		  catch(Exception e) {

				identityId = -1;
	            Logger.log("Exception occured in retrieveIdentity2 : " + (sql == null ? "null" : finalSql).trim().replaceAll("\\s+", " "), "Repository.java", "Repository_"+groupId, e, Logger.CRITICAL, groupId);
		  }
		  finally {
			  	closesDataBaseObjects(sql, groupId, conn, stmt, null, null, rs);
		  }
		  
		  long elapsedTime = System.currentTimeMillis() - startTime; 
		  
		  Logger.log("Elapsed Time : " + elapsedTime + "\nsql : " + (sql == null ? "null" : finalSql).trim().replaceAll("\\s+", " "), "Repository.java", "Queries_"+groupId, null, Logger.SQL, groupId);
		
		  long MAX_ELAPSED_TIME = EnvProperties.getValue("MAX_ELAPSED_TIME",groupId) == null ? (EnvProperties.getValue("MAX_ELAPSED_TIME") == null ? 1000 : Long.parseLong(EnvProperties.getValue("MAX_ELAPSED_TIME"))) : Long.parseLong(EnvProperties.getValue("MAX_ELAPSED_TIME",groupId));

		  if(elapsedTime > MAX_ELAPSED_TIME)
		  {
			  Logger.log("Elapsed Time : " + elapsedTime + "\nsql : " + (sql == null ? "null" : finalSql).trim().replaceAll("\\s+", " "), "MAX_Repository.java", "MAX_Queries_"+groupId, null, Logger.SQL, groupId);
		  }
		  
		  return identityId;
	  }
	  
	  public int retrieveIdentity(StringBuffer sql, ArrayList<Object> params,ArrayList<Integer> paramTypes,String groupId) throws Throwable {

		  	//Logger.log("groupId : " + groupId + "\nsql : " + sql.toString(), "Repository.java", "Queries_"+groupId, null, Logger.SQL);
		  	long startTime = System.currentTimeMillis();
			String finalSql = SQLRepository.getSqlWithDate2(groupId, sql);
			  
		  	Connection conn 	= null;
			PreparedStatement pstmt = null;
			ResultSet rs 		= null;
			int paramCnt		= params.size();
			int paramTypeCnt	= paramTypes.size();
			int identityId 		= -1;		
			int updateCount 	= -1;

			if(paramCnt != paramTypeCnt) {
				Logger.log("Parameter and Type mismatch executeQuery  :  \nsql : " + (sql == null ? "null" : finalSql).trim().replaceAll("\\s+", " ") + " \nparams  : " + params + " \nparamTypes : " + paramTypes, "Repository.java", "Repository_"+groupId, null, Logger.CRITICAL, groupId);
				return updateCount;
			}

			try {

				conn	= setRepositoryConnection(groupId);
				pstmt 	= conn.prepareStatement(finalSql, Statement.RETURN_GENERATED_KEYS);

				int datatype = 0;

				for(int i=0; i<paramCnt; i++) {

					Object aVal = null;

					datatype = ((Integer)paramTypes.get(i)).intValue();
		
					switch(datatype) {
						case STRING_TYPE:
							aVal = (String)params.get(i);
							pstmt.setString(i+1, (String)aVal);
							break;
						case INTEGER_TYPE:
							aVal = Integer.parseInt(""+params.get(i));
							pstmt.setInt(i+1, ((Integer)aVal).intValue());
							break;
						case DATE_TYPE:
							aVal = (String)params.get(i);
							java.text.SimpleDateFormat dateFormat = new java.text.SimpleDateFormat("yyyy-MM-dd"); 
						    java.util.Date convertedDate = dateFormat.parse(""+params.get(i));
							//Logger.log("executeBatch PreparedStatement  convertedDate : " + convertedDate, "Repository.java", "Repository_"+groupId, null, Logger.SQL);
							pstmt.setDate(i+1, new java.sql.Date(convertedDate.getTime()));
							break;
						case FLOAT_TYPE:
							aVal = (Float)params.get(i);
							pstmt.setFloat(i+1, ((Float)aVal).floatValue());
							break;
						case DOUBLE_TYPE:
							aVal = (Double)params.get(i);
							pstmt.setDouble(i+1, ((Double)aVal).doubleValue());
							break;
						case FILE_TYPE:                    	
	                    	aVal = new ByteArrayInputStream((byte[]) (params.get(i)));                    	
	                    	//aVal = (FileInputStream)params.get(i);
							pstmt.setBinaryStream(i+1, (InputStream)aVal);
	                        break;
						 case CLOB_TYPE: 
		                        String largeString = (String)aVal;
		                        if(largeString != null && largeString.length() > 4000) {
		                        	Logger.log("Using setCharacterStream for large string (length: " + 
                                            largeString.length() + ")", "Repository.java", "Repository_"+groupId, null, Logger.CRITICAL, groupId);
		                            StringReader reader = new StringReader(largeString);
		                            pstmt.setCharacterStream(i+1, reader, largeString.length());
		                        } else {
		                            pstmt.setString(i+1, largeString);
		                        }
		                        break;
					}
				}

				identityId = pstmt.executeUpdate();			

				if(identityId == 0) {
					identityId = -1;	
				}
				else{
					rs = pstmt.getGeneratedKeys(); 
					rs.next();
					identityId = rs.getInt(1); 
				}
			}
			catch (SQLException sqle){
				
				identityId = -1;
	            Logger.log("Exception occured in retrieveIdentity : Err-Code : " +sqle.getErrorCode() + "\n Query : " + (sql == null ? "null" : finalSql).trim().replaceAll("\\s+", " ") + " \nparams  : " + params + " \nparamTypes : " + paramTypes, "Repository.java", "Repository_"+groupId, sqle, Logger.CRITICAL, groupId);
	       }
			catch(Exception e) {

				identityId = -1;
				Logger.log("Exception occured in retrieveIdentity : " + (sql == null ? "null" : finalSql).trim().replaceAll("\\s+", " ") + " \nparams  : " + params + " \nparamTypes : " + paramTypes, "Repository.java", "Repository_"+groupId, e, Logger.CRITICAL, groupId);
			}
			finally {
				closesDataBaseObjects(sql, groupId, conn, null, pstmt, null, rs);
			}
			
			long elapsedTime = System.currentTimeMillis() - startTime;
			Logger.log("Elapsed Time : " + elapsedTime + "\nsql : " + (sql == null ? "null" : finalSql).trim().replaceAll("\\s+", " ") + " \nparams  : " + params + " \nparamTypes : " + paramTypes, "Repository.java", "Queries_"+groupId, null, Logger.SQL, groupId);

			long MAX_ELAPSED_TIME = EnvProperties.getValue("MAX_ELAPSED_TIME",groupId) == null ? (EnvProperties.getValue("MAX_ELAPSED_TIME") == null ? 1000 : Long.parseLong(EnvProperties.getValue("MAX_ELAPSED_TIME"))) : Long.parseLong(EnvProperties.getValue("MAX_ELAPSED_TIME",groupId));
	
			if(elapsedTime > MAX_ELAPSED_TIME)
			{
				Logger.log("Elapsed Time : " + elapsedTime + "\nsql : " + (sql == null ? "null" : finalSql).trim().replaceAll("\\s+", " ") + " \nparams  : " + params + " \nparamTypes : " + paramTypes, "MAX_Repository.java", "MAX_Queries_"+groupId, null, Logger.SQL, groupId);
			}
			  
			return identityId;
		}
	  
	  //ORACLE
	 
	  public int retrieveIdentityOracle(StringBuffer sql, ArrayList<Object> params,ArrayList<Integer> paramTypes,String groupId,String [] returnCols) throws Throwable {

		  	Logger.log("groupId : " + groupId + "\nsql : " + sql.toString()+ "\nparams :"+ params + "\nparamTypes :"+paramTypes, "Repository.java", "Repository_"+groupId, null, Logger.SQL, groupId);
			long startTime = System.currentTimeMillis();

			Connection conn 	= null;
			PreparedStatement pstmt = null;
			ResultSet rs 		= null;
			int paramCnt		= params.size();
			int paramTypeCnt	= paramTypes.size();
			int identityId 		= -1;
			int updateCount 	= -1;
			//String returnCols[] = { "TXNFILEID" };
			if(paramCnt != paramTypeCnt) {
				Logger.log("Parameter and Type mismatch executeQuery  :  \nsql : " + sql.toString() + " \nparams  : " + params + " \nparamTypes : " + paramTypes, "Repository.java", "Repository", null, Logger.CRITICAL, groupId);
				return updateCount;
			}

			try {

				conn	= setRepositoryConnection(groupId);
				pstmt 	= conn.prepareStatement(sql.toString(), returnCols);

				int datatype = 0;

				for(int i=0; i<paramCnt; i++) {

					Object aVal = null;

					datatype = ((Integer)paramTypes.get(i)).intValue();

					switch(datatype) {
					case STRING_TYPE:
						aVal = (String)params.get(i);
						pstmt.setString(i+1, (String)aVal);
						break;
					case INTEGER_TYPE:
						aVal = Integer.parseInt(""+params.get(i));
						pstmt.setInt(i+1, ((Integer)aVal).intValue());
						break;
					case DATE_TYPE:
						aVal = (String)params.get(i);
						java.text.SimpleDateFormat dateFormat = new java.text.SimpleDateFormat("yyyy-MM-dd");
						java.util.Date convertedDate = dateFormat.parse(""+params.get(i));
						//Logger.log("executeBatch PreparedStatement  convertedDate : " + convertedDate, "Repository.java", "Repository", null, Logger.SQL);
						pstmt.setDate(i+1, new java.sql.Date(convertedDate.getTime()));
						break;
					case FLOAT_TYPE:
						aVal = (Float)params.get(i);
						pstmt.setFloat(i+1, ((Float)aVal).floatValue());
						break;
					case DOUBLE_TYPE:
						aVal = (Double)params.get(i);
						pstmt.setDouble(i+1, ((Double)aVal).doubleValue());
						break;
					case FILE_TYPE:                    	
                    	aVal = new ByteArrayInputStream((byte[]) (params.get(i)));                    	
                    	//aVal = (FileInputStream)params.get(i);
						pstmt.setBinaryStream(i+1, (InputStream)aVal);
                        break;
					}
				}
//				pstmt.setTimestamp(1, 
//					    new java.sql.Timestamp(new java.util.Date().getTime()));                           
//				pstmt.setString(2, "TXNFILEID");
				identityId = pstmt.executeUpdate();

				
				if(identityId == 0) {
					identityId = -1;
				}
				else{
					rs = pstmt.getGeneratedKeys();
					rs.next();
					identityId = rs.getInt(1);
					
				}
			}
			catch (SQLException sqle){

				identityId = -1;
				Logger.log("Exception occured in retrieveIdentity : Err-Code : " +sqle.getErrorCode() + "\n Query : " + sql.toString() + " \nparams  : " + params + " \nparamTypes : " + paramTypes, "Repository.java", "Repository", sqle, Logger.CRITICAL, groupId);
			}
			catch(Exception e) {

				identityId = -1;
				Logger.log("Exception occured in retrieveIdentity : " + sql.toString() + " \nparams  : " + params + " \nparamTypes : " + paramTypes, "Repository.java", "Repository", e, Logger.CRITICAL, groupId);
			}
			finally {
				closesDataBaseObjects(sql, groupId, conn, null, pstmt, null, rs);
			}
			
			long elapsedTime = System.currentTimeMillis() - startTime;
	
			Logger.log("Elapsed Time : " + elapsedTime + "\nsql : " + sql.toString() + " \nparams  : " + params + " \nparamTypes : " + paramTypes, "Repository.java", "Queries", null, Logger.SQL, groupId);

			long MAX_ELAPSED_TIME = EnvProperties.getValue("MAX_ELAPSED_TIME",groupId) == null ? (EnvProperties.getValue("MAX_ELAPSED_TIME") == null ? 1000 : Long.parseLong(EnvProperties.getValue("MAX_ELAPSED_TIME"))) : Long.parseLong(EnvProperties.getValue("MAX_ELAPSED_TIME",groupId));
			
			if(elapsedTime > MAX_ELAPSED_TIME)
			{
				Logger.log("Elapsed Time : " + elapsedTime + "\nsql : " + sql.toString() + " \nparams  : " + params + " \nparamTypes : " + paramTypes, "MAX_Repository.java", "MAX_Queries", null, Logger.SQL, groupId);
			}
			
			return identityId;
		}
	  
	  public int retrieveIdentityPostgre(StringBuffer sql, ArrayList<Object> params,ArrayList<Integer> paramTypes,String groupId,String [] returnCols) throws Throwable {

		  	Logger.log("groupId : " + groupId + "\nsql : " + sql.toString()+ "\nparams :"+ params + "\nparamTypes :"+paramTypes, "Repository.java", "Repository_"+groupId, null, Logger.SQL, groupId);
			long startTime = System.currentTimeMillis();

			Connection conn 	= null;
			PreparedStatement pstmt = null;
			ResultSet rs 		= null;
			int paramCnt		= params.size();
			int paramTypeCnt	= paramTypes.size();
			int identityId 		= -1;
			int updateCount 	= -1;
			//String returnCols[] = { "TXNFILEID" };
			if(paramCnt != paramTypeCnt) {
				Logger.log("Parameter and Type mismatch executeQuery  :  \nsql : " + sql.toString() + " \nparams  : " + params + " \nparamTypes : " + paramTypes, "Repository.java", "Repository", null, Logger.CRITICAL, groupId);
				return updateCount;
			}

			try {

				conn	= setRepositoryConnection(groupId);
				
				String finalSql = sql.toString();
				 
				finalSql = finalSql + " RETURNING " + returnCols[0];
			        
				pstmt = conn.prepareStatement(finalSql);
				
				int datatype = 0;

				for(int i=0; i<paramCnt; i++) {
					
					Object param = params.get(i);
		            datatype = ((Integer)paramTypes.get(i)).intValue();
		            int idx = i + 1;

		            if (param instanceof String && ((String) param).trim().isEmpty()) {
		                pstmt.setNull(idx, sqlTypeFromCustom(datatype));
		                continue;
		            }
		            
					Object aVal = null;

					switch(datatype) {
					case STRING_TYPE:
						aVal = (String)params.get(i);
						pstmt.setString(i+1, (String)aVal);
						break;
					case INTEGER_TYPE:
						aVal = Integer.parseInt(""+params.get(i));
						pstmt.setInt(i+1, ((Integer)aVal).intValue());
						break;
					case DATE_TYPE:
						aVal = (String)params.get(i);
						java.text.SimpleDateFormat dateFormat = new java.text.SimpleDateFormat("yyyy-MM-dd");
						java.util.Date convertedDate = dateFormat.parse(""+params.get(i));
						//Logger.log("executeBatch PreparedStatement  convertedDate : " + convertedDate, "Repository.java", "Repository", null, Logger.SQL);
						pstmt.setDate(i+1, new java.sql.Date(convertedDate.getTime()));
						break;
					case FLOAT_TYPE:
						aVal = (Float)params.get(i);
						pstmt.setFloat(i+1, ((Float)aVal).floatValue());
						break;
					case DOUBLE_TYPE:
						aVal = (Double)params.get(i);
						pstmt.setDouble(i+1, ((Double)aVal).doubleValue());
						break;
					case FILE_TYPE:                    	
                  	aVal = new ByteArrayInputStream((byte[]) (params.get(i)));                    	
                  	//aVal = (FileInputStream)params.get(i);
						pstmt.setBinaryStream(i+1, (InputStream)aVal);
                      break;
					}
				}
//				pstmt.setTimestamp(1, 
//					    new java.sql.Timestamp(new java.util.Date().getTime()));                           
//				pstmt.setString(2, "TXNFILEID");
				rs = pstmt.executeQuery();
				
				if (rs.next()) {
		            identityId = rs.getInt(1);
		        }
				
			}
			catch (SQLException sqle){

				identityId = -1;
				Logger.log("Exception occured in retrieveIdentity : Err-Code : " +sqle.getErrorCode() + "\n Query : " + sql.toString() + " \nparams  : " + params + " \nparamTypes : " + paramTypes, "Repository.java", "Repository", sqle, Logger.CRITICAL, groupId);
			}
			catch(Exception e) {

				identityId = -1;
				Logger.log("Exception occured in retrieveIdentity : " + sql.toString() + " \nparams  : " + params + " \nparamTypes : " + paramTypes, "Repository.java", "Repository", e, Logger.CRITICAL, groupId);
			}
			finally {
				closesDataBaseObjects(sql, groupId, conn, null, pstmt, null, rs);
			}
			
			long elapsedTime = System.currentTimeMillis() - startTime;
	
			Logger.log("Elapsed Time : " + elapsedTime + "\nsql : " + sql.toString() + " \nparams  : " + params + " \nparamTypes : " + paramTypes, "Repository.java", "Queries", null, Logger.SQL, groupId);

			long MAX_ELAPSED_TIME = EnvProperties.getValue("MAX_ELAPSED_TIME",groupId) == null ? (EnvProperties.getValue("MAX_ELAPSED_TIME") == null ? 1000 : Long.parseLong(EnvProperties.getValue("MAX_ELAPSED_TIME"))) : Long.parseLong(EnvProperties.getValue("MAX_ELAPSED_TIME",groupId));
			
			if(elapsedTime > MAX_ELAPSED_TIME)
			{
				Logger.log("Elapsed Time : " + elapsedTime + "\nsql : " + sql.toString() + " \nparams  : " + params + " \nparamTypes : " + paramTypes, "MAX_Repository.java", "MAX_Queries", null, Logger.SQL, groupId);
			}
			
			return identityId;
		}
	  
	    private int sqlTypeFromCustom(int customType) {

		    switch (customType) {
		        case STRING_TYPE:
		            return java.sql.Types.VARCHAR;
		        case INTEGER_TYPE:
		            return java.sql.Types.BIGINT;
		        case DATE_TYPE:
		            return java.sql.Types.DATE;
		        case FLOAT_TYPE:
		            return java.sql.Types.FLOAT;
		        case DOUBLE_TYPE:
		            return java.sql.Types.DOUBLE;
		        case FILE_TYPE:
		            return java.sql.Types.BINARY;
		        default:
		            return java.sql.Types.VARCHAR;
		    }
		}

	  public long retrieveIdentityOracle2(StringBuffer sql, ArrayList<Object> params,ArrayList<Integer> paramTypes,String groupId,String [] returnCols) throws Throwable {

			Logger.log("groupId : " + groupId + "\nsql : " + sql.toString()+ "\nparams :"+ params + "\nparamTypes :"+paramTypes, "Repository.java", "Repository_"+groupId, null, Logger.SQL, groupId);
			long startTime = System.currentTimeMillis();

			Connection conn 	= null;
			PreparedStatement pstmt = null;
			ResultSet rs 		= null;
			int paramCnt		= params.size();
			int paramTypeCnt	= paramTypes.size();
			long identityId 	= -1;
			int updateCount 	= -1;
			//String returnCols[] = { "TXNFILEID" };
			if(paramCnt != paramTypeCnt) {
				Logger.log("Parameter and Type mismatch executeQuery  :  \nsql : " + sql.toString() + " \nparams  : " + params + " \nparamTypes : " + paramTypes, "Repository.java", "Repository", null, Logger.CRITICAL, groupId);
				return updateCount;
			}

			try {

				conn	= setRepositoryConnection(groupId);
				pstmt 	= conn.prepareStatement(sql.toString(), returnCols);

				int datatype = 0;

				for(int i=0; i<paramCnt; i++) {

					Object aVal = null;

					datatype = ((Integer)paramTypes.get(i)).intValue();

					switch(datatype) {
					case STRING_TYPE:
						aVal = (String)params.get(i);
						pstmt.setString(i+1, (String)aVal);
						break;
					case INTEGER_TYPE:
						aVal = Integer.parseInt(""+params.get(i));
						pstmt.setInt(i+1, ((Integer)aVal).intValue());
						break;
					case DATE_TYPE:
						aVal = (String)params.get(i);
						java.text.SimpleDateFormat dateFormat = new java.text.SimpleDateFormat("yyyy-MM-dd");
						java.util.Date convertedDate = dateFormat.parse(""+params.get(i));
						//Logger.log("executeBatch PreparedStatement  convertedDate : " + convertedDate, "Repository.java", "Repository", null, Logger.SQL);
						pstmt.setDate(i+1, new java.sql.Date(convertedDate.getTime()));
						break;
					case FLOAT_TYPE:
						aVal = (Float)params.get(i);
						pstmt.setFloat(i+1, ((Float)aVal).floatValue());
						break;
					case DOUBLE_TYPE:
						aVal = (Double)params.get(i);
						pstmt.setDouble(i+1, ((Double)aVal).doubleValue());
						break;
					case FILE_TYPE:                    	
                    	aVal = new ByteArrayInputStream((byte[]) (params.get(i)));                    	
                    	//aVal = (FileInputStream)params.get(i);
						pstmt.setBinaryStream(i+1, (InputStream)aVal);
                        break;
					}
				}
//				pstmt.setTimestamp(1, 
//					    new java.sql.Timestamp(new java.util.Date().getTime()));                           
//				pstmt.setString(2, "TXNFILEID");
				identityId = pstmt.executeUpdate();

				
				if(identityId == 0) {
					identityId = -1;
				}
				else{
					rs = pstmt.getGeneratedKeys();
					rs.next();
					identityId = rs.getLong(1);
					
				}
			}
			catch (SQLException sqle){

				identityId = -1;
				Logger.log("Exception occured in retrieveIdentity : Err-Code : " +sqle.getErrorCode() + "\n Query : " + sql.toString() + " \nparams  : " + params + " \nparamTypes : " + paramTypes, "Repository.java", "Repository", sqle, Logger.CRITICAL, groupId);
			}
			catch(Exception e) {

				identityId = -1;
				Logger.log("Exception occured in retrieveIdentity : " + sql.toString() + " \nparams  : " + params + " \nparamTypes : " + paramTypes, "Repository.java", "Repository", e, Logger.CRITICAL, groupId);
			}
			finally {
				closesDataBaseObjects(sql, groupId, conn, null, pstmt, null, rs);
			}

			long elapsedTime = System.currentTimeMillis() - startTime;
			
			Logger.log("Elapsed Time : " + elapsedTime + "\nsql : " + sql.toString() + " \nparams  : " + params + " \nparamTypes : " + paramTypes, "Repository.java", "Queries", null, Logger.SQL, groupId);

			long MAX_ELAPSED_TIME = EnvProperties.getValue("MAX_ELAPSED_TIME",groupId) == null ? (EnvProperties.getValue("MAX_ELAPSED_TIME") == null ? 1000 : Long.parseLong(EnvProperties.getValue("MAX_ELAPSED_TIME"))) : Long.parseLong(EnvProperties.getValue("MAX_ELAPSED_TIME",groupId));
			
			if(elapsedTime > MAX_ELAPSED_TIME)
			{
				Logger.log("Elapsed Time : " + elapsedTime + "\nsql : " + sql.toString() + " \nparams  : " + params + " \nparamTypes : " + paramTypes, "MAX_Repository.java", "MAX_Queries", null, Logger.SQL, groupId);
			}
			
			return identityId;
		}
	  
		public long retrieveIdentity2(StringBuffer sql, ArrayList<Object> params,ArrayList<Integer> paramTypes,String groupId) throws Throwable {
			
			//Logger.log("groupId : " + groupId + "\nsql : " + (sql == null ? "null" : sql.toString()).trim().replaceAll("\\s+", " "), "Repository.java", "Queries_"+groupId, null, Logger.SQL);
			String finalSql = SQLRepository.getSqlWithDate2(groupId, sql);
			
			Logger.log("groupId : " + groupId + "\nsql : " + finalSql+ "\nparams :"+ params + "\nparamTypes :"+paramTypes, "Repository.java", "Repository_"+groupId, null, Logger.SQL, groupId);
			long startTime = System.currentTimeMillis();
	  
			Connection conn 	= null;
			PreparedStatement pstmt = null;
			ResultSet rs 		= null;
			int paramCnt		= params.size();
			int paramTypeCnt	= paramTypes.size();
			long identityId 	= -1;		
			int updateCount 	= -1;

			if(paramCnt != paramTypeCnt) {
				Logger.log("Parameter and Type mismatch executeQuery  :  \nsql : " + (sql == null ? "null" : sql.toString()).trim().replaceAll("\\s+", " ") + " \nparams  : " + params + " \nparamTypes : " + paramTypes, "Repository.java", "Repository_"+groupId, null, Logger.CRITICAL, groupId);
				return updateCount;
			}

			try {

				conn	= setRepositoryConnection(groupId);
				pstmt 	= conn.prepareStatement(finalSql, Statement.RETURN_GENERATED_KEYS);

				int datatype = 0;

				for(int i=0; i<paramCnt; i++) {
					
					Object aVal = null;

					datatype = ((Integer)paramTypes.get(i)).intValue();

					switch(datatype) {
						case STRING_TYPE:
							aVal = (String)params.get(i);
							pstmt.setString(i+1, (String)aVal);
							break;
						case INTEGER_TYPE:
							aVal = Integer.parseInt(""+params.get(i));
							pstmt.setInt(i+1, ((Integer)aVal).intValue());
							break;
						case DATE_TYPE:
							aVal = (String)params.get(i);
							java.text.SimpleDateFormat dateFormat = new java.text.SimpleDateFormat("yyyy-MM-dd"); 
							java.util.Date convertedDate = dateFormat.parse(""+params.get(i));
							//Logger.log("executeBatch PreparedStatement  convertedDate : " + convertedDate, "Repository.java", "Repository_"+groupId, null, Logger.SQL);
							pstmt.setDate(i+1, new java.sql.Date(convertedDate.getTime()));
							break;
						case FLOAT_TYPE:
							aVal = (Float)params.get(i);
							pstmt.setFloat(i+1, ((Float)aVal).floatValue());
							break;
						case DOUBLE_TYPE:
							aVal = (Double)params.get(i);
							pstmt.setDouble(i+1, ((Double)aVal).doubleValue());
							break;
						case FILE_TYPE:                    	
	                    	aVal = new ByteArrayInputStream((byte[]) (params.get(i)));                    	
	                    	//aVal = (FileInputStream)params.get(i);
							pstmt.setBinaryStream(i+1, (InputStream)aVal);
	                        break;
					}
				}

				identityId = pstmt.executeUpdate();			

				if(identityId == 0) {
					identityId = -1;	
				}
				else {
					rs = pstmt.getGeneratedKeys(); 
					rs.next();
					identityId = rs.getLong(1); 
				}
			}
			catch (SQLException sqle) {

				identityId = -1;
				Logger.log("Exception occured in retrieveIdentity2 : Err-Code : " +sqle.getErrorCode() + "\n Query : " + (sql == null ? "null" : finalSql).trim().replaceAll("\\s+", " ") + " \nparams  : " + params + " \nparamTypes : " + paramTypes, "Repository.java", "Repository_"+groupId, sqle, Logger.CRITICAL, groupId);
			}
			catch(Exception e) {

				identityId = -1;
				Logger.log("Exception occured in retrieveIdentity2 : " + (sql == null ? "null" : finalSql).trim().replaceAll("\\s+", " ") + " \nparams  : " + params + " \nparamTypes : " + paramTypes, "Repository.java", "Repository_"+groupId, e, Logger.CRITICAL, groupId);
			}
			finally {
				closesDataBaseObjects(sql, groupId, conn, null, pstmt, null, rs);
			}
			
			long elapsedTime = System.currentTimeMillis() - startTime;
			
			Logger.log("Elapsed Time : " + elapsedTime + "\nsql : " + (sql == null ? "null" : finalSql).trim().replaceAll("\\s+", " ") + " \nparams  : " + params + " \nparamTypes : " + paramTypes, "Repository.java", "Queries_"+groupId, null, Logger.SQL, groupId);

			long MAX_ELAPSED_TIME = EnvProperties.getValue("MAX_ELAPSED_TIME",groupId) == null ? (EnvProperties.getValue("MAX_ELAPSED_TIME") == null ? 1000 : Long.parseLong(EnvProperties.getValue("MAX_ELAPSED_TIME"))) : Long.parseLong(EnvProperties.getValue("MAX_ELAPSED_TIME",groupId));
			
			if(elapsedTime > MAX_ELAPSED_TIME)
			{
				Logger.log("Elapsed Time : " + elapsedTime + "\nsql : " + (sql == null ? "null" : finalSql).trim().replaceAll("\\s+", " ") + " \nparams  : " + params + " \nparamTypes : " + paramTypes, "MAX_Repository.java", "MAX_Queries_"+groupId, null, Logger.SQL, groupId);
			}
			
			return identityId;
		}
	  
    /**
     * This method will be used for INSERT/UPDATE/DELETE statements
     * This is used for BATCH processing
     * this uses normal java.sql.Statement object
     * @param ArrayList of sql
     */        
	  public int executeBatch(ArrayList<String> values,String groupId) throws Throwable {
		  
		Logger.log("groupId : "+groupId +"inside executeBatch : "+values, "Repository.java", "Repository_"+groupId, null, Logger.SQL, groupId);
    	Connection conn=null;
    	Statement stmt = null;
        int vecsize 	= values.size();
		String sqlQuery = "";
		int updateCount = 0;
		
		long startTime = System.currentTimeMillis();

        try {
            //conn 		= setRepositoryConnection();
            conn 		= setAutoCommitFalse(groupId);
			Logger.log("executeBatch() after setAutoCommitFalse()", "Repository.java", "Repository_"+groupId, null, Logger.SQL, groupId);
			stmt 		= conn.createStatement();

			for(int i=0; i<vecsize; i++){
				
			    sqlQuery = (String) values.get(i);
			    
			    if("IUK".equals(groupId) || "ICA".equals(groupId) || "ISG".equals(groupId) || "IUS".equals(groupId))
			    	sqlQuery = sqlQuery.toString().replaceAll("GETDATE", "dbo.GETDATE2").replaceAll("CURRENT_TIMESTAMP", "dbo.GETDATE2()");
			    //else if("AU".equals(groupId) && "ORACLE".equals(getDatabaseType(groupId)))
			    	//sqlQuery = sqlQuery.toString().replaceAll("GETDATE", "GETDATE2").replaceAll("CURRENT_TIMESTAMP", "GETDATE2()").replaceAll("LOCALTIMESTAMP", "GETDATE2()").replaceAll("SYSDATE", "GETDATE2()");
			    
	    	    Logger.log("executeBatch() Query is "+ i +" "+ sqlQuery, "Repository.java", "Repository_"+groupId, null, Logger.SQL, groupId);						   
			    stmt.executeUpdate(sqlQuery);
			}
			
            conn.commit();
        }
        catch (SQLException sqle){
			
        	updateCount = -1;
		 	Logger.log("Error in executeBatch : Err-Code : " + sqle.getErrorCode() + "\n  Query : " + sqlQuery, "Repository.java", "Repository_"+groupId, sqle, Logger.CRITICAL, groupId);
			conn.rollback();
			Logger.log("Error in executeBatch :after rollback", "Repository.java", "Repository_"+groupId, sqle, Logger.CRITICAL, groupId);
			throw new SQLException();
        }
		catch(Exception e) {

			updateCount = -1;
		 	Logger.log("Error in executeBatch : " + sqlQuery, "Repository.java", "Repository_"+groupId, e, Logger.CRITICAL, groupId);
			conn.rollback();
			Logger.log("Error in executeBatch :after rollback", "Repository.java", "Repository_"+groupId, e, Logger.CRITICAL, groupId);
			throw new SQLException();
        }
	    finally {
			closesDataBaseObjects(new StringBuffer(sqlQuery), groupId, conn, stmt, null, null, null);
		}
        
        long elapsedTime = System.currentTimeMillis() - startTime;
		
		//Logger.log("Elapsed Time : " + elapsedTime + "\nsql : " + (sqlQuery == null ? "null" : sqlQuery).trim().replaceAll("\\s+", " "), "Repository.java", "Queries_"+groupId, null, Logger.SQL, groupId);

		long MAX_ELAPSED_TIME = EnvProperties.getValue("MAX_ELAPSED_TIME",groupId) == null ? (EnvProperties.getValue("MAX_ELAPSED_TIME") == null ? 1000 : Long.parseLong(EnvProperties.getValue("MAX_ELAPSED_TIME"))) : Long.parseLong(EnvProperties.getValue("MAX_ELAPSED_TIME",groupId));
		
		if(elapsedTime > MAX_ELAPSED_TIME)
		{
			Logger.log("Elapsed Time : " + elapsedTime + "\nsql : " + (sqlQuery == null ? "null" : sqlQuery).trim().replaceAll("\\s+", " "), "Repository.java", "MAX_Queries_"+groupId, null, Logger.SQL, groupId);
		}
		
        return updateCount;
    }

    /**
     * This method will be used for INSERT/UPDATE/DELETE statements
     * this uses java.sql.PreparedStatement object
     * @param sql The Prepared SQL query string
     * @param params The parameters to be used in the prepared SQL
     * @param paramTypes The parameter types of the params
     */
     public int executeQuery(StringBuffer sql,ArrayList<Object> params,ArrayList<Integer> paramTypes,String groupId) throws Throwable {
		
    	String finalSql = SQLRepository.getSqlWithDate2(groupId, sql);
    	//Logger.log("groupId : " + groupId + "\nPreparedStatement executeQuery  :  \nsql : " + (sql == null ? "null" : sql.toString()).trim().replaceAll("\\s+", " ") + " \nparams  : " + params + " \nparamTypes : " + paramTypes, "Repository.java", "Repository_"+groupId, null, Logger.SQL);
    	long startTime = System.currentTimeMillis();
    	 
    	Connection conn=null;
    	PreparedStatement pstmt = null;
    	int updateCount = -1;
        int paramCnt = params.size();
        int paramTypeCnt = paramTypes.size();
         
        if(paramCnt != paramTypeCnt) {
            Logger.log("Parameter and Type mismatch executeQuery  :  \nsql : " + (sql == null ? "null" : finalSql).trim().replaceAll("\\s+", " ") + " \nparams  : " + params + " \nparamTypes : " + paramTypes, "Repository.java", "Repository_"+groupId, null, Logger.CRITICAL, groupId);
            return updateCount;
        }

		try {
		    conn 	= setRepositoryConnection(groupId);
			pstmt 	= conn.prepareStatement(finalSql);
	        
            int datatype = 0;
    			
    		for(int i=0; i<paramCnt; i++) {

				Object aVal = null;
    			
				datatype = ((Integer)paramTypes.get(i)).intValue();
                   
				switch(datatype) {
					case STRING_TYPE:
						aVal = (String)params.get(i);
						pstmt.setString(i+1, (String)aVal);
                        break;
					case INTEGER_TYPE:
                        aVal = Integer.parseInt(""+params.get(i));
						pstmt.setInt(i+1, ((Integer)aVal).intValue());
                        break;
					case DATE_TYPE:
						aVal = (String)params.get(i);
						java.text.SimpleDateFormat dateFormat = new java.text.SimpleDateFormat("yyyy-MM-dd"); 
					    java.util.Date convertedDate = dateFormat.parse(""+params.get(i));
						//Logger.log("executeBatch PreparedStatement  convertedDate : " + convertedDate, "Repository.java", "Repository_"+groupId, null, Logger.SQL);
						pstmt.setDate(i+1, new java.sql.Date(convertedDate.getTime()));
                        break;
                    case FLOAT_TYPE:
                        aVal = (Float)params.get(i);
						pstmt.setFloat(i+1, ((Float)aVal).floatValue());
                        break;
                    case DOUBLE_TYPE:
                        aVal = (Double)params.get(i);
						pstmt.setDouble(i+1, ((Double)aVal).doubleValue());
                        break;
                    case FILE_TYPE:                    	
                    	aVal = new ByteArrayInputStream((byte[]) (params.get(i)));                    	
                    	//aVal = (FileInputStream)params.get(i);
						pstmt.setBinaryStream(i+1, (InputStream)aVal);
                        break;
                    case CLOB_TYPE:
        				aVal = (String)params.get(i);					
        				java.sql.Clob clob = conn.createClob();						
        				clob.setString(1, (String)aVal.toString());						
        				pstmt.setClob(i+1,clob);
        				break;
                    case UNICODE_STRING_TYPE:
                        aVal = (String) params.get(i);
                        // Use setNString for proper Unicode support
                        pstmt.setNString(i + 1, (String) aVal);
                        break;
				}
            }
			
		    updateCount = pstmt.executeUpdate();

			if(updateCount == 0) {
				updateCount = -1;	
			}
        }
		catch (SQLException sqle){
			
			updateCount = -1;	
            Logger.log("Error in executeQuery - PreparedStatement :  Err-Code : " + sqle.getErrorCode() + "\n sql : " + (sql == null ? "null" : finalSql).trim().replaceAll("\\s+", " ") + " \nparams  : " + params + " \nparamTypes : " + paramTypes, "Repository.java", "Repository_"+groupId, sqle, Logger.CRITICAL, groupId);
        }
        catch(Exception e) {
        	updateCount = -1;	
            Logger.log("Error in executeQuery - PreparedStatement :  \nsql : " + (sql == null ? "null" : finalSql).trim().replaceAll("\\s+", " ") + " \nparams  : " + params + " \nparamTypes : " + paramTypes, "Repository.java", "Repository_"+groupId, e, Logger.CRITICAL, groupId);
        }
		finally {
            closesDataBaseObjects(sql, groupId, conn, null, pstmt, null, null);
	    }
        
		long elapsedTime = System.currentTimeMillis() - startTime;
		
		Logger.log("Elapsed Time : " + elapsedTime + "\nPreparedStatement executeQuery  :  \nsql : " + (finalSql == null ? "null" : finalSql.toString()).trim().replaceAll("\\s+", " ") + " \nparams  : " + params + " \nparamTypes : " + paramTypes + " \nupdateCount : " + updateCount, "Repository.java", "Repository_"+groupId, null, Logger.SQL, groupId);
		
		long MAX_ELAPSED_TIME = EnvProperties.getValue("MAX_ELAPSED_TIME",groupId) == null ? (EnvProperties.getValue("MAX_ELAPSED_TIME") == null ? 1000 : Long.parseLong(EnvProperties.getValue("MAX_ELAPSED_TIME"))) : Long.parseLong(EnvProperties.getValue("MAX_ELAPSED_TIME",groupId));
		
		if(elapsedTime > MAX_ELAPSED_TIME)
		{
			Logger.log("Elapsed Time : " + elapsedTime + "\nPreparedStatement executeQuery  :  \nsql : " + (finalSql == null ? "null" : finalSql.toString()).trim().replaceAll("\\s+", " ") + " \nparams  : " + params + " \nparamTypes : " + paramTypes + " \nupdateCount : " + updateCount, "MAX_Repository.java", "MAX_Repository_"+groupId, null, Logger.SQL, groupId);
		}
		
		return updateCount;
    }

    /**
     * This method will be used for INSERT/UPDATE/DELETE statements
     * this uses java.sql.PreparedStatement object
     * This is used for BATCH processing
     * @param sql The Prepared SQL query string
     * @param params The parameters to be used in the prepared SQL
     * @param paramTypes The parameter types of the params
     */
     public int executeBatch(ArrayList sql,ArrayList<ArrayList<Object>> paramsList,ArrayList<ArrayList<Integer>> paramTypesList,String groupId) throws Throwable {
 		
    	//Logger.log("groupId : " + groupId + "\nPreparedStatement executeBatch  :  \nsql : " + sql + " \nparams  : " + paramsList + " \nparamTypes : " + paramTypesList, "Repository.java", "Repository_"+groupId, null, Logger.SQL);
    	long startTime = System.currentTimeMillis(); 		

     	Connection conn=null;
     	PreparedStatement pstmt = null;

 		int qryLength = sql.size();
 		String query = "";
 		
 		int updateCount = 1;
         
 		try {

 			conn 		= setAutoCommitFalse(groupId);
 		    
            for(int i=0; i<qryLength; i++) {

     			ArrayList<Object> params = (ArrayList<Object>)paramsList.get(i);
     			ArrayList<Integer> paramTypes = (ArrayList<Integer>)paramTypesList.get(i);

     			int paramCnt = params.size();
     			int paramTypeCnt = paramTypes.size();
     			if(paramCnt != paramTypeCnt){
     				Logger.log("Parameter and Type mismatch  executeBatch :  \nsql : " + sql + " \nparams  : " + paramsList + " \nparamTypes : " + paramTypesList, "Repository.java", "Repository_"+groupId, null, Logger.CRITICAL, groupId);
     				updateCount = -1;
     				return updateCount;
     			}
 				
 				query = (sql.get(i)).toString();
 				
 				 if("IUK".equals(groupId)  || "ICA".equals(groupId) || "ISG".equals(groupId) || "IUS".equals(groupId))
 					query = query.toString().replaceAll("GETDATE", "dbo.GETDATE2").replaceAll("CURRENT_TIMESTAMP", "dbo.GETDATE2()");
 				 //else if("AU".equals(groupId) && "ORACLE".equals(getDatabaseType(groupId)))
  					//query = query.toString().replaceAll("GETDATE", "GETDATE2").replaceAll("CURRENT_TIMESTAMP", "GETDATE2()").replaceAll("LOCALTIMESTAMP", "GETDATE2()").replaceAll("SYSDATE", "GETDATE2()");
 				 
 				//Logger.log("executeBatch PreparedStatement : query : " + query, "Repository.java", "Repository_"+groupId, null, Logger.SQL);
 				pstmt = conn.prepareStatement(query);
 		
 				int datatype = 0;

 				//Logger.log("executeBatch PreparedStatement : paramCnt : " + paramCnt, "Repository.java", "Repository_"+groupId, null, Logger.SQL);
 					
 				for(int x=0; x<paramCnt; x++) {
 					
 					Object aVal = null;
 					datatype = ((Integer)paramTypes.get(x)).intValue();
 					//Logger.log("executeBatch PreparedStatement  datatype : " + datatype, "Repository.java", "Repository_"+groupId, null, Logger.SQL);
 					   
 					switch(datatype) {
                         case STRING_TYPE:
 							aVal = (String)params.get(x);
 							pstmt.setString(x+1, (String)aVal);
                             break;
 						case INTEGER_TYPE:
 							aVal = Integer.parseInt(""+params.get(x));
 							pstmt.setInt(x+1, ((Integer)aVal).intValue());
                             break;
 						case DATE_TYPE:
 							aVal = (String)params.get(x);
							java.text.SimpleDateFormat dateFormat = new java.text.SimpleDateFormat("yyyy-MM-dd"); 
						    java.util.Date convertedDate = dateFormat.parse(""+params.get(x));
							//Logger.log("executeBatch PreparedStatement  convertedDate : " + convertedDate, "Repository.java", "Repository_"+groupId, null, Logger.SQL);
							pstmt.setDate(x+1, new java.sql.Date(convertedDate.getTime()));
                            break;
 						case FLOAT_TYPE:
 							aVal = (Float)params.get(x);
 							pstmt.setFloat(x+1, ((Float)aVal).floatValue());
                             break;
 						case DOUBLE_TYPE:
 							aVal = (Double)params.get(x);
 							pstmt.setDouble(x+1, ((Double)aVal).doubleValue());
                             break;
 						case FILE_TYPE:                    	
 	                    	aVal = new ByteArrayInputStream((byte[]) (params.get(i)));                    	
 	                    	//aVal = (FileInputStream)params.get(i);
 							pstmt.setBinaryStream(i+1, (InputStream)aVal);
 	                        break;
 						case CLOB_TYPE:
 							aVal = (String)params.get(i);					
 							java.sql.Clob clob = conn.createClob();						
 							clob.setString(1, (String)aVal.toString());						
 							pstmt.setClob(i+1,clob);
 							break;
                     }

 					//Logger.log("executeBatch PreparedStatement  aVal : " + aVal, "Repository.java", "Repository_"+groupId, null, Logger.SQL);
 				}//end qry loop	
 			    
                 //pstmt.addBatch();
 				pstmt.executeUpdate();
 				pstmt.clearParameters();
 				pstmt.close();
 				pstmt = null;
             }
 			
             //updateCounts = pstmt.executeBatch();
 			conn.commit(); 

 			//Logger.log("executeBatch PreparedStatement commit : ", "Repository.java", "Repository_"+groupId, null, Logger.SQL);
 		}
 		catch (SQLException sqle){
 			if(pstmt != null)
       		 pstmt.close();
       	 
			conn.rollback();
			updateCount = -1;
           Logger.log("Error in executeBatch - PreparedStatement  Err-Code : " + sqle.getErrorCode() + " \nsql : " + sql + " \nparams  : " + paramsList + " \nparamTypes : " + paramTypesList, "Repository.java", "Repository_"+groupId, sqle, Logger.CRITICAL, groupId);
        }
         catch(Exception e) {
        	 if(pstmt != null)
        		 pstmt.close();
        	 
 			conn.rollback();
 			updateCount = -1;
            Logger.log("Error in executeBatch - PreparedStatement   :  \nsql : " + sql + " \nparams  : " + paramsList + " \nparamTypes : " + paramTypesList, "Repository.java", "Repository_"+groupId, e, Logger.CRITICAL, groupId);
         }
 		finally {
 			closesDataBaseObjects(new StringBuffer(query), groupId, conn, null, pstmt, null, null);
 	    }
        
 		Logger.log("Elapsed Time : " + (System.currentTimeMillis() - startTime) + "\nPreparedStatement executeBatch  :  \nsql : " + sql + " \nparams  : " + paramsList + " \nparamTypes : " + paramTypesList, "Repository.java", "Repository_"+groupId, null, Logger.WARNING, groupId);
 		
 		return updateCount;
     }     
     
     //Procedure Calls
     
     //Procedure to get userId     
     public int GetNewSeqVal_SEQ_UserMaster_userId(String groupId) throws Throwable {
 		
    	Logger.log("groupId : "+groupId+" inside GetNewSeqVal_SEQ_UserMaster_userId ", "Repository.java", "Repository_"+groupId, null, Logger.SQL, groupId);
 		Connection conn=null;
 		CallableStatement proc_stmt = null;
 		int userId = -1;
         
     	conn = setRepositoryConnection(groupId);
 		        
 		try {
 			if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
 			{
 				proc_stmt	= conn.prepareCall("{call GetNewSeqVal_UserID(?)}");   	 			
 	   	 		
   	 		    proc_stmt.registerOutParameter(1, java.sql.Types.INTEGER);
   	 			
   	 			proc_stmt.executeUpdate();	
 			}
 			else if ("POSTGRE".equals(SQLRepository.getDatabaseType(groupId)))
 			{
 				proc_stmt = conn.prepareCall("{? = call get_next_usermaster_userid()}");
 		        proc_stmt.registerOutParameter(1, java.sql.Types.INTEGER);
 		        proc_stmt.execute();
 			}
 			else
 			{
	 			proc_stmt	= conn.prepareCall("{? = call  GetNewSeqVal_SEQ_UserMaster_userId}");
	 			
	 			// Register the type of the return value
	 		    proc_stmt.registerOutParameter(1, java.sql.Types.INTEGER);
	 			
	 			proc_stmt.execute();
 			}
 			userId = proc_stmt.getInt(1);
 		}
 		catch (SQLException sqle){
 			Logger.log("Exception occured in GetNewSeqVal_SEQ_UserMaster_userId ", "Repository.java", "Repository_"+groupId, sqle, Logger.CRITICAL, groupId);
 			userId = -1;
        }
 		catch(Exception e) {

 			Logger.log("Exception occured in GetNewSeqVal_SEQ_UserMaster_userId ", "Repository.java", "Repository_"+groupId, e, Logger.CRITICAL, groupId);
 			userId = -1;
 		}
 		finally {
 			
 			try{
 				
 				proc_stmt.close();
 			}
 			catch(Exception e) {
 				
 				Logger.log("Exception occured in GetNewSeqVal_SEQ_UserMaster_userId While closing STATEMENT ", "Repository.java", "Repository_"+groupId, e, Logger.CRITICAL, groupId);
 			}			
 			
 			proc_stmt=null;
 			
 			try{
 				
 				conn.close();
 			}
 			catch(Exception e) {
 				
 				Logger.log("Exception occured in callProcedure While closing CONNECTION ", "Repository.java", "Repository_"+groupId, e, Logger.CRITICAL, groupId);
 			}	
 			
 			conn=null;
 			closeRepositoryConnection(conn);
 		}

 		return userId;
     }
     //End Procedure Calls



	 //Read Query from Property File
	 /**
     * This method will be used for SELECT statements
     * It will use java.sql.PreparedStatements for execution
     * This should be used for queries that are fired repeatedly
     * @param sql The Prepared SQL query string
     * @param params The parameters to be used in the prepared SQL
     * @param paramTypes The parameter types of the params
     */
	public ArrayList<String[]> getRepositoryItemsFromFile(String queryName, ArrayList<Object> params, ArrayList<Integer> paramTypes,String groupId) throws Throwable {
     
		//Logger.log("groupId : " + groupId + "\nPreparedStatement getRepositoryItemsFromFile  : \nqueryNme : " + queryName + "\nparams  : " + params + " \nparamTypes : " + paramTypes, "Repository.java", "Repository_"+groupId, null, Logger.SQL);
		long startTime = System.currentTimeMillis();
		ArrayList<String[]> result = new ArrayList<String[]>();
		String sql = null;
		StringBuffer query = new StringBuffer();
	
		try
		{
			if("ORACLE".equals(getDatabaseType(groupId))) {
				sql = EnvProperties.getPropertyValue(Constants.configFilePath + "transfer.queries.oracle.properties", queryName);
			} 
			else if("POSTGRE".equals(getDatabaseType(groupId))) {
				sql = EnvProperties.getPropertyValue(Constants.configFilePath + "transfer.queries.postgre.properties", queryName);
			}else {
				sql = EnvProperties.getPropertyValue(Constants.configFilePath + "transfer.queries.properties", queryName);
			}
			
			if(null == sql)
				Logger.log("Elapsed Time : " + (System.currentTimeMillis() - startTime) + "\nPreparedStatement getRepositoryItemsFromFile  : \nqueryNme : " + queryName + "\nparams  : " + params + " \nparamTypes : " + paramTypes, "Repository.java", "Repository_"+groupId, null, Logger.CRITICAL, groupId);
			else
			{
				query = query.append(sql);
				result = getRepositoryItemsWithHeader(query, params, paramTypes,groupId);
			}
		}
		catch(Throwable t)
		{
			Logger.log("PreparedStatement executeQueryFromFile  error in get query ", "Repository.java", "Repository_"+groupId, t, Logger.CRITICAL, groupId); 
			return result;
		}
		
		if(null != sql)
			Logger.log("Elapsed Time : " + (System.currentTimeMillis() - startTime) + "\nPreparedStatement getRepositoryItemsFromFile  : \nsql : " + sql + "\nparams  : " + params + " \nparamTypes : " + paramTypes, "Repository.java", "Repository_"+groupId, null, Logger.SQL, groupId);
		
        return result;
    }

	//Read Query from Property File
	 /**
    * This method will be used for SELECT statements
    * It will use java.sql.PreparedStatements for execution
    * This should be used for queries that are fired repeatedly
    * @param sql The Prepared SQL query string
    * @param params The parameters to be used in the prepared SQL
    * @param paramTypes The parameter types of the params
    */
	public ArrayList<String[]> getRepositoryItemsFromFileWithoutHeader(String queryName, ArrayList<Object> params, ArrayList<Integer> paramTypes,String groupId) throws Throwable {
    
		//Logger.log("groupId : " + groupId + "\nPreparedStatement getRepositoryItemsFromFileWithoutHeader  : \nqueryName : " + queryName + "\nparams  : " + params + " \nparamTypes : " + paramTypes, "Repository.java", "Repository_"+groupId, null, Logger.SQL);
		long startTime = System.currentTimeMillis();
		ArrayList<String[]> result = new ArrayList<String[]>();
		String sql = null;
		StringBuffer query = new StringBuffer();
	
		try
		{
			if("ORACLE".equals(getDatabaseType(groupId))) {
				sql = EnvProperties.getPropertyValue(Constants.configFilePath + "transfer.queries.oracle.properties", queryName);
			} 
			else if("POSTGRE".equals(getDatabaseType(groupId))) {
				sql = EnvProperties.getPropertyValue(Constants.configFilePath + "transfer.queries.postgre.properties", queryName);
			}
			else {
				sql = EnvProperties.getPropertyValue(Constants.configFilePath + "transfer.queries.properties", queryName);
			}
			
			if(null == sql)
				Logger.log("Elapsed Time : " + (System.currentTimeMillis() - startTime) + "\nPreparedStatement getRepositoryItemsFromFile  : \nqueryNme : " + queryName + "\nparams  : " + params + " \nparamTypes : " + paramTypes, "Repository.java", "Repository_"+groupId, null, Logger.CRITICAL, groupId);
			else
			{
				query = query.append(sql);
				result = getRepositoryItems(query, params, paramTypes,groupId);
			}
		}
		catch(Throwable t)
		{
			Logger.log("PreparedStatement getRepositoryItemsFromFileWithoutHeader  error in get query ", "Repository.java", "Repository_"+groupId, t, Logger.CRITICAL, groupId); 
			return result;
		}
		
		if(null != sql)
			Logger.log("Elapsed Time : " + (System.currentTimeMillis() - startTime) + "\nPreparedStatement getRepositoryItemsFromFile  : \nsql : " + sql + "\nparams  : " + params + " \nparamTypes : " + paramTypes, "Repository.java", "Repository_"+groupId, null, Logger.SQL, groupId);
		
       return result;
   }

     /**
     * This method will be used for INSERT/UPDATE/DELETE statements
     * this uses java.sql.PreparedStatement object
     * @param sql The Prepared SQL query string
     * @param params The parameters to be used in the prepared SQL
     * @param paramTypes The parameter types of the params
     */
     public int executeQueryFromFile(String queryName, ArrayList<Object> params, ArrayList<Integer> paramTypes,String groupId) throws Throwable {
	
    	//Logger.log("groupId : " + groupId + "\nPreparedStatement executeQueryFromFile  : \nqueryName : " + queryName + "\nparams  : " + params + " \nparamTypes : " + paramTypes, "Repository.java", "Repository_"+groupId, null, Logger.SQL);
    	long startTime = System.currentTimeMillis();
        int updateCount = -1;
		String sql = null;
	
		try
		{
			if("ORACLE".equals(getDatabaseType(groupId))) {
				sql = EnvProperties.getPropertyValue(Constants.configFilePath + "transfer.queries.oracle.properties", queryName);
			} else if("POSTGRE".equals(getDatabaseType(groupId))) {
				sql = EnvProperties.getPropertyValue(Constants.configFilePath + "transfer.queries.postgre.properties", queryName);
			}
			else {
				sql = EnvProperties.getPropertyValue(Constants.configFilePath + "transfer.queries.properties", queryName);
			}
			
			if(null == sql)
				Logger.log("Elapsed Time : " + (System.currentTimeMillis() - startTime) + "\nPreparedStatement executeQueryFromFile  : \nqueryName : " + queryName + "\nparams  : " + params + " \nparamTypes : " + paramTypes, "Repository.java", "Repository_"+groupId, null, Logger.CRITICAL, groupId);
			else
				executeQueryFromFile(sql, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("PreparedStatement executeQueryFromFile  error in get query ", "Repository.java", "Repository_"+groupId, t, Logger.CRITICAL, groupId); 
			return updateCount;
		}
		
		if(null != sql)
			Logger.log("Elapsed Time : " + (System.currentTimeMillis() - startTime) + "\nPreparedStatement executeQueryFromFile  : \nsql : " + sql + "\nparams  : " + params + " \nparamTypes : " + paramTypes, "Repository.java", "Repository_"+groupId, null, Logger.SQL, groupId);
		        
		return updateCount;
    }
	 //End Read Query from Property File

		// Procedure to generate random number
		public int GetRandomGenId_Transactions_txnRefNo_ALN(String groupId) throws Throwable {

			Logger.log("groupId : " + groupId + " inside GetRandomGenId_Transactions_txnRefNo_ALN", "Repository.java", "Repository_" + groupId, null, Logger.SQL, groupId);
			Connection conn = null;
			CallableStatement proc_stmt = null;
			int id = -1;

			conn = setRepositoryConnection(groupId);

			try {
				proc_stmt = conn.prepareCall("{? = call  GetRandomGenId_Transactions_txnRefNo_ALN}");
				proc_stmt.registerOutParameter(1, java.sql.Types.INTEGER); // Register the type of the return value
				proc_stmt.execute();
				id = proc_stmt.getInt(1);

				Logger.log("groupId : " + groupId + " inside GetRandomGenId_Transactions_txnRefNo_ALN id : " + id + " :", "Repository.java", "Repository_" + groupId, null, Logger.SQL, groupId);
			} catch (SQLException sqle) {
				Logger.log("Exception occured in GetRandomGenId_Transactions_txnRefNo_ALN ", "Repository.java", "Repository_" + groupId, sqle, Logger.CRITICAL, groupId);
				id = -1;
			} catch (Exception e) {
				Logger.log("Exception occured in GetRandomGenId_Transactions_txnRefNo_ALN ", "Repository.java", "Repository_" + groupId, e, Logger.CRITICAL, groupId);
				id = -1;
			} finally {
				try {
					proc_stmt.close();
				} catch (Exception e) {
					Logger.log("Exception occured in GetRandomGenId_Transactions_txnRefNo_ALN While closing STATEMENT ", "Repository.java", "Repository_" + groupId, e, Logger.CRITICAL, groupId);
				}
				proc_stmt = null;

				try {
					conn.close();
				} catch (Exception e) {
					Logger.log(
							"Exception occured in callProcedure GetRandomGenId_Transactions_txnRefNo_ALN While closing CONNECTION ", "Repository.java", "Repository_" + groupId, e, Logger.CRITICAL, groupId);
				}
				conn = null;
				closeRepositoryConnection(conn);
			}

			return id;
		}
     
     //Procedure to generate random number
     public int GetRandomGenId_Transactions_txnRefNo(String countryCode,String groupId) throws Throwable {
  		
    	Logger.log("groupId : "+groupId+" inside GetRandomGenId_Transactions_txnRefNo", "Repository.java", "Repository_"+groupId, null, Logger.SQL, groupId);
  		Connection conn=null;
  		CallableStatement proc_stmt = null;
  		int id = -1;
          
      	conn = setRepositoryConnection(groupId);
  		        
  		try {
  			
  			if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
 			{
  				proc_stmt	= conn.prepareCall("{call  GETRANDOMGENID_TXNREFNO(?)  } ");
  	  			
  	  			// Register the type of the return value
  	  		    proc_stmt.registerOutParameter(1, java.sql.Types.NUMERIC);
  	  			
  	  			proc_stmt.execute();
 			}
  			else
  			{
	  			proc_stmt	= conn.prepareCall("{? = call  GetRandomGenId_Transactions_txnRefNo}");
	  			
	  			// Register the type of the return value
	  		    proc_stmt.registerOutParameter(1, java.sql.Types.INTEGER);
	  			
	  			proc_stmt.execute();
  			}
  			
  			id = proc_stmt.getInt(1);
  		}
  		catch (SQLException sqle){
  			Logger.log("Exception occured in GetRandomGenId_Transactions_txnRefNo ", "Repository.java", "Repository_"+groupId, sqle, Logger.CRITICAL, groupId);
  			id = -1;
         }
  		catch(Exception e) {

  			Logger.log("Exception occured in GetRandomGenId_Transactions_txnRefNo ", "Repository.java", "Repository_"+groupId, e, Logger.CRITICAL, groupId);
  			id = -1;
  		}
  		finally {
  			
  			try{
  				
  				proc_stmt.close();
  			}
  			catch(Exception e) {
  				
  				Logger.log("Exception occured in GetRandomGenId_Transactions_txnRefNo While closing STATEMENT ", "Repository.java", "Repository_"+groupId, e, Logger.CRITICAL, groupId);
  			}			
  			
  			proc_stmt=null;
  			
  			try{
  				
  				conn.close();
  			}
  			catch(Exception e) {
  				
  				Logger.log("Exception occured in callProcedure While closing CONNECTION ", "Repository.java", "Repository_"+groupId, e, Logger.CRITICAL, groupId);
  			}	
  			
  			conn=null;
  			closeRepositoryConnection(conn);
  		}

  		return id;
      }
     
     public int GetRandomGenId_Transactions_txnRefNo_GroupWise(String countryCode,String groupId) throws Throwable {
   		
     	Logger.log("groupId : "+groupId+" inside GetRandomGenId_Transactions_txnRefNo_GroupWise", "Repository.java", "Repository_"+groupId, null, Logger.SQL, groupId);
   		Connection conn=null;
   		CallableStatement proc_stmt = null;
   		int id = -1;
           
       	conn = setRepositoryConnection(groupId);
   		        
   		try {
   			
   			if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
   			{
   				//proc_stmt	= conn.prepareCall("{? = call  GETRANDOMGENID_TXNREFNO_"+groupId.toUpperCase()+" } ");
   	   			proc_stmt	= conn.prepareCall("{call  GETRANDOMGENID_TXNREFNO_"+groupId.toUpperCase()+"(?)  } ");
   	   			
   	   			// Register the type of the return value
   	   		    proc_stmt.registerOutParameter(1, java.sql.Types.NUMERIC);
   	   			
   	   			proc_stmt.execute();   				
   			}
   			else
   			{
   				proc_stmt	= conn.prepareCall("{? = call  GetRandomGenId_Transactions_txnRefNo_"+groupId.toUpperCase()+" } ");
   			
	   			// Register the type of the return value
	   		    proc_stmt.registerOutParameter(1, java.sql.Types.INTEGER);
	   			
	   			proc_stmt.execute();
   			}
   			
   			id = proc_stmt.getInt(1);
   		}
   		catch (SQLException sqle){
   			Logger.log("Exception occured in GetRandomGenId_Transactions_txnRefNo_GroupWise ", "Repository.java", "Repository_"+groupId, sqle, Logger.CRITICAL, groupId);
   			id = -1;
          }
   		catch(Exception e) {

   			Logger.log("Exception occured in GetRandomGenId_Transactions_txnRefNo_GroupWise ", "Repository.java", "Repository_"+groupId, e, Logger.CRITICAL, groupId);
   			id = -1;
   		}
   		finally {
   			
   			try{
   				
   				proc_stmt.close();
   			}
   			catch(Exception e) {
   				
   				Logger.log("Exception occured in GetRandomGenId_Transactions_txnRefNo_GroupWise While closing STATEMENT ", "Repository.java", "Repository_"+groupId, e, Logger.CRITICAL, groupId);
   			}			
   			
   			proc_stmt=null;
   			
   			try{
   				
   				conn.close();
   			}
   			catch(Exception e) {
   				
   				Logger.log("Exception occured in callProcedure While closing CONNECTION ", "Repository.java", "Repository_"+groupId, e, Logger.CRITICAL, groupId);
   			}	
   			
   			conn=null;
   			closeRepositoryConnection(conn);
   		}

   		return id;
     } 
     
    //to generate Ramdom Numbers
    public boolean generateRandomNumber(String todaysDate ,String groupId) throws Throwable
 	{
    	Logger.log("groupId : "+groupId+" generateRandomNumber", "Repository.java", "Repository_"+groupId, null, Logger.SQL, groupId);
 		Connection conn=null;
 		CallableStatement proc_stmt = null;
 		boolean flag = false;
 		try
 		{
 			conn = setRepositoryConnection(groupId);
 			
 			proc_stmt = conn.prepareCall("{ call  GenerateRandomNumberData }");
 			proc_stmt.execute();
 			Logger.log("Random number geberated successfully for :"+todaysDate, "Repository.java", "Repository_"+groupId, null, Logger.SQL, groupId);
 			
 			flag = true;
 		}
 		catch (SQLException sqle)
 		{
 			Logger.log("SQlException occured in generateRandomNumber ", "Repository.java", "Repository_"+groupId, sqle, Logger.CRITICAL, groupId);
 			flag = false;
 		}
 		catch(Throwable t)
 		{
 			Logger.log("Exception while generating randomNumber", "Repository.java", "Repository_"+groupId, t, Logger.CRITICAL, groupId);
 			flag = false;
 		}
 		finally
 		{
 			try
 			{
 				proc_stmt.close();
 			}
 			catch(Exception e) 
 			{
 				Logger.log("Exception occured in generateRandomNumber While closing STATEMENT ", "Repository.java", "Repository_"+groupId, e, Logger.CRITICAL, groupId);
 			}
 			proc_stmt=null;
 			try
 			{
 				conn.close();
 			}
 			catch(Exception e) 
 			{
 				Logger.log("Exception occured in generateRandomNumber While closing CONNECTION ", "Repository.java", "Repository_"+groupId, e, Logger.CRITICAL, groupId);
 			}
 			conn=null;
  			closeRepositoryConnection(conn);
 		}
 		return flag;
 	}
    
    //to fetch random number
    public String excuteRandomNumberProcedure(String groupId) throws Throwable
    {
    	Logger.log("groupId : "+groupId+" inside excuteRandomNumberProcedure", "Repository.java", "Repository_"+groupId, null, Logger.SQL, groupId);
    	Connection conn=null;
 		CallableStatement proc_stmt = null;
 		boolean flag = false;
 		String randomNo= "";
 		try
 		{
 			conn = setRepositoryConnection(groupId);
 			proc_stmt = conn.prepareCall("{? = call  FetchRandomNumber}");
 			proc_stmt.registerOutParameter(1, java.sql.Types.INTEGER);
 			
 			proc_stmt.execute();
 			randomNo = proc_stmt.getString(1);
 			Logger.log("Random number fetched successfully :"+randomNo, "Repository.java", "Repository_"+groupId, null, Logger.SQL, groupId);
 		}
 		catch (SQLException sqle)
 		{
 			Logger.log("SQlException occured in generateRandomNumber ", "Repository.java", "Repository_"+groupId, sqle, Logger.CRITICAL, groupId);
 			flag = false;
 		}
 		catch(Throwable t)
 		{
 			Logger.log("Exception while generating randomNumber", "Repository.java", "Repository_"+groupId, t, Logger.CRITICAL, groupId);
 			flag = false;
 		}
 		finally
 		{
 			try
 			{
 				proc_stmt.close();
 			}
 			catch(Exception e) 
 			{
 				Logger.log("Exception occured in generateRandomNumber While closing STATEMENT ", "Repository.java", "Repository_"+groupId, e, Logger.CRITICAL, groupId);
 			}
 			proc_stmt=null;
 			try
 			{
 				conn.close();
 			}
 			catch(Exception e) 
 			{
 				Logger.log("Exception occured in generateRandomNumber While closing CONNECTION ", "Repository.java", "Repository_"+groupId, e, Logger.CRITICAL, groupId);
 			}
 			conn=null;
  			closeRepositoryConnection(conn);
 		}
 		return randomNo;
    }
    
    public int logErrorInDB(String logType, String logText, String groupId) throws Throwable
    {
    	Connection connLog	= null;
    	PreparedStatement pstmtLog = null;
    	int rs 				= -1;
    	
    	try 
    	{
    		InitialContext ictx 		= null;
    		java.util.Hashtable props 	= new java.util.Hashtable();
    		ictx 						= new InitialContext(props);
    		DataSource dataSource 		= (DataSource) ictx.lookup(EnvProperties.getValue("DATASOURCE"));
    		connLog 					= dataSource.getConnection();
    		
    		//System.out.println("Got jdbc conn...."+connLog);
    		
    		pstmtLog 		= connLog.prepareStatement("INSERT INTO ErrorLog (logType, logText, server) values(? , ?, ?)");
    		pstmtLog.setString(1, logType);
    		pstmtLog.setString(2, logText); 
    		pstmtLog.setString(3, "WEB");
    		
    		try
    		{	
    			rs	 = pstmtLog.executeUpdate();
    			System.out.println("ResultSet :" + rs);
    		}
    		catch(Throwable t)
    		{
    			System.out.println("Error in ResultSet :" + t);
    		}
    	}
    	catch(Throwable sqle)
    	{
    		rs = -1;
    	}
    	finally
		{
			try 
			{
				if(pstmtLog != null) pstmtLog.close();
				if(connLog != null) connLog.close();		
			}
			catch (Throwable sqle) 
			{
				System.out.println("Error in setRepositoryConnection :" + sqle);
			}
		}
    	
    	return rs;    
    }
	
	 /**
     * This method will be used for INSERT/UPDATE/DELETE statements
     * this uses java.sql.PreparedStatement object
     * This is used for BATCH processing
     * It returns negative(-1) even when queries insert/update/delete returns value less than 1
     * @param sql The Prepared SQL query string
     * @param params The parameters to be used in the prepared SQL
     * @param paramTypes The parameter types of the params
     */
    
    public int executeBatch2(ArrayList sql,ArrayList<ArrayList<Object>> paramsList,ArrayList<ArrayList<Integer>> paramTypesList,String groupId) throws Throwable {
    	
    	return executeBatch2(sql, paramsList, paramTypesList, groupId, "");
    }
    
    public int executeBatch2(ArrayList sql,ArrayList<ArrayList<Object>> paramsList,ArrayList<ArrayList<Integer>> paramTypesList,String groupId, String queryIndex) throws Throwable {
    	
    	//Logger.log("groupId : " + groupId + "\nPreparedStatement executeBatch2  :  \nsql : " + sql + " \nparams  : " + paramsList + " \nparamTypes : " + paramTypesList, "Repository.java", "Repository_"+groupId, null, Logger.SQL);
    	long startTime = System.currentTimeMillis(); 		

    	Connection conn=null;
    	PreparedStatement pstmt = null;

    	int qryLength = sql.size();
    	String query = "";
    	
    	int updateCount = 1;
    	 
    	try 
    	{
    		conn 		= setAutoCommitFalse(groupId);
    		
    		for(int i=0; i<qryLength; i++) 
    		{

    			ArrayList<Object> params = (ArrayList<Object>)paramsList.get(i);
    			ArrayList<Integer> paramTypes = (ArrayList<Integer>)paramTypesList.get(i);

    			int paramCnt = params.size();
    			int paramTypeCnt = paramTypes.size();
    			if(paramCnt != paramTypeCnt){
    				Logger.log("Parameter and Type mismatch  executeBatch2 :  \nsql : " + sql + " \nparams  : " + paramsList + " \nparamTypes : " + paramTypesList, "Repository.java", "Repository_"+groupId, null, Logger.CRITICAL, groupId);
    				updateCount = -1;
    				return updateCount;
    			}
    			
    			query = (sql.get(i)).toString();
    			
    			if("IUK".equals(groupId) || "ICA".equals(groupId) || "ISG".equals(groupId) || "IUS".equals(groupId))
    				query = query.toString().replaceAll("GETDATE", "dbo.GETDATE2").replaceAll("CURRENT_TIMESTAMP", "dbo.GETDATE2()");
    			//else if("AU".equals(groupId) && "ORACLE".equals(getDatabaseType(groupId)))
    				//query = query.toString().replaceAll("GETDATE", "GETDATE2").replaceAll("CURRENT_TIMESTAMP", "GETDATE2()").replaceAll("LOCALTIMESTAMP", "GETDATE2()").replaceAll("SYSDATE", "GETDATE2()");
    			
    			pstmt = conn.prepareStatement(query);
    	
    			int datatype = 0;

    			for(int x=0; x<paramCnt; x++) {
    				
    				Object aVal = null;
    				datatype = ((Integer)paramTypes.get(x)).intValue();
    				//Logger.log("executeBatch2 PreparedStatement  datatype : " + datatype, "Repository.java", "Repository_"+groupId, null, Logger.SQL);
    				   
    				switch(datatype) {
    					 case STRING_TYPE:
    						aVal = (String)params.get(x);
    						pstmt.setString(x+1, (String)aVal);
    						 break;
    					case INTEGER_TYPE:
    						aVal = Integer.parseInt(""+params.get(x));
    						pstmt.setInt(x+1, ((Integer)aVal).intValue());
    						 break;
    					case DATE_TYPE:
    						aVal = (String)params.get(x);
    						java.text.SimpleDateFormat dateFormat = new java.text.SimpleDateFormat("yyyy-MM-dd"); 
    						java.util.Date convertedDate = dateFormat.parse(""+params.get(x));
    						//Logger.log("executeBatch2 PreparedStatement  convertedDate : " + convertedDate, "Repository.java", "Repository_"+groupId, null, Logger.SQL, groupId);
    						pstmt.setDate(x+1, new java.sql.Date(convertedDate.getTime()));
    						break;
    					case FLOAT_TYPE:
    						aVal = (Float)params.get(x);
    						pstmt.setFloat(x+1, ((Float)aVal).floatValue());
    						 break;
    					case DOUBLE_TYPE:
    						aVal = (Double)params.get(x);
    						pstmt.setDouble(x+1, ((Double)aVal).doubleValue());
    						 break;
    					case FILE_TYPE:                    	
                        	aVal = new ByteArrayInputStream((byte[]) (params.get(i)));                    	
                        	//aVal = (FileInputStream)params.get(i);
    						pstmt.setBinaryStream(i+1, (InputStream)aVal);
                            break;
    				}

    			}	
    			
    			//pstmt.addBatch();
    			int result = pstmt.executeUpdate();
    			pstmt.clearParameters();
    			
    			if("".equals(queryIndex) || (!"".equals(queryIndex) && queryIndex.indexOf(","+i+",") > -1))
    			{
	    			if(result < 1)
	    			{
	    				Logger.log("executeBatch2 query didn't affected any record :"+result+": at index :"+i+":", "Repository.java", "Repository_"+groupId, null, Logger.SQL, groupId);
	    				throw new Exception("No records affected");
	    			}
    			}
    			
    			pstmt.close();
    			pstmt = null;
    		}
    		
    		//updateCounts = pstmt.executeBatch();
    		conn.commit(); 

    		//Logger.log("executeBatch2 PreparedStatement commit : ", "Repository.java", "Repository_"+groupId, null, Logger.SQL);
    	}
    	catch (SQLException sqle){
    		if(pstmt != null)
    		 pstmt.close();
    	 
    		conn.rollback();
    		updateCount = -1;
    	   Logger.log("Error in executeBatch2 - PreparedStatement  Err-Code : " + sqle.getErrorCode() + " \nsql : " + sql + " \nparams  : " + paramsList + " \nparamTypes : " + paramTypesList, "Repository.java", "Repository_"+groupId, sqle, Logger.CRITICAL, groupId);
    	}
    	catch(Exception e) {
    		 if(pstmt != null)
    			 pstmt.close();
    		 
    		conn.rollback();
    		updateCount = -1;
    		Logger.log("Error in executeBatch2 - PreparedStatement   :  \nsql : " + sql + " \nparams  : " + paramsList + " \nparamTypes : " + paramTypesList, "Repository.java", "Repository_"+groupId, e, Logger.CRITICAL, groupId);
    	}
    	finally {
    		closesDataBaseObjects(new StringBuffer(query), groupId, conn, null, pstmt, null, null);
    	}
    	
    	Logger.log("Elapsed Time : " + (System.currentTimeMillis() - startTime) + "\nPreparedStatement executeBatch2  :  \nsql : " + sql + " \nparams  : " + paramsList + " \nparamTypes : " + paramTypesList, "Repository.java", "Repository_"+groupId, null, Logger.WARNING, groupId);
    	
    	return updateCount;
    }
    
    /**
     * This method will be used for INSERT/UPDATE/DELETE statements
     * this uses java.sql.PreparedStatement object
     * This is used for BATCH processing
     * It excutes queries as a batch
     * @param sql The Prepared SQL query string
     * @param params The parameters to be used in the prepared SQL
     * @param paramTypes The parameter types of the params
     */
    public int executeBatch4(ArrayList sql,ArrayList<ArrayList<Object>> paramsList,ArrayList<ArrayList<Integer>> paramTypesList,int batchSize,String groupId) throws Throwable {
    	
    	//Logger.log("groupId : " + groupId + "\nPreparedStatement executeBatch4  :  \nsql : " + sql + " \nparams  : " + paramsList + " \nparamTypes : " + paramTypesList, "Repository.java", "Repository_"+groupId, null, Logger.SQL);
    	long startTime = System.currentTimeMillis(); 		

    	Connection conn=null;
    	PreparedStatement pstmt = null;

    	int qryLength = sql.size();
    	String query = "";
    	
    	int updateCount = 1;
    	 
    	try 
    	{
    		conn 		= setAutoCommitFalse(groupId);
    		
    		for(int i=0; i<qryLength; i++) 
    		{
    			ArrayList<Object> params = (ArrayList<Object>)paramsList.get(i);
    			ArrayList<Integer> paramTypes = (ArrayList<Integer>)paramTypesList.get(i);

    			int paramCnt = params.size();
    			int paramTypeCnt = paramTypes.size();
    			if(paramCnt != paramTypeCnt){
    				Logger.log("Parameter and Type mismatch  executeBatch4 :  \nsql : " + sql + " \nparams  : " + paramsList + " \nparamTypes : " + paramTypesList, "Repository.java", "Repository_"+groupId, null, Logger.CRITICAL, groupId);
    				updateCount = -1;
    				return updateCount;
    			}
    			
    			
    			query = (sql.get(i)).toString();
    			pstmt = conn.prepareStatement(query);
    	
    			int datatype = 0;

    			//Logger.log("executeBatch4 PreparedStatement : paramCnt : " + paramCnt, "Repository.java", "Repository_"+groupId, null, Logger.SQL);
    				
    			for(int x=0; x<paramCnt; x++) {
    				
    				Object aVal = null;
    				datatype = ((Integer)paramTypes.get(x)).intValue();
    				//Logger.log("executeBatch4 PreparedStatement  datatype : " + datatype, "Repository.java", "Repository_"+groupId, null, Logger.SQL);
    				   
    				switch(datatype) {
    					 case STRING_TYPE:
    						aVal = (String)params.get(x);
    						pstmt.setString(x+1, (String)aVal);
    						 break;
    					case INTEGER_TYPE:
    						aVal = Integer.parseInt(""+params.get(x));
    						pstmt.setInt(x+1, ((Integer)aVal).intValue());
    						 break;
    					case DATE_TYPE:
    						aVal = (String)params.get(x);
    						java.text.SimpleDateFormat dateFormat = new java.text.SimpleDateFormat("yyyy-MM-dd"); 
    						java.util.Date convertedDate = dateFormat.parse(""+params.get(x));
    						//Logger.log("executeBatch4 PreparedStatement  convertedDate : " + convertedDate, "Repository.java", "Repository_"+groupId, null, Logger.SQL);
    						pstmt.setDate(x+1, new java.sql.Date(convertedDate.getTime()));
    						break;
    					case FLOAT_TYPE:
    						aVal = (Float)params.get(x);
    						pstmt.setFloat(x+1, ((Float)aVal).floatValue());
    						 break;
    					case DOUBLE_TYPE:
    						aVal = (Double)params.get(x);
    						pstmt.setDouble(x+1, ((Double)aVal).doubleValue());
    						 break;
    					case FILE_TYPE:                    	
                        	aVal = new ByteArrayInputStream((byte[]) (params.get(i)));                    	
                        	//aVal = (FileInputStream)params.get(i);
    						pstmt.setBinaryStream(i+1, (InputStream)aVal);
                            break;
    				 }

    				//Logger.log("executeBatch4 PreparedStatement  aVal : " + aVal, "Repository.java", "Repository_"+groupId, null, Logger.SQL);
    			}	
    			
    			pstmt.addBatch();
    			//pstmt.clearParameters();;
    			
    			if((i+1) % batchSize == 0)
    			{
    				pstmt.executeBatch();
    				pstmt.clearBatch();
    			}
    			
    			pstmt.close();
    			pstmt = null;
    		}
    		
    		pstmt.executeBatch();
    		conn.commit(); 

    		//Logger.log("executeBatch4 PreparedStatement commit : ", "Repository.java", "Repository_"+groupId, null, Logger.SQL);
    	}
    	catch (SQLException sqle){
    		if(pstmt != null)
    		 pstmt.close();
    	 
    		conn.rollback();
    		updateCount = -1;
    	   Logger.log("Error in executeBatch4 - PreparedStatement  Err-Code : " + sqle.getErrorCode() + " \nsql : " + sql + " \nparams  : " + paramsList + " \nparamTypes : " + paramTypesList, "Repository.java", "Repository_"+groupId, sqle, Logger.CRITICAL, groupId);
    	}
    	catch(Exception e) {
    		 if(pstmt != null)
    			 pstmt.close();
    		 
    		conn.rollback();
    		updateCount = -1;
    		Logger.log("Error in executeBatch4 - PreparedStatement   :  \nsql : " + sql + " \nparams  : " + paramsList + " \nparamTypes : " + paramTypesList, "Repository.java", "Repository_"+groupId, e, Logger.CRITICAL, groupId);
    	}
    	finally {
    		closesDataBaseObjects(new StringBuffer(query), groupId, conn, null, pstmt, null, null);
    	}
    	
    	Logger.log("Elapsed Time : " + (System.currentTimeMillis() - startTime) + "\nPreparedStatement executeBatch4  :  \nsql : " + sql + " \nparams  : " + paramsList + " \nparamTypes : " + paramTypesList, "Repository.java", "Repository_"+groupId, null, Logger.WARNING, groupId);
    	
    	return updateCount;
    }
    
    public int executeBatchForSingleQuery(String sql, ArrayList<ArrayList<Object>> paramsList, ArrayList<ArrayList<Integer>> paramTypesList, String groupId, int executeAfterRecordCount) throws Throwable
	{
    	//Logger.log("groupId : " + groupId + "\nPreparedStatement executeBatchForSingleQuery  :  \nsql : " + sql + " \nparams  : " + paramsList + " \nparamTypes : " + paramTypesList, "Repository.java", "Repository_"+groupId, null, Logger.SQL);
    	
		long startTime = System.currentTimeMillis();

		Connection conn = null;
		PreparedStatement pstmt = null;

		int updateCount = 1;

		try
		{
			conn = setAutoCommitFalse(groupId);
			pstmt = conn.prepareStatement(sql);
			int qryLength = paramsList.size();

			int recordCounter = 0;
			boolean moreToExecute = false;
			ArrayList<Object> params = null;
			ArrayList<Integer> paramTypes = null;

			params = (ArrayList<Object>) paramsList.get(0);
			paramTypes = (ArrayList<Integer>) paramTypesList.get(0);
			
			int paramCnt = params.size();
			int paramTypeCnt = paramTypes.size();
			
			if (paramCnt != paramTypeCnt)
			{
				Logger.log("Parameter and Type mismatch  executeBatchForSingleQuery :  \nsql : " + sql + " \nparams  : " + paramsList + " \nparamTypes : " + paramTypesList, "Repository.java", "Repository_"+groupId, null, Logger.CRITICAL, groupId);
				updateCount = -1;
				return updateCount;
			}

			for (int i = 0; i < qryLength; i++)
			{
				params = (ArrayList<Object>) paramsList.get(i);
				paramTypes = (ArrayList<Integer>) paramTypesList.get(i);

				paramCnt = params.size();
				paramTypeCnt = paramTypes.size();

				if (paramCnt != paramTypeCnt)
				{
					Logger.log("Parameter and Type mismatch  executeBatchForSingleQuery :  \nsql : " + sql + " \nparams  : " + paramsList + " \nparamTypes : " + paramTypesList, "Repository.java", "Repository_"+groupId, null, Logger.CRITICAL, groupId);
					updateCount = -1;
					return updateCount;
				}
				
				int datatype = 0;
				for (int x = 0; x < paramCnt; x++)
				{
					Object aVal = null;
					datatype = ((Integer) paramTypes.get(x)).intValue();

					switch (datatype) {
						case STRING_TYPE:
							aVal = (String) params.get(x);
							pstmt.setString(x + 1, (String) aVal);
							break;
						case INTEGER_TYPE:
							aVal = Integer.parseInt("" + params.get(x));
							pstmt.setInt(x + 1, ((Integer) aVal).intValue());
							break;
						case DATE_TYPE:
							aVal = (String) params.get(x);
							java.text.SimpleDateFormat dateFormat = new java.text.SimpleDateFormat("yyyy-MM-dd");
							java.util.Date convertedDate = dateFormat.parse("" + params.get(x));
							pstmt.setDate(x + 1, new java.sql.Date(convertedDate.getTime()));
							break;
						case FLOAT_TYPE:
							aVal = (Float) params.get(x);
							pstmt.setFloat(x + 1, ((Float) aVal).floatValue());
							break;
						case DOUBLE_TYPE:
							aVal = (Double) params.get(x);
							pstmt.setDouble(x + 1, ((Double) aVal).doubleValue());
							break;
						case FILE_TYPE:                    	
                        	aVal = new ByteArrayInputStream((byte[]) (params.get(i)));                    	
                        	//aVal = (FileInputStream)params.get(i);
    						pstmt.setBinaryStream(i+1, (InputStream)aVal);
                            break;
					}
				} // end qry loop
								
				pstmt.addBatch();
				
				moreToExecute = true;
				recordCounter++;
				
				if(recordCounter > 0 && recordCounter % executeAfterRecordCount == 0)
				{
					pstmt.executeBatch();
					pstmt.clearBatch();
				}
			}
			if(moreToExecute)
			{
				pstmt.executeBatch();
				pstmt.clearBatch();
				pstmt.close();
				pstmt = null;
			}
			conn.commit();

			//Logger.log("executeBatch2 executeBatchForSingleQuery commit : ", "Repository.java", "Repository_"+groupId, null, Logger.SQL);
		}
		catch (SQLException sqle)
		{
			if (pstmt != null)
				pstmt.close();

			conn.rollback();
			updateCount = -1;
			 Logger.log("Error in executeBatchForSingleQuery - PreparedStatement  Err-Code : " + sqle.getErrorCode() + " \nsql : " + sql + " \nparams  : " + paramsList + " \nparamTypes : " + paramTypesList, "Repository.java", "Repository_"+groupId, sqle, Logger.CRITICAL, groupId);
		}
		catch (Exception e)
		{
			if (pstmt != null)
				pstmt.close();

			conn.rollback();
			updateCount = -1;
			Logger.log("Error in executeBatchForSingleQuery - PreparedStatement   :  \nsql : " + sql + " \nparams  : " + paramsList + " \nparamTypes : " + paramTypesList, "Repository.java", "Repository_"+groupId, e, Logger.CRITICAL, groupId);
		}
		finally
		{
			closesDataBaseObjects(new StringBuffer(sql), groupId, conn, null, pstmt, null, null);
		}

		Logger.log("Elapsed Time : " + (System.currentTimeMillis() - startTime) + "\nPreparedStatement executeBatchForSingleQuery  :  \nsql : " + sql + " \nparams  : " + paramsList + " \nparamTypes : " + paramTypesList, "Repository.java", "Repository_"+groupId, null, Logger.WARNING, groupId);
    	
		return updateCount;
	}
    
  //To Deduct agent balance for transaction

	public String checkAndUpdateAgentBalance(ArrayList<String> bookingData, String groupId) throws Throwable
    {
    	Logger.log("inside checkAndUpdateAgentBalance for groupId : "+groupId+" inside checkAndUpdateAgentBalance", "Repository.java", "Repository_"+groupId, null, Logger.SQL,groupId);
    	Connection conn=null;
    	CallableStatement proc_stmt = null;
    	String balRes = "", deductFlag = "", resultStr = "";

    	try
    	{
    		conn = setRepositoryConnection(groupId);
    		proc_stmt = conn.prepareCall("{call  sp_GroupAgentBalance (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)} ");
    		
    		proc_stmt.setString(1,  groupId);//groupId
    		proc_stmt.setString(2, bookingData.get(1));//agencyId
    		proc_stmt.setString(3, bookingData.get(4));//countryCode
    		proc_stmt.setString(4, bookingData.get(5));//currencyCode
    		proc_stmt.setString(5, bookingData.get(13));//claimType
    		proc_stmt.setString(6, bookingData.get(14));//Remark
    		proc_stmt.setString(7, bookingData.get(15));//updatedBy
    		proc_stmt.setString(8, bookingData.get(22));//amount
    		proc_stmt.setString(9, bookingData.get(2));//branchId
    		proc_stmt.setString(10,bookingData.get(3));//agentId
    		
    		proc_stmt.registerOutParameter(11, java.sql.Types.NUMERIC);//currentBalance
    		proc_stmt.registerOutParameter(12, java.sql.Types.NUMERIC);//availableBalance
    		proc_stmt.registerOutParameter(13, java.sql.Types.VARCHAR);//execStatus
    		proc_stmt.registerOutParameter(14, java.sql.Types.VARCHAR);//deductedFlag
    		
    		proc_stmt.execute();
    		
    		Logger.log("Procedure Response Current Balance :"+proc_stmt.getString(11)+"\n Available Balance :"+proc_stmt.getString(12)+"\n Status :"+proc_stmt.getString(13), "Repository.java", "Repository_"+groupId, null, Logger.INFO,groupId);
    		
    		balRes = proc_stmt.getString(13);
    		deductFlag = proc_stmt.getString(14);
    		resultStr = balRes + "~" + deductFlag;
    		
    	}
    	catch (SQLException sqle)
    	{
    		Logger.log("Exception occured in checkAndUpdateAgentBalance ", "Repository.java", "Repository_"+groupId, sqle, Logger.CRITICAL,groupId);
    		resultStr = "ERROR~ERROR";
    	}
    	catch(Exception e) 
    	{
    		Logger.log("Exception occured in checkAndUpdateAgentBalance ", "Repository.java", "Repository_"+groupId, e, Logger.CRITICAL,groupId);
    		resultStr = "ERROR~ERROR";
    	}
    	finally 
    	{    	
    		try{
    			
    			proc_stmt.close();
    		}
    		catch(Exception e) {
    			
    			Logger.log("Exception occured in checkAndUpdateAgentBalance While closing STATEMENT ", "Repository.java", "Repository_"+groupId, e, Logger.CRITICAL,groupId);
    		}			
    		
    		proc_stmt=null;
    		
    		try{
    			
    			conn.close();
    		}
    		catch(Exception e) {
    			
    			Logger.log("Exception occured in callProcedure While closing CONNECTION ", "Repository.java", "Repository_"+groupId, e, Logger.CRITICAL,groupId);
    		}	
    	
    		try{
    			
    			conn=null;
        		closeRepositoryConnection(conn);
    		}
    		catch(Throwable e) {
    			
    			Logger.log("Exception occured in callProcedure While closing CONNECTION ", "Repository.java", "Repository_"+groupId, e, Logger.CRITICAL,groupId);
    		}	
    		
    	}
    	return resultStr;
    }
	
	private String toBigDecimalString(Object rateObj) {
	    if (rateObj == null) return "0";
	    String val = rateObj.toString().trim();
	    if (val.isEmpty()) return "0";
	    return new BigDecimal(val).toPlainString();
	}
	
	public String checkAndUpdateCurrencyRate(ArrayList<String> rateData, String groupId) throws Throwable
	{
	    //Logger.log("Inside checkAndUpdateCurrencyRate for groupId : " + groupId, "Repository.java", "Repository_" + groupId, null, Logger.SQL, groupId);

	    Connection conn = null;
	    CallableStatement proc_stmt = null;
	    String resultStr = "";

	    try
	    {
	        conn = setRepositoryConnection(groupId);
	        proc_stmt = conn.prepareCall("{call SP_GroupDisbPartRecvCntryRate(?, ?, ?, ?, ?, ?)}");

	        proc_stmt.setString(1, groupId);                     // @groupId
	        proc_stmt.setString(2, rateData.get(0));             // @countryCode
	        proc_stmt.setString(3, rateData.get(1));             // @currencyCode
	        proc_stmt.setString(4, rateData.get(2));             // @processingPartner
	        proc_stmt.setString(5, rateData.get(3));             // @recvMode
	        proc_stmt.setBigDecimal(6, new BigDecimal(toBigDecimalString(rateData.get(4)))); // @currencyRate

	        boolean res_proc_stmt = false;
	        res_proc_stmt = proc_stmt.execute();

	        Logger.log("SP_GroupDisbPartRecvCntryRate executed successfully for groupId: " + groupId + " res_proc_stmt: " + res_proc_stmt, "Repository.java", "Repository_" + groupId, null, Logger.INFO, groupId);

	        resultStr = res_proc_stmt ? "SUCCESS" : "FAIL";
	    }
	    catch (SQLException sqle)
	    {
	        Logger.log("SQLException occurred in checkAndUpdateCurrencyRate", 
	                   "Repository.java", "Repository_" + groupId, sqle, Logger.CRITICAL, groupId);
	        resultStr = "ERROR~SQL";
	    }
	    catch (Exception e)
	    {
	        Logger.log("Exception occurred in checkAndUpdateCurrencyRate", 
	                   "Repository.java", "Repository_" + groupId, e, Logger.CRITICAL, groupId);
	        resultStr = "ERROR~EXCEPTION";
	    }
	    finally
	    {
	        try {
	            if (proc_stmt != null) proc_stmt.close();
	        } catch (Exception e) {
	            Logger.log("Exception while closing STATEMENT in checkAndUpdateCurrencyRate", 
	                       "Repository.java", "Repository_" + groupId, e, Logger.CRITICAL, groupId);
	        }

	        try {
	            if (conn != null) conn.close();
	        } catch (Exception e) {
	            Logger.log("Exception while closing CONNECTION in checkAndUpdateCurrencyRate", 
	                       "Repository.java", "Repository_" + groupId, e, Logger.CRITICAL, groupId);
	        }

	    }

	    return resultStr;
	}

    
    public ArrayList getGroupAgentBalance(ArrayList agentBalance) throws Throwable
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();
		
		try
		{	
			selectQry.append("	SELECT								");
			selectQry.append("		agentbalid,                     ");
			selectQry.append("		currentbalance,                 ");
			selectQry.append("		availablebalance                ");
			selectQry.append("	FROM GROUPAGENTBALANCE              ");
			selectQry.append("	WHERE                               ");
			selectQry.append("		groupId	 	 		= ?    	    ");  //0
			selectQry.append("		AND agencyId 		= ?    		");	 //1
			
			if(!"ALN".equals((String)agentBalance.get(0)))
				selectQry.append("		AND countryCode 	= ?    		");	 //2
			
			selectQry.append("		AND currencyCode	= ?         ");	 //3	
			
			params.add((String)agentBalance.get(0));
			paramTypes.add(0);
			params.add((String)agentBalance.get(1));
			paramTypes.add(0);
			
			if(!"ALN".equals((String)agentBalance.get(0))) {
				params.add((String)agentBalance.get(2));
				paramTypes.add(0);
			}
			
			params.add((String)agentBalance.get(3));
			paramTypes.add(0);		
			
			try 
			{
				result = getRepositoryItems(selectQry, params, paramTypes, (String)agentBalance.get(0));
				
				if(null != result && result.size() > 0)
				{
					for(int i =0; i < result.size(); i++)
					{
						String[] temp = (String [])result.get(i);
						
						Logger.log("GroupId :"+agentBalance.get(0)+": AgencyId :"+agentBalance.get(1)+": CountryCode :"+agentBalance.get(2)+": Currency :"+agentBalance.get(3)+": Bal Id :"+temp[0]+": Current Balance :"+temp[1]+": Available Balance :"+temp[2]+": at counter :"+i+":", "Repository.java", "Repository_"+(String)agentBalance.get(0), null, Logger.INFO,(String)agentBalance.get(0));
					}
				}
			}
			catch (Throwable t) 
			{
				Logger.log("Error inner getGroupAgentBalance()",  "Repository.java", "Repository_"+(String)agentBalance.get(0), t, Logger.CRITICAL,(String)agentBalance.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error outer getGroupAgentBalance()",  "Repository.java", "Repository_"+(String)agentBalance.get(0), t, Logger.CRITICAL,(String)agentBalance.get(0));
		}
		finally
		{
			params = null;
			paramTypes = null;
			selectQry = null;
		}
		return result;
	}
    
    public ArrayList<String> checkAndUpdateBalance(ArrayList<String> bookingData, String groupId) throws Throwable 
    {
    	ArrayList resultData = new ArrayList();
    	
    	if("IUK".equals(groupId) || "ICA".equals(groupId) || "ALN".equals(groupId) || "IUS".equals(groupId) || "PTM".equals(groupId))
	    {
	    	String p_noop_limit_exceed_S_I = "", p_noop_limit_exceed_I_R = "", p_threshold_limit_exceed_S_I = "", p_threshold_limit_exceed_I_R = "";
	    	String p_next_lotAmt_S_I = "", p_next_lotAmt_I_R = "";
	    	String weigthBasedRate_S = "", weigthBasedRate_I = "";
	    	String p_variable_S_I = "", p_variable_I_R = "";
	    	String execStatus = "", errDesc = "", stmtId = "";
	    	
	    	String noopThreshold_limit_exceed_S = "", noopThreshold_limit_exceed_I = "", lastThreshHoldMailSent = "", lastFullConsumptionMailSent = "";
	    	
	    	Connection conn=null;
	 		CallableStatement proc_stmt = null;
	 		
	    	try
	    	{
	    		conn = setRepositoryConnection(groupId);
	    		proc_stmt = conn.prepareCall("{call  sp_DealBookProc (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ? , ?, ? ,?, ?, ?, ?, ?) }");
	    		
	    		Logger.log("Deal Procedure all out parameters set successfully", "Repository.java", "Repository_"+groupId, null, Logger.INFO, groupId);
	    		
	    		proc_stmt.setString(1, groupId);
	    		proc_stmt.setString(2, bookingData.get(1));//agencyId
	    		proc_stmt.setString(3, bookingData.get(2));//branchId
	    		proc_stmt.setString(4, bookingData.get(3));//agentId
	    		proc_stmt.setString(5, bookingData.get(4));//sendCountryCode
	    		proc_stmt.setString(6, bookingData.get(5));//sendCurrencyCode
	    		proc_stmt.setString(7, bookingData.get(6));//recvCountryCode
	    		proc_stmt.setString(8, bookingData.get(7));//recvCurrencyCode
	    		proc_stmt.setString(9, bookingData.get(8));//interimCountryCode
	    		proc_stmt.setString(10, bookingData.get(9));//interimCurrencyCode
	    		proc_stmt.setString(11, bookingData.get(10));//txnType
	    		proc_stmt.setString(12, bookingData.get(11));//uniqueRefNo
	    		proc_stmt.setString(13, bookingData.get(12));//credenceDealId
	    		proc_stmt.setString(14, bookingData.get(13));//claimType
	    		proc_stmt.setString(15, bookingData.get(14));//Remarks
	    		proc_stmt.setString(16, bookingData.get(15));//UpdatedBy
	    		proc_stmt.setString(17, bookingData.get(16));//Ulid
	    		proc_stmt.setDouble(18, Double.parseDouble(bookingData.get(17)));//sendAmount
	    		proc_stmt.setDouble(19, Double.parseDouble(bookingData.get(22)));//intAmount
	    		proc_stmt.setDouble(20, Double.parseDouble(bookingData.get(18)));//Credence Rate Sending //it mostly should not throw error
	    		//proc_stmt.setDouble(20, Double.parseDouble(null == bookingData.get(18) ? "0" : bookingData.get(18)));//Credence Rate Sending uncomment line in case u can get rate as null
	    		proc_stmt.setDouble(21, Double.parseDouble((null == bookingData.get(19) || "".equals(bookingData.get(19))) ? "0" : bookingData.get(19)));//Credence Rate Interim
	    		proc_stmt.setString(22, bookingData.get(20));//sendInterimCreditFlag
	    		proc_stmt.setString(23, bookingData.get(21));//noopDay
	    		proc_stmt.setString(24, bookingData.get(23));//referenceType
	    		proc_stmt.setString(25, bookingData.get(24));//stmtId for reverse
	    		
	    		Logger.log("Deal Procedure setString set successfully", "Repository.java", "Repository_"+groupId, null, Logger.INFO, groupId);
	    		
	    		proc_stmt.registerOutParameter(26, java.sql.Types.VARCHAR);//p_noop_limit_exceed_S_I
	    		proc_stmt.registerOutParameter(27, java.sql.Types.VARCHAR);//p_noop_limit_exceed_I_R
	    		proc_stmt.registerOutParameter(28, java.sql.Types.VARCHAR);//p_threshold_limit_exceed_S_I
	    		proc_stmt.registerOutParameter(29, java.sql.Types.VARCHAR);//p_threshold_limit_exceed_I_R
	
	    		proc_stmt.registerOutParameter(30, java.sql.Types.NUMERIC);//p_next_lotAmt_S_I
	    		proc_stmt.registerOutParameter(31, java.sql.Types.NUMERIC);//p_next_lotAmt_I_R
	
	    		proc_stmt.registerOutParameter(32, java.sql.Types.NUMERIC);//weigthBasedRate_S
	    		proc_stmt.registerOutParameter(33, java.sql.Types.NUMERIC);//weigthBasedRate_I
	
	    		proc_stmt.registerOutParameter(34, java.sql.Types.NUMERIC);//p_variable_S_I
	    		proc_stmt.registerOutParameter(35, java.sql.Types.NUMERIC);//p_variable_I_R
	    		proc_stmt.registerOutParameter(36, java.sql.Types.VARCHAR);//execStatus
	    		proc_stmt.registerOutParameter(37, java.sql.Types.VARCHAR);//errDesc
	    		proc_stmt.registerOutParameter(38, java.sql.Types.BIGINT);//statementId
	    		
	    		proc_stmt.registerOutParameter(39, java.sql.Types.VARCHAR);//p_noopThreshold_limit_exceed_S
	    		proc_stmt.registerOutParameter(40, java.sql.Types.VARCHAR);//p_noopThreshold_limit_exceed_I
	    		proc_stmt.registerOutParameter(41, java.sql.Types.VARCHAR);//p_lastThreshHoldMailSent
	    		proc_stmt.registerOutParameter(42, java.sql.Types.VARCHAR);//p_lastFullConsumptionMailSent
	    		
	    		Logger.log("Deal Procedure registerOutParameter successfully", "Repository.java", "Repository_"+groupId, null, Logger.INFO, groupId);
	    		
	    		proc_stmt.execute();
	 			Logger.log("Deal Procedure called successfully...", "Repository.java", "Repository_"+groupId, null, Logger.INFO, groupId);
	 			
	 			p_noop_limit_exceed_S_I = proc_stmt.getString(26);
	 			p_noop_limit_exceed_I_R = proc_stmt.getString(27);
	 			p_threshold_limit_exceed_S_I = proc_stmt.getString(28);
	 			p_threshold_limit_exceed_I_R = proc_stmt.getString(29);
	 			
	 			p_next_lotAmt_S_I = proc_stmt.getString(30);
	 			p_next_lotAmt_I_R = proc_stmt.getString(31);
	 			
	 	    	weigthBasedRate_S = proc_stmt.getString(32);
	 	    	weigthBasedRate_I = proc_stmt.getString(33);
	 	    	
	 	    	p_variable_S_I = proc_stmt.getString(34);
	 	    	p_variable_I_R = proc_stmt.getString(35);
	 	    	
	 	    	execStatus = proc_stmt.getString(36);
	 	    	errDesc = proc_stmt.getString(37);
	 	    	stmtId = proc_stmt.getString(38);
	 	    	
	 	    	noopThreshold_limit_exceed_S = proc_stmt.getString(39);
	 	    	noopThreshold_limit_exceed_I = proc_stmt.getString(40);
	 	    	lastThreshHoldMailSent = proc_stmt.getString(41);
	 	    	lastFullConsumptionMailSent = proc_stmt.getString(42);
	 			
	 	    	Logger.log("Deal Procedure all out parameters set successfully", "Repository.java", "Repository_"+groupId, null, Logger.INFO, groupId);
	    	}
	    	catch (SQLException sqle)
	 		{
	    		execStatus = "F";
	    		errDesc = sqle.toString();
	 			Logger.log("SQlException occured in checkAndUpdateBalance for bookingData :"+bookingData+":", "Repository.java", "Repository_"+groupId, sqle, Logger.CRITICAL, groupId);
	 		}
	 		catch(Throwable t)
	 		{
	 			execStatus = "F";
	    		errDesc = t.toString();
	 			Logger.log("Exception while generating checkAndUpdateBalance for bookingData :"+bookingData+":", "Repository.java", "Repository_"+groupId, t, Logger.CRITICAL, groupId);
	 		}
	 		finally
	 		{
	 			try
	 			{
	 				proc_stmt.close();
	 			}
	 			catch(Exception e) 
	 			{
	 				Logger.log("Exception occured in checkAndUpdateBalance While closing STATEMENT ", "Repository.java", "Repository_"+groupId, e, Logger.CRITICAL, groupId);
	 			}
	 			proc_stmt=null;
	 			try
	 			{
	 				conn.close();
	 			}
	 			catch(Exception e) 
	 			{
	 				Logger.log("Exception occured in checkAndUpdateBalance While closing CONNECTION ", "Repository.java", "Repository_"+groupId, e, Logger.CRITICAL, groupId);
	 			}
	 			conn=null;
	  			closeRepositoryConnection(conn);
	 		}
	    	
	    	resultData.add(execStatus); //0
	    	resultData.add(errDesc);
	    	
	    	resultData.add(p_variable_S_I);
	    	resultData.add(weigthBasedRate_S);
	    	resultData.add(p_noop_limit_exceed_S_I);
	    	resultData.add(p_threshold_limit_exceed_S_I);//5
	    	resultData.add(p_next_lotAmt_S_I);
	    	
	    	resultData.add(p_variable_I_R);
	    	resultData.add(weigthBasedRate_I);
	    	resultData.add(p_noop_limit_exceed_I_R);
	    	resultData.add(p_threshold_limit_exceed_I_R);//10
	    	resultData.add(p_next_lotAmt_I_R);
	    	resultData.add(stmtId);
	    	
	    	resultData.add(noopThreshold_limit_exceed_S);//13
	    	resultData.add(noopThreshold_limit_exceed_I);//14
	    	resultData.add(lastThreshHoldMailSent);//15
	    	resultData.add(lastFullConsumptionMailSent);//16
	    	
	    	Logger.log("Result of dealBooking proc for bookingData :"+bookingData+": resultData :"+resultData+":", "Repository.java", "Repository_"+groupId, null, Logger.INFO, groupId);
	    	
	    	String NOOP_THRESHHOLD_EMAIL = "N", NOOP_EXCEEDED_EMAIL = "N";
	    	if(((null != resultData.get(13) &&  "Y".equals(resultData.get(13)))  || (null != resultData.get(14) &&  "Y".equals(resultData.get(14)))) &&  "N".equals(resultData.get(15)))
			{
	    		Logger.log("Sending threshold email for bookingData :"+bookingData+": resultData :"+resultData+":", "Repository.java", "Repository_"+groupId, null, Logger.INFO, groupId);
	    		EventHandler eh = new EventHandler();
	    		eh.setGroupId(groupId);
				
				String body = "";
	    		
	    		if((null != resultData.get(13) &&  "Y".equals(resultData.get(13))))
	    		{
	    			body = bookingData.get(5) + "-" + bookingData.get(9);    			
	    		}
				
	    		if((null != resultData.get(14) &&  "Y".equals(resultData.get(14))))
	    		{
	    			body = body + " " + bookingData.get(9) +"-" + bookingData.get(7);
	    		}
				
				eh.setMailBody(body);    		
	    		eh.setEventName("NOOP_THRESHHOLD_EMAIL");
	    		eh.raiseEvent();
	
	    		eh.setEventName("NOOP_THRESHHOLD_SMS");
	    		eh.raiseEvent();
	    		
	    		NOOP_THRESHHOLD_EMAIL = "Y";
			}
	    	
	    	if(((null != resultData.get(4) &&  "Y".equals(resultData.get(4)))  || (null != resultData.get(9) &&  "Y".equals(resultData.get(9)))) &&  "N".equals(resultData.get(16)))
			{
	    		Logger.log("Sending noop EXCEEDED email for bookingData :"+bookingData+": resultData :"+resultData+":", "Repository.java", "Repository_"+groupId, null, Logger.INFO, groupId);
	    		EventHandler eh = new EventHandler();
	    		eh.setGroupId(groupId);
				
				String body = "";
	    		
	    		if((null != resultData.get(4) &&  "Y".equals(resultData.get(4))))
	    		{
	    			body = bookingData.get(5) + "-" + bookingData.get(9);    			
	    		}
				
	    		if((null != resultData.get(9) &&  "Y".equals(resultData.get(9))))
	    		{
	    			body = body + " " + bookingData.get(9) +"-" + bookingData.get(7);
	    		}
				
				eh.setMailBody(body);    		
	    		eh.setEventName("NOOP_EXCEEDED_EMAIL");
	    		eh.raiseEvent();
	
	    		eh.setEventName("NOOP_EXCEEDED_SMS");
	    		eh.raiseEvent();
	    		
	    		NOOP_EXCEEDED_EMAIL = "Y";
			}
	    	
	    	if("Y".equals(NOOP_THRESHHOLD_EMAIL)  || "Y".equals(NOOP_EXCEEDED_EMAIL))
	    	{
	    		SQLRepository repository 		= new SQLRepository();
	    		ArrayList<Object> params		= new ArrayList<Object>();
	    		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
	    		StringBuffer updQry				= new StringBuffer();
	    		int updateResult				= -1;
	    		
	    		try
	    		{
	    			updQry.append(" UPDATE	DealConfigMaster											");  
	    			updQry.append(" SET    	groupId = ?													");  
	    			
	    			if("Y".equals(NOOP_THRESHHOLD_EMAIL))
	    				updQry.append("     , lastThreshHoldMailSent		= 'Y'						"); 
	    			
	    			if("Y".equals(NOOP_EXCEEDED_EMAIL))
	    				updQry.append(" 	, lastFullConsumptionMailSent	= 'Y'					 	");   
	    			
	    			updQry.append(" WHERE groupId = ?  AND agencyId = ?									");
					updQry.append(" 		AND sendCountryCode = ? AND sendCurrencyCode = ? 			");
					updQry.append(" 		AND interimCountryCode = ? AND interimCurrencyCode = ?		");
					updQry.append(" 		AND recvCountryCode = ? AND recvCurrencyCode = ? 			");	
	    					
	    			params.add(groupId);
	    			paramTypes.add(0);
	    			params.add(groupId);
	    			paramTypes.add(0);
	    			params.add(bookingData.get(1));
	    			paramTypes.add(0);
	    			params.add(bookingData.get(4));
	    			paramTypes.add(0);
	    			params.add(bookingData.get(5));
	    			paramTypes.add(0);
	    			params.add(bookingData.get(8));
	    			paramTypes.add(0);
	    			params.add(bookingData.get(9));
	    			paramTypes.add(0);
	    			params.add(bookingData.get(6));
	    			paramTypes.add(0);
	    			params.add(bookingData.get(7));
	    			paramTypes.add(0);
	    			
	    			try 
	    			{			
	    				updateResult = repository.executeQuery(updQry, params, paramTypes, groupId);
	    				Logger.log("noop Threshhold email send:"+"updQry: "+updQry+"\n params :"+params+"\n updateResult:"+updateResult, "Repository.java", "Repository_"+groupId, null, Logger.INFO, groupId);
	    			}	  
	    			catch (Throwable t) 
	    			{
	    				updateResult = -1;
	    				Logger.log("Error in noop Threshhold email send: ", "Repository.java", "Repository_"+groupId, t, Logger.CRITICAL);				
	    			}
	    		}
	    		catch(Throwable t)
	    		{
	    			updateResult = -1;
	     			Logger.log("Outer Error in noop Threshhold email send : " ,"Repository.java", "Repository_"+groupId, t, Logger.CRITICAL);				
	    		}
	    		finally
	    		{
	    			params 		= null;
	    			paramTypes 	= null;
	    			updQry 	= null;
	    		} 
	    	}
	    }
    	
    	return resultData;
    }
    
    public String getMaxSequenceNumber(String reqType, String groupId) throws Throwable {
       // Logger.log("groupId: " + groupId + ", reqType: " + reqType + " inside getMaxSequenceNumber", "Repository.java", "Repository_" + groupId, null, Logger.SQL);
        Connection conn = null;
        CallableStatement proc_stmt = null;
        String  sequenceNumber = "0000000";

        conn = setRepositoryConnection(groupId);

        try {
        	proc_stmt	= conn.prepareCall("{? = call  sp_DISBREFSEQUENCEGENERATION_SEQ}");
 			
			// Register the type of the return value
			proc_stmt.registerOutParameter(1, java.sql.Types.VARCHAR);
		
			proc_stmt.execute();
			
 			sequenceNumber = proc_stmt.getString(1);

            Logger.log("sequenceNumber: " + sequenceNumber, "Repository.java", "CheckUTR", null, Logger.INFO);

        } catch (SQLException sqle) {
            Logger.log("SQLException occurred in getMaxSequenceNumber: " + sqle.getMessage(), "Repository.java", "CheckUTR", sqle, Logger.CRITICAL);
            //sequenceNumber = -1; // Default error value
        } catch (Exception e) {
            Logger.log("Exception occurred in getMaxSequenceNumber: " + e.getMessage(), "Repository.java", "CheckUTR", e, Logger.CRITICAL);
            //sequenceNumber = -1; // Default error value
        } finally {
            // Ensure the CallableStatement is closed
            try {
                if (proc_stmt != null) {
                    proc_stmt.close();
                }
            } catch (Exception e) {
                Logger.log("Exception occurred while closing CallableStatement in getMaxSequenceNumber: " + e.getMessage(), "Repository.java", "CheckUTR", e, Logger.CRITICAL);
            }

            // Ensure the Connection is closed
            try {
                if (conn != null) {
                    conn.close();
                }
            } catch (Exception e) {
                Logger.log("Exception occurred while closing Connection in getMaxSequenceNumber: " + e.getMessage(), "Repository.java", "CheckUTR", e, Logger.CRITICAL);
            }

            // Clean up
            proc_stmt = null;
            conn = null;
            closeRepositoryConnection(conn);
        }

        return sequenceNumber;
    }
     
    /* public static void main(String args[]) {
    	 
    	 SQLRepository repository = new SQLRepository();
    	 
    	 ArrayList result = new ArrayList();  
    	 StringBuffer query = new StringBuffer();
    	 
    	query.append(" SELECT                       ");
 		query.append("   EmpId						");
 		query.append(" FROM							");
 		query.append("   EMPLOYEE					");
 		query.append(" WHERE EmpId = ''				");

 		ArrayList param = new ArrayList();
 		ArrayList paramTypes = new ArrayList();
 		param.add("myname");
 		paramTypes.add("0");
 		
 		try{
 			//result = repository.getRepositoryItems(query);
 			result = repository.getRepositoryItems(query,param, paramTypes); 			
 			
 			
 		}
 		catch(Throwable t)
 		{
 		}		
 	}*/
	
}
