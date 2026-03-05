package com.api.remitGuru.webapi.security;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.UUID;
import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.Response;
import org.jboss.resteasy.core.ResourceMethodInvoker;
import com.api.oneRemit.benefit.ResponseObject;
import com.api.remitGuru.component.util.CurrentThreadRequest;
import com.api.remitGuru.component.util.EncryptionDecryption2;
import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RequestAttributeTypes;
import com.api.remitGuru.web.controller.RGUserController;
import com.api.remitGuru.webapi.filter.AuthRequired;
import com.api.remitGuru.webapi.filter.CheckToken;
import com.api.remitGuru.webapi.filter.PreSignature;
import io.jsonwebtoken.Jwts;





public class BenefitJWTAuthenticationProvider implements AuthenticationProvider {

	private String secret;
	private String signatureEnabled;
	
	public BenefitJWTAuthenticationProvider() {
		// TODO: load from properties
		this.secret = EnvProperties.getPropertyValue("JWT_SECRET");
		this.signatureEnabled = EnvProperties.getPropertyValue("SIGNATURE_ENABLED");
	}
	
	@Override
	public void authenticate(ContainerRequestContext context, Method methodFromContextReqFilter) {

		Method method = null;
		try {
			ResourceMethodInvoker methodInvoker = (ResourceMethodInvoker) context.getProperty("org.jboss.resteasy.core.ResourceMethodInvoker");
			method = methodInvoker.getMethod();
		} catch (Exception e) {
			method = methodFromContextReqFilter; // try to get method object the JAX-RS way
		}
		
		boolean authenticate = true; //Always Authenticate request Except for following
		boolean updateLastAccess = true;
		
		
		/*if(method != null && method.isAnnotationPresent(PermitAll.class))
		{
			String authPresent = context.getHeaderString(HttpHeaders.AUTHORIZATION);
			
			if(null != authPresent && !"".equals(authPresent) && authPresent.length() > 30)
			{
				authenticate = true;
			}
		}*/
		
		if(method != null && method.isAnnotationPresent(PreSignature.class))
			authenticate = false;
		
		if(method != null && method.isAnnotationPresent(AuthRequired.class))
			authenticate = true;
		
		if(method != null && method.isAnnotationPresent(CheckToken.class))
			updateLastAccess = false;
		
		RGUserController usrCntrl = new RGUserController();
		
		if("TRUE".equalsIgnoreCase(signatureEnabled))
		{
			InputStream entityStream = context.getEntityStream();
			StringBuilder strBuilder = new StringBuilder();
			
			try {
				BufferedReader in = new BufferedReader(new InputStreamReader(entityStream));
				String line = null;
				while ((line = in.readLine()) != null) {
					strBuilder.append(line);
				}
				
				context.setEntityStream(new ByteArrayInputStream(strBuilder.toString().getBytes("UTF-8")));
			} catch (Exception e) {
				
				context.abortWith(Response.status(400).entity("Invalid Request Data").build());
				return;
			}	
			String requestData = strBuilder.toString();
			
			
			String xFooSignature = "";
			String requestGroupId = "";
			try {
				requestGroupId = context.getHeaderString("groupId");
				xFooSignature = context.getHeaderString("x-foo-signature");
				
				if (requestGroupId != null) {
					
					SignatureAuthentication sign = new SignatureAuthentication();
					
					boolean verifySign = sign.verifySignature(requestData, xFooSignature, requestGroupId);
					
					if(!verifySign)
					{
						handleSignatureException(context);
					}
				}
			}
			catch (Exception e) {
				handleSignatureException(context);
			}
		}
		
		if(authenticate)
		{
			String authHeaderTemp = "";
			String authHeader = "";
			String newToken = "";
			try {
				
				authHeaderTemp = context.getHeaderString("authToken");
				if (authHeaderTemp != null) {
					//authHeaderTemp = authHeaderTemp.replace("Bearer", "AuthToken");
					//String token = authHeaderTemp.substring("AuthToken".length()).trim();
					String token = authHeaderTemp.trim();
					
					String groupId = (String)Jwts.parser().setSigningKey(this.secret).parseClaimsJws(token).getBody().get("groupId");
					String userId = (String)Jwts.parser().setSigningKey(this.secret).parseClaimsJws(token).getBody().get("userId");
				}
			}
			catch (Exception e) {
				
				handleTokenException(context);
	//			if(e instanceof ExpiredJwtException) {}
	//			{
	//				String groupId 		= "";
	//				String userId		= "";
	//				
	////				if (cookies.get("APPSID") != null && cookies.get("APPSID").getValue() != null
	////						&& !cookies.get("APPSID").getValue().equals("")) 
	////				{						
	////					cookieSession = cookies.get("APPSID").getValue();
	////					
	////					
	////					String[] decUsrDetails = decryptAndValidateUserDetails(cookieSession); // userID~groupId~random number
	////					groupId 	= decUsrDetails[0];
	////					userId		= decUsrDetails[1];
	////				}
	////				else
	////				{
	////					
	////					groupId 	= entity.getGroupId();
	////					userId 		= entity.getUserId();
	////				}
	//				
	//				
	//				if(!"".equals(groupId)  && !"".equals(userId))
	//				{
	//					ArrayList result = new ArrayList();				
	//					String lastAccessTime = "",dbDateTime = "";
	//					
	//					try
	//					{
	//						result = usrCntrl.getTokenExpDtls(groupId, userId, authHeaderTemp.substring("AuthToken".length()).trim());
	//					}
	//					catch (Throwable e1) 
	//					{
	//					}
	//					
	//					if(null != result && result.size() > 0)
	//					{
	//						String [] data 	= (String[]) result.get(0);
	//						lastAccessTime 	= (data[5] == null ? data[6] : data[5]);
	//						dbDateTime 		= (data[11]);
	//					}
	//					
	//					Logger.log("lastAccessTime :"+lastAccessTime  +  " dbDateTime :"+dbDateTime , "SecurityJWTTokenFilter.java", "SecurityJWTTokenFilter", null, Logger.INFO,groupId);
	//					
	//					if("".equals(lastAccessTime))
	//					{
	//						
	//						context.getHeaders().add("APPSID", "");
	//						response.setStatus("F");
	//						response.setErrorCode("8001");
	//						response.setErrorMessage("Invalid Authentication");
	//						context.abortWith(Response.status(401).entity(response).build());
	//						return;
	//					}
	//					else
	//					{			
	//						int expirationTime = 0;
	//						
	//						try
	//						{
	//							expirationTime = usrCntrl.getDateDiffInMinites(lastAccessTime,dbDateTime, groupId);
	//						}
	//						catch(Throwable t)
	//						{
	//							Logger.log("Error in getExpirationTime: " , "SecurityJWTTokenFilter.java", "SecurityJWTTokenFilter", t, Logger.CRITICAL, groupId);
	//						}
	//						Logger.log("expirationTime :"+expirationTime , "SecurityJWTTokenFilter.java", "SecurityJWTTokenFilter", null, Logger.INFO, groupId);
	//						
	//						String SessionExp = EnvProperties.getPropertyValue("API_SessionExp") == null ? "10" : EnvProperties.getPropertyValue("API_SessionExp");
	//									
	//						if(expirationTime > Integer.parseInt("" + SessionExp))
	//						{			
	//							
	//							try
	//							{
	//								int resultUpd = usrCntrl.updateUserLoginDetails(groupId,userId, "","I", "");
	//							}
	//							catch (Throwable e1) 
	//							{
	//							}
	//							
	//							context.getHeaders().add("APPSID", "");
	//							response.setStatus("F");
	//							response.setErrorCode("8001");
	//							response.setErrorMessage("Invalid Authentication");
	//							context.abortWith(Response.status(401).entity(response).build());
	//							return;
	//						}
	//					}
	//						
	//					if(result != null &&  result.size() > 0)
	//					{
	//						//Create new token
	//						String [] temp	= (String [])result.get(0);	
	//						
	//						UserInfo userObj = new UserInfo();
	//						userObj.setGroupId(groupId);
	//						userObj.setUserId(userId);
	//						userObj.setLoginulId(temp[0] == null ? "" : temp[0]);
	//						userObj.setRoleId(temp[1] == null ? "" : temp[1]);
	//						userObj.setRoleType(temp[2] == null ? "" : temp[2]);
	//						userObj.setSessionId(temp[3] == null ? "" : temp[3]);
	//						userObj.setTimeZone(temp[7] == null ? "" : temp[7]);
	//						userObj.setTimeZone_tz(temp[8] == null ? "" : temp[8]);
	//						
	//						if(temp[4].equals("Y"))
	//						{
	//							userObj.setForceChangePassword(true);	
	//						}
	//						else
	//						{
	//							userObj.setForceChangePassword(false);
	//						}
	//						
	//						User usrService = new User();
	//						authHeader = usrService.generateToken(userObj);
	//						
	//						context.getHeaders().add("X-TID", authHeader);
	//						
	//						authHeader = "AuthToken " + authHeader;						
	//					}
	//					else
	//					{
	//						
	//						context.getHeaders().add("APPSID", "");
	//						response.setStatus("F");
	//						response.setErrorCode("8001");
	//						response.setErrorMessage("Invalid Authentication");
	//						context.abortWith(Response.status(401).entity(response).build());
	//						return;
	//					}					
	//				}
	//				else
	//				{
	//					
	//					context.getHeaders().add("APPSID", "");
	//					response.setStatus("F");
	//					response.setErrorCode("8002");
	//					//response.setErrorMessage("Token Expired2");
	//					response.setErrorMessage(EnvProperties.getMessage("message.user.inactiveLoggedIn",Constants.language));
	//					
	//					context.abortWith(Response.status(401).entity(response).build());
	//					return;
	//				}
	//				
	//			}
			}
			
	//		if(response.getStatus() != null && response.getStatus().equals("F"))
	//		{
	//			context.abortWith(Response.status(400).entity(response).build());
	//			return;
	//		}
			
			try {
				
				
				if(authHeader.equals(""))
					authHeader = context.getHeaderString("authToken");
				
				if (authHeader != null) {
					//authHeader = authHeader.replace("Bearer", "AuthToken");
					//String token = authHeader.substring("AuthToken".length()).trim();
					String token = authHeader.trim();
					
					
					String groupId = (String)Jwts.parser().setSigningKey(this.secret).parseClaimsJws(token).getBody().get("groupId");
					String userId = (String)Jwts.parser().setSigningKey(this.secret).parseClaimsJws(token).getBody().get("userId");
					String ulId = (String)Jwts.parser().setSigningKey(this.secret).parseClaimsJws(token).getBody().get("ulId");
					String roleId = (String)Jwts.parser().setSigningKey(this.secret).parseClaimsJws(token).getBody().get("roleId");
					String roleType = (String)Jwts.parser().setSigningKey(this.secret).parseClaimsJws(token).getBody().get("roleType");				
					String sessionId = (String)Jwts.parser().setSigningKey(this.secret).parseClaimsJws(token).getBody().get("sessionId");
					String forceChangePassword = (String)Jwts.parser().setSigningKey(this.secret).parseClaimsJws(token).getBody().get("forceChangePassword");
					String timeZone = (String)Jwts.parser().setSigningKey(this.secret).parseClaimsJws(token).getBody().get("timeZone");
					String timeZone_tz = (String)Jwts.parser().setSigningKey(this.secret).parseClaimsJws(token).getBody().get("timeZone_tz");
					
					String entityId = (String)Jwts.parser().setSigningKey(this.secret).parseClaimsJws(token).getBody().get("entityId");
					String branchId = (String)Jwts.parser().setSigningKey(this.secret).parseClaimsJws(token).getBody().get("branchId");
					String entSendGrpId = (String)Jwts.parser().setSigningKey(this.secret).parseClaimsJws(token).getBody().get("ent_send_grpId");
					String entSendUserId = (String)Jwts.parser().setSigningKey(this.secret).parseClaimsJws(token).getBody().get("ent_send_userId");
					String entSendUlId = (String)Jwts.parser().setSigningKey(this.secret).parseClaimsJws(token).getBody().get("ent_send_ulId");
					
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
					
						
	//				
	//				if("BRANCH".equals(entity.getChannelId())) 
	//				{
	//					if(entSendUserId.equals(entity.getUserId()) &&  entSendGrpId.equals(entity.getGroupId()) ) {
	//						context.setEntityStream(new ByteArrayInputStream(requestData.getBytes()));
	//					}else {
	//						response.setStatus("F");
	//						response.setErrorCode("8003");
	//						response.setErrorMessage("Invalid User Details");
	//						context.abortWith(Response.status(400).entity(response).build());
	//						return;
	//					}
	//				}
	//				else
	//				{
	//					if(userId.equals(entity.getUserId()) &&  groupId.equals(entity.getGroupId()) ) {
	//						context.setEntityStream(new ByteArrayInputStream(requestData.getBytes()));
	//					}else {
	//						response.setStatus("F");
	//						response.setErrorCode("8003");
	//						response.setErrorMessage("Invalid User Details");
	//						context.abortWith(Response.status(400).entity(response).build());
	//						return;
	//					}
	//				}
					
					
					
					boolean isUserExists = false;
					boolean isUserActive = false;
					ArrayList<String> userData = new ArrayList<String>();
					ArrayList<String[]> result = new ArrayList<String[]>();
					
					int updateResult = -1;
					
					userData.add(groupId);
					userData.add(ulId);
					userData.add(userId);
					userData.add(token);
					userData.add(""); //sessionId
					userData.add(token);
					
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
							handleTokenException(context);
	//						response.setStatus("F");
	//						response.setErrorCode("8004");
	//						//response.setErrorMessage("Token Expired3");
	//						response.setErrorMessage(EnvProperties.getMessage("message.user.alredyLoggedIn",Constants.language));
	//						context.abortWith(Response.status(401).entity(response).build());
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
						handleTokenException(context);
	//					response.setStatus("F");
	//					response.setErrorCode("8005");
	//					response.setErrorMessage("User does not exists");
	//					context.abortWith(Response.status(400).entity("User does not exists").build());
						return;
					}
					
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
						handleTokenException(context);
	//					response.setStatus("F");
	//					response.setErrorCode("8006");
	//					response.setErrorMessage("Inactive User");
	//					context.abortWith(Response.status(400).entity("No valid token found in headers").build());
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
					handleTokenException(context);
					
	//				response.setStatus("F");
	//				response.setErrorCode("8007");
	//				response.setErrorMessage("No valid token found in headers");
	//				context.abortWith(Response.status(400).entity("No valid token found in headers").build());
					return;
				}
			} catch (Exception e) {
				handleTokenException(context);
	//			response.setStatus("F");
	//			response.setErrorCode("8008");
				
	//			if(context.getUriInfo().getPath().contains("/logout"))
	//			{
	//				response.setErrorMessage("Error in logout");//e.getMessage());
	//				context.abortWith(Response.status(400).entity("Error in logout").build());
	//				return;
	//			}
	//			else
	//			{
	//				//response.setErrorMessage("Token Expired");//e.getMessage());
	//				response.setErrorMessage(EnvProperties.getMessage("message.user.inactiveLoggedIn",Constants.language));
	//				context.abortWith(Response.status(401).entity(response).build());
	//				return;
	//				
	//			}
	//			
				//tokenExpired = "Y";
				
			}
		}
	

	}
	

	private void handleTokenException(ContainerRequestContext context) {
		ResponseObject er = new ResponseObject();
		er.setStatus("ERROR-"+Response.Status.BAD_REQUEST.getStatusCode());
		er.setMessages(Arrays.asList("Token Authentication failed."));
		er.setData("{}");
		Response response = Response.status(401).entity(er).build();
		context.abortWith(response);
	}
	
	private void handleSignatureException(ContainerRequestContext context) {
		ResponseObject er = new ResponseObject();
		er.setStatus("ERROR-"+Response.Status.BAD_REQUEST.getStatusCode());
		er.setMessages(Arrays.asList("Signature Authentication failed."));
		er.setData("{}");
		Response response = Response.status(401).entity(er).build();
		context.abortWith(response);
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
