package com.api.remitGuru.component.util;

import java.io.*;
import java.util.*;
import org.xml.sax.*;

import com.api.remitGuru.web.controller.IntegrationsController;

import org.w3c.dom.*;
import javax.xml.parsers.*;


public class GMTUpdateTransactionStatus {
	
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
				
				Logger.log(" getByteOfDoc : " + bytes , "addDocument.jsp", "GMTUpdateTransactionStatus", null, Logger.INFO);
			}
			catch(Throwable t)
			{			 
				Logger.log("Error in getByteOfDoc : ", "addDocument.jsp", "GMTUpdateTransactionStatus", t, Logger.CRITICAL);
			}

			return bytes;
		}*/
		
		com.api.remitGuru.web.controller.SQLRepositoryController repository = new com.api.remitGuru.web.controller.SQLRepositoryController();
		public ArrayList<String[]> getTransactionDetails(String groupId)
		{
			ArrayList<Object> params		= new ArrayList<Object>();
			ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
			StringBuffer selectQry			= new StringBuffer();
			ArrayList<String[]> result				= new ArrayList<String[]>();
			try
			{
				selectQry.append(" select ");
				selectQry.append(" a.rgtn, "); //0
				selectQry.append(" c.userId, "); //1
				selectQry.append(" a.gmtReceipt, "); //2
				if("ORACLE".equals(repository.getDatabaseType(groupId)))
					selectQry.append(" to_char(d.updateddate,'YYYY-MM-DD')||'T'||to_char(d.updateddate,'HH24:MM:SS'), "); //3
				else
					selectQry.append(" convert(varchar, d.updatedDate, 23)+'T'+convert(varchar,d.updatedDate, 8), "); //3
				selectQry.append(" case when d.statuscode='203' then '0' else '1' end "); //4
				selectQry.append(" from kcbgmtInsertStatus a left join KcbUpdateTransactionStatus e on a.rgtn=e.rgtn,");
				selectQry.append(" transactions b, ");
				selectQry.append(" UserMaster c, ");
				selectQry.append(" TransactionStatusDetails d ");
				selectQry.append(" where ");
				selectQry.append(" a.rgtn=b.rgtn ");
				selectQry.append(" and b.sendUserId=c.userId ");
				selectQry.append(" and b.rgtn=d.rgtn ");
				selectQry.append(" and e.rgtn is null ");
				if("ORACLE".equals(repository.getDatabaseType(groupId)))
					selectQry.append(" and a.gmtReceipt!=' ' ");
				else
					selectQry.append(" and a.gmtReceipt!='' ");
				selectQry.append(" and a.gmtReceipt is not null ");
				selectQry.append(" and (d.statuscode='203' or d.statuscode='204') ");
				selectQry.append(" and a.groupid=? "); 
				
				params.add(groupId);//groupId
				paramTypes.add(0);
				
				try
				{
					result = repository.getRepositoryItems(selectQry, params, paramTypes, groupId);
					Logger.log(" selectQry : " + selectQry + "\n params : " + params, "GMTUpdateTransactionStatus.java", "GMTUpdateTransactionStatus", null, Logger.INFO,groupId);
				}
				catch(Throwable t)
				{
					Logger.log("Error in getTransactionDetails inner", "GMTUpdateTransactionStatus.java", "GMTUpdateTransactionStatus", t, Logger.CRITICAL,groupId);
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error in getTransactionDetails ", "GMTUpdateTransactionStatus.java", "GMTUpdateTransactionStatus", t, Logger.CRITICAL,groupId);
			}
			finally
			{
				params		= null;
				paramTypes	= null;
				selectQry	= null;
			}
			return result;
		}
		
		public int updateTransactionStatus(ArrayList<String> insData)
		{
			ArrayList<Object> params			= new ArrayList<Object>();
			ArrayList<Integer> paramTypes		= new ArrayList<Integer>();
			StringBuffer insQry		        	= new StringBuffer();
			int insertResult		            = -1;
			
			try
			{	
					insQry.append("	INSERT into 				   ");
					insQry.append("	KcbUpdateTransactionStatus(		");
					insQry.append("		groupId,				");//0
					insQry.append("		loginid,				");//1
					insQry.append("		request,				");//2
					insQry.append("		response,				");//3
					insQry.append("		rgtn,					");//4
					insQry.append("		gmtError,				");//5
					insQry.append("		gmtMessage,				");//6
					insQry.append("		gmtValid,				");//7
					insQry.append("		createdDate				");
					insQry.append(" )VALUES (					");
					insQry.append("		? , 					");//0	groupId
					insQry.append("		? , 					");//1	loginId
					insQry.append("		? , 					");//2	request
					insQry.append("		? , 					");//3	response
					insQry.append("		? , 					");//4	rgtn
					insQry.append("		? , 					");//5	gmtError
					insQry.append("		? , 					");//6	gmtMessage
					insQry.append("		? , 					");//7	gmtValid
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
					params.add((String)insData.get(5));//gmtError
					paramTypes.add(0);
					params.add((String)insData.get(6));//gmtMessage
					paramTypes.add(0);
					params.add((String)insData.get(7));//gmtValid
					paramTypes.add(0);
					
					try
					{
						insertResult = repository.executeQuery(insQry, params, paramTypes, (String)insData.get(0));
						
						Logger.log(" add KcbGMTInsertStatus insertResult : " + insertResult , "GMTUpdateTransactionStatus.java", "GMTUpdateTransactionStatus",null,  Logger.INFO);
					}
					catch (Throwable t) 
					{
						Logger.log("Error in KcbGMTInsertStatus", "GMTUpdateTransactionStatus.java", "GMTUpdateTransactionStatus", t, Logger.CRITICAL);
						insertResult = -1;
					}
						
			}
			catch(Throwable t)
			{
				Logger.log("Error in KcbGMTInsertStatus", "GMTUpdateTransactionStatus.java", "GMTUpdateTransactionStatus", t, Logger.CRITICAL);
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
				Logger.log("Error in checkDaemonStatus", "GMTUpdateTransactionStatus.java", "GMTUpdateTransactionStatus", t, Logger.CRITICAL, groupId);
			}
			finally
			{
				query 		= null;
				params      = null;
				paramTypes  = null;
			}

			return daemonResult;
		}
		
		public ArrayList<String> updateTransactionAPI(ArrayList<String> docDetails)
		{
			// execution from here
					String groupId="KCB";
					String formattedSOAPResponse = "";
					String requestXML = "";
					String gmtReceipt=(String)docDetails.get(0);
					String txnDate=(String)docDetails.get(1);
					String status=(String)docDetails.get(2);
					String comments=(String)docDetails.get(3);
					ArrayList<String> reqResp=new ArrayList<String>();
					
					APIHandler api = new APIHandler(groupId, "GMT_UPDATE_TRANSACTION_STATUS");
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
							propMap = intgCntrl.getApiPropDetails(groupId,"GMT_UPDATE_TRANSACTION_STATUS");
						}
						catch(Throwable t)
						{	
							Logger.log( "4003 Error in GMTAddDocument   ", "GMTUpdateTransactionStatus.java","GMTUpdateTransactionStatus", t, Logger.CRITICAL, groupId);
						}
						
						String user ="",pass ="",SOAPAction="",readTimeOut="",connectionTimeOut="",partner="";
						if(null != propMap && propMap.size() > 0)
						{
							user = propMap.get("user") == null ? "" :  propMap.get("user");
							pass = propMap.get("pass") == null ? "" : propMap.get("pass");
							partner = propMap.get("partner") == null ? "" : propMap.get("partner");
							SOAPAction = propMap.get("SOAPAction") == null ? "" : propMap.get("SOAPAction"); 
							readTimeOut = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
							connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
						}
						else
						{
							Logger.log(" Api  properties not found  GMTAddDocument : " , "GMTUpdateTransactionStatus.java", "GMTUpdateTransactionStatus", null, Logger.INFO,groupId);
						}
						
						
						reqPropertyMap.put("Content-Type", "text/xml; charset=utf-8");
						reqPropertyMap.put("SOAPAction", SOAPAction);
						api.setReqPropertyMap(reqPropertyMap);
						
						api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
						api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
						
						
								ArrayList<String> reqValueList = new ArrayList<String>();	
								reqValueList.add(partner); // partner 0
								reqValueList.add(gmtReceipt); // reference 1
								reqValueList.add(txnDate); //date  2
								reqValueList.add(status); //status 3
								reqValueList.add(user); //user 4
								reqValueList.add(pass); //pass 5
								reqValueList.add(comments); //comments 6
								api.setReqValueList(reqValueList);	
																
								String res = "";

								api.setRequestBodyData();
								
								requestXML=api.getRequestBody();
								
								
								if("N".equals(api.getStopFlag()))
								{
									api.setReqValueList(reqValueList);
									
									res = api.executeApi();
									
									Logger.log("res : " + res , "GMTUpdateTransactionStatus.java", "GMTUpdateTransactionStatus", null, Logger.INFO,groupId);
									
									
									formattedSOAPResponse = res;
									Logger.log("Output String :"+formattedSOAPResponse, "GMTUpdateTransactionStatus.java", "GMTUpdateTransactionStatus", null, Logger.INFO,groupId);
									
								}
								else
								{
									Logger.log("Daemon is stopped : " + api.toString() , "GMTUpdateTransactionStatus.java", "GMTUpdateTransactionStatus", null, Logger.INFO,groupId);	
								}
						
					}
					else
					{
						Logger.log("Integartion is stopped due to issues " + api.toString() , "GMTUpdateTransactionStatus.java", "GMTUpdateTransactionStatus", null, Logger.INFO,groupId);
					}
					
					
					reqResp.add(requestXML);
					reqResp.add(formattedSOAPResponse);
					return reqResp;
		}
		
		private HashMap<String, String> updateTransactionStatusResponse(String xmlString)
		{
			HashMap<String, String> values = new HashMap<String, String>();
			Document xml = parseXmlFile(xmlString);
		    NodeList childs = xml.getElementsByTagName("UpdateTransactionStatusResult");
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
		
		public void processUpdateTransactionStatusDaemon()
		{
			String groupId="KCB";
			ArrayList daemonResult = new ArrayList();
			String daemonStatus = "0", daemonIsActive = "N";
			try
			{
				daemonResult = checkDaemonStatus(groupId, "GMT_UPDATE_TXN_STATUS_DAEMON");
			}
			catch(Exception e)
			{
				Logger.log("executePostIftForNeftDaemon() >> Exception in checking Daemon Status groupId : "+groupId, "GMTUpdateTransactionStatus.java", "GMTUpdateTransactionStatus", e, Logger.CRITICAL, groupId);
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
			
			Logger.log("GMT_UPDATE_TXN_STATUS_DAEMON Daemon() >> Status " + daemonStatus + " GMT_UPDATE_TXN_STATUS_DAEMON Daemon Active " + daemonIsActive, "GMTUpdateTransactionStatus.java", "GMTUpdateTransactionStatus", null, Logger.INFO, groupId);
			
			if(daemonStatus.equals("1") && daemonIsActive.equals("Y"))
			{
				Logger.log("Add Document Deamon Started", "GMTUpdateTransactionStatus.java", "GMTUpdateTransactionStatus", null, Logger.INFO, groupId);
				
				ArrayList<String[]> docDetails=getTransactionDetails(groupId);	
				Logger.log("docDetails :"+docDetails, "GMTUpdateTransactionStatus.java", "GMTUpdateTransactionStatus", null, Logger.INFO, groupId);
				
				
				if(docDetails!=null && docDetails.size()>0)
				{
					for(int x = 0; x < docDetails.size(); x++)
					{
						String [] temp = (String [])docDetails.get(x);
						
						String rgtn=temp[0] == null ? "" : temp[0];
						String gmtReceipt=temp[2] == null ? "" : temp[2];
						String updDate=temp[3] == null ? "" : temp[3];
						String txnStatus=temp[4] == null ? "" : temp[4];
						ArrayList<String> addTransData=new ArrayList<String>();
						addTransData.add(gmtReceipt);
						addTransData.add(updDate);
						addTransData.add("2");
						addTransData.add("Transaction Transmitted");
						
						ArrayList<String> updateTxnTransmittedStatus=updateTransactionAPI(addTransData);
						Map<String, String> getTrasnsmittedValues = updateTransactionStatusResponse((String)updateTxnTransmittedStatus.get(1));
						Logger.log("getTrasnsmittedValues :"+getTrasnsmittedValues, "GMTUpdateTransactionStatus.java", "GMTUpdateTransactionStatus", null, Logger.INFO, groupId);
						String transittedMsg=(String)getTrasnsmittedValues.get("a:Message");
						String transittedValid=(String)getTrasnsmittedValues.get("a:Valid");
						Logger.log("transittedMsg :"+transittedMsg+" transittedValid : "+transittedValid, "GMTUpdateTransactionStatus.java", "GMTUpdateTransactionStatus", null, Logger.INFO, groupId);
						
						if("Success".equals(transittedMsg) && "true".equals(transittedValid))
						{	
							ArrayList<String> addPaidCancelData=new ArrayList<String>();
							addPaidCancelData.add(gmtReceipt);
							addPaidCancelData.add(updDate);
							addPaidCancelData.add(txnStatus);
							if(txnStatus!=null && "0".equals(txnStatus))
								addPaidCancelData.add("Transaction Paid Successfully");
							else if(txnStatus!=null && "1".equals(txnStatus))
								addPaidCancelData.add("Transaction Not Paid");
							else
								addPaidCancelData.add("");
							
							ArrayList<String> updateTxnResult=updateTransactionAPI(addPaidCancelData);
							
							Map<String, String> getValues = updateTransactionStatusResponse((String)updateTxnResult.get(1));
							Logger.log("getValues :"+getValues, "GMTUpdateTransactionStatus", "GMTUpdateTransactionStatus", null, Logger.INFO, groupId);
							ArrayList<String> gmtStatus=new ArrayList<String>();
							gmtStatus.add("KCB");
							gmtStatus.add("SYSTEM");
							gmtStatus.add(updateTxnResult.get(0));    
							gmtStatus.add(updateTxnResult.get(1));
							gmtStatus.add(rgtn);
							gmtStatus.add(getValues.get("a:Error"));
							gmtStatus.add(getValues.get("a:Message"));
							gmtStatus.add(getValues.get("a:Valid"));
							int resultGmt=-1;
							String insertResult="";
							try
							{
								resultGmt = updateTransactionStatus(gmtStatus);
								if(resultGmt!=-1)
									insertResult="Success";
								else
									insertResult="Fail";
								Logger.log("insertResult : "+insertResult, "GMTUpdateTransactionStatus.java", "GMTUpdateTransactionStatus", null, Logger.INFO, groupId);
							}
							catch (Exception e) {
								Logger.log("Error"+e, "GMTUpdateTransactionStatus.java", "GMTUpdateTransactionStatus", null, Logger.CRITICAL);
							}
						}
						
					}
				}
				Logger.log("Add Document Deamon End", "GMTUpdateTransactionStatus.java", "GMTUpdateTransactionStatus", null, Logger.INFO, groupId);
			}
		}

}
