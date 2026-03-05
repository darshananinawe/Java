package com.api.remitGuru.component.util;

import java.io.*;
import java.util.*;
import org.xml.sax.*;

import com.api.remitGuru.web.controller.IntegrationsController;

import org.w3c.dom.*;

import javax.xml.XMLConstants;
import javax.xml.parsers.*;

public class GMTGetNotifications {

	private Document parseXmlFile(String in) {
		try {
			
			// Create DocumentBuilderFactory
            //DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
			DocumentBuilderFactory dbf = RGUtil.getDocumentBuilderFactory();
            
            // Disable external entities and DTD processing
            dbf.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            dbf.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            dbf.setFeature("http://xml.org/sax/features/external-general-entities", false);
            dbf.setFeature("http://xml.org/sax/features/external-parameter-entities", false);

			DocumentBuilder db = dbf.newDocumentBuilder();
			InputSource is = new InputSource(new StringReader(in));
			return db.parse(is);
		} catch (IOException | ParserConfigurationException | SAXException e) {
			throw new RuntimeException(e);
		}
	}
	
	public int updateTransactionStatusDetails(String rgtn,String groupid,String statusCode)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry		        = new StringBuffer();
		int updateResult		        = -1;

		try
		{
			updQry.append(" UPDATE transactionstatusdetails 	");
			updQry.append("		set statusCode=?,				");	//0
			updQry.append("		updatedDate=GETDATE(),			");	//1
			updQry.append("		updatedBy='-7'					");	//2
			updQry.append("		where rgtn=?					");	//3
			

			params.add(statusCode);
			paramTypes.add(0);
			params.add(rgtn);
			paramTypes.add(0);
			
			try
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes, groupid);

				Logger.log(" updQry : " + updQry + " \n params : " + params + "\n updateResult : " + updateResult, "GMTGetNotifications.java", "GMTGetNotifications", null, Logger.INFO);
			}
			catch (Throwable t)
			{
				Logger.log("Error in KcbFundTransferInfo Inner : ", "GMTGetNotifications.java", "GMTGetNotifications", t, Logger.CRITICAL);
				updateResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in KcbFundTransferInfo : ", "GMTGetNotifications.java", "GMTGetNotifications", t, Logger.CRITICAL);
			updateResult = -1;
		}
		finally
		{
			params     = null;
			paramTypes = null;
			updQry     = null;
		}

		return updateResult;
	}
	
	private ArrayList<HashMap<String, String>> getNotificationsResponse(String xmlString,String indexValue)
	{
		
		ArrayList<HashMap<String, String>> valuesList=new ArrayList<HashMap<String, String>>();
		Document xml = parseXmlFile(xmlString);
	    NodeList childs = xml.getElementsByTagName(indexValue);
	    NodeList childList;
		    for (int i = 0; i < childs.getLength(); i++) 
		    {
		        childList = (NodeList)childs.item(i);
				HashMap<String, String> values = new HashMap<String, String>();
		        Node child;
		        for (int j = 0; j < childList.getLength(); j++) 
				{
		            child = childList.item(j);
		            values.put(child.getNodeName(), child.getTextContent());
		        }
				valuesList.add(values);
			}
		return valuesList;
	}
	
	
	com.api.remitGuru.web.controller.SQLRepositoryController repository = new com.api.remitGuru.web.controller.SQLRepositoryController();
	
	public ArrayList getNonCompleteTransactions(String groupId) {
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();
		try
		{
			selectQry.append(" select ");
			selectQry.append(" a.rgtn ");
			selectQry.append(" from transactionstatusdetails a ");
			selectQry.append(" where ");
			selectQry.append(" a.statuscode not in (203,301,307) ");
	
			
			try
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes, groupId);
				Logger.log(" selectQry : " + selectQry + "\n params : " + params, "GMTGetNotifications.java", "GMTGetNotifications", null, Logger.INFO);
			}
			catch(Throwable t)
			{
				Logger.log("Error in getTransactionDetails inner", "GMTGetNotifications.java", "GMTGetNotifications", t, Logger.CRITICAL);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionDetails ", "GMTGetNotifications.java", "GMTGetNotifications", t, Logger.CRITICAL);
		}
		finally
		{
			params		= null;
			paramTypes	= null;
			selectQry	= null;
		}
		return result;
	}
	
	public ArrayList getInsertTransaction(String groupId,String receipt,String rgtn)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();
		try
		{
			selectQry.append(" select ");
			selectQry.append(" count(1) cnt ");
			selectQry.append(" from KcbGMTInsertStatus a ");
			selectQry.append(" where ");
			selectQry.append(" a.gmtReceipt=? ");
			selectQry.append(" and a.groupid=? ");
			selectQry.append(" and a.rgtn=? "); 
			
			params.add(receipt);//receipt
			paramTypes.add(0);
			params.add(groupId);//groupId
			paramTypes.add(0);
			params.add(rgtn);//rgtn
			paramTypes.add(0);
			
			try
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes, groupId);
				Logger.log(" selectQry : " + selectQry + "\n params : " + params, "GMTGetNotifications.java", "GMTGetNotifications", null, Logger.INFO);
			}
			catch(Throwable t)
			{
				Logger.log("Error in getTransactionDetails inner", "GMTGetNotifications.java", "GMTGetNotifications", t, Logger.CRITICAL);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionDetails ", "GMTGetNotifications.java", "GMTGetNotifications", t, Logger.CRITICAL);
		}
		finally
		{
			params		= null;
			paramTypes	= null;
			selectQry	= null;
		}
		return result;
	}
	
	public int addNotificationsStatus(ArrayList<String> insData)
	{
		ArrayList<Object> params			= new ArrayList<Object>();
		ArrayList<Integer> paramTypes		= new ArrayList<Integer>();
		StringBuffer insQry		        	= new StringBuffer();
		int insertResult		            = -1;
		
		try
		{	
				insQry.append("	INSERT into 				");
				insQry.append("	KcbGetNotifications("		 );
				insQry.append("		groupId,				");//0
				insQry.append("		loginId,				");//1
				insQry.append("		request,			");//2
				insQry.append("		response,			");//3
				insQry.append("		password,			");//4
				insQry.append("		receipt,				");//5
				insQry.append("		status,			");//6
				insQry.append("		statusDate,				");//7
				insQry.append("		thirdPartyReceipt,				");//8
				insQry.append("		wireDate,				");//9
				insQry.append("		createdBy,				");//10
				insQry.append("		createdDate				");
				insQry.append(" )VALUES (					");
				insQry.append("		? , 					");//0	groupId
				insQry.append("		? , 					");//1	loginId
				insQry.append("		? , 					");//2	request
				insQry.append("		? , 					");//3	response
				insQry.append("		? , 					");//4	password
				insQry.append("		? , 					");//5	receipt
				insQry.append("		? , 					");//6	status
				insQry.append("		? , 					");//7	statusDate
				insQry.append("		? , 					");//8	thirdPartyReceipt
				insQry.append("		? , 					");//9	wireDate
				insQry.append("		? , 					");//10	loginId
				insQry.append("		GETDATE()) 				");
				
				params.add((String)insData.get(0));//groupId
				paramTypes.add(0);
				params.add((String)insData.get(1));//loginId
				paramTypes.add(0);
				params.add((String)insData.get(2));//request
				paramTypes.add(0);
				params.add((String)insData.get(3));//response
				paramTypes.add(0);
				params.add((String)insData.get(4));//password
				paramTypes.add(0);
				params.add((String)insData.get(5));//receipt
				paramTypes.add(0);
				params.add((String)insData.get(6));//status
				paramTypes.add(0);
				params.add((String)insData.get(7));//statusDate
				paramTypes.add(0);
				params.add((String)insData.get(8));//thirdPartyReceipt
				paramTypes.add(0);
				params.add((String)insData.get(9));//wireDate
				paramTypes.add(0);
				params.add((String)insData.get(1));//loginId
				paramTypes.add(0);
			
				try
				{
					insertResult = repository.executeQuery(insQry, params, paramTypes, (String)insData.get(0));
					
					Logger.log(" add KcbGMTInsertStatus insertResult : " + insertResult , "GMTGetNotifications.java", "GMTGetNotifications",null,  Logger.INFO);
				}
				catch (Throwable t) 
				{
					Logger.log("Error in KcbGMTInsertStatus", "GMTGetNotifications.java", "GMTGetNotifications", t, Logger.CRITICAL);
					insertResult = -1;
				}
					
		}
		catch(Throwable t)
		{
			Logger.log("Error in KcbGMTInsertStatus", "GMTGetNotifications.java", "GMTGetNotifications", t, Logger.CRITICAL);
			insertResult = -1;
		}
		finally
		{
			params     = null;
			paramTypes = null;
			insQry     = null;
		}
		return insertResult;
	}
	
	public int addAPIActionStatus(ArrayList<String> insData)
	{
		ArrayList<Object> params			= new ArrayList<Object>();
		ArrayList<Integer> paramTypes		= new ArrayList<Integer>();
		StringBuffer insQry		        	= new StringBuffer();
		int insertResult		            = -1;
		
		try
		{	
				insQry.append("	INSERT into 				");
				insQry.append("	KcbActionAPI("		 		 );
				insQry.append("		groupId,				");//0
				insQry.append("		loginId,				");//1
				insQry.append("		request,				");//2
				insQry.append("		response,				");//3
				insQry.append("		apiName,				");//4
				insQry.append("		gmtSenderId,			");//5
				insQry.append("		gmtReceiverId,			");//6
				insQry.append("		gmtErrorCode,			");//7
				insQry.append("		gmtStatus,				");//8
				insQry.append("		gmtPassword,			");//9
				insQry.append("		gmtReceipt,				");//10
				insQry.append("		gmtMessage,				");//11
				insQry.append("		gmtValid,				");//12
				insQry.append("		createdBy,				");//13
				insQry.append("		rgtn,					");//14
				insQry.append("		createdDate				");
				insQry.append(" )VALUES (					");
				insQry.append("		? , 					");//0	groupId
				insQry.append("		? , 					");//1	loginId
				insQry.append("		? , 					");//2	request
				insQry.append("		? , 					");//3	response
				insQry.append("		? , 					");//4	apiName
				insQry.append("		? , 					");//5	gmtSenderId
				insQry.append("		? , 					");//6	gmtReceiverId
				insQry.append("		? , 					");//7	gmtErrorCode
				insQry.append("		? , 					");//8	gmtStatus
				insQry.append("		? , 					");//9	gmtPassword
				insQry.append("		? , 					");//10	gmtReceipt
				insQry.append("		? , 					");//11	gmtMessage
				insQry.append("		? , 					");//12	gmtValid
				insQry.append("		? , 					");//13	loginId
				insQry.append("		? , 					");//14	rgtn
				insQry.append("		GETDATE()) 				");
				
				params.add((String)insData.get(0));//groupId
				paramTypes.add(0);
				params.add((String)insData.get(1));//loginId
				paramTypes.add(0);
				params.add((String)insData.get(2));//request
				paramTypes.add(0);
				params.add((String)insData.get(3));//response
				paramTypes.add(0);
				params.add((String)insData.get(4));//response
				paramTypes.add(0);
				params.add((String)insData.get(5));//gmtSenderId
				paramTypes.add(0);
				params.add((String)insData.get(6));//gmtReceiverId
				paramTypes.add(0);
				params.add((String)insData.get(7));//gmtErrorCode
				paramTypes.add(0);
				params.add((String)insData.get(8));//gmtStatus
				paramTypes.add(0);
				params.add((String)insData.get(9));//gmtPassword
				paramTypes.add(0);
				params.add((String)insData.get(10));//gmtReceipt
				paramTypes.add(0);
				params.add((String)insData.get(11));//gmtMessage
				paramTypes.add(0);
				params.add((String)insData.get(12));//gmtValid
				paramTypes.add(0);
				params.add((String)insData.get(1));//loginId
				paramTypes.add(0);
				params.add((String)insData.get(13));//rgtn
				paramTypes.add(0);
				
			
				try
				{
					insertResult = repository.executeQuery(insQry, params, paramTypes, (String)insData.get(0));
					
					Logger.log(" add KcbGMTInsertStatus insertResult : " + insertResult , "GMTGetNotifications.java", "GMTGetNotifications",null,  Logger.INFO);
				}
				catch (Throwable t) 
				{
					Logger.log("Error in KcbGMTInsertStatus", "GMTGetNotifications.java", "GMTGetNotifications", t, Logger.CRITICAL);
					insertResult = -1;
				}
					
		}
		catch(Throwable t)
		{
			Logger.log("Error in KcbGMTInsertStatus", "GMTGetNotifications.java", "GMTGetNotifications", t, Logger.CRITICAL);
			insertResult = -1;
		}
		finally
		{
			params     = null;
			paramTypes = null;
			insQry     = null;
		}
		return insertResult;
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
			Logger.log("Error in checkDaemonStatus", "GMTGetNotifications.java", "GMTGetNotifications", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query 		= null;
			params      = null;
			paramTypes  = null;
		}

		return daemonResult;
	}
	
	public String confirmAction(String soapActionValue,String receipt,String rgtn,String groupId)
	{
			
			String formattedSOAPResponse="";
			String requestXML = "";
			String returnMsg="";
			APIHandler api = new APIHandler(groupId, "GMT_CONFIRM_ACTION");
			api.getIntegrationDetails(api.getGroupId(), api.getApiName());
			
			if("Y".equals(api.getIntgCallFlag()))
			{
				api.setReqMethod("POST");
				
				//specific for IMPS
				api.setPostQueryParamFlag(false);
				
				HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
				//reqPropertyMap.put("Accept", "application/json");
				
				HashMap<String,String> propMap = new HashMap<String,String>();
				
				IntegrationsController intgCntrl = new IntegrationsController();
				
				try
				{
					propMap = intgCntrl.getApiPropDetails(groupId,"GMT_CONFIRM_ACTION");
				}
				catch(Throwable t)
				{	
					Logger.log( "4003 Error in GMTInsertTransaction   ", "GMTGetNotifications.java","GMTGetNotifications", t, Logger.CRITICAL, groupId);
				}
				
				String alias ="",user ="",pass ="",readTimeOut="",connectionTimeOut="",SOAPAction="";
				if(null != propMap && propMap.size() > 0)
				{
					alias = propMap.get("alias") == null ? "" : propMap.get("alias");
					user = propMap.get("user") == null ? "" :  propMap.get("user");
					pass = propMap.get("pass") == null ? "" : propMap.get("pass");
					SOAPAction = propMap.get("SOAPAction") == null ? "" : propMap.get("SOAPAction");
					readTimeOut = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
					connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				}
				else
				{
					Logger.log(" Api  properties not found  GMTInsertTransaction : " , "GMTGetNotifications.java", "GMTGetNotifications", null, Logger.INFO,groupId);
				}
				
				SOAPAction=SOAPAction+""+soapActionValue;
				reqPropertyMap.put("Content-Type", "text/xml; charset=utf-8");
				reqPropertyMap.put("SOAPAction", SOAPAction);
				api.setReqPropertyMap(reqPropertyMap);
				
				api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
				api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
				
				
						ArrayList<String> reqValueList = new ArrayList<String>();	
						
						reqValueList.add(soapActionValue); //soapActionValue 0
						reqValueList.add(alias); // alias 1
						reqValueList.add(user); //user  2
						reqValueList.add(pass); //pass 3
						reqValueList.add(receipt); //receipt 4
						reqValueList.add(soapActionValue); //soapActionValue 5
						api.setReqValueList(reqValueList);	
												
						String res = "";

						api.setRequestBodyData();
						requestXML=api.getRequestBody();
												
						if("N".equals(api.getStopFlag()))
						{
							api.setReqValueList(reqValueList);
							
							res = api.executeApi();
							
							Logger.log("res : " + res , "GMTGetNotifications.java", "GMTGetNotifications", null, Logger.INFO,groupId);
							
							
							formattedSOAPResponse = res;
							Logger.log("Output String :"+formattedSOAPResponse, "GMTGetNotifications.java", "GMTGetNotifications", null, Logger.INFO,groupId);
							
							ArrayList<HashMap<String, String>> getValues = getNotificationsResponse(formattedSOAPResponse,soapActionValue+"Result");
							Logger.log(soapActionValue+" getValues :"+getValues, "GMTGetNotifications.java", "GMTGetNotifications", null, Logger.INFO,groupId);
							HashMap<String, String> notificationValue = new HashMap<String, String>();
							for(int k=0;k<getValues.size();k++)
							{
								notificationValue=(HashMap<String, String>)getValues.get(k);
								Logger.log(soapActionValue+" :"+notificationValue, "GMTGetNotifications.java", "GMTGetNotifications", null, Logger.INFO,groupId);
								ArrayList<String> insData=new ArrayList<String>();
								insData.add("KCB");
								insData.add("SYSTEM");
								insData.add(requestXML);
								insData.add(formattedSOAPResponse);
								insData.add(soapActionValue);
								insData.add((String)notificationValue.get("a:SenderID"));
								insData.add((String)notificationValue.get("a:ReceiverID"));
								insData.add((String)notificationValue.get("a:Error"));
								insData.add((String)notificationValue.get("a:Status"));
								insData.add((String)notificationValue.get("a:Password"));
								insData.add((String)notificationValue.get("a:Receipt"));
								insData.add((String)notificationValue.get("a:Message"));
								insData.add((String)notificationValue.get("a:Valid"));
								insData.add(rgtn);
								
								int insertResult=addAPIActionStatus(insData);
								if(insertResult!=-1)
									Logger.log("addAPIActionStatus insert Successfully", "GMTGetNotifications.java", "GMTGetNotifications", null, Logger.INFO,groupId);
								else
									Logger.log("addAPIActionStatus insert fail", "GMTGetNotifications.java", "GMTGetNotifications", null, Logger.INFO,groupId);
								
								
								if(!"".equals(soapActionValue) && "ConfirmCollection".equals(soapActionValue))
								{
									int updateResult=updateTransactionStatusDetails(rgtn,"KCB","202");
									if(updateResult!=-1)
										Logger.log("ConfirmCollection Status Updated Success", "GMTGetNotifications.java", "GMTGetNotifications", null,Logger.INFO,groupId);
									else
										Logger.log("ConfirmCollection Status Updated Success fail", "GMTGetNotifications.java", "GMTGetNotifications", null, Logger.INFO,groupId);
								}
								if(!"".equals(soapActionValue) && "ConfirmCancellation".equals(soapActionValue))
								{
									int updateResult=updateTransactionStatusDetails(rgtn,"KCB","301");
									if(updateResult!=-1)
										Logger.log("Cancel Status Updated Success", "GMTGetNotifications.java", "GMTGetNotifications", null,Logger.INFO,groupId);
									else
										Logger.log("Cancel Status Updated Success fail", "GMTGetNotifications.java", "GMTGetNotifications", null, Logger.INFO,groupId);
								}
								
							}
							
						}
						else
						{
							Logger.log("Daemon is stopped : " + api.toString() , "API_Integrations.java", "GMT_COMPLIANCE_CHECK_Integrations", null, Logger.INFO,groupId);	
						}
				
				returnMsg="Success";
			}
			else
			{
				returnMsg="Fail";
				Logger.log("Integartion is stopped due to issues " + api.toString() , "GMTGetNotifications.java", "GMTGetNotifications", null, Logger.INFO,groupId);
			}

			
		return returnMsg;	
	}
	
	
	public String getNotifications()
	{
			String groupId="KCB";
			String formattedSOAPResponse="";
			String requestXML = "";
			String returnMsg="";
			APIHandler api = new APIHandler(groupId, "GMT_GET_NOTIFICATIONS");
			api.getIntegrationDetails(api.getGroupId(), api.getApiName());
			
			
			if("Y".equals(api.getIntgCallFlag()))
			{
				api.setReqMethod("POST");
				
				//specific for IMPS
				api.setPostQueryParamFlag(false);
				
				HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
				//reqPropertyMap.put("Accept", "application/json");
				
				HashMap<String,String> propMap = new HashMap<String,String>();
				
				IntegrationsController intgCntrl = new IntegrationsController();
				
				try
				{
					propMap = intgCntrl.getApiPropDetails(groupId,"GMT_GET_NOTIFICATIONS");
				}
				catch(Throwable t)
				{	
					Logger.log( "4003 Error in GMTGetNorifications   ", "GMTGetNotifications.java","GMTGetNotifications", t, Logger.CRITICAL, groupId);
				}
				
				String alias ="",user ="",pass ="",SOAPAction="",readTimeOut="",connectionTimeOut="";
				if(null != propMap && propMap.size() > 0)
				{
					alias = propMap.get("alias") == null ? "" : propMap.get("alias");
					user = propMap.get("user") == null ? "" :  propMap.get("user");
					pass = propMap.get("pass") == null ? "" : propMap.get("pass");
					SOAPAction = propMap.get("SOAPAction") == null ? "" : propMap.get("SOAPAction");
					readTimeOut = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
					connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				}
				else
				{
					Logger.log(" Api  properties not found  GMTGetNorifications : " , "GMTGetNotifications.java", "GMTGetNotifications", null, Logger.INFO,groupId);
				}
				
				
				reqPropertyMap.put("Content-Type", "text/xml; charset=utf-8");
				reqPropertyMap.put("SOAPAction", SOAPAction);
				api.setReqPropertyMap(reqPropertyMap);
				
				api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
				api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
				
				
						ArrayList<String> reqValueList = new ArrayList<String>();	
						
						reqValueList.add(alias); // alias 0
						reqValueList.add(user); //user  1
						reqValueList.add(pass); //pass 2
						api.setReqValueList(reqValueList);	
												
						String res = "";

						api.setRequestBodyData();
						requestXML=api.getRequestBody();
						
						if("N".equals(api.getStopFlag()))
						{
							api.setReqValueList(reqValueList);
							
							res = api.executeApi();
													
							
							formattedSOAPResponse = res;
							
							ArrayList<HashMap<String, String>> getValues = getNotificationsResponse(formattedSOAPResponse,"a:wsNotifications");
							
							ArrayList rgtnList=getNonCompleteTransactions(groupId);

							ArrayList nonCompleteRGTNs=new ArrayList<>();
							if(rgtnList != null && rgtnList.size() > 0)
							{
								for(int i=0; i < rgtnList.size(); i++)
								{
									String temp[] = (String [])rgtnList.get(i);
									nonCompleteRGTNs.add(temp[0]);
								}
							}
							
							Logger.log("nonCompleteRGTNs size :"+nonCompleteRGTNs.size(), "GMTGetNotifications.java", "GMTGetNotifications", null, Logger.INFO,groupId);
							Logger.log("nonCompleteRGTNs  :"+nonCompleteRGTNs.toString(), "GMTGetNotifications.java", "GMTGetNotifications", null, Logger.INFO,groupId);

							
							for(int k=0;k<getValues.size();k++)
							{
								
								HashMap<String, String> notificationValue=(HashMap<String, String>)getValues.get(k);
								
								if(nonCompleteRGTNs!=null && nonCompleteRGTNs.indexOf(notificationValue.get("a:ThirdPartyReceipt"))<0) {
									continue;	
								}
																
								ArrayList getInsertTxn=getInsertTransaction(groupId,notificationValue.get("a:Receipt"),notificationValue.get("a:ThirdPartyReceipt"));
								String insertCount="";
								if(getInsertTxn != null && getInsertTxn.size() > 0)
								{
									for(int i=0; i < getInsertTxn.size(); i++)
									{
										String temp[] = (String [])getInsertTxn.get(i);
										insertCount = temp[0];
									}
								}
								//Logger.log("insertCount :"+insertCount, "GMTGetNotifications.java", "GMTGetNotifications", null, Logger.CRITICAL);
								if(!"0".equals(insertCount))
								{
									Logger.log("notificationValue :"+notificationValue, "GMTGetNotifications.java", "GMTGetNotifications", null, Logger.INFO,groupId);
									Logger.log("a:Receipt :"+notificationValue.get("a:Receipt"), "GMTGetNotifications.java", "GMTGetNotifications", null, Logger.INFO,groupId);
									Logger.log("a:Status :"+notificationValue.get("a:Status"), "GMTGetNotifications.java", "GMTGetNotifications", null, Logger.INFO,groupId);
									ArrayList<String> insData=new ArrayList<String>();
									insData.add(groupId);
									insData.add("SYSTEM");
									insData.add(requestXML);
									insData.add(formattedSOAPResponse);
									insData.add((String)notificationValue.get("a:Password"));
									insData.add((String)notificationValue.get("a:Receipt"));
									insData.add((String)notificationValue.get("a:Status"));
									insData.add((String)notificationValue.get("a:StatusDate"));
									insData.add((String)notificationValue.get("a:ThirdPartyReceipt"));
									insData.add((String)notificationValue.get("a:WireDate"));
									
									int insertResult=addNotificationsStatus(insData);
									if(insertResult!=-1)
									{
										
										if(!"".equals(notificationValue.get("a:Status")) && "Updated".equals(notificationValue.get("a:Status")))
										{
											Logger.log("ConfirmModification", "GMTGetNotifications.java", "GMTGetNotifications", null, Logger.INFO,groupId);
											confirmAction("ConfirmModification",notificationValue.get("a:Receipt"),notificationValue.get("a:ThirdPartyReceipt"),groupId);
										}
										if(!"".equals(notificationValue.get("a:Status")) && "Void".equals(notificationValue.get("a:Status")))
										{
											Logger.log("ConfirmCancellation", "GMTGetNotifications.java", "GMTGetNotifications", null, Logger.INFO,groupId);
											confirmAction("ConfirmCancellation",notificationValue.get("a:Receipt"),notificationValue.get("a:ThirdPartyReceipt"),groupId);
										}
										if(!"".equals(notificationValue.get("a:Status")) && "Released".equals(notificationValue.get("a:Status")))
										{
											Logger.log("ConfirmRelease", "GMTGetNotifications.java", "GMTGetNotifications", null, Logger.INFO,groupId);
											confirmAction("ConfirmRelease",notificationValue.get("a:Receipt"),notificationValue.get("a:ThirdPartyReceipt"),groupId);
										}
										if(!"".equals(notificationValue.get("a:Status")) && "Collected".equals(notificationValue.get("a:Status")))
										{
											Logger.log("ConfirmCollection", "GMTGetNotifications.java", "GMTGetNotifications", null, Logger.INFO,groupId);
											confirmAction("ConfirmCollection",notificationValue.get("a:Receipt"),notificationValue.get("a:ThirdPartyReceipt"),groupId);
										}
										if(!"".equals(notificationValue.get("a:Status")) && "Paid".equals(notificationValue.get("a:Status")))
										{
											Logger.log("ConfirmPayment", "GMTGetNotifications.java", "GMTGetNotifications", null, Logger.INFO,groupId);
											confirmAction("ConfirmPayment",notificationValue.get("a:Receipt"),notificationValue.get("a:ThirdPartyReceipt"),groupId);
										}
									}
								}
							}
							
						}
						else
						{
							Logger.log("Daemon is stopped : " + api.toString() , "GMTGetNotifications.java", "GMTGetNotifications", null, Logger.INFO,groupId);	
						}
				
				returnMsg="Success";
			}
			else
			{
				returnMsg="Fail";
				Logger.log("Integartion is stopped due to issues " + api.toString() , "GMTGetNotifications.java", "GMTGetNotifications", null, Logger.INFO,groupId);
			}

		return returnMsg;	
	}
	
	public void processGmtNotifications()
	{
		String groupId="KCB";
		ArrayList daemonResult = new ArrayList();
		String daemonStatus = "0", daemonIsActive = "N";
		try
		{
			daemonResult = checkDaemonStatus(groupId, "GMT_GET_NOTIFICATIONS_DAEMON");
		}
		catch(Exception e)
		{
			Logger.log("executePostIftForNeftDaemon() >> Exception in checking Daemon Status groupId : "+groupId, "getNotifications.java", "GMTGetNotifications", e, Logger.CRITICAL, groupId);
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
		
		Logger.log("GMT_GET_NOTIFICATIONS_DAEMON Daemon() >> Status " + daemonStatus + " GMT_GET_NOTIFICATIONS_DAEMON Daemon Active " + daemonIsActive, "getNotifications.java", "GMTGetNotifications", null, Logger.INFO, groupId);
		
		if(daemonStatus.equals("1") && daemonIsActive.equals("Y"))
		{
			Logger.log(" ********** GetNotifications DAEMON STARTS **********", "GMTGetNotifications.java", "GMTGetNotifications", null, Logger.INFO, groupId);
			
			try
			{
					String formattedSOAPResponse=getNotifications();
			}
			catch(Throwable t)
			{
				Logger.log("Error in getNotificationsResponse calling ", "GMTGetNotifications.java","GMTGetNotifications", t, Logger.CRITICAL, groupId);
			}
			Logger.log(" ********** GetNotifications DAEMON ENDS **********", "GMTGetNotifications.java", "GMTGetNotifications", null, Logger.INFO, groupId);
	
		}
	}

}
