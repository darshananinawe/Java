package com.api.remitGuru.component.util;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import org.apache.commons.io.Charsets;
import org.apache.http.HttpEntity;
import org.apache.http.HttpHost;
import org.apache.http.NameValuePair;
import org.apache.http.auth.AuthScope;
import org.apache.http.auth.UsernamePasswordCredentials;
import org.apache.http.client.CredentialsProvider;
import org.apache.http.client.ResponseHandler;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.impl.client.BasicCredentialsProvider;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.util.EntityUtils;
import org.json.JSONObject;

import com.api.remitGuru.web.controller.AccountController;
import com.api.remitGuru.web.controller.IntegrationsController;
import com.api.remitGuru.web.controller.YodleeIntegrationsController;
import com.yodlee.soap.collections.Locale;
import com.yodlee.soap.collections.Map;
import com.yodlee.soap.collections.common.ArrayOfContentServiceInfo;
import com.yodlee.soap.collections.common.ArrayOfNVPair;
import com.yodlee.soap.collections.core.fundstransfer.transferaccountmanagement.ArrayOfTransferAccount;
import com.yodlee.soap.collections.core.verification.iav.ArrayOfInstantAccountVerificationMatchData;
import com.yodlee.soap.common.CobrandContext;
import com.yodlee.soap.common.ContentServiceInfo;
import com.yodlee.soap.common.Country;
import com.yodlee.soap.common.Money;
import com.yodlee.soap.common.UserContext;
import com.yodlee.soap.common.UserCredentials;
import com.yodlee.soap.core.fundstransfer.transferaccountmanagement.BankTransferAccount;
import com.yodlee.soap.core.fundstransfer.transferaccountmanagement.DFIAccount;
import com.yodlee.soap.core.fundstransfer.transferaccountmanagement.TransferAccount;
import com.yodlee.soap.core.fundstransfer.transferaccountmanagement.TransferAccountAlreadyExistsExceptionFault;
import com.yodlee.soap.core.fundstransfer.transferaccountmanagement.TransferAccountPrivilege;
import com.yodlee.soap.core.fundstransfer.transferaccountmanagement.transferaccountmanagement.TransferAccountManagement;
import com.yodlee.soap.core.fundstransfer.transferaccountmanagement.transferaccountmanagement.TransferAccountManagementServiceLocator;
import com.yodlee.soap.core.login.CobrandUserAccountLockedExceptionFault;
import com.yodlee.soap.core.login.InvalidCobrandCredentialsExceptionFault;
import com.yodlee.soap.core.login.UserInfo;
import com.yodlee.soap.core.login.cobrandlogin.CobrandLogin;
import com.yodlee.soap.core.login.cobrandlogin.CobrandLoginServiceLocator;
import com.yodlee.soap.core.login.login.Login;
import com.yodlee.soap.core.login.login.LoginServiceLocator;
import com.yodlee.soap.core.routingnumberservice.routingnumberservice.RoutingNumberService;
import com.yodlee.soap.core.routingnumberservice.routingnumberservice.RoutingNumberServiceServiceLocator;
import com.yodlee.soap.core.usermanagement.UserNameExistsExceptionFault;
import com.yodlee.soap.core.usermanagement.UserProfile;
import com.yodlee.soap.core.usermanagement.userregistration.UserRegistration;
import com.yodlee.soap.core.usermanagement.userregistration.UserRegistrationServiceLocator;
import com.yodlee.soap.core.verification.BankAccountVerificationData;
import com.yodlee.soap.core.verification.VerifiableAccount;
import com.yodlee.soap.core.verification.VerifiableAccountCategory;
import com.yodlee.soap.core.verification.VerifiableTargetAccount;
import com.yodlee.soap.core.verification.iav.InstantAccountVerificationMatchData;
import com.yodlee.soap.core.verification.instantaccountverificationservice.InstantAccountVerificationService;
import com.yodlee.soap.core.verification.instantaccountverificationservice.InstantAccountVerificationServiceServiceLocator;
import com.yodlee.soap.core.verification.verifiableaccountservice.VerifiableAccountService;
import com.yodlee.soap.core.verification.verifiableaccountservice.VerifiableAccountServiceServiceLocator;
import com.yodlee.soap.ext.login.CobrandPasswordCredentials;
import com.yodlee.soap.ext.login.SessionCredentials;
import com.yodlee.soap.ext.traversal.contentservicetraversal.ContentServiceTraversal;
import com.yodlee.soap.ext.traversal.contentservicetraversal.ContentServiceTraversalServiceLocator;
import com.yodlee.utils.URLUtil;

public class YodleeUtil 
{
	
	public ArrayList<String> generateYodleeUrl(String groupId, String achAccId, String userId)
	{
		ArrayList<String> yodResp = new ArrayList<String>();
		
		Logger.log("Yodlee process Started for groupId :"+groupId+": achAccId :"+achAccId+": userId :"+userId+":", "YodleeUtil.java", "YodleeUtil", null, Logger.INFO, groupId);
		
		String apiName = "Yodlee_SOAP";
		String yodleeApiStatus = "F", yodleeReqBody = "", itemAccountId = "", itemId = "", userSession = "", token = "", errorCode = "", errorMSg = "", transferAccountId = "";
		String cobrandLogin = "", cobrandUserLogin = "", cobrandPassword = "", cobrandUserPassword = "", soapServer = "", serviceVersion = "", applicationId = "", userPassword = "", ipAddress = "", appId = "", redReq = "", callBackUrl = "", yodleeUrl = "",host="",nonProxyhost="";
		String tokenGenUrl = "", tokenReqBody = "", tokenGenConnType = "", tokenGenConTimeOut = "", tokenGenReadTimeOut = "";
		String cobrandId = "", transferAccountType = "";
		String emailId = "", firstName = "", middleName = "", lastName = "", accountNo = "", transferAccountCategoryId = "1", routingNo = "", countryCode = "", currencyCode = "", accountHolder = "", accountType = "", sendUserId = "", sendLoginId = "", yodleeUserId = "" , yodleeUserPwd = "";
		String cobFlag = "N", regFlag = "N", loginFlag = "N", routingFlag = "N", transAccFlag = "N", fastlinkFlag = "N", prevTransferAccDelFlag = "N";
		boolean isIsIAVFastSupported = false;
		boolean alreayReg = false;
		String yodleeId = "-1";
		
		YodleeIntegrationsController yodIntgCntrl = new YodleeIntegrationsController();
		AccountController acntCntrl = new AccountController();
		
		ArrayList achAccDetails = new ArrayList();
		try
		{
			achAccDetails = acntCntrl.getACHAccHolderDetail(groupId, userId, achAccId);
		}
		catch(Throwable t)
		{	
			Logger.log("4003 Error while calling getACHAccountDetail for achAccId : " + achAccId, "YodleeUtil.java","YodleeUtil", t, Logger.CRITICAL, groupId);
		}
		
		if(null != achAccDetails && achAccDetails.size() > 0)
		{
			HashMap<String,String> propMap = new HashMap<String,String>();
			try
			{
				IntegrationsController intgCntrl = new IntegrationsController();
				propMap = intgCntrl.getApiPropDetails(groupId, apiName);
			}
			catch(Throwable t)
			{	
				Logger.log("4003 Error in Yodlee Api getApiPropDetails() for achAccId :"+achAccId + " apiName : " + apiName, "YodleeUtil.java","YodleeUtil", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("Integration Property details :"+propMap+":", "YodleeUtil.java","YodleeUtil", null, Logger.INFO, groupId);
					
			if(null != propMap && propMap.size() > 0)
			{
				cobrandLogin = propMap.get("COBRANDLOGIN")==  null  ? "" : propMap.get("COBRANDLOGIN");
				cobrandUserLogin = propMap.get("COBRANDUSERLOGIN")==  null  ? "" : propMap.get("COBRANDUSERLOGIN");
				cobrandPassword = propMap.get("COBRANDPASSWORD")==  null  ? "" : propMap.get("COBRANDPASSWORD");
				cobrandUserPassword = propMap.get("COBRANDUSERPASSWORD")==  null  ? "" : propMap.get("COBRANDUSERPASSWORD");
				soapServer = propMap.get("SOAPSERVER")==  null  ? "" : propMap.get("SOAPSERVER");
				serviceVersion = propMap.get("SERVICEVERSION")==  null  ? "" : propMap.get("SERVICEVERSION");
				applicationId = propMap.get("APPLICATIONID")==  null  ? "" : propMap.get("APPLICATIONID");
				userPassword = propMap.get("USERPASSWORD")==  null  ? "" : propMap.get("USERPASSWORD");
				ipAddress = propMap.get("IPADDRESS")==  null  ? "" : propMap.get("IPADDRESS");
				appId = propMap.get("APPID")==  null  ? "" : propMap.get("APPID");
				redReq = propMap.get("REDREQ")==  null  ? "" : propMap.get("REDREQ");
				callBackUrl = propMap.get("CALLBACKURL")==  null  ? "" : propMap.get("CALLBACKURL");
				yodleeUrl = propMap.get("YODLEEURL")==  null  ? "" : propMap.get("YODLEEURL");
				cobrandId = propMap.get("COBRANDID")==  null  ? "" : propMap.get("COBRANDID");
				tokenGenUrl = propMap.get("TOKENGENURL")==  null  ? "" : propMap.get("TOKENGENURL");
				
				tokenReqBody = propMap.get("TOKENREQBODY") ==  null  ? "" : propMap.get("TOKENREQBODY");
				tokenGenConnType = propMap.get("TOKENGENCONNTYPE") ==  null  ? "" : propMap.get("TOKENGENCONNTYPE");
				
				tokenGenConTimeOut = propMap.get("TOKENGENCONTIMEOUT") ==  null  ? "" : propMap.get("TOKENGENREADTIMEOUT");
				tokenGenReadTimeOut = propMap.get("TOKENGENREADTIMEOUT") ==  null  ? "" : propMap.get("TOKENGENREADTIMEOUT");
				host = propMap.get("azureproxy_host") ==  null  ? "" : propMap.get("azureproxy_host");
				nonProxyhost = propMap.get("nonProxyhost") == null  ? "" : propMap.get("nonProxyhost");
				int port = Integer.parseInt(propMap.get("azureproxy_port") ==  null  ? "0" : propMap.get("azureproxy_port"));
				
				Logger.log("port :"+port+": host :"+host +" nonProxyhost : " + nonProxyhost, "YodleeUtil.java","YodleeUtil", null, Logger.INFO, groupId);

				//transferAccountType = propMap.get("TRANSFERACCOUNTTYPE");
						
				String [] temp = (String[])achAccDetails.get(0);
				
				emailId 		= temp[6] == null ? "" : temp[6];
				//firstName 		= temp[3] == null ? "" : temp[3];
				//lastName 		= temp[5] == null ? "" : temp[5];
				accountNo 		= temp[1] == null ? "" : temp[1];
				routingNo 		= temp[2] == null ? "" : temp[2];
				
				countryCode 	= temp[9] == null ? "" : temp[9];
				currencyCode 	= temp[10] == null ? "" : temp[10];
				accountHolder 	= temp[11] == null ? "" : temp[11];
				accountType 	= temp[12] == null ? "" : temp[12];
				sendUserId 		= temp[7] == null ? "" : temp[7];
				sendLoginId 	= temp[8] == null ? "" : temp[8];
				
				if(accountType.equals("C"))
					transferAccountType="2";
				else if(accountType.equals("S"))
					transferAccountType="1";
				else
					transferAccountType="2";
				
				String yodpass = sendUserId;
				HashMap<String,String> mapp = new HashMap<String,String>();
				mapp.put("0", "A");mapp.put("1", "K");mapp.put("2", "P");mapp.put("3", "W");mapp.put("4", "S");
				mapp.put("5", "B");mapp.put("6", "Q");mapp.put("7", "U");mapp.put("8", "F");mapp.put("9", "L");
				String nPass = "";
				for(int i=0; i<yodpass.length(); i=i+1)
				{
					if(i %2 == 0)
					{
						
						nPass = nPass + (mapp.get(yodpass.substring(i, i+1)) == null ? yodpass.substring(i, i+1) : mapp.get(yodpass.substring(i, i+1)));
					} else {
						nPass = nPass + yodpass.substring(i, i+1);
					}
				}
				
				yodleeUserId = "ORP_" + sendUserId; //+"_"+sendLoginId;
				yodleeUserPwd = userPassword+nPass;
				
				String delimiter = " ";
				try
				{
					String[] splitStr = accountHolder.split(delimiter);
					
					if(splitStr.length == 1)
					{
						firstName  = splitStr[0];
					}
					if(splitStr.length == 2)
					{
						firstName  = splitStr[0];
						lastName   = splitStr[1];
					}
					else if(splitStr.length == 3)
					{
						firstName  = splitStr[0];
						middleName = splitStr[1];
						lastName   = splitStr[2];
					}
					else if(splitStr.length == 4)
					{
						firstName  = splitStr[0] + " " + splitStr[1];
						middleName = splitStr[2];
						lastName   = splitStr[3];
					}
				}
				catch(Throwable t)
				{
					firstName = accountHolder;
					Logger.log("Error : while spliting firstName : "+ t , "YodleeUtil.java", "YodleeUtil", t, Logger.CRITICAL);
				}
			
				Logger.log("Yodlee sender details emailId :"+emailId+": accountHolder :"+accountHolder+": firstName :"+firstName+": middleName :"+middleName+": lastName :"+lastName+": accountNo :"+accountNo+": routingNo :"+routingNo+":", "YodleeUtil.java","YodleeUtil", null, Logger.INFO, groupId);
				
				int insertResult = -1;
				ArrayList<String> senderData = new ArrayList<String>();
				
				try
				{
					EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
					
					senderData.add(groupId); //groupId
					senderData.add(userId); //userId
					senderData.add(sendLoginId); //sendLoginId
					senderData.add(achAccId); //achAccId
					senderData.add(encDec.encryptE(accountNo)); //accountNo
					senderData.add(routingNo); //routingNo
					senderData.add(accountType); //accountType
					senderData.add(encDec.encryptE(firstName)); //firstName
					senderData.add(encDec.encryptE(lastName)); //lastName
					senderData.add(encDec.encryptE(emailId)); //emailId
					senderData.add(yodleeUserId); //yodleeUserId
					senderData.add(encDec.encryptE(yodleeUserPwd)); //yodleeUserPwd
					senderData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
					senderData.add(countryCode); //countryCode
				
					Logger.log("before insertYodleeData for achAccId :" + achAccId,"YodleeUtil.java","YodleeUtil", null, Logger.INFO, groupId);
					
					insertResult = yodIntgCntrl.insertYodleeData(senderData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling insertYodleeData for achAccId :" + achAccId, "YodleeUtil.java", "YodleeUtil", t, Logger.CRITICAL, groupId);
				}
				
				if(insertResult > 0)
				{
					yodleeId = ""+insertResult;
					String tokenResp = "", tokenReq = "", contentServiceId = "", siteDisplayName = "", regSessionToken = "", cobrandSession = "";
					
					Logger.log("after insertYodleeData : yodleeId :"+yodleeId+": insertResult :"+insertResult + " for achAccId :" + achAccId, "YodleeUtil.java","YodleeUtil", null, Logger.INFO, groupId);
					
					try
					{
						System.setProperty("com.yodlee.soap.services.url", soapServer);
						System.setProperty("com.yodlee.soap.services.version", serviceVersion);	
						
						if(!"".equals(host))
						{
							/* New Code Added for Proxy */
							CloseableHttpClient client = null;
							HttpPost httpPost =  null;
							String username = "" , password = "";
					        try
					        {
					
					            CredentialsProvider credentialsProvider = new BasicCredentialsProvider();
					
					            credentialsProvider.setCredentials(new AuthScope(host, port),new UsernamePasswordCredentials(username, password));
					
					            HttpHost proxyHost = new HttpHost(host, port, "http");
					
					            HttpClientBuilder clientBuilder = HttpClients.custom();
					            clientBuilder= clientBuilder.setDefaultCredentialsProvider(credentialsProvider).setProxy(proxyHost);
					            client = clientBuilder.build();
					
					            //Setting the proxy
					            RequestConfig.Builder reqconfigconbuilder= RequestConfig.custom();
					            reqconfigconbuilder = reqconfigconbuilder.setProxy(proxyHost);
					            RequestConfig config = reqconfigconbuilder.build();
					
					            List<NameValuePair> form = new ArrayList<>();
					            form.add(new BasicNameValuePair("cobrandLogin", cobrandLogin));
					            form.add(new BasicNameValuePair("cobrandUserLogin", cobrandUserLogin));
					            form.add(new BasicNameValuePair("cobrandPassword", cobrandPassword));
					            form.add(new BasicNameValuePair("cobrandId", ""+cobrandId));
					            form.add(new BasicNameValuePair("applicationId", applicationId));
					            form.add(new BasicNameValuePair("ipAddress", ipAddress));
					            form.add(new BasicNameValuePair("host", host));
					            form.add(new BasicNameValuePair("port", ""+port));
					            //form.add(new BasicNameValuePair("locale", locale));
					            //form.add(new BasicNameValuePair("tncVersion", tncVersion));
					            
					            Logger.log("cobrandLogin :"+cobrandLogin+": cobrandUserLogin :"+cobrandUserLogin+": cobrandPassword :"+cobrandPassword+": cobrandId :"+cobrandId
					            		+": applicationId :"+applicationId+": ipAddress :"+ipAddress+": host :"+host+": port :"+port
					            		+": soapServer :"+soapServer+": serviceVersion :"+serviceVersion, "YodleeUtil.java","YodleeUtil", null, Logger.DEBUG, groupId);
					
					            UrlEncodedFormEntity entity = new UrlEncodedFormEntity(form, Charsets.UTF_8);
					
					            httpPost = new HttpPost(soapServer);
					            //httpPost.setConfig(config);
					            httpPost.setEntity(entity);
					            
					            Logger.log("in try block of yodlle", "YodleeUtil.java","YodleeUtil", null, Logger.INFO, groupId);
								
					        }
					        catch(Exception ex)
					        {
					            Logger.log("Error in Proxy Connection", "YodleeUtil.java", "YodleeUtil", ex, Logger.CRITICAL, groupId);
							}
					
					        try 
					        {
					        	Logger.log("in set property block of yodlle", "YodleeUtil.java","YodleeUtil", null, Logger.INFO, groupId);
									
					            System.setProperty("http.proxyHost", host);
					            System.setProperty("http.proxyPort", ""+port);
					            //System.setProperty("https.proxyHost", host);
					            //System.setProperty("https.proxyPort", ""+port);
					            System.setProperty("java.net.useSystemProxies","true");
					            System.setProperty("http.nonProxyHosts", nonProxyhost);
					
					        } 
					        catch (Exception e) 
					        {
					            // TODO: handle exception
					            Logger.log("Error in Third try block", "YodleeUtil.java", "YodleeUtil", e, Logger.CRITICAL, groupId);
					        }
					
					        ResponseHandler<String> responseHandler = response -> 
					        {
					            int statusCode = response.getStatusLine().getStatusCode();
					            Logger.log("statusCode:"+statusCode+ " for achAccId :" + achAccId, "YodleeUtil.java","YodleeUtil", null, Logger.INFO, groupId);
								
					
					            if(statusCode == 200) 
					            {
					                HttpEntity responseEntity = response.getEntity();
					                String res = EntityUtils.toString(responseEntity);
					
					                return res;
					
					            }
					            else if(statusCode == 400) 
					            {
					                HttpEntity responseEntity = response.getEntity();
					                String res = EntityUtils.toString(responseEntity);
					
					
					                return res;
					            }
					            else 
					            {
					                HttpEntity responseEntity = response.getEntity();
					                String res = EntityUtils.toString(responseEntity);
					
					                throw new RuntimeException("Error logging in user : Cause: Yodlee return non-success response code");
					            }
					        };
					
					        try
					        {
					            client.execute(httpPost,responseHandler);
					        }
					        catch (IOException e)
					        {
					        	Logger.log("InvalidCobrandCredentialsExceptionFault while registering yodlee url for achAccId :"+achAccId, "YodleeUtil.java", "YodleeUtil", e, Logger.CRITICAL, groupId);
							}
					        
					        Logger.log("after client execution", "YodleeUtil.java","YodleeUtil", null, Logger.INFO, groupId);
							
					
					        /* End of Proxy Code */
						}
				
						Long tncVersion = Long.valueOf(String.valueOf(2));
						Locale locale = new Locale();
						locale.setLanguage("en");
						
						CobrandContext cobCxt	= null;
						try
						{
							com.yodlee.soap.ext.login.CobrandPasswordCredentials cobCred = new CobrandPasswordCredentials();
							
							cobCred.setLoginName(cobrandLogin); 
							cobCred.setPassword(cobrandPassword);
							
							CobrandLoginServiceLocator cobrandLoginServiceLocator = new CobrandLoginServiceLocator();			
							cobrandLoginServiceLocator.setCobrandLoginServiceEndpointAddress(URLUtil.buildURL(cobrandLoginServiceLocator.getCobrandLoginServiceWSDDServiceName()));
							CobrandLogin cobrandLogin1 = cobrandLoginServiceLocator.getCobrandLoginService();			
							cobCxt	= cobrandLogin1.loginCobrand(Long.parseLong(cobrandId), applicationId, locale, tncVersion, cobCred);
							cobrandSession = ((SessionCredentials) cobCxt.getCobrandConversationCredentials()).getSessionToken();
						}
						catch(InvalidCobrandCredentialsExceptionFault ue)
						{
							errorCode = "InvalidCobrandCredentialsExceptionFault";
							errorMSg = "Invalid Cobrand Credentials";
							Logger.log("InvalidCobrandCredentialsExceptionFault while registering yodlee url for achAccId :"+achAccId, "YodleeUtil.java", "YodleeUtil", ue, Logger.CRITICAL, groupId);
						}
						catch(CobrandUserAccountLockedExceptionFault ue)
						{
							errorCode = "CobrandUserAccountLockedExceptionFault";
							errorMSg = "Cobrand Account Locked";
							Logger.log("CobrandUserAccountLockedExceptionFault while registering yodlee url for achAccId :"+achAccId, "YodleeUtil.java", "YodleeUtil", ue, Logger.CRITICAL, groupId);
						}						 
						catch(Throwable t)
						{
							errorCode = ""+t;
							errorMSg = "Error in creating cobrand session";
							Logger.log("Error in creating cobrand session for achAccId :"+achAccId, "YodleeUtil.java", "YodleeUtil", t, Logger.CRITICAL, groupId);
						}	
						
						Logger.log("Cobrand sessionid for achAccId :"+achAccId+": cobrandSession :"+cobrandSession+":", "YodleeUtil.java", "YodleeUtil", null, Logger.INFO, groupId);
						
						if(!"".equals(cobrandSession)) 
						{
							cobFlag = "Y";
							try
							{
								RoutingNumberServiceServiceLocator routingNumberServiceServiceLocator = new RoutingNumberServiceServiceLocator();
								routingNumberServiceServiceLocator.setRoutingNumberServiceEndpointAddress(URLUtil.buildURL(routingNumberServiceServiceLocator.getRoutingNumberServiceWSDDServiceName()));
								RoutingNumberService routingNumberService =  routingNumberServiceServiceLocator.getRoutingNumberService();
								
								ArrayOfContentServiceInfo contentServiceInfo1;
								ContentServiceInfo serviceInfo;
								if("CA".equals(countryCode)) {
									contentServiceInfo1 = routingNumberService.getContentServiceInfos(cobCxt, routingNo, Country.CA);
									serviceInfo = contentServiceInfo1.getElements(0);
									contentServiceId = ""+serviceInfo.getContentServiceId();
									siteDisplayName = serviceInfo.getSiteDisplayName();
								} else if("US".equals(countryCode)) {
									contentServiceInfo1 = routingNumberService.getContentServiceInfos(cobCxt, routingNo, Country.US);
									serviceInfo = contentServiceInfo1.getElements(0);
									contentServiceId = ""+serviceInfo.getContentServiceId();
									siteDisplayName = serviceInfo.getSiteDisplayName();
								}
							}
							catch(Throwable t)
							{
								errorCode = ""+t;
								errorMSg =  "Invalid Routing Number Exception";
								Logger.log("Error while calling RoutingNumberServiceServiceLocator", "YodleeUtil.java", "YodleeUtil", t, Logger.CRITICAL, groupId);
							}
							Logger.log("Routing details for achAccId :"+achAccId+": routingNumber :"+routingNo+": contentServiceId :"+contentServiceId+": SiteDisplayName :"+siteDisplayName+":", "YodleeUtil.java", "YodleeUtil", null, Logger.INFO, groupId);
							
							if(!"".equals(contentServiceId))
							{
								routingFlag = "Y";
								try
								{
									ContentServiceTraversalServiceLocator contentServiceTraversalServiceLocator = new ContentServiceTraversalServiceLocator();
									contentServiceTraversalServiceLocator.setContentServiceTraversalServiceEndpointAddress(URLUtil.buildURL(contentServiceTraversalServiceLocator.getContentServiceTraversalServiceWSDDServiceName()));
									ContentServiceTraversal contentServiceTraversal = contentServiceTraversalServiceLocator.getContentServiceTraversalService();
									ContentServiceInfo contentServiceInfo = contentServiceTraversal.getContentServiceInfo(cobCxt, Long.parseLong(contentServiceId));
									Logger.log("isIsIAVFastSupported :"+contentServiceInfo.isIsIAVFastSupported()+": ContentServiceDisplayName :"+contentServiceInfo.getContentServiceDisplayName()+":", "YodleeUtil.java", "YodleeUtil", null, Logger.INFO, groupId);
									isIsIAVFastSupported = contentServiceInfo.isIsIAVFastSupported();
								}
								catch(Throwable t)
								{
									errorCode = ""+t;
									errorMSg =  "Invalid Content Service Id Exception";
									Logger.log("Error while calling RoutingNumberServiceServiceLocator", "YodleeUtil.java", "YodleeUtil", t, Logger.CRITICAL, groupId);
								}
								Logger.log("ContentServiceTraversalServiceLocator details for achAccId :"+achAccId+": isIsIAVFastSupported :"+isIsIAVFastSupported+":", "YodleeUtil.java", "YodleeUtil", null, Logger.INFO, groupId);
							
								if(isIsIAVFastSupported)
								{
									routingFlag = "Y";
									
									cobCxt.setIpAddress(ipAddress);
									com.yodlee.soap.ext.login.PasswordCredentials credentials = new com.yodlee.soap.ext.login.PasswordCredentials(); 
									credentials.setLoginName(yodleeUserId);
									credentials.setPassword(yodleeUserPwd);
									
									UserCredentials userCredentials = credentials;
									
									ArrayOfNVPair arrayOfNVPair = new ArrayOfNVPair();
									
									com.yodlee.soap.collections.Entry emailEntry = new com.yodlee.soap.collections.Entry();
									emailEntry.setKey("EMAIL_ADDRESS");
									emailEntry.setValue(emailId);
									com.yodlee.soap.collections.Entry fnameEntry = new com.yodlee.soap.collections.Entry();
									fnameEntry.setKey("FIRST_NAME");
									fnameEntry.setValue(firstName);
									com.yodlee.soap.collections.Entry lnameEntry = new com.yodlee.soap.collections.Entry();
									lnameEntry.setKey("LAST_NAME");
									lnameEntry.setValue(lastName);
									com.yodlee.soap.collections.Entry[] entry3 = new com.yodlee.soap.collections.Entry[3];
									entry3[0] = emailEntry;
									entry3[1] = fnameEntry;
									entry3[2] = lnameEntry;
									
									Map map = new Map();
									map.setTable(entry3);
									UserProfile  userProfile = new UserProfile();
									userProfile.setValues(map);
									
									try
									{
										UserRegistrationServiceLocator registrationServiceLocator = new UserRegistrationServiceLocator();
										registrationServiceLocator.setUserRegistrationServiceEndpointAddress(URLUtil.buildURL(registrationServiceLocator.getUserRegistrationServiceWSDDServiceName()));
										UserRegistration userRegistration = registrationServiceLocator.getUserRegistrationService();
										UserInfo userInfo  = userRegistration.register3(cobCxt, userCredentials, userProfile, arrayOfNVPair);
										UserContext regUserContext = userInfo.getUserContext();
										SessionCredentials regSessionCred = (SessionCredentials) regUserContext.getConversationCredentials();
										regSessionToken = regSessionCred.getSessionToken();
										regFlag = "Y";
									}
									catch(UserNameExistsExceptionFault ue)
									{
										alreayReg = true;
										errorCode = ""+ue;
										errorMSg = "User Name Already Exists";
										Logger.log("UserNameExistsExceptionFault while registering yodlee url for achAccId :"+achAccId, "YodleeUtil.java", "YodleeUtil", ue, Logger.CRITICAL, groupId);
									}
									catch(Throwable t)
									{
										errorCode = ""+t;
										errorMSg = "Error in User Registration";
										Logger.log("Error while registering yodlee url for achAccId :"+achAccId, "YodleeUtil.java", "YodleeUtil", t, Logger.CRITICAL, groupId);
									}
									
									Logger.log("Registration session token for achAccId :"+achAccId+": regSessionToken :"+ regSessionToken+": alreayReg :"+alreayReg+":", "YodleeUtil.java", "YodleeUtil", null, Logger.INFO, groupId);
									
									if(!"".equals(regSessionToken) || alreayReg) 
									{
										UserInfo loginUserInfo = null;
										
										try
										{
											LoginServiceLocator loginServiceLocator = new LoginServiceLocator();
											loginServiceLocator.setLoginServiceEndpointAddress(URLUtil.buildURL(loginServiceLocator.getLoginServiceWSDDServiceName()));
											Login login = loginServiceLocator.getLoginService();
											loginUserInfo = login.login2(cobCxt, credentials);
											UserContext userContext = loginUserInfo.getUserContext();
											userSession = ((SessionCredentials) userContext.getConversationCredentials()).getSessionToken();
										}
										catch(Throwable t)
										{
											errorCode = ""+t;
											errorMSg = "Error in User Login";
											Logger.log("Error while Login for achAccId :"+achAccId, "YodleeUtil.java", "YodleeUtil", t, Logger.CRITICAL, groupId);
										}
										
										Logger.log("User Login session for achAccId :"+achAccId, "YodleeUtil.java", "YodleeUtil", null, Logger.INFO, groupId);
										
										if(!"".equals(userSession)) 
										{
											loginFlag = "Y";
											Logger.log("Routing details for achAccId :"+achAccId+": routingNumber :"+routingNo+": contentServiceId :"+contentServiceId+": SiteDisplayName :"+siteDisplayName+":", "YodleeUtil.java", "YodleeUtil", null, Logger.INFO, groupId);
											
											if(!"".equals(contentServiceId))
											{
												if(isIsIAVFastSupported)
												{
													DFIAccount dfiAccount = new DFIAccount();
													dfiAccount.setAdditionalAttribute(false);
													dfiAccount.setDfiAccountType(2);
													dfiAccount.setAccountNumber(accountNo);//4345678789
													dfiAccount.setRoutingNumber(routingNo);//000999999
													dfiAccount.setIsVerified(false);
													
													BankTransferAccount bankTransferAccount = new BankTransferAccount();
													bankTransferAccount.setDfiAccount(dfiAccount);
													bankTransferAccount.setTransferAccountType(Integer.parseInt(transferAccountType));
													bankTransferAccount.setTransferAccountCategoryId(Long.parseLong(transferAccountCategoryId));
													bankTransferAccount.setIsDisabled(false);
													bankTransferAccount.setTransferAccountPrivilege(TransferAccountPrivilege.DEBIT_ONLY);
													
													bankTransferAccount.setContentServiceId(Long.parseLong(contentServiceId));
													
													TransferAccount tfa = bankTransferAccount;
													
													//TransferAccountAlreadyExistsExceptionFaultMessage
													
													for(int tfiAccLoop = 0; tfiAccLoop < 2; tfiAccLoop++)
													{	
					
														try
														{
															TransferAccountManagementServiceLocator transferAccountManagementServiceLocator = new TransferAccountManagementServiceLocator();
															transferAccountManagementServiceLocator.setTransferAccountManagementServiceEndpointAddress(URLUtil.buildURL(transferAccountManagementServiceLocator.getTransferAccountManagementServiceWSDDServiceName()));
															TransferAccountManagement managementService = transferAccountManagementServiceLocator.getTransferAccountManagementService();
															TransferAccount transferAccount = managementService.addTransferAccount(loginUserInfo.getUserContext(), tfa);
															itemAccountId = ""+transferAccount.getItemAccountId();
															itemId = "" + transferAccount.getItemId();
															
															Logger.log("TFAccount Index :"+tfiAccLoop+": TransferAccountManagementServiceLocator details for achAccId :"+achAccId+": ItemAccount Id : :"+transferAccount.getItemAccountId()
															+": IsVerified :"+transferAccount.getIsVerified()+": TransferAccountId :"+transferAccount.getTransferAccountId()+
															": ItemId"+transferAccount.getItemId()+":", "YodleeUtil.java", "YodleeUtil", null, Logger.INFO, groupId);
															
															transferAccountId = ""+transferAccount.getTransferAccountId();
															break;
														}
														catch(TransferAccountAlreadyExistsExceptionFault tf)
														{
															errorCode = ""+tf;
															errorMSg = "Transfer Account Already Exists";
															Logger.log("TransferAccountAlreadyExistsExceptionFault while calling addTransferAccount at index :"+tfiAccLoop+": for achAccId :"+achAccId+":", "YodleeUtil.java", "YodleeUtil", tf, Logger.CRITICAL, groupId);
															boolean delFlag = getTransferAccountIdAndRemove(loginUserInfo.getUserContext(), groupId, achAccId, accountNo, routingNo);
															Logger.log("Delete Transfer Account at index :"+tfiAccLoop+": for achAccId :"+achAccId+": delFlag :"+delFlag+":", "YodleeUtil.java", "YodleeUtil", tf, Logger.CRITICAL, groupId);
															
															if(!delFlag)
																break;
															else
																prevTransferAccDelFlag = "Y";
														}
														catch(Throwable t)
														{
															errorCode = ""+t;
															errorMSg = "Error while adding transfer account";
															Logger.log("Error while calling TransferAccountManagementServiceLocator while addig account for achAccId :"+achAccId+": at tfiAccLoop :"+tfiAccLoop+":", "YodleeUtil.java", "YodleeUtil", t, Logger.CRITICAL, groupId);
															break;
														}
													}
													Logger.log("TransferAccountManagementServiceLocator details for achAccId :"+achAccId+": ItemAccount Id : :"+itemAccountId+":", "YodleeUtil.java", "YodleeUtil", null, Logger.INFO, groupId);
													
													if(!"".equals(itemAccountId))
													{
														transAccFlag = "Y";
														try
														{
															//tokenReq = "cobSessionToken="+cobrandSession+"&finAppId=10003620&rsession="+userSession;
															tokenResp = excuteTokenRequest(groupId, ""+itemAccountId, cobrandSession, userSession, regSessionToken, tokenGenUrl, tokenReqBody, appId, tokenGenConnType, tokenGenConTimeOut, tokenGenReadTimeOut);
															token = getFinAppToken(groupId, tokenResp);
															fastlinkFlag = "Y";
														}
														catch(Throwable t)
														{
															errorCode = ""+t;
															errorMSg = "Error while getting IAV Token.";
															Logger.log("Error while getting finapp token", "YodleeUtil.java", "YodleeUtil", t, Logger.CRITICAL, groupId);
														}
														Logger.log("Finapp details for achAccId :"+achAccId+": Resp :"+tokenResp+":", "YodleeUtil.java", "YodleeUtil", null, Logger.INFO, groupId);
														
														if(!"".equals(tokenResp)) 
														{
															yodleeApiStatus = "S";
															yodleeReqBody = "app="+appId+"&redirectReq="+redReq+"&rsession="
																	+RGUtil.urlEncoder(userSession)+
																	"&extraParams="+RGUtil.urlEncoder(callBackUrl)+
																	"&token="+RGUtil.urlEncoder(token);
															
															Logger.log("Yodlee URL details for achAccId :"+achAccId+": yodleeUrl :"+yodleeUrl+": yodleeReqBody :"+yodleeReqBody+":", "YodleeUtil.java", "YodleeUtil", null, Logger.INFO, groupId);
														}
														else
														{
															errorCode = "IAV_TOKEN_NOT_CREATED";
															errorMSg = "Error while getting IAV Token";
														}
													}
												}
												else
												{
													errorCode = "IAV not supported";
													errorMSg =  "IAV not supported";
													Logger.log("IAV not supported for achAccId : "+achAccId, "YodleeUtil.java", "YodleeUtil", null, Logger.CRITICAL, groupId);
												}
											}
											else
											{
												errorCode = "Routing Number not supported";
												errorMSg =  "Routing Number not supported";
												Logger.log("Routing Number not supported for achAccId : "+achAccId, "YodleeUtil.java", "YodleeUtil", null, Logger.CRITICAL, groupId);
											}
										}
										else
										{
											Logger.log("User Login session token generation failed for achAccId :"+achAccId+": userSession :"+userSession+":", "YodleeUtil.java", "YodleeUtil", null, Logger.INFO, groupId);
										}
									}
									else
									{
										Logger.log("Registration session token generation failed for achAccId :"+achAccId, "YodleeUtil.java", "YodleeUtil", null, Logger.INFO, groupId);
									}
								}
								else
								{
									Logger.log("IAV not supported for achAccId :"+achAccId+": routingNo :"+routingNo+": contentServiceId :"+contentServiceId+":", "YodleeUtil.java", "YodleeUtil", null, Logger.INFO, groupId);
								}
							}
							else
							{
								Logger.log("Routing number not avaiable for achAccId :"+achAccId+": routingNo :"+routingNo+":", "YodleeUtil.java", "YodleeUtil", null, Logger.INFO, groupId);
							}
						}
						else
						{
							Logger.log("Cobrand sessionid generation failed for achAccId :"+achAccId+": cobrandSession :"+cobrandSession+":", "YodleeUtil.java", "YodleeUtil", null, Logger.INFO, groupId);
						}
					}
					catch(Throwable t)
					{
						errorCode = ""+t;
						errorMSg = errorMSg + " Error in getting Yodlee url";
						Logger.log("Error while generating yodlee url", "YodleeUtil.java", "YodleeUtil", t, Logger.CRITICAL, groupId);
					}
					finally
					{
						System.setProperty("com.yodlee.soap.services.url", "");
						System.setProperty("com.yodlee.soap.services.version", "");	
					}
					
					if(!"".equals(errorCode)) {
						if(errorCode.length() > 500) {
							Logger.log("Errorcode for achAccId :"+achAccId+": and errorCode :"+errorCode+":", "YodleeUtil.java", "YodleeUtil", null, Logger.CRITICAL, groupId);
							errorCode = errorCode.substring(0, 450);
						}
					}
					
					yodResp.add(yodleeApiStatus);
					yodResp.add(itemAccountId);
					yodResp.add(userSession);
					yodResp.add(token);
					yodResp.add(yodleeUrl);
					yodResp.add(yodleeReqBody);//5
					yodResp.add(callBackUrl);
					yodResp.add(appId);
					yodResp.add(errorMSg);
					yodResp.add(errorCode);
					yodResp.add(yodleeId);//10
					
					Logger.log("Yodlee process Ended for groupId :"+groupId+": achAccId :"+achAccId+": userId :"+userId+": yodResp :"+yodResp+":", "YodleeUtil.java", "YodleeUtil", null, Logger.INFO, groupId);
					
					senderData = new ArrayList<String>();
					
					senderData.add(groupId); //0
					senderData.add(userId); //1
					senderData.add(yodleeId); //2
					senderData.add(cobrandId); //3
					senderData.add(appId); //4
					senderData.add(token); //5
					senderData.add(""); //6	callBackUrl
					senderData.add(itemAccountId); //7
					senderData.add(yodleeApiStatus); //8
					senderData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//9
					senderData.add(transferAccountId); //10
					senderData.add(itemId);//11	
					
					senderData.add(cobrandSession);//12
					senderData.add(regSessionToken);//13
					senderData.add(alreayReg ? "Y" : "N");//14
					senderData.add(userSession);//15
					senderData.add(contentServiceId);//16
					senderData.add(siteDisplayName);//17
					senderData.add((isIsIAVFastSupported) ? "Y" : "N");//18
					senderData.add(tokenResp);//19
					senderData.add(errorCode);//20
					senderData.add(errorMSg);//21
					
					senderData.add(cobFlag);//22
					senderData.add(regFlag);//23
					senderData.add(loginFlag);//24
					senderData.add(routingFlag);//25
					senderData.add(transAccFlag);//26
					senderData.add(fastlinkFlag);//27
					senderData.add(tokenReq);//28
					senderData.add(prevTransferAccDelFlag);//29
					
					int updResult = -1;
					try
					{
						updResult = yodIntgCntrl.updateYodleeData(senderData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateYodleeData senderData : " + senderData, "YodleeUtil.java", "YodleeUtil", t, Logger.CRITICAL, groupId);
					}
					
					Logger.log("Final Status yodleeId :"+yodleeId+": updResult :"+updResult + " senderData : " + senderData,"YodleeUtil.java","YodleeUtil", null, Logger.INFO, groupId);
				}
				else
				{
					Logger.log("Error in logging request for achAccId :"+achAccId+": userId :"+userId,"YodleeUtil.java","YodleeUtil", null, Logger.INFO, groupId);
				}
			}
			else
			{
				Logger.log("No Property details found for achAccId :"+achAccId + " apiName : " + apiName, "YodleeUtil.java","YodleeUtil", null, Logger.INFO, groupId);
			}
		}
		else
		{
			Logger.log("Invalid achAccId :"+achAccId+": userId :"+userId,"YodleeUtil.java","YodleeUtil", null, Logger.INFO, groupId);
		}
		
		return yodResp;
	}
	
	public String getFinAppToken(String groupId, String tokenResp)
	{
		String token = "";
		
		try
		{
			ArrayList reqData = new ArrayList();
			reqData.add(tokenResp);
			
			HashMap requestDataHm = readJSONRequestData(groupId, reqData);
			String finappAuthenticationInfos = (String) requestDataHm.get("finappAuthenticationInfos");
			
			reqData.set(0, finappAuthenticationInfos.substring(1, finappAuthenticationInfos.length()-1));
			
			requestDataHm = readJSONRequestData(groupId, reqData);
			token = (String)requestDataHm.get("token");
		}
		catch(Throwable t)
		{
			Logger.log("Error in getFinAppToken", "YodleeUtil.java", "YodleeUtil", t, Logger.CRITICAL, groupId);
		}
		
		return token;
	}
	
	public static HashMap readJSONRequestData(String groupId, ArrayList reqData)
	{
		HashMap requestDataHm	= new HashMap();

		JSONObject jsonPacket =null;

	 	try
	 	{
	 		jsonPacket = new JSONObject((String)reqData.get(0));
	 		 	
			if(jsonPacket != null)
			{		
				java.util.Iterator itr = jsonPacket.keys();
				
				while(itr.hasNext())
				{
					String tmpKey = (String)itr.next();
					String jPacket= (String) jsonPacket.get(tmpKey).toString();
							
					requestDataHm.put(tmpKey, jPacket.replaceAll("\\s+", " ").trim());
				}
			}			
		}
	 	catch(Throwable t)
		{
	 		Logger.log("Error in readJSONRequestData", "YodleeUtil.java", "YodleeUtil", t, Logger.CRITICAL, groupId);
		}

		return requestDataHm;		
	}
	
	public static String excuteTokenRequest(String groupId, String itemAccId, String cobSession, String userSession, String regSession, String tokenGenUrl, String tokenReqBody, String finAppId, String tokenGenConnType, String tokenGenConTimeOut, String tokenGenReadTimeOut)
	{
		StringBuffer response = new StringBuffer();
		Logger.log("Api call started for itemAccId :"+itemAccId+":", "YodleeUtil.java", "YodleeUtil", null, Logger.INFO, groupId);
		java.net.HttpURLConnection connection = null;
		URL url;
		
		try
		{
			//String apiUrl = "https://icicibankm2ireststage.yodlee.com/services/srest/iciciiav/v1.0/authenticator/token";
			String reqMethod = "POST";
			
			url = new java.net.URL(tokenGenUrl);
			connection = (java.net.HttpURLConnection)url.openConnection();
			connection.setRequestMethod(reqMethod);
			connection.setConnectTimeout(Integer.parseInt("".equals(tokenGenConTimeOut) ? "5000" : tokenGenConTimeOut));
			connection.setReadTimeout(Integer.parseInt("".equals(tokenGenReadTimeOut) ? "5000" : tokenGenReadTimeOut));
			
			
			if("POST".equals(reqMethod))
			{
				connection.setDoOutput(true);
				connection.setRequestMethod(reqMethod);
				if(null != tokenGenConnType && !"".equals(tokenGenConnType))
				{
					connection.setRequestProperty("Content-Type", tokenGenConnType);
				}

				DataOutputStream wr = new DataOutputStream(connection.getOutputStream());

				//String reqBody = "";
				
				//reqBody = "cobSessionToken="+cobSession+"&finAppId=10003620&rsession="+userSession;
				
				
				tokenReqBody = tokenReqBody.replace("{0}", cobSession);
				tokenReqBody = tokenReqBody.replace("{1}", finAppId);
				tokenReqBody = tokenReqBody.replace("{2}", userSession);
				
				wr.writeBytes(tokenReqBody);
				wr.flush();
				wr.close();
			}
			
			//Get Response
			//need to check wheter we get error stream in case of connection timeout
			Logger.log("Api call responseCode for itemAccId :"+itemAccId+": respCode :"+connection.getResponseCode()+":", "YodleeUtil.java", "YodleeUtil", null, Logger.INFO, groupId);
			InputStream is = null;
			if (connection.getResponseCode() >= 400)
			{
				is = connection.getErrorStream();
			}
			else
			{
				is = connection.getInputStream();
			}
			
			BufferedReader rd = new BufferedReader(new InputStreamReader(is));
			String line;
			
			while((line = rd.readLine()) != null)
			{
				response.append(line);
				//response.append('\n');
			}
			Logger.log("Api call response for itemAccId :"+itemAccId+": response :"+response+":", "YodleeUtil.java", "YodleeUtil", null, Logger.INFO, groupId);
			
			try
			{
				if(rd != null)
					rd.close();
			}
			catch(Throwable t)
			{
				Logger.log("Error while closing reader", "YodleeUtil.java", "YodleeUtil", t, Logger.CRITICAL, groupId);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in excuteTokenRequest", "YodleeUtil.java", "YodleeUtil", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			if(connection != null)
				connection.disconnect();
		}

		return response.toString();
	}

	public ArrayList<String> verifyYodleeRes(String groupId, String sendUserId, String achAccId)
	{
		ArrayList<String> yodVerficationStatus = new ArrayList<String>();
		
		String apiName = "Yodlee_SOAP";
		
		String cobrandLogin = "", cobrandPassword = "", cobrandId = "", applicationId ="", userPassword = "", soapServer = "", serviceVersion = "";
		String yodleeId = "", accountNo = "",  routingNo = "", countryCode = "",  accountType = "", yodleeUserId = "" , yodleeUserPwd = "", transferAccId = "", itemAccountId = "";
		boolean delAccFlag = false;
		String matchingVerificationDataFlag = "N", dfiAccountRes = "", targetAccountIdRes = "";
		String iavMatchCodeDescriptionRes = "", iavMatchCodeRes = "", accountNumberRes = "", accountNameRes = "", currencyCodeRes ="", amountRes = "", fullNameRes = ""; 
		
		String errorMsg = "", userSession = "", respMsg = "FAILED", respDesc = "", errorCode = "";
		
		YodleeIntegrationsController yodIntgCntrl = new YodleeIntegrationsController();
		ArrayList yodleAccData = new ArrayList();
		
		Logger.log("Yodlee Status Check Started for groupId :"+groupId+": achAccId :"+achAccId+":sendUserId : " + sendUserId, "YodleeUtil.java","YodleeUtil", null, Logger.INFO, groupId);
		
		try
		{
			YodleeIntegrationsController yodCntrl = new YodleeIntegrationsController();
			yodleAccData = yodCntrl.getTxnYodleeData(groupId, sendUserId, achAccId);
		}
		catch(Throwable t)
		{	
			Logger.log("4003 Error while calling Yodlee Api getTxnYodleeData() for achAccId : " + achAccId + " sendUserId : " + sendUserId, "YodleeUtil.java","YodleeUtil", t, Logger.CRITICAL, groupId);
		}
		
		if(null != yodleAccData && yodleAccData.size() > 0)
		{
			HashMap<String,String> propMap = new HashMap<String,String>();
			try
			{
				IntegrationsController intgCntrl = new IntegrationsController();
				propMap = intgCntrl.getApiPropDetails(groupId, apiName);
			}
			catch(Throwable t)
			{	
				Logger.log("4003 Error while calling Yodlee Api getApiPropDetails() for achAccId : " + achAccId + " sendUserId : " + sendUserId, "YodleeUtil.java","YodleeUtil", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("Integration Property details :"+propMap+":", "YodleeUtil.java","YodleeUtil", null, Logger.INFO, groupId);
			
			if(null != propMap && propMap.size() > 0)
			{
				cobrandLogin = propMap.get("COBRANDLOGIN");
				cobrandPassword = propMap.get("COBRANDPASSWORD");
				cobrandId = propMap.get("COBRANDID");
				applicationId = propMap.get("APPLICATIONID");
				userPassword = propMap.get("USERPASSWORD");
				soapServer = propMap.get("SOAPSERVER");
				serviceVersion = propMap.get("SERVICEVERSION");
			
				String[] temp = (String[])yodleAccData.get(0);
				
				accountNo = temp[0] == null ? "" : temp[0];
				routingNo = temp[1] == null ? "" : temp[1];
				countryCode = temp[7] == null ? "" : temp[7];
				accountType = temp[2] == null ? "" : temp[2];
				
				yodleeUserId = temp[3] == null ? "" : temp[3];
				yodleeUserPwd = temp[4] == null ? "" : temp[4];
				itemAccountId = temp[5] == null ? "" : temp[5];
				transferAccId = temp[6] == null ? "" : temp[6];
				
				yodleeId = temp[8] == null ? "" : temp[8];
			
				Logger.log("Yodlee Response data for groupId :"+groupId+": achAccId :"+achAccId+":yodleeId : " + yodleeId + ": transferAccId :"+transferAccId+": itemAccountId :"+itemAccountId+": accountNo : " + accountNo + " accountType : " + accountType, "YodleeUtil.java","YodleeUtil", null, Logger.INFO, groupId);
				
				try
				{
					System.setProperty("com.yodlee.soap.services.url", soapServer);
					System.setProperty("com.yodlee.soap.services.version", serviceVersion);
					Long tncVersion = Long.valueOf(String.valueOf(2));
					Locale locale = new Locale();
					locale.setLanguage("en");
					
					com.yodlee.soap.ext.login.CobrandPasswordCredentials cobCred = new CobrandPasswordCredentials();
					cobCred.setLoginName(cobrandLogin); 
					cobCred.setPassword(cobrandPassword);					
					
					CobrandLoginServiceLocator cobrandLoginServiceLocator = new CobrandLoginServiceLocator();			
					cobrandLoginServiceLocator.setCobrandLoginServiceEndpointAddress(URLUtil.buildURL(cobrandLoginServiceLocator.getCobrandLoginServiceWSDDServiceName()));
					CobrandLogin cobrandLogin1 = cobrandLoginServiceLocator.getCobrandLoginService();			
					CobrandContext cobCxt	= cobrandLogin1.loginCobrand(Long.parseLong(cobrandId), applicationId, locale, tncVersion, cobCred);
					String cobrandSession = ((SessionCredentials) cobCxt.getCobrandConversationCredentials()).getSessionToken();
					Logger.log("YodleeVerifyResp Cobrand sessionid for achAccId :"+achAccId+": cobrandSession :"+cobrandSession+":", "YodleeUtil.java", "YodleeUtil", null, Logger.INFO, groupId);
					
					if(!"".equals(cobrandSession))
					{
						com.yodlee.soap.ext.login.PasswordCredentials credentials = new com.yodlee.soap.ext.login.PasswordCredentials();
						credentials.setLoginName(yodleeUserId);
						credentials.setPassword(yodleeUserPwd);
						
						LoginServiceLocator loginServiceLocator = new LoginServiceLocator();
						loginServiceLocator.setLoginServiceEndpointAddress(URLUtil.buildURL(loginServiceLocator.getLoginServiceWSDDServiceName()));
						Login login = loginServiceLocator.getLoginService();
						UserInfo loginUserInfo = login.login2(cobCxt, credentials);
						UserContext userContext = loginUserInfo.getUserContext();
						userSession = ((SessionCredentials) userContext.getConversationCredentials()).getSessionToken();
						Logger.log("YodleeVerifyResp LoginService session token for achAccId :"+achAccId+": userSession :"+userSession+":", "YodleeUtil.java", "YodleeUtil", null, Logger.INFO, groupId);
						
						if(!"".equals(userSession))
						{
							TransferAccountManagementServiceLocator transferAccountManagementServiceLocator = new TransferAccountManagementServiceLocator();
							transferAccountManagementServiceLocator.setTransferAccountManagementServiceEndpointAddress(URLUtil.buildURL(transferAccountManagementServiceLocator.getTransferAccountManagementServiceWSDDServiceName()));
							TransferAccountManagement managementService = transferAccountManagementServiceLocator.getTransferAccountManagementService();
							TransferAccount transferAccount = managementService.getTransferAccount(userContext, Long.parseLong(transferAccId));
							
							Logger.log("YodleeVerifyResp TransferAccountManagementService for achAccId :"+achAccId+": TransferAccountId :"+transferAccount.getTransferAccountId()+":", "YodleeUtil.java", "YodleeUtil", null, Logger.INFO, groupId);
							
							DFIAccount dfiAccount = ((BankTransferAccount) transferAccount).getDfiAccount();
							Logger.log("User Login session token for achAccId :"+achAccId+": dfiAccount :"+dfiAccount.getAccountNumber()+":"+dfiAccount.getDfiAccountId(), "YodleeUtil.java", "YodleeUtil", null, Logger.INFO, groupId);
							
							VerifiableTargetAccount targetAccount = new VerifiableTargetAccount();
							targetAccount.setTargetAccountId(dfiAccount.getDfiAccountId());
							targetAccount.setTargetAccountCategory(VerifiableAccountCategory.DFI_ACCOUNT);
							
							dfiAccountRes = "" + dfiAccount.getDfiAccountId();
							targetAccountIdRes = "" + targetAccount.getTargetAccountId();
							
							VerifiableAccountServiceServiceLocator verifiableAccountServiceServiceLocator = new VerifiableAccountServiceServiceLocator();
							verifiableAccountServiceServiceLocator.setVerifiableAccountServiceEndpointAddress(URLUtil.buildURL(verifiableAccountServiceServiceLocator.getVerifiableAccountServiceWSDDServiceName()));
							VerifiableAccountService verifiableAccountService = verifiableAccountServiceServiceLocator.getVerifiableAccountService();
							
							VerifiableAccount verifiableAccount = verifiableAccountService.getVerifiableAccount(userContext, targetAccount);
							Logger.log("verifiableAccount :"+verifiableAccount+":", "YodleeUtil.java", "YodleeUtil", null, Logger.INFO, groupId);
							
							InstantAccountVerificationServiceServiceLocator instantAccountVerificationServiceServiceLocator = new InstantAccountVerificationServiceServiceLocator();
							instantAccountVerificationServiceServiceLocator.setInstantAccountVerificationServiceEndpointAddress(URLUtil.buildURL(instantAccountVerificationServiceServiceLocator.getInstantAccountVerificationServiceWSDDServiceName()));
							InstantAccountVerificationService instantAccountVerificationService = instantAccountVerificationServiceServiceLocator.getInstantAccountVerificationService();
							//ArrayOfInstantAccountVerificationMatchData arrayOfInstantAccountVerificationMatchData = instantAccountVerificationService.getMatchingAccountVerificationData(userContext, verifiableAccount);
							
							//InstantAccountVerificationMatchData[] accountVerificationMatchData = arrayOfInstantAccountVerificationMatchData.getElements();
							
							ArrayOfInstantAccountVerificationMatchData arrayOfInstantAccountVerificationMatchData = null;
							InstantAccountVerificationMatchData[] accountVerificationMatchData = null;
							
							try
							{
								arrayOfInstantAccountVerificationMatchData = instantAccountVerificationService.getMatchingAccountVerificationData(userContext, verifiableAccount);
								
								Logger.log("YodleeVerifyResp before arrayOfInstantAccountVerificationMatchData for achAccId :"+achAccId+": TransferAccountId :"+transferAccount.getTransferAccountId()+":", "YodleeUtil.java", "YodleeUtil", null, Logger.INFO, groupId);
								
								accountVerificationMatchData = arrayOfInstantAccountVerificationMatchData.getElements();
							}
							catch(Exception e)
							{
								Logger.log("YodleeVerifyResp arrayOfInstantAccountVerificationMatchData for achAccId :"+achAccId+": TransferAccountId :"+transferAccount.getTransferAccountId()+":", "YodleeUtil.java", "YodleeUtil", e, Logger.CRITICAL, groupId);
							}
							
							if(accountVerificationMatchData != null)
							{
								for(InstantAccountVerificationMatchData data: accountVerificationMatchData)
								{
									Logger.log("Itterating over AccountVerificationMatchData", "YodleeUtil.java", "YodleeUtil", null, Logger.INFO, groupId);
									Logger.log("data :"+data, "YodleeUtil.java", "YodleeUtil", null, Logger.INFO, groupId);
									if(null != data) 
									{								
										
										iavMatchCodeDescriptionRes = data.getIavMatchCodeDescription();
										iavMatchCodeRes 	= data.getIavMatchCode().getValue();
										accountNumberRes = data.getAccountVerificationData().getAccountNumber();
										accountNameRes 	= data.getAccountVerificationData().getAccountName();								
										
										Logger.log("achAccId : " + achAccId + " : iavMatchCodeDescriptionRes : " + iavMatchCodeDescriptionRes + " iavMatchCodeRes : " + iavMatchCodeRes + " accountNumberRes : " + accountNumberRes + " accountNameRes : " +accountNameRes, "YodleeUtil.java", "YodleeUtil", null, Logger.INFO, groupId);
										
										/*try
										{
											Logger.log(data.getAccountVerificationData().getUserEnteredFullAccountNumber(), "YodleeUtil.java", "YodleeUtil", null, Logger.INFO, groupId);
											Logger.log(data.getAccountVerificationData().getAccountHolder().getFullName(), "YodleeUtil.java", "YodleeUtil", null, Logger.INFO, groupId);
										}
										catch(Exception ep1)
										{
											Logger.log("Error in read For achAccId : "+achAccId+"\nError : "+ep1, "YodleeUtil.java", "YodleeUtil", null, Logger.CRITICAL, groupId);
										}*/
										
										BankAccountVerificationData bav = (BankAccountVerificationData)data.getAccountVerificationData();
										Money money = bav.getAvailableBalance();
										
										currencyCodeRes 	= money.getCurrencyCode();
										amountRes			= "" + money.getAmount();
										fullNameRes 		= "";
										
										Logger.log("achAccId : " + achAccId + ": acc type :"+bav.getAccountType().getValue()+": currencyCodeRes :"+currencyCodeRes+ ": amountRes :"+amountRes, "YodleeUtil.java", "YodleeUtil", null, Logger.INFO, groupId);
										
										if(accountNo.equals(accountNumberRes))
										{
											try
											{
												fullNameRes = data.getAccountVerificationData().getAccountHolder().getFullName();
											}
											catch(Exception ep1)
											{
												Logger.log("Error in getAccountVerificationData.getAccountHolder.getFullName read For achAccId : "+achAccId+"\nError : "+ep1, "YodleeUtil.java", "YodleeUtil", null, Logger.INFO, groupId);
											}
											
											Logger.log("account match for achAccId :"+achAccId+": fullNameRes :"+fullNameRes, "YodleeUtil.java", "YodleeUtil", null, Logger.INFO, groupId);
											
											String resultMsg = data.getIavMatchCode().getValue();
											
											if("SUCCESS".equals(resultMsg)) {
												respMsg = "SUCCESS";
												errorMsg = "";
											} else {
												respMsg = "FAILED";
												errorMsg = "ERR_VERIFICATION_FAILED";
											}
											respDesc = iavMatchCodeDescriptionRes;
											matchingVerificationDataFlag = "Y";
											break;									
										}
										else
										{
											Logger.log("account NOT match for achAccId :"+achAccId+": accountNo :"+accountNo + " accountNumberRes : " +accountNumberRes, "YodleeUtil.java", "YodleeUtil", null, Logger.INFO, groupId);
										}
									} 
									else 
									{
										respMsg = "FAILED";
										respDesc = "Verified account data not found";
										errorMsg = "Verified account data not found";
									}
								}
							}
							else
							{
								respMsg = "FAILED";
								respDesc = "Verified account not found";
								errorMsg = "Verified account not found";
							}
							
							if("SUCCESS".equals(respMsg))
							{
								try
								{
									managementService.removeTransferAccount(userContext, Long.parseLong(transferAccId));
									delAccFlag = true;
								}
								catch(Throwable t)
								{
									errorCode = ""+t;
									errorMsg = errorMsg + " Account Deletion Failed";
									Logger.log("Error while calling removeTransferAccount for achAccId :" + achAccId+":", "YodleeUtil.java", "YodleeUtil", t, Logger.CRITICAL, groupId);
								}
							}
						}
						else
						{
							Logger.log("YodleeVerifyResp LoginService session token generation failed for achAccId :"+achAccId+": userSession :"+userSession+":", "YodleeUtil.java", "YodleeUtil", null, Logger.INFO, groupId);
						}
					}
					else
					{
						Logger.log("YodleeVerifyResp Cobrand sessionid generation failed for achAccId :"+achAccId+": cobrandSession :"+cobrandSession+":", "YodleeUtil.java", "YodleeUtil", null, Logger.INFO, groupId);
					}
					
				}
				catch(Throwable t)
				{
					errorCode = ""+t;
					errorMsg = errorMsg + " Error in getting Yodlee url";
					Logger.log("Error while checking yodlee verification response for achAccId :"+achAccId, "YodleeUtil.java", "YodleeUtil", t, Logger.CRITICAL, groupId);
				}
				finally
				{
					System.setProperty("com.yodlee.soap.services.url", "");
					System.setProperty("com.yodlee.soap.services.version", "");	
				}
			}
			else
			{
				respMsg = "FAILED";
				respDesc = "No Property details found";
				errorMsg = "No Property details found";
				Logger.log("No Property details found for achAccId :"+achAccId + " apiName : " + apiName, "YodleeUtil.java","YodleeUtil", null, Logger.INFO, groupId);
			}
		}
		else
		{
			respMsg = "FAILED";
			respDesc = "No account details found";
			errorMsg = "No account details found";
			Logger.log("No data found for ach id :"+groupId+": achAccId :"+achAccId+": sendUserId : " + sendUserId, "YodleeUtil.java","YodleeUtil", null, Logger.INFO, groupId);
		}
		
		if(!"".equals(errorCode)) {
			if(errorCode.length() > 500) {
				Logger.log("Errorcode for achAccId :"+achAccId+": and errorCode :"+errorCode+":", "YodleeUtil.java", "YodleeUtil", null, Logger.CRITICAL, groupId);
				errorCode = errorCode.substring(0, 450);
			}
		}
		
		yodVerficationStatus.add(respMsg);
		yodVerficationStatus.add(respDesc);
		yodVerficationStatus.add(errorMsg);
		yodVerficationStatus.add(errorCode);
		
		ArrayList<String> senderData = new ArrayList<String>();
		
		senderData.add(groupId); //0
		senderData.add(sendUserId); //1
		senderData.add(yodleeId); //2
		senderData.add(dfiAccountRes); //3
		senderData.add(targetAccountIdRes); //4
		senderData.add(amountRes); //5
		senderData.add(currencyCodeRes); //6
		senderData.add(matchingVerificationDataFlag); //7
		senderData.add(iavMatchCodeDescriptionRes); //8
		senderData.add(iavMatchCodeRes); //9
		senderData.add(accountNumberRes);//10	
		senderData.add(accountNameRes);//11
		senderData.add(fullNameRes);//12
		senderData.add(respMsg);//13
		senderData.add(respDesc);//14
		senderData.add(errorCode);//15
		senderData.add(errorMsg);//16
		senderData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//17
		senderData.add(delAccFlag ? "D" : "A");//18
		
		int updResult = -1;
		try
		{
			updResult = yodIntgCntrl.updateYodleeResponseData(senderData);
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling updateYodleeResponseData senderData : " + senderData, "YodleeUtil.java", "YodleeUtil", t, Logger.CRITICAL, groupId);
		}
			
		Logger.log("Yodlee Status Check Ended Final verificationStatus : " + yodVerficationStatus + " achAccId :"+achAccId+": senderData : " + senderData, "YodleeUtil.java", "YodleeUtil", null, Logger.INFO, groupId);
		
		return yodVerficationStatus;
	}
	
	public boolean removeTransferAccount(String groupId, String achAccId, String transferAccId, TransferAccountManagement accManagementService, UserContext userContext)
	{
		boolean accDelStatus = false;
		try
		{
			accManagementService.removeTransferAccount(userContext, Long.parseLong(transferAccId));
			accDelStatus = true;
		}
		catch(Throwable t)
		{
			Logger.log("Error while remove account for achAccId :"+achAccId+": and transferAccId :"+transferAccId+":", "YodleeUtil.java", "YodleeUtil", null, Logger.CRITICAL, groupId);
		}
		
		return accDelStatus;
	}
	
	public boolean getTransferAccountIdAndRemove(UserContext userContext, String groupId, String achAccId, String accNo, String routinNo)
	{
		boolean delStatus= false;
		try
		{
			TransferAccountManagementServiceLocator transferAccountManagementServiceLocator = new TransferAccountManagementServiceLocator();
			transferAccountManagementServiceLocator.setTransferAccountManagementServiceEndpointAddress(URLUtil.buildURL(transferAccountManagementServiceLocator.getTransferAccountManagementServiceWSDDServiceName()));
			TransferAccountManagement managementService = transferAccountManagementServiceLocator.getTransferAccountManagementService();
			
			ArrayOfTransferAccount arrayOfTransferAccount = managementService.getAllTransferAccounts(userContext);
			
			if(null != arrayOfTransferAccount)
			{
				TransferAccount[] tfArr = arrayOfTransferAccount.getElements();
				for(TransferAccount tf : tfArr)
				{
					BankTransferAccount btf = (BankTransferAccount) tf;
					DFIAccount dfiAcc = btf.getDfiAccount();
					Logger.log("Transfer accId for achAccId :"+achAccId+": transferAccId :"+tf.getTransferAccountId()+": routingNo :"+dfiAcc.getRoutingNumber()+": accNo :"+dfiAcc.getAccountNumber()+":", "YodleeUtil.java", "YodleeUtil", null, Logger.INFO, groupId);
					if(accNo.equals(dfiAcc.getAccountNumber()) && routinNo.equals(dfiAcc.getRoutingNumber()))
					{
						Logger.log("Matching Account Found for achAccId :"+achAccId+": transferAccId :"+tf.getTransferAccountId()+": routingNo :"+routinNo+": accNo :"+accNo+":", "YodleeUtil.java", "YodleeUtil", null, Logger.INFO, groupId);
						managementService.removeTransferAccount(userContext, tf.getTransferAccountId());
						delStatus = true;
						break;
					}
				}
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error while getting transfer accId for deletion for groupId :"+groupId+": achAccId :"+achAccId+":", "YodleeUtil.java", "YodleeUtil", t, Logger.CRITICAL, groupId);
		}
		return delStatus;
	}
	
}
