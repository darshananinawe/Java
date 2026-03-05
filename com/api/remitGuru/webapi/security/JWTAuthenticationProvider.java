package com.api.remitGuru.webapi.security;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Map;
import java.util.UUID;
import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.Cookie;
import javax.ws.rs.core.HttpHeaders;
import javax.ws.rs.core.Response;
import org.jboss.resteasy.core.ResourceMethodInvoker;
import com.api.remitGuru.component.environment.Constants;
import com.api.remitGuru.component.util.CurrentThreadRequest;
import com.api.remitGuru.component.util.EncryptionDecryption2;
import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RequestAttributeTypes;
import com.api.remitGuru.component.util.UserInfo;
import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.RGUserController;
import com.api.remitGuru.webapi.entity.RemitAPIRequestDTO;
import com.api.remitGuru.webapi.entity.RemitAPIResponseDTO;
import com.api.remitGuru.webapi.filter.AuthRequired;
import com.api.remitGuru.webapi.filter.CheckToken;
import com.api.remitGuru.webapi.filter.PermitAll;
import com.api.remitGuru.webapi.service.User;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;





public class JWTAuthenticationProvider implements AuthenticationProvider {


	private String secret;
	static String authenticationDisabled = EnvProperties.getValue("AUTHENTICATION-DISABLED");
	
	public JWTAuthenticationProvider() {
		this.secret = EnvProperties.getPropertyValue("JWT_SECRET");
	}
	
	@Override
	public void authenticate(ContainerRequestContext context, Method methodFromContextReqFilter) {
		//Exclude authentication for public endpoints
		Method method;
		String url = "";
		try {
			ResourceMethodInvoker methodInvoker = (ResourceMethodInvoker) context.getProperty("org.jboss.resteasy.core.ResourceMethodInvoker");
			method = methodInvoker.getMethod();
			url = context.getUriInfo().getPath();
		} catch (Exception e) {
			method = methodFromContextReqFilter; // try to get method object the JAX-RS way
		}
		boolean authenticate = true; //Always Authenticate request Except for following
		boolean updateLastAccess = true;
		
		authenticationDisabled = authenticationDisabled == null ? "FALSE" : authenticationDisabled;
		
		if((method != null && method.isAnnotationPresent(PermitAll.class)) || authenticationDisabled.equals("TRUE")) {
			authenticate = false;
		}
		
		/*if(method != null && method.isAnnotationPresent(PermitAll.class))
		{
			String authPresent = context.getHeaderString(HttpHeaders.AUTHORIZATION);
			
			if(null != authPresent && !"".equals(authPresent) && authPresent.length() > 30)
			{
				authenticate = true;
			}
		}*/
		
		if(method != null && method.isAnnotationPresent(AuthRequired.class))
			authenticate = true;
		
		if(method != null && method.isAnnotationPresent(CheckToken.class))
			updateLastAccess = false;
		
		if(authenticate) {
			
			InputStream entityStream = context.getEntityStream();
			StringBuilder strBuilder = new StringBuilder();
			
			try {
				BufferedReader in = new BufferedReader(new InputStreamReader(entityStream));
				String line = null;
				while ((line = in.readLine()) != null) {
					strBuilder.append(line);
				}
			} catch (Exception e) {
				
				context.abortWith(Response.status(400).entity("Invalid Request Data").build());
				return;
			}	
			String requestData = strBuilder.toString();
			ObjectMapper mapper = new ObjectMapper();
			RemitAPIRequestDTO entity = null;
			try {
				entity = mapper.readValue(new ByteArrayInputStream(requestData.getBytes()), RemitAPIRequestDTO.class);
		} catch (Exception e2) {
			
			context.abortWith(Response.status(400).entity("Invalid Request Data").build());
			return;
		}
	
		RemitAPIResponseDTO response = new RemitAPIResponseDTO();
		RGUserController usrCntrl = new RGUserController();
		
		String authHeaderTemp = "";
		String authHeader = "";
		String newToken = "";
		
		
		String cookieSession = "";
		Map<String, Cookie> cookies = context.getCookies();
		
		try {
			authHeaderTemp = context.getHeaderString(HttpHeaders.AUTHORIZATION);
			if (authHeaderTemp != null) {
				authHeaderTemp = authHeaderTemp.replace("Bearer", "AuthToken");
				String token = authHeaderTemp.substring("AuthToken".length()).trim();
				
				String groupId = (String)Jwts.parser().setSigningKey(this.secret).parseClaimsJws(token).getBody().get("groupId");
				String userId = (String)Jwts.parser().setSigningKey(this.secret).parseClaimsJws(token).getBody().get("userId");
				
				Logger.log("TRY URL : "+url+" groupId :"+groupId  +  " userId :"+userId+ " token :"+authHeaderTemp.substring("AuthToken".length()).trim() , "SecurityJWTTokenFilter.java", "SecurityJWTTokenFilter", null, Logger.DEBUG,groupId);

			}
		}
		catch (Exception e) {
			
			if(e instanceof ExpiredJwtException)
			{
				String groupId 		= "";
				String userId		= "";
				
				if (cookies.get("APPSID") != null && cookies.get("APPSID").getValue() != null
						&& !cookies.get("APPSID").getValue().equals("")) 
				{						
					cookieSession = cookies.get("APPSID").getValue();
					
					
					String[] decUsrDetails = decryptAndValidateUserDetails(cookieSession); // userID~groupId~random number
					groupId 	= decUsrDetails[0];
					userId		= decUsrDetails[1];
				}
				else
				{
					
					groupId 	= entity.getGroupId();
					userId 		= entity.getUserId();
				}
				
				
				Logger.log("URL : "+url+" groupId :"+groupId  +  " userId :"+userId+ " token :"+authHeaderTemp.substring("AuthToken".length()).trim() , "SecurityJWTTokenFilter.java", "SecurityJWTTokenFilter", null, Logger.INFO,groupId);

				if(!"".equals(groupId)  && !"".equals(userId))
				{
					ArrayList result = new ArrayList();
						
					String lastAccessTime = "",dbDateTime = "",ulId = "";
					
					if("BT".equals(groupId))
					{
						ArrayList resultToken = new ArrayList();
						try
						{
							resultToken = usrCntrl.getLastAccessTimeFromToken(groupId, userId, authHeaderTemp.substring("AuthToken".length()).trim());
						}
						catch (Throwable e1) 
						{
						}
						
						if(null != resultToken && resultToken.size() > 0)
						{
							String [] data 	= (String[]) resultToken.get(0);
							//lastAccessTime 	= (data[5] == null ? data[6] : data[5]);
							//dbDateTime 		= (data[11]);
							lastAccessTime 	= (data[0] == null ? data[1] : data[0]);
							dbDateTime 		= (data[2]);
							ulId			= (data[3] == null ? "0" : data[3]);
						}
					}
					else
					{
						try
						{
							result = usrCntrl.getTokenExpDtls(groupId, userId, authHeaderTemp.substring("AuthToken".length()).trim());
						}
						catch (Throwable e1) 
						{
						}
					
						if("HDFC".equals(groupId) || "DTBK".equals(groupId) || "ALN".equals(groupId))
						{
							Logger.log("After **** getTokenExpDtls() userId :"+userId  +  " result :"+result , "SecurityJWTTokenFilter.java", "SecurityJWTTokenFilter", null, Logger.INFO,groupId);
						}
						
						if(null != result && result.size() > 0)
						{
							String [] data 	= (String[]) result.get(0);
							lastAccessTime 	= (data[5] == null ? data[6] : data[5]);
							dbDateTime 		= (data[11]);
						}
						
					}
					
					Logger.log("For userId :"+userId+" :: lastAccessTime :"+lastAccessTime  +  " dbDateTime :"+dbDateTime , "SecurityJWTTokenFilter.java", "SecurityJWTTokenFilter", null, Logger.INFO,groupId);
					
					if("".equals(lastAccessTime))
					{
						
						context.getHeaders().add("APPSID", "");
						response.setStatus("F");
						response.setErrorCode("8001");
						response.setErrorMessage("Invalid Authentication");
						context.abortWith(Response.status(401).entity(response).build());
						return;
					}
					else
					{			
						int expirationTime = 0;
						
						try
						{
							expirationTime = usrCntrl.getDateDiffInMinites(lastAccessTime,dbDateTime, groupId);
						}
						catch(Throwable t)
						{
							Logger.log("Error in getExpirationTime: " , "SecurityJWTTokenFilter.java", "SecurityJWTTokenFilter", t, Logger.CRITICAL, groupId);
						}
						Logger.log("After getDateDiffInMinites() For userId :"+userId+" :: expirationTime :"+expirationTime , "SecurityJWTTokenFilter.java", "SecurityJWTTokenFilter", null, Logger.INFO, groupId);
						
						String SessionExp = EnvProperties.getPropertyValue("API_SessionExp") == null ? "10" : EnvProperties.getPropertyValue("API_SessionExp");

						if ("HDFC".equals(groupId)|| "ALN".equals(groupId)) 
							Logger.log("before time check For userId :"+userId+" ::SessionExp : "+SessionExp+" expirationTime :"+expirationTime + " Check :"+(expirationTime > Integer.parseInt("" + SessionExp)) , "SecurityJWTTokenFilter.java", "SecurityJWTTokenFilter", null, Logger.INFO, groupId);
									
						if(expirationTime > Integer.parseInt("" + SessionExp))
						{	
							if ("ALN".equals(groupId)) 
								Logger.log("For userId :"+userId+" In expiration check - before calling updateUserLoginDetails() " , "SecurityJWTTokenFilter.java", "SecurityJWTTokenFilter", null, Logger.INFO, groupId);

							try
							{
								int resultUpd = usrCntrl.updateUserLoginDetails(groupId,userId, "","I", "");
							}
							catch (Throwable e1) 
							{
								Logger.log("Error in CALLING updateUserLoginDetails FOR userId :"+userId, "SecurityJWTTokenFilter.java", "SecurityJWTTokenFilter", e1, Logger.CRITICAL, groupId);
								
							}
							
							context.getHeaders().add("APPSID", "");
							response.setStatus("F");
							response.setErrorCode("8001");
							response.setErrorMessage("Invalid Authentication");
							context.abortWith(Response.status(401).entity(response).build());
							return;
						}
					}
					
					if("BT".equals(groupId))
					{
						try
						{
							result = usrCntrl.getTokenExpDtlsFromUlId(groupId, userId, ulId);
						}
						catch (Throwable e1) 
						{
						}
					}
					
					if(result != null &&  result.size() > 0)
					{
						//Create new token
						String [] temp	= (String [])result.get(0);	
						
						UserInfo userObj = new UserInfo();
						userObj.setGroupId(groupId);
						userObj.setUserId(userId);
						userObj.setLoginulId(temp[0] == null ? "" : temp[0]);
						userObj.setRoleId(temp[1] == null ? "" : temp[1]);
						userObj.setRoleType(temp[2] == null ? "" : temp[2]);
						userObj.setSessionId(temp[3] == null ? "" : temp[3]);
						userObj.setTimeZone(temp[7] == null ? "" : temp[7]);
						userObj.setTimeZone_tz(temp[8] == null ? "" : temp[8]);
						
						if(temp[4].equals("Y"))
						{
							userObj.setForceChangePassword(true);	
						}
						else
						{
							userObj.setForceChangePassword(false);
						}
						
						User usrService = new User();
						authHeader = usrService.generateToken(userObj);
						
						context.getHeaders().add("X-TID", authHeader);
						
						authHeader = "AuthToken " + authHeader;						
					}
					else
					{
						
						context.getHeaders().add("APPSID", "");
						response.setStatus("F");
						response.setErrorCode("8001");
						response.setErrorMessage("Invalid Authentication");
						context.abortWith(Response.status(401).entity(response).build());
						return;
					}					
				}
				else
				{
					
					context.getHeaders().add("APPSID", "");
					response.setStatus("F");
					response.setErrorCode("8002");
					//response.setErrorMessage("Token Expired2");
					response.setErrorMessage(EnvProperties.getMessage("message.user.inactiveLoggedIn",Constants.language));
					
					context.abortWith(Response.status(401).entity(response).build());
					return;
				}
				
			}
		}
		
		if(response.getStatus() != null && response.getStatus().equals("F"))
		{
			context.abortWith(Response.status(400).entity(response).build());
			return;
		}
		
		try {
			
			
			if(authHeader.equals(""))
				authHeader = context.getHeaderString(HttpHeaders.AUTHORIZATION);
			
			if (authHeader != null) {
				authHeader = authHeader.replace("Bearer", "AuthToken");
				String token = authHeader.substring("AuthToken".length()).trim();

				//if("ALN".equals(groupId))
					Logger.log("In authHeader()", "SecurityJWTTokenFilter.java", "SecurityJWTTokenFilter", null, Logger.INFO);
				
				String groupId = (String)Jwts.parser().setSigningKey(this.secret).parseClaimsJws(token).getBody().get("groupId");
				String userId = (String)Jwts.parser().setSigningKey(this.secret).parseClaimsJws(token).getBody().get("userId");
				String ulId = (String)Jwts.parser().setSigningKey(this.secret).parseClaimsJws(token).getBody().get("ulId");
				String roleId = (String)Jwts.parser().setSigningKey(this.secret).parseClaimsJws(token).getBody().get("roleId");
				String roleType = (String)Jwts.parser().setSigningKey(this.secret).parseClaimsJws(token).getBody().get("roleType");	
				
				if("ALN".equals(groupId))
					Logger.log("In authHeader() ulId :"+ulId+ " userId :"+userId, "SecurityJWTTokenFilter.java", "SecurityJWTTokenFilter", null, Logger.INFO, groupId);
				
				String sessionId = (String)Jwts.parser().setSigningKey(this.secret).parseClaimsJws(token).getBody().get("sessionId");
				String forceChangePassword = (String)Jwts.parser().setSigningKey(this.secret).parseClaimsJws(token).getBody().get("forceChangePassword");
				String timeZone = (String)Jwts.parser().setSigningKey(this.secret).parseClaimsJws(token).getBody().get("timeZone");
				String timeZone_tz = (String)Jwts.parser().setSigningKey(this.secret).parseClaimsJws(token).getBody().get("timeZone_tz");

				if("ALN".equals(groupId))
					Logger.log("In authHeader() timeZone :"+timeZone, "SecurityJWTTokenFilter.java", "SecurityJWTTokenFilter", null, Logger.INFO, groupId);
				
				String entityId = (String)Jwts.parser().setSigningKey(this.secret).parseClaimsJws(token).getBody().get("entityId");
				String branchId = (String)Jwts.parser().setSigningKey(this.secret).parseClaimsJws(token).getBody().get("branchId");
				String entSendGrpId = (String)Jwts.parser().setSigningKey(this.secret).parseClaimsJws(token).getBody().get("ent_send_grpId");
				String entSendUserId = (String)Jwts.parser().setSigningKey(this.secret).parseClaimsJws(token).getBody().get("ent_send_userId");
				String entSendUlId = (String)Jwts.parser().setSigningKey(this.secret).parseClaimsJws(token).getBody().get("ent_send_ulId");

				if("ALN".equals(groupId))
					Logger.log("In authHeader() entSendUserId :"+entSendUserId, "SecurityJWTTokenFilter.java", "SecurityJWTTokenFilter", null, Logger.INFO, groupId);
				
				context.setProperty("groupId", groupId);
				context.setProperty("userId", userId);
				context.setProperty("ulId", ulId);
				context.setProperty("roleId", roleId);
				context.setProperty("roleType", roleType);
				context.setProperty("sessionId", sessionId);
				context.setProperty("forceChangePassword", forceChangePassword);
				context.setProperty("timeZone", timeZone);
				context.setProperty("timeZone_tz", timeZone_tz);
				
				context.setProperty("entityId", entityId);
				context.setProperty("branchId", branchId);
				context.setProperty("ent_send_grpId", entSendGrpId);
				context.setProperty("ent_send_userId", entSendUserId);
				context.setProperty("ent_send_ulId", entSendUlId);
				
				
				Logger.setLogGroupId(groupId);
				//Logger.setLogUserId(userId);
				//Logger.setLogInfo(sessionId);
				
					
						
					
					if("BRANCH".equals(entity.getChannelId())) 
					{
						if(entSendUserId.equals(entity.getUserId()) &&  entSendGrpId.equals(entity.getGroupId()) ) {
							context.setEntityStream(new ByteArrayInputStream(requestData.getBytes()));
						}else {
							response.setStatus("F");
							response.setErrorCode("8003");
							response.setErrorMessage("Invalid User Details");
							context.abortWith(Response.status(400).entity(response).build());
							return;
						}
					}
					else
					{
						if(userId.equals(entity.getUserId()) &&  groupId.equals(entity.getGroupId()) ) {
							context.setEntityStream(new ByteArrayInputStream(requestData.getBytes()));
						}else {
							response.setStatus("F");
							response.setErrorCode("8013");
							response.setErrorMessage("Invalid User Details");
							context.abortWith(Response.status(400).entity(response).build());
							return;
						}
					}
					
					
					
					boolean isUserExists = false;
					boolean isUserActive = false;
					ArrayList<String> userData = new ArrayList<String>();
					ArrayList<String[]> result = new ArrayList<String[]>();
					
					int updateResult = -1;
					
					if("BRANCH".equals(entity.getChannelId()))
					{
						userData.add(entSendGrpId);
						userData.add(entSendUlId);
						userData.add(entSendUserId);
						userData.add(token);
						userData.add(""); //sessionId
						userData.add(token);
					}
					else
					{
						userData.add(groupId);
						userData.add(ulId);
						userData.add(userId);
						userData.add(token);
						userData.add(""); //sessionId
						userData.add(token);
					}
					
					
					Logger.log("userData :"+userData + " entity.getChannelId() :"+entity.getChannelId(), "SecurityJWTTokenFilter.java", "SecurityJWTTokenFilter", null, entity.getGroupId());					

					
					/*try
					{
						result = usrCntrl.getActiveUserTokenDtls(userData);
					}
					catch(Throwable t)
					{
						Logger.log("Error in AuthFilter ", "SecurityJWTTokenFilter.java", "SecurityJWTTokenFilter", t, Logger.CRITICAL);					
					}
					
					if(result != null && result.size() > 0)
					{	
					}
					else
					{
						response.setStatus("F");
						response.setErrorCode("");
						response.setErrorMessage("DB Token Expired");
						context.abortWith(Response.status(400).entity("DB Token Expired").build());
						return;
					}*/

					if("ALN".equals(groupId))
						Logger.log("before updateLastAccessTime userData : "+userData, "SecurityJWTTokenFilter.java", "SecurityJWTTokenFilter", null, Logger.INFO, groupId);
					
					if(updateLastAccess)
					{
						try
						{
							updateResult = usrCntrl.updateLastAccessTime(userData);
						}
						catch(Throwable t)
						{
							Logger.log("Error in updateLastAccessTime ", "SecurityJWTTokenFilter.java", "SecurityJWTTokenFilter", t, Logger.CRITICAL, groupId);					
						}
						
						if(updateResult == 1)
						{	
						}
						else
						{
							response.setStatus("F");
							response.setErrorCode("8004");
							//response.setErrorMessage("Token Expired3");
							response.setErrorMessage(EnvProperties.getMessage("message.user.alredyLoggedIn",SQLRepository.getDBLanguage(groupId)));
							context.abortWith(Response.status(401).entity(response).build());
							return;
						}
					}
					
					ArrayList userResult = new ArrayList();
					try
					{
						userResult = usrCntrl.getUserActiveDetails(groupId, userId);
					}
					catch(Throwable t)
					{
						Logger.log("Error in AuthFilter ", "SecurityJWTTokenFilter.java", "SecurityJWTTokenFilter", t, Logger.CRITICAL);					
					}
					
					if(userResult != null && userResult.size() > 0)
					{
						String [] temp1	= (String [])userResult.get(0);	
						
						String isActive = temp1[1] == null ? "N" : temp1[1];
						
						if("Y".equals(isActive))
						{
							isUserActive = true;
						}
						
						isUserExists = true;
					}
					
					/*try
					{
						isUserExists	= usrCntrl.isUserExists(groupId, userId, ""); 
					}
					catch(Throwable t)
					{
						Logger.log("Error in AuthFilter ", "SecurityJWTTokenFilter.java", "SecurityJWTTokenFilter", t, Logger.CRITICAL, groupId);					
					}*/
					
					if(!isUserExists)
					{
						response.setStatus("F");
						response.setErrorCode("8005");
						response.setErrorMessage("User does not exists");
						context.abortWith(Response.status(400).entity("User does not exists").build());
						return;
					}

					if("ALN".equals(groupId))
						Logger.log("before checking isUserActive() isUserExists : "+isUserExists+" :: groupId : "+groupId+" :: userId :"+userId, "SecurityJWTTokenFilter.java", "SecurityJWTTokenFilter", null, Logger.INFO, groupId);	
					
					/*try
					{
						isUserActive	= usrCntrl.isUserActive(groupId, userId, ""); 
					}
					catch(Throwable t)
					{
						Logger.log("Error in AuthFilter isUserActive", "SecurityJWTTokenFilter.java", "SecurityJWTTokenFilter", t, Logger.CRITICAL, groupId);					
					}*/
					
					if(!isUserActive)
					{
						response.setStatus("F");
						response.setErrorCode("8006");
						response.setErrorMessage("Inactive User");
						context.abortWith(Response.status(400).entity("No valid token found in headers").build());
						return;
					}
					
					//Thread Local
					String wName = EnvProperties.getValue("WEB_NAME");
					CurrentThreadRequest.set(attributes -> {
						attributes.put(RequestAttributeTypes.ULID, ulId)
						.put(RequestAttributeTypes.GROUPID,groupId)
						.put(RequestAttributeTypes.WEBNAME,wName)
						.put(RequestAttributeTypes.USERID,userId)
						.put(RequestAttributeTypes.TIMEZONE,timeZone)
						.put(RequestAttributeTypes.TIMEZONE_TZ,timeZone_tz)
						.put(RequestAttributeTypes.ENTITYID, entityId)
						.put(RequestAttributeTypes.BRANCHID, branchId)
						.put(RequestAttributeTypes.ENT_SEND_GRPID, entSendGrpId)
						.put(RequestAttributeTypes.ENT_SEND_USERID, entSendUserId)
						.put(RequestAttributeTypes.ENT_SEND_ULID, entSendUlId);
					});
					
				} else {
					
					response.setStatus("F");
					response.setErrorCode("8007");
					response.setErrorMessage("No valid token found in headers");
					context.abortWith(Response.status(400).entity("No valid token found in headers").build());
					return;
				}
			} catch (Exception e) {
				response.setStatus("F");
				response.setErrorCode("8008");
				
				if(context.getUriInfo().getPath().contains("/logout"))
				{
					response.setErrorMessage("Error in logout");//e.getMessage());
					context.abortWith(Response.status(400).entity("Error in logout").build());
					return;
				}
				else
				{
					//response.setErrorMessage("Token Expired");//e.getMessage());
					response.setErrorMessage(EnvProperties.getMessage("message.user.inactiveLoggedIn",SQLRepository.getDBLanguage(null)));
					context.abortWith(Response.status(401).entity(response).build());
					return;
					
				}
				
				//tokenExpired = "Y";
				
			}
			
			/*if(tokenExpired.equals("Y"))
			{
				Map<String, Cookie> cookies = context.getCookies();				
				if (cookies.containsKey("X_SESSION")) {
					//authHeaderC = cookies.get("X_SESSION").getValue();
					//authHeaderc = (authHeader == null ? "" : authHeader);
					
				}	
				
			}*/
		}
	}
	
	private String encryptUserDetails(String[] decUsrDetails) {
		// TODO encryt
		return decUsrDetails[0]+"-"+decUsrDetails[1]+"-"+UUID.randomUUID();
	}

	private String[] decryptAndValidateUserDetails(String str) {
		// TODO dencrypt
		
		try
		{
			EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
			str = encDec.decryptString(str);
		}
		catch(Throwable t)
		{
			Logger.log("Error while decrypting str : "+str, "SecurityJWTTokenFilter.java", "User", t, Logger.CRITICAL);
		}
		
		String[] userDetails = str.split("-");
		return userDetails;
	}
}
