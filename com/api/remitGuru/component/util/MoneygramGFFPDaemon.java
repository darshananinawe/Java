package com.api.remitGuru.component.util;

import java.io.IOException;
import java.io.StringReader;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.GroupCountryCurrencyController;
import com.api.remitGuru.web.controller.ReceiveModeController;

public class MoneygramGFFPDaemon {

	SQLRepository repository = new SQLRepository();
	StringBuffer logger = new StringBuffer("");
	
	public int modifyCurrencyRateChecker(ArrayList grpCtryCurrencyInfo)
	{  
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		StringBuffer updQry		                     = new StringBuffer();
		StringBuffer delQry		                     = new StringBuffer();
		ArrayList<Object> params		             = null;
		ArrayList<Integer> paramTypes	             = null;
		int insertResult		                     = -1;		
	
		try
		{
			delQry		= new StringBuffer();
			
			delQry.append(" DELETE FROM  GroupCurrencyRate 		");
			delQry.append("	WHERE 								");
			delQry.append("		groupId 			= ?			");
			delQry.append("	AND	sendCountryCode 	= ?			");
			delQry.append("	AND	sendCurrencyCode	= ?			");
			delQry.append("	AND	recvCountryCode		= ?			");
			delQry.append("	AND	recvCurrencyCode	= ?			");
			delQry.append("	AND	recvMode			= ?			");
			delQry.append("	AND	recordStatus		= 'U'		");
	
			quries.add(delQry.toString());
	
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
	
			params.add((String)grpCtryCurrencyInfo.get(0));
			paramTypes.add(0);
			params.add((String)grpCtryCurrencyInfo.get(1));
			paramTypes.add(0);
			params.add((String)grpCtryCurrencyInfo.get(2));
			paramTypes.add(0);
			params.add((String)grpCtryCurrencyInfo.get(3));
			paramTypes.add(0);
			params.add((String)grpCtryCurrencyInfo.get(4));
			paramTypes.add(0);
			params.add((String)grpCtryCurrencyInfo.get(5));
			paramTypes.add(0);
			
			paramsList.add(params);
			paramTypesList.add(paramTypes);
	
			Logger.log("Delete Unauthorised : "+ delQry.toString() +  "  \n  params : "  + params , "MoneygramGFFPDaemon.java", "MoneygramGFFPDaemon", null, Logger.INFO,(String)grpCtryCurrencyInfo.get(0));
	
			updQry		= new StringBuffer();
	
			updQry.append(" UPDATE  GroupCurrencyRate SET					");
			updQry.append("		conversionRate		= ?,					");
			updQry.append("		PROCESSINGPARTNER		= 'TERRAPAY',		");
			updQry.append("		updatedDate		= GETDATE(),	");
			updQry.append("		authorizedDate		= GETDATE()	");
			updQry.append("	WHERE 								");
			updQry.append("		groupId 			= ?			");
			updQry.append("	AND	sendCountryCode 	= ?			");
			updQry.append("	AND	sendCurrencyCode	= ?			");
			updQry.append("	AND	recvCountryCode		= ?			");
			updQry.append("	AND	recvCurrencyCode	= ?			");
			updQry.append("	AND	recvMode			= ?			");
			updQry.append("	AND	recordStatus		= 'A'		");
	
			quries.add(updQry.toString());
	
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
	
			params.add((String)grpCtryCurrencyInfo.get(6));
			paramTypes.add(0);
			params.add((String)grpCtryCurrencyInfo.get(0));
			paramTypes.add(0);
			params.add((String)grpCtryCurrencyInfo.get(1));
			paramTypes.add(0);
			params.add((String)grpCtryCurrencyInfo.get(2));
			paramTypes.add(0);
			params.add((String)grpCtryCurrencyInfo.get(3));
			paramTypes.add(0);
			params.add((String)grpCtryCurrencyInfo.get(4));
			paramTypes.add(0);
			params.add((String)grpCtryCurrencyInfo.get(5));
			paramTypes.add(0);
			
			paramsList.add(params);
			paramTypesList.add(paramTypes);
	
			try 
			{
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList, (String)grpCtryCurrencyInfo.get(0));
				
				Logger.log("quries to A : "+ quries.toString() +  "  \n  paramsList : "  + paramsList , "MoneygramGFFPDaemon.java", "MoneygramGFFPDaemon", null, Logger.INFO);
			}
			catch (Throwable t) 
			{
				Logger.log("4000 Error in modifyCurrencyRate", "MoneygramGFFPDaemon.java", "MoneygramGFFPDaemon", t, Logger.CRITICAL,(String)grpCtryCurrencyInfo.get(0));
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("4001 Error in modifyCurrencyRate", "MoneygramGFFPDaemon.java", "MoneygramGFFPDaemon", t, Logger.CRITICAL,(String)grpCtryCurrencyInfo.get(0));
			insertResult = -1;
		}
		finally
		{
			delQry          = null;
			updQry          = null;
			quries	        = null;
			params          = null;
			paramTypes      = null;
			paramsList      = null;
			paramTypesList  = null;
		}
	
		return insertResult;
	}
	
	public int insertMoneygramGFFPFieldDtls(ArrayList recordList)
	{  
		ArrayList queries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		             = null;
		ArrayList<Integer> paramTypes	             = null;
		StringBuffer insQry		                     = new StringBuffer();
		int insertResult		                     = -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)recordList.get(0));
		
		try
		{
			//for(int x=0; x<recordList.size()-3; x=x+7)
			{
				insQry		= new StringBuffer();
				
				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
				
				int checkResult = getmoneygramGFFPDtls((String)recordList.get(0),(String)recordList.get(3),(String)recordList.get(4),(String)recordList.get(5),(String)recordList.get(6));
				
				if(checkResult > 0)
				{
					insQry.append(" UPDATE MoneygramGFFPFieldDtls SET		");
					insQry.append("			reqFieldCount 		= ?,	");//7
					insQry.append("			reqEnumFieldCount 	= ?,	");//8
					insQry.append("			reqDynFieldCount 	= ?,	");//9
					insQry.append("			reqFields 			= ?,	");//10
					insQry.append("			reqEnumFields 		= ? ,	");//11
					insQry.append("			reqDynamicFields 	= ?,	");//12
					insQry.append("			mgiTxnSesId 		= ?,	");//13
					insQry.append(" 		isChanged 			= 'Y',	");
					insQry.append(" 		updatedBy 			= ?,	");//01
					insQry.append(" 		updatedUlId 		= ?,	");//14
					insQry.append(" 		updatedDate 		= " + currentdatetime);
					insQry.append(" 		WHERE 								");
					insQry.append("		groupId = ?								");//0 
					insQry.append("	AND sendCountry = ?							");//2
					insQry.append("	AND sendCurrency = ?						");//3
					insQry.append("	AND receiveCountry = ?						");// 4
					insQry.append("	AND receiveCurrency = ?						");// 5
					insQry.append("	AND recvModeCode =  ?						");// 6
					
					queries.add(insQry.toString());
			
					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();

					
					params.add((String)recordList.get(7));
					paramTypes.add(0);
					params.add((String)recordList.get(8));
					paramTypes.add(0);
					params.add((String)recordList.get(9));
					paramTypes.add(0);
					params.add((String)recordList.get(10));
					paramTypes.add(0);
					params.add((String)recordList.get(11));
					paramTypes.add(0);
					params.add((String)recordList.get(12));
					paramTypes.add(0);
					params.add((String)recordList.get(13));
					paramTypes.add(0);
					params.add((String)recordList.get(1));//updateBy
					paramTypes.add(0);
					params.add((String)recordList.get(14));//updateID
					paramTypes.add(0);
					params.add((String)recordList.get(0));
					paramTypes.add(0);
					params.add((String)recordList.get(2));
					paramTypes.add(0);
					params.add((String)recordList.get(3));
					paramTypes.add(0);
					params.add((String)recordList.get(4));
					paramTypes.add(0);
					params.add((String)recordList.get(5));
					paramTypes.add(0);
					params.add((String)recordList.get(6));
					paramTypes.add(0);

					paramsList.add(params);
					paramTypesList.add(paramTypes);	
				}
				else
				{
					insQry.append(" INSERT INTO MoneygramGFFPFieldDtls (	");
					insQry.append("			groupId,						");//0
					insQry.append("			userId,							");//1
					insQry.append("			sendCountry,					");//2
					insQry.append("			sendCurrency,					");//3
					insQry.append("			receiveCountry,					");//4
					insQry.append("			receiveCurrency,				");//5
					insQry.append(" 		recvModeCode,					");//6
					insQry.append("			reqFieldCount,					");//7
					insQry.append("			reqEnumFieldCount,				");//8
					insQry.append("			reqDynFieldCount,				");//9
					insQry.append("			reqFields,						");//10
					insQry.append("			reqEnumFields,					");//11
					insQry.append("			reqDynamicFields,				");//12
					insQry.append("			mgiTxnSesId,					");//13
					insQry.append(" 		isChanged,						");
					insQry.append(" 		createdBy,						");//01
					insQry.append(" 		createdUlId,					");//14
					insQry.append(" 		createdDate)					");
					insQry.append(" 		VALUES 							");
					insQry.append("	( ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'N', ?, ?, " + currentdatetime +")");
					
					queries.add(insQry.toString());
			
					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();

					params.add((String)recordList.get(0));
					paramTypes.add(0);
					params.add((String)recordList.get(1));
					paramTypes.add(0);
					params.add((String)recordList.get(2));
					paramTypes.add(0);
					params.add((String)recordList.get(3));
					paramTypes.add(0);
					params.add((String)recordList.get(4));
					paramTypes.add(0);
					params.add((String)recordList.get(5));
					paramTypes.add(0);
					params.add((String)recordList.get(6));
					paramTypes.add(0);
					params.add((String)recordList.get(7));
					paramTypes.add(0);
					params.add((String)recordList.get(8));
					paramTypes.add(0);
					params.add((String)recordList.get(9));
					paramTypes.add(0);
					params.add((String)recordList.get(10));
					paramTypes.add(0);
					params.add((String)recordList.get(11));
					paramTypes.add(0);
					params.add((String)recordList.get(12));
					paramTypes.add(0);
					params.add((String)recordList.get(13));
					paramTypes.add(0);
					params.add((String)recordList.get(1));//createdBy
					paramTypes.add(0);
					params.add((String)recordList.get(14));//createdUlId
					paramTypes.add(0);

					paramsList.add(params);
					paramTypesList.add(paramTypes);	

				}
			}
			try 
			{
				insertResult = repository.executeBatch(queries, paramsList, paramTypesList,(String)recordList.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insert MoneygramGFFPFieldDtls inner catch", "MoneygramGFFPDaemon.java", "MoneygramGFFPDaemon", t, Logger.CRITICAL, (String)recordList.get(0));
			}
		}
		catch(Throwable t)
		{
			insertResult = -1;
			Logger.log("Error in insert MoneygramGFFPFieldDtls outer catch", "MoneygramGFFPDaemon.java", "MoneygramGFFPDaemon", t, Logger.CRITICAL, (String)recordList.get(0));
		}
		finally
		{
			insQry         = null;
			queries	       = null;
			params         = null;
			paramTypes     = null;
			paramsList     = null;
			paramTypesList = null;
		}

		return insertResult;
	}
	
	public int getmoneygramGFFPDataDtls(String groupId, String sendCurrency, String receiveCountry,String receiveCurrency, String recvModeCode,String xmlTag,String fieldValue)
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                = new ArrayList();
		int checkResult = -1;

		try
		{
			selectQry.append(" SELECT								");  
			selectQry.append("		groupId						");//0   
			selectQry.append("	FROM MoneygramGFFPDataDtls			");//3   
			selectQry.append("	WHERE								");//4   
			selectQry.append("		groupId = ?						");//0 
			selectQry.append("	AND sendCurrency = ?						");//
			selectQry.append("	AND receiveCountry = ?						");// 
			selectQry.append("	AND receiveCurrency = ?						");// 
			selectQry.append("	AND recvModeCode =  ?						");// 
			selectQry.append("	AND xmlTag =  ?								");// 
			selectQry.append("	AND fieldValue =  ?							");// 

			params.add(groupId);
			paramTypes.add(0);
			params.add(sendCurrency);
			paramTypes.add(0);
			params.add(receiveCountry);
			paramTypes.add(0);
			params.add(receiveCurrency);
			paramTypes.add(0);
			params.add(recvModeCode);
			paramTypes.add(0);
			params.add(xmlTag);
			paramTypes.add(0);
			params.add(fieldValue);
			paramTypes.add(0);
			
			try
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
				
				if(result != null && result.size() > 0)
				{
					checkResult = 1;
				}
			}
			catch (Throwable t)
			{
				Logger.log("Error in getmoneygramGFFPDtls() inner catch", "MoneygramGFFPDaemon.java", "MoneygramGFFPDaemon", t, Logger.CRITICAL, groupId);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getmoneygramGFFPDtls() outer catch", "MoneygramGFFPDaemon.java", "MoneygramGFFPDaemon", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params = null;
			paramTypes = null;
			selectQry = null;
		}

		return checkResult;
	}
	
	public int insertMoneygramGFFPDataDtls(ArrayList recordList)
	{  
		ArrayList queries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		             = null;
		ArrayList<Integer> paramTypes	             = null;
		StringBuffer insQry		                     = new StringBuffer();
		int insertResult		                     = -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)recordList.get(0));
		
		try
		{
			//for(int x=0; x<recordList.size()-3; x=x+7)
			{
				insQry		= new StringBuffer();
				
				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
				
				int checkResult = getmoneygramGFFPDataDtls((String)recordList.get(0),(String)recordList.get(3),(String)recordList.get(4),(String)recordList.get(5),(String)recordList.get(6),(String)recordList.get(8),(String)recordList.get(9));
				
				if(checkResult > 0)
				{
					insQry.append(" UPDATE MoneygramGFFPDataDtls SET		");
					insQry.append("			fieldType 		= ?,		");//7
					insQry.append("			fieldLabel 			= ?,	");//10
					insQry.append("			mgiTxnSesId 		= ?,	");//11
					insQry.append(" 		isActive			= 'Y',	");
					insQry.append(" 		updatedBy 			= ?,	");//01
					insQry.append(" 		updatedUlId 		= ?,	");//12
					insQry.append(" 		updatedDate 		= " + currentdatetime);
					insQry.append(" 		WHERE 								");
					insQry.append("		groupId = ?								");//0 
					insQry.append("	AND sendCountry = ?							");//2
					insQry.append("	AND sendCurrency = ?						");//3
					insQry.append("	AND receiveCountry = ?						");// 4
					insQry.append("	AND receiveCurrency = ?						");// 5
					insQry.append("	AND recvModeCode =  ?						");// 6
					insQry.append("	AND xmlTag =  ?								");// 8
					insQry.append("	AND fieldValue =  ?							");// 9
					
					queries.add(insQry.toString());
			
					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();

					
					params.add((String)recordList.get(7));
					paramTypes.add(0);
					params.add((String)recordList.get(10));
					paramTypes.add(0);
					params.add((String)recordList.get(11));
					paramTypes.add(0);
					params.add((String)recordList.get(1));//updateBy
					paramTypes.add(0);
					params.add((String)recordList.get(12));//updateID
					paramTypes.add(0);
					params.add((String)recordList.get(0));
					paramTypes.add(0);
					params.add((String)recordList.get(2));
					paramTypes.add(0);
					params.add((String)recordList.get(3));
					paramTypes.add(0);
					params.add((String)recordList.get(4));
					paramTypes.add(0);
					params.add((String)recordList.get(5));
					paramTypes.add(0);
					params.add((String)recordList.get(6));
					paramTypes.add(0);
					params.add((String)recordList.get(8));
					paramTypes.add(0);
					params.add((String)recordList.get(9));
					paramTypes.add(0);

					paramsList.add(params);
					paramTypesList.add(paramTypes);	
				}
				else
				{
					insQry.append(" INSERT INTO MoneygramGFFPDataDtls (	");
					insQry.append("			groupId,						");//0
					insQry.append("			userId,							");//1
					insQry.append("			sendCountry,					");//2
					insQry.append("			sendCurrency,					");//3
					insQry.append("			receiveCountry,					");//4
					insQry.append("			receiveCurrency,				");//5
					insQry.append(" 		recvModeCode,					");//6
					insQry.append("			fieldType,						");//7
					insQry.append("			xmlTag,							");//8
					insQry.append("			fieldValue,						");//9
					insQry.append("			fieldLabel,						");//10
					insQry.append("			mgiTxnSesId,					");//11
					insQry.append("			isNew,							");//
					insQry.append(" 		createdBy,						");//01
					insQry.append(" 		createdUlId,					");//12
					insQry.append(" 		createdDate)					");
					insQry.append(" 		VALUES 							");
					insQry.append("	( ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?,'Y',?, ?, " + currentdatetime +")");
					
					queries.add(insQry.toString());
			
					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();

					params.add((String)recordList.get(0));
					paramTypes.add(0);
					params.add((String)recordList.get(1));
					paramTypes.add(0);
					params.add((String)recordList.get(2));
					paramTypes.add(0);
					params.add((String)recordList.get(3));
					paramTypes.add(0);
					params.add((String)recordList.get(4));
					paramTypes.add(0);
					params.add((String)recordList.get(5));
					paramTypes.add(0);
					params.add((String)recordList.get(6));
					paramTypes.add(0);
					params.add((String)recordList.get(7));
					paramTypes.add(0);
					params.add((String)recordList.get(8));
					paramTypes.add(0);
					params.add((String)recordList.get(9));
					paramTypes.add(0);
					params.add((String)recordList.get(10));
					paramTypes.add(0);
					params.add((String)recordList.get(11));
					paramTypes.add(0);
					params.add((String)recordList.get(1));//createdBy
					paramTypes.add(0);
					params.add((String)recordList.get(12));//createdUlId
					paramTypes.add(0);

					paramsList.add(params);
					paramTypesList.add(paramTypes);	

				}
			}
			try 
			{
				insertResult = repository.executeBatch(queries, paramsList, paramTypesList,(String)recordList.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insert MoneygramGFFPFieldDtls inner catch", "MoneygramGFFPDaemon.java", "MoneygramGFFPDaemon", t, Logger.CRITICAL, (String)recordList.get(0));
			}
		}
		catch(Throwable t)
		{
			insertResult = -1;
			Logger.log("Error in insert MoneygramGFFPFieldDtls outer catch", "MoneygramGFFPDaemon.java", "MoneygramGFFPDaemon", t, Logger.CRITICAL, (String)recordList.get(0));
		}
		finally
		{
			insQry         = null;
			queries	       = null;
			params         = null;
			paramTypes     = null;
			paramsList     = null;
			paramTypesList = null;
		}

		return insertResult;
	}
	
	public int getmoneygramGFFPDtls(String groupId, String sendCurrency, String receiveCountry,String receiveCurrency, String recvModeCode)
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                = new ArrayList();
		int checkResult = -1;

		try
		{
			selectQry.append(" SELECT								");  
			selectQry.append("		groupId						");//0   
			selectQry.append("	FROM MoneygramGFFPFieldDtls			");//3   
			selectQry.append("	WHERE								");//4   
			selectQry.append("		groupId = ?						");//0 
			selectQry.append("	AND sendCurrency = ?						");//
			selectQry.append("	AND receiveCountry = ?						");// 
			selectQry.append("	AND receiveCurrency = ?						");// 
			selectQry.append("	AND recvModeCode =  ?						");// 

			params.add(groupId);
			paramTypes.add(0);
			params.add(sendCurrency);
			paramTypes.add(0);
			params.add(receiveCountry);
			paramTypes.add(0);
			params.add(receiveCurrency);
			paramTypes.add(0);
			params.add(recvModeCode);
			paramTypes.add(0);
			
			try
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
				
				if(result != null && result.size() > 0)
				{
					checkResult = 1;
				}
			}
			catch (Throwable t)
			{
				Logger.log("Error in getmoneygramGFFPDtls() inner catch", "MoneygramGFFPDaemon.java", "MoneygramGFFPDaemon", t, Logger.CRITICAL, groupId);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getmoneygramGFFPDtls() outer catch", "MoneygramGFFPDaemon.java", "MoneygramGFFPDaemon", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params = null;
			paramTypes = null;
			selectQry = null;
		}

		return checkResult;
	}

	public ArrayList getMoneygramMapField(ArrayList reqData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();

		query.append(" SELECT						");
		query.append("		fieldType				");
		query.append(" FROM							");
		query.append("		MoneygramGFFPFieldMap	");
		query.append(" WHERE						");
		query.append("		groupId = ?				");//0 
		query.append("	AND sendCountry = ?			");//2
		query.append("	AND sendCurrency = ?		");//3
		query.append("	AND receiveCountry = ?		");//4
		query.append("	AND receiveCurrency = ?		");//5
		query.append("	AND recvModeCode =  ?		");//6
		query.append("	AND xmlTag =  ?				");//7
		
		params.add((String) reqData.get(0));
		paramTypes.add(0);
		params.add((String) reqData.get(2));
		paramTypes.add(0);
		params.add((String) reqData.get(3));
		paramTypes.add(0);
		params.add((String) reqData.get(4));
		paramTypes.add(0);
		params.add((String) reqData.get(5));
		paramTypes.add(0);
		params.add((String) reqData.get(6));
		paramTypes.add(0);
		params.add((String) reqData.get(7));
		paramTypes.add(0);
		

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, (String) reqData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRGTNFromRefNo", "MoneygramGFFPDaemon.java", "MoneygramGFFPDaemon", t, Logger.CRITICAL, (String) reqData.get(0));
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}

	public void callMgGFFPIntegration(String groupId)
	{
		ArrayList daemonResult = new ArrayList();
		String daemonStatus = "0", daemonIsActive = "N";
		
		try
		{
			daemonResult = checkDaemonStatus(groupId, "MONEYGRAM_GFFP_DAEMON");
		}
		catch(Exception e)
		{
			Logger.log("moneygramGFFPDaemon() >> Exception in checking Daemon Status groupId : "+groupId, "MoneygramGFFPDaemon.java", "MoneygramGFFPDaemon", e, Logger.CRITICAL, groupId);
		}

		if(daemonResult != null && daemonResult.size() > 0)
		{
			for(int i=0; i < daemonResult.size(); i++)
			{
				String temp[] = (String [])daemonResult.get(i);
				daemonStatus = temp[1];
				daemonIsActive = temp[2];
			}
		}
		
		Logger.log("moneygramGFFPDaemon() >> Status " + daemonStatus + " Disb Daemon Active " + daemonIsActive, "MoneygramGFFPDaemon.java", "MoneygramGFFPDaemon", null, Logger.INFO, groupId);
		
		if(daemonStatus.equals("1") && daemonIsActive.equals("Y")) 
		{
			GroupCountryCurrencyController cntCntrl = new GroupCountryCurrencyController();
			ReceiveModeController recModeCntrl = new ReceiveModeController();
			com.api.remitGuru.component.util.MoneygramIntegration feeCnt = new 
					com.api.remitGuru.component.util.MoneygramIntegration();
			 
			HashMap<String, String> resMap = new HashMap<String, String>();

			String sendCountryCode = "",sendCurrencyCode = "",recvCountryCode = "",recvMode="",recvCurrencyCode = "",paymentModeId = "";
			String resultUrl ="", error = "", status = "",errorText = "";
						
			ArrayList sendCountryData = new ArrayList();

			try
			{
				sendCountryData  = cntCntrl.getActiveGroupCountryCurrency(groupId);
			}
			catch(Throwable t)
			{
				Logger.log("ERROR: Could Not Get Records By getActiveGroupCountryCurrency  : ", "MoneygramGFFPDaemon.java", "MoneygramGFFPDaemon", t, Logger.CRITICAL);
			}

			if(sendCountryData != null &&  sendCountryData.size() > 0)
			{
				String [] temp		= (String [])sendCountryData.get(0);
				try
				{
					sendCountryCode		= temp[2] == null ? "" : temp[2];
					sendCurrencyCode	= temp[4] == null ? "" : temp[4];
				}
				catch(Throwable t)
				{
					Logger.log("ERROR: error in getting  sendCountryData temp  : ", "MoneygramGFFPDaemon.java", "MoneygramGFFPDaemon", t, Logger.CRITICAL);
				}
			}
			
			
			//get active recv country/mode for the MONEYGRAM
			String procPartner="MONEYGRAM";
			
			ArrayList tpRecvCounrtyDataReq = new ArrayList();
			tpRecvCounrtyDataReq.add(groupId);
			tpRecvCounrtyDataReq.add(sendCountryCode);
			tpRecvCounrtyDataReq.add(procPartner);
			
			ArrayList tpRecvCounrtyData = new ArrayList();
			
			try
			{
				tpRecvCounrtyData  = getCntCurModeDtlsFromProcessingPartner(tpRecvCounrtyDataReq);
			}
			catch(Throwable t)
			{	
				Logger.log("ERROR: Could Not Get Records By getActiveGroupRecvCountryCurrency() : ", "MoneygramGFFPDaemon.java", "MoneygramGFFPDaemon", t, Logger.CRITICAL);
			}
			Logger.log("moneygram Active Recv Countries Response : "+tpRecvCounrtyData, "MoneygramGFFPDaemon.java", "MoneygramGFFPDaemon", null, Logger.INFO,groupId);

			if(null!=tpRecvCounrtyData && tpRecvCounrtyData.size()>0)
			{
				for(int x = 0; x < tpRecvCounrtyData.size(); x++)
				{
					String [] temp		= (String [])tpRecvCounrtyData.get(x);
					try
					{
						recvCountryCode		= temp[1]  == null ? "" : temp[1];
						recvCurrencyCode	= temp[2]  == null ? "" : temp[2];
						recvMode 			= temp[3]  == null ? "" : temp[3];
					}
					catch(Throwable t)
					{
						Logger.log("ERROR: error in getting  receivingCounrtyData temp  : ", "MoneygramGFFPDaemon.java", "MoneygramGFFPDaemon", t, Logger.CRITICAL);
					}
					

					ArrayList <String> exData = new ArrayList <String>();

					exData.add(groupId);
					exData.add("1234567890");
					exData.add("Daemon");					
					exData.add("1");
					exData.add(recvCountryCode);
					exData.add(recvCurrencyCode);
					exData.add(recvMode);
					exData.add("false");
					exData.add("2022-12-19T04:59:30.373-06:00");
					exData.add(sendCurrencyCode);
					exData.add(sendCurrencyCode);

					//get feeLookup
					HashMap<String,String> feeLookupres =new HashMap<>();
					try
					{
						feeLookupres = feeCnt.moneygramFeeLookup(exData);
					}
					catch(Throwable t)
					{	
						Logger.log( "moneygramFeeLookup()", "MoneygramGFFPDaemon.java","MoneygramGFFPDaemon", t, Logger.CRITICAL, groupId);
					}
					
					String mgiTransactionSessionID = "", receiveAgentID="",sendAmount="";

					if(null != feeLookupres && feeLookupres.size() > 0)
					{	
						mgiTransactionSessionID = feeLookupres.get("mgiTxnSesId") == null ? ""  : feeLookupres.get("mgiTxnSesId");
						sendAmount 				= feeLookupres.get("sendAmount") == null ? ""  : feeLookupres.get("sendAmount");
						receiveAgentID 			= feeLookupres.get("receiveAgentID") == null ? ""  : feeLookupres.get("receiveAgentID");
						Logger.log("FeeLookupRes: "+mgiTransactionSessionID+"-"+sendAmount+":"+receiveAgentID, "MoneygramGFFPDaemon.java", "MoneygramGFFPDaemon", null, Logger.INFO,groupId);
					}
					
					
					if(null !=mgiTransactionSessionID && !"".equalsIgnoreCase(mgiTransactionSessionID))
					{
						exData = new ArrayList <String>();
						exData.add(groupId);
						exData.add("0");
						exData.add("Daemon");
						exData.add(sendAmount);
						exData.add(recvCountryCode);
						exData.add(recvCurrencyCode);
						exData.add(recvMode);
						exData.add(sendCurrencyCode);
						exData.add(sendCountryCode);
						exData.add(mgiTransactionSessionID);
						exData.add(receiveAgentID);
						
						String gffpRes="";
						try
						{
							gffpRes = feeCnt.moneygramGFFP(exData);
						}
						catch(Throwable t)
						{	
							Logger.log( "moneygramFeeLookup()", "MoneygramGFFPDaemon.java","MoneygramGFFPDaemon", t, Logger.CRITICAL, groupId);
						}
						
						if(null != gffpRes && !"".equals(gffpRes))
						{	
							Logger.log("gffpRes: "+gffpRes, "MoneygramGFFPDaemon.java", "MoneygramGFFPDaemon", null, Logger.INFO,groupId);
						
							//DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
							DocumentBuilderFactory dbf = RGUtil.getDocumentBuilderFactory();
					       
							try {

					            // optional, but recommended
					            // process XML securely, avoid attacks like XML External Entities (XXE)
					            dbf.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);

					            // parse XML file
					            DocumentBuilder db = dbf.newDocumentBuilder();

					            //Document doc = db.parse(new File(FILENAME));
					           Document doc = db.parse(new InputSource(new StringReader(gffpRes)));
					            
					           // Document doc = db.parse(new File(FILENAME));
					            // optional, but recommended
					            doc.getDocumentElement().normalize();

					         
								Logger.log("Root Element: "+doc.getDocumentElement().getNodeName(), "MoneygramGFFPDaemon.java", "MoneygramGFFPDaemon", null, Logger.INFO,groupId);

					            NodeList body = doc.getElementsByTagName("soapenv:Body");
					            
					            // get <staff>
					            
					            int  reqCount=0,reqEnumCount=0,dynamicCount=0;
					            String reqFields="",reqEnumFields="",reqDynamicFields="";
					            for(int j = 0; j < body.getLength(); j++)
					            {
					            	Element bodyElement = (Element) body.item(j);
					            	NodeList productFieldInfo = bodyElement.getElementsByTagName("ac:productFieldInfo");
					                for (int temp3 = 0; temp3 < productFieldInfo.getLength(); temp3++) 
					                {
					                    Node node = productFieldInfo.item(temp3);

					                    if (node.getNodeType() == Node.ELEMENT_NODE) 
					                    {
					                        Element element = (Element) node;

					                        String xmlTag 		= element.getElementsByTagName("ac:xmlTag").item(0).getTextContent();
					                        String visibility 	= element.getElementsByTagName("ac:visibility").item(0).getTextContent();
					                        String enumerated 	= element.getElementsByTagName("ac:enumerated").item(0).getTextContent();
					                        String dynamic 		= element.getElementsByTagName("ac:dynamic").item(0).getTextContent();
					                        
					                        if("true".equalsIgnoreCase(dynamic))
					                        {
					                        	dynamicCount++;
					                        	reqDynamicFields=reqDynamicFields+xmlTag+",";
					                        }
					                        
					                        if ("REQ".equalsIgnoreCase(visibility))
					                        {
					                        	reqCount++;
					                        	reqFields=reqFields+xmlTag+",";
					                        	
					                        	if ("true".equalsIgnoreCase(enumerated))
					                            {
					                        		reqEnumCount++;
					                        		reqEnumFields=reqEnumFields+xmlTag+",";
					                        		
					                        		Element productFieldInfoElement = (Element) productFieldInfo.item(temp3);
					                            	NodeList enumeratedValues = productFieldInfoElement.getElementsByTagName("ac:enumeratedValues");
					                            	
					                            	ArrayList mgMapFieldResult =new ArrayList();
					                            	ArrayList gffpData1 = new ArrayList<String>();
					                            	String fieldType="";
					                            	
					                            	gffpData1.add(groupId);//0
					                            	gffpData1.add("0");//1-CreatedBY
					                            	gffpData1.add(sendCountryCode);//2
					                            	gffpData1.add(sendCurrencyCode);//3
					                            	gffpData1.add(recvCountryCode);//4
					                            	gffpData1.add(recvCurrencyCode);//5
					                            	gffpData1.add(recvMode);//6
					                                gffpData1.add(xmlTag);//7
					                            	gffpData1.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //14 updatedUlId
		            					            
		            					            try
		            								{
		            					            	mgMapFieldResult = getMoneygramMapField(gffpData1);
		            								}
		            								catch(Throwable t)
		            								{
		            									Logger.log("MoneygramGFFPDtls- Error in calling insertMoneygramGFFPDtls()", "MoneygramGFFPDaemon.java", "MoneygramGFFPDaemon", t, Logger.CRITICAL, groupId);
		            								}
		            					            
		            					            if(null != mgMapFieldResult && mgMapFieldResult.size()>0)
		            					            {
		            					            	String [] temp1		= (String [])mgMapFieldResult.get(0);
		            									try
		            									{
		            										fieldType			= temp1[0] == null ? "" : temp1[0];
		            									}
		            									catch(Throwable t)
			            								{
			            									Logger.log("MoneygramGFFPDtls- Error in calling insertMoneygramGFFPDtls()", "MoneygramGFFPDaemon.java", "MoneygramGFFPDaemon", t, Logger.CRITICAL, groupId);
			            								}
			            					            
		            					            }
					                            	
					                            	for (int t2 = 0; t2 < enumeratedValues.getLength(); t2++)
					                            	{
					                            		Element enumeratedValuesElement = (Element) enumeratedValues.item(j);
					                                	NodeList enumeratedValueInfo = enumeratedValuesElement.getElementsByTagName("ac:enumeratedValueInfo");
					                                	for (int t1 = 0; t1 < enumeratedValueInfo.getLength(); t1++) 
					                                    {
					                                        Node node1 = enumeratedValueInfo.item(t1);

					                                        if (node1.getNodeType() == Node.ELEMENT_NODE) 
					                                        {
					                                            Element enumeratedValueInfoElement = (Element) node;
					                                            
					                                            String value = enumeratedValueInfoElement.getElementsByTagName("ac:value").item(t1).getTextContent();
					                                            String label = enumeratedValueInfoElement.getElementsByTagName("ac:label").item(t1).getTextContent();
					                                            
					                                            ArrayList gffpData = new ArrayList<String>();

					                                            gffpData.add(groupId);//0
					                                            gffpData.add("0");//1-CreatedBY
					                                            gffpData.add(sendCountryCode);//2
					                                            gffpData.add(sendCurrencyCode);//3
					                                            gffpData.add(recvCountryCode);//4
					                                            gffpData.add(recvCurrencyCode);//5
					                                            gffpData.add(recvMode);//6
					                                            gffpData.add(fieldType);//7
					                                            gffpData.add(xmlTag);//8
					                                            gffpData.add(value);//9
					                                            gffpData.add(label);//10
					                                            gffpData.add(mgiTransactionSessionID);//11
					                                            gffpData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //14 updatedUlId
					            					            
					                                            int  insertResult1=-1;
					            					            try
					            								{
					            									insertResult1 = insertMoneygramGFFPDataDtls(gffpData);
					            								}
					            								catch(Throwable t)
					            								{
					            									Logger.log("MoneygramGFFPDtls- Error in calling insertMoneygramGFFPDtls()", "MoneygramGFFPDaemon.java", "MoneygramGFFPDaemon", t, Logger.CRITICAL, groupId);
					            								}
					            								Logger.log("insertMoneygramGFFPDtls-Result : "+insertResult1, "MoneygramGFFPDaemon.java", "MoneygramGFFPDaemon", null, Logger.INFO, groupId);

					                                            
					                                        }
					                                    }
					                            	}
					                            }
					                        }
					                    }
					                }
					            }
					            //Insert/Update GFFP in DB
					            ArrayList<String> exrateData = new ArrayList<String>();

								exrateData.add(groupId);//0
								exrateData.add("Daemon");//1-CreatedBY
								exrateData.add(sendCountryCode);//2
								exrateData.add(sendCurrencyCode);//3
								exrateData.add(recvCountryCode);//4
								exrateData.add(recvCurrencyCode);//5
								exrateData.add(recvMode);//6
								exrateData.add(""+reqCount);//7
								exrateData.add(""+reqEnumCount);//8
								exrateData.add(""+dynamicCount);//9
								exrateData.add(reqFields);//10
								exrateData.add(reqEnumFields);//11
								exrateData.add(reqDynamicFields);//12
								exrateData.add(mgiTransactionSessionID);//13
								exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //14 updatedUlId
					            
					            
					            int  insertResult=-1;
					            try
								{
									insertResult = insertMoneygramGFFPFieldDtls(exrateData);
								}
								catch(Throwable t)
								{
									Logger.log("MoneygramGFFPDtls- Error in calling insertMoneygramGFFPDtls()", "MoneygramGFFPDaemon.java", "MoneygramGFFPDaemon", t, Logger.CRITICAL, groupId);
								}
								Logger.log("insertMoneygramGFFPDtls-Result : "+insertResult, "MoneygramGFFPDaemon.java", "MoneygramGFFPDaemon", null, Logger.INFO, groupId);

					        } 
					        catch (ParserConfigurationException | SAXException | IOException e) 
					        {
								Logger.log("Error in ParserConfigurationException : ", "MoneygramGFFPDaemon.java", "MoneygramGFFPDaemon", e, Logger.CRITICAL);
					        }
						
						}
						else 
						{
							Logger.log("gffpRes blank: "+gffpRes, "MoneygramGFFPDaemon.java", "MoneygramGFFPDaemon", null, Logger.INFO,groupId);
						}
						
					}
					
				}
				
			}

		}
		else
		{
			Logger.log("moneygramGFFPDaemon Daemon Status :" + daemonStatus+": Payment Daemon Active :" + daemonIsActive,  "MoneygramGFFPDaemon.java", "MoneygramGFFPDaemon", null, Logger.INFO, groupId);
		}
	}
	
	public ArrayList checkDaemonStatus(String groupId, String daemonName)
	{
		ArrayList daemonResult   			= new ArrayList();
		ArrayList<Object> params			= new ArrayList<Object>();
		ArrayList<Integer> paramTypes		= new ArrayList<Integer>();
		StringBuffer query 					= new StringBuffer();

		query.append(" SELECT				");
		query.append("		daemonName,		");
		query.append("		status,			");
		query.append("		isActive		");
		query.append(" FROM					");
		query.append("		Daemons			");
		
		if(!"ORACLE".equals(repository.getDatabaseType(groupId)))
			query.append("		WITH(NOLOCK)	");
		
		query.append(" WHERE				");
		query.append(" 		groupId = ?		");
		query.append(" 	AND	daemonName = ?	");

		params.add(groupId);
		paramTypes.add(0);
		params.add(daemonName);
		paramTypes.add(0);

		try
		{
			//Logger.log("checkDaemonStatus : "+query+"\nparams :"+params, "FircosoftContinuityWrite.java", "FircosoftContinuityWrite", null, Logger.INFO, groupId);
			daemonResult = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkDaemonStatus", "MoneygramGFFPDaemon.java", "MoneygramGFFPDaemon", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query 		= null;
			params      = null;
			paramTypes  = null;
		}

		return daemonResult;
	}
	
	public static void main(String[] args) 
	{
		MoneygramGFFPDaemon daemon = new MoneygramGFFPDaemon();
		daemon.processDaemon();
	}
	
	public ArrayList getCntCurModeDtlsFromProcessingPartner(ArrayList cntCurDtls)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result  = new ArrayList();		
		/*
		query.append(" SELECT									");
		query.append(" 		groupId,							");//0
		query.append(" 		countryCode,						");//1		
		query.append(" 		currencyCode,						");//2
		query.append(" 		recvMode,							");//3
		query.append(" 		procPartner, 						");//4
		query.append("		isActive							");//5
		query.append(" FROM 									");
		query.append(" 		GrpCntCurProcPartner  				");
		query.append(" WHERE 									");
		query.append("  	 groupId = ?						");
		query.append(" AND	isActive	= 'Y'					");
		query.append(" AND	procPartner	= ?						");
		*/
		
		query.append(" SELECT DISTINCT									");					
		query.append(" 				a.groupId,							");
		query.append(" 				a.recvcountryCode,					");
		query.append(" 				a.recvcurrencyCode,					");
		query.append(" 				e.recvMode,							");
		query.append(" 		 		b.groupName,						");						
		query.append(" 		 		c.country, 							");						
		query.append(" 		 		d.currency, 						");						
		query.append(" 				a.isActive,							");						
		query.append(" 				c.displayOrder						");
		query.append(" 		 FROM 										");						
		query.append(" 		 		GrpCntCurRecvCntCur a,				"); 				
		query.append(" 		 		GroupMaster b,						"); 						
		query.append(" 		 		Country c,							");						
		query.append(" 		 		Currency d,							");
		query.append(" 				GrpCntCurProcPartner e				");			
		query.append(" 		 WHERE 										");		
		query.append(" 		 		a.groupId = b.groupId 				");
		query.append(" 		 AND	a.groupId = e.groupId				");				
		query.append(" 		 AND	a.recvcountryCode = c.countryCode	");	
		query.append(" 		 AND	a.recvcurrencyCode = d.currencyCode	");
		query.append(" 		 AND	a.recvcountryCode = e.countryCode	");	
		query.append(" 		 AND	a.recvcurrencyCode = e.currencyCode	");			 
		query.append(" 		 AND	a.isActive = 'Y'					");				
		query.append(" 		 AND	c.isActive = 'Y'					");
		query.append(" 		 AND	e.isActive = 'Y'					");		 
		query.append(" 		 AND	a.groupId = ?						");					
		query.append(" 		 AND	a.sendCountryCode = ?				");
		query.append(" 		 AND	e.procPartner	= ?					");			 
		query.append(" 		 ORDER BY c.displayOrder 					");
		
		params.add((String)cntCurDtls.get(0)); //groupid
		paramTypes.add(0);
		params.add((String)cntCurDtls.get(1)); //countrycode
		paramTypes.add(0);
		params.add((String)cntCurDtls.get(2)); //procPartner
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)cntCurDtls.get(0));
			
			Logger.log(" getCntCurProcessingPartnerDtls query :"+query + "\n params :" +params+ "\n result :" +result.size(), "MoneygramGFFPDaemon.java", "MoneygramGFFPDaemon", null, Logger.INFO);

		}
		catch(Throwable t)
		{
			Logger.log("Error in getCntCurProcessingPartnerDtls", "MoneygramGFFPDaemon.java", "MoneygramGFFPDaemon", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}
		
		return result;
	}

	public void processDaemon()
	{
		String daemon = "0";
		
		SimpleDateFormat bartDateFormat = new SimpleDateFormat("EEEE-MMMM-dd-yyyy HH:mm:ss");
		java.util.Date currdt = new java.util.Date();
	
		String datetime = bartDateFormat.format(currdt);
		
		String activeGroupIds = EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST") == null ? "" : EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST");//",RG,ONECARD,YR,AR,RXM,";
		
		try
		{
			if(!activeGroupIds.equals(""))
			{
				String [] grpArr = activeGroupIds.split(",");
				for(int i=1 ; i < grpArr.length; i++)
				{			
					if("BT".equals(((String)grpArr[i])) || "BPI".equals(((String)grpArr[i])) || "SDD".equals(((String)grpArr[i])) || "MBME".equals((String)grpArr[i]) )
					{
						Logger.log("Daemon started at : " + datetime+" for groupId : "+((String)grpArr[i]), "MoneygramGFFPDaemon.java","MoneygramGFFPDaemon", null, Logger.INFO,((String)grpArr[i]));
					
						MoneygramGFFPDaemon mgDaemon = new MoneygramGFFPDaemon();
					
						mgDaemon.callMgGFFPIntegration((String)grpArr[i]);
					}
				}
			}
				
		}
		catch(Throwable t)
		{
			Logger.log("Error in calling for loop Daemon at Daemon : " + daemon, "MoneygramGFFPDaemon.java","MoneygramGFFPDaemon", t, Logger.CRITICAL);
		}
	}
}

