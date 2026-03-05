package com.api.remitGuru.component.util;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

import com.api.remitGuru.web.controller.TransactionQueriesController;
import com.sofort.lib.core.internal.net.ConnectionException;
import com.sofort.lib.core.internal.net.http.HttpAuthorizationException;
import com.sofort.lib.core.internal.net.http.HttpConnectionException;
import com.sofort.lib.core.internal.transformer.RawResponse;
import com.sofort.lib.core.internal.transformer.RawResponse.Status;
import com.sofort.lib.core.products.request.parts.Notification;
import com.sofort.lib.core.products.response.SofortTransactionStatusNotification;
import com.sofort.lib.core.products.response.parts.FailureMessage;
import com.sofort.lib.payment.DefaultSofortLibPayment;
import com.sofort.lib.payment.SofortLibPayment;
import com.sofort.lib.payment.products.request.PaymentRequest;
import com.sofort.lib.payment.products.request.PaymentTransactionDetailsRequest;
import com.sofort.lib.payment.products.request.SofortPayment;
import com.sofort.lib.payment.products.response.PaymentResponse;
import com.sofort.lib.payment.products.response.PaymentTransactionDetailsResponse;
import com.sofort.lib.payment.products.response.parts.PaymentTransactionDetails;


public class SofortIntegration {
	
	com.api.remitGuru.web.controller.SQLRepositoryController repository = new com.api.remitGuru.web.controller.SQLRepositoryController();

	HashMap responseData=new HashMap();
	
	public int checkSofortRequestExists(String rgtn,String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		int result 						= 1;

		StringBuffer selectRecordQry = new StringBuffer("SELECT rgtn FROM TxnSofortDtls WHERE rgtn =  ?");

		params.add(rgtn);
		paramTypes.add(0);

		try
		{
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes,groupId);		
			
			if(recordData != null && recordData.size() > 0)
			{	
				result = -9;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkSofortRequestExists", "SofortPaymentGatewayRequest.jsp", "checkSofortRequestExists", t, Logger.CRITICAL);
			recordData = null;
		}
		finally
		{
			params           = null;
			paramTypes       = null;
			recordData       = null;
			selectRecordQry  = null;
		}
		
		return result;
	}

	public int addSofortData(ArrayList sofortInfo)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		

		try
		{		
			int result = checkSofortRequestExists(((String)sofortInfo.get(0)),(String)sofortInfo.get(10));

			if (result != -9)
			{
				insQry.append(" INSERT INTO TxnSofortDtls(	");
				insQry.append("		rgtn,					");
				insQry.append("		transactionId,			");
				insQry.append("		paymentURL,				");
				insQry.append("		accountNo,				");
				insQry.append("		receiverName,			");
				insQry.append("		tranAmount,				");
				insQry.append("		tranCurrencyCode,		");
				insQry.append("		response,				");
				insQry.append("		tranStatus,				");
				insQry.append("		reason,					");
				insQry.append("		createdDate,			");
				insQry.append("		updatedDate		)		");			
				insQry.append("		VALUES (				");
				insQry.append("		?,?,?,?,?,?,?,?,?,?,GETDATE(),GETDATE())");

				params.add(((String)sofortInfo.get(0))); //rgtn
				paramTypes.add(0);
				params.add(((String)sofortInfo.get(1))); //transactionId
				paramTypes.add(0);
				params.add((String)sofortInfo.get(2)); //paymentURL
				paramTypes.add(0);
				
				String acchAccNo = (String)sofortInfo.get(3) != null ? ((String)sofortInfo.get(3)).trim():"";
				String encAcchAccNo = "";
				try
				{
					EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
					Logger.log("encrypting at page SofortPaymentGatewayRequest.jsp acchAccNo : "+acchAccNo, "SofortPaymentGatewayRequest.jsp", "encryptionCol", null, Logger.INFO);
					encAcchAccNo = encDec.encryptString(acchAccNo.trim());
					Logger.log("encrypting data : "+acchAccNo+" val : "+encAcchAccNo, "SofortPaymentGatewayRequest.jsp", "SofortPaymentGatewayRequest", null, Logger.INFO);
				}
				catch(Throwable t)
				{
					encAcchAccNo = acchAccNo;
					Logger.log("Error while encrypting data : "+acchAccNo, "SofortPaymentGatewayRequest.jsp", "SofortPaymentGatewayRequest", t, Logger.CRITICAL);
				}
				
				//params.add((String)sofortInfo.get(3)); //accountNo
				params.add(encAcchAccNo); //accountNo
				paramTypes.add(0);
				params.add((String)sofortInfo.get(4)); //receiverNickName
				paramTypes.add(0);
				params.add((String)sofortInfo.get(5)); //tranAmount
				paramTypes.add(0);
				params.add((String)sofortInfo.get(6)); //tranCurrencyCode
				paramTypes.add(0);
				params.add((String)sofortInfo.get(7)); //response
				paramTypes.add(0);
				params.add((String)sofortInfo.get(8)); //tranStatus
				paramTypes.add(0);
				params.add((String)sofortInfo.get(9)); //reason
				paramTypes.add(0);

				Logger.log("insQry: "+insQry +" params: "+params, "SofortPaymentGatewayRequest.jsp", "SofortPaymentGatewayRequest", null, Logger.INFO);
				
				try
				{
					insertResult = repository.executeQuery(insQry, params, paramTypes,(String)sofortInfo.get(10));
				}
				catch (Throwable t)
				{
					Logger.log("Error in addSofortData", "SofortPaymentGatewayRequest.jsp", "SofortPaymentGatewayRequest", t, Logger.CRITICAL);
					insertResult = -1;
				}		
			}
			else
			{
				updQry.append(" UPDATE	TxnSofortDtls  SET	");
				updQry.append("		transactionId = ?,		");
				updQry.append("		paymentURL	  = ?,		");
				updQry.append("		accountNo	  = ?,		");
				updQry.append("		receiverName  = ?,		");
				updQry.append("		tranAmount	  = ?,		");
				updQry.append("		tranCurrencyCode = ?,	");
				updQry.append("		createdDate		= GETDATE(),	");
				updQry.append("		updatedDate		= GETDATE()		");			
				updQry.append(" WHERE	rgtn		= ?     ");
				
				params.add(((String)sofortInfo.get(1))); //transactionId
				paramTypes.add(0);
				params.add((String)sofortInfo.get(2)); //paymentURL
				paramTypes.add(0);
				params.add((String)sofortInfo.get(3)); //accountNo
				paramTypes.add(0);
				params.add((String)sofortInfo.get(4)); //receiverNickName
				paramTypes.add(0);
				params.add((String)sofortInfo.get(5)); //tranAmount
				paramTypes.add(0);
				params.add((String)sofortInfo.get(6)); //tranCurrencyCode
				paramTypes.add(0);
				params.add(((String)sofortInfo.get(0))); //rgtn
				paramTypes.add(0);
				
				//Logger.log("modifyWorkset: "+updQry.toString(), "Workset.java", "Workset", null, Logger.INFO);
				insertResult = repository.executeQuery(updQry,params, paramTypes,(String)sofortInfo.get(10));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in addSofortData", "SofortPaymentGatewayRequest.jsp", "SofortPaymentGatewayRequest", t, Logger.CRITICAL);
			insertResult = -1;
		}
		finally
		{	
			insQry	   = null;
			params     = null;
			paramTypes = null;
		}
		return insertResult;
	}
	
	public int updateUserTransactionStatus(String rgtn, String groupId)
	{
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		             = null;
		ArrayList<Integer> paramTypes	             = null;
		StringBuffer updQry		                     = new StringBuffer();
		int insertResult		                     = -1;
		
		try
		{
			updQry.append(" UPDATE TransactionStatusDetails SET		");
			updQry.append("		statusCode				= '101'		");
			updQry.append("	WHERE 									");
			updQry.append("		rgtn			= ?					");
			updQry.append("	AND statusCode = '105'					");
			
			quries.add(updQry.toString());		
			
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			
			params.add(rgtn);
			paramTypes.add(0);
			
			paramsList.add(params);
			paramTypesList.add(paramTypes);

			updQry		= new StringBuffer();
			
			updQry.append(" UPDATE PromoBenefits SET isActive = 'Y', updatedBy='-7', updatedDate=GETDATE() WHERE rgtn = ?		");
			
			quries.add(updQry.toString());

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			
			params.add(rgtn);
			paramTypes.add(0);
			
			paramsList.add(params);
			paramTypesList.add(paramTypes);
			
			try 
			{
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList, groupId);
				
				Logger.log("Tag updateUserTransactionStatus quries : " + quries + "\n paramsList : " +  paramsList + "\n insertResult : " + insertResult, "paymentNotification.jsp", "paymentNotification", null, Logger.INFO);
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in updateUserTransactionStatus inner catch", "paymentNotification.jsp", "paymentNotification", t, Logger.CRITICAL);
			}
		}
		catch(Exception e)
		{
			Logger.log("Error in updateUserTransactionStatus outer catch", "paymentNotification.jsp", "paymentNotification",e, Logger.CRITICAL);
		}

		return insertResult;
	}

	public int updateSofortResponse(ArrayList sofortInfo)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		int updateResult				= -1;		

		try
		{		
			insQry.append(" UPDATE TXNSOFORTDTLS SET	");
			insQry.append("		tranStatus	= ?,		"); 
			insQry.append("		reason		= ?,		"); 
			insQry.append("		response	= ?,		"); 
			insQry.append("		updatedDate	= GETDATE()	");	
			insQry.append("	WHERE transactionId = ?		");	

			params.add(((String)sofortInfo.get(0)));
			paramTypes.add(0);
			params.add(((String)sofortInfo.get(1)));
			paramTypes.add(0);
			params.add((String)sofortInfo.get(2));
			paramTypes.add(0);
			params.add((String)sofortInfo.get(3));
			paramTypes.add(0);				

			Logger.log("insQry : "+ insQry +"\n params : "+ params, "paymentNotification.jsp", "paymentNotification", null, Logger.INFO);
			
			try
			{
				updateResult = repository.executeQuery(insQry, params, paramTypes,(String)sofortInfo.get(4));
			}
			catch (Throwable t)
			{
				Logger.log("Error in updateSofortResponse", "paymentNotification.jsp", "paymentNotification", t, Logger.CRITICAL);
				updateResult = -1;
			}		
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateSofortResponse", "paymentNotification.jsp", "paymentNotification", t, Logger.CRITICAL);
			updateResult = -1;
		}
		finally
		{	
			insQry	   = null;
			params     = null;
			paramTypes = null;
		}
		return updateResult;
	}

	public ArrayList getSofortRGTNDetails(String transactionId,String groupId)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	

		try
		{
			selectQry.append("  SELECT					"); 
			selectQry.append("		  b.sendloginid,	");// 0 
			selectQry.append("		  a.rgtn,			");// 1 
			selectQry.append("		  a.tranAmount,		");// 2		
			selectQry.append("		  a.tranCurrencyCode, ");// 3	
			selectQry.append("		  b.sendGroupId,	");// 4	
			selectQry.append("		  b.sendUserId,		");// 5	
			selectQry.append("		  b.sendLoginId,	 ");// 6	
			selectQry.append("		  b.sendCountryCode, ");// 7	
			selectQry.append("		  b.sendCurrencyCode, ");// 8	
			selectQry.append("		  b.sendModeCode,	");// 9	
			selectQry.append("		  b.sendAmount,		");// 10	
			selectQry.append("		  b.programCode		");// 11
			selectQry.append("  FROM					");
			selectQry.append("		  TxnSofortDtls a,	");
			selectQry.append("		  transactions b	");
			selectQry.append("  WHERE					");			
			selectQry.append("		  b.rgtn = a.rgtn  ");
			selectQry.append("	AND	  a.tranCurrencyCode = b.sendCurrencyCode ");
			selectQry.append("	AND	  a.tranCurrencyCode = b.sendCurrencyCode ");
			selectQry.append("	AND	 a.transactionId = ?		");
			selectQry.append("	AND  a.tranStatus <> ''   ");
			selectQry.append("	order by createdDate desc  ");
			
			params.add(transactionId); // 0 
			paramTypes.add(0);			
						
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getSofortRGTNDetails", "paymentNotification.jsp", "paymentNotification", t, Logger.CRITICAL);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getSofortRGTNDetails", "paymentNotification.jsp", "paymentNotification", t, Logger.CRITICAL);			
		}
		finally
		{
			params     = null;
			paramTypes = null;
			selectQry  = null;
		}		
		return result;
	}
	public String writeShellFile(String fileName, String content, String path)
	{
		String fullPath = path + "" + fileName;
		String msg = "";
		BufferedWriter bw = null;
		FileWriter fw = null;
		try 
		{
			fw = new FileWriter(fullPath);
			bw = new BufferedWriter(fw);
			bw.write(content);
			msg = "Done";
			//Logger.log("\n Shell File is created2 : "+msg, "paymentNotification.jsp", "paymentNotification", null, Logger.INFO);
		} 
		catch (IOException e)
		{
			Logger.log("writeShellFile failed : ","paymentNotification.jsp", "paymentNotification", e, Logger.CRITICAL);
		}
		finally 
		{
			try
			{
				if (bw != null)
					bw.close();
				if (fw != null)
					fw.close();
			} 
			catch (IOException ex)
			{
				Logger.log("close BufferedWriter FileWriter : ","paymentNotification.jsp", "paymentNotification", ex, Logger.CRITICAL);
			}
		}
		return msg;
	}
	public boolean isRxmTxnRefNoExits(ArrayList rxmTxmRefNoExitsList)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList 	 result             = new ArrayList();	
		boolean		 isRxmTxnRefNo 		= false;
		query.append(" SELECT 								");
		query.append("		a.rgtn 							");
		query.append("	FROM 								");
		query.append("		TxnRationalFxDtls a				");
		query.append("	WHERE 								");
		query.append("	    a.groupId 	  = ?				");
		query.append("	AND a.userId 	  = ?				");
		query.append("	AND a.loginId 	  = ?				");
		query.append("	AND a.rgtn		  = ?				");
		query.append("	AND a.success     = 'true'			");
		params.add((String)rxmTxmRefNoExitsList.get(0));										
		paramTypes.add(0);
		params.add((String)rxmTxmRefNoExitsList.get(1));										
		paramTypes.add(0);	
		params.add((String)rxmTxmRefNoExitsList.get(2));										
		paramTypes.add(0);	
		params.add((String)rxmTxmRefNoExitsList.get(3));										
		paramTypes.add(0);	
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)rxmTxmRefNoExitsList.get(0));
			Logger.log(" query : " + query + " \n params : " + params + " \n result : " + result.size() , "paymentNotification.jsp", "paymentNotification", null, Logger.INFO);
			if(result != null  && result.size() > 0 )
			{
				isRxmTxnRefNo = true;
			}
		}
		catch(Throwable t)
		{			 
			Logger.log("Error in isRxmTxnRefNoExits : ", "paymentNotification.jsp", "paymentNotification", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query 	   = null;
		}
		return isRxmTxnRefNo;
	}
	public int insertRationalFXData(ArrayList RFXList)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		        = -1;
		try
		{
			insQry.append(" INSERT INTO TxnRationalFxDtls( 	 	");
			insQry.append("		groupId,						");
			insQry.append("		userId,							");
			insQry.append("		loginId,						");
			insQry.append("		requestType,					");
			insQry.append("		request,						");
			insQry.append("		response,						");
			insQry.append("		success,						");
			insQry.append("		message,						");
			insQry.append("		responseID,						");
			insQry.append("		status,							");
			insQry.append("		errorCode,						");
			insQry.append("		error,							");
			insQry.append("		rgtn,							");
			insQry.append("		createdBy,						");
			insQry.append("		createdDate ) VALUES (			");
			insQry.append("		? , ? , ? , ? , ? ,				");
			insQry.append("		? , ? , ? , ? , ? , ? ,			");
			insQry.append("	    ? , ? , '-7', GETDATE())	");
			params.add((String)RFXList.get(0));
			paramTypes.add(0);
			params.add((String)RFXList.get(1));
			paramTypes.add(0);
			params.add((String)RFXList.get(2));
			paramTypes.add(0);
			params.add((String)RFXList.get(3));
			paramTypes.add(0);
			params.add((String)RFXList.get(4));
			paramTypes.add(0);
			params.add((String)RFXList.get(5));
			paramTypes.add(0);
			params.add((String)RFXList.get(6));
			paramTypes.add(0);
			params.add((String)RFXList.get(7));
			paramTypes.add(0);
			params.add((String)RFXList.get(8));
			paramTypes.add(0);
			params.add((String)RFXList.get(9));
			paramTypes.add(0);
			params.add((String)RFXList.get(10));
			paramTypes.add(0);
			params.add((String)RFXList.get(11));
			paramTypes.add(0);
			params.add((String)RFXList.get(12));
			paramTypes.add(0);
			try 
			{
				insertResult = repository.executeQuery(insQry, params, paramTypes, (String)RFXList.get(0));
				Logger.log(" Request Type : "+((String)RFXList.get(3))+"\n insQry : "+insQry + " \n params : " +params+ " \n insertResult : " +insertResult , "paymentNotification.jsp", "paymentNotification", null, Logger.INFO);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in insertRationalFXData", "paymentNotification.jsp", "paymentNotification", t, Logger.CRITICAL);
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertRationalFXData", "paymentNotification.jsp", "paymentNotification", t, Logger.CRITICAL);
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

	public String getRationalFXDetails(String rationalFXRequest, String url, String method, String api_key)
	{
		rationalFXRequest = rationalFXRequest.replaceAll("'", "\"");

		HttpURLConnection connection = null;
		BufferedReader in = null;
		OutputStreamWriter  out1 = null;
		String rationalFXResponse = "";

		
		try
		{
			URL obj = new URL(url);
			
			connection = (HttpURLConnection) obj.openConnection();
			
			connection.setRequestMethod(method);
			connection.setRequestProperty("Content-Type", "application/json");
			connection.setRequestProperty("api-key", api_key);
			//connection.setRequestProperty("test-auth", "true");
			connection.setConnectTimeout(50000);
			connection.setReadTimeout(50000);
			connection.setDoOutput(true);
			connection.setDoInput(true);
			connection.setUseCaches(false);

			if(method.equals("POST"))
			{
				out1 = new OutputStreamWriter(connection.getOutputStream());
				out1.write(rationalFXRequest);
				out1.flush();
			}
			
			if(method.equals("PUT"))
			{
				out1 = new OutputStreamWriter(connection.getOutputStream());
				out1.write(rationalFXRequest);
				out1.flush();
			}
			
			InputStream is = null;

			if(connection.getResponseCode() >= 400) 
			{
				is = connection.getErrorStream();
			}
			else 
			{
				is = connection.getInputStream();
			}

			in = new BufferedReader(new InputStreamReader(is));				

			String line = "";

			while((line = in.readLine()) != null)
			{
				rationalFXResponse = rationalFXResponse + line;
			}
		}
		catch (Exception e) 
		{
			Logger.log("Error:2002 while calling RationalFXResponse REST Service : \n"+e, "paymentNotification.jsp", "paymentNotification", e, Logger.CRITICAL);
			rationalFXResponse = "Error:2002 while calling RationalFXResponse REST Service : \n"+e;
		}
		finally
		{
			try
			{
				if(in != null)
				{
					in.close();
				}
				if(out1 != null)
				{
					out1.close();
				}
				if(connection != null)
				{
					connection.disconnect();
				}
			}	
			catch(IOException e)
			{
				Logger.log("Error in getRationalFXDetails finally -> catch", "paymentNotification.jsp", "paymentNotification", e, Logger.CRITICAL);
				rationalFXResponse = "Exception : "+e;
			}
		}
		return rationalFXResponse;
	}
	
	public HashMap sendPaymentSofort(ArrayList txnDetails)
	{
		TransactionQueriesController txnQuryCntrl=new TransactionQueriesController();
		
		String statusNotificationUrl ="";
		String successUrl ="";
		String timeoutUrl ="";
		String abortUrl ="";
		//if(user_info.getLoginId().equals("RG_CC1@TEST.COM") || user_info.isPaymentTxn() || !user_info.getGroupId().equals("RG"))
		String groupId=(String)txnDetails.get(0);
		String loginId=(String)txnDetails.get(1);
		String rgtn =(String)txnDetails.get(2);
		statusNotificationUrl = EnvProperties.getPropertyValue(groupId+"_SOFORT_STATUS_NOTIFICATION_URL") == null ? "" : EnvProperties.getPropertyValue(groupId+"_SOFORT_STATUS_NOTIFICATION_URL");
		successUrl = EnvProperties.getPropertyValue(groupId+"_SOFORT_SUCCESS_URL") == null ? "" : EnvProperties.getPropertyValue(groupId+"_SOFORT_SUCCESS_URL");
		timeoutUrl = EnvProperties.getPropertyValue(groupId+"_SOFORT_TIMEOUT_URL") == null ? "" : EnvProperties.getPropertyValue(groupId+"_SOFORT_TIMEOUT_URL");
		abortUrl = EnvProperties.getPropertyValue(groupId+"_SOFORT_ABORT_URL") == null ? "" : EnvProperties.getPropertyValue(groupId+"_SOFORT_ABORT_URL");
		
		
		Logger.log("In SofortPaymentGatewayRequest Page", "SofortPaymentGatewayRequest.jsp", "SofortPaymentGatewayRequest", null, Logger.INFO);

		String amount = "0", accountNo = "", receiverNickName = "", receiverName = "", sendMode = "", currencyCode = "", referenceNo = "", countryCode = "", bankName = "";

		

		Logger.log("In SofortPaymentGatewayRequest Page rgtn : " + rgtn, "SofortPaymentGatewayRequest.jsp", "SofortPaymentGatewayRequest", null, Logger.INFO);

		ArrayList txnDtlData = new ArrayList();
		ArrayList accountData = new ArrayList();

		try
		{
			txnDtlData  = txnQuryCntrl.getTransactionDtl(groupId, loginId, rgtn);
		}
		catch(Throwable t)
		{	
			Logger.log("ERROR: Could Not Get Records By getTransactionDtl() for rgtn : " + rgtn + " Login Id : " + loginId + " goup Id : " + groupId,  "SofortPaymentGatewayRequest.jsp", "SofortPaymentGatewayRequest", t, Logger.CRITICAL);
		}

		if(txnDtlData != null && txnDtlData.size() > 0)
		{
			String [] temp	= (String [])txnDtlData.get(0);
			sendMode = temp[8];
			amount = temp[7];
			receiverNickName = temp[10];
			countryCode = temp[5];
			currencyCode = temp[6];
			referenceNo = temp[35];	
			receiverName = temp[11] + " " + temp[13];

			if(sendMode.equals("IBTR"))
			{
				try
				{
					accountData = txnQuryCntrl.getTransactionIBTRDetails(rgtn, groupId);// txnQueryCntrl
				}
				catch (Throwable t) 
				{
					Logger.log("Error in getTransactionIBTRDetails for rgtn : " + rgtn, "SofortPaymentGatewayRequest.jsp", "SofortPaymentGatewayRequest", t, Logger.CRITICAL);
					accountData = null;
				}
			}
			else if(sendMode.equals("CIP"))
			{
				try
				{
					accountData = txnQuryCntrl.getTransactionCIPDetails(rgtn, groupId);// txnQueryCntrl
				}
				catch (Throwable t) 
				{
					Logger.log("Error in getTransactionCIPDetails for rgtn : " + rgtn, "SofortPaymentGatewayRequest.jsp", "SofortPaymentGatewayRequest", t, Logger.CRITICAL);
					accountData = null;
				}
			}

			if(accountData != null && accountData.size() > 0)
			{
				String encAccNo = (((String [])accountData.get(0))[3]) == null ? "" : (((String [])accountData.get(0))[3]);
				String decAccNo = "";
				try
				{
					EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
					decAccNo = encDec.decryptString(encAccNo.trim());
					Logger.log("Decrypting data : "+encAccNo+" after dec : "+decAccNo, "SofortPaymentGatewayRequest.jsp", "SofortPaymentGatewayRequest", null, Logger.INFO);
				}
				catch(Throwable t)
				{
					decAccNo = encAccNo;
					Logger.log("Error while decrypting data : "+encAccNo, "SofortPaymentGatewayRequest.jsp", "SofortPaymentGatewayRequest", t, Logger.CRITICAL);
				}
					accountNo = decAccNo;
					bankName = ((String [])accountData.get(0))[1];
			}	
		}
		else
		{
			Logger.log("Invalid RGTN rgtn : " + rgtn + " Login Id : " + loginId + " goup Id : " + groupId, "SofortPaymentGatewayRequest.jsp", "SofortPaymentGatewayRequest", null, Logger.INFO);
		}

		Logger.log("for countryCode : " +  countryCode  + "  currencyCode : " + currencyCode + " amount : " + amount + " rgtn : " + rgtn + " accountNo : " + accountNo + " receiverNickName : " + receiverNickName + "  receiverName : " + receiverName + " referenceNo : " + referenceNo + " bankName : " + bankName, "SofortPaymentGatewayRequest.jsp", "SofortPaymentGatewayRequest", null, Logger.INFO);

		if(!currencyCode.equals("") && !amount.equals("") && !rgtn.equals("") && !referenceNo.equals(""))
		{
			String custId = EnvProperties.getPropertyValue(groupId+"_SOFORT_CUSTOMER_ID") == null ? "0" : EnvProperties.getPropertyValue(groupId+"_SOFORT_CUSTOMER_ID");
			int customerId = Integer.parseInt(custId);	
			String sofortProjectId = EnvProperties.getPropertyValue(groupId+"_SOFORT_PROJECT_ID") == null ? "0" : EnvProperties.getPropertyValue(groupId+"_SOFORT_PROJECT_ID");
			int projectId = Integer.parseInt(sofortProjectId);

			/*if(currencyCode.equalsIgnoreCase("GBP") || currencyCode.equalsIgnoreCase("EUR"))
				projectId = 261266;

			if(groupId.equals("YR"))
				projectId = 281084;
			
			if(groupId.equals("DBR"))
				projectId = 317503;
			
			if(groupId.equals("SBM"))
				projectId = 353233; //452617;
			
			if(groupId.equals("NE"))
			{
				customerId = 116208;
				projectId = 492718;// 353233; //290477;
			}
			if(groupId.equals("RXM"))
				projectId = 290477;
			
			projectId = 290477;*/
			
			Logger.log(" Login Id : " + loginId + " goup Id : " + groupId, "SofortPaymentGatewayRequest.jsp", "SofortPaymentGatewayRequest", null, Logger.INFO);
			
			//if(loginId.equals("RG_CC1@TEST.COM") || user_info.isPaymentTxn())
			//	projectId = 353233; //261266; //239292;
				
			String apiKey = EnvProperties.getPropertyValue(groupId+"_SOFORT_API_KEY") == null ? "" : EnvProperties.getPropertyValue(groupId+"_SOFORT_API_KEY");
			String errMsg = "";		 

			com.sofort.lib.payment.SofortLibPayment sofortLibPayment = new DefaultSofortLibPayment(customerId, apiKey);	

			
			Logger.log("customerId : "+customerId +" projectId: "+projectId +"\n statusNotificationUrl: "+statusNotificationUrl+"\n successUrl: "+successUrl+"\n timeoutUrl: "+timeoutUrl+"\n abortUrl: "+abortUrl, "SofortPaymentGatewayRequest.jsp", "SofortPaymentGatewayRequest", null, Logger.INFO);

			List<String> lst = new ArrayList<String>();
			//lst.add("Customer 47110843");
			//lst.add("Bill 08154740");

			if(countryCode.equals("EU") || countryCode.equals("DE"))
			{
				if(receiverName.length() > 15)
					receiverName = receiverName.substring(0,15);

				lst.add(receiverName + " " + referenceNo);
			}
			else
				lst.add("" + referenceNo);

			lst.add("");
				
			com.sofort.lib.core.products.common.BankAccount sender = new com.sofort.lib.core.products.common.BankAccount();
			sender.setCountryCode(countryCode);
			sender.setBankName(bankName);
			sender.setAccountNumber(accountNo);


			Logger.log("Started Step 1 rgtn : " + rgtn, "SofortPaymentGatewayRequest.jsp", "SofortPaymentGatewayRequest", null, Logger.INFO);
			
			SofortPayment sofortPayment = new SofortPayment();
			sofortPayment.setConsumerProtection(false);

			double transactionAmount = Double.parseDouble(amount);
			Notification notification=new Notification(statusNotificationUrl);
			List<Notification> notificationUrls=new ArrayList<Notification>();
			notificationUrls.add(notification);
			
			PaymentRequest paymentRequest = new PaymentRequest(projectId, transactionAmount, currencyCode, lst, sofortPayment);
			paymentRequest.setLanguageCode("en");
			paymentRequest.setSuccessUrl(successUrl);
			paymentRequest.setAbortUrl(abortUrl);
			paymentRequest.setTimeoutUrl(timeoutUrl);
			paymentRequest.setNotificationUrls(notificationUrls);
			
			PaymentResponse paymentResponse;

			try 
			{
				paymentResponse = sofortLibPayment.sendPaymentRequest(paymentRequest);
			}
			catch (HttpAuthorizationException e) 
			{
				Logger.log("The authorization with the given apiKey has been failed. for rgtn : " + rgtn, "SofortPaymentGatewayRequest.jsp", "SofortPaymentGatewayRequest", e, Logger.CRITICAL);
				System.err.println("The authorization with the given apiKey has been failed.");
				throw e;
			} 
			catch (HttpConnectionException e) 
			{
				Logger.log("The HTTP communication has been failed. Response/status code: " + e.getResponseCode() + " for rgtn : " + rgtn, "SofortPaymentGatewayRequest.jsp", "SofortPaymentGatewayRequest", e, Logger.CRITICAL);
				System.err.println("The HTTP communication has been failed. Response/status code: " + e.getResponseCode());
				throw e;
			}
			catch (ConnectionException e) 
			{
				Logger.log("The communication has been failed. for rgtn : " + rgtn, "SofortPaymentGatewayRequest.jsp", "SofortPaymentGatewayRequest", e, Logger.CRITICAL);
				System.err.println("The communication has been failed.");
				throw e;
			}

			if(paymentResponse.hasResponseErrors() || paymentResponse.hasResponseWarnings() || paymentResponse.hasNewPaymentWarnings()) 
			{
				if(paymentResponse.hasResponseErrors() || paymentResponse.hasResponseWarnings()) 
				{
					Logger.log("paymentResponse.hasResponseErrors() +  paymentResponse.hasResponseWarnings() for rgtn : " + rgtn, "SofortPaymentGatewayRequest.jsp", "SofortPaymentGatewayRequest", null, Logger.ERROR);	

					List<FailureMessage> responseWarnings = null;	
					List<FailureMessage> responseErrors  = null;

					responseWarnings = (List<FailureMessage>)paymentResponse.getResponseWarnings();
					responseErrors = (List<FailureMessage>)paymentResponse.getResponseErrors();
					
					if(responseErrors != null && responseErrors.size() > 0)
					{
						for(int i=0; i < responseErrors.size();i++)
						{
							Logger.log("hasResponseErrors responseErrors:" + responseErrors.get(i).toString() + " for rgtn : " + rgtn, "SofortPaymentGatewayRequest.jsp", "SofortPaymentGatewayRequest", null, Logger.ERROR);

							FailureMessage fm = (FailureMessage) responseErrors.get(i);
							Logger.log("Transaction Failure Message : " + fm.getMessage() + " for rgtn : " + rgtn, "SofortPaymentGatewayRequest.jsp", "SofortPaymentGatewayRequest", null, Logger.ERROR);
							errMsg = errMsg + "<br>" + fm.getMessage();
							Logger.log("hasResponseErrors responseErrors Failure Message:" + fm.getMessage() + " for rgtn : " + rgtn, "SofortPaymentGatewayRequest.jsp", "SofortPaymentGatewayRequest", null, Logger.ERROR);

						}
					}
					
					if(responseWarnings != null && responseWarnings.size() > 0)
					{
						for(int i=0; i < responseWarnings.size();i++)
						{
							Logger.log("hasResponseWarnings Warnings:" + responseWarnings.get(i).toString() + " for rgtn : " + rgtn, "SofortPaymentGatewayRequest.jsp", "SofortPaymentGatewayRequest", null, Logger.ERROR);

							FailureMessage fm = (FailureMessage) responseWarnings.get(i);
							
							Logger.log("Transaction Failure Warnings : " + fm.getMessage() + " for rgtn : " + rgtn, "SofortPaymentGatewayRequest.jsp", "SofortPaymentGatewayRequest", null, Logger.ERROR);
							errMsg = errMsg + "<br>" + fm.getMessage();
							Logger.log("hasResponseWarnings Warnings Failure Message:" + fm.getMessage() + " for rgtn : " + rgtn, "SofortPaymentGatewayRequest.jsp", "SofortPaymentGatewayRequest", null, Logger.ERROR);
						}
					}
				}

				if (paymentResponse.hasNewPaymentWarnings()) 
				{
					Logger.log("paymentResponse.hasNewPaymentWarnings()", "SofortPaymentGatewayRequest.jsp", "SofortPaymentGatewayRequest", null, Logger.ERROR);
					
					List<FailureMessage> newPaymentWarnings = null;	
					newPaymentWarnings = (List<FailureMessage>)paymentResponse.getNewPaymentWarnings();

					if(newPaymentWarnings != null && newPaymentWarnings.size() > 0)
					{
						for(int i=0; i < newPaymentWarnings.size();i++)
						{
							Logger.log("hasNewPaymentWarnings Warnings:" + newPaymentWarnings.get(i).toString() + " for rgtn : " + rgtn, "SofortPaymentGatewayRequest.jsp", "SofortPaymentGatewayRequest", null, Logger.ERROR);

							FailureMessage fm = (FailureMessage) newPaymentWarnings.get(i);
							Logger.log("Transaction New Payment Failure Warnings : " + fm.getMessage() + " for rgtn : " + rgtn, "SofortPaymentGatewayRequest.jsp", "SofortPaymentGatewayRequest", null, Logger.ERROR);
							errMsg = errMsg + "<br>" + fm.getMessage();
							Logger.log("hasNewPaymentWarnings Warnings Failure Message:" + fm.getMessage() + " for rgtn : " + rgtn, "SofortPaymentGatewayRequest.jsp", "SofortPaymentGatewayRequest", null, Logger.ERROR);
						}
					}
				}
				Logger.log("redirect to paymentGatewayResponse.jsp?msg=Please try again&rgtn="+rgtn+"&" + errMsg, "SofortPaymentGatewayRequest.jsp", "SofortPaymentGatewayRequest", null, Logger.INFO);
				
				responseData.put("redirectUrl", timeoutUrl);
				responseData.put("errMsg", errMsg);
				responseData.put("status", "F");
				return responseData;
				//response.sendRedirect("paymentGatewayResponse.jsp?msg=Please try again&rgtn="+rgtn+"&" + errMsg);
				//return;
			}
			else
			{	
				if(paymentResponse != null)
				{
					//session.setAttribute("TranId",paymentResponse.getTransId()); //need to set response
					//session.setAttribute("PaymentURL",paymentResponse.getPaymentUrl()); //need to set response
					
					Logger.log("paymentResponse.getTransId() : "+paymentResponse.getTransId()+" paymentResponse.getPaymentUrl(): "+paymentResponse.getPaymentUrl(), "SofortPaymentGatewayRequest.jsp", "SofortPaymentGatewayRequest", null, Logger.INFO);

					if(paymentResponse.getTransId() != null)
					{
						ArrayList sofortDataList = new ArrayList();

						sofortDataList.add(rgtn);
						sofortDataList.add(paymentResponse.getTransId());
						sofortDataList.add(paymentResponse.getPaymentUrl());
						sofortDataList.add(accountNo);
						sofortDataList.add(receiverNickName);
						sofortDataList.add(amount);
						sofortDataList.add(currencyCode);
						sofortDataList.add("");//response
						sofortDataList.add("");//tranStatus
						sofortDataList.add("");//reason
						sofortDataList.add(groupId);//groupId 

						int sofortInsertId	= -1;
						String msg = "";

						try
						{
							sofortInsertId = addSofortData(sofortDataList);
						}
						catch(Throwable t)
						{
							msg = "Error: Record Not Added.";
							Logger.log("Error in calling addSofortData()", "SofortPaymentGatewayRequest.jsp", "SofortPaymentGatewayRequest", t, Logger.CRITICAL);
						}
						Logger.log("payment URL : "+paymentResponse.getPaymentUrl(), "SofortPaymentGatewayRequest.jsp", "SofortPaymentGatewayRequest", null, Logger.INFO);
						if(sofortInsertId != -1 )
						{
							responseData.put("tranId", paymentResponse.getTransId());
							responseData.put("redirectUrl", paymentResponse.getPaymentUrl());
							responseData.put("status", "S");
							return responseData;
						}
						else
						{
							Logger.log("redirect to paymentGatewayResponse.jsp?msg=Try Again&rgtn="+rgtn, "SofortPaymentGatewayRequest.jsp", "SofortPaymentGatewayRequest", null, Logger.INFO);
							responseData.put("redirectUrl", timeoutUrl);
							responseData.put("errMsg", "Try Again");
							responseData.put("status", "F");
							return responseData;
						}
					}
					else
					{
						Logger.log("redirect to paymentGatewayResponse.jsp?msg=Empty TransId&rgtn="+rgtn, "SofortPaymentGatewayRequest.jsp", "SofortPaymentGatewayRequest", null, Logger.INFO);
						responseData.put("redirectUrl", timeoutUrl);
						responseData.put("errMsg", "Empty TransId");
						responseData.put("status", "F");
						return responseData;
					}
				}
				else
				{
					Logger.log("redirect to paymentGatewayResponse.jsp?msg=No response&rgtn="+rgtn, "SofortPaymentGatewayRequest.jsp", "SofortPaymentGatewayRequest", null, Logger.INFO);
					responseData.put("redirectUrl", timeoutUrl);
					responseData.put("errMsg", "No response");
					responseData.put("status", "F");
					return responseData;
				}
			}
		}
		else
		{
			Logger.log("redirect to paymentGatewayResponse.jsp?msg=Invalid Parameter&rgtn="+rgtn, "SofortPaymentGatewayRequest.jsp", "SofortPaymentGatewayRequest", null, Logger.INFO);
			responseData.put("redirectUrl", timeoutUrl);
			responseData.put("errMsg", "Invalid Parameter");
			responseData.put("status", "F");
			return responseData;
		}
	}
	
	public HashMap getNotifications(String requestStream,String groupId)
	{
		Logger.log("In paymentNotification Page", "paymentNotification.jsp", "paymentNotification", null, Logger.INFO);

		String custId = EnvProperties.getPropertyValue(groupId + "_SOFORT_CUSTOMER_ID") == null ? "0" : EnvProperties.getPropertyValue(groupId + "_SOFORT_CUSTOMER_ID");
		final int customerId = Integer.parseInt(custId);

		final String apiKey = EnvProperties.getPropertyValue(groupId + "_SOFORT_API_KEY") == null ? "" : EnvProperties.getPropertyValue(groupId + "_SOFORT_API_KEY");
		
		try 
		{
			final SofortLibPayment sofortLibPayment = new DefaultSofortLibPayment(customerId, apiKey);

			/*
			 * 2nd step -> parse the received transaction changes notification
			 */
			
			//String statusNotification = /* received status notification */"";

			/*InputStream in = requestStream;
			BufferedReader r = new BufferedReader(new InputStreamReader(in));
			StringBuffer buf = new StringBuffer();
			String line;
			while ((line = r.readLine())!=null) {
				buf.append(line);
			}*/
			String statusNotification = requestStream;

			Logger.log("paymentNotification statusNotification  :  " + statusNotification, "paymentNotification.jsp", "paymentNotification", null, Logger.INFO);

			SofortTransactionStatusNotification statusNotificationResponse = sofortLibPayment.parseStatusNotificationResponse(new RawResponse(Status.OK, statusNotification));
			
			String statusNotificationTransId = statusNotificationResponse.getTransId();
			Date statusNotificationTime = statusNotificationResponse.getTime();

			// handle notification responses

			Logger.log("statusNotificationTransId : " + statusNotificationTransId + "  statusNotificationTime : " + statusNotificationTime.toString(), "paymentNotification.jsp", "paymentNotification", null, Logger.INFO);	


			Logger.log("Started Step 3", "paymentNotification.jsp", "paymentNotification", null, Logger.INFO);
			PaymentTransactionDetailsRequest transactionRequest = new PaymentTransactionDetailsRequest().setTransIds(Arrays.asList(statusNotificationTransId));
				
			PaymentTransactionDetailsResponse transactionDetailsResponse = null;

			try 
			{
				String paymentStatus = null;
				String paymentStatusReason = null;

				Logger.log("try block Started Step 3", "paymentNotification.jsp", "paymentNotification", null, Logger.INFO);
				transactionDetailsResponse = sofortLibPayment.sendTransactionDetailsRequest(transactionRequest);

				//out.println(transactionDetailsResponse.getTransactions());
				if(transactionDetailsResponse.getTransactions().size() > 0)
				{
					PaymentTransactionDetails detailsPayment = transactionDetailsResponse.getTransactions().get(0);
				
					Logger.log("Completed Step 3", "paymentNotification.jsp", "paymentNotification", null, Logger.INFO);
					// handle current status
					//out.println(detailsPayment.getStatus() + " " + detailsPayment.getStatusReason());

					paymentStatus = detailsPayment.getStatus().toString();
					paymentStatusReason = detailsPayment.getStatusReason().toString();	
					
					Logger.log("statusNotificationTransId : " + statusNotificationTransId + "  statusNotificationTime : " + statusNotificationTime.toString() + " Status : " + detailsPayment.getStatus() + " Status Reason : " + detailsPayment.getStatusReason(), "paymentNotification.jsp", "paymentNotification", null, Logger.INFO);

					responseData.put("paymentStatus", paymentStatus);	
					responseData.put("paymentStatusReason", paymentStatusReason);	
					
					int sofortupdatedId	= -1;
					String msg = "";

					ArrayList sofortDataList = new ArrayList();
					
					sofortDataList.add(paymentStatus);
					sofortDataList.add(paymentStatusReason);
					sofortDataList.add("");//Response
					sofortDataList.add(statusNotificationTransId);
					sofortDataList.add(groupId);

					try
					{
						sofortupdatedId = updateSofortResponse(sofortDataList);
					}
					catch(Throwable t)
					{
						msg = "Error: Record Not Added.";
						Logger.log("Error in calling updateSofortResponse()", "paymentNotification.jsp", "paymentNotification", t, Logger.WARNING);
					}

					if(paymentStatus.equals("UNTRACEABLE"))
					{
						//******************************* Paypro code ******************************* 

						Logger.log("inside PayPro paymentStatus : " + paymentStatus + " paymentStatusReason : " +paymentStatusReason + " statusNotificationTransId : "+ statusNotificationTransId + " groupId : " + groupId , "paymentNotification.jsp", "paymentNotification", null, Logger.INFO);
						
						ArrayList sofortDetails = new ArrayList();
						try
						{
							sofortDetails = getSofortRGTNDetails(statusNotificationTransId,groupId);
						}
						catch(Throwable t)
						{
							Logger.log("Error in calling updateSofortResponse()", "paymentNotification.jsp", "paymentNotification", t, Logger.CRITICAL);
						}
						if(sofortDetails != null && sofortDetails.size() > 0)
						{
							Logger.log("inside PayPro method paymentStatus : " + paymentStatus + " paymentStatusReason : " +paymentStatusReason + " statusNotificationTransId : "+ statusNotificationTransId , "paymentNotification.jsp", "paymentNotification", null, Logger.INFO);

							String [] sofortTemp = (String [])sofortDetails.get(0);
							
							//Updating status code to 101 from 105 in case of FERINST
							if((sofortTemp[11].equals("FERINST") || sofortTemp[11].equals("FER")) && sofortTemp[4].equals("XR"))
							{
								int updTranStatus = -1;
								try
								{
									updTranStatus = updateUserTransactionStatus(sofortTemp[1],sofortTemp[4]);
								}
								catch(Throwable t)
								{
									Logger.log("Error in updateUserTransactionStatus for rgtn : "+sofortTemp[1], "paymentNotification.jsp", "paymentNotification", t, Logger.CRITICAL);
								}
								
								Logger.log("Result of  updateUserTransactionStatus : "+updTranStatus+" for rgtn : "+sofortTemp[1] + "\n TxnCountry : " + sofortTemp[7], "paymentNotification.jsp", "paymentNotification", null, Logger.INFO);
								
								if(updTranStatus != -1 )
								{
									Logger.log("Insert successful in updateUserTransactionStatus for rgtn : "+sofortTemp[1], "paymentNotification.jsp", "paymentNotification", null, Logger.INFO);
								}
								else
								{
									Logger.log("Insert fail in updateUserTransactionStatus for rgtn : "+sofortTemp[1], "paymentNotification.jsp", "paymentNotification", null, Logger.INFO);
								}								
							}
						}
						else
						{
							Logger.log("inside PayPro method else part paymentStatus : " + paymentStatus + " paymentStatusReason : " +paymentStatusReason + " statusNotificationTransId : "+ statusNotificationTransId + " sofortDetails.size() : " +sofortDetails.size(), "paymentNotification.jsp", "paymentNotification", null, Logger.INFO);
						}
						//******************************* Paypro code ******************************* 
					}
				}
			}
			catch (HttpConnectionException e) {
				Logger.log("exception in step 3 (paymentNotification) : " + e.getMessage() +"  "+e.getResponseCode(), "paymentNotification.jsp", "paymentNotification", e, Logger.CRITICAL);	

				if (e.getResponseCode() == 401) {
					Logger.log("The authorization with the given apiKey has been failed.", "paymentNotification.jsp", "paymentNotification", e, Logger.CRITICAL);
				}
				
				throw e;
			}	
		}
		catch (Exception e) 
		{
			Logger.log("Exception (paymentNotification) : " + e, "paymentNotification.jsp", "paymentNotification", e, Logger.CRITICAL);	
		}
		return responseData;
	}
	
	

}
