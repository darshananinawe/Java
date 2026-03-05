package com.api.remitGuru.webapi.controller;

import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

import javax.servlet.http.HttpServletRequest;
import javax.validation.ConstraintViolation;
import javax.validation.Valid;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

import org.apache.commons.lang3.StringEscapeUtils;

import com.api.remitGuru.component.util.EncryptionDecryption;
import com.api.remitGuru.component.util.EncryptionDecryption2;
import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.MasterCardNotification;
import com.api.remitGuru.web.controller.CountryController;
import com.api.remitGuru.web.controller.RGUserController;
import com.api.remitGuru.web.controller.SiteValidations;
import com.api.remitGuru.webapi.entity.BannerRequestDTO;
import com.api.remitGuru.webapi.entity.EncryptedLoggerRequestDTO;
import com.api.remitGuru.webapi.entity.IncomingWhatsAppMsg;
import com.api.remitGuru.webapi.entity.IntgSimulatorRequestDTO;
import com.api.remitGuru.webapi.entity.IntgSimulatorResponseDTO;
import com.api.remitGuru.webapi.entity.LoggerRequestDTO;
import com.api.remitGuru.webapi.entity.LoginCountResponseDTO;
import com.api.remitGuru.webapi.entity.RemitAPIRequestDTO;
import com.api.remitGuru.webapi.entity.RemitAPIResponseDTO;
import com.api.remitGuru.webapi.entity.UserDataListResponseDTO;
import com.api.remitGuru.webapi.entity.VerifyOtpRequestDTO;
import com.api.remitGuru.webapi.entity.VerifyOtpResponseDTO;
import com.api.remitGuru.webapi.entity.TxnCountRequestDTO;
import com.api.remitGuru.webapi.filter.PermitAll;
import com.api.remitGuru.webapi.service.APIAuditManager;
import com.api.remitGuru.webapi.service.Group;
import com.api.remitGuru.webapi.service.YesBankCallbackService;

//@io.swagger.annotations.Api(value = "Group Services APIs")
@Path("/")
public class RemitGroupServicesRESTImpl {

	@GET
	@Path("/remit/heartbeat")	
	@PermitAll
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.TEXT_PLAIN)
	public Response heartbeat() {
		
		//****************** Store Data in requestHandlerDataObject  ******************
		
		
		//****************** Validate Data in requestHandlerDataObject ****************
		
		return Response.status(200).entity("I AM ALIVE").build();	
	}
	
	@GET
	@Path("/remit/db/{groupId}/heartbeat")	
	@PermitAll
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.TEXT_PLAIN)
	public Response dbConnect(@PathParam("groupId") String groupId) {
		
		//****************** Store Data in requestHandlerDataObject  ******************
		
		String result = "";
		CountryController cnt=new CountryController();
		try
		{
			result= cnt.getCountryCount(groupId);
		}
		catch(Throwable t)
		{
			Logger.log("2081 Error in getCountryCount : ", "RemitGroupServicesRESTImpl.java", "RemitGroupServicesRESTImpl", t, Logger.CRITICAL, groupId);
		}

		if("TRUE".equalsIgnoreCase(result))
		{
			return Response.status(200).entity("success").build();
		}
		else
		{
			return Response.status(200).entity("fail").build();	
		}
	}
	
	@GET
	@Path("/remit/{groupId}/{user}/login-count")	
	@PermitAll
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response dbConnect(@PathParam("groupId") String groupId,@PathParam("user") String user) {
		
		//****************** Store Data in requestHandlerDataObject  ******************
		RGUserController rgUserCntrl = new RGUserController();
		
		ArrayList queryResult  = new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();			
		
		String queryName	= "";
		String count = "0";
		
		String SessionExp = EnvProperties.getPropertyValue("SessionExp") == null ? "10" : EnvProperties.getPropertyValue("SessionExp");
		
		Integer sessionExpTime= Integer.parseInt("" + SessionExp) + 1;

		if("ADMIN".equals(user))
		{
			queryName = "ACTIVE_LOGGED_ADMIN_CNT_QRY";
		}
		else
		{
			queryName = "ACTIVE_LOGGED_USR_CNT_QRY";
		}
		
		// LAST_1HOUR_LOGGED_USR_CNT_QRY LAST_1HOUR_LOGGED_ADMIN_CNT_QRY
		try
		{	
			params.add(groupId);
			paramTypes.add(0);
			
			params.add(sessionExpTime);
			paramTypes.add(1);
		
			queryResult = rgUserCntrl.getRepositoryItemsFromFile(queryName, params, paramTypes, groupId);

			if(queryResult != null && queryResult.size() > 1)
			{
				String []  temp	= (String [])queryResult.get(1);
				
				count	= temp[0] != null ? temp[0] : "0";
			}				
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRepositoryItemsFromFile", "API_User.java", "UserEP", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
		}
		
		LoginCountResponseDTO response = new LoginCountResponseDTO();
		response.setCount(count);
		
		return Response.status(200).entity(response).build();	
	}
	
	@GET
	@Path("/remit/version")	
	@PermitAll
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.TEXT_PLAIN)
	public Response version() {
		
		//major.minor.patch  (1-9 /  1-99 / 0-99)
		String version = "v1.2.31"; //  //v2.4.6 19-02-2025
		return Response.status(200).entity(version).build();	
	}
	
	@GET
	@Path("/remit/client-check")
	@PermitAll
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response clientCheck(@Context HttpServletRequest request) {

		if (request == null) {
			return Response.status(200).entity("Details Not Found").build();
		}

		Map<String, String> result = new HashMap<>();

		Enumeration<String> headerNames = request.getHeaderNames();
		while (headerNames.hasMoreElements()) {
			String key = (String) headerNames.nextElement();
			String value = request.getHeader(key);
			result.put(key, value);
		}
		
		 
		String ipAddress = request.getRemoteAddr();
		result.put("Remote-Address", ipAddress);

		Logger.log(result.toString(), "All", "ClientCheck", null, Logger.WARNING);
		return Response.status(200).entity(result).build();
	}
	
	@POST
	@Path("/remit/mastercard-status")
	@PermitAll
	@Consumes({ MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML, MediaType.TEXT_PLAIN })
	@Produces(MediaType.APPLICATION_JSON)
	public Response webhookMasterCardTxnStatus(@Context HttpServletRequest request, @Valid String data) {

		Logger.log("webhookMasterCardTxnStatus data = " + data, "WebhookTest.java", "WebhookTest", null, Logger.INFO);

		if (data == null || data.isEmpty()) {
			return Response.status(400).entity("Bad Request").build();
		} else {
			return Response.status(200).entity("OK").build();
		}
	}
	
	@POST
	@Path("/remit/mastercard-rates")
	@PermitAll
	@Consumes({ MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML, MediaType.TEXT_PLAIN })
	@Produces(MediaType.APPLICATION_JSON)
	public Response webhookMasterCardRates(@Context HttpServletRequest request, @Valid String data) {

		Logger.log("webhookMasterCardRates data = " + data, "WebhookTest.java", "WebhookTest", null, Logger.INFO);

		if (data == null || data.isEmpty()) {
			return Response.status(400).entity("Bad Request").build();
		} else {
			return Response.status(200).entity("OK").build();
		}
	}
	
	@POST
	@Path("/remit/mastercard-rfi")
	@PermitAll
	@Consumes({ MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML, MediaType.TEXT_PLAIN })
	@Produces(MediaType.APPLICATION_JSON)
	public Response webhookMasterCardRFI(@Context HttpServletRequest request, @Valid String data) {

		Logger.log("webhookMasterCardRFI data = " + data, "WebhookTest.java", "WebhookTest", null, Logger.INFO);
		
		if (data == null || data.isEmpty()) {
			return Response.status(400).entity("Bad Request").build();
		} else {
			
			new MasterCardNotification().processNotification("HDFC", data);
			
			return Response.status(200).entity("OK").build();
		}
	}
	
	@POST
	@Path("/remit/{groupId}/mastercard-status")
	@PermitAll
	@Consumes({ MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML, MediaType.TEXT_PLAIN })
	@Produces(MediaType.APPLICATION_JSON)
	public Response webhookMasterCardTxnStatus(@PathParam("groupId") String groupId, @Context HttpServletRequest request, @Valid String data) {

		Logger.log("webhookMasterCardTxnStatus groupId = " + groupId + " data = " + data, "WebhookTest.java", "WebhookTestGrp", null, Logger.INFO);

		if (data == null || data.isEmpty()) {
			return Response.status(400).entity("Bad Request").build();
		} else {
			return Response.status(200).entity("OK").build();
		}
	}
	
	@POST
	@Path("/remit/{groupId}/mastercard-rates")
	@PermitAll
	@Consumes({ MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML, MediaType.TEXT_PLAIN })
	@Produces(MediaType.APPLICATION_JSON)
	public Response webhookMasterCardRates(@PathParam("groupId") String groupId, @Context HttpServletRequest request, @Valid String data) {

		Logger.log("webhookMasterCardRates  groupId = " + groupId + " data = " + data, "WebhookTest.java", "WebhookTestGrp", null, Logger.INFO);

		if (data == null || data.isEmpty()) {
			return Response.status(400).entity("Bad Request").build();
		} else {
			return Response.status(200).entity("OK").build();
		}
	}
	
	@POST
	@Path("/remit/{groupId}/mastercard-rfi")
	@PermitAll
	@Consumes({ MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML, MediaType.TEXT_PLAIN })
	@Produces(MediaType.APPLICATION_JSON)
	public Response webhookMasterCardRFI(@PathParam("groupId") String groupId, @Context HttpServletRequest request, @Valid String data) {

		Logger.log("webhookMasterCardRFI  groupId = " + groupId + " data = " + data, "WebhookTest.java", "WebhookTestGrp", null, Logger.INFO);
		
		if (data == null || data.isEmpty()) {
			return Response.status(400).entity("Bad Request").build();
		} else {
			
			new MasterCardNotification().processNotification("HDFC", data);
			
			return Response.status(200).entity("OK").build();
		}
	}

	
	@POST
	@Path("/remit/{groupId}/update-remitter-status")
	@PermitAll
	@Consumes({ MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML, MediaType.TEXT_PLAIN })
	@Produces(MediaType.APPLICATION_JSON)
	public Response updateRemitterStatus(@PathParam("groupId") String groupId, @Context HttpServletRequest request, @Valid String data) {

		Logger.log("updateRemitterStatus data = " + data, "WebhookTest.java", "WebhookTest", null, Logger.INFO);

		if (data == null || data.isEmpty()) {
			return Response.status(400).entity("Bad Request").build();
		} else {
			
			new YesBankCallbackService().updateRemitterStatus(groupId, data);
			
			return Response.status(200).entity("OK").build();
		}
	}
	
	@POST
	@Path("/remit/{groupId}/payin-status")
	@PermitAll
	@Consumes({ MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML, MediaType.TEXT_PLAIN })
	@Produces(MediaType.APPLICATION_JSON)
	public Response confirmPayinStatus(@PathParam("groupId") String groupId, @Context HttpServletRequest request, @Valid String data) {

		Logger.log("confirmPayinStatus data = " + data, "WebhookTest.java", "WebhookTest", null, Logger.INFO);

		if (data == null || data.isEmpty()) {
			return Response.status(400).entity("Bad Request").build();
		} else {
			new YesBankCallbackService().updateConfirmPayinStatus(groupId, data);
			return Response.status(200).entity("OK").build();
		}
	}
	
	@POST
	@Path("/remit/{groupId}/payin-rejected")
	@PermitAll
	@Consumes({ MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML, MediaType.TEXT_PLAIN })
	@Produces(MediaType.APPLICATION_JSON)
	public Response confirmPayinRejected(@PathParam("groupId") String groupId, @Context HttpServletRequest request, @Valid String data) {

		Logger.log("confirmPayinRejected data = " + data, "WebhookTest.java", "WebhookTest", null, Logger.INFO);

		if (data == null || data.isEmpty()) {
			return Response.status(400).entity("Bad Request").build();
		} else {
			
			new YesBankCallbackService().updatePayinRejectedStatus(groupId, data);
			return Response.status(200).entity("OK").build();
		}
	}
	
	@POST
	@Path("/remit/{groupId}/settlement")
	@PermitAll
	@Consumes({ MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML, MediaType.TEXT_PLAIN })
	@Produces(MediaType.APPLICATION_JSON)
	public Response settlement(@PathParam("groupId") String groupId, @Context HttpServletRequest request, @Valid String data) {

		Logger.log("settlement data = " + data, "WebhookTest.java", "WebhookTest", null, Logger.INFO);

		if (data == null || data.isEmpty()) {
			return Response.status(400).entity("Bad Request").build();
		} else {
			return Response.status(200).entity("OK").build();
		}
	}
	
	@POST
	@Path("/remit/{groupId}/payin-refund")
	@PermitAll
	@Consumes({ MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML, MediaType.TEXT_PLAIN })
	@Produces(MediaType.APPLICATION_JSON)
	public Response confirmPayinRefund(@PathParam("groupId") String groupId, @Context HttpServletRequest request, @Valid String data) {

		Logger.log("confirmPayinRefund data = " + data, "WebhookTest.java", "WebhookTest", null, Logger.INFO);

		if (data == null || data.isEmpty()) {
			return Response.status(400).entity("Bad Request").build();
		} else {
			new YesBankCallbackService().updatePayinRefundStatus(groupId, data);
			return Response.status(200).entity("OK").build();
		}
	}
	
	@POST
	@Path("/remit/{groupId}/update-tcs")
	@PermitAll
	@Consumes({ MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML, MediaType.TEXT_PLAIN })
	@Produces(MediaType.APPLICATION_JSON)
	public Response updateTCS(@PathParam("groupId") String groupId, @Context HttpServletRequest request, @Valid String data) {

		Logger.log("updateTCS data = " + data, "WebhookTest.java", "WebhookTest", null, Logger.INFO);

		if (data == null || data.isEmpty()) {
			return Response.status(400).entity("Bad Request").build();
		} else {
			new YesBankCallbackService().updateTCSAmount(groupId, data);
			return Response.status(200).entity("OK").build();
		}
	}
	
	@POST
	@Path("/remit/log")	
	@PermitAll
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.TEXT_PLAIN)
	public Response log(@Valid LoggerRequestDTO logRedDto) {
		
		//SiteValidation
		SiteValidations siteValidation = new SiteValidations();	
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");	

		siteValidation.checkMandatoryTxtbox("groupId", "label.common.admin.groupId", logRedDto.getGroupId()); 
		siteValidation.checkSpaceValueEntered("groupId", "label.common.admin.groupId", logRedDto.getGroupId()); 
		siteValidation.validateLength("groupId", "label.common.admin.groupId", logRedDto.getGroupId(), 1, 12);
		siteValidation.validateNickName("groupId", "label.common.admin.groupId", logRedDto.getGroupId());
		
		siteValidation.checkMandatoryTxtbox("msgLevel", "label.common.admin.msgLevel", logRedDto.getMsgLevel()); 
		siteValidation.checkSpaceValueEntered("msgLevel", "label.common.admin.msgLevel", logRedDto.getMsgLevel()); 
		siteValidation.validateLength("msgLevel", "label.common.admin.msgLevel", logRedDto.getMsgLevel(), 1, 20);
		siteValidation.validateNickName("msgLevel", "label.common.admin.msgLevel", logRedDto.getMsgLevel());
		
		siteValidation.checkMandatoryTxtbox("LogText", "label.common.logtext", logRedDto.getLogText());
		
		siteValidation.checkMandatoryTxtbox("fileName", "label.common.fileName", logRedDto.getLogFileName());
		siteValidation.checkSpaceValueEntered("fileName", "label.common.admin.fileName", logRedDto.getLogFileName());
		siteValidation.validateNickName("fileName", "label.common.admin.fileName", logRedDto.getLogFileName());
		siteValidation.validateLength("fileName", "label.common.admin.fileName", logRedDto.getLogFileName(), 1, 50);
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		
		if(returnErrorMessageText != null && returnErrorMessageText.size() > 0)
		{
			String validationErrors = "";			
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {
				
				Map.Entry pairs = (Map.Entry)it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";	
				
				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String)pairs.getKey()); 
				errorData.put("error", (String)pairs.getValue());
				
				errorList.add(errorData);			
			}
			
			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_GroupServices.java", "SiteValidation", null, Logger.WARNING, logRedDto.getGroupId());
			
			return Response.status(200).entity("fail").build();				
		}
		//SiteValidation
		
		Logger.log(StringEscapeUtils.escapeJava(logRedDto.getLogText()), StringEscapeUtils.escapeJava(logRedDto.getCallerFileName()), logRedDto.getLogFileName(), null, logRedDto.getMsgLevel(), logRedDto.getGroupId());			
		return Response.status(200).entity("success").build();	
	}
	
	@POST
	@Path("/remit/banner-lists")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getBannerList(@Valid BannerRequestDTO bannerAPIReqDto ) throws Throwable{
		
		UserDataListResponseDTO remitAPIRespDTO = new UserDataListResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<BannerRequestDTO>> violations = validator.validate(bannerAPIReqDto);
		
		if(!violations.isEmpty())
		{
			String errorMessage = "";
			for (ConstraintViolation<BannerRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Account Server Side Validation remitAPIReqDto : " + bannerAPIReqDto + "\n errorMessage : " + errorMessage, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", null, Logger.CRITICAL, bannerAPIReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try
		{
			insertResult = apiAuditManager.insertTransferRequestData(bannerAPIReqDto);
		}
		catch(Throwable t)
		{
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + bannerAPIReqDto, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", t, Logger.CRITICAL, bannerAPIReqDto.getGroupId());
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting Account Request : " + bannerAPIReqDto, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", null, Logger.ERROR, bannerAPIReqDto.getGroupId());
		}
		else
		{
			bannerAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Group grp = new Group();
			remitAPIRespDTO = grp.getBannerList(bannerAPIReqDto);
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	
	@POST
	@Path("/remit/ticker-messages")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getTickerData(@Valid BannerRequestDTO bannerAPIReqDto ) throws Throwable{
		
		UserDataListResponseDTO remitAPIRespDTO = new UserDataListResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<BannerRequestDTO>> violations = validator.validate(bannerAPIReqDto);
		
		if(!violations.isEmpty())
		{
			String errorMessage = "";
			for (ConstraintViolation<BannerRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Account Server Side Validation remitAPIReqDto : " + bannerAPIReqDto + "\n errorMessage : " + errorMessage, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", null, Logger.CRITICAL, bannerAPIReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try
		{
			insertResult = apiAuditManager.insertTransferRequestData(bannerAPIReqDto);
		}
		catch(Throwable t)
		{
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + bannerAPIReqDto, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", t, Logger.CRITICAL, bannerAPIReqDto.getGroupId());
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting Account Request : " + bannerAPIReqDto, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", null, Logger.ERROR, bannerAPIReqDto.getGroupId());
		}
		else
		{
			bannerAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Group grp = new Group();
			remitAPIRespDTO = grp.getTickerData(bannerAPIReqDto);
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	@POST
	@Path("/remit/integration-simulator")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response integrationSimulator(@Valid IntgSimulatorRequestDTO intgSimReqDto) throws Throwable {
		
		IntgSimulatorResponseDTO intgSimRespDTO = new IntgSimulatorResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<IntgSimulatorRequestDTO>> violations = validator.validate(intgSimReqDto);
		
		if(!violations.isEmpty())
		{
			String errorMessage = "";
			for (ConstraintViolation<IntgSimulatorRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			intgSimRespDTO.setStatus("F");
			intgSimRespDTO.setErrorCode("2073");
			intgSimRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in RemitGroup Server Side Validation remitAPIReqDto : " + intgSimReqDto + "\n errorMessage : " + errorMessage, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", null, Logger.CRITICAL, intgSimReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try
		{
			insertResult = apiAuditManager.insertTransferRequestData(intgSimReqDto);
		}
		catch(Throwable t)
		{
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + intgSimReqDto, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", t, Logger.CRITICAL, intgSimReqDto.getGroupId());
		}

		if(insertResult == -1)
		{
			intgSimRespDTO.setStatus("F");
			intgSimRespDTO.setErrorCode("2083");
			intgSimRespDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting Account Request : " + intgSimReqDto, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", null, Logger.ERROR, intgSimReqDto.getGroupId());
		}
		else
		{
			intgSimReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == intgSimRespDTO.getErrorCode())
		{
			Group grp = new Group();
			intgSimRespDTO = grp.getIntegrationSimulatedResponse(intgSimReqDto);
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(intgSimRespDTO).build();
	}
	
	@POST
	@Path("/whatsapp")	
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response WhatsAppIncommingMsg() {
		
		String version = "v0.1.1";
		return Response.status(200).entity(version).build();	
	}
	
	@POST
	@Path("/v1/whatsapp")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response IncomingWhatsAppMsgs(@Valid IncomingWhatsAppMsg incomingWhatsAppMsg) throws Throwable {
		
 		Logger.log("incomingWhatsAppMsg : " + incomingWhatsAppMsg.toString(), "RemitUserServicesRESTImpl.java", "incomingWhatsAppMsg", null, Logger.CRITICAL, incomingWhatsAppMsg.getGroupId());
					
		return Response.status(200).entity(incomingWhatsAppMsg.toString()).build();
	}
	
	@POST
	@Path("/remit/check-otp-lists")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getOTPList(@Valid RemitAPIRequestDTO remitAPIReqDto ) throws Throwable{
		
		UserDataListResponseDTO remitAPIRespDTO = new UserDataListResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIReqDto);
		
		if(!violations.isEmpty())
		{
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Account Server Side Validation remitAPIReqDto : " + remitAPIReqDto + "\n errorMessage : " + errorMessage, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try
		{
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDto);
		}
		catch(Throwable t)
		{
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting Account Request : " + remitAPIReqDto, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", null, Logger.ERROR, remitAPIReqDto.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Group grp = new Group();
			remitAPIRespDTO = grp.getOTPData(remitAPIReqDto);
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}


	@POST
	@Path("/captcha/verify-token")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response verifyCaptchaToken(@Valid VerifyOtpRequestDTO requestDto ) throws Throwable{
		
		VerifyOtpResponseDTO responseDTO = new VerifyOtpResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<VerifyOtpRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<VerifyOtpRequestDTO> violation : violations) {
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			responseDTO.setStatus("F");
			responseDTO.setErrorCode("2073");
			responseDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation requestDto :" + requestDto + "\nerrorMessage : " + errorMessage, "RemitGroupServicesRESTImpl..java", "verifyCaptchaToken", null, Logger.CRITICAL, requestDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(requestDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing verifyCaptchaToken :" + requestDto, "RemitGroupServicesRESTImpl..java", "verifyCaptchaToken", t, Logger.CRITICAL, requestDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			responseDTO.setStatus("F");
			responseDTO.setErrorCode("2083");
			responseDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting verifyCaptchaToken :" + requestDto, "RemitGroupServicesRESTImpl..java", "verifyCaptchaToken", null, Logger.ERROR, requestDto.getGroupId());
		}
		else
		{
			requestDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == responseDTO.getErrorCode())
		{
			Group grp = new Group();
			responseDTO = grp.verifyCaptchaToken(requestDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(responseDTO).build();	
	}
	
	@POST
	@Path("/remit/log-v2")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response logWithEncryption(@Valid EncryptedLoggerRequestDTO logDto) {

		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();

		LoggerRequestDTO requestDTO = new LoggerRequestDTO();
		try {
			requestDTO.setGroupId(logDto.getGroupId());
			requestDTO.setLogFileName(logDto.getLogFileName());
			requestDTO.setMsgLevel(logDto.getMsgLevel());
			requestDTO.setStackTrace(logDto.getStackTrace());
			requestDTO.setCallerFileName(logDto.getCallerFileName());

			String logText = logDto.getLogText();
			if (logText != null && !logText.isEmpty()) {
				requestDTO.setLogText(new String(java.util.Base64.getDecoder().decode(logText)));
			}
		} catch (Exception e) {
			requestDTO.setLogText(logDto.getLogText());
			Logger.log("Error in converting log data :" + logDto, "RemitGroupServicesRESTImpl..java", "logWithEncryption", null, Logger.ERROR, logDto.getGroupId());
		}

		try {
			log(requestDTO);

			remitAPIRespDTO.setStatus("S");
			remitAPIRespDTO.setErrorMessage("Success");
			return Response.status(200).entity(remitAPIRespDTO).build();

		} catch (Exception e) {

			Logger.log("Error in saving logs :" + logDto, "RemitGroupServicesRESTImpl..java", "logWithEncryption", null, Logger.ERROR, logDto.getGroupId());

			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorMessage("Error occurred while saving UI logs");
			return Response.status(501).entity(remitAPIRespDTO).build();
		}
	}
	
	@POST
	@Path("/remit/count")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getTxnCount(@Valid TxnCountRequestDTO txnCountAPIReqDto) throws Throwable{
		
		UserDataListResponseDTO remitAPIRespDTO = new UserDataListResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<TxnCountRequestDTO>> violations = validator.validate(txnCountAPIReqDto);
		
		if(!violations.isEmpty())
		{
			String errorMessage = "";
			for (ConstraintViolation<TxnCountRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Account Server Side Validation remitAPIReqDto : " + txnCountAPIReqDto + "\n errorMessage : " + errorMessage, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", null, Logger.CRITICAL, txnCountAPIReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try
		{
			insertResult = apiAuditManager.insertTransferRequestData(txnCountAPIReqDto);
		}
		catch(Throwable t)
		{
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + txnCountAPIReqDto, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", t, Logger.CRITICAL, txnCountAPIReqDto.getGroupId());
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting Account Request : " + txnCountAPIReqDto, "RemitAccountServicesRESTImpl.java", "RemitAccountServicesRESTImpl", null, Logger.ERROR, txnCountAPIReqDto.getGroupId());
		}
		else
		{
			txnCountAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Group grp = new Group();
			remitAPIRespDTO = grp.getTxnCount(txnCountAPIReqDto);
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}

	@GET
	@Path("/remit/onstartup")	
	@PermitAll
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.TEXT_PLAIN)
	public Response onstartup() {
		
		String WEB_NAME =  EnvProperties.getValue("WEB_NAME") == null ?  "" :  EnvProperties.getValue("WEB_NAME"); 
		String KYCDOCPATH =  EnvProperties.getValue("KYCDOCPATH") == null ?  "" :  EnvProperties.getValue("KYCDOCPATH"); 
		String SECUREADMIN =  EnvProperties.getValue("SECUREADMIN") == null ?  "" :  EnvProperties.getValue("SECUREADMIN"); 
		
		//****************** Validate Data in requestHandlerDataObject ****************
		if (!WEB_NAME.isEmpty() && !KYCDOCPATH.isEmpty() && !SECUREADMIN.isEmpty())
		{
		    return Response.status(200).entity("SUCCESS").build();
		} 
		else 
		{
		    return Response.status(200).entity("FAIL").build();
		}
	}
	
	@GET
	@Path("/remit/{groupId}/onstartup")	
	@PermitAll
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.TEXT_PLAIN)
	public Response onstartup(@PathParam("groupId") String groupId) {
		
		String WEB_NAME =  EnvProperties.getValue("WEB_NAME",groupId) == null ?  "" :  EnvProperties.getValue("WEB_NAME",groupId); 
		String KYCDOCPATH =  EnvProperties.getValue("KYCDOCPATH",groupId) == null ?  "" :  EnvProperties.getValue("KYCDOCPATH",groupId); 
		String SECUREADMIN =  EnvProperties.getValue("SECUREADMIN",groupId) == null ?  "" :  EnvProperties.getValue("SECUREADMIN",groupId); 
		
		//****************** Validate Data in requestHandlerDataObject ****************
		if (!WEB_NAME.isEmpty() && !KYCDOCPATH.isEmpty() && !SECUREADMIN.isEmpty())
		{
		    return Response.status(200).entity("SUCCESS").build();
		} 
		else 
		{
		    return Response.status(200).entity("FAIL").build();
		}
	}
	
	@GET
	@Path("/remit/{textToEnc}/enc-stat")	
	@PermitAll
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.TEXT_PLAIN)
	public Response encStat(@PathParam("textToEnc") String textToEnc) {
		
		String encString = "";
		String decString = "";
		boolean validENC = false;
		boolean validDEC = false;
		boolean validENC1 = false;
		boolean validDEC1 = false;
		
		try
		{
			EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
			encString = encDec.encryptString(textToEnc.trim());
			validENC = true;
		}
		catch(Throwable t)
		{
			Logger.log(" Error while encrypting encString ", "RemitGroupServicesRESTImpl.java", "encStat", t, Logger.CRITICAL);
		}
		
		try
		{
			EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
			decString = encDec.decryptString(encString.trim());
			
			if(textToEnc.equals(decString))
				validDEC = true;
		}
		catch(Throwable t)
		{
			Logger.log(" Error while encrypting decString ", "RemitGroupServicesRESTImpl.java", "encStat", t, Logger.CRITICAL);
		}
		
		encString = "";
		
		try
		{
			EncryptionDecryption encDec = EncryptionDecryption.getEncryptionDecryption();
			encString = encDec.encryptString(textToEnc.trim());
			validENC1 = true;
		}
		catch(Throwable t)
		{
			Logger.log(" Error while encrypting encString ", "RemitGroupServicesRESTImpl.java", "encStat", t, Logger.CRITICAL);
		}
		
		decString = "";
		
		try
		{
			EncryptionDecryption encDec = EncryptionDecryption.getEncryptionDecryption();
			decString = encDec.decryptString(encString.trim());
			
			if(textToEnc.equals(decString))
				validDEC1 = true;
		}
		catch(Throwable t)
		{
			Logger.log(" Error while encrypting decString ", "RemitGroupServicesRESTImpl.java", "encStat", t, Logger.CRITICAL);
		}
				
		//****************** Validate Data in requestHandlerDataObject ****************
		if (validENC && validDEC && validENC1 && validDEC1)
		{
		    return Response.status(200).entity("true").build();
		} 
		else 
		{
		    return Response.status(200).entity("false").build();
		}
	}
	
}
