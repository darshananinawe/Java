package com.api.remitGuru.component.util;

import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.math.BigInteger;
import java.net.HttpURLConnection;
import java.net.Socket;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.security.cert.CertificateException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.List;
import java.util.Map;
import java.util.zip.GZIPInputStream;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import javax.naming.CommunicationException;
import javax.naming.Context;
import javax.naming.directory.DirContext;
import javax.naming.directory.InitialDirContext;
import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLEngine;
import javax.net.ssl.SSLSession;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;
import javax.security.auth.login.AccountException;
import javax.security.auth.login.FailedLoginException;
import javax.security.auth.login.LoginException;

import org.apache.commons.lang3.StringUtils;
import org.json.JSONObject;

import com.api.remitGuru.component.domain.ViAmericaIntegrations;
import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.IntegrationsController;
import com.api.remitGuru.webapi.service.AUBankIntegrationService;
import com.ibm.mq.MQC;
import com.ibm.mq.MQEnvironment;
import com.ibm.mq.MQException;
import com.ibm.mq.MQMessage;
import com.ibm.mq.MQPutMessageOptions;
import com.ibm.mq.MQQueue;
import com.ibm.mq.MQQueueManager;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
public class APIHandler 
{
	
	//For which group
	private String groupId;
	
	//Api Name defined in DB
	private String apiName;
	
	private String logName;
	
	//Stop Api flag
	private String stopFlag = "N";
	
	//Retry flag
	private String retryFlag = "";
	
	//To excute or not api
	private String intgCallFlag = "Y";
	
	//Sim Flag to be used in uat environment
	private String apiSimulatorFlagDB = "";
	
	//integration id
	private String intgId = "";
	
	//Failed Threshold count
	private String failCount = "0";
	
	//Threshold set
	private String threshHoldCount = "";
	
	//Api Url
	private String apiUrl;
	
	//http,https,httpsbyPass
	private String connectionType;
	
	//internal use
	private String apiUrl_GET;
	
	//in case of post api which use queryParam
	private boolean postQueryParamFlag = false;
	
	private boolean outputStreamRequired = false;
	
	//Api Request method type post/get
	private String reqMethod;
	
	//Api Request Param Count
	private int reqParamCount;
	
	//Allowed indexs
	private String dataIndex = "";
	
	//Request Data to be masked
	private String maskDataIndex = "";
	
	//Unique Request Id for integration
	private String reqId;
	
	//Request Property from db
	private String reqProperty;
	
		
	//Connection Properties eg : Content-Type/Content-Length/Authorization/X-IBM-Client-Secret/X-IBM-Client-Id
	private HashMap<String,String> reqPropertyMap = new HashMap<String, String>(); 
	
	//Add request data in sequential order
	private ArrayList<String> reqValueList = new ArrayList<String>();
	
	/*
	 * Request String to be formulated
	 * 1)DB request string
	 * 2)Add reqValueList in request String
	 * 3)
	 */
	private String requestBody;
	private String requestBody_Plain;
	
	//Api response
	private String responseStr;
	
	//Response Type
	private String responseType = "";
	
	//Key Store Type
	private String keyStoreType;
		
	//Key Store path
	private String keyStorePath;
	
	//Key store Password
	private String keyStorePwd;
	
	//Connection timeout
	private int connectionTimeOut;
	
	//Read TimeOut
	private int readTimeOut;
	
	//Response URL in case of third party integration or redirections and asynchronous
	private String responseUrl;
	
	/******************************** AD block starts *********************************/
	
	// LDAP/AD service url
	private String adServerUrl;
		
	// LDAP/AD userName
	private String adUserName;
	
	// LDAP/AD password
	private String adPassword;
	
	// LDAP/AD authentication status
	private boolean adAuthStatus;
	
	private String requestType;
	
	
	
	public String getRequestType() {
		return requestType;
	}

	public void setRequestType(String requestType) {
		this.requestType = requestType;
	}
	/********************************* connectivityCode starts *********************************/
	//Request for responseCode
	private String connectivityCode;
		 
	public String getConnectivityCode() {
		return connectivityCode;
	}

	public void setConnectivityCode(String connectivityCode) {
		this.connectivityCode = connectivityCode;
	}
	
	/********************************* connectivityCode end *********************************/

	/********************************* AD block starts *********************************/
	
	private String errorMsg = "";
	
	private String errorDesc = "";
	private List<String> cookie;
	
	public APIHandler(String groupId, String apiName)
	{
		this.groupId = groupId;
		this.apiName = apiName;
		this.logName = apiName + "_APIHandler.java";
	}

	public String getErrorMsg() {
		return errorMsg;
	}

	public void setErrorMsg(String errorMsg) {
		this.errorMsg = errorMsg;
	}

	public String getErrorDesc() {
		return errorDesc;
	}

	public void setErrorDesc(String errorDesc) {
		this.errorDesc = errorDesc;
	}

	public String getGroupId() {
		return groupId;
	}

	public void setGroupId(String groupId) {
		this.groupId = groupId;
	}

	public String getApiName() {
		return apiName;
	}

	public void setApiName(String apiName) {
		this.apiName = apiName;
	}

	public String getStopFlag() {
		return stopFlag;
	}

	public void setStopFlag(String stopFlag) {
		this.stopFlag = stopFlag;
	}
	
	public String getRetryFlag() {
		return retryFlag;
	}

	public String getIntgCallFlag() {
		return intgCallFlag;
	}

	public String getApiSimulatorFlagDB() {
		return apiSimulatorFlagDB;
	}

	public void setApiSimulatorFlagDB(String apiSimulatorFlagDB) {
		this.apiSimulatorFlagDB = apiSimulatorFlagDB;
	}

	public String getIntgId() {
		return intgId;
	}

	public void setIntgId(String intgId) {
		this.intgId = intgId;
	}

	public String getFailCount() {
		return failCount;
	}

	public void setFailCount(String failCount) {
		this.failCount = failCount;
	}

	public String getThreshHoldCount() {
		return threshHoldCount;
	}

	public void setThreshHoldCount(String threshHoldCount) {
		this.threshHoldCount = threshHoldCount;
	}

	public String getApiUrl() {
		return apiUrl;
	}

	public void setApiUrl(String apiUrl) {
		this.apiUrl = apiUrl;
	}

	public String getApiUrl_GET() {
		return apiUrl_GET;
	}

	public void setApiUrl_GET(String apiUrl_GET) {
		this.apiUrl_GET = apiUrl_GET;
	}

	public boolean isPostQueryParamFlag() {
		return postQueryParamFlag;
	}

	public void setPostQueryParamFlag(boolean postQueryParamFlag) {
		this.postQueryParamFlag = postQueryParamFlag;
	}

	public String getReqMethod() {
		return reqMethod;
	}

	public void setReqMethod(String reqMethod) {
		this.reqMethod = reqMethod;
	}

	public int getReqParamCount() {
		return reqParamCount;
	}

	public void setReqParamCount(int reqParamCount) {
		this.reqParamCount = reqParamCount;
	}

	public String getDataIndex() {
		return dataIndex;
	}

	public void setDataIndex(String dataIndex) {
		this.dataIndex = dataIndex;
	}
	
	public String getMaskDataIndex() {
		return maskDataIndex;
	}

	public void setMaskDataIndex(String maskDataIndex) {
		this.maskDataIndex = maskDataIndex;
	}

	public String getReqId() {
		return reqId;
	}

	public void setReqId(String reqId) {
		this.reqId = reqId;
	}
	
	public String getReqProperty() {
		return reqProperty;
	}
	
	public String getConnectionType() {
		return connectionType;
	}

	public void setConnectionType(String connectionType) {
		this.connectionType = connectionType;
	}

	public void setReqProperty(String reqProperty) {
		this.reqProperty = reqProperty;
		setRequestPropertyDetails(reqProperty);
	}
	
	public boolean isOutputStreamRequired() {
		return outputStreamRequired;
	}

	public void setOutputStreamRequired(boolean outputStreamRequired) {
		this.outputStreamRequired = outputStreamRequired;
	}

	public void setRequestPropertyDetails(String reqProperty) 
	{
		try
		{
			if(null != reqProperty && !"".equals(reqProperty))
			{
				String[] reqPropertyArr = reqProperty.split(",");
				for(int i=0; i<reqPropertyArr.length; i++)
				{
					reqPropertyMap.put(reqPropertyArr[i].split("~")[0], reqPropertyArr[i].split("~")[1]);
				}
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in setRequestPropertyDetails", this.logName, "ApiHandler", t, Logger.CRITICAL, groupId);
		}
	}

	public HashMap<String, String> getReqPropertyMap() {
		return reqPropertyMap;
	}

	public void setReqPropertyMap(HashMap<String, String> reqPropertyMap) {
		//this.reqPropertyMap = reqPropertyMap;
		this.reqPropertyMap.putAll(reqPropertyMap);
	}

	public ArrayList<String> getReqValueList() {
		return reqValueList;
	}

	public void setReqValueList(ArrayList<String> reqValueList) {
		this.reqValueList = reqValueList;
	}

	public String getRequestBody() {
		return requestBody;
	}
	
	public String getRequestBodyEncrypted() 
	{
		String encryptedReq = "";
		
		if(null != requestBody && !"".equals(requestBody))
		{
			encryptedReq = requestBody_Plain;
			//if((null != reqValueList && reqValueList.size() >0) && (null != maskDataIndex && !"".equals(maskDataIndex)))
			if(null != reqValueList && reqValueList.size() >0)
			{
				for(int i=0; i < reqValueList.size(); i++)
				{
					if(dataIndex == null || dataIndex.indexOf(","+i+",") > -1)
					{
						if(maskDataIndex.indexOf(","+i+",") > -1)
							encryptedReq = encryptedReq.replace("{"+i+"}", retunMaskedValue(reqValueList.get(i)));
						else
							encryptedReq = encryptedReq.replace("{"+i+"}", reqValueList.get(i));
					}
					else
						encryptedReq = encryptedReq.replace("{"+i+"}", "");
				}
			}
		}
		else
		{
			encryptedReq = requestBody;
		}
		
		return encryptedReq;
	}
	
	public String getRequestBodyEnc()
	{
		String encReqBody = "";
		
		if(null != requestBody && !"".equals(requestBody))
		{
			try
			{
				EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
				encReqBody = encDec.encryptString(requestBody.trim());
			}
			catch(Throwable t)
			{
				encReqBody = requestBody;
				Logger.log("Error while encrypting requestBody getRequestBodyEnc :"+requestBody+":", "RGUtil.java", "RGUtil", t, Logger.CRITICAL);
			}
		}
		
		return encReqBody;
	}
	
	public String retunMaskedValue(String plainValue)
	{
		String maskVal = "";
		try
		{
			int len = 0;
			if(null != plainValue && !"".equals(plainValue))
			{
				if(plainValue.length() > 6)
					len = 4;
				else if(plainValue.length() > 5)
					len = 3;
				else if(plainValue.length() >= 4)
					len = 2;
			}
			final String overlay = StringUtils.repeat("*", len - 0);
			maskVal = StringUtils.overlay(plainValue, overlay, 0, len);
			
		}
		catch(Throwable t)
		{
			Logger.log("Error in retunMaskedValue", this.logName, "ApiHandler", t, Logger.CRITICAL, groupId);
		}
		return maskVal;
	}

	public void setRequestBody(String requestBody) {
		this.requestBody = requestBody;
		this.requestBody_Plain = requestBody;
	}

	public String getResponseStr() {
		return responseStr;
	}

	public void setResponseStr(String responseStr) {
		this.responseStr = responseStr;
	}

	public String getResponseType() {
		return responseType;
	}

	public void setResponseType(String responseType) {
		this.responseType = responseType;
	}

	public String getKeyStoreType() {
		return keyStoreType;
	}

	public void setKeyStoreType(String keyStoreType) {
		this.keyStoreType = keyStoreType;
	}

	public String getKeyStorePath() {
		return keyStorePath;
	}

	public void setKeyStorePath(String keyStorePath) {
		this.keyStorePath = keyStorePath;
	}

	public String getKeyStorePwd() {
		return keyStorePwd;
	}

	public void setKeyStorePwd(String keyStorePwd) {
		this.keyStorePwd = keyStorePwd;
	}

	public int getConnectionTimeOut() {
		return connectionTimeOut;
	}

	public void setConnectionTimeOut(int connectionTimeOut) {
		this.connectionTimeOut = connectionTimeOut;
	}

	public int getReadTimeOut() {
		return readTimeOut;
	}

	public void setReadTimeOut(int readTimeOut) {
		this.readTimeOut = readTimeOut;
	}

	public String getResponseUrl() {
		return responseUrl;
	}

	public void setResponseUrl(String responseUrl) {
		this.responseUrl = responseUrl;
	}
	
	public String getAdServerUrl() {
		return adServerUrl;
	}

	public void setAdServerUrl(String adServerUrl) {
		this.adServerUrl = adServerUrl;
	}

	public String getAdUserName() {
		return adUserName;
	}

	public void setAdUserName(String adUserName) {
		this.adUserName = adUserName;
	}

	public String getAdPassword() {
		return adPassword;
	}

	public void setAdPassword(String adPassword) {
		this.adPassword = adPassword;
	}

	public boolean isAdAuthStatus() {
		return adAuthStatus;
	}

	public void setAdAuthStatus(boolean adAuthStatus) {
		this.adAuthStatus = adAuthStatus;
	}

	//To remove sensitive data such as password and request(body and attribute)
	
	public List<String> getCookie() {
		return cookie;
	}

	public void setCookie(List<String> cookie) {
		this.cookie = cookie;
	}	

	public ArrayList getIntegrationDetails(String groupId, String apiName)
	{
		SQLRepository repository = new RGUtil().getRepositoryObject();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();		

		query.append(" SELECT                       ");
		query.append("		a.apiName,			 	");//0
		query.append("		a.dcFlag,			 	");//1
		query.append("		a.dc_url,				");//2
		query.append("		a.drFlag,			 	");//3
		query.append("		a.dr_URL,			 	");//4
		query.append("		a.apiRequest,			");//5
		query.append("		a.apiReqParamCnt,		");//6
		query.append("		a.dataIndex,			");//7
		query.append("		a.apiSimulatorFlag,		");//8
		query.append("		a.intgId,				");//9
		query.append("		b.stopFlag,				");//10
		query.append("		b.threshHoldCount,		");//11
		query.append("		b.failCount,			");//12
		query.append("		b.retryTime,			");//13
		query.append("		b.intgStopTime,			");//14	

		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
		{
			//query.append("		CASE WHEN TO_Char(intgstoptime + retrytime/24/60 ,'YYYY-MM-DD HH24:MI:SS') > localtimestamp THEN 'N' ELSE 'Y' END retryStatus,	");//15
			query.append("		CASE WHEN TO_Char(intgstoptime + retrytime/24/60 ,'YYYY-MM-DD HH24:MI:SS') > TO_Char(localtimestamp,'YYYY-MM-DD HH24:MI:SS') THEN 'N' ELSE 'Y' END retryStatus,	");//15
		}
		else if ("POSTGRE".equals(SQLRepository.getDatabaseType(groupId)))
		{
		    query.append(" CASE " + " WHEN intgStopTime + (retryTime * INTERVAL '1 minute') > CURRENT_TIMESTAMP " +
		        " THEN 'N' ELSE 'Y' END AS retryStatus, " );
		}
		else
			query.append("		CASE WHEN  DATEADD(MINUTE, retryTime, intgStopTime) > GETDATE() THEN  'N' ELSE 'Y' END 'retryStatus',	");//15		
		
		query.append("		a.apiRequestProperty,	");//16
		query.append("		a.maskDataIndex,		");//17
		query.append("		a.connectionType		");//18
		query.append(" FROM							");
		query.append("		Integrations a LEFT JOIN ");
		query.append("		IntegrationModerator b ON a.intgId = b.intgId ");
		query.append(" WHERE					    ");
		query.append("		a.groupId = ?	        ");
		query.append("	AND	a.apiName = ?	        ");
		query.append("	AND	a.isActive = 'Y'        ");	

		params.add(groupId);
		paramTypes.add(0);
		params.add(apiName);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getIntegrationDetails", this.logName, "ApiHandler", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}
		
		//RGUtil.decryptRowData(result, 16,17);
		
		if(null != result && result.size() > 0)
		{
			String[] apiIntegDataTemp = (String[]) result.get(0);

			if(apiIntegDataTemp[1].equals("Y"))
				apiUrl = apiIntegDataTemp[2].trim();
			else if(apiIntegDataTemp[3].equals("Y"))
				apiUrl = apiIntegDataTemp[4].trim();

			//requestBody = apiIntegDataTemp[5];
			setRequestBody(apiIntegDataTemp[5] == null ? "" :  apiIntegDataTemp[5].trim());
			
			reqParamCount = apiIntegDataTemp[6] == null ? 0 :  Integer.parseInt(""+apiIntegDataTemp[6]);
			dataIndex = apiIntegDataTemp[7];
			apiSimulatorFlagDB = apiIntegDataTemp[8];
			intgId = apiIntegDataTemp[9];
			stopFlag = apiIntegDataTemp[10];
			retryFlag = apiIntegDataTemp[15];
			threshHoldCount = (apiIntegDataTemp[11] == null ? "0" :  apiIntegDataTemp[11]);
			failCount = (apiIntegDataTemp[12] == null ? "0" :  apiIntegDataTemp[12]);
			
			setReqProperty((apiIntegDataTemp[16] == null ? "" :  apiIntegDataTemp[16]));
			maskDataIndex = (apiIntegDataTemp[17] == null ? "" :  apiIntegDataTemp[17]);
			connectionType = (apiIntegDataTemp[18] == null ? "" :  apiIntegDataTemp[18]);
			
			if("Y".equals(stopFlag))
			{
				if("Y".equals(retryFlag))
					intgCallFlag = "Y";
				else
					intgCallFlag = "N";
				
				//add retryTime	+ intgStopTime > current time
				//then call inegration	intgCallFlag = "Y";
				//else dont call	intgCallFlag = "N";
			}
		}
		else
		{
			intgCallFlag = "N";
			errorMsg = "No Integration Record Found :"+apiName;
			errorDesc = "No Integration Record Found :"+apiName;
		}
		
		return result;
	}

	@Override
	public String toString() {
		return "APIHandler [groupId=" + groupId + ", apiName=" + apiName + ", stopFlag=" + stopFlag + ", retryFlag="
				+ retryFlag + ", intgCallFlag=" + intgCallFlag + ", apiSimulatorFlagDB=" + apiSimulatorFlagDB
				+ ", intgId=" + intgId + ", failCount=" + failCount + ", threshHoldCount=" + threshHoldCount
				+ ", apiUrl=" + apiUrl + ", connectionType=" + connectionType + ", apiUrl_GET=" + apiUrl_GET
				+ ", postQueryParamFlag=" + postQueryParamFlag + ", reqMethod=" + reqMethod + ", reqParamCount="
				+ reqParamCount + ", dataIndex=" + dataIndex + ", maskDataIndex=" + maskDataIndex + ", reqId=" + reqId
				+ ", reqProperty=" + reqProperty + ", reqPropertyMap=" + reqPropertyMap + ", reqValueList="
				+ reqValueList + ", requestBody=" + requestBody + ", requestBody_Plain=" + requestBody_Plain
				+ ", responseStr=" + responseStr + ", responseType=" + responseType + ", keyStoreType=" + keyStoreType
				+ ", keyStorePath=" + keyStorePath + ", keyStorePwd=" + keyStorePwd + ", connectionTimeOut="
				+ connectionTimeOut + ", readTimeOut=" + readTimeOut + ", responseUrl=" + responseUrl + ", adServerUrl="
				+ adServerUrl + ", adUserName=" + adUserName + ", adPassword=" + adPassword + ", adAuthStatus="
				+ adAuthStatus + ", errorMsg=" + errorMsg + ", errorDesc=" + errorDesc + ", cookie="+ cookie +"]";
	}

	public int updateIntrgrationsStatus(String successFailFlag, String intgId, String groupId)
	{     
		SQLRepository repository = new RGUtil().getRepositoryObject();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry				= new StringBuffer();
		int updateResult				= -1;
		
		try
		{
			/*(fail)			?		failCount = failCount + 1   : ""			
			((failCount + 1) > threshholdcount and stopflag = 'N') ? stopflag = 'Y' : ""			
			((failCount + 1) > threshholdcount) ? intgStopTime = GETDATE() : ""			
			(stopflag = 'Y' and success) ?  stopflag = 'N'  : ""			
			(success && failCount <> 0) ?    failCount = 0 :"" */
				
			updQry.append(" UPDATE	IntegrationModerator											 ");  
			updQry.append(" SET     failCount	= CASE												 ");  
			updQry.append(" 						WHEN ? = 'E' THEN failCount + 1					 ");  
			updQry.append(" 						WHEN (failCount <> 0 AND ? = 'S') THEN 0		 ");  	                        
			updQry.append(" 						ELSE failCount									 ");  
			updQry.append(" 					 END ,												 ");  	
			updQry.append(" 		stopFlag	= CASE												 ");  
			updQry.append(" 						WHEN (failCount + 1 > threshHoldCount AND stopFlag = 'N'  AND ? = 'E') THEN 'Y'	");  
			updQry.append(" 						WHEN (stopFlag = 'Y' AND ? = 'S' ) THEN 'N'      ");                     
			updQry.append(" 						ELSE stopFlag									 ");  				
			updQry.append(" 					END	,												 ");  
			updQry.append(" 		intgStopTime = CASE												 ");  
			
			if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
				updQry.append(" 						WHEN (failCount + 1 > threshHoldCount) THEN SYSDATE		");
			else
				updQry.append(" 						WHEN (failCount + 1 > threshHoldCount) THEN GETDATE()  ");                         
			
			updQry.append(" 						ELSE intgStopTime								 ");  	
			updQry.append(" 					END	,												 ");
			
			if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
				updQry.append(" 		  lastFailTime	= CASE WHEN ? = 'E' THEN SYSDATE   END ,		");
			else
				updQry.append("  	      lastFailTime	= CASE WHEN ? = 'E' THEN GETDATE() END	,		");
			
			if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
				updQry.append(" 		  lastSuccessTime	= CASE WHEN ? = 'S' THEN SYSDATE   END ,		");
			else
				updQry.append("  	      lastSuccessTime	= CASE WHEN ? = 'S' THEN GETDATE() END ,		");
			
			updQry.append("  	     	 lastExecutionStatus = ? ,										");	
			updQry.append("  	     	 reqId = ?														");			
			updQry.append(" WHERE   intgid = ?														 	");
			
			params.add(successFailFlag);
			paramTypes.add(0);
			params.add(successFailFlag);
			paramTypes.add(0);
			params.add(successFailFlag);
			paramTypes.add(0);
			params.add(successFailFlag);
			paramTypes.add(0);
			params.add(successFailFlag);
			paramTypes.add(0);
			params.add(successFailFlag);
			paramTypes.add(0);
			params.add(successFailFlag);
			paramTypes.add(0);
			params.add(this.reqId);
			paramTypes.add(0);
			params.add(intgId);
			paramTypes.add(0);

			try 
			{			
				updateResult = repository.executeQuery(updQry, params, paramTypes, groupId);
				//Logger.log("updQry: "+updQry+"\n params :"+params+"\n updateResult:"+updateResult, this.logName, "ApiHandler", null, Logger.INFO);
			}	  
			catch (Throwable t) 
			{
				updateResult = -1;
				Logger.log("Error in Inside updateIntrgrationsStatus : " , this.logName, "ApiHandler", t, Logger.CRITICAL);				
			}

			if(successFailFlag.equals("E"))
			{
				this.failCount = "" + (Integer.parseInt("" +this.failCount) + 1);

				if(Integer.parseInt("" +this.failCount) > Integer.parseInt("" +this.threshHoldCount))
					this.stopFlag = "Y";
			}
		}
		catch(Throwable t)
		{
			updateResult = -1;
			Logger.log("Error in updateIntrgrationsStatus : " , this.logName, "ApiHandler", t, Logger.CRITICAL);			
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			updQry 	= null;
		}
		return updateResult;
	}
	
	public String getApiSimulatorFlag()
	{
		return EnvProperties.getValue("API_SIMULATOR_FLAG", groupId) == null ? "N" : EnvProperties.getValue("API_SIMULATOR_FLAG", groupId);
	}
	
	public String getApiSimulatorResponse()
	{
		SQLRepository repository = new RGUtil().getRepositoryObject();
		String simApiResp = "";
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();	
		
		try
		{
			query.append(" SELECT                        			");
			query.append("		a.groupId,			 				");//0
			query.append("		a.simId,			 				");//1
			query.append("		b.simResponse,		         		");//2
			query.append("		b.simResponseType	         		");//3
			query.append(" FROM							 			");
			query.append("		APISimulator a, APISimulatorDtls b	");
			query.append(" WHERE					     			");
			query.append("		a.groupId = ?	         			");
			query.append("	AND	a.apiName = ?	         			");
			query.append("	AND	a.isActive = 'Y'	         		");
			query.append("	AND	a.groupId = b.groupId	         	");
			query.append("	AND	a.simId = b.simId	         		");
			query.append("	AND	b.isActive = 'Y'	         		");

			params.add(groupId);
			paramTypes.add(0);
			params.add(apiName.toUpperCase());
			paramTypes.add(0);
			
			result = repository.getRepositoryItems(query,params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getApiSimulatorResponse", this.logName, "ApiHandler", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}
		
		if(null != result && result.size() > 0)
		{
			simApiResp = (String)((String[])result.get(0))[2];
			this.responseType = ((String)((String[])result.get(0))[3]);
			//setResponseStr(simApiResp);
		}
		
		return simApiResp;
	}
	
	public String executeApi()
	{
		String apiResp = "", apiSimFlag = "";
		
		apiSimFlag =  getApiSimulatorFlag();
		
		setRequestBodyData();
		//insert request data in table		//TODO
		
		long startTime = System.currentTimeMillis();
		
		Logger.log("apiSimFlag :" + apiSimFlag + ": apiSimulatorFlagDB :"+ this.apiSimulatorFlagDB+": errorMsg :"+errorMsg+": errorDesc :"+errorDesc+":", this.logName, "ApiHandler", null, Logger.INFO, groupId);
		if("Y".equals(apiSimFlag) && this.apiSimulatorFlagDB.equals("Y"))
		{
			Logger.log("Inside Simulated Response", this.logName, "ApiHandler", null, Logger.INFO, groupId);
			apiResp = getApiSimulatorResponse();
		}
		else
		{
			//Logger.log("Inside Actual integration Response", this.logName, "ApiHandler", null, Logger.INFO, groupId);			
			
			Logger.log("executeApi Inside Actual integration Response : connectionType :"+connectionType, this.logName, "ApiHandler", null, Logger.INFO, groupId);
			
			if(apiName.equalsIgnoreCase("SEND_MAIL_VIA_AXIOM"))
			{
				Logger.log("executeApi() : connectionType :"+connectionType, this.logName, "ApiHandler", null, Logger.INFO, groupId);
			}
			
			if("HTTP".equalsIgnoreCase(connectionType))
			{
				apiResp = excuteApiRequestHttp();
			}
			else if("HTTPS".equalsIgnoreCase(connectionType))
			{
				apiResp = excuteApiRequestHttps();
			}
			else if("HTTPS_WITH_FULL_NAME".equalsIgnoreCase(connectionType))
			{
				apiResp = excuteApiRequestHttpsWithFullName();
			}
			else if("HTTPS_BYPASS".equalsIgnoreCase(connectionType))
			{
				apiResp = excuteApiRequestHttpsByPass();
			}
			else if("HTTP_BYPASS_SSL".equalsIgnoreCase(connectionType))
			{
				apiResp = excuteApiRequestHttpWithoutSSL();
			}
			else if("HTTP_BYPASS_SSL_PATCH".equalsIgnoreCase(connectionType))
			{
				//Logger.log("HTTP_BYPASS_SSL_PATCH 1", this.logName, "ApiHandler", null, Logger.INFO, groupId);
				
				apiResp = new APIHandlerSupport().excuteApiRequestHttpWithoutSSLForPatch(this);
			}
			else if("HTTP_BYPASS_SSL_PATCH1".equalsIgnoreCase(connectionType))
			{
				//Logger.log("HTTP_BYPASS_SSL_PATCH 1", this.logName, "ApiHandler", null, Logger.INFO, groupId);
				
				apiResp = new APIHandlerSupport().excuteApiRequestHttpWithoutSSLForPatchNew(this);
			}
			else if("HTTPS_BYPASS_WITH_SUN_HANDLER".equalsIgnoreCase(connectionType))
			{
				apiResp = new APIHandlerSupport().excuteApiRequestHttpsByPassWithSunHandler(this);
			}
			else if("HTTP_BYPASS_SSL_WITH_SUN_HANDLER".equalsIgnoreCase(connectionType))
			{
				apiResp = new APIHandlerSupport().excuteApiRequestHttpWithoutSSLWithSunHandler(this);
			}
			else if("HTTP_BYPASS_SSL_PATCH_WITH_SUN_HANDLER".equalsIgnoreCase(connectionType))
			{
				apiResp = new APIHandlerSupport().excuteApiRequestHttpWithoutSSLForPatchWithSunHandler(this);
			}
			else if("HTTPS_WITH_SUN_HANDLER".equalsIgnoreCase(connectionType))
			{
				if(apiName.equalsIgnoreCase("SEND_MAIL_VIA_AXIOM"))
				{
					Logger.log("executeApi() : inside HTTPS_WITH_SUN_HANDLER before redirecting", this.logName, "ApiHandler", null, Logger.INFO, groupId);
				}
				apiResp = new APIHandlerSupport().excuteApiRequestHttpsWithSunHandler(this);
			}			
			else if("MQ".equalsIgnoreCase(connectionType))
			{
				apiResp = excuteMQRequest();
			}
			else if("HTTP_BYPASS_SSL_WITH_AU_ENC_DEC".equalsIgnoreCase(connectionType))
			{
				apiResp = excuteApiRequestHttpWithoutSSLWithAUEncDec();
			}
			else if("HTTP_BYPASS_SSL_WITH_AU_NTB_ENC_DEC".equalsIgnoreCase(connectionType))
			{
				apiResp = excuteApiRequestHttpWithoutSSLWithAUNTBEncDec();
			}
			else if("HTTP_BYPASS_SSL_WITH_ENC_DEC".equalsIgnoreCase(connectionType))
			{
				apiResp = excuteApiRequestHttpWithoutSSLWithEncDec();
			}
			else if("APACHE_HTTP_CLIENT".equalsIgnoreCase(connectionType))
			{
				apiResp = new APIHandler_ApacheClient().excuteApiRequestApacheHttpClient(this);
			}
			else if("HTTP_BYPASS_SSL_PROXY".equalsIgnoreCase(connectionType))
			{
				//Logger.log("HTTP_BYPASS_SSL_PROXY 1", this.logName, "ApiHandler", null, Logger.INFO, groupId);
				
				try {
					apiResp = new APIHandlerSupport().excuteApiRequestHttpWithoutSSLProxy(this);
				} catch (Throwable e) {
					
				}
			}
			else if("HTTP_CLIENT".equalsIgnoreCase(connectionType))
			{
				//Logger.log("HTTP_CLIENT 1", this.logName, "ApiHandler", null, Logger.INFO, groupId);
				
				try 
				{
					//apiResp = new APIHandlerSupport().callWithHttpClient(this);
					Logger.log("HTTP_CLIENT method not implemented", this.logName, "ApiHandler", null, Logger.CRITICAL, groupId);
				} 
				catch (Throwable e) {
					
				}
			}
			else if("HTTP_BYPASS_SSL_DOWNLOAD_FILE".equalsIgnoreCase(connectionType))
			{
				apiResp = excuteApiRequestHttpWithoutSSLDownloadFile();
			}
			else if("APACHE_HTTP_CLIENT_PATCH".equalsIgnoreCase(connectionType))
			{
				apiResp = new APIHandler_ApacheClient().excuteApiRequestApacheHttpClientForPATCH(this);
			}
			else if("APACHE_HTTP_CLIENT_DOWNLOAD_PDF".equalsIgnoreCase(connectionType))
			{
				apiResp = new APIHandler_ApacheClient().excuteApiRequestApacheHttpClientForDownloadPdf(this);
			}
			else if("HTTP_BYPASS_SSL_RETRY".equalsIgnoreCase(connectionType))
			{
				apiResp = retryApi();
			}
			else if("HTTP_BYPASS_SSL_PROXY_RETRY".equalsIgnoreCase(connectionType))
			{
				apiResp = retryApi();
			}
			else if("HTTP_BYPASS_SSL_GZIP".equalsIgnoreCase(connectionType))
			{
				apiResp = excuteApiRequestHttpWithoutSSLGzip();
			}
			else
			{
				apiResp = excuteApiRequestHttp();
			}
		}
		
		Logger.log("Elapsed Time : " + (System.currentTimeMillis() - startTime) + "\napiUrl : " + this.apiUrl + "\nrequestBody : " + this.requestBody + "\nresponseStr  : " + apiResp, this.logName, "ApiHandler", null, Logger.INFO, groupId);
		
		setResponseStr(apiResp);
		
		int updresult = updateIntrgrationsStatus(this.responseType, this.intgId, this.groupId);
				
		return apiResp;
	}
	
	private String excuteApiRequestHttpWithoutSSLDownloadFile() 
	{
		try
	    {
            TrustManager[] trustAllCerts = new TrustManager[] { new javax.net.ssl.X509ExtendedTrustManager() {
            @Override
            public java.security.cert.X509Certificate[] getAcceptedIssuers() {
                return null;
            }

            @Override
            public void checkClientTrusted(java.security.cert.X509Certificate[] certs, String authType) {
            }

            @Override
            public void checkServerTrusted(java.security.cert.X509Certificate[] certs, String authType) {
            }

            @Override
            public void checkClientTrusted(java.security.cert.X509Certificate[] xcs, String string, Socket socket) throws CertificateException {
            }

            @Override
            public void checkServerTrusted(java.security.cert.X509Certificate[] xcs, String string, Socket socket) throws CertificateException {
            }

            @Override
            public void checkClientTrusted(java.security.cert.X509Certificate[] xcs, String string, SSLEngine ssle) throws CertificateException {
            }

            @Override
            public void checkServerTrusted(java.security.cert.X509Certificate[] xcs, String string, SSLEngine ssle) throws CertificateException {
            }
	        } };
	        SSLContext sc = SSLContext.getInstance("SSL");
	
	        sc.init(null, trustAllCerts, new java.security.SecureRandom());
	
			HttpsURLConnection.setDefaultSSLSocketFactory(sc.getSocketFactory());
	
	        // Create all-trusting host name verifier
	        HostnameVerifier allHostsValid = new HostnameVerifier() {
	            public boolean verify(String hostname, SSLSession session) {
	                return true;
	            }
	        };
	
			HttpsURLConnection.setDefaultHostnameVerifier(allHostsValid);
	    }
		catch(Exception ex)
		{
			Logger.log("ERROR while ssl certificate executing Api call: ", this.logName, "ApiHandler", ex, Logger.CRITICAL, groupId);
		}	
		
		StringBuffer response = new StringBuffer();
		Logger.log("excuteApiRequestHttpWithoutSSLDownloadFile : Api call started for :"+apiName+":", this.logName, "ApiHandler", null, Logger.INFO, groupId);
		this.responseType = "S";
		
		HttpURLConnection connection = null;
		URL url;
		FileOutputStream fileOutputStream  = null;
		
		try
		{
			//in this case we need to url encode requestBody
			if("GET".equals(reqMethod))
			{
				url = new URL(apiUrl+requestBody);
			}
			else
			{
				//in this case we need to url encode requestBody
				if(postQueryParamFlag)
				{
					url = new URL(apiUrl+requestBody);
				}
				else
				{
					url = new URL(apiUrl);
				}
			}

			connection = (HttpURLConnection)url.openConnection();
			connection.setRequestMethod(reqMethod);
			
			if(null != reqPropertyMap && reqPropertyMap.size() > 0)
			{
				for(Map.Entry<String, String> m: reqPropertyMap.entrySet())
				{
					connection.setRequestProperty(m.getKey(), m.getValue());
				}
			}
						
			if(connectionTimeOut > 0) {
				connection.setConnectTimeout(connectionTimeOut);
			}
			if(readTimeOut > 0) {
				connection.setReadTimeout(readTimeOut);
			}
			
			if(("POST".equals(reqMethod) || "PUT".equals(reqMethod) || "DELETE".equals(reqMethod) || "PATCH".equals(reqMethod)) && (!postQueryParamFlag || outputStreamRequired))
			{
				connection.setDoOutput(true);

				if("PATCH".equals(reqMethod))
				{
					connection.setRequestMethod("POST");
					connection.setRequestProperty("X-HTTP-Method-Override", "PATCH");
				}
				else
				{
					connection.setRequestMethod(reqMethod);
				}

				DataOutputStream wr = new DataOutputStream(connection.getOutputStream());

				wr.writeBytes(requestBody);
				wr.flush();
				wr.close();
			}
			
			//Get Response
			//need to check wheter we get error stream in case of connection timeout
			Logger.log("excuteApiRequestHttpWithoutSSLDownloadFile() Api :" + apiName + ": responseCode ::" + connection.getResponseCode(), logName, "ApiHandler", null, Logger.DEBUG, groupId);

			InputStream is = null;
			BufferedReader rd = null;
			
			if(null != getKeyStorePath() && !"".equals(getKeyStorePath()) && (getKeyStorePath().toUpperCase().trim()).indexOf(".PDF") > -1)
			{
				if (connection.getResponseCode() == 200)
				{
					is = connection.getInputStream();
					
					// Output stream to save the PDF to a file
					fileOutputStream = new FileOutputStream(getKeyStorePath().trim());
		
					// Buffer for reading and writing data
					byte[] buffer = new byte[4096];
					int bytesRead;
		
					// Read the input stream and write to the output file
					while ((bytesRead = is.read(buffer)) != -1) 
					{
						fileOutputStream.write(buffer, 0, bytesRead);
					}
					
					response.append("Success".toString());
				}
				else
				{
					response.append("Failed".toString());
				}
			}
			else
			{
				if (connection.getResponseCode() >= 400)
				{
					is = connection.getErrorStream();
					this.responseType = "E";
					Logger.log("excuteApiRequestHttpWithoutSSLDownloadFile() Api :" + apiName + ": responseCode ::" + connection.getResponseCode(), logName, "ApiHandler", null, Logger.CRITICAL, groupId);
				}
				else
				{
					is = connection.getInputStream();
				}
						
				rd = new BufferedReader(new InputStreamReader(is));
				String line;
				
				Logger.log("Api Request response stream starts :"+apiName+":", this.logName, "ApiHandler", null, Logger.INFO, groupId);
				while((line = rd.readLine()) != null)
				{
					response.append(line);
					response.append('\n');
				}
				
				if("DELETE".equals(reqMethod) || "PUT".equals(reqMethod))
				{
					response.append(""+connection.getResponseCode());
				}
			}
			
			Logger.log("excuteApiRequestHttpWithoutSSLDownloadFile Api :"+apiName+": Response ::"+response+"::", this.logName, "ApiHandler", null, Logger.INFO, groupId);
			
			if(null != cookie && "true".equalsIgnoreCase(cookie.get(0) == null ? "" : cookie.get(0)))
			{
				setCookie(null);
				
				List<String> cookiesHeader				= null;
				Map<String, List<String>> headerFields	= null;
				
				if(null != connection.getHeaderFields())
				{
					headerFields	= connection.getHeaderFields();
					cookiesHeader	= headerFields.get("set-cookie");
				}
				
				if(null != cookiesHeader)
					setCookie(cookiesHeader); //set cookie header
			}
			
			try
			{
				if(rd != null)
					rd.close();
			}
			catch(Throwable t)
			{
				Logger.log("ERROR while closing buffer Reader:", this.logName, "ApiHandler", t, Logger.CRITICAL, groupId);
			}
		}
		catch(Throwable t)
		{
			Logger.log("ERROR while executing Api call:", this.logName, "ApiHandler", t, Logger.CRITICAL, groupId);
			this.responseType = "E";
			setErrorDesc("Exception :" + t.getMessage());
		}
		finally
		{
			try
			{
				if(connection != null)
					connection.disconnect();
				
				if(fileOutputStream != null) 
					fileOutputStream.close();
			}
			catch(Throwable t)
			{
				Logger.log("ERROR while closing connection", this.logName, "ApiHandler", t, Logger.CRITICAL, groupId);
				this.responseType = "E";
				setErrorDesc("Exception :" + t.getMessage());
			}
		}

		return response.toString();
	}

	private String excuteApiRequestHttpWithoutSSLWithAUNTBEncDec()
	{
		try
	    {
            TrustManager[] trustAllCerts = new TrustManager[] { new javax.net.ssl.X509ExtendedTrustManager() {
            @Override
            public java.security.cert.X509Certificate[] getAcceptedIssuers() {
                return null;
            }

            @Override
            public void checkClientTrusted(java.security.cert.X509Certificate[] certs, String authType) {
            }

            @Override
            public void checkServerTrusted(java.security.cert.X509Certificate[] certs, String authType) {
            }

            @Override
            public void checkClientTrusted(java.security.cert.X509Certificate[] xcs, String string, Socket socket) throws CertificateException {
            }

            @Override
            public void checkServerTrusted(java.security.cert.X509Certificate[] xcs, String string, Socket socket) throws CertificateException {
            }

            @Override
            public void checkClientTrusted(java.security.cert.X509Certificate[] xcs, String string, SSLEngine ssle) throws CertificateException {
            }

            @Override
            public void checkServerTrusted(java.security.cert.X509Certificate[] xcs, String string, SSLEngine ssle) throws CertificateException {
            }
	        } };
	        SSLContext sc = SSLContext.getInstance("SSL");
	
	        sc.init(null, trustAllCerts, new java.security.SecureRandom());
	
			HttpsURLConnection.setDefaultSSLSocketFactory(sc.getSocketFactory());
	
	        // Create all-trusting host name verifier
	        HostnameVerifier allHostsValid = new HostnameVerifier() {
	            public boolean verify(String hostname, SSLSession session) {
	                return true;
	            }
	        };
	
			HttpsURLConnection.setDefaultHostnameVerifier(allHostsValid);
	    }
		catch(Exception ex)
		{
			Logger.log("ERROR while ssl certificate executing Api call: ", this.logName, "ApiHandler", ex, Logger.CRITICAL, groupId);
		}	
		
		StringBuffer response = new StringBuffer();
		Logger.log("excuteApiRequestHttpWithoutSSLWithAUNTBEncDec : Api call started for :"+apiName+":", this.logName, "ApiHandler", null, Logger.INFO, groupId);
		this.responseType = "S";
		
		HttpURLConnection connection = null;
		URL url;
		try
		{
			//in this case we need to url encode requestBody
			if("GET".equals(reqMethod))
			{
				url = new URL(apiUrl+requestBody);
			}
			else
			{
				//in this case we need to url encode requestBody
				if(postQueryParamFlag)
				{
					url = new URL(apiUrl+requestBody);
				}
				else
				{
					url = new URL(apiUrl);
				}
			}


			String encRequestBody = "", clientSecret = "", txnKey = "";
			
			connection = (HttpURLConnection)url.openConnection();
			connection.setRequestMethod(reqMethod);
			
			if(null != reqPropertyMap && reqPropertyMap.size() > 0)
				clientSecret = reqPropertyMap.containsKey("clientsecret") ? (String)reqPropertyMap.get("clientsecret") : "";
				
			Logger.log("excuteApiRequestHttpWithoutSSLWithAUNTBEncDec() Api :" + apiName + ":  reqPropertyMap ::" +  reqPropertyMap, logName, "ApiHandler", null, Logger.DEBUG, groupId);
				
			AUBankIntegrationService auBankServObj = new AUBankIntegrationService();
		
			if(null != requestBody && !"".equals(requestBody) && !"".equals(clientSecret == null ? "" : clientSecret))
			{
				//encrypt request data
				try
				{
					HashMap<String, String> encResMap = auBankServObj.encryptHandoff(requestBody, clientSecret, groupId);
					
					Logger.log("excuteApiRequestHttpWithoutSSLWithAUNTBEncDec() Api :" + apiName + ": encResMap ::" + encResMap, logName, "ApiHandler", null, Logger.DEBUG, groupId);
					
					if(null != encResMap && encResMap.size() > 0)
					{
						encRequestBody	= (encResMap.containsKey("request") ? encResMap.get("request") : "").trim();
						txnKey			= (encResMap.containsKey("txnKey") ? encResMap.get("txnKey") : "").trim();
						
						Logger.log("excuteApiRequestHttpWithoutSSLWithAUNTBEncDec() Api :" + apiName + ": txnKey ::" + txnKey, logName, "ApiHandler", null, Logger.DEBUG, groupId);
						
						reqPropertyMap.put("txnKey", txnKey);
					}
				} 
				catch(Throwable t)
				{	
					Logger.log("4003 Error in encryptHandoff data ", logName, "ApiHandler", t, Logger.CRITICAL, groupId);
				}
				
				if(!"".equals(encRequestBody))
				{
					JSONObject reqJsonObj = new JSONObject();
	
					reqJsonObj.put("request", encRequestBody);
	
					requestBody = reqJsonObj.toString();
				}
			}
			
			Logger.log("excuteApiRequestHttpWithoutSSLWithAUNTBEncDec() Api :" + apiName + ": reqPropertyMap ::" + reqPropertyMap, logName, "ApiHandler", null, Logger.DEBUG, groupId);
			
			if(null != reqPropertyMap && reqPropertyMap.size() > 0)
			{
				for(Map.Entry<String, String> m: reqPropertyMap.entrySet())
				{
					connection.setRequestProperty(m.getKey(), m.getValue());
				}
			}				
			
			if(connectionTimeOut > 0) {
				connection.setConnectTimeout(connectionTimeOut);
			}
			if(readTimeOut > 0) {
				connection.setReadTimeout(readTimeOut);
			}
			
			if(("POST".equals(reqMethod) || "PUT".equals(reqMethod) || "DELETE".equals(reqMethod)|| "PATCH".equals(reqMethod)) && (!postQueryParamFlag || outputStreamRequired))
			{
				connection.setDoOutput(true);
				connection.setRequestMethod(reqMethod);

				DataOutputStream wr = new DataOutputStream(connection.getOutputStream());

				wr.writeBytes(requestBody);
				wr.flush();
				wr.close();
			}
			
			//Get Response
			//need to check wheter we get error stream in case of connection timeout
			Logger.log("excuteApiRequestHttpWithoutSSLWithAUNTBEncDec() Api :" + apiName + ": responseCode ::" + connection.getResponseCode(), logName, "ApiHandler", null, Logger.DEBUG, groupId);

			InputStream is = null;
			if (connection.getResponseCode() >= 400)
			{
				is = connection.getErrorStream();
				this.responseType = "E";
				Logger.log("excuteApiRequestHttpWithoutSSLWithAUNTBEncDec() Api :" + apiName + ": responseCode ::" + connection.getResponseCode(), logName, "ApiHandler", null, Logger.CRITICAL, groupId);
			}
			else
			{
				is = connection.getInputStream();
			}

			BufferedReader rd = new BufferedReader(new InputStreamReader(is));
			String line;
			
			Logger.log("Api Request response stream starts :"+apiName+":", this.logName, "ApiHandler", null, Logger.INFO, groupId);
			while((line = rd.readLine()) != null)
			{
				response.append(line);
				response.append('\n');
			}
			
			if("DELETE".equals(reqMethod) || "PUT".equals(reqMethod))
			{
				response.append(""+connection.getResponseCode());
			}
			
			Logger.log("excuteApiRequestHttpWithoutSSLWithAUNTBEncDec Api :"+apiName+": Response ::"+response+"::", this.logName, "ApiHandler", null, Logger.INFO, groupId);
			
			if(null != response && !"".equals(response.toString()))
			{
				String endRes = response.toString();
				String decRequestBody = "";
				response = new StringBuffer();
				
				//decrypt request data
				try
				{
					decRequestBody = auBankServObj.decryptHandoff(endRes.trim(), txnKey, clientSecret, groupId);
					
					Logger.log("excuteApiRequestHttpWithoutSSLWithAUNTBEncDec Api :"+apiName+": decRequestBody ::"+decRequestBody+"::", this.logName, "ApiHandler", null, Logger.INFO, groupId);
					
					if(!"".equals(decRequestBody))
						response.append(decRequestBody);
					
					Logger.log("excuteApiRequestHttpWithoutSSLWithAUNTBEncDec Api :"+apiName+": in dec response ::"+response+"::", this.logName, "ApiHandler", null, Logger.INFO, groupId);
				} 
				catch(Throwable t)
				{	
					Logger.log("4003 Error in decrypting data ", logName, "ApiHandler", t, Logger.CRITICAL, groupId);
				}
			}
			
			try
			{
				if(rd != null)
					rd.close();
			}
			catch(Throwable t)
			{
				Logger.log("ERROR while closing buffer Reader:", this.logName, "ApiHandler", t, Logger.CRITICAL, groupId);
			}
		}
		catch(Throwable t)
		{
			Logger.log("ERROR while executing Api call:", this.logName, "ApiHandler", t, Logger.CRITICAL, groupId);
			this.responseType = "E";
			setErrorDesc("Exception :" + t.getMessage());
		}
		finally
		{
			if(connection != null)
				connection.disconnect();
		}

		return response.toString();
	}
	
	private String excuteApiRequestHttpWithoutSSLWithAUEncDec()
	{
		try
	    {
            TrustManager[] trustAllCerts = new TrustManager[] { new javax.net.ssl.X509ExtendedTrustManager() {
            @Override
            public java.security.cert.X509Certificate[] getAcceptedIssuers() {
                return null;
            }

            @Override
            public void checkClientTrusted(java.security.cert.X509Certificate[] certs, String authType) {
            }

            @Override
            public void checkServerTrusted(java.security.cert.X509Certificate[] certs, String authType) {
            }

            @Override
            public void checkClientTrusted(java.security.cert.X509Certificate[] xcs, String string, Socket socket) throws CertificateException {
            }

            @Override
            public void checkServerTrusted(java.security.cert.X509Certificate[] xcs, String string, Socket socket) throws CertificateException {
            }

            @Override
            public void checkClientTrusted(java.security.cert.X509Certificate[] xcs, String string, SSLEngine ssle) throws CertificateException {
            }

            @Override
            public void checkServerTrusted(java.security.cert.X509Certificate[] xcs, String string, SSLEngine ssle) throws CertificateException {
            }
	        } };
	        SSLContext sc = SSLContext.getInstance("SSL");
	
	        sc.init(null, trustAllCerts, new java.security.SecureRandom());
	
			HttpsURLConnection.setDefaultSSLSocketFactory(sc.getSocketFactory());
	
	        // Create all-trusting host name verifier
	        HostnameVerifier allHostsValid = new HostnameVerifier() {
	            public boolean verify(String hostname, SSLSession session) {
	                return true;
	            }
	        };
	
			HttpsURLConnection.setDefaultHostnameVerifier(allHostsValid);
	    }
		catch(Exception ex)
		{
			Logger.log("ERROR while ssl certificate executing Api call: ", this.logName, "ApiHandler", ex, Logger.CRITICAL, groupId);
		}	
		
		StringBuffer response = new StringBuffer();
		Logger.log("excuteApiRequestHttpWithoutSSLWithAUEncDec : Api call started for :"+apiName+":", this.logName, "ApiHandler", null, Logger.INFO, groupId);
		this.responseType = "S";
		
		HttpURLConnection connection = null;
		URL url;
		try
		{
			//in this case we need to url encode requestBody
			if("GET".equals(reqMethod))
			{
				url = new URL(apiUrl+requestBody);
			}
			else
			{
				//in this case we need to url encode requestBody
				if(postQueryParamFlag)
				{
					url = new URL(apiUrl+requestBody);
				}
				else
				{
					url = new URL(apiUrl);
				}
			}

			connection = (HttpURLConnection)url.openConnection();
			connection.setRequestMethod(reqMethod);
			
			if(null != reqPropertyMap && reqPropertyMap.size() > 0)
			{
				for(Map.Entry<String, String> m: reqPropertyMap.entrySet())
				{
					connection.setRequestProperty(m.getKey(), m.getValue());
				}
			}
						
			if(connectionTimeOut > 0) {
				connection.setConnectTimeout(connectionTimeOut);
			}
			if(readTimeOut > 0) {
				connection.setReadTimeout(readTimeOut);
			}
			
			String encRequestBody = "";
			
			String keyString = EnvProperties.getPropertyValue("AU_ENC_DEC_KEY") == null ? "" : EnvProperties.getPropertyValue("AU_ENC_DEC_KEY");
			AUBankIntegrationService auBankServObj = new AUBankIntegrationService();
		
			if(null != requestBody && !"".equals(requestBody))
			{
				//encrypt request data
				try
				{
					encRequestBody = auBankServObj.encrypt(keyString, requestBody, groupId);
				} 
				catch(Throwable t)
				{	
					Logger.log("4003 Error in encrypting data ", logName, "ApiHandler", t, Logger.CRITICAL, groupId);
				}
				
				if(!"".equals(encRequestBody))
				{
					JSONObject reqJsonObj = new JSONObject();
	
					reqJsonObj.put("encvalue", encRequestBody);
	
					requestBody = reqJsonObj.toString();
				}
			}
			
			if(("POST".equals(reqMethod) || "PUT".equals(reqMethod) || "DELETE".equals(reqMethod)|| "PATCH".equals(reqMethod)) && (!postQueryParamFlag || outputStreamRequired))
			{
				connection.setDoOutput(true);
				connection.setRequestMethod(reqMethod);

				DataOutputStream wr = new DataOutputStream(connection.getOutputStream());

				wr.writeBytes(requestBody);
				wr.flush();
				wr.close();
			}
			
			//Get Response
			//need to check wheter we get error stream in case of connection timeout
			Logger.log("excuteApiRequestHttpWithoutSSLWithAUEncDec() Api :" + apiName + ": responseCode ::" + connection.getResponseCode(), logName, "ApiHandler", null, Logger.DEBUG, groupId);

			InputStream is = null;
			if (connection.getResponseCode() >= 400)
			{
				is = connection.getErrorStream();
				this.responseType = "E";
				Logger.log("excuteApiRequestHttpWithoutSSLWithAUEncDec() Api :" + apiName + ": responseCode ::" + connection.getResponseCode(), logName, "ApiHandler", null, Logger.CRITICAL, groupId);
			}
			else
			{
				is = connection.getInputStream();
			}

			BufferedReader rd = new BufferedReader(new InputStreamReader(is));
			String line;
			
			Logger.log("Api Request response stream starts :"+apiName+":", this.logName, "ApiHandler", null, Logger.INFO, groupId);
			while((line = rd.readLine()) != null)
			{
				response.append(line);
				response.append('\n');
			}
			
			if("DELETE".equals(reqMethod) || "PUT".equals(reqMethod))
			{
				response.append(""+connection.getResponseCode());
			}
			
			Logger.log("excuteApiRequestHttpWithoutSSLWithAUEncDec Api :"+apiName+": Response ::"+response+"::", this.logName, "ApiHandler", null, Logger.INFO, groupId);
			
			if(null != response && !"".equals(response.toString()))
			{
				String endRes = response.toString();
				String decRequestBody = "";
				response = new StringBuffer();
				
				//decrypt request data
				try
				{
					decRequestBody = auBankServObj.decrypt(keyString, endRes.trim(), groupId);
					
					Logger.log("excuteApiRequestHttpWithoutSSLWithAUEncDec Api :"+apiName+": decRequestBody ::"+decRequestBody+"::", this.logName, "ApiHandler", null, Logger.INFO, groupId);
					
					if(!"".equals(decRequestBody))
						response.append(decRequestBody);
					
					Logger.log("excuteApiRequestHttpWithoutSSLWithAUEncDec Api :"+apiName+": in dec response ::"+response+"::", this.logName, "ApiHandler", null, Logger.INFO, groupId);
				} 
				catch(Throwable t)
				{	
					Logger.log("4003 Error in decrypting data ", logName, "ApiHandler", t, Logger.CRITICAL, groupId);
				}
			}
			
			try
			{
				if(rd != null)
					rd.close();
			}
			catch(Throwable t)
			{
				Logger.log("ERROR while closing buffer Reader:", this.logName, "ApiHandler", t, Logger.CRITICAL, groupId);
			}
		}
		catch(Throwable t)
		{
			Logger.log("ERROR while executing Api call:", this.logName, "ApiHandler", t, Logger.CRITICAL, groupId);
			this.responseType = "E";
			setErrorDesc("Exception :" + t.getMessage());
		}
		finally
		{
			if(connection != null)
				connection.disconnect();
		}

		return response.toString();
	}

	//need to change code for bypass
	private String excuteApiRequestHttpsByPass() 
	{
		StringBuffer response = new StringBuffer();
		Logger.log("excuteApiRequestHttpsByPass : Api call started", this.logName, "ApiHandler", null, Logger.INFO, groupId);
		this.responseType = "S";
		
		//HttpsURLConnection connection = null;
		HttpURLConnection connection = null;
		URL url;
		try
		{
			//in this case we need to url encode requestBody
			if("GET".equals(reqMethod))
			{
				//url = new URL(null,apiUrl+requestBody,new sun.net.www.protocol.https.Handler());
				url = new URL(apiUrl+requestBody);
			}
			else
			{
				//in this case we need to url encode requestBody
				if(postQueryParamFlag)
				{
					//url = new URL(null,apiUrl+requestBody,new sun.net.www.protocol.https.Handler());
					url = new URL(apiUrl+requestBody);
				}
				else
				{
					//url = new URL(null,apiUrl,new sun.net.www.protocol.https.Handler());
					url = new URL(apiUrl);
				}
			}

			//connection = (HttpsURLConnection)url.openConnection();
			connection = (HttpURLConnection)url.openConnection();
			connection.setRequestMethod(reqMethod);
			
			if(null != reqPropertyMap && reqPropertyMap.size() > 0)
			{
				for(Map.Entry<String, String> m: reqPropertyMap.entrySet())
				{
					connection.setRequestProperty(m.getKey(), m.getValue());
				}
			}
						
			if(connectionTimeOut > 0) {
				connection.setConnectTimeout(connectionTimeOut);
			}
			if(readTimeOut > 0) {
				connection.setReadTimeout(readTimeOut);
			}
			
			if(("POST".equals(reqMethod) || "PUT".equals(reqMethod)|| "PATCH".equals(reqMethod)) && (!postQueryParamFlag || outputStreamRequired))
			{
				connection.setDoOutput(true);
				connection.setRequestMethod(reqMethod);

				DataOutputStream wr = new DataOutputStream(connection.getOutputStream());

				wr.writeBytes(requestBody);
				wr.flush();
				wr.close();
			}
			
			//Get Response
			//need to check wheter we get error stream in case of connection timeout
			Logger.log("excuteApiRequestHttpsByPass() Api :" + apiName + ": responseCode ::" + connection.getResponseCode(), logName, "ApiHandler", null, Logger.DEBUG, groupId);

			InputStream is = null;
			if (connection.getResponseCode() >= 400)
			{
				is = connection.getErrorStream();
				this.responseType = "E";
				Logger.log("excuteApiRequestHttpsByPass() Api :" + apiName + ": responseCode ::" + connection.getResponseCode(), logName, "ApiHandler", null, Logger.CRITICAL, groupId);
			}
			else
			{
				is = connection.getInputStream();
			}
			setConnectivityCode(String.valueOf(connection.getResponseCode()));
			Logger.log("Api Request connection response Code "+ getConnectivityCode()+ "  connection code :: "+connection.getResponseCode(), this.logName, "ApiHandler", null, Logger.INFO, groupId);

			BufferedReader rd = new BufferedReader(new InputStreamReader(is));
			String line;
			
			Logger.log("Api Request response stream starts ", this.logName, "ApiHandler", null, Logger.INFO, groupId);
			while((line = rd.readLine()) != null)
			{
				response.append(line);
				response.append('\n');
			}
			
			if("DELETE".equals(reqMethod) || "PUT".equals(reqMethod))
			{
				response.append(""+connection.getResponseCode());
			}
			
			Logger.log("excuteApiRequestHttpsByPass Api Response ::"+response+"::", this.logName, "ApiHandler", null, Logger.INFO, groupId);
			
			try
			{
				if(rd != null)
					rd.close();
			}
			catch(Throwable t)
			{
				Logger.log("ERROR while closing buffer Reader:", this.logName, "ApiHandler", t, Logger.CRITICAL, groupId);
			}
		}
		catch(Throwable t)
		{
			Logger.log("ERROR while executing Api call:", this.logName, "ApiHandler", t, Logger.CRITICAL, groupId);
			this.responseType = "E";
			setErrorDesc("Exception :" + t.getMessage());
		}
		finally
		{
			if(connection != null)
				connection.disconnect();
		}

		return response.toString();
	}

	private String excuteApiRequestHttps() 
	{
		StringBuffer response = new StringBuffer();
		Logger.log("excuteApiRequestHttps : Api call started", this.logName, "ApiHandler", null, Logger.INFO, groupId);
		this.responseType = "S";
		
		HttpsURLConnection connection = null;
		URL url;
		try
		{
			/*
			//in this case we need to url encode requestBody
			com.sun.net.ssl.internal.www.protocol.https.Handler handler = new com.sun.net.ssl.internal.www.protocol.https.Handler();
			if("GET".equals(reqMethod))
			{
				
				 url = new URL(null,apiUrl+requestBody,handler);
				//url = new URL(apiUrl+requestBody);
			}
			else
			{
				//in this case we need to url encode requestBody
				if(postQueryParamFlag)
				{
					url = new URL(null,apiUrl+requestBody,handler);
				}
				else
				{
					url = new URL(null,apiUrl,handler);
				}
			}
			*/
			 
			//in this case we need to url encode requestBody
			if ("GET".equals(reqMethod)) {
				url = new URL(null, apiUrl + requestBody);
			} else {
				// in this case we need to url encode requestBody
				if (postQueryParamFlag) {
					url = new URL(null, apiUrl + requestBody);
				} else {
					url = new URL(null, apiUrl);
				}
			}

			connection = (HttpsURLConnection)url.openConnection();

			System.setProperty("sun.net.http.retryPost", "false");
			
			connection.setRequestMethod(reqMethod);
			
			if(null != reqPropertyMap && reqPropertyMap.size() > 0)
			{
				for(Map.Entry<String, String> m: reqPropertyMap.entrySet())
				{
					connection.setRequestProperty(m.getKey(), m.getValue());
				}
			}
						
			if(connectionTimeOut > 0) {
				connection.setConnectTimeout(connectionTimeOut);
			}
			if(readTimeOut > 0) {
				connection.setReadTimeout(readTimeOut);
			}
			
			if(("POST".equals(reqMethod) || "PUT".equals(reqMethod)|| "PATCH".equals(reqMethod)) && (!postQueryParamFlag || outputStreamRequired))
			{
				connection.setDoOutput(true);
				connection.setRequestMethod(reqMethod);

				DataOutputStream wr = new DataOutputStream(connection.getOutputStream());

				wr.writeBytes(requestBody);
				wr.flush();
				wr.close();
			}
			
			//Get Response
			//need to check wheter we get error stream in case of connection timeout
			
			Logger.log("excuteApiRequestHttps() Api :" + apiName + ": responseCode ::" + connection.getResponseCode(), logName, "ApiHandler", null, Logger.DEBUG, groupId);

			InputStream is = null;
			if (connection.getResponseCode() >= 400)
			{
				is = connection.getErrorStream();
				this.responseType = "E";
				setErrorMsg(connection.getResponseCode()+"");
				Logger.log("excuteApiRequestHttps() Api :" + apiName + ": responseCode ::" + connection.getResponseCode(), logName, "ApiHandler", null, Logger.CRITICAL, groupId);
			}
			else
			{
				is = connection.getInputStream();
			}

			BufferedReader rd = new BufferedReader(new InputStreamReader(is));
			String line;
			
			Logger.log("Api Request response stream starts ", this.logName, "ApiHandler", null, Logger.INFO, groupId);
			while((line = rd.readLine()) != null)
			{
				response.append(line);
				response.append('\n');
			}
			
			if("DELETE".equals(reqMethod) || "PUT".equals(reqMethod))
			{
				response.append(""+connection.getResponseCode());
			}
			
			Logger.log("excuteApiRequestHttps Api Response ::"+response+"::", this.logName, "ApiHandler", null, Logger.INFO, groupId);
			
			try
			{
				if(rd != null)
					rd.close();
			}
			catch(Throwable t)
			{
				Logger.log("ERROR while closing buffer Reader:", this.logName, "ApiHandler", t, Logger.CRITICAL, groupId);
			}
		}
		catch(Throwable t)
		{
			Logger.log("ERROR while executing Api call:", this.logName, "ApiHandler", t, Logger.CRITICAL, groupId);
			this.responseType = "E";
			setErrorDesc(errorMsg + "~" + t.getMessage());
		}
		finally
		{
			if(connection != null)
				connection.disconnect();
		}

		return response.toString();
	}
	
	private String excuteApiRequestHttpsWithFullName() 
	{
		StringBuffer response = new StringBuffer();
		Logger.log(" excuteApiRequestHttpsWithFullName : Api call started", this.logName, "ApiHandler", null, Logger.INFO, groupId);
		this.responseType = "S";
		
		javax.net.ssl.HttpsURLConnection connection = null;
		URL url;
		try
		{
			/*
			//in this case we need to url encode requestBody
			com.sun.net.ssl.internal.www.protocol.https.Handler handler = new com.sun.net.ssl.internal.www.protocol.https.Handler();
			if("GET".equals(reqMethod))
			{
				
				 url = new URL(null,apiUrl+requestBody,handler);
				//url = new URL(apiUrl+requestBody);
			}
			else
			{
				//in this case we need to url encode requestBody
				if(postQueryParamFlag)
				{
					url = new URL(null,apiUrl+requestBody,handler);
				}
				else
				{
					url = new URL(null,apiUrl,handler);
				}
			}
			*/
			 
			//in this case we need to url encode requestBody
			if ("GET".equals(reqMethod)) {
				url = new URL(null, apiUrl + requestBody);
			} else {
				// in this case we need to url encode requestBody
				if (postQueryParamFlag) {
					url = new URL(null, apiUrl + requestBody);
				} else {
					url = new URL(null, apiUrl);
				}
			}

			connection = (javax.net.ssl.HttpsURLConnection)url.openConnection();
			
			connection.setRequestMethod(reqMethod);
			
			if(null != reqPropertyMap && reqPropertyMap.size() > 0)
			{
				for(Map.Entry<String, String> m: reqPropertyMap.entrySet())
				{
					connection.setRequestProperty(m.getKey(), m.getValue());
				}
			}
						
			if(connectionTimeOut > 0) {
				connection.setConnectTimeout(connectionTimeOut);
			}
			if(readTimeOut > 0) {
				connection.setReadTimeout(readTimeOut);
			}
			
			if(("POST".equals(reqMethod) || "PUT".equals(reqMethod)|| "PATCH".equals(reqMethod)) && (!postQueryParamFlag || outputStreamRequired))
			{
				connection.setDoOutput(true);
				connection.setRequestMethod(reqMethod);

				DataOutputStream wr = new DataOutputStream(connection.getOutputStream());

				wr.writeBytes(requestBody);
				wr.flush();
				wr.close();
			}
			
			//Get Response
			//need to check wheter we get error stream in case of connection timeout
			Logger.log("excuteApiRequestHttpsWithFullName() Api :" + apiName + ": responseCode ::" + connection.getResponseCode(), logName, "ApiHandler", null, Logger.DEBUG, groupId);

			InputStream is = null;
			if (connection.getResponseCode() >= 400)
			{
				is = connection.getErrorStream();
				this.responseType = "E";
				setErrorMsg(connection.getResponseCode()+"");
				Logger.log("excuteApiRequestHttpsWithFullName() Api :" + apiName + ": responseCode ::" + connection.getResponseCode(), logName, "ApiHandler", null, Logger.CRITICAL, groupId);
			}
			else
			{
				is = connection.getInputStream();
			}

			BufferedReader rd = new BufferedReader(new InputStreamReader(is));
			String line;
			
			Logger.log(" excuteApiRequestHttpsWithFullName Api Request response stream starts ", this.logName, "ApiHandler", null, Logger.INFO, groupId);
			while((line = rd.readLine()) != null)
			{
				response.append(line);
				response.append('\n');
			}
			
			if("DELETE".equals(reqMethod) || "PUT".equals(reqMethod))
			{
				response.append(""+connection.getResponseCode());
			}
			
			Logger.log(" excuteApiRequestHttpsWithFullName Api Response ::"+response+"::", this.logName, "ApiHandler", null, Logger.INFO, groupId);
			
			try
			{
				if(rd != null)
					rd.close();
			}
			catch(Throwable t)
			{
				Logger.log("ERROR while closing buffer Reader:", this.logName, "ApiHandler", t, Logger.CRITICAL, groupId);
			}
		}
		catch(Throwable t)
		{
			Logger.log("ERROR while executing Api call:", this.logName, "ApiHandler", t, Logger.CRITICAL, groupId);
			this.responseType = "E";
			setErrorDesc(errorMsg + "~" + t.getMessage());
		}
		finally
		{
			if(connection != null)
				connection.disconnect();
		}

		return response.toString();
	}

	private String excuteApiRequestHttp() 
	{
		StringBuffer response = new StringBuffer();
		Logger.log("excuteApiRequestHttp : Api call started :"+apiName+":", this.logName, "ApiHandler", null, Logger.INFO, groupId);
		this.responseType = "S";
		
		HttpURLConnection connection = null;
		URL url;
		try
		{
			//in this case we need to url encode requestBody
			if("GET".equals(reqMethod))
			{
				url = new URL(apiUrl+requestBody);
			}
			else
			{
				//in this case we need to url encode requestBody
				if(postQueryParamFlag)
				{
					url = new URL(apiUrl+requestBody);
				}
				else
				{
					url = new URL(apiUrl);
				}
			}

			connection = (HttpURLConnection)url.openConnection();
			connection.setRequestMethod(reqMethod);
			
			System.setProperty("sun.net.http.retryPost", "false");
			
			if(null != reqPropertyMap && reqPropertyMap.size() > 0)
			{
				for(Map.Entry<String, String> m: reqPropertyMap.entrySet())
				{
					connection.setRequestProperty(m.getKey(), m.getValue());
				}
			}
						
			if(connectionTimeOut > 0) {
				connection.setConnectTimeout(connectionTimeOut);
			}
			if(readTimeOut > 0) {
				connection.setReadTimeout(readTimeOut);
			}
			
			if(("POST".equals(reqMethod) || "PUT".equals(reqMethod)|| "PATCH".equals(reqMethod)) && (!postQueryParamFlag || outputStreamRequired))
			{
				connection.setDoOutput(true);
				connection.setRequestMethod(reqMethod);

				DataOutputStream wr = new DataOutputStream(connection.getOutputStream());

				wr.writeBytes(requestBody);
				wr.flush();
				wr.close();
			}
			
			//Get Response
			//need to check wheter we get error stream in case of connection timeout
			Logger.log("excuteApiRequestHttp() Api :" + apiName + ": responseCode ::" + connection.getResponseCode(), logName, "ApiHandler", null, Logger.DEBUG, groupId);

			InputStream is = null;
			if (connection.getResponseCode() >= 400)
			{
				is = connection.getErrorStream();
				this.responseType = "E";
				Logger.log("excuteApiRequestHttp() Api :" + apiName + ": responseCode ::" + connection.getResponseCode(), logName, "ApiHandler", null, Logger.CRITICAL, groupId);
			}
			else
			{
				is = connection.getInputStream();
			}

			BufferedReader rd = new BufferedReader(new InputStreamReader(is));
			String line;
			
			Logger.log("Api Request response stream starts ", this.logName, "ApiHandler", null, Logger.INFO, groupId);
			while((line = rd.readLine()) != null)
			{
				response.append(line);
				response.append('\n');
			}
			
			if("DELETE".equals(reqMethod) || "PUT".equals(reqMethod))
			{
				response.append(""+connection.getResponseCode());
			}
			
			Logger.log("excuteApiRequestHttp Api :"+apiName+": Response ::"+response+"::", this.logName, "ApiHandler", null, Logger.INFO, groupId);
			
			try
			{
				if(rd != null)
					rd.close();
			}
			catch(Throwable t)
			{
				Logger.log("ERROR while closing buffer Reader:", this.logName, "ApiHandler", t, Logger.CRITICAL, groupId);
			}
		}
		catch(Throwable t)
		{
			Logger.log("ERROR while executing Api call:", this.logName, "ApiHandler", t, Logger.CRITICAL, groupId);
			this.responseType = "E";
			this.responseStr = "Exception :"+t.getMessage();
		}
		finally
		{
			if(connection != null)
				connection.disconnect();
		}

		return response.toString();
	}
	
	private String excuteApiRequestHttpWithoutSSL() 
	{
		try
	    {
            TrustManager[] trustAllCerts = new TrustManager[] { new javax.net.ssl.X509ExtendedTrustManager() {
            @Override
            public java.security.cert.X509Certificate[] getAcceptedIssuers() {
                return null;
            }

            @Override
            public void checkClientTrusted(java.security.cert.X509Certificate[] certs, String authType) {
            }

            @Override
            public void checkServerTrusted(java.security.cert.X509Certificate[] certs, String authType) {
            }

            @Override
            public void checkClientTrusted(java.security.cert.X509Certificate[] xcs, String string, Socket socket) throws CertificateException {
            }

            @Override
            public void checkServerTrusted(java.security.cert.X509Certificate[] xcs, String string, Socket socket) throws CertificateException {
            }

            @Override
            public void checkClientTrusted(java.security.cert.X509Certificate[] xcs, String string, SSLEngine ssle) throws CertificateException {
            }

            @Override
            public void checkServerTrusted(java.security.cert.X509Certificate[] xcs, String string, SSLEngine ssle) throws CertificateException {
            }
	        } };
	        SSLContext sc = SSLContext.getInstance("SSL");
	
	        sc.init(null, trustAllCerts, new java.security.SecureRandom());
	
			HttpsURLConnection.setDefaultSSLSocketFactory(sc.getSocketFactory());
	
	        // Create all-trusting host name verifier
	        HostnameVerifier allHostsValid = new HostnameVerifier() {
	            public boolean verify(String hostname, SSLSession session) {
	                return true;
	            }
	        };
	
			HttpsURLConnection.setDefaultHostnameVerifier(allHostsValid);
	    }
		catch(Exception ex)
		{
			Logger.log("ERROR while ssl certificate executing Api call: ", this.logName, "ApiHandler", ex, Logger.CRITICAL, groupId);
		}	
		
		StringBuffer response = new StringBuffer();
		Logger.log("excuteApiRequestHttpWithoutSSL : Api call started for :"+apiName+":", this.logName, "ApiHandler", null, Logger.INFO, groupId);
		this.responseType = "S";
		
		HttpURLConnection connection = null;
		URL url;
		try
		{
			//in this case we need to url encode requestBody
			if("GET".equals(reqMethod))
			{
				url = new URL(apiUrl+requestBody);
			}
			else
			{
				//in this case we need to url encode requestBody
				if(postQueryParamFlag)
				{
					url = new URL(apiUrl+requestBody);
				}
				else
				{
					url = new URL(apiUrl);
				}
			}
			
			Logger.log("excuteApiRequestHttpWithoutSSL : final URL :"+url.toString()+":", this.logName, "ApiHandler", null, Logger.INFO, groupId);

			connection = (HttpURLConnection)url.openConnection();
			connection.setRequestMethod(reqMethod);

			System.setProperty("sun.net.http.retryPost", "false");
			
			if(null != reqPropertyMap && reqPropertyMap.size() > 0)
			{
				for(Map.Entry<String, String> m: reqPropertyMap.entrySet())
				{
					connection.setRequestProperty(m.getKey(), m.getValue());
				}
			}
						
			if(connectionTimeOut > 0) {
				connection.setConnectTimeout(connectionTimeOut);
			}
			if(readTimeOut > 0) {
				connection.setReadTimeout(readTimeOut);
			}
			
			Logger.log("excuteApiRequestHttpWithoutSSL : postQueryParamFlagL :"+postQueryParamFlag+ " outputStreamRequired :"+outputStreamRequired + " reqMethod :"+reqMethod, this.logName, "ApiHandler", null, Logger.INFO, groupId);
			
			if(("POST".equals(reqMethod) || "PUT".equals(reqMethod) || "DELETE".equals(reqMethod) || "PATCH".equals(reqMethod)) && (!postQueryParamFlag || outputStreamRequired))
			{
				Logger.log("excuteApiRequestHttpWithoutSSL : inside POST Code", this.logName, "ApiHandler", null, Logger.INFO, groupId);

				connection.setDoOutput(true);

				if("PATCH".equals(reqMethod))
				{
					connection.setRequestMethod("POST");
					connection.setRequestProperty("X-HTTP-Method-Override", "PATCH");
				}
				else
				{
					connection.setRequestMethod(reqMethod);
				}

				DataOutputStream wr = new DataOutputStream(connection.getOutputStream());

				wr.writeBytes(requestBody);
				wr.flush();
				wr.close();
			}
			
			//Get Response
			//need to check wheter we get error stream in case of connection timeout
			Logger.log("excuteApiRequestHttpWithoutSSL() Api :" + apiName + ": responseCode ::" + connection.getResponseCode(), logName, "ApiHandler", null, Logger.DEBUG, groupId);

			InputStream is = null;
			if (connection.getResponseCode() >= 400)
			{
				is = connection.getErrorStream();
				this.responseType = "E";
				Logger.log("excuteApiRequestHttpWithoutSSL() Api :" + apiName + ": responseCode ::" + connection.getResponseCode(), logName, "ApiHandler", null, Logger.CRITICAL, groupId);
			}
			else
			{
				is = connection.getInputStream();
				
				String encoding = connection.getContentEncoding();
	            if ("gzip".equalsIgnoreCase(encoding)) 
	                is = new GZIPInputStream(is);
			}

			BufferedReader rd = new BufferedReader(new InputStreamReader(is));
			String line;
			
			Logger.log("Api Request response stream starts :"+apiName+":", this.logName, "ApiHandler", null, Logger.INFO, groupId);
			while((line = rd.readLine()) != null)
			{
				response.append(line);
				response.append('\n');
			}
			
			if("DELETE".equals(reqMethod) || "PUT".equals(reqMethod))
			{
				response.append(""+connection.getResponseCode());
			}
			
			Logger.log("excuteApiRequestHttpWithoutSSL Api :"+apiName+": Response ::"+response+"::", this.logName, "ApiHandler", null, Logger.INFO, groupId);
			
			if(null != cookie && "true".equalsIgnoreCase(cookie.get(0) == null ? "" : cookie.get(0)))
			{
				setCookie(null);
				
				List<String> cookiesHeader				= null;
				Map<String, List<String>> headerFields	= null;
				
				if(null != connection.getHeaderFields())
				{
					headerFields	= connection.getHeaderFields();
					cookiesHeader	= headerFields.get("set-cookie");
				}
				
				if(null != cookiesHeader)
					setCookie(cookiesHeader); //set cookie header
			}
			
			try
			{
				if(rd != null)
					rd.close();
			}
			catch(Throwable t)
			{
				Logger.log("ERROR while closing buffer Reader:", this.logName, "ApiHandler", t, Logger.CRITICAL, groupId);
			}
		}
		catch(Throwable t)
		{
			Logger.log("ERROR while executing Api call:", this.logName, "ApiHandler", t, Logger.CRITICAL, groupId);
			this.responseType = "E";
			setErrorDesc("Exception :" + t.getMessage());
		}
		finally
		{
			if(connection != null)
				connection.disconnect();
		}

		return response.toString();
	}
	
	private String excuteApiRequestHttpWithoutSSLGzip() 
	{
		Logger.log("excuteApiRequestHttpWithoutSSLGzip : Api call started for :"+apiName+":", this.logName, "ApiHandler", null, Logger.INFO, groupId);
		this.responseType = "S";
		
		StringBuilder response = new StringBuilder();
		HttpURLConnection connection =null;
		URL url;

		try
		{
			//in this case we need to url encode requestBody
			if("GET".equals(reqMethod))
			{
				url = new URL(apiUrl+requestBody);
			}
			else
			{
				//in this case we need to url encode requestBody
				if(postQueryParamFlag)
				{
					url = new URL(apiUrl+requestBody);
				}
				else
				{
					url = new URL(apiUrl);
				}
			}
			
			Logger.log("excuteApiRequestHttpWithoutSSLGzip : final URL :"+url.toString()+":", this.logName, "ApiHandler", null, Logger.INFO, groupId);

			connection = (HttpURLConnection) url.openConnection();
			
			if (connection instanceof HttpsURLConnection) 
			{
	                TrustManager[] trustAllCerts = new TrustManager[]{
	                    new X509TrustManager() {
	                        public java.security.cert.X509Certificate[] getAcceptedIssuers() { return null; }
	                        public void checkClientTrusted(java.security.cert.X509Certificate[] certs, String authType) {}
	                        public void checkServerTrusted(java.security.cert.X509Certificate[] certs, String authType) {}
	                    }
	                };
			}
			
			connection.setRequestMethod(reqMethod);
			
			if(null != reqPropertyMap && reqPropertyMap.size() > 0)
			{
				for(Map.Entry<String, String> m: reqPropertyMap.entrySet())
				{
					connection.setRequestProperty(m.getKey(), m.getValue());
				}
			}
						
			if(connectionTimeOut > 0) {
				connection.setConnectTimeout(connectionTimeOut);
			}
			if(readTimeOut > 0) {
				connection.setReadTimeout(readTimeOut);
			}
			
			Logger.log("excuteApiRequestHttpWithoutSSLGzip : postQueryParamFlagL :"+postQueryParamFlag+ " outputStreamRequired :"+outputStreamRequired + " reqMethod :"+reqMethod, this.logName, "ApiHandler", null, Logger.INFO, groupId);
			
			Logger.log("excuteApiRequestHttpWithoutSSLGzip :: request Header" , this.logName, "ApiHandler", null, Logger.INFO,groupId);
			Map<String, List<String>> requestHeaders = connection.getRequestProperties();
			for (Map.Entry<String, List<String>> entry : requestHeaders.entrySet()) {
				Logger.log("excuteApiRequestHttpWithoutSSLGzip :: "+entry.getKey() + ": " + String.join(", ", entry.getValue()) , this.logName, "ApiHandler", null, Logger.INFO,groupId);
			}
				
			if(("POST".equals(reqMethod) || "PUT".equals(reqMethod) || "DELETE".equals(reqMethod) || "PATCH".equals(reqMethod)) && (!postQueryParamFlag || outputStreamRequired))
			{
				Logger.log("excuteApiRequestHttpWithoutSSLGzip : inside POST Code", this.logName, "ApiHandler", null, Logger.INFO, groupId);

				connection.setDoOutput(true);

				connection.setRequestMethod(reqMethod);

				
				DataOutputStream wr = new DataOutputStream(connection.getOutputStream());

				wr.writeBytes(requestBody);
				wr.flush();
				wr.close();
				/*try (OutputStream os = connection.getOutputStream()) 
				{
	                byte[] input = requestBody.getBytes("utf-8");
	                os.write(input, 0, input.length);
	            }*/
			}
			
			//Get Response
			//need to check wheter we get error stream in case of connection timeout
			Logger.log("excuteApiRequestHttpWithoutSSLGzip() Api :" + apiName + ": responseCode ::" + connection.getResponseCode(), logName, "ApiHandler", null, Logger.DEBUG, groupId);

			InputStream is = null;
			
			if (connection.getResponseCode() >= 400)
			{
				is = connection.getErrorStream();
				this.responseType = "E";
				Logger.log("excuteApiRequestHttpWithoutSSLGzip() Api :" + apiName + ": responseCode ::" + connection.getResponseCode(), logName, "ApiHandler", null, Logger.CRITICAL, groupId);
			}
			else
			{
				is = connection.getInputStream();
				String encoding = connection.getContentEncoding();
	            if ("gzip".equalsIgnoreCase(encoding)) 
	                is = new GZIPInputStream(is);
			}
			
			Logger.log("excuteApiRequestHttpWithoutSSLGzip :: response Header" , this.logName, "ApiHandler", null, Logger.INFO,groupId);
			  Map<String, List<String>> responseHeaders = connection.getHeaderFields();
				for (Map.Entry<String, List<String>> entry : responseHeaders.entrySet()) {
					// Key can be null for the status line
					Logger.log("excuteApiRequestHttpWithoutSSLGzip :: "+entry.getKey() + ": " + String.join(", ", entry.getValue()) , this.logName, "ApiHandler", null, Logger.INFO,groupId);
				}
			
			Logger.log("excuteApiRequestHttpWithoutSSLGzip Api :"+apiName+": InputStream ::"+is+"::", this.logName, "ApiHandler", null, Logger.INFO, groupId);

			BufferedReader br = new BufferedReader(new InputStreamReader(is, "utf-8"));
            String line;
            
			Logger.log("excuteApiRequestHttpWithoutSSLGzip Api :"+apiName+": BufferedReader ::"+br+"::", this.logName, "ApiHandler", null, Logger.INFO, groupId);

            while ((line = br.readLine()) != null) 
            {
    			Logger.log("excuteApiRequestHttpWithoutSSLGzip Api :"+apiName+": line ::"+line+"::", this.logName, "ApiHandler", null, Logger.INFO, groupId);

                response.append(line.trim());
            }
			
			if("DELETE".equals(reqMethod) || "PUT".equals(reqMethod))
			{
				response.append(""+connection.getResponseCode());
			}
			
			Logger.log("excuteApiRequestHttpWithoutSSLGzip Api :"+apiName+": Response ::"+response+"::", this.logName, "ApiHandler", null, Logger.INFO, groupId);
			
			/*if(null != cookie && "true".equalsIgnoreCase(cookie.get(0) == null ? "" : cookie.get(0)))
			{
				setCookie(null);
				
				List<String> cookiesHeader				= null;
				Map<String, List<String>> headerFields	= null;
				
				if(null != connection.getHeaderFields())
				{
					headerFields	= connection.getHeaderFields();
					cookiesHeader	= headerFields.get("set-cookie");
				}
				
				if(null != cookiesHeader)
					setCookie(cookiesHeader); //set cookie header
			}*/
			
			try
			{
				if(br != null)
					br.close();
			}
			catch(Throwable t)
			{
				Logger.log("ERROR while closing buffer Reader:", this.logName, "ApiHandler", t, Logger.CRITICAL, groupId);
			}
		}
		catch(Throwable t)
		{
			Logger.log("ERROR while executing Api call:", this.logName, "ApiHandler", t, Logger.CRITICAL, groupId);
			this.responseType = "E";
			setErrorDesc("Exception :" + t.getMessage());
		}
		finally
		{
			if(connection != null)
				connection.disconnect();
		}

		return response.toString();
	}
	
	private String retryApi() 
	{
		ArrayList repostData = new ArrayList();
		IntegrationsController intgcntl = new IntegrationsController();

		int MAX_RETRIES = 3;
		long RETRY_DELAY_MS = 1000;

		try 
		{
			repostData = intgcntl.getIntegrationRepostData(groupId);
			
			if(null != repostData && repostData.size() > 0)
			{
				String [] temp = (String []) repostData.get(0);
				
				MAX_RETRIES = Integer.valueOf(temp[0] == null ? "" : temp[0]);
				RETRY_DELAY_MS = Long.valueOf(temp[1] == null ? "" : temp[1]);
			}
		}
		catch(Throwable t)
		{
			Logger.log("ERROR while executing getIntegrationRepostData Api call:", this.logName, "ApiHandler", t, Logger.CRITICAL, groupId);
			this.responseType = "E";
			setErrorDesc("Exception :" + t.getMessage());
		}
		
		int attempts = 0;

		while (attempts < MAX_RETRIES) 
		{
			try 
			{
				// Replace with actual integration logic
				String apiResp = "";
				
				if("HTTP_BYPASS_SSL_PROXY_RETRY".equalsIgnoreCase(connectionType))
					apiResp = new APIHandlerSupport().excuteApiRequestHttpWithoutSSLProxy(this);
				else
					apiResp = excuteApiRequestHttpWithoutSSLWithEncDecRetry();
				
				Logger.log("retryApi apiResp :" + apiResp, this.logName, "ApiHandler", null, Logger.CRITICAL, groupId);
				
				return apiResp; // success
			} 
			catch (Throwable e) 
			{
				attempts++;
				
				Logger.log("Attempt " + attempts + " failed: " + e.getMessage(), this.logName, "ApiHandler", e, Logger.CRITICAL, groupId);
				
				if (attempts >= MAX_RETRIES) 
				{
					throw new RuntimeException("All retry attempts failed", e);
				}

				try 
				{
					Thread.sleep(RETRY_DELAY_MS);
				} 
				catch (InterruptedException ie) 
				{
					Thread.currentThread().interrupt();
					throw new RuntimeException("Retry interrupted", ie);
				}
			}
		}

		return null; // Shouldn't reach here
	}
	
	private String excuteApiRequestHttpWithoutSSLWithEncDecRetry() throws Throwable
	{
		try
	    {
            TrustManager[] trustAllCerts = new TrustManager[] { new javax.net.ssl.X509ExtendedTrustManager() {
            @Override
            public java.security.cert.X509Certificate[] getAcceptedIssuers() {
                return null;
            }

            @Override
            public void checkClientTrusted(java.security.cert.X509Certificate[] certs, String authType) {
            }

            @Override
            public void checkServerTrusted(java.security.cert.X509Certificate[] certs, String authType) {
            }

            @Override
            public void checkClientTrusted(java.security.cert.X509Certificate[] xcs, String string, Socket socket) throws CertificateException {
            }

            @Override
            public void checkServerTrusted(java.security.cert.X509Certificate[] xcs, String string, Socket socket) throws CertificateException {
            }

            @Override
            public void checkClientTrusted(java.security.cert.X509Certificate[] xcs, String string, SSLEngine ssle) throws CertificateException {
            }

            @Override
            public void checkServerTrusted(java.security.cert.X509Certificate[] xcs, String string, SSLEngine ssle) throws CertificateException {
            }
	        } };
	        SSLContext sc = SSLContext.getInstance("SSL");
	
	        sc.init(null, trustAllCerts, new java.security.SecureRandom());
	
			HttpsURLConnection.setDefaultSSLSocketFactory(sc.getSocketFactory());
	
	        // Create all-trusting host name verifier
	        HostnameVerifier allHostsValid = new HostnameVerifier() {
	            public boolean verify(String hostname, SSLSession session) {
	                return true;
	            }
	        };
	
			HttpsURLConnection.setDefaultHostnameVerifier(allHostsValid);
	    }
		catch(Exception ex)
		{
			Logger.log("ERROR while ssl certificate executing Api excuteApiRequestHttpWithoutSSLWithEncDecRetry call: ", this.logName, "ApiHandler", ex, Logger.CRITICAL, groupId);
		}	
		
		StringBuffer response = new StringBuffer();
		Logger.log("excuteApiRequestHttpWithoutSSLWithEncDecRetry : Api call started for :"+apiName+":", this.logName, "ApiHandler", null, Logger.INFO, groupId);
		this.responseType = "S";
		
		HttpURLConnection connection = null;
		URL url;
		try
		{
			String viaKey = EnvProperties.getPropertyValue("VIA_AES_ENC_DEC_KEY_"+groupId) == null ? "" : EnvProperties.getPropertyValue("VIA_AES_ENC_DEC_KEY_"+groupId);
			String KeyStringDecoded = "";
			String apiRequestBody = (requestBody == null ? "" : requestBody).trim();
			String apiUrl1 = (apiUrl == null ? "" : apiUrl).trim();
			
			//for testing
			HashMap<String,String> propMap = new HashMap<>();
			ViAmericaIntegrations viaQryCntrl = new ViAmericaIntegrations();
			try
			{
				propMap = viaQryCntrl.getApiPropDetails("C2R", "TRANSACTION");
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getApiPropDetails() : ",this.logName, "ApiHandler", t, Logger.CRITICAL, groupId);
			}
							
			if(null != propMap && propMap.size() > 0)
			{
				apiUrl1	= propMap.get("apiUrl1") == null ? "" : propMap.get("apiUrl1");
			}
			
			Logger.log("plain text excuteApiRequestHttpWithoutSSLWithEncDecRetry :"+apiName+":" + " :: apiRequestBody :: " + apiRequestBody + "\n apiUrl1 : " + apiUrl1, this.logName, "ApiHandler", null, Logger.INFO, groupId);
			
			if(!"".equals(viaKey == null ? "" : viaKey))
			{
				//generate IV
				SecureRandom randomGenerator = new SecureRandom();
				byte[] randomBytes = new byte[16];
				randomGenerator.nextBytes(randomBytes);
				String randomString = new BigInteger(1, randomBytes).toString(16);
				randomString = randomString.substring(0,16);
	
				//base64 decode Key
				
				byte[] keydecoded = Base64.getDecoder().decode(viaKey);   
				KeyStringDecoded = new String(keydecoded, StandardCharsets.UTF_8);
				
				//encrypt request using viamericas algorithm
				String encRequestBody = "";
				
				if("POST".equals(reqMethod) && "".equals(apiRequestBody == null ? "" : apiRequestBody))
					apiRequestBody = "{}";
	
				Logger.log("apiRequestBody : " + apiRequestBody + " :: for api : " + apiName+":", this.logName, "ApiHandler", null, Logger.INFO, groupId);
				
				if(null != apiRequestBody && !"".equals(apiRequestBody))
				{
					try
					{
						encRequestBody = viaEncrypt(apiRequestBody, randomString, KeyStringDecoded, groupId);
					}
					catch(Exception e)
					{
						Logger.log("Error in calling viaEncrypt", this.logName, "ApiHandler", e, Logger.CRITICAL);
					}
				}
				
				Logger.log("excuteApiRequestHttpWithoutSSLWithEncDecRetry encryptes string : " + encRequestBody + " :: randomString : " + randomString + " :: for api : " + apiName+":", this.logName, "ApiHandler", null, Logger.INFO, groupId);
				
				if(!"".equals(encRequestBody))
				{
					String randomStringB64 = Base64.getEncoder().encodeToString(randomString.getBytes());
	
					JSONObject viaEncryptedReqObj = new JSONObject();
	
					viaEncryptedReqObj.put("iv", randomStringB64);
					viaEncryptedReqObj.put("ciphertext", encRequestBody);
	
					apiRequestBody = viaEncryptedReqObj.toString();
					
					Logger.log("encrypted excuteApiRequestHttpWithoutSSLWithEncDecRetry :"+apiName+":" + " :: apiRequestBody :: " + apiRequestBody, this.logName, "ApiHandler", null, Logger.INFO, groupId);
				}
			}
			
			//in this case we need to url encode requestBody
			if("GET".equals(reqMethod))
			{
				url = new URL(apiUrl1+apiRequestBody);
			}
			else
			{
				//in this case we need to url encode requestBody
				if(postQueryParamFlag)
				{
					url = new URL(apiUrl1+apiRequestBody);
				}
				else
				{
					url = new URL(apiUrl1);
				}
			}

			connection = (HttpURLConnection)url.openConnection();
			connection.setRequestMethod(reqMethod);
			
			Logger.log("excuteApiRequestHttpWithoutSSLWithEncDecRetry : " + apiName + ":" + " :: reqPropertyMap :: " + reqPropertyMap + "\n connectionTimeOut : " + connectionTimeOut + " :: readTimeOut :: " + readTimeOut + " :: reqMethod :: " + reqMethod, this.logName, "ApiHandler", null, Logger.INFO, groupId);
				
			if(null != reqPropertyMap && reqPropertyMap.size() > 0)
			{
				for(Map.Entry<String, String> m: reqPropertyMap.entrySet())
				{
					connection.setRequestProperty(m.getKey(), m.getValue());
				}
			}
						
			if(connectionTimeOut > 0) {
				connection.setConnectTimeout(connectionTimeOut);
			}
			if(readTimeOut > 0) {
				connection.setReadTimeout(readTimeOut);
			}
			
			if(("POST".equals(reqMethod) || "PUT".equals(reqMethod)|| "PATCH".equals(reqMethod)) && (!postQueryParamFlag || outputStreamRequired))
			{
				connection.setDoOutput(true);
				connection.setRequestMethod(reqMethod);

				DataOutputStream wr = new DataOutputStream(connection.getOutputStream());

				wr.writeBytes(apiRequestBody);
				wr.flush();
				wr.close();
			}
			
			//Get Response
			//need to check wheter we get error stream in case of connection timeout
			Logger.log("excuteApiRequestHttpWithoutSSLWithEncDecRetry() Api :" + apiName + ": responseCode ::" + connection.getResponseCode(), logName, "ApiHandler", null, Logger.DEBUG, groupId);

			InputStream is = null;
			if (connection.getResponseCode() >= 400)
			{
				is = connection.getErrorStream();
				this.responseType = "E";
				Logger.log("excuteApiRequestHttpWithoutSSLWithEncDecRetry() Api :" + apiName + ": responseCode ::" + connection.getResponseCode(), logName, "ApiHandler", null, Logger.CRITICAL, groupId);

				throw new Throwable(""+connection.getResponseCode());
			}
			else
			{
				is = connection.getInputStream();
			}

			BufferedReader rd = new BufferedReader(new InputStreamReader(is));
			String line;
			
			Logger.log("Api Request response stream starts :"+apiName+":", this.logName, "ApiHandler", null, Logger.INFO, groupId);
			while((line = rd.readLine()) != null)
			{
				response.append(line);
				response.append('\n');
			}
			
			if("DELETE".equals(reqMethod) || "PUT".equals(reqMethod))
			{
				response.append(""+connection.getResponseCode());
			}
			
			Logger.log("excuteApiRequestHttpWithoutSSLWithEncDecRetry Api :"+apiName+": Response ::"+response+"::", this.logName, "ApiHandler", null, Logger.INFO, groupId);
			
			//decrypt response using viamericas algorithm
			if(!"".equals(response) && response.toString().indexOf("iv") > -1)
			{
				try
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					
					Map tempRespMap = new HashMap();
					ArrayList reqData = new ArrayList();
					reqData.add(response.toString());
					
					tempRespMap = trjsonp.readJSONRequestData(reqData);

					String cipherText	= (String)tempRespMap.get("ciphertext") == null ? "" : (String)tempRespMap.get("ciphertext");
					String base64IV		= (String)tempRespMap.get("iv") 		== null ? "" : (String)tempRespMap.get("iv");
					byte[] ivBytes 		= Base64.getDecoder().decode(base64IV);
					
					Logger.log("excuteApiRequestHttpWithoutSSLWithEncDecRetry Api :"+apiName+": cipherText ::"+cipherText+":: base64IV : " + base64IV, this.logName, "ApiHandler", null, Logger.INFO, groupId);
					
					String decryptString = viaDecrypt(cipherText, ivBytes, KeyStringDecoded,groupId);

					Logger.log("excuteApiRequestHttpWithoutSSLWithEncDecRetry Api :"+apiName+": decryptString ::"+decryptString, this.logName, "ApiHandler", null, Logger.INFO, groupId);
					
					if(!"".equals(decryptString))
					{						
						decryptString = decryptString.replace("\\\"", "\"");		
						decryptString = decryptString.replaceAll("\\\\", "");
						decryptString = decryptString.replaceAll("\"\\{", "{");
						decryptString = decryptString.replaceAll("\\}\"", "}");	 
						response = new StringBuffer();
						response.append(decryptString);
					}
				}
				catch(Exception e)
				{
					Logger.log("Error in calling viaDecrypt", this.logName, "ApiHandler", e, Logger.CRITICAL);

					throw new Throwable(e);
				}
			}
			
			if(null != cookie && "true".equalsIgnoreCase(cookie.get(0) == null ? "" : cookie.get(0)))
			{
				setCookie(null);
				
				List<String> cookiesHeader				= null;
				Map<String, List<String>> headerFields	= null;
				
				if(null != connection.getHeaderFields())
				{
					headerFields	= connection.getHeaderFields();
					cookiesHeader	= headerFields.get("set-cookie");
				}
				
				if(null != cookiesHeader)
					setCookie(cookiesHeader); //set cookie header
			}
			
			try
			{
				if(rd != null)
					rd.close();
			}
			catch(Throwable t)
			{
				Logger.log("ERROR while closing buffer Reader:", this.logName, "ApiHandler", t, Logger.CRITICAL, groupId);
				throw new Throwable(t);
			}
		}
		catch(Throwable t)
		{
			Logger.log("ERROR while executing Api call:", this.logName, "ApiHandler", t, Logger.CRITICAL, groupId);
			this.responseType = "E";
			setErrorDesc("Exception :" + t.getMessage());
			throw new Throwable(t);
		}
		finally
		{
			if(connection != null)
				connection.disconnect();
		}

		String checkResponse = response.toString().replaceAll("\\s+", "").toUpperCase();
		
		Logger.log("excuteApiRequestHttpWithoutSSLWithEncDecRetry() Api :" + apiName + ": checkResponse ::" + checkResponse, logName, "ApiHandler", null, Logger.CRITICAL, groupId);
		
		if(checkResponse.indexOf("\"STATUS\":\"FAIL\"") > -1 || checkResponse.indexOf("\"MESSAGE\":\"UNAUTHORIZED\"") > -1 || checkResponse.indexOf("\"ERRORS\":[{\"MESSAGE\"") > -1 || checkResponse.indexOf("{\"ERROR_MESSAGE\":") > -1)
		{
			throw new Throwable(response.toString());
		}
		
		return response.toString();
	}
	
	public String setRequestBodyData()
	{
		requestBody = requestBody_Plain;
		if(null != requestBody && !"".equals(requestBody))
		{
			//Logger.log("reqParamCount :"+reqParamCount + "  reqValueList.size() : "+ reqValueList.size(), this.logName, "ApiHandler", null, Logger.INFO, groupId);
			
			if(this.reqParamCount != reqValueList.size())
			{
				Logger.log("reqParamCount and values list not matching Api :" + apiName + "reqParamCount :"+reqParamCount + "  reqValueList.size() : "+ reqValueList.size(), this.logName, "ApiHandler", null, Logger.CRITICAL, groupId);
				this.requestBody = "";
				setErrorMsg("InvalidParamCount");
				setErrorDesc("InvalidParamCount");
			}
			else
			{
				if(null != reqValueList && reqValueList.size() >0)
				{
					for(int i=0; i < reqValueList.size(); i++)
					{
						if(dataIndex == null || dataIndex.indexOf(","+i+",") > -1)
							requestBody = requestBody.replace("{"+i+"}", reqValueList.get(i));
						else
							requestBody = requestBody.replace("{"+i+"}", "");
					}
					
					Logger.log("requestBody :"+requestBody, this.logName, "ApiHandler", null, Logger.CONF, groupId);
				}
				else
				{
					Logger.log("Request Values not found", this.logName, "ApiHandler", null, Logger.INFO, groupId);
				}
			}
		}
		else
		{
			Logger.log("Empty Request Body", this.logName, "ApiHandler", null, Logger.INFO, groupId);
		}
		return requestBody;
	}

	public String setRequestBodyDataWithType()
	{
		requestBody = requestBody_Plain;
		if(null != requestBody && !"".equals(requestBody))
		{
			//Logger.log("*****requestType : "+requestType+" :: reqParamCount :"+reqParamCount + "  reqValueList.size() : "+ reqValueList.size()+"\nrequestBody :"+requestBody+"\nreqValueList :"+reqValueList, this.logName, "ApiHandler_new", null, Logger.INFO, groupId);
			
			if(this.reqParamCount != reqValueList.size())
			{
				Logger.log("reqParamCount and values list not matching Api :" + apiName + "reqParamCount :"+reqParamCount + "  reqValueList.size() : "+ reqValueList.size(), this.logName, "ApiHandler_new", null, Logger.CRITICAL, groupId);
				this.requestBody = "";
				setErrorMsg("InvalidParamCount");
				setErrorDesc("InvalidParamCount");
			}
			else
			{
				if(null != reqValueList && reqValueList.size() >0)
				{
					/*
					for(int i=0; i < reqValueList.size(); i++)
					{
						Logger.log("requestType : "+requestType+" :: reqValueList.get("+i+") :"+reqValueList.get(i) , this.logName, "ApiHandler_new", null, Logger.INFO, groupId);

						if(dataIndex == null || dataIndex.indexOf(","+i+",") > -1)
							requestBody = requestBody.replace("{"+i+"}", reqValueList.get(i));
						else
							requestBody = requestBody.replace("{"+i+"}", "");
					}
					*/
					
					for (int i = 0; i < reqValueList.size(); i++) { 
					    Logger.log("requestType : " + requestType + " :: reqValueList.get(" + i + ") :" + reqValueList.get(i),
					        this.logName, "ApiHandler_new", null, Logger.INFO, groupId);

					    // Ensure null values are treated as empty strings
					    String value = reqValueList.get(i) == null ? "" : reqValueList.get(i);

					    if (dataIndex == null || dataIndex.indexOf("," + i + ",") > -1) {
					        requestBody = requestBody.replace("{" + i + "}", value);
					    } else {
					        requestBody = requestBody.replace("{" + i + "}", "");
					    }
					}

					
					Logger.log("requestBody :"+requestBody, this.logName, "ApiHandler_new", null, Logger.CONF, groupId);
					if (requestType.equals("I") || requestType== null) {
						JSONObject jsonObject;
						try {
							jsonObject = new JSONObject(requestBody);
							 
							jsonObject.remove("directors");
							jsonObject.remove("shareHolders");
							jsonObject.remove("authorizedSignatories");
							requestBody =jsonObject.toString();
						} catch (JSONException e) {
					          Logger.log("Error in setRequestBodyDataWithType Json ", this.logName, "ApiHandler_new", e, Logger.CRITICAL, groupId);							 
						}
					}
			       
				}
				else
				{
					Logger.log("Request Values not found", this.logName, "ApiHandler_new", null, Logger.INFO, groupId);
				}
				
			}
		}
		else
		{
			Logger.log("In setRequestBodyDataWithType() Empty Request Body", this.logName, "ApiHandler", null, Logger.INFO, groupId);
		}
		return requestBody;
	}
	
	
	
	public String setFormUrlEncodedRequestBodyData(HashMap<String, String> urlEncodedBodyParamsMap)
	{
		Logger.log("urlEncodedBodyParamsMap : " + urlEncodedBodyParamsMap, this.logName, "ApiHandler", null, Logger.INFO, groupId);
		String urlEncodedBodyParams = "";
		if(urlEncodedBodyParamsMap != null && !urlEncodedBodyParamsMap.isEmpty()) {
			try {
				StringBuilder result = new StringBuilder();
			    boolean first = true;
			    for(Map.Entry<String, String> entry : urlEncodedBodyParamsMap.entrySet()){
			        if (first)
			            first = false;
			        else
			            result.append("&");    
			        result.append(URLEncoder.encode(entry.getKey(), "UTF-8"));
			        result.append("=");
			        result.append(URLEncoder.encode(entry.getValue(), "UTF-8"));
			    }    
			    urlEncodedBodyParams = result.toString();
			} catch (Exception e) {
				Logger.log("Error in calling setFormUrlEncodedRequestBodyData", this.logName, "ApiHandler", e, Logger.CRITICAL, groupId);
			}
		}
		//set the request body for API handler
		setRequestBody(urlEncodedBodyParams);
		
		return urlEncodedBodyParams;
	}
	
	public boolean checkUserAuthenticationLDAP()
	{
		adServerUrl = apiUrl;
		if(null == adServerUrl || !"".equals(adServerUrl) || null == adUserName || !"".equals(adUserName) | null == adPassword || !"".equals(adPassword)) 
		{
			adAuthStatus = false;
		}
		else
		{
			try
			{
				Hashtable<Object, Object> env = new Hashtable<Object, Object>();
		        env.put(Context.INITIAL_CONTEXT_FACTORY, "com.sun.jndi.ldap.LdapCtxFactory");
		        env.put(Context.PROVIDER_URL, adServerUrl);
		        env.put(Context.SECURITY_PRINCIPAL, adUserName);
		        env.put(Context.SECURITY_CREDENTIALS, adPassword);
		        env.put(Context.SECURITY_AUTHENTICATION,"simple");
		        //env.put(Context.SECURITY_PROTOCOL, "ssl");
		        
		        DirContext ctx = new InitialDirContext(env);
		        ctx.close();
		        
		        Logger.log("AD authentication success", this.logName, "ApiHandler", null, Logger.DEBUG, groupId);
		        adAuthStatus = true;
			}
			catch(Throwable t)
			{
				Logger.log("ERROR while check ad authentication", this.logName, "ApiHandler", t, Logger.CRITICAL, groupId);
			}
		}
        
        return adAuthStatus;
	}
	
	//For LDAP
	public boolean checkLdapAuthentication(String username, String password, String ldapServerUrls[],String groupId) throws LoginException
	{
		int lastLdapUrlIndex = 0;
		String CONTEXT_FACTORY_CLASS = "com.sun.jndi.ldap.LdapCtxFactory";

	    if (ldapServerUrls == null || ldapServerUrls.length == 0) {
	        throw new AccountException("Unable to find ldap servers");
	    }
	    if (username == null || password == null || username.trim().length() == 0 || password.trim().length() == 0) {
	        throw new FailedLoginException("Username or password is empty");
	    }
	    int retryCount = 0;
	    int currentLdapUrlIndex = lastLdapUrlIndex;
	    do 
	    {
	        retryCount++;
	        try 
	        {

	            Hashtable<Object, Object> env = new Hashtable<Object, Object>();
	            env.put(Context.INITIAL_CONTEXT_FACTORY, CONTEXT_FACTORY_CLASS);
	            env.put(Context.PROVIDER_URL, ldapServerUrls[currentLdapUrlIndex]); // "ldaps://{IP}:{port}"
	            env.put(Context.SECURITY_PRINCIPAL, username);
	            env.put(Context.SECURITY_CREDENTIALS, password);
	            env.put(Context.SECURITY_AUTHENTICATION,"simple" );
	            //env.put(Context.SECURITY_PROTOCOL, "ssl");
	            DirContext ctx = new InitialDirContext(env);
	            ctx.close();
	            lastLdapUrlIndex = currentLdapUrlIndex;

				Logger.log("Connection Successfull******************************************", this.logName, "ApiHandler", null, Logger.INFO, groupId);

				//Logger.log("authenticate exit", "LoginAction.jsp", "LoginAction", null, Logger.INFO);

	             return true;
	        } 
	        catch(CommunicationException exp) 
	        {
				Logger.log("CommunicationException", this.logName, "ApiHandler", exp, Logger.CRITICAL, groupId);

	            // if the exception of type communication we can assume the AD
	            // is not reachable hence retry can be attempted with next
	            // available AD

	            if (retryCount < ldapServerUrls.length) 
	            {
	                currentLdapUrlIndex++;
	                if (currentLdapUrlIndex == ldapServerUrls.length) 
	                {
	                    currentLdapUrlIndex = 0;
	                }
	                continue;
	            }
	            return false;
	        } 
	        catch (Exception e) 
	        {
				Logger.log("LDAP: error code 49 - 80090308: LdapErr: DSID-0C09042F, comment: AcceptSecurityContext error, data 52e, v2580", this.logName, "ApiHandler", e, Logger.CRITICAL, groupId);
	             return false;
	        }
	    } while (true);
	}
	
	private String excuteApiRequestHttpWithoutSSLWithEncDec() 
	{
		try
	    {
            TrustManager[] trustAllCerts = new TrustManager[] { new javax.net.ssl.X509ExtendedTrustManager() {
            @Override
            public java.security.cert.X509Certificate[] getAcceptedIssuers() {
                return null;
            }

            @Override
            public void checkClientTrusted(java.security.cert.X509Certificate[] certs, String authType) {
            }

            @Override
            public void checkServerTrusted(java.security.cert.X509Certificate[] certs, String authType) {
            }

            @Override
            public void checkClientTrusted(java.security.cert.X509Certificate[] xcs, String string, Socket socket) throws CertificateException {
            }

            @Override
            public void checkServerTrusted(java.security.cert.X509Certificate[] xcs, String string, Socket socket) throws CertificateException {
            }

            @Override
            public void checkClientTrusted(java.security.cert.X509Certificate[] xcs, String string, SSLEngine ssle) throws CertificateException {
            }

            @Override
            public void checkServerTrusted(java.security.cert.X509Certificate[] xcs, String string, SSLEngine ssle) throws CertificateException {
            }
	        } };
	        SSLContext sc = SSLContext.getInstance("SSL");
	
	        sc.init(null, trustAllCerts, new java.security.SecureRandom());
	
			HttpsURLConnection.setDefaultSSLSocketFactory(sc.getSocketFactory());
	
	        // Create all-trusting host name verifier
	        HostnameVerifier allHostsValid = new HostnameVerifier() {
	            public boolean verify(String hostname, SSLSession session) {
	                return true;
	            }
	        };
	
			HttpsURLConnection.setDefaultHostnameVerifier(allHostsValid);
	    }
		catch(Exception ex)
		{
			Logger.log("ERROR while ssl certificate executing Api excuteApiRequestHttpWithoutSSLWithEncDec call: ", this.logName, "ApiHandler", ex, Logger.CRITICAL, groupId);
		}	
		
		StringBuffer response = new StringBuffer();
		Logger.log("excuteApiRequestHttpWithoutSSLWithEncDec : Api call started for :"+apiName+":", this.logName, "ApiHandler", null, Logger.INFO, groupId);
		this.responseType = "S";
		
		HttpURLConnection connection = null;
		URL url;
		try
		{
			//generate IV
			SecureRandom randomGenerator = new SecureRandom();
			byte[] randomBytes = new byte[16];
			randomGenerator.nextBytes(randomBytes);
			String randomString = new BigInteger(1, randomBytes).toString(16);
			randomString = randomString.substring(0,16);

			//base64 decode Key
			String viaKey = EnvProperties.getPropertyValue("VIA_AES_ENC_DEC_KEY_"+groupId) == null ? "" : EnvProperties.getPropertyValue("VIA_AES_ENC_DEC_KEY_"+groupId);
			byte[] keydecoded = Base64.getDecoder().decode(viaKey);   
			String KeyStringDecoded = new String(keydecoded, StandardCharsets.UTF_8);
			
			//encrypt request using viamericas algorithm
			String encRequestBody = "";
			
			if("POST".equals(reqMethod) && "".equals(requestBody == null ? "" : requestBody))
				requestBody = "{}";

			Logger.log("requestBody : " + requestBody + " :: for api : " + apiName+":", this.logName, "ApiHandler", null, Logger.INFO, groupId);
			
			if(null != requestBody && !"".equals(requestBody))
			{
				try
				{
					encRequestBody = viaEncrypt(requestBody, randomString, KeyStringDecoded, groupId);
				}
				catch(Exception e)
				{
					Logger.log("Error in calling viaEncrypt", this.logName, "ApiHandler", e, Logger.CRITICAL);
				}
			}
			
			Logger.log("excuteApiRequestHttpWithoutSSLWithEncDec encryptes string : " + encRequestBody + " :: randomString : " + randomString + " :: for api : " + apiName+":", this.logName, "ApiHandler", null, Logger.INFO, groupId);
			
			if(!"".equals(encRequestBody))
			{
				String randomStringB64 = Base64.getEncoder().encodeToString(randomString.getBytes());

				JSONObject viaEncryptedReqObj = new JSONObject();

				viaEncryptedReqObj.put("iv", randomStringB64);
				viaEncryptedReqObj.put("ciphertext", encRequestBody);

				requestBody = viaEncryptedReqObj.toString();
			}
			
			//in this case we need to url encode requestBody
			if("GET".equals(reqMethod))
			{
				url = new URL(apiUrl+requestBody);
			}
			else
			{
				//in this case we need to url encode requestBody
				if(postQueryParamFlag)
				{
					url = new URL(apiUrl+requestBody);
				}
				else
				{
					url = new URL(apiUrl);
				}
			}

			connection = (HttpURLConnection)url.openConnection();
			connection.setRequestMethod(reqMethod);
			
			if(null != reqPropertyMap && reqPropertyMap.size() > 0)
			{
				for(Map.Entry<String, String> m: reqPropertyMap.entrySet())
				{
					connection.setRequestProperty(m.getKey(), m.getValue());
				}
			}
						
			if(connectionTimeOut > 0) {
				connection.setConnectTimeout(connectionTimeOut);
			}
			if(readTimeOut > 0) {
				connection.setReadTimeout(readTimeOut);
			}
			
			if(("POST".equals(reqMethod) || "PUT".equals(reqMethod)|| "PATCH".equals(reqMethod)) && (!postQueryParamFlag || outputStreamRequired))
			{
				connection.setDoOutput(true);
				connection.setRequestMethod(reqMethod);

				DataOutputStream wr = new DataOutputStream(connection.getOutputStream());

				wr.writeBytes(requestBody);
				wr.flush();
				wr.close();
			}
			
			//Get Response
			//need to check wheter we get error stream in case of connection timeout
			Logger.log("excuteApiRequestHttpWithoutSSLWithEncDec() Api :" + apiName + ": responseCode ::" + connection.getResponseCode(), logName, "ApiHandler", null, Logger.DEBUG, groupId);

			InputStream is = null;
			if (connection.getResponseCode() >= 400)
			{
				is = connection.getErrorStream();
				this.responseType = "E";
				Logger.log("excuteApiRequestHttpWithoutSSLWithEncDec() Api :" + apiName + ": responseCode ::" + connection.getResponseCode(), logName, "ApiHandler", null, Logger.CRITICAL, groupId);
			}
			else
			{
				is = connection.getInputStream();
			}

			BufferedReader rd = new BufferedReader(new InputStreamReader(is));
			String line;
			
			Logger.log("Api Request response stream starts :"+apiName+":", this.logName, "ApiHandler", null, Logger.INFO, groupId);
			while((line = rd.readLine()) != null)
			{
				response.append(line);
				response.append('\n');
			}
			
			if("DELETE".equals(reqMethod) || "PUT".equals(reqMethod))
			{
				response.append(""+connection.getResponseCode());
			}
			
			Logger.log("excuteApiRequestHttpWithoutSSLWithEncDec Api :"+apiName+": Response ::"+response+"::", this.logName, "ApiHandler", null, Logger.INFO, groupId);
			
			//decrypt response using viamericas algorithm
			if(!"".equals(response) && response.toString().indexOf("iv") > -1)
			{
				try
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					
					Map tempRespMap = new HashMap();
					ArrayList reqData = new ArrayList();
					reqData.add(response.toString());
					
					tempRespMap = trjsonp.readJSONRequestData(reqData);

					String cipherText	= (String)tempRespMap.get("ciphertext") == null ? "" : (String)tempRespMap.get("ciphertext");
					String base64IV		= (String)tempRespMap.get("iv") 		== null ? "" : (String)tempRespMap.get("iv");
					byte[] ivBytes 		= Base64.getDecoder().decode(base64IV);
					
					Logger.log("excuteApiRequestHttpWithoutSSLWithEncDec Api :"+apiName+": cipherText ::"+cipherText+":: base64IV : " + base64IV, this.logName, "ApiHandler", null, Logger.INFO, groupId);
					
					String decryptString = viaDecrypt(cipherText, ivBytes, KeyStringDecoded,groupId);

					Logger.log("excuteApiRequestHttpWithoutSSLWithEncDec Api :"+apiName+": decryptString ::"+decryptString, this.logName, "ApiHandler", null, Logger.INFO, groupId);
					
					if(!"".equals(decryptString))
					{						
						decryptString = decryptString.replace("\\\"", "\"");		
						decryptString = decryptString.replaceAll("\\\\", "");
						decryptString = decryptString.replaceAll("\"\\{", "{");
						decryptString = decryptString.replaceAll("\\}\"", "}");	 
						response = new StringBuffer();
						response.append(decryptString);
					}

				}
				catch(Exception e)
				{
					Logger.log("Error in calling viaDecrypt", this.logName, "ApiHandler", e, Logger.CRITICAL);
				}
			}
			
			if(null != cookie && "true".equalsIgnoreCase(cookie.get(0) == null ? "" : cookie.get(0)))
			{
				setCookie(null);
				
				List<String> cookiesHeader				= null;
				Map<String, List<String>> headerFields	= null;
				
				if(null != connection.getHeaderFields())
				{
					headerFields	= connection.getHeaderFields();
					cookiesHeader	= headerFields.get("set-cookie");
				}
				
				if(null != cookiesHeader)
					setCookie(cookiesHeader); //set cookie header
			}
			
			try
			{
				if(rd != null)
					rd.close();
			}
			catch(Throwable t)
			{
				Logger.log("ERROR while closing buffer Reader:", this.logName, "ApiHandler", t, Logger.CRITICAL, groupId);
			}
		}
		catch(Throwable t)
		{
			Logger.log("ERROR while executing Api call:", this.logName, "ApiHandler", t, Logger.CRITICAL, groupId);
			this.responseType = "E";
			setErrorDesc("Exception :" + t.getMessage());
		}
		finally
		{
			if(connection != null)
				connection.disconnect();
		}

		return response.toString();
	}
	
	/*
	 * Need to add new property smsId and set status which will not be picked up by smsDeamon (use smspool id as unique no DEPTMSGID and diff status to avoid 2 times sms)
	 * if id provided we do not need to add data in smspool use it directly
	 * if not provided insert into smspool and use identity in request
	 * update method to be called to update the status of sms api
	 * need to add TCP code as per doc
	 * need to put if else in smspool java method sendInstantSms and smsSend to call this method in case of ICICI/TCP integration sample code provided in smsTest2,jsp
	 * Need to check behaviour in case of SMS deamon
	 */
	public String sendSmsViaTCP()
	{
		Logger.log("inside sendSmsViaTCP apiUrl :" + apiUrl +":", this.logName, "ApiHandler", null, Logger.INFO,groupId);

		String  apiSimFlag = "";
		
		apiSimFlag =  getApiSimulatorFlag();
		
		setRequestBodyData();
		
		Logger.log("apiSimFlag :" + apiSimFlag + ": apiSimulatorFlagDB :"+ this.apiSimulatorFlagDB+": errorMsg :"+errorMsg+": errorDesc :"+errorDesc+":", this.logName, "ApiHandler", null, Logger.INFO, groupId);
		if("Y".equals(apiSimFlag) && this.apiSimulatorFlagDB.equals("Y"))
		{
			Logger.log("Inside Simulated Response", this.logName, "ApiHandler", null, Logger.INFO, groupId);
			responseStr = getApiSimulatorResponse();
		}
		else
		{
			try
			{
				String smsGateWayResponse = "";	
				Socket socket = null;
				String connectionRequest = "CON^`!XML^`!ICICIBANK#END#";
			
				try
				{
					socket = getSocketConnection(apiUrl,groupId);				
					
					if(null != socket && socket.isConnected())
					{
						Logger.log("is Socket Connection Established:"+socket.isConnected(), this.logName, "ApiHandler", null, Logger.INFO,groupId);
						
						smsGateWayResponse = sendSmsViaTCP(socket, connectionRequest,requestBody,groupId);
								
						Logger.log("smsGateWayResponse:"+smsGateWayResponse, this.logName, "ApiHandler", null, Logger.INFO,groupId);

						responseStr = smsGateWayResponse;
					}		
				}
				catch(Exception e)
				{
					Logger.log("Error in sendSmsViaTCP :"+e+":", this.logName, "ApiHandler", e, Logger.CRITICAL,groupId);

				}	
			}
			catch(Throwable t)
			{
				Logger.log("Error in sendSmsViaTCP method. :"+t+":", this.logName, "ApiHandler", t, Logger.CRITICAL,groupId);
			}
		}
		
		Logger.log("responseStr :" + responseStr +":", this.logName, "ApiHandler", null, Logger.INFO);
		
		return responseStr;
	}
	
	public static String getSMSStatusFlag(String smsResponse, String smsProviderName)
	{
		String statusFlag = "F";
		
		//need to write logic as per doc
		
		smsResponse = smsResponse == null ? "" : smsResponse;
			
		if("SMS_ICICI_TCP".equals(smsProviderName) && smsResponse.indexOf("MSGSTATUS=TRUE") > -1)
		{
			statusFlag = "Y";
		}
		
		return statusFlag;
	}
	
	public Socket getSocketConnection(String apiUrl,String groupId)
	{
		Socket socket = null;
		
		try
		{
			Logger.log("inside getSocketConnection apiUrl :" + apiUrl, this.logName, "ApiHandler", null, Logger.INFO,groupId);

			if(null != apiUrl && !"".equals(apiUrl))
			{
				String[] serverUrlArr = null;
				
				if(apiUrl.indexOf("~") > -1)
				{
					serverUrlArr = apiUrl.split("~");
				}
				else
				{
					serverUrlArr = new String[] {apiUrl};
				}
					
				for(int i=0; i<serverUrlArr.length; i++)
				{				
					try
					{
						String serverIp = serverUrlArr[i].split(":")[0];
						int serverPort = Integer.parseInt(serverUrlArr[i].split(":")[1]);
						
						Logger.log("Loop No:"+(i+1)+":Trying to Connect with IPAddress and PORT :"+ serverIp +" PORT :"+ serverPort, this.logName, "ApiHandler", null, Logger.INFO,groupId);

						socket = new Socket(serverIp, serverPort);
						
						
						Logger.log("socket connection status :"+socket.isConnected(), this.logName, "ApiHandler", null, Logger.INFO,groupId);

						if(socket.isConnected())
						{
							break;
						}
					}
					catch(Exception ex)
					{
						Logger.log("socket connection status :"+ex, this.logName, "ApiHandler", ex, Logger.CRITICAL,groupId);
					}
				}
			}		
		}
		catch(Throwable t)
		{
			Logger.log("Error while socket Connection : :", this.logName, "ApiHandler", t, Logger.CRITICAL,groupId);
		}
		return socket;
		
	}
	
	public String sendSmsViaTCP(Socket socket, String connectionRequest, String requestBody,String groupId)
	{
		Logger.log("inside sendSmsViaTCP connectionRequest", this.logName, "ApiHandler", null, Logger.INFO,groupId);

		//Socket socket = null;
		DataInputStream din = null;
		String smsResponse = "";
		BufferedWriter output = null;
		
		try
		{
			if(socket != null)
			{
				output = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream(),"8859_1"));
				
				output.write(connectionRequest);
				output.write(requestBody);
				output.flush();
			
			
				din = new DataInputStream(new BufferedInputStream(socket.getInputStream()));
				
				byte[] response = new byte[2048];
				din.read(response);
				
				// convert the content into a string
				String message = new String(response, StandardCharsets.UTF_8);
	
				responseStr = message;
				
				Logger.log("Response from Server:"+message, this.logName, "ApiHandler", null, Logger.INFO,groupId);
					
				if(null != message && message.contains("MSGSTATUS"))
				{
					smsResponse = message;			
					Logger.log("Response from Server  inside if :"+message, this.logName, "ApiHandler", null, Logger.INFO,groupId);
				}
				else
				{
				 boolean success = true;
				 StringBuffer sb = new StringBuffer("");
	
				 // New Code
				 int i=0;
				 if((i = din.read()) == -1)
				 {
					 success = false;
				 }
				 else
				 {
					 sb.append((char)i);
				 }
	
				 if(success && din.available() != 0)
				 {
					 while((i = din.read()) != -1)
					 {
						 sb.append((char) i);
						 if(din.available() == 0)
						 {
							 break;
						 }
					 }
					 
					Logger.log("Response from SMS Gateway:"+sb.toString(), this.logName, "ApiHandler", null, Logger.INFO,groupId);

					smsResponse = sb.toString();
				 }
				}
			}
			
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling tcp request at index :"+t, this.logName, "ApiHandler", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			try 
			{
				din.close();
			}
			catch(Exception e) 
			{
				Logger.log("Error while calling closing inputStream at index :"+e, this.logName, "ApiHandler", e, Logger.CRITICAL,groupId);
			}
			try 
			{
				socket.close();
			}
			catch(Exception e) {
				Logger.log("Error while calling closing socket at index  :"+e, this.logName, "ApiHandler", e, Logger.CRITICAL,groupId);
			}
		}	
		
		return smsResponse;
	}

	private String excuteMQRequest()
	{
		String res = "FAIL";
		
		try
		{
			String hostName = "", channel = "", port = "", queueName = "", queueManager = "", appUser = "", appPassword = "";
			
			hostName = apiUrl;
			port = reqPropertyMap.get("port");
			channel = reqPropertyMap.get("channel");
			queueName = reqPropertyMap.get("queueName");
			queueManager = reqPropertyMap.get("queueManager");
			appUser = reqPropertyMap.get("appUser");
			appPassword = reqPropertyMap.get("appPassword");
			
			MQEnvironment.hostname = hostName;
			MQEnvironment.channel = channel;
			MQEnvironment.port = Integer.parseInt(port);
			MQEnvironment.userID = appUser;
			MQEnvironment.password = appPassword;	
			
			MQQueueManager queueManage = new MQQueueManager(queueManager);
			
			int openOptions = MQC.MQOO_OUTPUT + MQC.MQOO_FAIL_IF_QUIESCING;
			
			MQQueue queue = queueManage.accessQueue(queueName, openOptions, null, // default q manager
					null, // no dynamic q name
					null); // no alternate user id
				
			DataInputStream input = new DataInputStream(System.in);
			
			Logger.log("MQ connected for groupId :"+groupId+": apiName :"+apiName+": requestBody :"+requestBody+":", this.logName, "ApiHandler", null, Logger.CONF, groupId);
			
			//Define a simple MQ message, and write some text in UTF format..
			MQMessage sendMsg = new MQMessage();
			sendMsg.format = MQC.MQFMT_STRING;
			sendMsg.feedback = MQC.MQFB_NONE;
			sendMsg.messageType = MQC.MQMT_DATAGRAM;
			sendMsg.replyToQueueName = "ROGER.QUEUE";
			sendMsg.replyToQueueManagerName = queueManager;
			
			MQPutMessageOptions pmo = new MQPutMessageOptions(); // accept the defaults, same
			//as MQPMO_DEFAULT constant
			
			String line = requestBody; //"test message";
			sendMsg.clearMessage();
			sendMsg.messageId = MQC.MQMI_NONE;
			sendMsg.correlationId = MQC.MQCI_NONE;
			sendMsg.writeString(line);
			
			//put the message on the queue
			queue.put(sendMsg, pmo);
			
			queue.close();
			
			res = "SUCCESS";
			
			queueManage.disconnect();
		}
		catch(MQException mq)
		{
			Logger.log("MQException while processing MQ request for apiName :"+apiName+":", this.logName, "ApiHandler", mq, Logger.CRITICAL, groupId);
		}
		catch(IOException io)
		{
			Logger.log("IOException while processing MQ request for apiName :"+apiName+":", this.logName, "ApiHandler", io, Logger.CRITICAL, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error while processing MQ request for apiName :"+apiName+":", this.logName, "ApiHandler", t, Logger.CRITICAL, groupId);
		}
		
		return res;
	}
	
	
	public String executeApiDirect()
	{
		String apiResp = "";
		
		//Logger.log("executeApiDirect Inside Actual integration Response : connectionType :"+connectionType, this.logName, "ApiHandler", null, Logger.INFO, groupId);
		if("HTTP".equalsIgnoreCase(connectionType))
		{
			apiResp = excuteApiRequestHttp();
		}
		else if("HTTPS".equalsIgnoreCase(connectionType))
		{
			apiResp = excuteApiRequestHttps();
		}
		else if("HTTPS_WITH_FULL_NAME".equalsIgnoreCase(connectionType))
		{
			apiResp = excuteApiRequestHttpsWithFullName();
		}
		else if("HTTPS_BYPASS".equalsIgnoreCase(connectionType))
		{
			apiResp = excuteApiRequestHttpsByPass();
		}
		else if("HTTP_BYPASS_SSL".equalsIgnoreCase(connectionType))
		{
			apiResp = excuteApiRequestHttpWithoutSSL();
		}
		else if("MQ".equalsIgnoreCase(connectionType))
		{
			apiResp = excuteMQRequest();
		}
		else
		{
			apiResp = excuteApiRequestHttp();
		}
		
		setResponseStr(apiResp);
		
		return apiResp;
	}
	
	public static String viaEncrypt(String msg, String randomString, String KeyDecoded, String groupId)
	{
		try
		{
			IvParameterSpec iv = new IvParameterSpec(randomString.getBytes());
			
			SecretKeySpec keySpec = new SecretKeySpec(KeyDecoded.getBytes("UTF-8"),"AES");
			Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5PADDING");
			cipher.init(Cipher.ENCRYPT_MODE,keySpec,iv);
			byte[] encrypted = cipher.doFinal(msg.getBytes());
			return Base64.getEncoder().encodeToString(encrypted);
		} 
		catch(Throwable t) 
		{
			Logger.log("Error while viaEncrypt :", "ApiHandler.java", "ApiHandler", t, Logger.CRITICAL, groupId);
		}
		return "";
	}

	public static String viaDecrypt(String cipherText, byte[] ivBytes, String KeyDecoded, String groupId)
	{
		try
		{
			IvParameterSpec iv = new IvParameterSpec(ivBytes);
			SecretKeySpec keySpec = new SecretKeySpec(KeyDecoded.getBytes("UTF-8"), "AES");
			Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5PADDING");
			cipher.init(Cipher.DECRYPT_MODE, keySpec, iv);
			byte[] decrypted = cipher.doFinal(Base64.getDecoder().decode(cipherText));
			String decryptedStr = new String(decrypted);
			return decryptedStr;
		} 
		catch(Throwable t) 
		{
			Logger.log("Error while viaDecrypt :", "ApiHandler.java", "ApiHandler", t, Logger.CRITICAL, groupId);
		}
		
		return "";
	}

	/*public Map convertJsonToMap(String jsonStr)
	{
		try {
			ObjectMapper mapper = new ObjectMapper();
			Map<String, String> map = mapper.readValue(jsonStr, Map.class);
			return map;
		} catch(Exception e) {
		}
		return null;
	}*/
	
	public static void main(String []args)
	{
		String groupId = "", apiName = "";
		groupId = "RG";
		apiName = "Swift_Api";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("Daemon Parameters : apiSimulatorFlag : " + api.getApiSimulatorFlagDB() + " intgId : " +  api.getIntgId() + " stopFlag : " + api.getStopFlag() +
				" retryFlag : " + api.getRetryFlag()  + " threshHoldCount : " + api.getThreshHoldCount() + " failCount : " + api.getFailCount() + 
				" intgCallFlag : " + api.getIntgCallFlag() + " intgStopTime : " + api.getStopFlag(), "ApiHandler.java", "ApiHandler", null, Logger.INFO);
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			//api.setStopFlag("N");
			api.setReqMethod("GET");
			//api.setRequestBody(apiRequest);
			//api.setApiUrl(apiUrl);
			//api.setReqParamCount(Integer.parseInt(""+reqParamCount));
			//api.setDataIndex(dataIndex);
			//api.setApiSimulatorFlagDB(apiSimulatorFlag);
			//api.setIntgId(intgId);
			api.setConnectionTimeOut(10000);
			api.setReadTimeOut(10000);
			//api.setThreshHoldCount(threshHoldCount);
			//api.setFailCount(failCount);
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Avenues ORP/1.0.0");
			api.setReqPropertyMap(reqPropertyMap);		

			String api_key = "", swiftCode = "";
			api_key = "***************************"; swiftCode = "CITIUS33";
			ArrayList<String> reqValueList = new ArrayList<String>();
			reqValueList.add(api_key);
			reqValueList.add(swiftCode);
			api.setReqValueList(reqValueList);
			
			Logger.log("getIntegrationDetails() :" + api.toString()+":", "ApiHandler.java", "ApiHandler", null, Logger.INFO);
			
			String res = "";

			if("N".equals(api.getStopFlag()))
				res = api.executeApi();
			else
			{
				Logger.log("Daemon is stopped : " + api.toString() , "ApiHandler.java", "ApiHandler", null, Logger.INFO);	
			}
			Logger.log("executeApi response() : " + res , "ApiHandler.java", "ApiHandler", null, Logger.INFO);	

		}
		else
		{
			Logger.log("Integartion is stopped due to issues " + api.toString() , "ApiHandler.java", "ApiHandler", null, Logger.INFO);
		}
	}

	public StringBuffer executeApiDetails()
	{
		StringBuffer apiResp = new StringBuffer();
		String apiSimFlag = "";
		
		apiSimFlag =  getApiSimulatorFlag();
		
		if(apiName.equals("KIA_SCAN_INDIVIDUAL") && groupId.equals("ALN"))
		{
			setRequestBodyDataWithType();
		}else {
			setRequestBodyData();
		}
		//insert request data in table		//TODO
		
		long startTime = System.currentTimeMillis();
		
		Logger.log("apiSimFlag :" + apiSimFlag + ": apiSimulatorFlagDB :"+ this.apiSimulatorFlagDB+": errorMsg :"+errorMsg+": errorDesc :"+errorDesc+":", this.logName, "ApiHandler", null, Logger.INFO, groupId);
		/*if("Y".equals(apiSimFlag) && this.apiSimulatorFlagDB.equals("Y"))
		{
			Logger.log("Inside Simulated Response", this.logName, "ApiHandler", null, Logger.INFO, groupId);
			apiResp = getApiSimulatorResponse();
		}
		else*/
		{
			//Logger.log("Inside Actual integration Response", this.logName, "ApiHandler", null, Logger.INFO, groupId);			
			
			Logger.log("executeApiDetails Inside Actual integration Response : connectionType :"+connectionType, this.logName, "ApiHandler", null, Logger.INFO, groupId);
			
			if(apiName.equalsIgnoreCase("SEND_MAIL_VIA_AXIOM"))
			{
				Logger.log("executeApi() : connectionType :"+connectionType, this.logName, "ApiHandler", null, Logger.INFO, groupId);
			}
			
			/*if("HTTP".equalsIgnoreCase(connectionType))
			{
				apiResp = excuteApiRequestHttp();
			}
			else if("HTTPS".equalsIgnoreCase(connectionType))
			{
				apiResp = excuteApiRequestHttps();
			}
			else */
			if("HTTPS_BYPASS".equalsIgnoreCase(connectionType))
			{
				apiResp = excuteApiRequestHttpsByPass1();
			}
			/*
			else if("HTTP_BYPASS_SSL".equalsIgnoreCase(connectionType))
			{
				apiResp = excuteApiRequestHttpWithoutSSL();
			}
			else if("HTTP_BYPASS_SSL_PATCH".equalsIgnoreCase(connectionType))
			{
				Logger.log("HTTP_BYPASS_SSL_PATCH 1", this.logName, "ApiHandler", null, Logger.INFO, groupId);
				
				apiResp = new APIHandlerSupport().excuteApiRequestHttpWithoutSSLForPatch(this);
			}
			else if("HTTPS_BYPASS_WITH_SUN_HANDLER".equalsIgnoreCase(connectionType))
			{
				apiResp = new APIHandlerSupport().excuteApiRequestHttpsByPassWithSunHandler(this);
			}
			else if("HTTP_BYPASS_SSL_WITH_SUN_HANDLER".equalsIgnoreCase(connectionType))
			{
				apiResp = new APIHandlerSupport().excuteApiRequestHttpWithoutSSLWithSunHandler(this);
			}
			else if("HTTP_BYPASS_SSL_PATCH_WITH_SUN_HANDLER".equalsIgnoreCase(connectionType))
			{
				apiResp = new APIHandlerSupport().excuteApiRequestHttpWithoutSSLForPatchWithSunHandler(this);
			}
			else if("HTTPS_WITH_SUN_HANDLER".equalsIgnoreCase(connectionType))
			{
				if(apiName.equalsIgnoreCase("SEND_MAIL_VIA_AXIOM"))
				{
					Logger.log("executeApi() : inside HTTPS_WITH_SUN_HANDLER before redirecting", this.logName, "ApiHandler", null, Logger.INFO, groupId);
				}
				apiResp = new APIHandlerSupport().excuteApiRequestHttpsWithSunHandler(this);
			}			
			else if("MQ".equalsIgnoreCase(connectionType))
			{
				apiResp = excuteMQRequest();
			}
			else if("HTTP_BYPASS_SSL_WITH_ENC_DEC".equalsIgnoreCase(connectionType))
			{
				apiResp = excuteApiRequestHttpWithoutSSLWithEncDec();
			}
			else
			{
				apiResp = excuteApiRequestHttp();
			}*/
		}
		
		Logger.log("Elapsed Time : " + (System.currentTimeMillis() - startTime) + "\napiUrl : " + this.apiUrl + "\nrequestBody : " + this.requestBody + "\nresponseStr  : " + apiResp, this.logName, "ApiHandler", null, Logger.INFO, groupId);
		
		setResponseStr(apiResp.toString());
		
		int updresult = updateIntrgrationsStatus(this.responseType, this.intgId, this.groupId);
				
		return apiResp;
	}

	private StringBuffer excuteApiRequestHttpsByPass1() 
		{
			StringBuffer response = new StringBuffer();
			Logger.log("excuteApiRequestHttpsByPass1 : Api call started", this.logName, "ApiHandler", null, Logger.INFO, groupId);
			this.responseType = "S";
			
			//HttpsURLConnection connection = null;
			HttpURLConnection connection = null;
			URL url;
			try
			{
				//in this case we need to url encode requestBody
				if("GET".equals(reqMethod))
				{
					//url = new URL(null,apiUrl+requestBody,new sun.net.www.protocol.https.Handler());
					url = new URL(apiUrl+requestBody);
				}
				else
				{
					//in this case we need to url encode requestBody
					if(postQueryParamFlag)
					{
						//url = new URL(null,apiUrl+requestBody,new sun.net.www.protocol.https.Handler());
						url = new URL(apiUrl+requestBody);
					}
					else
					{
						//url = new URL(null,apiUrl,new sun.net.www.protocol.https.Handler());
						url = new URL(apiUrl);
					}
				}

				//connection = (HttpsURLConnection)url.openConnection();
				connection = (HttpURLConnection)url.openConnection();
				connection.setRequestMethod(reqMethod);
				
				if(null != reqPropertyMap && reqPropertyMap.size() > 0)
				{
					for(Map.Entry<String, String> m: reqPropertyMap.entrySet())
					{
						connection.setRequestProperty(m.getKey(), m.getValue());
					}
				}
							
				if(connectionTimeOut > 0) {
					connection.setConnectTimeout(connectionTimeOut);
				}
				if(readTimeOut > 0) {
					connection.setReadTimeout(readTimeOut);
				}
				
				if(("POST".equals(reqMethod) || "PUT".equals(reqMethod)|| "PATCH".equals(reqMethod)) && !postQueryParamFlag)
				{
					connection.setDoOutput(true);
					connection.setRequestMethod(reqMethod);

					DataOutputStream wr = new DataOutputStream(connection.getOutputStream());

					wr.writeBytes(requestBody);
					wr.flush();
					wr.close();
				}
				
				//Get Response
				//need to check wheter we get error stream in case of connection timeout
				Logger.log("excuteApiRequestHttpsByPass1() Api :" + apiName + ": responseCode ::" + connection.getResponseCode(), logName, "ApiHandler", null, Logger.DEBUG, groupId);
				
				setConnectivityCode(String.valueOf(connection.getResponseCode()));
				Logger.log("Api Request connection response Code "+ getConnectivityCode()+ "  connection code :: "+connection.getResponseCode(), this.logName, "ApiHandler", null, Logger.INFO, groupId);

				InputStream is = null;
				if (connection.getResponseCode() >= 400)
				{
					is = connection.getErrorStream();
					this.responseType = "E";
					Logger.log("excuteApiRequestHttpsByPass1() Api :" + apiName + ": responseCode ::" + connection.getResponseCode(), logName, "ApiHandler", null, Logger.CRITICAL, groupId);
				}
				else
				{
					is = connection.getInputStream();
				}

				BufferedReader rd = new BufferedReader(new InputStreamReader(is));
				String line;
				
				Logger.log("Api Request response stream starts ", this.logName, "ApiHandler", null, Logger.INFO, groupId);
				while((line = rd.readLine()) != null)
				{
					response.append(line);
					response.append('\n');
				}
				
				if("DELETE".equals(reqMethod) || "PUT".equals(reqMethod))
				{
					response.append(""+connection.getResponseCode());
				}
				
				Logger.log("excuteApiRequestHttpsByPass Api Response ::"+response+"::", this.logName, "ApiHandler", null, Logger.INFO, groupId);
				
				try
				{
					if(rd != null)
						rd.close();
				}
				catch(Throwable t)
				{
					Logger.log("ERROR while closing buffer Reader:", this.logName, "ApiHandler", t, Logger.CRITICAL, groupId);
				}
			}
			catch(Throwable t)
			{
				Logger.log("ERROR while executing Api call:", this.logName, "ApiHandler", t, Logger.CRITICAL, groupId);
				this.responseType = "E";
				setErrorDesc("Exception :" + t.getMessage());
			}
			finally
			{
				if(connection != null)
					connection.disconnect();
			}

			return response;
		}
	
}
