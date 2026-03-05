package com.api.remitGuru.component.util;

import java.io.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import org.xml.sax.*;

import com.api.remitGuru.web.controller.IntegrationsController;

import org.w3c.dom.*;
import javax.xml.parsers.*;

public class GMTInsertTransaction {
	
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
	
	private HashMap<String, String> insertResponse(String xmlString)
	{
		HashMap<String, String> values = new HashMap<String, String>();
		Document xml = parseXmlFile(xmlString);
	    NodeList childs = xml.getElementsByTagName("InsertTransactionResult");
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
	
	
	com.api.remitGuru.web.controller.SQLRepositoryController repository = new com.api.remitGuru.web.controller.SQLRepositoryController();
	public ArrayList<String[]> getTransactionDetails(String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList<String[]> result		= new ArrayList<String[]>();
		try
		{
			selectQry.append("       select distinct													");
			selectQry.append("       a.recvAmount,														"); //0
			selectQry.append("       a.recvBankName,													"); //1
			selectQry.append("       a.recvAccNumber,													"); //2
			selectQry.append("       a.recvCurrencyCode,												"); //3
			selectQry.append("       a.conversionRate,													"); //4
			selectQry.append("       a.groupTxnFee,														"); //5
			selectQry.append("       a.sendAmount,														"); //6
			selectQry.append("       a.sendCurrencyCode,												"); //7
			selectQry.append("       a.sendModeCode,													"); //8
			selectQry.append("		 case when a.recvAccType='S' then 'SV' else 'CHK' end recvAccType,	"); //9
			selectQry.append("       a.recvAddress,														"); //10
			selectQry.append("       a.recvCity,														"); //11
			selectQry.append("       a.recvCountry,														"); //12
			selectQry.append("       a.recvFirstName,													"); //13
			selectQry.append("       a.recvLastName,													"); //14
			selectQry.append("       a.recvMobileNo,													"); //15
			selectQry.append("       a.recvState,														"); //16 
			selectQry.append("       a.recvPinCode,														"); //17
			selectQry.append("       b.accountNo,														"); //18
			selectQry.append("       b.routingNumber,													"); //19
			selectQry.append("       case when b.accountType='C' then 'CHK' else 'SV' end accountType ,	"); //20
			selectQry.append("       c.address1,														"); //21
			selectQry.append("       d.dob,																"); //22
			selectQry.append("       c.city,															"); //23
			selectQry.append("       c.countryCode,														"); //24
			selectQry.append("       a.sendCurrencyCode,												"); //25
			selectQry.append("       d.emailId,															"); //26
			selectQry.append("       d.ipAddress,														"); //27
			selectQry.append("       d.firstName,														"); //28
			selectQry.append("       d.lastName,														"); //29
			selectQry.append("       d.mobile,															"); //30
			selectQry.append("       a.txnRefNo,														"); //31
			selectQry.append("       c.zip,																"); //32
			selectQry.append("       c.state,															"); //33
			selectQry.append("       a.rgtn	,															"); //34
			selectQry.append("       c.ssn,																"); //35
			selectQry.append("       c.address2,														"); //36
			selectQry.append("       c.uniqueIdentifierType,											"); //37
			selectQry.append("       c.uniqueIdentifierValue,											"); //38
			selectQry.append("       c.additionalInfo2 							exiredate,				"); //39
			selectQry.append("       c.additionalInfo1,													"); //40
			selectQry.append("       a.receiveModeCode,													"); //41
			
			selectQry.append("       b.bankname,														"); //42
			selectQry.append("       i.relationship,													"); //43
			selectQry.append("       c.companyName,														"); //44
			selectQry.append("       c.additionalInfo3,													"); //45 companyAddress
			selectQry.append("       j.occupationname,													"); //46
			selectQry.append("       a.purposedesc														"); //47 

			selectQry.append("       from Transactions a left join TxnAchDtls b on a.rgtn=b.rgtn		");
			selectQry.append("       left join kcbgmtInsertStatus e on a.rgtn=e.rgtn,					");
			selectQry.append("       Sender c,															");
			selectQry.append("       UserMaster d, 														");
			selectQry.append("       transactionstatusdetails f, 										");
			selectQry.append("       GMTComplianceCheck g, 											    ");
			selectQry.append("       SenderRiskDocUploadDetails h, Receiver i, Occupation j			    ");
			selectQry.append("       where a.sendUserId=c.userId										");
			selectQry.append("       and a.sendGroupId='KCB'											");
			selectQry.append("       and e.rgtn is null													");
			selectQry.append("       and a.rgtn=f.rgtn													");
			selectQry.append("       and a.rgtn=g.rgtn													");
			selectQry.append("       and d.userid=h.userid												");
			selectQry.append("       and (f.statusCode='101' or f.statusCode='102')						");
			selectQry.append("       and g.gmtStatus='OK'												");
			selectQry.append("       and a.sendUserId=d.userId 											");
			selectQry.append("       and i.userId=d.userid and i.nickname=a.recvnickname 				");
			selectQry.append("       and j.occid=c.occupation 											");
			if(!"ORACLE".equals(repository.getDatabaseType(groupId))) {
				selectQry.append("       and a.bookingDate < dateadd(minute, -30, GetDate())				");
			}
			else {
				selectQry.append("       and a.bookingDate < (SYSTIMESTAMP - INTERVAL '30' MINUTE)			");
			}
			
			try
			{
				Logger.log(" selectQry : " + selectQry, "GMTInsertTransaction.java", "GMTInsertTransaction", null, Logger.INFO);
				result = repository.getRepositoryItems(selectQry, params, paramTypes, groupId);
				RGUtil.decryptRowData(result, 2,10,13,14,15,18,21,22,26,28,29,30,35,36);
				Logger.log(" getTransactionDetails result : " + result.size() + "\n params : " + params, "GMTInsertTransaction.java", "GMTInsertTransaction", null, Logger.INFO);
			}
			catch(Throwable t)
			{
				Logger.log("Error in getTransactionDetails inner", "GMTInsertTransaction.java", "GMTInsertTransaction", t, Logger.CRITICAL);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionDetails ", "GMTInsertTransaction.java", "GMTInsertTransaction", t, Logger.CRITICAL);
		}
		finally
		{
			params		= null;
			paramTypes	= null;
			selectQry	= null;
		}
		return result;
	}
	
	public int addGmtStatus(ArrayList<String> insData)
	{
		ArrayList<Object> params			= new ArrayList<Object>();
		ArrayList<Integer> paramTypes		= new ArrayList<Integer>();
		StringBuffer insQry		        	= new StringBuffer();
		int insertResult		            = -1;
		
		try
		{	
				insQry.append("	INSERT into 				");
				insQry.append("	KcbGMTInsertStatus("		 );
				insQry.append("		groupId,				");//0
				insQry.append("		rgtn,					");//1
				insQry.append("		gmtSenderId,			");//2
				insQry.append("		gmtReceiverId,			");//3
				insQry.append("		gmtErrorCode,			");//4
				insQry.append("		gmtStatus,				");//5
				insQry.append("		gmtPassword,			");//6
				insQry.append("		gmtReceipt,				");//7
				insQry.append("		gmtMessage,				");//8
				insQry.append("		gmtValid,				");//9
				insQry.append("		request,				");//10
				insQry.append("		response,				");//11
				insQry.append("		createdDate				");
				insQry.append(" )VALUES (					");
				insQry.append("		? , 					");//0	groupId
				insQry.append("		? , 					");//1	rgtn
				insQry.append("		? , 					");//2	gmtSenderId
				insQry.append("		? , 					");//3	gmtReceiverId
				insQry.append("		? , 					");//4	gmtErrorCode
				insQry.append("		? , 					");//5	gmtStatus
				insQry.append("		? , 					");//6	gmtPassword
				insQry.append("		? , 					");//7	gmtReceipt
				insQry.append("		? , 					");//8	gmtMessage
				insQry.append("		? , 					");//9	gmtValid
				insQry.append("		? , 					");//10	request
				insQry.append("		? , 					");//11	respnonse
				insQry.append("		GETDATE()) 				");
				
				params.add((String)insData.get(0));//groupId
				paramTypes.add(0);
				params.add((String)insData.get(1));//rgtn
				paramTypes.add(0);
				params.add((String)insData.get(2));//gmtSenderId
				paramTypes.add(0);
				params.add((String)insData.get(3));//gmtReceiverId
				paramTypes.add(0);
				params.add((String)insData.get(4));//gmtErrorCode
				paramTypes.add(0);
				params.add((String)insData.get(5));//gmtStatus
				paramTypes.add(0);
				params.add((String)insData.get(6));//gmtPassword
				paramTypes.add(0);
				params.add((String)insData.get(7));//gmtReceipt
				paramTypes.add(0);
				params.add((String)insData.get(8));//gmtMessage
				paramTypes.add(0);
				params.add((String)insData.get(9));//gmtValid
				paramTypes.add(0);
				params.add((String)insData.get(10));//request
				paramTypes.add(0);
				params.add((String)insData.get(11));//response
				paramTypes.add(0);
			
				try
				{
					insertResult = repository.executeQuery(insQry, params, paramTypes, (String)insData.get(0));
					
					Logger.log(" add KcbGMTInsertStatus insertResult : " + insertResult , "GMTInsertTransaction.java", "GMTInsertTransaction",null,  Logger.INFO);
				}
				catch (Throwable t) 
				{
					Logger.log("Error in KcbGMTInsertStatus", "GMTInsertTransaction.java", "GMTInsertTransaction", t, Logger.CRITICAL);
					insertResult = -1;
				}
					
		}
		catch(Throwable t)
		{
			Logger.log("Error in KcbGMTInsertStatus", "GMTInsertTransaction.java", "GMTInsertTransaction", t, Logger.CRITICAL);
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
			if(!"ORACLE".equals(repository.getDatabaseType(groupid)))
				updQry.append("		updatedDate=GETDATE(),			");	//1
			else
				updQry.append("		updatedDate=SYSDATE,			");	//1
			updQry.append("		updatedBy='-7'				");	//2
			updQry.append("		where rgtn=?					");	//3
			

			params.add(statusCode);
			paramTypes.add(0);
			params.add(rgtn);
			paramTypes.add(0);
			
			try
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes, groupid);

				Logger.log(" updQry : " + updQry + " \n params : " + params + "\n updateResult : " + updateResult, "GMTInsertTransaction.jsp", "GMTInsertTransaction", null, Logger.INFO);
			}
			catch (Throwable t)
			{
				Logger.log("Error in KcbFundTransferInfo Inner : ", "GMTInsertTransaction.jsp", "GMTInsertTransaction", t, Logger.CRITICAL);
				updateResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in KcbFundTransferInfo : ", "GMTInsertTransaction.jsp", "GMTInsertTransaction", t, Logger.CRITICAL);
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
			Logger.log("Error in checkDaemonStatus", "GMTInsertTransaction.java", "GMTInsertTransaction", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query 		= null;
			params      = null;
			paramTypes  = null;
		}

		return daemonResult;
	}

	
	// execution from here
	public String postInsertTransaction(ArrayList<String[]> txnDetails)
	{
		String groupId="KCB";
		String formattedSOAPResponse="";
		String requestXML = "";
		String insertResult="";
		String returnMsg="";
		APIHandler api = new APIHandler(groupId, "GMT_INSERT_TRANSACTION");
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
				propMap = intgCntrl.getApiPropDetails(groupId,"GMT_INSERT_TRANSACTION");
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in GMTInsertTransaction   ", "GMTInsertTransaction.java","GMTInsertTransaction", t, Logger.CRITICAL, groupId);
			}
			
			String alias ="",user ="",pass ="",SOAPAction="",readTimeOut="",connectionTimeOut="",correspondentCode="",receiverActive="",mTSID="",officeCode="",SenderIdType2="";
			if(null != propMap && propMap.size() > 0)
			{
				alias = propMap.get("alias") == null ? "" : propMap.get("alias");
				user = propMap.get("user") == null ? "" :  propMap.get("user");
				pass = propMap.get("pass") == null ? "" : propMap.get("pass");
				SOAPAction = propMap.get("SOAPAction") == null ? "" : propMap.get("SOAPAction");
				correspondentCode = propMap.get("correspondentCode") == null ? "" : propMap.get("correspondentCode");
				receiverActive = propMap.get("receiverActive") == null ? "" : propMap.get("receiverActive");
				mTSID = propMap.get("mTSID") == null ? "" : propMap.get("mTSID");
				officeCode = propMap.get("officeCode") == null ? "" : propMap.get("officeCode");
				SenderIdType2 = propMap.get("SenderIdType2") == null ? "" : propMap.get("SenderIdType2");
				readTimeOut = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log(" Api  properties not found  GMTInsertTransaction : " , "GMTInsertTransaction.java", "GMTInsertTransaction", null, Logger.INFO,groupId);
			}
			
			
			reqPropertyMap.put("Content-Type", "text/xml; charset=utf-8");
			reqPropertyMap.put("SOAPAction", SOAPAction);
			api.setReqPropertyMap(reqPropertyMap);
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			if(txnDetails != null && txnDetails.size() > 0)
			{		
				for(int x = 0; x < txnDetails.size(); x++)
				{
					
					String [] temp = (String [])txnDetails.get(x);
					
					String senderAchAccount = temp[18] == null ? "" : temp[18];
					String senderAchRouting = temp[19] == null ? "" : temp[19];
					String senderAchType = temp[20] == null ? "" : temp[20];
					String senderAddress = temp[21] == null ? "" : temp[21];
					String senderBirthDate = temp[22] == null ? "" : temp[22];
					senderBirthDate=senderBirthDate+""+"T23:59:59.00";
					String senderCity = temp[23] == null ? "" : temp[23];
					String senderCountryCode = temp[24] == null ? "" : temp[24];
					String senderCurrencyCode = temp[25] == null ? "" : temp[25];
					String senderEmail = temp[26] == null ? "" : temp[26];
					String senderIP = temp[27] == null ? "" : temp[27];
					String senderLastName = temp[29] == null ? "" : temp[29];
					String senderName = temp[28] == null ? "" : temp[28];
					String senderPhone = temp[30] == null ? "" : temp[30];
					String senderResidenceCity = temp[23] == null ? "" : temp[23];
					String senderResidenceCountryCode = temp[24] == null ? "" : temp[24];
					String senderResidenceState = temp[33] == null ? "" : temp[33];
					String senderState = temp[33] == null ? "" : temp[33];
					String senderTrackingNumber = temp[31] == null ? "" : temp[31];
					String senderZip = temp[32] == null ? "" : temp[32];
					
					String receiverAddress = temp[10] == null ? "" : temp[10];
					String receiverCity = temp[11] == null ? "" : temp[11];
					String receiverCountry = temp[12] == null ? "" : temp[12];
					String receiverLastName = temp[14] == null ? "" : temp[14];
					String receiverName = temp[13] == null ? "" : temp[13];
					String receiverPhone = temp[15] == null ? "" : temp[15];
					String receiverState = temp[16] == null ? "" : temp[16];
					String receiverZip = temp[17] == null ? "" : temp[17];
					
					String amountToReceive = temp[0] == null ? "" : temp[0];
					String bancosNombre = temp[1] == null ? "" : temp[1];
					
					
					String bankAccount = temp[2] == null ? "" : temp[2];
					String destinationCurrency = temp[3] == null ? "" : temp[3];
					String exchangeRate = temp[4] == null ? "" : temp[4];
					String fee = temp[5] == null ? "" : temp[5];
					String netAmount = temp[6] == null ? "" : temp[6];
					String originalCurrency = temp[7] == null ? "" : temp[7];
					String originalPaymentMethod = temp[8] == null ? "" : temp[8];
					
					String thirdPartyReceipt = temp[34] == null ? "" : temp[34];
					String tipoCuentaCodigo = temp[9] == null ? "" : temp[9];
					String rgtn = temp[34] == null ? "" : temp[34];
					String ssn = temp[35] == null ? "" : temp[35];
					String address2 = temp[36] == null ? "" : temp[36];
					String uniqueIdentifierType = temp[37] == null ? "" : temp[37];
					String uniqueIdentifierValue = temp[38] == null ? "" : temp[38];
					String passportExpiryDt = temp[39] == null ? "" : temp[39];
					String idissuer = temp[40] == null ? "" : temp[40];
					String recvModeCode = temp[41] == null ? "" : temp[41];
					String servicioCodigo = "";
					
					String bankCode="";
					String bankName=temp[42] == null ? "" : temp[42];
					String relation=temp[43] == null ? "" : temp[43];
					String sendingReason=temp[47] == null ? "" : temp[47];
					String fundSource="";
					String senderCompany=temp[44] == null ? "" : temp[44];
					String senderCompanyAddress=temp[45] == null ? "" : temp[45];
					String senderOccupation=temp[46] == null ? "" : temp[46];
					
					SimpleDateFormat dateFormat=new SimpleDateFormat("YYYY-MM-dd");
					String formatedExpDate="";
					Logger.log("Unformated date : "+passportExpiryDt , "GMTInsertTransaction.java", "GMTInsertTransaction", null, Logger.INFO,groupId);
				
					try {
						Date inputDate=new SimpleDateFormat("MM/dd/yyyy").parse(passportExpiryDt);
						formatedExpDate=dateFormat.format(inputDate);
						Logger.log("formated date : "+formatedExpDate , "GMTInsertTransaction.java", "GMTInsertTransaction", null, Logger.INFO,groupId);
						
					} catch (ParseException e) {
						Logger.log("passportExpiryDt parsing error : "+e.getMessage() , "GMTInsertTransaction.java", "GMTInsertTransaction", e, Logger.ERROR,groupId);
						
						formatedExpDate=passportExpiryDt;
					}

					if(recvModeCode!=null && "VOOMA".equals(recvModeCode))
					{
						servicioCodigo="MW";
						receiverPhone=bankAccount;
					}
					else
					{
						servicioCodigo="BD";
					}
					
					Logger.log(" ssn : " + ssn , "GMTInsertTransaction.java", "GMTInsertTransaction",null,  Logger.INFO,groupId);
					ArrayList<String> reqValueList = new ArrayList<String>();	
					
					reqValueList.add(alias); // alias 0
					reqValueList.add(user); //user  1
					reqValueList.add(pass); //pass 2
					reqValueList.add(senderAchAccount); //SenderAchAccount 3
					reqValueList.add(senderAchRouting); //SenderAchRouting 4
					reqValueList.add(senderAchType); //senderAchType 5
					reqValueList.add(senderAddress+" "+address2); //SenderAddress 6
					reqValueList.add(senderBirthDate); //SenderBirthDate 7
					reqValueList.add(senderCity); //SenderCity 8
					

					reqValueList.add(senderCompany); //senderCompany 9
					reqValueList.add(senderCompanyAddress); //senderCompanyAddress 10
					
					reqValueList.add(senderCountryCode); //SenderCountryCode 11
					reqValueList.add(senderCurrencyCode); //SenderCurrencyCode 12

					reqValueList.add(formatedExpDate); //senderDocExpiry 13

					reqValueList.add(senderEmail); //SenderEmail 14
					reqValueList.add(senderIP); //SenderIP 15
					reqValueList.add(idissuer); //idissuer 16
					reqValueList.add(uniqueIdentifierValue); //a:SenderIdNumber 17
					reqValueList.add(ssn); //a:SenderIdNumber2 18
					reqValueList.add(uniqueIdentifierType); //a:SenderIdType 19
					reqValueList.add(SenderIdType2); //SenderIdType2 20
					reqValueList.add(senderLastName); //senderLastName 21
					reqValueList.add(senderName); //senderName 22
					reqValueList.add(senderOccupation); //senderOccupation 23
					reqValueList.add(senderPhone); //senderPhone 24
					reqValueList.add(senderResidenceCity); //senderResidenceCity 25
					reqValueList.add(senderResidenceCountryCode); //senderResidenceCountryCode 26
					reqValueList.add(senderResidenceState); //senderResidenceState 27
					reqValueList.add(senderState); //senderState 28
					reqValueList.add(senderTrackingNumber); //senderTrackingNumber 29
					reqValueList.add(senderZip); //senderZip 30
					
					reqValueList.add(receiverActive); //receiverActive 31
					reqValueList.add(receiverAddress); //receiverAddress 32
					reqValueList.add(receiverCity); //receiverCity 33
					reqValueList.add(receiverCountry); //receiverCountry 34
					reqValueList.add(receiverLastName); //receiverLastName 35
					reqValueList.add(receiverName); //receiverName 36
					reqValueList.add(receiverPhone); //receiverPhone 37
					reqValueList.add(receiverState); //receiverState 38
					reqValueList.add(receiverZip); //receiverZip 39
					
					reqValueList.add(amountToReceive); //amountToReceive 40
					reqValueList.add(bancosNombre); //bancosNombre 41
					reqValueList.add(bankAccount); //bankAccount 42
					reqValueList.add(bankCode); //bankCode 43
					reqValueList.add(bankName); //ComplianceBanksName 44
					reqValueList.add(relation); //a:ComplianceRelationshipWithBeneficiary 45
					reqValueList.add(sendingReason); //a:ComplianceSendingReason 46
					reqValueList.add(fundSource); //a:ComplianceSourceOfFunds 47
					reqValueList.add(correspondentCode); //correspondentCode 48
					reqValueList.add(destinationCurrency); //destinationCurrency 49
					reqValueList.add(exchangeRate); //exchangeRate 50
					reqValueList.add(fee); //fee 51
					reqValueList.add(mTSID); //MTSID 52
					reqValueList.add(netAmount); //netAmount 53
					reqValueList.add(officeCode); //OfficeCode 54
					reqValueList.add(originalCurrency); //originalCurrency 55
					reqValueList.add(originalPaymentMethod); //originalPaymentMethod 56
					reqValueList.add(servicioCodigo); //servicioCodigo 57
					reqValueList.add(thirdPartyReceipt); //thirdPartyReceipt 58
					reqValueList.add(tipoCuentaCodigo); //tipoCuentaCodigo 59
					
					api.setReqValueList(reqValueList);	
					
					
					
					
					String res = "";

					api.setRequestBodyData();
					requestXML=api.getRequestBody();

					if("N".equals(api.getStopFlag()))
					{
						api.setReqValueList(reqValueList);
						
						res = api.executeApi();
						
						Logger.log("res : " + res , "GMTInsertTransaction.java", "GMTInsertTransaction", null, Logger.INFO,groupId);
						
						
						formattedSOAPResponse = res;
						
						Map<String, String> getValues = insertResponse(formattedSOAPResponse);
						ArrayList<String> gmtStatus=new ArrayList<String>();
						gmtStatus.add(groupId);
						gmtStatus.add(rgtn);
						gmtStatus.add(getValues.get("a:SenderID"));
						gmtStatus.add(getValues.get("a:ReceiverID"));
						gmtStatus.add(getValues.get("a:Error"));
						gmtStatus.add(getValues.get("a:Status"));
						gmtStatus.add(getValues.get("a:Password"));
						gmtStatus.add(getValues.get("a:Receipt"));
						gmtStatus.add(getValues.get("a:Message"));
						gmtStatus.add(getValues.get("a:Valid"));
						gmtStatus.add(requestXML);
						gmtStatus.add(formattedSOAPResponse);
						
						int resultGmt=-1;
						try
						{
							resultGmt = addGmtStatus(gmtStatus);
							if(resultGmt!=-1)
							{
								int updateResult=-1;
								String respStatus=(String)getValues.get("a:Status");
								if(respStatus!=null && "Created".equals(respStatus))
									updateResult=updateTransactionStatusDetails(rgtn,"KCB","102");
								if(respStatus!=null && "Hold".equals(respStatus))
									updateResult=updateTransactionStatusDetails(rgtn,"KCB","121");
								if(respStatus!=null && "Rejected".equals(respStatus))
									updateResult=updateTransactionStatusDetails(rgtn,"KCB","301");
								if(updateResult!=-1)
									Logger.log("Updated Success", "GMTInsertTransaction.java", "GMTInsertTransaction", null, Logger.INFO,groupId);
								else
									Logger.log("Updated Success fail", "GMTInsertTransaction.java", "GMTInsertTransaction", null, Logger.INFO,groupId);
								insertResult="Success";
							}else{
							insertResult="Fail";
							}
							Logger.log("insertResult : "+insertResult, "GMTInsertTransaction.java", "GMTInsertTransaction", null, Logger.INFO,groupId);
						}
						catch (Exception e) {
						Logger.log("Error"+e, "GMTInsertTransaction.java", "GMTInsertTransaction", null, Logger.CRITICAL,groupId);
						}
					}
					else
					{
						Logger.log("Daemon is stopped : " + api.toString() , "GMTInsertTransaction.java", "GMTInsertTransaction", null, Logger.INFO,groupId);	
					}
				}
			}
			returnMsg="Success";
		}
		else
		{
			returnMsg="Fail";
			Logger.log("Integartion is stopped due to issues " + api.toString() , "GMTInsertTransaction.java", "GMTInsertTransaction", null, Logger.INFO,groupId);
		}
		return returnMsg;
	}
	
	public void processInsertDaemon()
	{
		String groupId="KCB";
		ArrayList daemonResult = new ArrayList();
		String daemonStatus = "0", daemonIsActive = "N";
		try
		{
			daemonResult = checkDaemonStatus(groupId, "GMT_INSERT_TRANSACTION_DAEMON");
		}
		catch(Exception e)
		{
			Logger.log("executePostIftForNeftDaemon() >> Exception in checking Daemon Status groupId : "+groupId, "GMTInsertTransaction.java", "GMTInsertTransaction", e, Logger.CRITICAL, groupId);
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
		
		Logger.log("GMT_INSERT_TRANSACTION_DAEMON Daemon() >> Status " + daemonStatus + " GMT_INSERT_TRANSACTION_DAEMON Daemon Active " + daemonIsActive, "GMTInsertTransaction.java", "GMTInsertTransaction", null, Logger.INFO, groupId);
		
		if(daemonStatus.equals("1") && daemonIsActive.equals("Y"))
		{
				Logger.log(" ********** INSERT TRANSACTION DAEMON STARTS **********", "GMTInsertTransaction.java", "GMTInsertTransaction", null, Logger.INFO,groupId);
			
				ArrayList<String[]> txnDetails = new ArrayList<String[]>();
				try
				{
					txnDetails = getTransactionDetails(groupId);
				}
				catch(Throwable t)
				{
					Logger.log("Error in getDailyLeadsDetails calling ", "GMTInsertTransaction.java", "GMTInsertTransaction", t, Logger.CRITICAL,groupId);
				}
			
				if(txnDetails!=null && txnDetails.size() > 0)
				{
					try
					{
							String formattedSOAPResponse=postInsertTransaction(txnDetails);
							Logger.log("formattedSOAPResponse :"+formattedSOAPResponse, "GMTInsertTransaction.java", "GMTInsertTransaction", null, Logger.INFO,groupId);
					}
					catch(Throwable t)
					{
						Logger.log("Error in postInsertTransaction calling ", "GMTInsertTransaction.java","GMTInsertTransaction", t, Logger.CRITICAL,groupId);
					}
				}
			
				Logger.log(" ********** INSERT TRANSACTION DAEMON ENDS **********", "GMTInsertTransaction.java", "GMTInsertTransaction", null, Logger.INFO,groupId);
		}
	}


}
