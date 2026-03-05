package com.api.remitGuru.component.util;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.Socket;
import java.net.URL;
import java.security.cert.CertificateException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLEngine;
import javax.net.ssl.SSLSession;
import javax.net.ssl.TrustManager;

import org.json.JSONObject;

import com.api.remitGuru.web.controller.IntegrationsController;
import com.api.remitGuru.web.controller.RGUserController;
import com.api.remitGuru.webapi.entity.RationalFXRequestDTO;

public class RationalFX
{
	public String getRGRFXDocUploadReq(String fileName, String url, String api_key, String documentTypeCode, String category, String filePath,String groupId)
	{
		try
		{
			if(documentTypeCode == null)
				documentTypeCode = "PASSPORT";
			
			if(category == null)
				category = "A";
		}
		catch (Exception e) 
		{
			Logger.log("Error:20009 while reading command line arguments : \n"+e, "RationalFX.java", "RationalFX", e, Logger.CRITICAL, groupId);
		}
		
		Map<String, String> params = new HashMap<String, String>(2);
	    params.put("fileName", fileName);
	    params.put("documentTypeCode", documentTypeCode);
	    params.put("category", category);
		
		String result = "", fileMimeType = "image/jpeg", filefield = "file";
			
		try
		{
			result = multipartRequest(url, params, filePath, filefield, fileMimeType, api_key, groupId);
		}
		catch(Exception e)
		{
			Logger.log("Error:2002 While RFX Doc Upload (multipartRequest) : " + e, "RationalFX.java", "RationalFX", e, Logger.CRITICAL, groupId);
		}
	
		 return result;
	}

	public String multipartRequest(String urlTo, Map<String, String> parmas, String filepath, String filefield, String fileMimeType, String api_key,String groupId) throws Exception
	{
        HttpURLConnection connection = null;
        DataOutputStream outputStream = null;
        InputStream inputStream = null;

        String twoHyphens = "--";
        String boundary = "*****" + Long.toString(System.currentTimeMillis()) + "*****";
        String lineEnd = "\r\n";

        String result = "";

        int bytesRead, bytesAvailable, bufferSize;
        byte[] buffer;
        int maxBufferSize = 1 * 1024 * 1024;

        String[] q = filepath.split("/");
        int idx = q.length - 1;

        try
        {
            File file = new File(filepath);
            FileInputStream fileInputStream = new FileInputStream(file);

            URL url = new URL(urlTo);
            connection = (HttpURLConnection) url.openConnection();

            connection.setDoInput(true);
            connection.setDoOutput(true);
            connection.setUseCaches(false);

            connection.setRequestMethod("POST");
            connection.setRequestProperty("Connection", "Keep-Alive");
            connection.setRequestProperty("Content-Type", "multipart/form-data; boundary=" + boundary);

			connection.setRequestProperty("api-key", api_key);
			connection.setRequestProperty("test-auth", "true");

            outputStream = new DataOutputStream(connection.getOutputStream());
            outputStream.writeBytes(twoHyphens + boundary + lineEnd);
            outputStream.writeBytes("Content-Disposition: form-data; name=\"" + filefield + "\"; filename=\"" + q[idx] + "\"" + lineEnd);
            outputStream.writeBytes("Content-Type: " + fileMimeType + lineEnd);
            outputStream.writeBytes("Content-Transfer-Encoding: binary" + lineEnd);

            outputStream.writeBytes(lineEnd);

            bytesAvailable = fileInputStream.available();
            bufferSize = Math.min(bytesAvailable, maxBufferSize);
            buffer = new byte[bufferSize];

            bytesRead = fileInputStream.read(buffer, 0, bufferSize);
            while (bytesRead > 0)
            {
                outputStream.write(buffer, 0, bufferSize);
                bytesAvailable = fileInputStream.available();
                bufferSize = Math.min(bytesAvailable, maxBufferSize);
                bytesRead = fileInputStream.read(buffer, 0, bufferSize);
            }

            outputStream.writeBytes(lineEnd);

            // Upload POST Data
            Iterator<String> keys = parmas.keySet().iterator();
            while (keys.hasNext())
            {
                String key = keys.next();
                String value = parmas.get(key);

                outputStream.writeBytes(twoHyphens + boundary + lineEnd);
                outputStream.writeBytes("Content-Disposition: form-data; name=\"" + key + "\"" + lineEnd);
                outputStream.writeBytes("Content-Type: text/plain" + lineEnd);
                outputStream.writeBytes(lineEnd);
                outputStream.writeBytes(value);
                outputStream.writeBytes(lineEnd);
            }

            outputStream.writeBytes(twoHyphens + boundary + twoHyphens + lineEnd);


            if (200 != connection.getResponseCode()) 
            {
                throw new Exception("Failed to upload code:" + connection.getResponseCode() + " " + connection.getResponseMessage());
            }

            inputStream = connection.getInputStream();

            result = this.convertStreamToString(inputStream,groupId);

            fileInputStream.close();
            inputStream.close();
            outputStream.flush();
            outputStream.close();

            return result;
        } 
        catch (Exception e) 
        {
        	Logger.log("Error : " + e, "RationalFX.java", "RationalFX", e, Logger.CRITICAL, groupId);
            throw new Exception(e);
        }
    }

    private String convertStreamToString(InputStream is,String groupId)
    {
        BufferedReader reader = new BufferedReader(new InputStreamReader(is));
        StringBuilder sb = new StringBuilder();

        String line = null;
        try 
        {
            while ((line = reader.readLine()) != null) 
            {
                sb.append(line);
            }
        }
        catch (IOException e)
        {
        	Logger.log("Error 101 : " + e, "RationalFX.java", "RationalFX", e, Logger.CRITICAL, groupId);
        }
        finally
        {
            try
            {
                is.close();
            }
            catch (IOException e)
            {
            	Logger.log("Error 102 : " + e, "RationalFX.java", "RationalFX", e, Logger.CRITICAL, groupId);
            }
        }
        return sb.toString();
    }
    
    public String getRGRationalFXDtls(String rationalFXRequest, String api_key, String requestType, String url, String method,String groupId)                               
    {
		String res = "";
		
		if(!rationalFXRequest.equals(""))
		{
			try
			{
				res = getRationalFXDetails(rationalFXRequest, url, method, api_key,groupId);
			}	
			catch(Throwable t)
			{
				Logger.log("Error in RG getRationalFXDetails : \n"+t, "RationalFX.java", "RationalFX", t, Logger.CRITICAL, groupId);
			}
		}
		return res;
	}
    
    public Map<String, String> getRGRationalFXDtls(RationalFXRequestDTO requestDto)                               
    {
		String groupId = requestDto.getGroupId();
		
		String apiname = "client", res = "", status = "F", readTimeOut = "", connectionTimeOut = "", language = "", api_key = "", method = "POST", isCompany = "", isMainContact = "";
		Map<String, String> respMap = new HashMap<String, String>();
		
		IntegrationsController intQryCntrl 	= new IntegrationsController();
				
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler viaSignup : " + api.toString() + "\n apiname : " + apiname, "RationalFX.java", "RationalFX_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");	
			
			HashMap<String,String> propMap = new HashMap<String,String>();
			
			try
			{
				propMap = intQryCntrl.getApiPropDetails(requestDto.getGroupId(),apiname);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getApiPropDetails() client : " + api.toString() ,"RationalFX.java", "RationalFX_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
							
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut			= propMap.get("readTimeOut")		== null ? "" : propMap.get("readTimeOut");
				connectionTimeOut	= propMap.get("connectionTimeOut")	== null ? "" : propMap.get("connectionTimeOut");
				language			= propMap.get("language")			== null ? "" : propMap.get("language");
				api_key				= propMap.get("api_key")			== null ? "" : propMap.get("api_key");
				isCompany			= propMap.get("isCompany")			== null ? "" : propMap.get("isCompany");
				isMainContact		= propMap.get("isMainContact")		== null ? "" : propMap.get("isMainContact");
			}
			else
			{
				Logger.log( "Api properties not found for client : " + api.toString() ,"RationalFX.java", "RationalFX_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			}
			
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"RationalFX.java", "RationalFX_"+apiname, null, Logger.INFO, requestDto.getGroupId());
				
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("api-key", api_key);
			
			api.setReqPropertyMap(reqPropertyMap);
			
			ArrayList<String> reqValueList = new ArrayList<String>();

			reqValueList.add(requestDto.getDate());
			reqValueList.add(requestDto.getSendUserId());
			reqValueList.add(requestDto.getSendUserId());
			reqValueList.add(language);
			reqValueList.add(isCompany);
			reqValueList.add(requestDto.getEmailId());
			reqValueList.add(requestDto.getSendFirstName());
			reqValueList.add(requestDto.getSendMiddleName());
			reqValueList.add(requestDto.getSendLastName());
			reqValueList.add(requestDto.getDob());
			reqValueList.add(requestDto.getGender());
			reqValueList.add(requestDto.getHomePhone());
			reqValueList.add(requestDto.getWorkPhone());
			reqValueList.add(requestDto.getMobilePhone());
			reqValueList.add(requestDto.getTitle1());
			reqValueList.add(requestDto.getNationality());
			reqValueList.add(isMainContact);
			reqValueList.add(requestDto.getPremise());
			reqValueList.add(requestDto.getAddress2());
			reqValueList.add(requestDto.getPostCode());
			reqValueList.add(requestDto.getCity());
			reqValueList.add(requestDto.getState());
			reqValueList.add(requestDto.getCountryCode());
			reqValueList.add(requestDto.getBusinessWebsite());
			reqValueList.add(requestDto.getLandline());
			reqValueList.add(requestDto.getRegisteredName());
			reqValueList.add(requestDto.getRegisteredNumber());
			reqValueList.add(requestDto.getIncorporationDate());
			reqValueList.add(requestDto.getMainAddressPremise());
			reqValueList.add(requestDto.getMainAddressPostCode());
			reqValueList.add(requestDto.getMainAddressCity());
			reqValueList.add(requestDto.getMainAddressRegion());
			reqValueList.add(requestDto.getCountryCode());	
			
			api.setReqValueList(reqValueList);
			
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "RationalFX.java", "RationalFX_"+apiname, null, Logger.INFO,requestDto.getGroupId());
						
			api.setRequestBodyData();
			
			String rationalFXRequest = api.getRequestBody() == null ? "" : api.getRequestBody();
			
			Logger.log("getRequestBody() for api " + apiname + " : " + api.getRequestBody()+" \n api.getApiUrl() : " + api.getApiUrl(), "RationalFX.java", "RationalFX_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
			if("N".equals(api.getStopFlag()))
			{
				api.setReqValueList(reqValueList);
				
				res = api.executeApi();
			}
			else
			{
				status = "U";
				
				Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "RationalFX.java", "RationalFX_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res, "RationalFX.java", "RationalFX_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			String sendMail	= EnvProperties.getPropertyValue("RFX_API_MAIL_"+requestDto.getGroupId()) == null ? "" : EnvProperties.getPropertyValue("RFX_API_MAIL_"+requestDto.getGroupId());

			String success = "false", message = "", responseID = "", resStatus = "", errorCode = "", error = "", kycId = "", documentTypeCode = "PASSPORT", category = "A", archiveFlag = "N", filePath = "", custId = "", fileNamePP = "";

			if(res.contains("success"))
			{
				try 
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					
					ArrayList ReqData = new ArrayList();
					ReqData.add(res);
					Map responseHm = trjsonp.readJSONRequestData(ReqData);	

					success				= (String)responseHm.get("success");
					message				= (String)responseHm.get("message");
					resStatus			= (String)responseHm.get("status");
					errorCode			= (String)responseHm.get("errorCode");
					error				= (String)responseHm.get("error");

					respMap.put("message", message);
					
					if(resStatus.contains("200"))
					{
						resStatus = "Client Registered Success";
					}
					else if(resStatus.contains("403"))
					{
						resStatus = "Client Registered Fail";
						
						Logger.log("\n LoginId : " + requestDto.getSendUserId() + " RFX CLIENT API FAIL 403 ", "RationalFX.java", "RationalFX_"+apiname, null, Logger.INFO);
						
						String subjectCritical = " RFX CLIENT API FAIL"; 
						String pageNameCritical = "RationalFX";
						String mailContentCritical = " RFX CLIENT API FAIL FOR LoginId : " + requestDto.getSendUserId();

						try
						{
							sendCriticalMail(subjectCritical, mailContentCritical, pageNameCritical, sendMail);
						}
						catch(Exception e1)
						{
							Logger.log(" Exception while sendCriticalMail in " + pageNameCritical, "RationalFX.java", "RationalFX_"+apiname, e1, Logger.CRITICAL);
						}
					}
					else
					{
						Logger.log("\n LoginId : " + requestDto.getSendUserId() + " RFX CLIENT API FAIL 400 ", "RationalFX.java", "RationalFX_"+apiname, null, Logger.INFO);
						
						String subjectCritical = " RFX CLIENT API FAIL 400"; 
						String pageNameCritical = "RationalFX";
						String mailContentCritical = " RFX CLIENT API FAIL FOR LoginId : " + requestDto.getSendUserId();

						try
						{
							sendCriticalMail(subjectCritical, mailContentCritical, pageNameCritical, sendMail);
						}
						catch(Exception e1)
						{
							Logger.log(" Exception while sendCriticalMail in " + pageNameCritical, "RationalFX.java", "RationalFX_"+apiname, e1, Logger.CRITICAL);
						}
					}
					
					ArrayList ReqData1 = new ArrayList();
					ReqData1.add(res);
					Map resMap = trjsonp.readJSONRequestData(ReqData1);	
					kycId	= (String)resMap.get("response") == null ? "" : (String)resMap.get("response");

					ReqData1 = new ArrayList();
					ReqData1.add(kycId);
					Map resFX  = trjsonp.readJSONRequestData(ReqData1);
					responseID = (String)resFX.get("id") == null ? "" : (String)resFX.get("id");
					
					status = "S";
					
					respMap.put("kycId", kycId);
					respMap.put("responseID", responseID);
				}	
				catch(Exception e)
				{
					Logger.log("\n sendUserId : " + requestDto.getSendUserId() + "\n Error in parsing RationalFX Response :: ", "RationalFX.java", "RationalFX_"+apiname, e, Logger.CRITICAL);
					
					String subjectCritical = " RFX CLIENT API FAIL"; 
					String pageNameCritical = "RationalFX";
					String mailContentCritical = " RFX CLIENT API FAIL FOR LoginId : " + requestDto.getSendUserId();

					try
					{
						sendCriticalMail(subjectCritical, mailContentCritical, pageNameCritical, sendMail);
					}
					catch(Exception e1)
					{
						Logger.log(" Exception while sendCriticalMail in " + pageNameCritical, "RationalFX.java", "RationalFX_"+apiname, e1, Logger.CRITICAL);
					}
				}
			}
			else if(res.contains("Error:2002") || res.contains("Error:2001"))
			{
				try
				{
					String subjectCritical = " RFX CLIENT API FAIL."; 
					String pageNameCritical = "RationalFX";
					String mailContentCritical = " RFX CLIENT API FAIL FOR LoginId : " + requestDto.getSendUserId();

					try
					{
						sendCriticalMail(subjectCritical, mailContentCritical, pageNameCritical, sendMail);
					}
					catch(Exception e)
					{
						Logger.log(" Exception while sendCriticalMail in " + pageNameCritical, "RationalFX.java", "RationalFX_"+apiname, e, Logger.CRITICAL);
					}
				}
				catch(Exception e)
				{
					Logger.log("\n sendUserId : " + requestDto.getSendUserId() + "Error In Responce : ", "RationalFX.java", "RationalFX_"+apiname, e, Logger.CRITICAL);
				}
			}
			else
			{
				try
				{
					String subjectCritical = " RFX CLIENT API FAIL.."; 
					String pageNameCritical = "RationalFX";
					String mailContentCritical = " RFX CLIENT API FAIL FOR LoginId : " + requestDto.getSendUserId();

					try
					{
						sendCriticalMail(subjectCritical, mailContentCritical, pageNameCritical, sendMail);
					}
					catch(Exception e)
					{
						Logger.log(" Exception while sendCriticalMail in " + pageNameCritical, "RationalFX.java", "RationalFX_"+apiname, e, Logger.CRITICAL);
					}
				}
				catch(Exception e)
				{
					Logger.log("\n sendUserId : " + requestDto.getSendUserId() + " Error In Responce : ", "RationalFX.java", "RationalFX_"+apiname, e, Logger.CRITICAL);
				}
			}
			
			respMap.put("status", status);
			
			ArrayList RFXList = new ArrayList();

			RFXList.add(requestDto.getGroupId());			//0
			RFXList.add(requestDto.getSendUserId());			//1
			RFXList.add(requestDto.getSendUserId());			//2
			RFXList.add("Client");				//3
			RFXList.add(api.getRequestBody());		//4
			RFXList.add(res);	//5
			RFXList.add(success);				//6
			RFXList.add(message);				//7
			RFXList.add(responseID);			//8
			RFXList.add(resStatus);				//9
			RFXList.add(errorCode);				//10
			RFXList.add(error);					//11
			RFXList.add(requestDto.getSendUserId());	//12
			RFXList.add("");					//13

			int RFXListInsertId	= -1;
			RGUserController rgUserCntrl = new RGUserController();
			
			try
			{
				RFXListInsertId = rgUserCntrl.insertRationalFXData(RFXList);
			}
			catch(Throwable t)
			{
				Logger.log(" LoginId : " + requestDto.getSendUserId() + "   Error in calling Client insertRationalFXData : ", "RationalFX.java", "RationalFX_"+apiname, t, Logger.CRITICAL);
			}

			if(RFXListInsertId != -1 )
			{
				Logger.log("\n LoginId : " + requestDto.getSendUserId() + "  Client Record inserted Successfully ", "RationalFX.java", "RationalFX_"+apiname, null, Logger.INFO);
			}
			else
			{
				Logger.log("\n LoginId : " + requestDto.getSendUserId() + "  Fail to insert Client Record ", "RationalFX.java", "RationalFX_"+apiname, null, Logger.INFO);
			}
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "RationalFX.java", "RationalFX"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		return respMap;
	}
    
    public Map<String, String> getRGRationalFXTNCDtls(RationalFXRequestDTO requestDto)                               
    {
		String groupId = requestDto.getGroupId();
		
		String apiname = "ClientTNC", res = "", status = "F", readTimeOut = "", connectionTimeOut = "", language = "", api_key = "", method = "POST", isCompany = "", isMainContact = "";
		Map<String, String> respMap = new HashMap<String, String>();
		
		IntegrationsController intQryCntrl 	= new IntegrationsController();
				
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler getRGRationalFXTNCDtls : " + api.toString() + "\n apiname : " + apiname, "RationalFX.java", "RationalFX_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("PUT");	
			
			HashMap<String,String> propMap = new HashMap<String,String>();
			
			try
			{
				propMap = intQryCntrl.getApiPropDetails(requestDto.getGroupId(),apiname);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getApiPropDetails() client : " + api.toString() ,"RationalFX.java", "RationalFX_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
							
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut			= propMap.get("readTimeOut")		== null ? "" : propMap.get("readTimeOut");
				connectionTimeOut	= propMap.get("connectionTimeOut")	== null ? "" : propMap.get("connectionTimeOut");
				api_key				= propMap.get("api_key")			== null ? "" : propMap.get("api_key");
			}
			else
			{
				Logger.log( "Api properties not found for client : " + api.toString() ,"RationalFX.java", "RationalFX_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			}
			
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"RationalFX.java", "RationalFX_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("api-key", api_key);
			
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), requestDto.getResponseID()));
			api.setReqPropertyMap(reqPropertyMap);
		
			if("N".equals(api.getStopFlag()))
			{
				res = api.executeApi();
			}
			else
			{
				status = "U";
				
				Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "RationalFX.java", "RationalFX_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res, "RationalFX.java", "RationalFX_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			String sendMail	= EnvProperties.getPropertyValue("RFX_API_MAIL_"+requestDto.getGroupId()) == null ? "" : EnvProperties.getPropertyValue("RFX_API_MAIL_"+requestDto.getGroupId());

			if(res != null && !res.equals(""))
			{
				String statusTNC = "", successTNC = "false", messageTNC = "", errorCodeTNC = "", errorInfoTNC = "", errorTNC = "";

				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonpDoc = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();

				if(res.contains("status"))
				{
					try 
					{
						ArrayList ReqData = new ArrayList();
						ReqData.add(res);
						Map responseHm = trjsonpDoc.readJSONRequestData(ReqData);

						successTNC		= (String)responseHm.get("success");
						statusTNC		= (String)responseHm.get("status");
						messageTNC		= (String)responseHm.get("message");
						errorCodeTNC 	= (String)responseHm.get("errorCode");
						errorInfoTNC 	= (String)responseHm.get("errorInfo");
						errorTNC		= (String)responseHm.get("error");
						
						status = "S";
					}	
					catch(Exception e)
					{
						Logger.log("\n sendUserId : " + requestDto.getSendUserId() + "\n Error in parsing RationalFX CLIENT TNC Response : ", "RationalFX.java", "RationalFX_"+apiname, e, Logger.CRITICAL);
						
						String subjectCritical = " RFX CLIENT TNC API FAIL"; 
						String pageNameCritical = "RationalFX";
						String mailContentCritical = " RFX CLIENT TNC API FAIL FOR LoginId : " + requestDto.getSendUserId();

						try
						{
							sendCriticalMail(subjectCritical, mailContentCritical, pageNameCritical, sendMail);
						}
						catch(Exception e1)
						{
							Logger.log(" Exception while sendCriticalMail in " + pageNameCritical, "RationalFX.java", "RationalFX_"+apiname, e1, Logger.CRITICAL);
						}
					}
				}
				else if(res.contains("Error:2002") || res.contains("Error:2001"))
				{
					try
					{
						String subjectCritical = " RFX CLIENT TNC API FAIL"; 
						String pageNameCritical = "RationalFX";
						String mailContentCritical = " RFX CLIENT TNC API FAIL FOR LoginId : " + requestDto.getSendUserId();

						try
						{
							sendCriticalMail(subjectCritical, mailContentCritical, pageNameCritical, sendMail);
						}
						catch(Exception e)
						{
							Logger.log(" Exception while sendCriticalMail in " + pageNameCritical, "RationalFX.java", "RationalFX_"+apiname, e, Logger.CRITICAL);
						}
					}
					catch(Exception e)
					{
						Logger.log("\n sendUserId : " + requestDto.getSendUserId() + "\n Error In CLIENT TNC Responce : ", "RationalFX.java", "RationalFX_"+apiname, e, Logger.CRITICAL);
					}
				}
				else
				{
					try
					{
						String subjectCritical = " RFX CLIENT TNC API FAIL."; 
						String pageNameCritical = "RationalFX";
						String mailContentCritical = " RFX CLIENT TNC API FAIL FOR LoginId : " + requestDto.getSendUserId();

						try
						{
							sendCriticalMail(subjectCritical, mailContentCritical, pageNameCritical, sendMail);
						}
						catch(Exception e)
						{
							Logger.log(" Exception while sendCriticalMail in " + pageNameCritical, "RationalFX.java", "RationalFX_"+apiname, e, Logger.CRITICAL);
						}
					}
					catch(Exception e)
					{
						Logger.log("\n sendUserId : " + requestDto.getSendUserId() + "\n Error In CLIENT TNC Responce  : ", "RationalFX.java", "RationalFX_"+apiname, e, Logger.CRITICAL);
					}
				}

				respMap.put("status", "status");
				
				ArrayList RFXTNCList = new ArrayList();

				RFXTNCList.add(requestDto.getGroupId());			//0
				RFXTNCList.add(requestDto.getSendUserId());			//1
				RFXTNCList.add(requestDto.getSendUserId());			//2
				RFXTNCList.add("clientTNC");		//3
				RFXTNCList.add(api.getRequestBody());	//4
				RFXTNCList.add(res);	//5
				RFXTNCList.add(successTNC);			//6
				RFXTNCList.add(messageTNC);			//7
				RFXTNCList.add(statusTNC);			//8
				RFXTNCList.add("");					//9
				RFXTNCList.add(errorCodeTNC);		//10
				RFXTNCList.add(errorTNC);			//11
				RFXTNCList.add(requestDto.getSendUserId());			//12
				RFXTNCList.add("");					//13

				int RFXTNCListInsertId	= -1;
				RGUserController rgCntrl = new RGUserController();

				try
				{
					RFXTNCListInsertId = rgCntrl.insertRationalFXData(RFXTNCList);
				}
				catch(Throwable t)
				{
					Logger.log(" LoginId : " + requestDto.getSendUserId() + " Error in calling CLIENT TNC insertRationalFXData : ", "RationalFX.java", "RationalFX_"+apiname, t, Logger.CRITICAL);
				}

				if(RFXTNCListInsertId != -1 )
				{
					Logger.log("\n sendUserId : " + requestDto.getSendUserId() + "  CLIENT TNC Record inserted Successfully ", "RationalFX.java", "RationalFX_"+apiname, null, Logger.INFO);
				}
				else
				{
					Logger.log("\n sendUserId : " + requestDto.getSendUserId() + "  Fail to insert CLIENT TNC Record ", "RationalFX.java", "RationalFX_"+apiname, null, Logger.INFO);
				}
			}
			else
			{
				Logger.log("\n sendUserId : " + requestDto.getSendUserId() + "     NO Response from RationalFX CLIENT TNC ", "RationalFX.java", "RationalFX_"+apiname, null, Logger.INFO);
			}
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "RationalFX.java", "RationalFX"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		return respMap;
	}
    
    public String getRationalFXDetails(String rationalFXRequest, String url, String method, String api_key,String groupId)
	{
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
			Logger.log("Error:2004 while calling RationalFXResponse REST Service : \n"+e, "RationalFX.java", "RationalFX", e, Logger.CRITICAL, groupId);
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
				Logger.log("Error:2005 : \n"+e, "RationalFX.java", "RationalFX", e, Logger.CRITICAL, groupId);
			}
		}
		return rationalFXResponse;
	}
    
    public String getRXMRationalFX(String rationalFXRequest, String api_key, String requestType, String url, String method,String groupId)
    {
		String res = "";
		
		if(!rationalFXRequest.equals(""))
		{
			try
			{
				res = getRationalFXDetails(rationalFXRequest, url, method, api_key,groupId);
			}	
			catch(Throwable t)
			{
				Logger.log("Error in RXM getRationalFXDetails : \n"+t, "RationalFX.java", "RationalFX", t, Logger.CRITICAL, groupId);
			}
		}
		return res;
	}
    
    public String getRXMRFXCancelDeal(String api_key, String url,String groupId)
    {
		String method = "", res = "", rationalFXRequest = "";
		
		rationalFXRequest = "{}";
		method = "PUT";
		
		if(!rationalFXRequest.equals(""))
		{
			try
			{
				res = getRationalFXDetails(rationalFXRequest, url, method, api_key,groupId);
			}
			catch(Throwable t)
			{
				Logger.log("Error in RXM Cancel Deal getRationalFXDetails : \n"+t, "RationalFX.java", "RationalFX", t, Logger.CRITICAL, groupId);
			}
		}
		return res;
	}

	public void sendCriticalMail(String subject, String mailContent, String pageName, String sendMail)
	{
		String result1	= "false";
		com.api.remitGuru.component.util.MailPool mp = new com.api.remitGuru.component.util.MailPool();
		
		if("TRUE".equalsIgnoreCase(sendMail))
		{
			try
			{
				result1 = mp.simpleMailSend("bhupendra.yadav@fablefintech.com", "no-reply@xmonies.com", "", "", subject, mailContent, "", "XR");
				Logger.log(" Subject : " + subject + "\n MailContent : " + mailContent + "\n Mail Send result1 : " + result1, "RationalFX.java", "CRITICAL_ERROR_XR", null, Logger.INFO);
			}
			catch(Throwable t)
			{
				Logger.log("Error in simpleMailSend " + pageName + "  subject : " + subject, "RationalFX.java", "CRITICAL_ERROR_XR", t, Logger.CRITICAL);
			}
		}
	}

	public Map<String, String> getKYCRationalFXDtls(RationalFXRequestDTO requestDto) 
	{
		String groupId = requestDto.getGroupId();
		
		String apiname = "clientkyc", res = "", status = "F", readTimeOut = "", connectionTimeOut = "", language = "", api_key = "", method = "POST", isCompany = "", isMainContact = "";
		Map<String, String> respMap = new HashMap<String, String>();
		
		IntegrationsController intQryCntrl 	= new IntegrationsController();
				
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler getRGRationalFXTNCDtls : " + api.toString() + "\n apiname : " + apiname, "RationalFX.java", "RationalFX_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");	
			
			HashMap<String,String> propMap = new HashMap<String,String>();
			
			try
			{
				propMap = intQryCntrl.getApiPropDetails(requestDto.getGroupId(),apiname);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getApiPropDetails() client : " + api.toString() ,"RationalFX.java", "RationalFX_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
							
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut			= propMap.get("readTimeOut")		== null ? "" : propMap.get("readTimeOut");
				connectionTimeOut	= propMap.get("connectionTimeOut")	== null ? "" : propMap.get("connectionTimeOut");
				api_key				= propMap.get("api_key")			== null ? "" : propMap.get("api_key");
			}
			else
			{
				Logger.log( "Api properties not found for client : " + api.toString() ,"RationalFX.java", "RationalFX_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			}
			
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"RationalFX.java", "RationalFX_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("api-key", api_key);
			
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), requestDto.getResponseID()));
			api.setReqPropertyMap(reqPropertyMap);
		
			ArrayList<String> reqValueList = new ArrayList<String>();

			reqValueList.add(requestDto.getAmountMin());
			reqValueList.add(requestDto.getAmountMax());
			reqValueList.add(requestDto.getFrequency());
			reqValueList.add(requestDto.getFircPurposeKYC());
			reqValueList.add("");
			reqValueList.add(requestDto.getFundsSource());
			reqValueList.add(requestDto.getFundsSourceOther());
			reqValueList.add(requestDto.getOccupation());
			reqValueList.add(requestDto.getSendCountry());
			reqValueList.add(requestDto.getRecvCountry());
			reqValueList.add(requestDto.getSendCurrency());
			reqValueList.add(requestDto.getRecvCurrency());
						
			api.setReqValueList(reqValueList);
			
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "RationalFX.java", "RationalFX_"+apiname, null, Logger.INFO,requestDto.getGroupId());
						
			api.setRequestBodyData();
						
			if("N".equals(api.getStopFlag()))
			{
				api.setReqValueList(reqValueList);
				res = api.executeApi();
			}
			else
			{
				status = "U";
				
				Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "RationalFX.java", "RationalFX_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res, "RationalFX.java", "RationalFX_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			String sendMail	= EnvProperties.getPropertyValue("RFX_API_MAIL_"+requestDto.getGroupId()) == null ? "" : EnvProperties.getPropertyValue("RFX_API_MAIL_"+requestDto.getGroupId());

			if(res != null && !res.equals(""))
			{
				String success = "", message = "", methodName = "", methodType = "", kycStatus = "", errorCode = "", error = "", requestStatus = "", responseStatus = "", kycId = "";

				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();

				if(res.contains("success"))
				{
					try 
					{
						JSONObject jsonObjectCob = new JSONObject(res);

						ArrayList ReqData = new ArrayList();
						ReqData.add(res);
						Map responseHm = trjsonp.readJSONRequestData(ReqData);	

						success		= (String)responseHm.get("success");
						message		= (String)responseHm.get("message");
						kycStatus	= (String)responseHm.get("status");
						errorCode	= (String)responseHm.get("errorCode");
						error		= (String)responseHm.get("error");

						respMap.put("success", success);
						respMap.put("message", message);
						
						if(kycStatus.contains("200"))
						{
							kycStatus = "Client KYC Successfully Done";
							status = "S";
						}
						else if(kycStatus.contains("403"))
						{
							kycStatus = "Client KYC Fail";
							
							String subjectCritical = " RFX CLIENT KYC API FAIL."; 
							String pageNameCritical = "RationalFX";
							String mailContentCritical = " RFX CLIENT KYC API FAIL FOR sendUserId : " + requestDto.getUserId();

							try
							{
								sendCriticalMail(subjectCritical, mailContentCritical, pageNameCritical, sendMail);
							}
							catch(Exception e)
							{
								Logger.log(" Exception while sendCriticalMail in " + pageNameCritical, "RationalFX.java", "RationalFX_"+apiname, e, Logger.CRITICAL,requestDto.getGroupId());
							}
						}
						else if(kycStatus.contains("400"))
						{
							kycStatus = "KYC already exists for this client";
							
							String subjectCritical = " RFX CLIENT KYC API FAIL"; 
							String pageNameCritical = "RationalFX";
							String mailContentCritical = " RFX CLIENT KYC API FAIL FOR sendUserId : " + requestDto.getUserId();

							try
							{
								sendCriticalMail(subjectCritical, mailContentCritical, pageNameCritical, sendMail);
							}
							catch(Exception e1)
							{
								Logger.log(" Exception while sendCriticalMail in " + pageNameCritical, "RationalFX.java", "RationalFX_"+apiname, e1, Logger.CRITICAL,requestDto.getGroupId());
							}
						}
						
						ArrayList ReqData1 = new ArrayList();
						ReqData1.add(res);
						Map res1 = trjsonp.readJSONRequestData(ReqData1);
						kycId	= (String)res1.get("response") == null ? "" : (String)res1.get("response");

						ReqData1 = new ArrayList();
						ReqData1.add(kycId);
						Map resFX   = trjsonp.readJSONRequestData(ReqData1);
						
						respMap.put("responseID", (String)resFX.get("id") == null ? "" : (String)resFX.get("id"));
					}	
					catch(Exception e)
					{
						Logger.log("\n sendUserId : " + requestDto.getSendUserId() + "\n Error in parsing RationalFX CLIENT TNC Response : ", "RationalFX.java", "RationalFX_"+apiname, e, Logger.CRITICAL,requestDto.getGroupId());
						
						String subjectCritical = " RFX CLIENT TNC API FAIL"; 
						String pageNameCritical = "RationalFX";
						String mailContentCritical = " RFX CLIENT TNC API FAIL FOR LoginId : " + requestDto.getSendUserId();

						try
						{
							sendCriticalMail(subjectCritical, mailContentCritical, pageNameCritical, sendMail);
						}
						catch(Exception e1)
						{
							Logger.log(" Exception while sendCriticalMail in " + pageNameCritical, "RationalFX.java", "RationalFX_"+apiname, e1, Logger.CRITICAL);
						}
					}
				}
				else if(res.contains("Error:2002") || res.contains("Error:2001"))
				{
					try
					{
						String subjectCritical = " RFX CLIENT TNC API FAIL"; 
						String pageNameCritical = "RationalFX";
						String mailContentCritical = " RFX CLIENT TNC API FAIL FOR LoginId : " + requestDto.getSendUserId();

						try
						{
							sendCriticalMail(subjectCritical, mailContentCritical, pageNameCritical, sendMail);
						}
						catch(Exception e)
						{
							Logger.log(" Exception while sendCriticalMail in " + pageNameCritical, "RationalFX.java", "RationalFX_"+apiname, e, Logger.CRITICAL);
						}
					}
					catch(Exception e)
					{
						Logger.log("\n sendUserId : " + requestDto.getSendUserId() + "\n Error In CLIENT TNC Responce : ", "RationalFX.java", "RationalFX_"+apiname, e, Logger.CRITICAL);
					}
				}
				else
				{
					try
					{
						String subjectCritical = " RFX CLIENT TNC API FAIL."; 
						String pageNameCritical = "RationalFX";
						String mailContentCritical = " RFX CLIENT TNC API FAIL FOR LoginId : " + requestDto.getSendUserId();

						try
						{
							sendCriticalMail(subjectCritical, mailContentCritical, pageNameCritical, sendMail);
						}
						catch(Exception e)
						{
							Logger.log(" Exception while sendCriticalMail in " + pageNameCritical, "RationalFX.java", "RationalFX_"+apiname, e, Logger.CRITICAL);
						}
					}
					catch(Exception e)
					{
						Logger.log("\n sendUserId : " + requestDto.getSendUserId() + "\n Error In CLIENT TNC Responce  : ", "RationalFX.java", "RationalFX_"+apiname, e, Logger.CRITICAL);
					}
				}

				respMap.put("status", "status");
				
				ArrayList RFXTNCList = new ArrayList();

				RFXTNCList.add(requestDto.getGroupId());			//0
				RFXTNCList.add(requestDto.getSendUserId());			//1
				RFXTNCList.add(requestDto.getSendUserId());			//2
				RFXTNCList.add("ClientKYC");		//3
				RFXTNCList.add(api.getRequestBody());	//4
				RFXTNCList.add(res);	//5
				RFXTNCList.add(success);			//6
				RFXTNCList.add(message);			//7
				RFXTNCList.add(respMap.get("responseID") == null ? "" : respMap.get("responseID"));			//8
				RFXTNCList.add(kycStatus);					//9
				RFXTNCList.add(errorCode);		//10
				RFXTNCList.add(error);			//11
				RFXTNCList.add(requestDto.getSendUserId());			//12
				RFXTNCList.add("");					//13
				
				int RFXTNCListInsertId	= -1;
				RGUserController rgCntrl = new RGUserController();

				try
				{
					RFXTNCListInsertId = rgCntrl.insertRationalFXData(RFXTNCList);
				}
				catch(Throwable t)
				{
					Logger.log(" LoginId : " + requestDto.getSendUserId() + " Error in calling CLIENT TNC insertRationalFXData : ", "RationalFX.java", "RationalFX_"+apiname, t, Logger.CRITICAL);
				}

				if(RFXTNCListInsertId != -1 )
				{
					Logger.log("\n sendUserId : " + requestDto.getSendUserId() + "  CLIENT TNC Record inserted Successfully ", "RationalFX.java", "RationalFX_"+apiname, null, Logger.INFO);
				}
				else
				{
					Logger.log("\n sendUserId : " + requestDto.getSendUserId() + "  Fail to insert CLIENT TNC Record ", "RationalFX.java", "RationalFX_"+apiname, null, Logger.INFO);
				}
			}
			else
			{
				Logger.log("\n sendUserId : " + requestDto.getSendUserId() + "     NO Response from RationalFX CLIENT TNC ", "RationalFX.java", "RationalFX_"+apiname, null, Logger.INFO);
			}
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "RationalFX.java", "RationalFX"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		return respMap;
	}
	
	public Map<String, String> getRGRFXDocUploadReq(RationalFXRequestDTO requestDto) throws Throwable
	{
		String documentTypeCode = requestDto.getDocumentTypeCode() == null ? "" : requestDto.getDocumentTypeCode();
		String category 		= requestDto.getCategory() == null ? "" : requestDto.getCategory();
		String fileName 		= requestDto.getFileNamePP() == null ? "" : requestDto.getFileNamePP();
		String filepath 		= requestDto.getFilePath() == null ? "" : requestDto.getFilePath();
		String groupId 			= requestDto.getGroupId() == null ? "" : requestDto.getGroupId();
		
		Map<String, String> parmas = new HashMap<String, String>(2);
		
		parmas.put("fileName", fileName);
		parmas.put("documentTypeCode", documentTypeCode);
		parmas.put("category", category);
		
		String fileMimeType = "image/jpeg", filefield = "file";
		
		String apiname = "DocUpload", res = "", status = "F", readTimeOut = "", connectionTimeOut = "", language = "", api_key = "", method = "POST", isCompany = "", isMainContact = "", urlTo = "", result = "";
		
		Map<String, String> respMap = new HashMap<String, String>();
		
		IntegrationsController intQryCntrl 	= new IntegrationsController();
				
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler getRGRFXDocUploadReq : " + api.toString() + "\n apiname : " + apiname, "RationalFX.java", "RationalFX_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");	
			
			HashMap<String,String> propMap = new HashMap<String,String>();
			
			try
			{
				propMap = intQryCntrl.getApiPropDetails(requestDto.getGroupId(),apiname);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getApiPropDetails() client : " + api.toString() ,"RationalFX.java", "RationalFX_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
							
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut			= propMap.get("readTimeOut")		== null ? "" : propMap.get("readTimeOut");
				connectionTimeOut	= propMap.get("connectionTimeOut")	== null ? "" : propMap.get("connectionTimeOut");
				api_key				= propMap.get("api_key")			== null ? "" : propMap.get("api_key");
			}
			else
			{
				Logger.log( "Api properties not found for client : " + api.toString() ,"RationalFX.java", "RationalFX_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			}
			
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"RationalFX.java", "RationalFX_"+apiname, null, Logger.INFO, requestDto.getGroupId());
						
			urlTo = java.text.MessageFormat.format(api.getApiUrl(), requestDto.getResponseID());	
			
			try
			{
				if(documentTypeCode == null)
					documentTypeCode = "PASSPORT";
				
				if(category == null)
					category = "A";
			}
			catch(Exception e) 
			{
				Logger.log("Error:20009 while reading command line arguments : \n"+e, "RationalFX.java", "RationalFX_"+apiname, e, Logger.CRITICAL, requestDto.getGroupId());
			}
		
			HttpURLConnection connection = null;
			DataOutputStream outputStream = null;
			InputStream inputStream = null;
	
			String twoHyphens = "--";
			String boundary = "*****" + Long.toString(System.currentTimeMillis()) + "*****";
			String lineEnd = "\r\n";
		
			int bytesRead, bytesAvailable, bufferSize;
			byte[] buffer;
			int maxBufferSize = 1 * 1024 * 1024;
	
			String[] q = filepath.split("/");
			int idx = q.length - 1;
			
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
				Logger.log("ERROR while ssl certificate executing Api call: ", "RationalFX.java", "RationalFX_"+apiname, ex, Logger.CRITICAL, groupId);
			}
			
			try
			{
				File file = new File(filepath);
				FileInputStream fileInputStream = new FileInputStream(file);
	
				connection = getHTTPConnection(urlTo);
	
				connection.setDoInput(true);
				connection.setDoOutput(true);
				connection.setUseCaches(false);
	
				connection.setRequestMethod("POST");
				connection.setRequestProperty("Connection", "Keep-Alive");
				connection.setRequestProperty("Content-Type", "multipart/form-data; boundary=" + boundary);
	
				connection.setRequestProperty("api-key", api_key);
				connection.setRequestProperty("test-auth", "true");
	
				outputStream = new DataOutputStream(connection.getOutputStream());
				outputStream.writeBytes(twoHyphens + boundary + lineEnd);
				outputStream.writeBytes("Content-Disposition: form-data; name=\"" + filefield + "\"; filename=\"" + q[idx] + "\"" + lineEnd);
				outputStream.writeBytes("Content-Type: " + fileMimeType + lineEnd);
				outputStream.writeBytes("Content-Transfer-Encoding: binary" + lineEnd);
	
				outputStream.writeBytes(lineEnd);
	
				bytesAvailable = fileInputStream.available();
				bufferSize = Math.min(bytesAvailable, maxBufferSize);
				buffer = new byte[bufferSize];
	
				bytesRead = fileInputStream.read(buffer, 0, bufferSize);
				
				Logger.log(" bytesRead : " , "RationalFX.java", "RationalFX_"+apiname, null, Logger.INFO, requestDto.getGroupId());
	
				while(bytesRead > 0)
				{
					outputStream.write(buffer, 0, bufferSize);
					bytesAvailable = fileInputStream.available();
					bufferSize = Math.min(bytesAvailable, maxBufferSize);
					bytesRead = fileInputStream.read(buffer, 0, bufferSize);
				}

				outputStream.writeBytes(lineEnd);
	
				// Upload POST Data
				Iterator<String> keys = parmas.keySet().iterator();
				
				while(keys.hasNext())
				{
					String key = keys.next();
					String value = parmas.get(key);
	
					outputStream.writeBytes(twoHyphens + boundary + lineEnd);
					outputStream.writeBytes("Content-Disposition: form-data; name=\"" + key + "\"" + lineEnd);
					outputStream.writeBytes("Content-Type: text/plain" + lineEnd);
					outputStream.writeBytes(lineEnd);
					outputStream.writeBytes(value);
					outputStream.writeBytes(lineEnd);
				}

				outputStream.writeBytes(twoHyphens + boundary + twoHyphens + lineEnd);
	
				Logger.log(" getResponseCode : " + connection.getResponseCode(), "RationalFX.java", "RationalFX_"+apiname, null, Logger.INFO, requestDto.getGroupId());
	
				if(200 != connection.getResponseCode()) 
				{
					throw new Exception("Failed to upload code:" + connection.getResponseCode() + " " + connection.getResponseMessage());
				}
	
				inputStream = connection.getInputStream();
	
				result = this.convertStreamToString(inputStream,apiname, requestDto.getGroupId());
	
				fileInputStream.close();
				inputStream.close();
				outputStream.flush();
				outputStream.close();	
			} 
			catch(Exception e) 
			{
				String subjectCritical = " XR ERROR IN DOC UPLOAD"; 
				String pageNameCritical = "RationalFX";
				String mailContentCritical = " XR ERROR IN DOC UPLOAD FOR URL : " + urlTo;
				String sendMail = "TRUE";
	
				try
				{
					sendCriticalMail(subjectCritical, mailContentCritical, pageNameCritical, sendMail);
				}
				catch(Exception e1)
				{
					Logger.log(" Exception while sendCriticalMail in " + pageNameCritical,"RationalFX.java", "RationalFX_"+apiname, e1, Logger.CRITICAL, requestDto.getGroupId());
				}
				Logger.log("Error in Doc Upload : " + e,"RationalFX.java", "RationalFX_"+apiname, e, Logger.CRITICAL, requestDto.getGroupId());
				throw new Exception(e);
			}
			
			String sendMail	= EnvProperties.getPropertyValue("RFX_API_MAIL_"+requestDto.getGroupId()) == null ? "" : EnvProperties.getPropertyValue("RFX_API_MAIL_"+requestDto.getGroupId());
			
			if(result != null && !result.equals(""))
			{
				String documentID = "";

				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonpDoc = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();

				if(result.contains("documentID"))
				{
					try 
					{
						ArrayList ReqData = new ArrayList();
						ReqData.add(result);
						Map responseHm = trjsonpDoc.readJSONRequestData(ReqData);	

						documentID = (String)responseHm.get("documentID") == null ? "" : (String)responseHm.get("documentID");
						
						respMap.put("documentID", documentID);
					}	
					catch(Exception e)
					{
						Logger.log("\n sendUserId : " + requestDto.getUserId() + "\n Error in parsing RationalFX Document Upload Response : ", "rfxUserKyc.java", "rfxUserKyc_service", e, Logger.CRITICAL,requestDto.getGroupId());
						
						String subjectCritical = " RFX CLIENT DOC UPLOAD API FAIL"; 
						String pageNameCritical = "RationalFX";
						String mailContentCritical = " RFX CLIENT DOC UPLOAD API FAIL FOR sendUserId : " + requestDto.getUserId();

						try
						{
							sendCriticalMail(subjectCritical, mailContentCritical, pageNameCritical, sendMail);
						}
						catch(Exception e1)
						{
							Logger.log(" Exception while sendCriticalMail in " + pageNameCritical, pageNameCritical+".jsp", "rfxUserKyc", e1, Logger.CRITICAL,requestDto.getGroupId());
						}
					}
				}
				else if(result.contains("Error:2002") || result.contains("Error:2001"))
				{
					try
					{
						String subjectCritical = " RFX CLIENT DOC UPLOAD API FAIL"; 
						String pageNameCritical = "RationalFX";
						String mailContentCritical = " RFX CLIENT DOC UPLOAD API FAIL FOR sendUserId : " + requestDto.getUserId();

						try
						{
							sendCriticalMail(subjectCritical, mailContentCritical, pageNameCritical, sendMail);
						}
						catch(Exception e)
						{
							Logger.log(" Exception while sendCriticalMail in " + pageNameCritical, pageNameCritical+".jsp", "rfxUserKyc", e, Logger.CRITICAL,requestDto.getGroupId());
						}
					}
					catch(Exception e)
					{
						Logger.log("\n sendUserId : " + requestDto.getUserId() + "\n Error In Document Upload Responce : ", "rfxUserKyc.java", "rfxUserKyc", e, Logger.CRITICAL,requestDto.getGroupId());
					}
				}
				else
				{
					try
					{
						String subjectCritical = " RFX CLIENT DOC UPLOAD API FAIL."; 
						String pageNameCritical = "RationalFX";
						String mailContentCritical = " RFX CLIENT DOC UPLOAD API FAIL FOR sendUserId : " + requestDto.getUserId();

						try
						{
							sendCriticalMail(subjectCritical, mailContentCritical, pageNameCritical, sendMail);
						}
						catch(Exception e)
						{
							Logger.log(" Exception while sendCriticalMail in " + pageNameCritical, pageNameCritical+".jsp", "rfxUserKyc_service", e, Logger.CRITICAL,requestDto.getGroupId());
						}
					}
					catch(Exception e)
					{
						Logger.log("\n sendUserId : " + requestDto.getUserId() + "\n Error In Document Upload Responce  : ", "rfxUserKyc.java", "rfxUserfxUserKyc_servicerKyc", e, Logger.CRITICAL,requestDto.getGroupId());
					}
				}
				
				respMap.put("status", status);
				
				ArrayList RFXList = new ArrayList();

				RFXList.add(requestDto.getGroupId());		//0
				RFXList.add(requestDto.getSendUserId());	//1
				RFXList.add(requestDto.getSendUserId());	//2
				RFXList.add(apiname);						//3
				RFXList.add((requestDto.getFileNamePP() == null ? "" : requestDto.getFileNamePP())+" "+"");		//4
				RFXList.add(result);			//5
				RFXList.add("");				//6
				RFXList.add("");				//7
				RFXList.add(documentID);		//8
				RFXList.add("");				//9
				RFXList.add("");				//10
				RFXList.add("");					//11
				RFXList.add(requestDto.getSendUserId());	//12
				RFXList.add("");					//13

				int RFXDocListInsertId	= -1;
				RGUserController rgUserCntrl = new RGUserController();
				
				try
				{
					RFXDocListInsertId = rgUserCntrl.insertRationalFXData(RFXList);
				}
				catch(Throwable t)
				{
					Logger.log(" LoginId : " + requestDto.getSendUserId() + "   Error in calling Client insertRationalFXData : ", "RationalFX.java", "RationalFX_"+apiname, t, Logger.CRITICAL);
				}

				if(RFXDocListInsertId != -1 )
				{
					Logger.log("\n LoginId : " + requestDto.getUserId() + "  Client Record inserted Successfully ", "rfxUserKyc.java", "rfxUserKyc_service", null, Logger.INFO,requestDto.getGroupId());
				}
				else
				{
					Logger.log("\n LoginId : " + requestDto.getUserId() + "  Fail to insert Client Record ", "rfxUserKyc.java", "rfxUserKyc_service", null, Logger.INFO,requestDto.getGroupId());
				}
			}
			else
			{
				Logger.log("\n LoginId : " + requestDto.getUserId() + "     NO Response from RationalFX Client API ", "rfxUserKyc.java", "rfxUserKyc_service", null, Logger.INFO,requestDto.getGroupId());
			}
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "RationalFX.java", "RationalFX"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}		

		return respMap;
	}

	protected HttpURLConnection getHTTPConnection(String astargetURL) throws IOException
	{
		HttpURLConnection connection = null;
		URL url = new URL(astargetURL);
		return connection = (HttpURLConnection)url.openConnection();
	}
	
	private String convertStreamToString(InputStream is, String apiname, String groupId)
	{
		BufferedReader reader = new BufferedReader(new InputStreamReader(is));
		StringBuilder sb = new StringBuilder();
	
		String line = null;
		try 
		{
			while((line = reader.readLine()) != null) 
			{
				sb.append(line);
			}
		}
		catch(IOException e)
		{
			Logger.log("Error 101 : " + e,"RationalFX.java", "RationalFX_"+apiname, e, Logger.CRITICAL, groupId);
		}
		finally
		{
			try
			{
				is.close();
			}
			catch(IOException e)
			{
				Logger.log("Error 102 : " + e, "RationalFX.java","RationalFX_"+apiname, e, Logger.CRITICAL,groupId);
			}
		}
		return sb.toString();
	}
}
