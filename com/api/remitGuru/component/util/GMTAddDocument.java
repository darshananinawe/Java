package com.api.remitGuru.component.util;

import java.io.*;
import java.util.*;
import org.xml.sax.*;

import com.api.remitGuru.web.controller.IntegrationsController;

import org.w3c.dom.*;
import javax.xml.parsers.*;


public class GMTAddDocument {
	// parse XML
	private Document parseXmlFile(String in) {
		try {
			DocumentBuilderFactory dbf = RGUtil.getDocumentBuilderFactory();

			DocumentBuilder db = dbf.newDocumentBuilder();
			InputSource is = new InputSource(new StringReader(in));
			return db.parse(is);
		} catch (IOException | ParserConfigurationException | SAXException e) {
			throw new RuntimeException(e);
		}
	}
	
	/*public byte[] getByteOfDoc(File kycDocfile)
	{
		byte[] bytes = null;
		
		try
		{
			bytes = new byte[(int)kycDocfile.length()];
			FileInputStream fileInputStream = new FileInputStream(kycDocfile);
			fileInputStream.read(bytes);
			fileInputStream.close();
			
			Logger.log(" getByteOfDoc : " + bytes , "addDocument.jsp", "GMTAddDocument", null, Logger.INFO);
		}
		catch(Throwable t)
		{			 
			Logger.log("Error in getByteOfDoc : ", "addDocument.jsp", "GMTAddDocument", t, Logger.CRITICAL);
		}

		return bytes;
	}*/
	
	com.api.remitGuru.web.controller.SQLRepositoryController repository = new com.api.remitGuru.web.controller.SQLRepositoryController();
	public ArrayList<Object[]> getTransactionDetails(String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList<Object[]> result				= new ArrayList<Object[]>();
		try
		{
			selectQry.append(" select ");
			selectQry.append(" a.rgtn, ");
			selectQry.append(" c.userId, ");
			selectQry.append(" g.docName documentType,");
			selectQry.append(" d.fileName, ");
			selectQry.append(" a.gmtPassword, ");
			selectQry.append(" 'Document Upload' comments, ");
			selectQry.append(" f.filedata ");
			selectQry.append(" from kcbgmtInsertStatus a left join KcbAddDocumentStatus e on a.rgtn=e.rgtn, ");
			selectQry.append(" transactions b, ");
			selectQry.append(" UserMaster c, ");
			selectQry.append(" SenderRiskDocUploadDetails d, ");
			selectQry.append(" FileUploadDetails f, ");
			selectQry.append(" DocumentMaster g ");
			selectQry.append(" where ");
			selectQry.append(" a.rgtn=b.rgtn ");
			selectQry.append(" and b.sendUserId=c.userId ");
			selectQry.append(" and c.userId=d.userId ");
			selectQry.append(" and a.gmtStatus='Created' "); 
			selectQry.append(" and d.srduid=f.srduid ");
			selectQry.append(" and d.docType=g.docType ");	
			selectQry.append(" and d.createdDate=(select max(h.createdDate) from SenderRiskDocUploadDetails h where d.userid=h.userid) ");			
			selectQry.append(" and e.rgtn is null "); 
			selectQry.append(" and a.groupid=? "); 
			
			params.add(groupId);//groupId
			paramTypes.add(0);
			
			try
			{
				//result = repository.getRepositoryItems(selectQry, params, paramTypes, groupId);
				result = repository.getRepositoryItems2(selectQry, params, paramTypes, groupId);
				Logger.log(" getTransactionDetails result : " + result.size() + "\n params : " + params, "GMTAddDocument.java", "GMTAddDocument", null, Logger.INFO);
			}
			catch(Throwable t)
			{
				Logger.log("Error in getTransactionDetails inner", "GMTAddDocument.java", "GMTAddDocument", t, Logger.CRITICAL);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionDetails ", "GMTAddDocument.java", "GMTAddDocument", t, Logger.CRITICAL);
		}
		finally
		{
			params		= null;
			paramTypes	= null;
			selectQry	= null;
		}
		return result;
	}
	
	public int addDocumentStatus(ArrayList<String> insData)
	{
		ArrayList<Object> params			= new ArrayList<Object>();
		ArrayList<Integer> paramTypes		= new ArrayList<Integer>();
		StringBuffer insQry		        	= new StringBuffer();
		int insertResult		            = -1;
		
		try
		{	
				insQry.append("	INSERT into 				");
				insQry.append("	KcbAddDocumentStatus("		 );
				insQry.append("		groupId,				");//0
				insQry.append("		loginid,				");//1
				insQry.append("		request,				");//2
				insQry.append("		response,				");//3
				insQry.append("		rgtn,					");//4
				insQry.append("		gmtSenderId,			");//5
				insQry.append("		gmtReceiverId,			");//6
				insQry.append("		gmtErrorCode,			");//7
				insQry.append("		gmtStatus,				");//8
				insQry.append("		gmtPassword,			");//9
				insQry.append("		gmtReceipt,				");//10
				insQry.append("		gmtMessage,				");//11
				insQry.append("		gmtValid,				");//12
				insQry.append("		createdDate				");
				insQry.append(" )VALUES (					");
				insQry.append("		? , 					");//0	groupId
				insQry.append("		? , 					");//1	loginId
				insQry.append("		? , 					");//2	request
				insQry.append("		? , 					");//3	response
				insQry.append("		? , 					");//4	rgtn
				insQry.append("		? , 					");//5	gmtSenderId
				insQry.append("		? , 					");//6	gmtReceiverId
				insQry.append("		? , 					");//7	gmtErrorCode
				insQry.append("		? , 					");//8	gmtStatus
				insQry.append("		? , 					");//9	gmtPassword
				insQry.append("		? , 					");//10	gmtReceipt
				insQry.append("		? , 					");//11	gmtMessage
				insQry.append("		? , 					");//12	gmtValid
				insQry.append("		GETDATE()) 				");
				
				params.add((String)insData.get(0));//groupId
				paramTypes.add(0);
				params.add((String)insData.get(1));//loginid
				paramTypes.add(0);
				params.add((String)insData.get(2));//request
				paramTypes.add(0);
				params.add((String)insData.get(3));//response
				paramTypes.add(0);
				params.add((String)insData.get(4));//rgtn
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
			
				try
				{
					insertResult = repository.executeQuery(insQry, params, paramTypes, (String)insData.get(0));
					
					Logger.log(" add KcbGMTInsertStatus insertResult : " + insertResult , "GMTAddDocument.java", "GMTAddDocument",null,  Logger.INFO);
				}
				catch (Throwable t) 
				{
					Logger.log("Error in KcbGMTInsertStatus", "GMTAddDocument.java", "GMTAddDocument", t, Logger.CRITICAL);
					insertResult = -1;
				}
					
		}
		catch(Throwable t)
		{
			Logger.log("Error in KcbGMTInsertStatus", "GMTAddDocument.java", "GMTAddDocument", t, Logger.CRITICAL);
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
			Logger.log("Error in checkDaemonStatus", "GMTAddDocument.java", "GMTAddDocument", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query 		= null;
			params      = null;
			paramTypes  = null;
		}

		return daemonResult;
	}
	
	public ArrayList<String> addDocumentAPI(ArrayList<String> docDetails)
	{
		// execution from here
		String groupId="KCB";
		String formattedSOAPResponse = "";
		String requestXML = "";
		String documentType=(String)docDetails.get(0);
		String fileName=(String)docDetails.get(1);
		String gmtPassword=(String)docDetails.get(2);
		String comments=(String)docDetails.get(3);
		String encodeString=(String)docDetails.get(4);
		ArrayList<String> reqResp=new ArrayList<String>();
		
		APIHandler api = new APIHandler(groupId, "GMT_ADD_DOCUMENT");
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
				propMap = intgCntrl.getApiPropDetails(groupId,"GMT_ADD_DOCUMENT");
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in GMTAddDocument   ", "GMTAddDocument.java","GMTAddDocument", t, Logger.CRITICAL, groupId);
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
				Logger.log(" Api  properties not found  GMTAddDocument : " , "GMTAddDocument.java", "GMTAddDocument", null, Logger.INFO,groupId);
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
					reqValueList.add(comments); //comments 3
					reqValueList.add(documentType); //documentType 4
					reqValueList.add(encodeString); //encodeString 5
					reqValueList.add(fileName); //fileName 6
					reqValueList.add(gmtPassword); //gmtPassword 7
					api.setReqValueList(reqValueList);	
										
					String res = "";

					api.setRequestBodyData();
					
					requestXML=api.getRequestBody();
					
					
					if("N".equals(api.getStopFlag()))
					{
						api.setReqValueList(reqValueList);
						
						res = api.executeApi();
						
						Logger.log("res : " + res , "GMTAddDocument.java", "GMTAddDocument", null, Logger.INFO,groupId);
						
						
						formattedSOAPResponse = res;
						Logger.log("Output String :"+formattedSOAPResponse, "GMTAddDocument.java", "GMTAddDocument", null, Logger.INFO,groupId);
						
					}
					else
					{
						Logger.log("Daemon is stopped : " + api.toString() , "GMTAddDocument.java", "GMTAddDocument", null, Logger.INFO,groupId);	
					}
			
		}
		else
		{
			Logger.log("Integartion is stopped due to issues " + api.toString() , "GMTAddDocument.java", "GMTAddDocument", null, Logger.INFO,groupId);
		}
		
		
		reqResp.add(requestXML);
		reqResp.add(formattedSOAPResponse);
		return reqResp;
	}
	
	private HashMap<String, String> addDocumentResponse(String xmlString)
	{
		HashMap<String, String> values = new HashMap<String, String>();
		Document xml = parseXmlFile(xmlString);
	    NodeList childs = xml.getElementsByTagName("AddDocumentResult");
	    NodeList childList;
		    for (int i = 0; i < childs.getLength(); i++) 
		    {
		        childList = (NodeList)childs.item(i);
		        Node child;
		        for (int j = 0; j < childList.getLength(); j++) 
				{
		            child = childList.item(j);
		            values.put(child.getNodeName(), child.getTextContent());
		        }
		    }
		return values;
	}
	
	public void processAddDocumentDaemon()
	{
		String groupId="KCB";
		ArrayList daemonResult = new ArrayList();
		String daemonStatus = "0", daemonIsActive = "N";
		try
		{
			daemonResult = checkDaemonStatus(groupId, "GMT_ADD_DOCUMENT_DAEMON");
		}
		catch(Exception e)
		{
			Logger.log("executePostIftForNeftDaemon() >> Exception in checking Daemon Status groupId : "+groupId, "GMTAddDocument.java", "GMTAddDocument", e, Logger.CRITICAL, groupId);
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
		
		Logger.log("GMT_ADD_DOCUMENT_DAEMON Daemon() >> Status " + daemonStatus + " GMT_ADD_DOCUMENT_DAEMON Daemon Active " + daemonIsActive, "GMTAddDocument.java", "GMTAddDocument", null, Logger.INFO, groupId);
		
		if(daemonStatus.equals("1") && daemonIsActive.equals("Y"))
		{
				Logger.log("Add Document Deamon Started", "GMTAddDocument.java", "GMTAddDocument", null, Logger.INFO, groupId);
				ArrayList<Object[]> docDetails=getTransactionDetails("KCB");	
				Logger.log("docDetails :"+docDetails, "GMTAddDocument.java", "GMTAddDocument", null, Logger.INFO, groupId);
				if(docDetails!=null && docDetails.size()>0)
				{
					for(int x = 0; x < docDetails.size(); x++)
					{
						Object [] temp = (Object [])docDetails.get(x);
						
						String rgtn=temp[0] == null ? "" : (String)temp[0];
						String documentType=temp[2] == null ? "" : (String)temp[2];
						String fileName=temp[3] == null ? "" : (String)temp[3];
						String gmtPassword=temp[4] == null ? "" : (String)temp[4];
						String comments=temp[5] == null ? "" : (String)temp[5];
						//String fileString=temp[6] == null ? "" : temp[6];
						//byte[] fileData = fileString.getBytes();
						byte[] byteStr = org.apache.commons.codec.binary.Base64.encodeBase64((byte[]) (temp[6]));
						String imageStr = new String(byteStr);
						ArrayList<String> addDocData=new ArrayList<String>();
						addDocData.add(documentType);
						addDocData.add(fileName);
						addDocData.add(gmtPassword);
						addDocData.add(comments);
						addDocData.add(imageStr);
						
						
						
						ArrayList<String> addDocumentResult=addDocumentAPI(addDocData);
						
						Map<String, String> getValues = addDocumentResponse((String)addDocumentResult.get(1));
						Logger.log("getValues :"+getValues, "GMTAddDocument.java", "GMTAddDocument", null, Logger.INFO, groupId);
						ArrayList<String> gmtStatus=new ArrayList<String>();
						gmtStatus.add("KCB");
						gmtStatus.add("SYSTEM");
						gmtStatus.add(addDocumentResult.get(0));    
						gmtStatus.add(addDocumentResult.get(1));
						gmtStatus.add(rgtn);
						gmtStatus.add(getValues.get("a:SenderID"));
						gmtStatus.add(getValues.get("a:ReceiverID"));
						gmtStatus.add(getValues.get("a:Error"));
						gmtStatus.add(getValues.get("a:Status"));
						gmtStatus.add(getValues.get("a:Password"));
						gmtStatus.add(getValues.get("a:Receipt"));
						gmtStatus.add(getValues.get("a:Message"));
						gmtStatus.add(getValues.get("a:Valid"));
						int resultGmt=-1;
						String insertResult="";
						try
						{
							resultGmt = addDocumentStatus(gmtStatus);
							if(resultGmt!=-1)
								insertResult="Success";
							else
								insertResult="Fail";
							Logger.log("insertResult : "+insertResult, "GMTAddDocument.java", "GMTAddDocument", null, Logger.INFO, groupId);
						}
						catch (Exception e) {
							Logger.log("Error"+e, "GMTAddDocument.java", "GMTAddDocument", null, Logger.CRITICAL, groupId);
						}
						
					}
				}
				Logger.log("Add Document Deamon End", "GMTAddDocument.java", "GMTAddDocument", null, Logger.INFO, groupId);
		}
	}


}
