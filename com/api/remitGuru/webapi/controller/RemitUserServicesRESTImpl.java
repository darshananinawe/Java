package com.api.remitGuru.webapi.controller;

import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import javax.servlet.http.HttpServletRequest;
import javax.validation.ConstraintViolation;
import javax.validation.Valid;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;
import javax.ws.rs.Consumes;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

import org.jboss.resteasy.spi.HttpRequest;

import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.UserInfo;
import com.api.remitGuru.web.controller.RGUserController;
import com.api.remitGuru.webapi.entity.AccountUsageRequestDTO;
import com.api.remitGuru.webapi.entity.RecvCurrRequestDTO;
import com.api.remitGuru.webapi.entity.AgentAllowedRecvModesReqDTO;
import com.api.remitGuru.webapi.entity.AgentBranchShiftTimeListReqDTO;
import com.api.remitGuru.webapi.entity.BatelcoSSORequestDTO;
import com.api.remitGuru.webapi.entity.BatelcoSsoResponseDTO;
import com.api.remitGuru.webapi.entity.BusinessRequestDTO;
import com.api.remitGuru.webapi.entity.C2RCRNDataRequestDTO;
import com.api.remitGuru.webapi.entity.C2RCRNDataResponseDTO;
import com.api.remitGuru.webapi.entity.EditWhatsAppTransactionRequestDTO;
import com.api.remitGuru.webapi.entity.EnableWhatsappTxnDtlsReqDTO;
import com.api.remitGuru.webapi.entity.ViewWhatsAppTransactionRequestDTO;
import com.api.remitGuru.webapi.entity.ViewWhatsAppTransactionResponseDTO;
import com.api.remitGuru.webapi.entity.CaptchaRequestDTO;
import com.api.remitGuru.webapi.entity.CaptchaResponseDTO;
import com.api.remitGuru.webapi.entity.ChangeMPINRequestDTO;
import com.api.remitGuru.webapi.entity.CustSessionStartReqDTO;
import com.api.remitGuru.webapi.entity.CustSessionEndReqDTO;
import com.api.remitGuru.webapi.entity.ChangePasswordRequestDTO;
import com.api.remitGuru.webapi.entity.CompromisedTokenRequestDTO;
import com.api.remitGuru.webapi.entity.CheckDedupRequestDTO;
import com.api.remitGuru.webapi.entity.CheckLoginIdRequestDTO;
import com.api.remitGuru.webapi.entity.CityRequestDTO;
import com.api.remitGuru.webapi.entity.CompanyDocumentUploadListRequestDTO; 
import com.api.remitGuru.webapi.entity.ContactDetailsRequestDTO;
import com.api.remitGuru.webapi.entity.CorpProfileDetailsRequestDTO;
import com.api.remitGuru.webapi.entity.CorpProfileDetailsResponseDTO;
import com.api.remitGuru.webapi.entity.CorpUserStatusRequestDTO;
import com.api.remitGuru.webapi.entity.CrmLeadsRequestDTO;
import com.api.remitGuru.webapi.entity.DirRegDataResponseDTO;
import com.api.remitGuru.webapi.entity.EditAuthorizeDetailsRequestDTO;
import com.api.remitGuru.webapi.entity.EditCompanyDetailsRequestDTO;
import com.api.remitGuru.webapi.entity.EditCompanyDirectorRequestDTO;
import com.api.remitGuru.webapi.entity.EditCompanyRegistrationDetailsRequestDTO;
import com.api.remitGuru.webapi.entity.EditProfileRequestDTO;
import com.api.remitGuru.webapi.entity.EditSenderRequestDTO;
import com.api.remitGuru.webapi.entity.EditUserProfileRequestDTO;
import com.api.remitGuru.webapi.entity.EmailVerificationRequestDTO;
import com.api.remitGuru.webapi.entity.FatcaAcceptFlagRequestDTO;
import com.api.remitGuru.webapi.entity.FircoStatusRespDTO;
import com.api.remitGuru.webapi.entity.ForgotLoginIdRequestDTO;
import com.api.remitGuru.webapi.entity.ForogtPasswordRequestDTO;
import com.api.remitGuru.webapi.entity.GetCallBackRequestDTO;
import com.api.remitGuru.webapi.entity.HolidayListsReqDTO;
import com.api.remitGuru.webapi.entity.IfrRegistrationResponseDTO;
import com.api.remitGuru.webapi.entity.IfrUserRequestDTO;
import com.api.remitGuru.webapi.entity.IndustryListRequestDTO;
import com.api.remitGuru.webapi.entity.IndustrySubTypeListRequestDTO;
import com.api.remitGuru.webapi.entity.KYCPreferenceRequestDTO;
import com.api.remitGuru.webapi.entity.LoginAdminMfaRequestDto;
import com.api.remitGuru.webapi.entity.LoginAuthRequestDto;
import com.api.remitGuru.webapi.entity.LoginIdRequestDTO;
import com.api.remitGuru.webapi.entity.LoginIdResponseDTO;
import com.api.remitGuru.webapi.entity.LoginRequestDTO;
import com.api.remitGuru.webapi.entity.LoginResponseDTO;
import com.api.remitGuru.webapi.entity.MPINRequestDTO;
import com.api.remitGuru.webapi.entity.ParentCompanyResponseDTO;
import com.api.remitGuru.webapi.entity.ProcessPartnerRequestDTO;
import com.api.remitGuru.webapi.entity.RIBLoginRequestDTO;
import com.api.remitGuru.webapi.entity.RationalFXResponseDTO;
import com.api.remitGuru.webapi.entity.RecvCountryRequestDTO;
import com.api.remitGuru.webapi.entity.RedeemCheckReqDTO;
import com.api.remitGuru.webapi.entity.RedeemCheckResDTO;
import com.api.remitGuru.webapi.entity.ReferralDetailsReqDTO;
import com.api.remitGuru.webapi.entity.ReferralDetailsRequestDTO;
import com.api.remitGuru.webapi.entity.ReferralDetailsResDTO;
import com.api.remitGuru.webapi.entity.RefreshTokenRequestDTO;
import com.api.remitGuru.webapi.entity.RegistrationRequestDTO;
import com.api.remitGuru.webapi.entity.RegisterFirebaseTokenRequestDTO;
import com.api.remitGuru.webapi.entity.RegistrationResponseDTO;
import com.api.remitGuru.webapi.entity.RemitAPIRequestDTO;
import com.api.remitGuru.webapi.entity.RemitAPIResponseDTO;
import com.api.remitGuru.webapi.entity.ResetPasswordRequestDTO;
import com.api.remitGuru.webapi.entity.SendOtpRequestDTO;
import com.api.remitGuru.webapi.entity.SenderCategoryResponseDTO;
import com.api.remitGuru.webapi.entity.SenderConsentRequestDTO;
import com.api.remitGuru.webapi.entity.SenderDataResponseDTO;
import com.api.remitGuru.webapi.entity.SenderKYCDataResponseDTO;
import com.api.remitGuru.webapi.entity.SenderProfileRequestDTO;
import com.api.remitGuru.webapi.entity.SenderSignupSSORequestDTO;
import com.api.remitGuru.webapi.entity.SofDtlsDeclarationReqDTO;
import com.api.remitGuru.webapi.entity.StateRequestDTO;
import com.api.remitGuru.webapi.entity.UniqueIdentiferRequestDTO;
import com.api.remitGuru.webapi.entity.UnlockAccountRequestDTO;
import com.api.remitGuru.webapi.entity.UserActiveInactiveRequestDTO;
import com.api.remitGuru.webapi.entity.UserDataListRequestDTO;
import com.api.remitGuru.webapi.entity.UserDataListResponseDTO;
import com.api.remitGuru.webapi.entity.UserDataRequestDTO;
import com.api.remitGuru.webapi.entity.UserDocumentRequestDTO;
import com.api.remitGuru.webapi.entity.UserDocumentResponseDTO;
import com.api.remitGuru.webapi.entity.UserFeedBackFlagResponseDTO;
import com.api.remitGuru.webapi.entity.UserFeedBackReqDTO;
import com.api.remitGuru.webapi.entity.UserFeedBackRequestDTO;
import com.api.remitGuru.webapi.entity.UserLoginTechDetailsRequestDTO;
import com.api.remitGuru.webapi.entity.UserOTPOptionRequestDTO;
import com.api.remitGuru.webapi.entity.UserRefEarnRedeemResDTO;
import com.api.remitGuru.webapi.entity.UserRiskProfileResponseDTO;
import com.api.remitGuru.webapi.entity.VerificationTokenResponseDTO;
import com.api.remitGuru.webapi.entity.VerifyOtpRequestDTO;
import com.api.remitGuru.webapi.entity.VerifyOtpResponseDTO;
import com.api.remitGuru.webapi.entity.VerifyRequestDTO;
import com.api.remitGuru.webapi.entity.VerifyResponseDTO;
import com.api.remitGuru.webapi.entity.WiseNewRegProfileRequestDTO;
import com.api.remitGuru.webapi.entity.WiseNewRegProfileResponseDTO;
import com.api.remitGuru.webapi.entity.WiseProfileVerifyResponseDTO;
import com.api.remitGuru.webapi.entity.WiseRegistrationRequestDTO;
import com.api.remitGuru.webapi.entity.WiseRegistrationResponseDTO;
import com.api.remitGuru.webapi.entity.NotificationRequestDTO;
import com.api.remitGuru.webapi.entity.EasyWireTransferRequestDTO;
import com.api.remitGuru.webapi.entity.CorpAuthsignatoryUser;
import com.api.remitGuru.webapi.entity.StatusCodeRequestDTO;
import com.api.remitGuru.webapi.entity.BeneficiaryRequestDTO;
import com.api.remitGuru.webapi.entity.BeneficiaryResponseDTO;
import com.api.remitGuru.webapi.entity.RepresentativeUserReq;
import com.api.remitGuru.webapi.entity.TransfastCatalogRequestDTO;
import com.api.remitGuru.webapi.entity.QrCodeDetailsRequestDTO;
import com.api.remitGuru.webapi.entity.CorpUserSignUpRequestDTO;
import com.api.remitGuru.webapi.entity.ErrorDataListRequestDto;
import com.api.remitGuru.webapi.entity.ErrorDataListResponseDto;
import com.api.remitGuru.webapi.entity.ExchangeRateRequestDTO;
import com.api.remitGuru.webapi.entity.ReferralExtraDocRequestDTO;
import com.api.remitGuru.webapi.entity.ConsentRequestDTO;
import com.api.remitGuru.webapi.entity.EmpOccupationListReqDTO;
import com.api.remitGuru.webapi.entity.EmpOccupationListResDTO;
import com.api.remitGuru.webapi.entity.ReqMoneyTransactionRequestDTO;
import com.api.remitGuru.webapi.entity.ReqMoneyTransactionResponseDTO;
import com.api.remitGuru.webapi.entity.AddCompanySSORequestDTO;
import com.api.remitGuru.webapi.entity.AddCompanySsoResponseDTO;
import com.api.remitGuru.webapi.entity.GetCompanyClietListRequestDTO;
import com.api.remitGuru.webapi.entity.GetCompanyClietListResponseDTO;
import com.api.remitGuru.webapi.entity.GetCompanyClientInfoRequestDTO;
import com.api.remitGuru.webapi.entity.GetCompanyClientInfoResponseDTO;
import com.api.remitGuru.webapi.entity.ModifyCompanySSORequestDTO;
import com.api.remitGuru.webapi.entity.CompanyDataResponseDTO;
import com.api.remitGuru.webapi.entity.CustSessionEventReqDTO;

import com.api.remitGuru.webapi.entity.DeleteCompanyClientRequestDTO;

import com.api.remitGuru.webapi.filter.AuthRequired;
import com.api.remitGuru.webapi.filter.CheckToken;
import com.api.remitGuru.webapi.filter.PermitAll;
import com.api.remitGuru.webapi.service.APIAuditManager;
import com.api.remitGuru.webapi.service.Account;
import com.api.remitGuru.webapi.service.CaptchaGenerator;
import com.api.remitGuru.webapi.service.CaptchaGeneratorNew;
import com.api.remitGuru.webapi.service.Country;
import com.api.remitGuru.webapi.service.ProcessingPartner;
import com.api.remitGuru.webapi.service.Receiver;
import com.api.remitGuru.webapi.service.User;
import com.api.remitGuru.webapi.validation.constraints.NoEncryption;
import com.api.remitGuru.webapi.entity.DigitalFootprintRequestDTO;
import com.api.remitGuru.webapi.entity.PageFlowTrackerRequestDTO;

import com.api.remitGuru.webapi.entity.PinCodeMasterRequestDTO;
import com.api.remitGuru.webapi.entity.PinCodeMasterResponseDTO;
import com.api.remitGuru.webapi.entity.UserRiskProfileDTO;
import com.api.remitGuru.webapi.entity.FeedbackDataResponseDTO;
import com.api.remitGuru.webapi.entity.FeedbackDataListRequestDto;
import com.api.remitGuru.webapi.entity.UserFeedbackQuestionnaireRequestDTO;
import com.api.remitGuru.webapi.entity.UserFeedBackFlagRequestDTO;

import com.api.remitGuru.webapi.entity.SCBIntegrationRequestDTO;
import com.api.remitGuru.webapi.entity.OnboardingSSORequestDTO;
import com.api.remitGuru.webapi.entity.OnboardingSSOResponseDTO;
import com.api.remitGuru.webapi.entity.RelationshipManagerDetailsReqDTO;
import com.api.remitGuru.webapi.entity.AutoRegistrationDTO;

//@io.swagger.annotations.Api(value = "User Service APIs")
@Path("/")
public class RemitUserServicesRESTImpl {	
	
	@POST
	@Path("/usr/nationality-lists")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getNationalityList(@Valid UserDataListRequestDTO remitAPIReqDto) throws Throwable {
		
		UserDataListResponseDTO countryListRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			countryListRespDTO.setStatus("F");
			countryListRespDTO.setErrorCode("2073");
			countryListRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation : nationality-lists : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			countryListRespDTO.setStatus("F");
			countryListRespDTO.setErrorCode("2083");
			countryListRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIReqDto.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == countryListRespDTO.getErrorCode())
		{
			Country cnt = new Country();
			countryListRespDTO = cnt.getNationalityList(remitAPIReqDto);	
		}		
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(countryListRespDTO).build();
	}
	
	@POST
	@Path("/usr/citizenship-lists")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getCitizenshipList(@Valid UserDataListRequestDTO remitAPIReqDto) throws Throwable {
		
		UserDataListResponseDTO countryListRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			countryListRespDTO.setStatus("F");
			countryListRespDTO.setErrorCode("2073");
			countryListRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation : citizenship-lists : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			countryListRespDTO.setStatus("F");
			countryListRespDTO.setErrorCode("2083");
			countryListRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIReqDto.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == countryListRespDTO.getErrorCode())
		{
			Country cnt = new Country();
			countryListRespDTO = cnt.getCitizenshipList(remitAPIReqDto);	
		}		
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(countryListRespDTO).build();
	}
	
	@POST
	@Path("/usr/sending-country-lists")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response sendingCountryList(@Valid StateRequestDTO remitAPIReqDto ) throws Throwable {
		
		UserDataListResponseDTO countryListRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<StateRequestDTO>> violations = validator.validate(remitAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<StateRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			countryListRespDTO.setStatus("F");
			countryListRespDTO.setErrorCode("2073");
			countryListRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			countryListRespDTO.setStatus("F");
			countryListRespDTO.setErrorCode("2083");
			countryListRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIReqDto.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == countryListRespDTO.getErrorCode())
		{
			Country cnt = new Country();
			countryListRespDTO = cnt.getSendingCountryList(remitAPIReqDto);	
		}		
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(countryListRespDTO).build();
	}
	
	@POST
	@Path("/usr/country-lists")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response countryList(@Valid RemitAPIRequestDTO remitAPIReqDto ) throws Throwable {
		
		UserDataListResponseDTO countryListRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		
		if("HDFC".equals(remitAPIReqDto.getGroupId()))
		{
			Logger.log("country-list api 00000", "RemitUserServicesRESTImpl.java","RemitUserServicesRESTImpl", null, Logger.INFO, remitAPIReqDto.getGroupId());
		}
		
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			countryListRespDTO.setStatus("F");
			countryListRespDTO.setErrorCode("2073");
			countryListRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		if("HDFC".equals(remitAPIReqDto.getGroupId()))
		{
			Logger.log("country-list api 1111", "RemitUserServicesRESTImpl.java","RemitUserServicesRESTImpl", null, Logger.INFO, remitAPIReqDto.getGroupId());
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
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			countryListRespDTO.setStatus("F");
			countryListRespDTO.setErrorCode("2083");
			countryListRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIReqDto.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if("HDFC".equals(remitAPIReqDto.getGroupId()))
		{
			Logger.log("country-list api 22222", "RemitUserServicesRESTImpl.java","RemitUserServicesRESTImpl", null, Logger.INFO, remitAPIReqDto.getGroupId());
		}
		
		if(null == countryListRespDTO.getErrorCode())
		{
			Country cnt = new Country();
			try {
				countryListRespDTO = cnt.getActiveGroupCountryCurrency(remitAPIReqDto);
			} catch (Throwable t) {
				Logger.log("4003 Error in getActiveGroupCountryCurrency()", "RemitAPIRequestFilter.java","RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			}	
		}		
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(countryListRespDTO).build();
	}
	
	@POST
	@Path("/usr/country-phone-codes")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response countryPhoneCodeList(@Valid UserDataListRequestDTO remitAPIReqDto ) throws Throwable{
		
		UserDataListResponseDTO cntPhoneCodeListRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			cntPhoneCodeListRespDTO.setStatus("F");
			cntPhoneCodeListRespDTO.setErrorCode("2073");
			cntPhoneCodeListRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			cntPhoneCodeListRespDTO.setStatus("F");
			cntPhoneCodeListRespDTO.setErrorCode("2083");
			cntPhoneCodeListRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIReqDto.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == cntPhoneCodeListRespDTO.getErrorCode())
		{
			Country cnt = new Country();
			cntPhoneCodeListRespDTO = cnt.countryPhoneCode(remitAPIReqDto);	
		}		
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(cntPhoneCodeListRespDTO).build();
	}
	
	@POST
	@Path("/usr/get-country-detail-list")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response countryDetailList(@Valid UserDataListRequestDTO remitAPIReqDto )  throws Throwable {
		
		UserDataListResponseDTO cntDetailListRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			cntDetailListRespDTO.setStatus("F");
			cntDetailListRespDTO.setErrorCode("2073");
			cntDetailListRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			cntDetailListRespDTO.setStatus("F");
			cntDetailListRespDTO.setErrorCode("2083");
			cntDetailListRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIReqDto.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == cntDetailListRespDTO.getErrorCode())
		{
			Country cnt = new Country();
			cntDetailListRespDTO = cnt.countryDetail(remitAPIReqDto);	
		}		
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(cntDetailListRespDTO).build();
	}
	
	@POST
	@Path("/usr/recv-currency-lists")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getGroupCurrencyReceivingList(@Valid RecvCurrRequestDTO recvCurrReqDto) throws Throwable {
		
		UserDataListResponseDTO countryListRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RecvCurrRequestDTO>> violations = validator.validate(recvCurrReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RecvCurrRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			countryListRespDTO.setStatus("F");
			countryListRespDTO.setErrorCode("2073");
			countryListRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + recvCurrReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, recvCurrReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(recvCurrReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + recvCurrReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, recvCurrReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			countryListRespDTO.setStatus("F");
			countryListRespDTO.setErrorCode("2083");
			countryListRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + recvCurrReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, recvCurrReqDto.getGroupId());
		}
		else
		{
			recvCurrReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == countryListRespDTO.getErrorCode())
		{
			Country cnt = new Country();
			countryListRespDTO = cnt.getGroupCurrencyReceivingList(recvCurrReqDto);	
		}		
		//****************** Process Request ******************************
		
		return Response.status(200).entity(countryListRespDTO).build();
	}
	
	@POST
	@Path("/usr/recv-country-lists")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getGroupCountryCurrencyReceivingList(@Valid RecvCountryRequestDTO recvCntReqDto ) throws Throwable {
		
		UserDataListResponseDTO countryListRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RecvCountryRequestDTO>> violations = validator.validate(recvCntReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RecvCountryRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			countryListRespDTO.setStatus("F");
			countryListRespDTO.setErrorCode("2073");
			countryListRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + recvCntReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, recvCntReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(recvCntReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + recvCntReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, recvCntReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			countryListRespDTO.setStatus("F");
			countryListRespDTO.setErrorCode("2083");
			countryListRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + recvCntReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, recvCntReqDto.getGroupId());
		}
		else
		{
			recvCntReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == countryListRespDTO.getErrorCode())
		{
			Country cnt = new Country();
			countryListRespDTO = cnt.getGroupCountryCurrencyReceivingList(recvCntReqDto);	
		}		
		//****************** Process Request ******************************
		
		return Response.status(200).entity(countryListRespDTO).build();
	}
	
	@POST
	@Path("/usr/country-states")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getStateList(@Valid StateRequestDTO stateAPIReqDto ) throws Throwable{
		
		UserDataListResponseDTO remitAPIRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<StateRequestDTO>> violations = validator.validate(stateAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<StateRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + stateAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, stateAPIReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(stateAPIReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + stateAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, stateAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + stateAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, stateAPIReqDto.getGroupId());
		}
		else
		{
			stateAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Country cnt = new Country();
			remitAPIRespDTO = cnt.getState(stateAPIReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/usr/state-cities")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getCityList(@Valid CityRequestDTO cityAPIReqDto ) throws Throwable{
		
		UserDataListResponseDTO cityListAPIRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<CityRequestDTO>> violations = validator.validate(cityAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<CityRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			cityListAPIRespDTO.setStatus("F");
			cityListAPIRespDTO.setErrorCode("2073");
			cityListAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + cityAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, cityAPIReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(cityAPIReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + cityAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, cityAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			cityListAPIRespDTO.setStatus("F");
			cityListAPIRespDTO.setErrorCode("2083");
			cityListAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + cityAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, cityAPIReqDto.getGroupId());
		}
		else
		{
			cityAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == cityListAPIRespDTO.getErrorCode())
		{
			Country cnt = new Country();
			cityListAPIRespDTO = cnt.getStateCity(cityAPIReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(cityListAPIRespDTO).build();	
	}

	@POST
	@Path("/usr/corp-signup")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response corpSignup(@Valid CorpUserSignUpRequestDTO regAPIReqDto, @Context HttpServletRequest request) throws Throwable {
		
		RegistrationResponseDTO remitAPIRespDTO = new RegistrationResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(regAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + regAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, regAPIReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(regAPIReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + regAPIReqDto, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", t, Logger.CRITICAL, regAPIReqDto.getGroupId());
		}
		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + regAPIReqDto, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.ERROR,regAPIReqDto.getGroupId().toUpperCase());
		}
		else
		{
			regAPIReqDto.setRemitRequestId("" +insertResult);
		}
		
		Map<String, String> result = new HashMap<>();

		Enumeration<String> headerNames = request.getHeaderNames();
		while (headerNames.hasMoreElements()) {
			String key = (String) headerNames.nextElement();
			String value = request.getHeader(key);
			result.put(key, value);
		}

		//Logger.log(result.toString(), "RemitUserServicesRESTImpl.java", "HeaderName", null, Logger.WARNING);
		
		String ip = request.getHeader("x-forwarded-for") == null ? "" : request.getHeader("x-forwarded-for");  
		String sec = request.getHeader("sec-ch-ua")  == null ? "" : request.getHeader("sec-ch-ua");  
		
		//Logger.log("ip :"+ip +": sec :"+sec, "RemitUserServicesRESTImpl.java", "HeaderName", null, Logger.WARNING);
		
		if(ip != null && !"".equals(ip))
		{
			ip = ip.split(",")[0];
		}
		
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		if(ip !=null && !ip.isEmpty())  
			regAPIReqDto.setIpAddress(ip);
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User usr = new User();
			remitAPIRespDTO = usr.corpSignup(regAPIReqDto);	
			 
		}
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	
	@POST
	@Path("/usr/signup")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response signup(@Valid RegistrationRequestDTO regAPIReqDto, @Context HttpServletRequest request) throws Throwable {
		
		RegistrationResponseDTO remitAPIRespDTO = new RegistrationResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(regAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + regAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, regAPIReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(regAPIReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + regAPIReqDto, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", t, Logger.CRITICAL, regAPIReqDto.getGroupId());
		}
		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + regAPIReqDto, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.ERROR,regAPIReqDto.getGroupId().toUpperCase());
		}
		else
		{
			regAPIReqDto.setRemitRequestId("" +insertResult);
		}
		
		Map<String, String> result = new HashMap<>();

		Enumeration<String> headerNames = request.getHeaderNames();
		while (headerNames.hasMoreElements()) {
			String key = (String) headerNames.nextElement();
			String value = request.getHeader(key);
			result.put(key, value);
		}

		//Logger.log(result.toString(), "RemitUserServicesRESTImpl.java", "HeaderName", null, Logger.WARNING);
		
		String ip = request.getHeader("x-forwarded-for") == null ? "" : request.getHeader("x-forwarded-for");  
		String sec = request.getHeader("sec-ch-ua")  == null ? "" : request.getHeader("sec-ch-ua");  
		
		//Logger.log("ip :"+ip +": sec :"+sec, "RemitUserServicesRESTImpl.java", "HeaderName", null, Logger.WARNING);
		
		if(ip != null && !"".equals(ip))
		{
			ip = ip.split(",")[0];
		}
		
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		if(ip !=null && !ip.isEmpty())  
			regAPIReqDto.setIpAddress(ip);
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User usr = new User();
			remitAPIRespDTO = usr.signup(regAPIReqDto);	
		}
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	@POST
	@Path("/usr/check-loginid")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response checkLoginId(@Valid CheckLoginIdRequestDTO checkLoginIdReqDto ) throws Throwable{
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<CheckLoginIdRequestDTO>> violations = validator.validate(checkLoginIdReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<CheckLoginIdRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + checkLoginIdReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, checkLoginIdReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(checkLoginIdReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + checkLoginIdReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, checkLoginIdReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + checkLoginIdReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, checkLoginIdReqDto.getGroupId());
		}
		else
		{
			checkLoginIdReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User usr = new User();
			remitAPIRespDTO = usr.checkLoginId(checkLoginIdReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/usr/check-dedupe")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response checkDedupe(@Valid CheckDedupRequestDTO checkDedupReqDto ) throws Throwable{
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<CheckDedupRequestDTO>> violations = validator.validate(checkDedupReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<CheckDedupRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + checkDedupReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, checkDedupReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(checkDedupReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + checkDedupReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, checkDedupReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + checkDedupReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, checkDedupReqDto.getGroupId());
		}
		else
		{
			checkDedupReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User usr = new User();
			remitAPIRespDTO = usr.checkDedupe(checkDedupReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}	
	
	@POST
	@Path("/usr/save-leads-v2")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response addRegistrationLeadsData(@Valid RegistrationRequestDTO regAPIReqDto)  throws Throwable{
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(regAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + regAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, regAPIReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(regAPIReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + regAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, regAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + regAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, regAPIReqDto.getGroupId());
		}
		else
		{
			regAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User usr = new User();
			remitAPIRespDTO = usr.addRegistrationLeadsData(regAPIReqDto);	
		}
		//****************** Process Request ******************************
				
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	
	@POST
	@Path("/usr/save-leads")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response saveLeadsOtp(@Valid RegistrationRequestDTO regAPIReqDto) throws Throwable{
		
		VerificationTokenResponseDTO remitAPIRespDTO = new VerificationTokenResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(regAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + regAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, regAPIReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(regAPIReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + regAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, regAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + regAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, regAPIReqDto.getGroupId());
		}
		else
		{
			regAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User usr = new User();
			remitAPIRespDTO = usr.saveLeadsOtp(regAPIReqDto);	
		}
		//****************** Process Request ******************************
				
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	@POST
	@Path("/usr/teller-login")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response doLoginTLR(@Valid LoginRequestDTO loginReqDto , @Context HttpServletRequest request) throws Throwable {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<LoginRequestDTO>> violations = validator.validate(loginReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<LoginRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation : login : " + loginReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, loginReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(loginReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + loginReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, loginReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + loginReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, loginReqDto.getGroupId());
		}
		else
		{
			loginReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		Map<String, String> result = new HashMap<>();

		Enumeration<String> headerNames = request.getHeaderNames();
		while (headerNames.hasMoreElements()) {
			String key = (String) headerNames.nextElement();
			String value = request.getHeader(key);
			result.put(key, value);
		}

		//****************** Set Ip for Request ******************
		
		//Logger.log(result.toString(), "RemitUserServicesRESTImpl.java", "HeaderName", null, Logger.WARNING);
		
		String ip = request.getHeader("x-forwarded-for") == null ? "" : request.getHeader("x-forwarded-for");  
		String sec = request.getHeader("sec-ch-ua")  == null ? "" : request.getHeader("sec-ch-ua");  
		
		//Logger.log("ip :"+ip +": sec :"+sec, "RemitUserServicesRESTImpl.java", "HeaderName", null, Logger.WARNING);
		
		if(ip != null && !"".equals(ip))
		{
			loginReqDto.setIpAddress(ip.split(",")[0]);
		}
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User userService = new User();
			remitAPIRespDTO = userService.doLoginTLR(loginReqDto);
		}
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/usr/login")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response doLogin(@Valid LoginRequestDTO loginReqDto , @Context HttpServletRequest request) throws Throwable {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<LoginRequestDTO>> violations = validator.validate(loginReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<LoginRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation : login : " + loginReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, loginReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(loginReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + loginReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, loginReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + loginReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, loginReqDto.getGroupId());
		}
		else
		{
			loginReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		Map<String, String> result = new HashMap<>();

		Enumeration<String> headerNames = request.getHeaderNames();
		while (headerNames.hasMoreElements()) {
			String key = (String) headerNames.nextElement();
			String value = request.getHeader(key);
			result.put(key, value);
		}

		//****************** Set Ip for Request ******************
		
		//Logger.log(result.toString(), "RemitUserServicesRESTImpl.java", "HeaderName", null, Logger.WARNING);
		
		String ip = request.getHeader("x-forwarded-for") == null ? "" : request.getHeader("x-forwarded-for");  
		String sec = request.getHeader("sec-ch-ua")  == null ? "" : request.getHeader("sec-ch-ua");  
		
		//Logger.log("ip :"+ip +": sec :"+sec, "RemitUserServicesRESTImpl.java", "HeaderName", null, Logger.WARNING);
		
		if(ip != null && !"".equals(ip))
		{
			loginReqDto.setIpAddress(ip.split(",")[0]);
		}
		if ("OEQ".equalsIgnoreCase(loginReqDto.getGroupId())) {
			Logger.log("Public IP set to request:from login 1" + ip + " for User: " + loginReqDto.getUserId(),
					"RemitUserServicesRESTImpl.java", "ipAddress", null, Logger.INFO, loginReqDto.getGroupId());
			
			Logger.log("headerNames : " + result + " set ip : " + loginReqDto.getIpAddress(),
					"RemitUserServicesRESTImpl.java", "ipAddress", null, Logger.INFO, loginReqDto.getGroupId());
		}
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User userService = new User();
			remitAPIRespDTO = userService.doLogin(loginReqDto);
		}
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/usr/logout")
	@AuthRequired
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response logout(@Valid RemitAPIRequestDTO remitAPIReqDto, @Context HttpServletRequest request) throws Throwable {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIReqDto.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User userService = new User();
			if("BRANCH".equals(remitAPIReqDto.getChannelId())) {
				remitAPIRespDTO = userService.logoutUser((String)request.getAttribute("ent_send_ulId"), (String)request.getAttribute("ent_send_grpId"),remitAPIReqDto); //user_info.
			} else {
				remitAPIRespDTO = userService.logoutUser((String)request.getAttribute("ulId"), (String)request.getAttribute("groupId"),remitAPIReqDto); //user_info.
			}
		}
		
		remitAPIRespDTO.setRequestId(remitAPIReqDto.getRequestId());
		remitAPIRespDTO.setResponseType(remitAPIReqDto.getRequestType());
		remitAPIRespDTO.setGroupId(remitAPIReqDto.getGroupId());
		remitAPIRespDTO.setResponseId(remitAPIReqDto.getRemitRequestId());
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}

	@POST
	@Path("/usr/refresh-token")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	@CheckToken
	public Response refreshToken(@Valid RefreshTokenRequestDTO refreshToken ) throws Throwable {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RefreshTokenRequestDTO>> violations = validator.validate(refreshToken);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RefreshTokenRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + refreshToken + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, refreshToken.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}	
		String groupId 	= refreshToken.getGroupId();
		String userId 	= refreshToken.getUserId();
		String token 	= refreshToken.getToken();
		
		String tokenUlId = "";
		RGUserController usrCntrl = new RGUserController();
		ArrayList<String []> result = new ArrayList<>();
		
		if("BT".equals(groupId))
		{
			ArrayList resultToken = new ArrayList();
			try
			{
				resultToken = usrCntrl.getLastAccessTimeFromToken(groupId, userId, token);
			}
			catch (Throwable e1) 
			{
			}
			
			if(null != resultToken && resultToken.size() > 0)
			{
				String [] data 	= (String[]) resultToken.get(0);
				//lastAccessTime 	= (data[5] == null ? data[6] : data[5]);
				//dbDateTime 		= (data[11]);
				tokenUlId			= (data[3] == null ? "0" : data[3]);
			}
			
			if(!"".equals(tokenUlId))
			{
				try
				{
					result = usrCntrl.getTokenExpDtlsFromUlId(groupId, userId, tokenUlId);
				}
				catch (Throwable e1) 
				{
				}
			}
		}
		else
		{
			try
			{
				result = usrCntrl.getTokenExpDtls(groupId, userId, token);
			}
			catch (Throwable e1) 
			{
			}
		}
		
		if(null != result && result.size() > 0) 
		{
			UserInfo userInfo = new UserInfo();
			
			String[] temp = result.get(0);
			
			String ulId = temp[0];
			String roleId = temp[1];
			String roleType = temp[2];
			String sessionId = temp[3];
			boolean forceChangePassword = "Y".equals(temp[4]) ? true : false;
			String timeZone = temp[7];
			String timeZone_tz = temp[9];
			String branchId = temp[12];
			String agencyId = temp[13];
			String tellerId = temp[14];
			String tellerUlId = temp[15];
			
			userInfo.setGroupId(groupId);
			userInfo.setLoginulId(ulId);
			userInfo.setUserId(userId);
			userInfo.setRoleId(roleId);
			userInfo.setRoleType(roleType);
			userInfo.setSessionId(sessionId);
			userInfo.setForceChangePassword(forceChangePassword);
			userInfo.setTimeZone(timeZone);
			userInfo.setTimeZone_tz(timeZone_tz);
			
			if("BRANCH".equals(refreshToken.getChannelId()))
			{
				userInfo.setEntityId(agencyId);
				userInfo.setBranchId(branchId);
				userInfo.setTellerId(tellerId);
				userInfo.setTellerUlId(tellerUlId);
				
				userInfo.setEntSendGrpId(refreshToken.getGroupId());
				userInfo.setEntSendUserId(userId);
				userInfo.setEntSendUlId(ulId);
			}
			
//			Used in generateToken()
//			claims.put("entityId", userObj.getEntityId());
//			claims.put("branchId", userObj.getBranchId());
//			claims.put("ent_send_grpId", userObj.getEntSendGrpId());
//			claims.put("ent_send_userId", userObj.getEntSendUserId());
//			claims.put("ent_send_ulId", userObj.getEntSendUlId());
//			
			String newToken = new User().generateToken(userInfo);
			
			remitAPIRespDTO.setStatus("S");
			remitAPIRespDTO.setToken(newToken);
			return Response.status(200).entity(remitAPIRespDTO).build();
		}
		else 
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			//remitAPIRespDTO.setErrorMessage("Unauthorized");
			remitAPIRespDTO.setErrorMessage("Your session has expired. Please login again to continue.");
			return Response.status(401).entity(remitAPIRespDTO).build();
		}
	}
	
	@POST
	@Path("/usr/rib-login-sso")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response doRIBLogin(@Valid RIBLoginRequestDTO loginReqDto ) throws Throwable {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RIBLoginRequestDTO>> violations = validator.validate(loginReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RIBLoginRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation : login : " + remitAPIRespDTO + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, loginReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(loginReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + loginReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, loginReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + loginReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, loginReqDto.getGroupId());
		}
		else
		{
			loginReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User userService = new User();
			remitAPIRespDTO = userService.doRIBLogin(loginReqDto);
		}
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/usr/rib-login-lead-sso")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response doRIBLeadLogin(@Valid RIBLoginRequestDTO loginReqDto ) throws Throwable {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RIBLoginRequestDTO>> violations = validator.validate(loginReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RIBLoginRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation : login : " + remitAPIRespDTO + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, loginReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(loginReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + loginReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, loginReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + loginReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, loginReqDto.getGroupId());
		}
		else
		{
			loginReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User userService = new User();
			remitAPIRespDTO = userService.doRIBLeadLogin(loginReqDto);
		}
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/usr/change-password")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response modifyPassword(@Valid ChangePasswordRequestDTO changePassReqDto, @Context HttpServletRequest request) throws Throwable{
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(changePassReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + changePassReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL,changePassReqDto.getGroupId().toUpperCase());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(changePassReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + changePassReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, changePassReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + changePassReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, changePassReqDto.getGroupId());
		}
		else
		{
			changePassReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User usr = new User();
			remitAPIRespDTO = usr.modifyPassword(changePassReqDto, (String)request.getAttribute("roleType"));	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/usr/user-category")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getSenderCategory(@Valid RemitAPIRequestDTO remitAPIReqDto ) throws Throwable{
		
		SenderCategoryResponseDTO sendCategoryRespDTO = new SenderCategoryResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			sendCategoryRespDTO.setStatus("F");
			sendCategoryRespDTO.setErrorCode("2073");
			sendCategoryRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			sendCategoryRespDTO.setStatus("F");
			sendCategoryRespDTO.setErrorCode("2083");
			sendCategoryRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIReqDto.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == sendCategoryRespDTO.getErrorCode())
		{
			User usr = new User();
			sendCategoryRespDTO = usr.getSenderCategory(remitAPIReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(sendCategoryRespDTO).build();	
	}
	
	@POST
	@Path("/usr/profile-details")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getSenderDetails(@Valid RemitAPIRequestDTO remitAPIReqDto, @Context HttpServletRequest request ) throws Throwable{
		
		SenderDataResponseDTO sendDataRespDTO = new SenderDataResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			sendDataRespDTO.setStatus("F");
			sendDataRespDTO.setErrorCode("2073");
			sendDataRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			sendDataRespDTO.setStatus("F");
			sendDataRespDTO.setErrorCode("2083");
			sendDataRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIReqDto.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************

		// ==================== IP ADDRESS HANDLING FOR OEQ START ====================
		String publicIp = "";
		String privateIp = "";	
		
		if("OEQ".equalsIgnoreCase(remitAPIReqDto.getGroupId())) {
			
			publicIp = request.getHeader("x-forwarded-for") == null ? "" : request.getHeader("x-forwarded-for");
			Logger.log("publicIp :"+publicIp , "RemitUserServicesRESTImpl.java", "ipAddress", null, Logger.WARNING);

			if(publicIp != null && !"".equals(publicIp)) {
				publicIp = publicIp.split(",")[0].trim();
			}
			
			privateIp = request.getRemoteAddr() == null ? "" : request.getRemoteAddr();
			
			Logger.log("IP Details for GroupId OEQ - Public IP (x-forwarded-for): " + publicIp + 
					   " | Private IP (RemoteAddr): " + privateIp + 
					   " | User: " + remitAPIReqDto.getUserId(), 
					   "RemitUserServicesRESTImpl.java", "ipAddress", null, Logger.WARNING, remitAPIReqDto.getGroupId());
			
			if(publicIp != null && !publicIp.isEmpty()) {
				remitAPIReqDto.setIpAddress(publicIp);
				Logger.log("Public IP set to request: " + publicIp + " for User: " + remitAPIReqDto.getUserId(), 
						   "RemitUserServicesRESTImpl.java", "ipAddress", null, Logger.INFO, remitAPIReqDto.getGroupId());
			} else {
				Logger.log("Public IP not found, using Private IP: " + privateIp + " for User: " + remitAPIReqDto.getUserId(), 
						   "RemitUserServicesRESTImpl.java", "ipAddress", null, Logger.WARNING, remitAPIReqDto.getGroupId());
				if(privateIp != null && !privateIp.isEmpty()) {
					remitAPIReqDto.setIpAddress(privateIp);
				}
			}
		}
		// ==================== IP ADDRESS HANDLING FOR OEQ END ====================
		
		//****************** Process Request ******************************
		
		if(null == sendDataRespDTO.getErrorCode())
		{
			User usr = new User();
			sendDataRespDTO = usr.getSenderDetails(remitAPIReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(sendDataRespDTO).build();	
	}
	
	@POST
	@Path("/usr/recv/edit-profile-contact")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response modifyProfile(@Valid SenderProfileRequestDTO senderProfileReqDto ) throws Throwable{
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<SenderProfileRequestDTO>> violations = validator.validate(senderProfileReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<SenderProfileRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + senderProfileReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, senderProfileReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(senderProfileReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + senderProfileReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, senderProfileReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + senderProfileReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, senderProfileReqDto.getGroupId());
		}
		else
		{
			senderProfileReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User usr = new User();
			remitAPIRespDTO = usr.modifyProfile(senderProfileReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/usr/edit-profile")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response editProfile(@Valid EditProfileRequestDTO requestDto ) throws Throwable{
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<EditProfileRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<EditProfileRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + requestDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, requestDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, requestDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, requestDto.getGroupId());
		}
		else
		{
			requestDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User usr = new User();
			remitAPIRespDTO = usr.editProfile(requestDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/usr/email-verification")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response sendEmailVerificationLink(@Valid EmailVerificationRequestDTO emailVeriReqDto) throws Throwable{

		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<EmailVerificationRequestDTO>> violations = validator.validate(emailVeriReqDto);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<EmailVerificationRequestDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~"
						+ violation.getInvalidValue();
				
			}

			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);

			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + emailVeriReqDto + "\nerrorMessage : "	+ errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL,emailVeriReqDto.getGroupId());

			return null;// Response.status(200).entity(countryListRespDTO).build();
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(emailVeriReqDto);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + emailVeriReqDto, "RemitAPIRequestFilter.jsp","RemitAPIRequestFilter", t, Logger.CRITICAL,emailVeriReqDto.getGroupId());
		}

		if (insertResult == -1) {
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting tranferRequest : " + emailVeriReqDto, "RemitAPIRequestFilter.jsp","RemitAPIRequestFilter", null, Logger.ERROR,emailVeriReqDto.getGroupId());
		} else {
			emailVeriReqDto.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == remitAPIRespDTO.getErrorCode()) {
			User usr = new User();
			remitAPIRespDTO = usr.sendEmailVerificationLink(emailVeriReqDto);
		}
		// ****************** Process Request ******************************
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	@POST
	@Path("/usr/inactive-user-document")
	@PermitAll
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response updateUserDocumentToInactive(@Valid UserDocumentRequestDTO reqDTO) throws Throwable {
		UserDocumentResponseDTO userDocumentResponseDTO = new UserDocumentResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(reqDTO);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~"
						+ violation.getInvalidValue();
				
			}
			
			userDocumentResponseDTO.setStatus("F");
			userDocumentResponseDTO.setErrorCode("2093");
			userDocumentResponseDTO.setErrorMessage(errorMessage);
			
			
			Logger.log("2093 Error in Server Side Validation : inactive-user-document : " + reqDTO + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, reqDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(reqDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + reqDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, reqDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			userDocumentResponseDTO.setStatus("F");
			userDocumentResponseDTO.setErrorCode("2083");
			userDocumentResponseDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + reqDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, reqDTO.getGroupId());
		}
		else
		{
			reqDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
				
		if(null == userDocumentResponseDTO.getErrorCode())
		{
			User user = new User();
			userDocumentResponseDTO = user.updateUserDocumentToInactive(reqDTO);	
		}		
		//****************** Process Request ******************************
		
		return Response.status(200).entity(userDocumentResponseDTO).build();
		
	}

	@POST
	@Path("/usr/unique-identifier-names")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getUniqueIdentifierNamesList(@Valid UniqueIdentiferRequestDTO reqDTO) throws Throwable {
		
		UserDataListResponseDTO uniqueIdentifierListRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(reqDTO);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~"
						+ violation.getInvalidValue();
			}

			uniqueIdentifierListRespDTO.setStatus("F");
			uniqueIdentifierListRespDTO.setErrorCode("2073");
			uniqueIdentifierListRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation : unique-identifier-names : " + reqDTO + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, reqDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(reqDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + reqDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, reqDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			uniqueIdentifierListRespDTO.setStatus("F");
			uniqueIdentifierListRespDTO.setErrorCode("2083");
			uniqueIdentifierListRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + reqDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, reqDTO.getGroupId());
		}
		else
		{
			reqDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == uniqueIdentifierListRespDTO.getErrorCode())
		{
			User user = new User();
			uniqueIdentifierListRespDTO = user.getUniqueIdentifierNamesList(reqDTO);	
		}		
		//****************** Process Request ******************************
		
		return Response.status(200).entity(uniqueIdentifierListRespDTO).build();
	}
	
	@POST
	@Path("/usr/email-verify-link")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response emailVerifyLink(@Valid VerifyRequestDTO veriReqDto) throws Throwable{

		VerifyResponseDTO remitAPIRespDTO = new VerifyResponseDTO();

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<VerifyRequestDTO>> violations = validator.validate(veriReqDto);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<VerifyRequestDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);

			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + veriReqDto + "\nerrorMessage : "+ errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL,veriReqDto.getGroupId());

			return null;// Response.status(200).entity(countryListRespDTO).build();
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(veriReqDto);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + veriReqDto, "RemitAPIRequestFilter.jsp","RemitAPIRequestFilter", t, Logger.CRITICAL,veriReqDto.getGroupId());
		}

		if (insertResult == -1) {
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting tranferRequest : " + veriReqDto, "RemitAPIRequestFilter.jsp","RemitAPIRequestFilter", null, Logger.ERROR,veriReqDto.getGroupId());
		} else {
			veriReqDto.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == remitAPIRespDTO.getErrorCode()) {
			User usr = new User();
			remitAPIRespDTO = usr.verifyEmailLink(veriReqDto);
		}
		// ****************** Process Request ******************************
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	@POST
	@Path("/usr/unlock-account")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response unlockAccount(@Valid UnlockAccountRequestDTO unlockAccReqDto) throws Throwable {

		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<UnlockAccountRequestDTO>> violations = validator.validate(unlockAccReqDto);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<UnlockAccountRequestDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);

			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + unlockAccReqDto + "\nerrorMessage : "	+ errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL,unlockAccReqDto.getGroupId());

			return null;// Response.status(200).entity(countryListRespDTO).build();
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(unlockAccReqDto);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + unlockAccReqDto, "RemitAPIRequestFilter.jsp","RemitAPIRequestFilter", t, Logger.CRITICAL,unlockAccReqDto.getGroupId());
		}

		if (insertResult == -1) {
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting tranferRequest : " + unlockAccReqDto, "RemitAPIRequestFilter.jsp","RemitAPIRequestFilter", null, Logger.ERROR,unlockAccReqDto.getGroupId());
		} else {
			unlockAccReqDto.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == remitAPIRespDTO.getErrorCode()) {
			User usr = new User();
			remitAPIRespDTO = usr.unlockAccount(unlockAccReqDto);
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	@POST
	@Path("/usr/source-of-fund-lists")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getSourceOfFundList(@Valid UserDataListRequestDTO userDataListReqDto ) {
		
		UserDataListResponseDTO userDataListRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<UserDataListRequestDTO>> violations = validator.validate(userDataListReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<UserDataListRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			userDataListRespDTO.setStatus("F");
			userDataListRespDTO.setErrorCode("2073");
			userDataListRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation userDataListReqDto : " + userDataListReqDto + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, userDataListReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(userDataListReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + userDataListReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, userDataListReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			userDataListRespDTO.setStatus("F");
			userDataListRespDTO.setErrorCode("2083");
			userDataListRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + userDataListReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, userDataListReqDto.getGroupId());
		}
		else
		{
			userDataListReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == userDataListRespDTO.getErrorCode())
		{
			User cnt = new User();
			userDataListRespDTO = cnt.getSourceOfFundsList(userDataListReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(userDataListRespDTO).build();	
	}
	
	@POST
	@Path("/usr/forgot-password")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response forgotPassword(@Valid ForogtPasswordRequestDTO forgotPassReqDto ) throws Throwable{
		
		VerificationTokenResponseDTO forgotPassRespDTO = new VerificationTokenResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<ForogtPasswordRequestDTO>> violations = validator.validate(forgotPassReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<ForogtPasswordRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			forgotPassRespDTO.setStatus("F");
			forgotPassRespDTO.setErrorCode("2073");
			forgotPassRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation forgotPassRespDTO :" + forgotPassRespDTO + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, forgotPassReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(forgotPassReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest :" + forgotPassReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, forgotPassReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			forgotPassRespDTO.setStatus("F");
			forgotPassRespDTO.setErrorCode("2083");
			forgotPassRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest :" + forgotPassReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, forgotPassReqDto.getGroupId());
		}
		else
		{
			forgotPassReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == forgotPassRespDTO.getErrorCode())
		{
			User usr = new User();
			forgotPassRespDTO = usr.forgotPassword(forgotPassReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(forgotPassRespDTO).build();	
	}
	
	@POST
	@Path("/usr/unlock-userid")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response unlockUserId(@Valid ForogtPasswordRequestDTO forgotPassReqDto ) throws Throwable{
		
		VerificationTokenResponseDTO forgotPassRespDTO = new VerificationTokenResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<ForogtPasswordRequestDTO>> violations = validator.validate(forgotPassReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<ForogtPasswordRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			forgotPassRespDTO.setStatus("F");
			forgotPassRespDTO.setErrorCode("2073");
			forgotPassRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation forgotPassRespDTO :" + forgotPassRespDTO + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, forgotPassReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(forgotPassReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest :" + forgotPassReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, forgotPassReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			forgotPassRespDTO.setStatus("F");
			forgotPassRespDTO.setErrorCode("2083");
			forgotPassRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest :" + forgotPassReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, forgotPassReqDto.getGroupId());
		}
		else
		{
			forgotPassReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == forgotPassRespDTO.getErrorCode())
		{
			User usr = new User();
			forgotPassRespDTO = usr.unlockUserId(forgotPassReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(forgotPassRespDTO).build();	
	}
	
	@POST
	@Path("/usr/reset-password")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response resetPassword(@Valid ResetPasswordRequestDTO requestDto ) throws Throwable{
		
		RemitAPIResponseDTO responseDto = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<ResetPasswordRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<ResetPasswordRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			responseDto.setStatus("F");
			responseDto.setErrorCode("2073");
			responseDto.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation reset passwod responsedto :" + responseDto + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, requestDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest :" + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, requestDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			responseDto.setStatus("F");
			responseDto.setErrorCode("2083");
			responseDto.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest :" + responseDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, requestDto.getGroupId());
		}
		else
		{
			requestDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == responseDto.getErrorCode())
		{
			User usr = new User();
			responseDto = usr.resetPassword(requestDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(responseDto).build();	
	}
	
	@POST
	@Path("/usr/send-otp")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response sendOtp(@Valid SendOtpRequestDTO requestDto ) throws Throwable{
		
		VerificationTokenResponseDTO sendOtpRespDTO = new VerificationTokenResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<SendOtpRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<SendOtpRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			sendOtpRespDTO.setStatus("F");
			sendOtpRespDTO.setErrorCode("2073");
			sendOtpRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation sendOtpRespDTO :" + sendOtpRespDTO + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, requestDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest :" + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, requestDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			sendOtpRespDTO.setStatus("F");
			sendOtpRespDTO.setErrorCode("2083");
			sendOtpRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest :" + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, requestDto.getGroupId());
		}
		else
		{
			requestDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == sendOtpRespDTO.getErrorCode())
		{
			User usr = new User();
			sendOtpRespDTO = usr.sendOtp(requestDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(sendOtpRespDTO).build();	
	}
	
	@POST
	@Path("/usr/re-send-otp")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response reSendOtp(@Valid VerifyRequestDTO requestDto ) throws Throwable{
		
		VerificationTokenResponseDTO sendOtpRespDTO = new VerificationTokenResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<VerifyRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<VerifyRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			sendOtpRespDTO.setStatus("F");
			sendOtpRespDTO.setErrorCode("2073");
			sendOtpRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation sendOtpRespDTO :" + sendOtpRespDTO + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, requestDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest :" + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, requestDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			sendOtpRespDTO.setStatus("F");
			sendOtpRespDTO.setErrorCode("2083");
			sendOtpRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest :" + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, requestDto.getGroupId());
		}
		else
		{
			requestDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == sendOtpRespDTO.getErrorCode())
		{
			User usr = new User();
			sendOtpRespDTO = usr.reSendOtp(requestDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(sendOtpRespDTO).build();	
	}
	
	@POST
	@Path("/usr/verify-otp")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response verifyOtp(@Valid VerifyOtpRequestDTO requestDto ) throws Throwable{
		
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
			
			Logger.log("2073 Error in Server Side Validation responseDTO :" + responseDTO + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, requestDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest :" + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, requestDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			responseDTO.setStatus("F");
			responseDTO.setErrorCode("2083");
			responseDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest :" + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, requestDto.getGroupId());
		}
		else
		{
			requestDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == responseDTO.getErrorCode())
		{
			User usr = new User();
			responseDTO = usr.verifyOtp(requestDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(responseDTO).build();	
	}
	
	@POST
	@Path("/usr/forgot-loginid")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response forgotLoginId(@Valid ForgotLoginIdRequestDTO requestDto ) throws Throwable {
		
		VerificationTokenResponseDTO forgotPassRespDTO = new VerificationTokenResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<ForgotLoginIdRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<ForgotLoginIdRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			forgotPassRespDTO.setStatus("F");
			forgotPassRespDTO.setErrorCode("2073");
			forgotPassRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation forgotPassRespDTO :" + forgotPassRespDTO + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, requestDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest :" + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, requestDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			forgotPassRespDTO.setStatus("F");
			forgotPassRespDTO.setErrorCode("2083");
			forgotPassRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest :" + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, requestDto.getGroupId());
		}
		else
		{
			requestDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == forgotPassRespDTO.getErrorCode())
		{
			User usr = new User();
			forgotPassRespDTO = usr.forgotLoginId(requestDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(forgotPassRespDTO).build();	
	}
	
	@POST
	@Path("/usr/user-ip-details")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response addUserLoginTechnicalDetails(@Valid UserLoginTechDetailsRequestDTO requestDto) throws Throwable {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + requestDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, requestDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, requestDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, requestDto.getGroupId());
		}
		else
		{
			requestDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User usr = new User();
			remitAPIRespDTO = usr.addUserLoginTechnDetails(requestDto);	
		}
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	@POST
	@Path("/usr/refer-friend")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response addReferralDetails(@Valid ReferralDetailsRequestDTO remitAPIReqDto) throws Throwable {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIReqDto.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User usr = new User();
			remitAPIRespDTO = usr.addReferralDetails(remitAPIReqDto);	
		}
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	@POST
	@Path("/usr/user-risk-profile")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getUserRiskProfile(@Valid UserRiskProfileDTO remitAPIReqDto ) throws Throwable{
		
		UserRiskProfileResponseDTO responseDTO = new UserRiskProfileResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			responseDTO.setStatus("F");
			responseDTO.setErrorCode("2073");
			responseDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			responseDTO.setStatus("F");
			responseDTO.setErrorCode("2083");
			responseDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIReqDto.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == responseDTO.getErrorCode())
		{
			User usr = new User();
			responseDTO = usr.getUserRiskProfile(remitAPIReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(responseDTO).build();	
	}
	
	@POST
	@Path("/usr/user-kyc-preference")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response updateUserKYCPreference(@Valid KYCPreferenceRequestDTO remitAPIReqDto ) throws Throwable{
		
		RemitAPIResponseDTO responseDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			responseDTO.setStatus("F");
			responseDTO.setErrorCode("2073");
			responseDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			responseDTO.setStatus("F");
			responseDTO.setErrorCode("2083");
			responseDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIReqDto.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == responseDTO.getErrorCode())
		{
			User usr = new User();
			responseDTO = usr.updateUserKYCPreference(remitAPIReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(responseDTO).build();	
	}
	
	@POST
	@Path("/usr/industry-lists")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getIndustryList(@Valid IndustryListRequestDTO remitAPIReqDto) throws Throwable {
		
		UserDataListResponseDTO countryListRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			countryListRespDTO.setStatus("F");
			countryListRespDTO.setErrorCode("2073");
			countryListRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation : industry-lists : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			countryListRespDTO.setStatus("F");
			countryListRespDTO.setErrorCode("2083");
			countryListRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIReqDto.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == countryListRespDTO.getErrorCode())
		{
			Country cnt = new Country();
			countryListRespDTO = cnt.getIndustryList(remitAPIReqDto);	
		}		
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(countryListRespDTO).build();
	}
	
	@POST
	@Path("/usr/profession-lists")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getProffesionList(@Valid UserDataListRequestDTO remitAPIReqDto) throws Throwable {
		
		UserDataListResponseDTO countryListRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			countryListRespDTO.setStatus("F");
			countryListRespDTO.setErrorCode("2073");
			countryListRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation : profession-lists : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			countryListRespDTO.setStatus("F");
			countryListRespDTO.setErrorCode("2083");
			countryListRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIReqDto.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == countryListRespDTO.getErrorCode())
		{
			Country cnt = new Country();
			countryListRespDTO = cnt.getProfessionList(remitAPIReqDto);	
		}		
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(countryListRespDTO).build();
	}
	
	@POST
	@Path("/usr/pep-lists")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getPepList(@Valid RemitAPIRequestDTO remitAPIReqDto) throws Throwable {
		
		UserDataListResponseDTO pepListRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			pepListRespDTO.setStatus("F");
			pepListRespDTO.setErrorCode("2073");
			pepListRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation : nationality-lists : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			pepListRespDTO.setStatus("F");
			pepListRespDTO.setErrorCode("2083");
			pepListRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIReqDto.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == pepListRespDTO.getErrorCode())
		{
			Country cnt = new Country();
			pepListRespDTO = cnt.getPepList(remitAPIReqDto);	
		}		
		//****************** Process Request ******************************
				
		return Response.status(200).entity(pepListRespDTO).build();
	}
	
	@POST
	@Path("/usr/business-lists")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getBusinessList(@Valid BusinessRequestDTO remitAPIReqDto) throws Throwable {
		
		UserDataListResponseDTO countryListRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			countryListRespDTO.setStatus("F");
			countryListRespDTO.setErrorCode("2073");
			countryListRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation : business-lists : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			countryListRespDTO.setStatus("F");
			countryListRespDTO.setErrorCode("2083");
			countryListRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIReqDto.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == countryListRespDTO.getErrorCode())
		{
			Country cnt = new Country();
			countryListRespDTO = cnt.getBusinessList(remitAPIReqDto);	
		}		
		//****************** Process Request ******************************
				
		return Response.status(200).entity(countryListRespDTO).build();
	}
	
	@POST
	@Path("/usr/designation-lists")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getDesignationList(@Valid UserDataListRequestDTO remitAPIReqDto) throws Throwable {
		
		UserDataListResponseDTO desgRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			desgRespDTO.setStatus("F");
			desgRespDTO.setErrorCode("2073");
			desgRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation : designation : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			desgRespDTO.setStatus("F");
			desgRespDTO.setErrorCode("2083");
			desgRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIReqDto.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == desgRespDTO.getErrorCode())
		{
			Country cnt = new Country();
			desgRespDTO = cnt.getDesignation(remitAPIReqDto);	
		}		
		//****************** Process Request ******************************
				
		return Response.status(200).entity(desgRespDTO).build();
	}
	
	@POST
	@Path("/usr/occupation-lists")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getOccupationList(@Valid UserDataListRequestDTO remitAPIReqDto) throws Throwable {
		
		UserDataListResponseDTO countryListRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			countryListRespDTO.setStatus("F");
			countryListRespDTO.setErrorCode("2073");
			countryListRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation : nationality-lists : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			countryListRespDTO.setStatus("F");
			countryListRespDTO.setErrorCode("2083");
			countryListRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIReqDto.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == countryListRespDTO.getErrorCode())
		{
			Country cnt = new Country();
			countryListRespDTO = cnt.getOccupationList(remitAPIReqDto);	
		}		
		//****************** Process Request ******************************
		
		return Response.status(200).entity(countryListRespDTO).build();
	}
	
	@POST
	@Path("/usr/income-lists")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getIncomeList(@Valid RemitAPIRequestDTO remitAPIReqDto) throws Throwable {
		
		UserDataListResponseDTO usrDataListResDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			usrDataListResDTO.setStatus("F");
			usrDataListResDTO.setErrorCode("2073");
			usrDataListResDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation : income-lists : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			usrDataListResDTO.setStatus("F");
			usrDataListResDTO.setErrorCode("2083");
			usrDataListResDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIReqDto.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == usrDataListResDTO.getErrorCode())
		{
			Country cnt = new Country();
			usrDataListResDTO = cnt.getIncomeList(remitAPIReqDto);	
		}		
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(usrDataListResDTO).build();
	}
	
	@POST
	@Path("/usr/reset-password-sso")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response resetPasswordSso(@Valid ResetPasswordRequestDTO requestDto ) throws Throwable{
		
		RemitAPIResponseDTO responseDto = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<ResetPasswordRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<ResetPasswordRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			responseDto.setStatus("F");
			responseDto.setErrorCode("2073");
			responseDto.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation reset passwod responsedto :" + responseDto + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, requestDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest :" + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, requestDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			responseDto.setStatus("F");
			responseDto.setErrorCode("2083");
			responseDto.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest :" + responseDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, requestDto.getGroupId());
		}
		else
		{
			requestDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == responseDto.getErrorCode())
		{
			User usr = new User();
			responseDto = usr.resetPasswordSso(requestDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(responseDto).build();	
	}
	
	@POST
	@Path("/usr/edit-profile-primary-info")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response editProfile1(@Valid EditProfileRequestDTO requestDto ) throws Throwable{
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<EditProfileRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<EditProfileRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + requestDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, requestDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, requestDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, requestDto.getGroupId());
		}
		else
		{
			requestDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User usr = new User();
			remitAPIRespDTO = usr.editProfile1(requestDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/usr/edit-profile-address-info")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response editProfile2(@Valid EditProfileRequestDTO requestDto ) throws Throwable{
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<EditProfileRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<EditProfileRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + requestDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, requestDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, requestDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, requestDto.getGroupId());
		}
		else
		{
			requestDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User usr = new User();
			remitAPIRespDTO = usr.editProfile2(requestDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/usr/edit-profile-other-info")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response editProfile3(@Valid EditProfileRequestDTO requestDto ) throws Throwable{
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<EditProfileRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<EditProfileRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + requestDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, requestDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, requestDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, requestDto.getGroupId());
		}
		else
		{
			requestDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User usr = new User();
			remitAPIRespDTO = usr.editProfile3(requestDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/usr/edit-sender-mobile-no")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response editSenderProfile(@Valid EditSenderRequestDTO editSenderReqDTO) throws Throwable{
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<EditSenderRequestDTO>> violations = validator.validate(editSenderReqDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<EditSenderRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + editSenderReqDTO + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, editSenderReqDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(editSenderReqDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + editSenderReqDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, editSenderReqDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + editSenderReqDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, editSenderReqDTO.getGroupId());
		}
		else
		{
			editSenderReqDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User usr = new User();
			remitAPIRespDTO = usr.editSenderProfile(editSenderReqDTO);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/usr/change-password-link-flag")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getChangePasswordLinkFlag(@Valid RemitAPIRequestDTO reqDTO) throws Throwable {
		
		RemitAPIResponseDTO resDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(reqDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			resDTO.setStatus("F");
			resDTO.setErrorCode("2073");
			resDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + reqDTO + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, reqDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(reqDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + reqDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, reqDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			resDTO.setStatus("F");
			resDTO.setErrorCode("2083");
			resDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + reqDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, reqDTO.getGroupId());
		}
		else
		{
			reqDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == resDTO.getErrorCode())
		{
			User usr = new User();
			resDTO = usr.getChangePasswordLinkFlag(reqDTO);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(resDTO).build();	
	}
	
	@POST
	@Path("/usr/add-fatca-declaration")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response addFATCADeclaration(@Valid FatcaAcceptFlagRequestDTO requestDto) throws Throwable {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + requestDto + " errorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, requestDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, requestDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, requestDto.getGroupId());
		}
		else
		{
			requestDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User usr = new User();
			remitAPIRespDTO = usr.addFATCADeclaration(requestDto);	
		}
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	@POST
	@Path("/usr/edit-sender-contactdtls")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response editSenderContactDtls(@Valid EditProfileRequestDTO requestDto ) throws Throwable{
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<EditProfileRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<EditProfileRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + requestDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, requestDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, requestDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, requestDto.getGroupId());
		}
		else
		{
			requestDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User usr = new User();
			remitAPIRespDTO = usr.editSenderContactDtls(requestDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	
	@POST
	@Path("/usr/login-auth")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response doLoginAuth(@Valid LoginAuthRequestDto loginReqDto ) throws Throwable {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<LoginAuthRequestDto>> violations = validator.validate(loginReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<LoginAuthRequestDto> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation : login : " + remitAPIRespDTO + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, loginReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(loginReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + loginReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, loginReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + loginReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, loginReqDto.getGroupId());
		}
		else
		{
			loginReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User userService = new User();
			remitAPIRespDTO = userService.doLoginAuth(loginReqDto);
		}
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	

	@POST
	@Path("/usr/admin-login")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response doLoginAdminMFA(@Valid LoginAdminMfaRequestDto loginReqDto )  {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<LoginAdminMfaRequestDto>> violations = validator.validate(loginReqDto);
		if (!violations.isEmpty()) {
			
			return null;
		}
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(loginReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + loginReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, loginReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + loginReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, loginReqDto.getGroupId());
		}
		else
		{
			loginReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User userService = new User();
			remitAPIRespDTO = userService.doLoginAdminMfa(loginReqDto);
		}
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/usr/admin/otp")
	@RemitAPIAudit
	@Produces(MediaType.APPLICATION_JSON)
	public Response generateOtp(@Valid RemitAPIRequestDTO request) {
	
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(request);
		if (!violations.isEmpty()) {
			
			return null;
		}
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(request);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + request, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, request.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + request, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, request.getGroupId());
		}
		else
		{
			request.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User userService = new User();
			remitAPIRespDTO = userService.generateNewOtp();
		}
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	
	@POST
	@Path("/usr/register-firebase-token")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response addRegFireBaseToken(@Valid RegisterFirebaseTokenRequestDTO requestDto ) throws Throwable{
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RegisterFirebaseTokenRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RegisterFirebaseTokenRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + requestDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, requestDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, requestDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, requestDto.getGroupId());
		}
		else
		{
			requestDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User usr = new User();
			remitAPIRespDTO = usr.addRegFireBaseToken(requestDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/usr/deregister-firebase-token")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response deregisterFirebaseToken(@Valid RegisterFirebaseTokenRequestDTO requestDto ) throws Throwable{
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RegisterFirebaseTokenRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RegisterFirebaseTokenRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation DeregisterFirebaseTokenDTO : " + requestDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, requestDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing deregisterFirebaseToken request : " + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, requestDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting deregisterFirebaseToken request : " + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, requestDto.getGroupId());
		}
		else
		{
			requestDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User usr = new User();
			remitAPIRespDTO = usr.deregisterFirebaseToken(requestDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/usr/register-mpin")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response modifyMPIN(@Valid MPINRequestDTO requestDto ) throws Throwable{
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<MPINRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<MPINRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + requestDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, requestDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, requestDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, requestDto.getGroupId());
		}
		else
		{
			requestDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User usr = new User();
			remitAPIRespDTO = usr.modifyMpin(requestDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/usr/birth-place-lists")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getPlaceOfBirthList(@Valid UserDataListRequestDTO remitAPIReqDto) throws Throwable {
		
		UserDataListResponseDTO birthPlaceListRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			birthPlaceListRespDTO.setStatus("F");
			birthPlaceListRespDTO.setErrorCode("2073");
			birthPlaceListRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation : birth-place-lists : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			birthPlaceListRespDTO.setStatus("F");
			birthPlaceListRespDTO.setErrorCode("2083");
			birthPlaceListRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIReqDto.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == birthPlaceListRespDTO.getErrorCode())
		{
			Country cnt = new Country();
			birthPlaceListRespDTO = cnt.getBirthPlaceList(remitAPIReqDto);	
		}		
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(birthPlaceListRespDTO).build();
	}
	
	
	@POST
	@Path("/usr/notification-lists")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getNotificationLists(@Valid NotificationRequestDTO remitAPIReqDto) throws Throwable {
		
		UserDataListResponseDTO countryListRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<NotificationRequestDTO>> violations = validator.validate(remitAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<NotificationRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			countryListRespDTO.setStatus("F");
			countryListRespDTO.setErrorCode("2073");
			countryListRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation : industry-lists : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			countryListRespDTO.setStatus("F");
			countryListRespDTO.setErrorCode("2083");
			countryListRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIReqDto.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == countryListRespDTO.getErrorCode())
		{
			User user = new User();
			countryListRespDTO = user.getNotificationLists(remitAPIReqDto);	
		}		
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(countryListRespDTO).build();
	}
	
	@POST
	@Path("/usr/check-mobile-email-exists")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response checkMobileNoOrEmailId(@Valid SendOtpRequestDTO requestDto ) throws Throwable{
		
		RemitAPIResponseDTO responseDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<SendOtpRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<SendOtpRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			responseDTO.setStatus("F");
			responseDTO.setErrorCode("2073");
			responseDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation sendOtpRespDTO :" + responseDTO + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, requestDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest :" + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, requestDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			responseDTO.setStatus("F");
			responseDTO.setErrorCode("2083");
			responseDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest :" + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, requestDto.getGroupId());
		}
		else
		{
			requestDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == responseDTO.getErrorCode())
		{
			User usr = new User();
			responseDTO = usr.checkMobileNoOrEmailId(requestDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(responseDTO).build();	
	}
	
	@POST
	@Path("/usr/get-user-data")
//	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getUserData(@Valid UserDataRequestDTO remitAPIReqDto) throws Throwable {
		
		UserDataListResponseDTO usrDataListResDto = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			usrDataListResDto.setStatus("F");
			usrDataListResDto.setErrorCode("2073");
			usrDataListResDto.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation :get-user-data : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			usrDataListResDto.setStatus("F");
			usrDataListResDto.setErrorCode("2083");
			usrDataListResDto.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIReqDto.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == usrDataListResDto.getErrorCode())
		{
			User usr = new User();
			usrDataListResDto = usr.getUserData(remitAPIReqDto);	
		}		
		//****************** Process Request ******************************
		
		return Response.status(200).entity(usrDataListResDto).build();
	}
	
	@POST
	@Path("/usr/update-notifications")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response updateNotifications(@Valid RemitAPIRequestDTO requestDto) throws Throwable{
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + requestDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, requestDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, requestDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, requestDto.getGroupId());
		}
		else
		{
			requestDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User usr = new User();
			remitAPIRespDTO = usr.updateNotifications(requestDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/usr/feedback")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response addFeedBack(@Valid UserFeedBackRequestDTO feedbackReqDTO) throws Throwable {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<UserFeedBackRequestDTO>> violations = validator.validate(feedbackReqDTO);
		if (!violations.isEmpty()) { 
			
			String errorMessage = "";
			for (ConstraintViolation<UserFeedBackRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation feedbackReqDTO : " + feedbackReqDTO + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL,feedbackReqDTO.getGroupId().toUpperCase());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}	
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(feedbackReqDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + feedbackReqDTO, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", t, Logger.CRITICAL,feedbackReqDTO.getGroupId().toUpperCase());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + feedbackReqDTO, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.ERROR,feedbackReqDTO.getGroupId().toUpperCase());
		}
		else
		{
			feedbackReqDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User usr = new User();
			remitAPIRespDTO = usr.addFeedBack(feedbackReqDTO);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("usr/feedback-flag")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getUserFeedBackFlag(@Valid RemitAPIRequestDTO reqDTO ) throws Throwable {
		
		UserFeedBackFlagResponseDTO resDTO = new UserFeedBackFlagResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(reqDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			resDTO.setStatus("F");
			resDTO.setErrorCode("2073");
			resDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + reqDTO + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, reqDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(reqDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + reqDTO, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", t, Logger.CRITICAL, reqDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			resDTO.setStatus("F");
			resDTO.setErrorCode("2083");
			resDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + reqDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, reqDTO.getGroupId());
		}
		else
		{
			reqDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == resDTO.getErrorCode())
		{
			User usr = new User();
			resDTO = usr.getUserFeedBackFlag(reqDTO);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(resDTO).build();	
	}
	
	@POST
	@Path("/usr/user-otp-options")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getUserOtpOptions(@Valid UserOTPOptionRequestDTO remitAPIReqDto ) throws Throwable{
		
		UserDataListResponseDTO otpListRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<UserOTPOptionRequestDTO>> violations = validator.validate(remitAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<UserOTPOptionRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			otpListRespDTO.setStatus("F");
			otpListRespDTO.setErrorCode("2073");
			otpListRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			otpListRespDTO.setStatus("F");
			otpListRespDTO.setErrorCode("2083");
			otpListRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIReqDto.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == otpListRespDTO.getErrorCode())
		{
			User user = new User();
			otpListRespDTO = user.getUserOtpOptions(remitAPIReqDto);	
		}		
		//****************** Process Request ******************************
		
		return Response.status(200).entity(otpListRespDTO).build();
	}
	
	@POST
	@Path("/usr/rib-inter-login-lead-sso")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response doRIBInterLeadLogin(@Valid RIBLoginRequestDTO loginReqDto ) throws Throwable {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RIBLoginRequestDTO>> violations = validator.validate(loginReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RIBLoginRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation : login : " + remitAPIRespDTO + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, loginReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(loginReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + loginReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, loginReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + loginReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, loginReqDto.getGroupId());
		}
		else
		{
			loginReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User userService = new User();
			remitAPIRespDTO = userService.doRIBInterLeadLogin(loginReqDto);
		}
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	
	@POST
	@Path("/usr/batelco-sso")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response batelcoSso(@Valid BatelcoSSORequestDTO regAPIReqDto) throws Throwable {
		
		BatelcoSsoResponseDTO remitAPIRespDTO = new BatelcoSsoResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<BatelcoSSORequestDTO>> violations = validator.validate(regAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<BatelcoSSORequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + regAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, regAPIReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestDataXSSByPass(regAPIReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + regAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, regAPIReqDto.getGroupId());
		}
		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + regAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR,regAPIReqDto.getGroupId().toUpperCase());
		}
		else
		{
			regAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User usr = new User();
			remitAPIRespDTO = usr.batelcoSso(regAPIReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	@POST
	@Path("/usr/get-loginids")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getLoginIds(@Valid LoginIdRequestDTO loginIdRequestDTO ) throws Throwable{
		
		LoginIdResponseDTO loginIdRespDTO = new LoginIdResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<LoginIdRequestDTO>> violations = validator.validate(loginIdRequestDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<LoginIdRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			loginIdRespDTO.setStatus("F");
			loginIdRespDTO.setErrorCode("2073");
			loginIdRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + loginIdRequestDTO + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, loginIdRequestDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(loginIdRequestDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + loginIdRequestDTO, "RemitUserServicesRESTImpl.jsp", "RemitUserServicesRESTImpl", t, Logger.CRITICAL, loginIdRequestDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			loginIdRespDTO.setStatus("F");
			loginIdRespDTO.setErrorCode("2083");
			loginIdRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + loginIdRequestDTO, "RemitUserServicesRESTImpl.jsp", "RemitUserServicesRESTImpl", null, Logger.ERROR, loginIdRequestDTO.getGroupId());
		}
		else
		{
			loginIdRequestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == loginIdRespDTO.getErrorCode())
		{
			User user = new User();
			loginIdRespDTO = user.getLoginIds(loginIdRequestDTO);
		}		
		//****************** Process Request ******************************
		
		return Response.status(200).entity(loginIdRespDTO).build();
	}
	
	@POST
	@Path("/usr/get-loginids2")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getLoginIds2(@Valid LoginIdRequestDTO loginIdRequestDTO ) throws Throwable{
		
		LoginIdResponseDTO loginIdRespDTO = new LoginIdResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<LoginIdRequestDTO>> violations = validator.validate(loginIdRequestDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<LoginIdRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			loginIdRespDTO.setStatus("F");
			loginIdRespDTO.setErrorCode("2073");
			loginIdRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("5458 Error in Server Side Validation remitAPIReqDto : " + loginIdRequestDTO + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, loginIdRequestDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(loginIdRequestDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + loginIdRequestDTO, "RemitUserServicesRESTImpl.jsp", "RemitUserServicesRESTImpl", t, Logger.CRITICAL, loginIdRequestDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			loginIdRespDTO.setStatus("F");
			loginIdRespDTO.setErrorCode("2083");
			loginIdRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + loginIdRequestDTO, "RemitUserServicesRESTImpl.jsp", "RemitUserServicesRESTImpl", null, Logger.ERROR, loginIdRequestDTO.getGroupId());
		}
		else
		{
			loginIdRequestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == loginIdRespDTO.getErrorCode())
		{
			User user = new User();
			loginIdRespDTO = user.getLoginIds2(loginIdRequestDTO);
		}		
		//****************** Process Request ******************************
		
		return Response.status(200).entity(loginIdRespDTO).build();
	}
	
	@POST
	@Path("/usr/login2")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response doLogin2(@Valid LoginAuthRequestDto loginReqDto ) throws Throwable {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<LoginAuthRequestDto>> violations = validator.validate(loginReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<LoginAuthRequestDto> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation : login : " + remitAPIRespDTO + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, loginReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(loginReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + loginReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, loginReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + loginReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, loginReqDto.getGroupId());
		}
		else
		{
			loginReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User userService = new User();
			remitAPIRespDTO = userService.doLogin2(loginReqDto);
		}
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	
	@POST
	@Path("/usr/validate-cpr")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response validateCpr(@Valid LoginAuthRequestDto loginReqDto ) throws Throwable {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<LoginAuthRequestDto>> violations = validator.validate(loginReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<LoginAuthRequestDto> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation : login : " + remitAPIRespDTO + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, loginReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(loginReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + loginReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, loginReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + loginReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, loginReqDto.getGroupId());
		}
		else
		{
			loginReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User userService = new User();
			remitAPIRespDTO = userService.validateLoginId(loginReqDto);
		}
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}

	@POST
	@Path("/usr/validate-mpin")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response validateMpin(@Valid ChangeMPINRequestDTO changeMPINReqDto, @Context HttpRequest request) throws Throwable{
		
		VerifyOtpResponseDTO remitAPIRespDTO = new VerifyOtpResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(changeMPINReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + changeMPINReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL,changeMPINReqDto.getGroupId().toUpperCase());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(changeMPINReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + changeMPINReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, changeMPINReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + changeMPINReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, changeMPINReqDto.getGroupId());
		}
		else
		{
			changeMPINReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User usr = new User();
			remitAPIRespDTO = usr.validateMpinPassword(changeMPINReqDto, (String)request.getAttribute("roleType"));	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/usr/validate-mpin-password")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response validateMpinPassword(@Valid ChangeMPINRequestDTO changeMPINReqDto, @Context HttpRequest request) throws Throwable{
		
		VerifyOtpResponseDTO remitAPIRespDTO = new VerifyOtpResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(changeMPINReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + changeMPINReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL,changeMPINReqDto.getGroupId().toUpperCase());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(changeMPINReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + changeMPINReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, changeMPINReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + changeMPINReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, changeMPINReqDto.getGroupId());
		}
		else
		{
			changeMPINReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User usr = new User();
			remitAPIRespDTO = usr.validateMpinPassword(changeMPINReqDto, (String)request.getAttribute("roleType"));	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/usr/change-mpin")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response changeMPIN(@Valid ChangeMPINRequestDTO changeMPINReqDto, @Context HttpRequest request) throws Throwable{
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(changeMPINReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + changeMPINReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL,changeMPINReqDto.getGroupId().toUpperCase());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(changeMPINReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + changeMPINReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, changeMPINReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + changeMPINReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, changeMPINReqDto.getGroupId());
		}
		else
		{
			changeMPINReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User usr = new User();
			remitAPIRespDTO = usr.changeMPIN(changeMPINReqDto, (String)request.getAttribute("roleType"));	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/usr/check-user-session")
	@CheckToken
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response checkUserSession(@Valid RemitAPIRequestDTO requestDto) throws Throwable{
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + requestDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, requestDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, requestDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, requestDto.getGroupId());
		}
		else
		{
			requestDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User usr = new User();
			remitAPIRespDTO = usr.checkUserSession(requestDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/usr/channelid-lists")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getChannelIdList(@Valid UserDataListRequestDTO remitAPIReqDto) throws Throwable {
		
		UserDataListResponseDTO channelIdListRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<UserDataListRequestDTO>> violations = validator.validate(remitAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<UserDataListRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			channelIdListRespDTO.setStatus("F");
			channelIdListRespDTO.setErrorCode("2073");
			channelIdListRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation : channelId-lists : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			channelIdListRespDTO.setStatus("F");
			channelIdListRespDTO.setErrorCode("2083");
			channelIdListRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIReqDto.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == channelIdListRespDTO.getErrorCode())
		{
			User user = new User();
			channelIdListRespDTO = user.getChannelIdList(remitAPIReqDto);	
		}		
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(channelIdListRespDTO).build();
	}

	@POST
	@Path("/usr/validate-channelid")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response validateChannelId(@Valid RemitAPIRequestDTO remitApiRequestDTO ) throws Throwable{
		
		RemitAPIResponseDTO remitApiRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitApiRequestDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitApiRespDTO.setStatus("F");
			remitApiRespDTO.setErrorCode("2073");
			remitApiRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + remitApiRequestDTO + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, remitApiRequestDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(remitApiRequestDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + remitApiRequestDTO, "RemitUserServicesRESTImpl.jsp", "RemitUserServicesRESTImpl", t, Logger.CRITICAL, remitApiRequestDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitApiRespDTO.setStatus("F");
			remitApiRespDTO.setErrorCode("2083");
			remitApiRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitApiRequestDTO, "RemitUserServicesRESTImpl.jsp", "RemitUserServicesRESTImpl", null, Logger.ERROR, remitApiRequestDTO.getGroupId());
		}
		else
		{
			remitApiRequestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitApiRespDTO.getErrorCode())
		{
			User user = new User();
			remitApiRespDTO = user.validateChannelId(remitApiRequestDTO);
		}		
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitApiRespDTO).build();
	}
	
	@POST
	@Path("/usr/wiseNewUserRegistration")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response wiseNewUserRegistration(@Valid WiseNewRegProfileRequestDTO wiseNewRegProfileRequestDTO ) throws Throwable{
		
		WiseNewRegProfileResponseDTO remitApiRespDTO = new WiseNewRegProfileResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(wiseNewRegProfileRequestDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitApiRespDTO.setStatus("F");
			remitApiRespDTO.setErrorCode("2073");
			remitApiRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + wiseNewRegProfileRequestDTO + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, wiseNewRegProfileRequestDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(wiseNewRegProfileRequestDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + wiseNewRegProfileRequestDTO, "RemitUserServicesRESTImpl.jsp", "RemitUserServicesRESTImpl", t, Logger.CRITICAL, wiseNewRegProfileRequestDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitApiRespDTO.setStatus("F");
			remitApiRespDTO.setErrorCode("2083");
			remitApiRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + wiseNewRegProfileRequestDTO, "RemitUserServicesRESTImpl.jsp", "RemitUserServicesRESTImpl", null, Logger.ERROR, wiseNewRegProfileRequestDTO.getGroupId());
		}
		else
		{
			wiseNewRegProfileRequestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitApiRespDTO.getErrorCode())
		{
			User user = new User();
			remitApiRespDTO = user.wiseNewUserRegistration(wiseNewRegProfileRequestDTO);
		}		
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitApiRespDTO).build();
	}
	
	@POST
	@Path("/usr/wiseExistingUserRegistration")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response wiseExistingUserRegistration(@Valid WiseRegistrationRequestDTO wiseRegistrationRequestDTO ) throws Throwable{
		
		WiseRegistrationResponseDTO remitApiRespDTO = new WiseRegistrationResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(wiseRegistrationRequestDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitApiRespDTO.setStatus("F");
			remitApiRespDTO.setErrorCode("2073");
			remitApiRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + wiseRegistrationRequestDTO + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, wiseRegistrationRequestDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(wiseRegistrationRequestDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + wiseRegistrationRequestDTO, "RemitUserServicesRESTImpl.jsp", "RemitUserServicesRESTImpl", t, Logger.CRITICAL, wiseRegistrationRequestDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitApiRespDTO.setStatus("F");
			remitApiRespDTO.setErrorCode("2083");
			remitApiRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + wiseRegistrationRequestDTO, "RemitUserServicesRESTImpl.jsp", "RemitUserServicesRESTImpl", null, Logger.ERROR, wiseRegistrationRequestDTO.getGroupId());
		}
		else
		{
			wiseRegistrationRequestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitApiRespDTO.getErrorCode())
		{
			User user = new User();
			remitApiRespDTO = user.wiseExistingUserRegistration(wiseRegistrationRequestDTO);
		}		
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitApiRespDTO).build();
	}
	
	@POST
	@Path("/usr/wiseAccessToken")
//	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response wiseAccessToken(@Valid WiseRegistrationRequestDTO wiseRegistrationRequestDTO ) throws Throwable{
		
		WiseRegistrationResponseDTO remitApiRespDTO = new WiseRegistrationResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(wiseRegistrationRequestDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitApiRespDTO.setStatus("F");
			remitApiRespDTO.setErrorCode("2073");
			remitApiRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + wiseRegistrationRequestDTO + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, wiseRegistrationRequestDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(wiseRegistrationRequestDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + wiseRegistrationRequestDTO, "RemitUserServicesRESTImpl.jsp", "RemitUserServicesRESTImpl", t, Logger.CRITICAL, wiseRegistrationRequestDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitApiRespDTO.setStatus("F");
			remitApiRespDTO.setErrorCode("2083");
			remitApiRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + wiseRegistrationRequestDTO, "RemitUserServicesRESTImpl.jsp", "RemitUserServicesRESTImpl", null, Logger.ERROR, wiseRegistrationRequestDTO.getGroupId());
		}
		else
		{
			wiseRegistrationRequestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitApiRespDTO.getErrorCode())
		{
			User user = new User();
			remitApiRespDTO = user.wiseAccessToken(wiseRegistrationRequestDTO);
		}		
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitApiRespDTO).build();
	}
	
	@POST
	@Path("/usr/get-senderkyc-details")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getSenderKycDetails(@Valid RemitAPIRequestDTO remitAPIReqDto ) throws Throwable{
		
		SenderKYCDataResponseDTO responseDTO = new SenderKYCDataResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			responseDTO.setStatus("F");
			responseDTO.setErrorCode("2073");
			responseDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			responseDTO.setStatus("F");
			responseDTO.setErrorCode("2083");
			responseDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIReqDto.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == responseDTO.getErrorCode())
		{
			User usr = new User();
			responseDTO = usr.getSenderKycDetails(remitAPIReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(responseDTO).build();	
	}

	@POST
	@Path("/usr/v1/get-captcha")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getCaptcha_V1(@Valid CaptchaRequestDTO reqDto) throws Throwable {
		
		CaptchaResponseDTO respDTO = new CaptchaResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<CaptchaRequestDTO>> violations = validator.validate(reqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<CaptchaRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			respDTO.setStatus("F");
			respDTO.setErrorCode("2073");
			respDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation : getCaptcha_V1 : " + reqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, reqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(reqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest getCaptcha_V1 : " + reqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, reqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			respDTO.setStatus("F");
			respDTO.setErrorCode("2083");
			respDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest getCaptcha_V1 : " + reqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, reqDto.getGroupId());
		}
		else
		{
			reqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == respDTO.getErrorCode())
		{
			CaptchaGeneratorNew generator = new CaptchaGeneratorNew();
			respDTO = generator.getCaptchaImage_V1(reqDto);	
		}		
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(respDTO).build();
	}
	
	@POST
	@Path("/usr/v1/verify-captcha")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response verifyCaptcha_V1(@Valid CaptchaRequestDTO remitAPIReqDto) throws Throwable {
		
		CaptchaResponseDTO respDTO = new CaptchaResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<CaptchaRequestDTO>> violations = validator.validate(remitAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<CaptchaRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			respDTO.setStatus("F");
			respDTO.setErrorCode("2073");
			respDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation : verifyCaptcha_V1 : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest verifyCaptcha_V1 : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			respDTO.setStatus("F");
			respDTO.setErrorCode("2083");
			respDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest verifyCaptcha_V1 : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIReqDto.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == respDTO.getErrorCode())
		{
			CaptchaGeneratorNew generator = new CaptchaGeneratorNew();
			respDTO = generator.verifyCaptcha_V1(remitAPIReqDto);	
		}		
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(respDTO).build();
	}
	
	@POST
	@Path("/usr/get-captcha")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getCaptcha(@Valid CaptchaRequestDTO reqDto) throws Throwable {
		
		CaptchaResponseDTO respDTO = new CaptchaResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<CaptchaRequestDTO>> violations = validator.validate(reqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<CaptchaRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			respDTO.setStatus("F");
			respDTO.setErrorCode("2073");
			respDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation : getCaptcha : " + reqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, reqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(reqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + reqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, reqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			respDTO.setStatus("F");
			respDTO.setErrorCode("2083");
			respDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + reqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, reqDto.getGroupId());
		}
		else
		{
			reqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == respDTO.getErrorCode())
		{
			CaptchaGenerator cnt = new CaptchaGenerator();
			respDTO = cnt.getCaptchaImage(reqDto);	
		}		
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(respDTO).build();
	}

	
	@POST
	@Path("/usr/verify-captcha")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response verifyCaptcha(@Valid CaptchaRequestDTO remitAPIReqDto) throws Throwable {
		
		CaptchaResponseDTO respDTO = new CaptchaResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<CaptchaRequestDTO>> violations = validator.validate(remitAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<CaptchaRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			respDTO.setStatus("F");
			respDTO.setErrorCode("2073");
			respDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation : verifyCaptcha : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			respDTO.setStatus("F");
			respDTO.setErrorCode("2083");
			respDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIReqDto.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == respDTO.getErrorCode())
		{
			CaptchaGenerator generator = new CaptchaGenerator();
			respDTO = generator.verifyCaptcha(remitAPIReqDto);	
		}		
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(respDTO).build();
	}
	
	
	@POST
	@Path("/usr/edit-profile-verify")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	// site validation for 2 step signup process used in HDFC - this is only for doing site validation before sending OTP to customer
	public Response editProfileVerify(@Valid EditProfileRequestDTO requestDto ) throws Throwable{
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<EditProfileRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<EditProfileRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + requestDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, requestDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, requestDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, requestDto.getGroupId());
		}
		else
		{
			requestDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User usr = new User();
			remitAPIRespDTO = usr.editProfileVerify(requestDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}

	@POST
	@Path("/usr/processing-partner-list")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response processingPartnerList(@Valid ProcessPartnerRequestDTO remitAPIReqDto ) throws Throwable {
		
		UserDataListResponseDTO procPartnerListRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIReqDto);
		
		Logger.log("IN processingPartnerList :   request params :"+remitAPIReqDto.toString(), "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.INFO, remitAPIReqDto.getGroupId());
		
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			procPartnerListRespDTO.setStatus("F");
			procPartnerListRespDTO.setErrorCode("2073");
			procPartnerListRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			
			return null;//Response.status(200).entity(procPartnerListRespDTO).build();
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
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			procPartnerListRespDTO.setStatus("F");
			procPartnerListRespDTO.setErrorCode("2083");
			procPartnerListRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIReqDto.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == procPartnerListRespDTO.getErrorCode())
		{
			ProcessingPartner cnt = new ProcessingPartner();
			try {
				procPartnerListRespDTO = cnt.getProcessingPartnerList(remitAPIReqDto);
			} catch (Throwable t) {
				Logger.log("4003 Error in getProcessingPartnerList()", "RemitAPIRequestFilter.java","RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			}	
		}		
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(procPartnerListRespDTO).build();
	}
	
	@POST
	@Path("/usr/add-consent")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response addConsentDetails(@Valid SenderConsentRequestDTO remitAPIReqDto ) throws Throwable {
		
		RemitAPIResponseDTO remitAPIResponseDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<SenderConsentRequestDTO>> violations = validator.validate(remitAPIReqDto);
		
		Logger.log("IN addConsentDetails :   request params :"+remitAPIReqDto.toString(), "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.INFO, remitAPIReqDto.getGroupId());
		
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<SenderConsentRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIResponseDTO.setStatus("F");
			remitAPIResponseDTO.setErrorCode("2073");
			remitAPIResponseDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			
			return null;//Response.status(200).entity(procPartnerListRespDTO).build();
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
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIResponseDTO.setStatus("F");
			remitAPIResponseDTO.setErrorCode("2083");
			remitAPIResponseDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIReqDto.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIResponseDTO.getErrorCode())
		{
			User cnt = new User();
			try {
				remitAPIResponseDTO = cnt.addConsentDetails(remitAPIReqDto);
			} catch (Throwable t) {
				Logger.log("4003 Error in getProcessingPartnerList()", "RemitAPIRequestFilter.java","RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			}	
		}		
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(remitAPIResponseDTO).build();
	}
	
	@POST
	@Path("/usr/get-consent")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getConsentDetails(@Valid SenderConsentRequestDTO remitAPIReqDto ) throws Throwable {
		
		UserDataListResponseDTO remitAPIResponseDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<SenderConsentRequestDTO>> violations = validator.validate(remitAPIReqDto);
		
		Logger.log("IN addConsentDetails :   request params :"+remitAPIReqDto.toString(), "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.INFO, remitAPIReqDto.getGroupId());
		
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<SenderConsentRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIResponseDTO.setStatus("F");
			remitAPIResponseDTO.setErrorCode("2073");
			remitAPIResponseDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			
			return null;//Response.status(200).entity(procPartnerListRespDTO).build();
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
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIResponseDTO.setStatus("F");
			remitAPIResponseDTO.setErrorCode("2083");
			remitAPIResponseDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIReqDto.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIResponseDTO.getErrorCode())
		{
			User cnt = new User();
			try {
				remitAPIResponseDTO = cnt.getConsentDetails(remitAPIReqDto);
			} catch (Throwable t) {
				Logger.log("4003 Error in getProcessingPartnerList()", "RemitAPIRequestFilter.java","RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			}	
		}		
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(remitAPIResponseDTO).build();
	}

	@POST
	@Path("/usr/ifr-login-sso")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response doLoginSSOIFR(@Valid LoginRequestDTO loginReqDto ) throws Throwable {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<LoginRequestDTO>> violations = validator.validate(loginReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<LoginRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation : ifr-login-sso : " + remitAPIRespDTO + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, loginReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(loginReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + loginReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, loginReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + loginReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, loginReqDto.getGroupId());
		}
		else
		{
			loginReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User userService = new User();
			remitAPIRespDTO = userService.doLoginSSOIFR(loginReqDto);
		}
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/usr/ifr-registration")
	@PermitAll
	@NoEncryption
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response signUpWithAddReceiver(@Valid IfrUserRequestDTO loginReqDto, @Context HttpServletRequest request) throws Throwable {
		
		String secretKey= EnvProperties.getPropertyValue("IFR_Registration_Secret_Key");  //IFRREGISTRATION;
		IfrRegistrationResponseDTO remitAPIRespDTO = new IfrRegistrationResponseDTO();
		
		Logger.log("HeaderNamaes : " + request.getHeaderNames(), "signUpWithAddReceiver.java", "signUpWithAddReceiver", null, Logger.INFO, loginReqDto.getGroupId());
		
		Logger.log("loginReqDto : " + loginReqDto, "signUpWithAddReceiver.java", "signUpWithAddReceiver", null, Logger.INFO, loginReqDto.getGroupId());
		Logger.log("queryString : " + request.getQueryString(), "signUpWithAddReceiver.java", "signUpWithAddReceiver", null, Logger.INFO, loginReqDto.getGroupId());
		Logger.log("request : " + request, "signUpWithAddReceiver.java", "signUpWithAddReceiver", null, Logger.INFO, loginReqDto.getGroupId());
		
		String apiKey=(String)request.getHeader("apiKey");
		if(apiKey!=null && !"".equals(apiKey) && secretKey.equals(apiKey))
		{
			ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
			Validator validator = factory.getValidator();
			Set<ConstraintViolation<IfrUserRequestDTO>> violations = validator.validate(loginReqDto);
			if (!violations.isEmpty()) {
				
				String errorMessage = "";
				for (ConstraintViolation<IfrUserRequestDTO> violation : violations) {
					
					errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
				}
				
				remitAPIRespDTO.setStatus("F");
				remitAPIRespDTO.setErrorCode("2073");
				remitAPIRespDTO.setErrorMessage(errorMessage);
				
				Logger.log("2073 Error in Server Side Validation : ifr-login-sso : " + remitAPIRespDTO + "\nerrorMessage : " + errorMessage, "signUpWithAddReceiver.java", "signUpWithAddReceiver", null, Logger.CRITICAL, loginReqDto.getGroupId());
				
				return null;//Response.status(200).entity(countryListRespDTO).build();
			}
			
			//****************** Store Data in Request Table ******************
			APIAuditManager apiAuditManager = new APIAuditManager();
			int insertResult = -1;			
	
			try
			{	
				insertResult = apiAuditManager.insertTransferRequestData(loginReqDto);
			}
			catch(Throwable t)
			{				
				insertResult = -1;
				Logger.log("2081 Error in Processing tranferRequest : " + loginReqDto, "signUpWithAddReceiver.java", "signUpWithAddReceiver", t, Logger.CRITICAL, loginReqDto.getGroupId());		
			}
	
			if(insertResult == -1)
			{
				remitAPIRespDTO.setStatus("F");
				remitAPIRespDTO.setErrorCode("2083");
				remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
				Logger.log("2083 Error in inserting tranferRequest : " + loginReqDto, "signUpWithAddReceiver.java", "signUpWithAddReceiver", null, Logger.ERROR, loginReqDto.getGroupId());
			}
			else
			{
				loginReqDto.setRemitRequestId("" +insertResult);
			}
			//****************** Store Data in Request Table ******************
			
			if(null == remitAPIRespDTO.getErrorCode())
			{
				User userService = new User();
				Logger.log("Before Call Method remitAPIRespDTO : " + remitAPIRespDTO, "signUpWithAddReceiver.java", "signUpWithAddReceiver", null, Logger.WARNING, loginReqDto.getGroupId());
				remitAPIRespDTO = userService.signUpWithAddReceiver(loginReqDto);
				Logger.log("After Call Method remitAPIRespDTO : " + remitAPIRespDTO, "signUpWithAddReceiver.java", "signUpWithAddReceiver", null, Logger.WARNING, loginReqDto.getGroupId());
			}
			
		}
		else
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage("Invalid Api Key");
		}
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/usr/update-kyc-status")
//	@PermitAll
//	@NoEncryption
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response updateKycStatus(@Valid SenderProfileRequestDTO remitAPIReqDto) throws Throwable {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<SenderProfileRequestDTO>> violations = validator.validate(remitAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<SenderProfileRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation : update-kys-status : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			
			return null;//Response.status(200).entity(userDataListResponseDTO).build();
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
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIReqDto.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User user = new User();
			remitAPIRespDTO = user.updateKycStatus(remitAPIReqDto);	
		}		
		//****************** Process Request ******************************		
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/usr/user-feedback")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response addUserFeedBack(@Valid UserFeedBackReqDTO userfeedbackReqDTO) throws Throwable
	 {
			RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
			
			ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
			Validator validator = factory.getValidator();
			Set<ConstraintViolation<UserFeedBackReqDTO>> violations = validator.validate(userfeedbackReqDTO);
			if (!violations.isEmpty()) { 
				
				String errorMessage = "";
				for (ConstraintViolation<UserFeedBackReqDTO> violation : violations) {
					
					errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
				}
				
				remitAPIRespDTO.setStatus("F");
				remitAPIRespDTO.setErrorCode("2073");
				remitAPIRespDTO.setErrorMessage(errorMessage);
				
				Logger.log("2073 Error in Server Side Validation userfeedbackReqDTO : " + userfeedbackReqDTO + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL,userfeedbackReqDTO.getGroupId().toUpperCase());
				
				return null;//Response.status(200).entity(countryListRespDTO).build();
			}	
			
			//****************** Store Data in Request Table ******************
			APIAuditManager apiAuditManager = new APIAuditManager();
			int insertResult = -1;			

			try
			{	
				insertResult = apiAuditManager.insertTransferRequestData(userfeedbackReqDTO);
			}
			catch(Throwable t)
			{				
				insertResult = -1;
				Logger.log("2081 Error in Processing tranferRequest : " + userfeedbackReqDTO, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", t, Logger.CRITICAL,userfeedbackReqDTO.getGroupId().toUpperCase());		
			}

			if(insertResult == -1)
			{
				remitAPIRespDTO.setStatus("F");
				remitAPIRespDTO.setErrorCode("2083");
				remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
				Logger.log("2083 Error in inserting tranferRequest : " + userfeedbackReqDTO, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.ERROR,userfeedbackReqDTO.getGroupId().toUpperCase());
			}
			else
			{
				userfeedbackReqDTO.setRemitRequestId("" +insertResult);
			}
			//****************** Store Data in Request Table ******************
			
			//****************** Process Request ******************************
			
			if(null == remitAPIRespDTO.getErrorCode())
			{
				User usr = new User();
				remitAPIRespDTO = usr.addUserFeedBack(userfeedbackReqDTO);	
			}
			//****************** Process Request ******************************
			
			return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/usr/get-ip-country")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response ipCountryList(@Valid RemitAPIRequestDTO remitAPIReqDto ) throws Throwable {
		
		UserDataListResponseDTO countryListRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			countryListRespDTO.setStatus("F");
			countryListRespDTO.setErrorCode("2073");
			countryListRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			countryListRespDTO.setStatus("F");
			countryListRespDTO.setErrorCode("2083");
			countryListRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIReqDto.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == countryListRespDTO.getErrorCode())
		{
			Country cnt = new Country();
			try {
				countryListRespDTO = cnt.getIpCountry(remitAPIReqDto);
			} catch (Throwable t) {
				Logger.log("4003 Error in getActiveGroupCountryCurrency()", "RemitAPIRequestFilter.java","RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			}	
		}		
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(countryListRespDTO).build();
	}
	
	@POST
	@Path("/usr/edit-profile-changed-country")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response editProfileChangedCountry(@Valid EditProfileRequestDTO requestDto ) throws Throwable{
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<EditProfileRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<EditProfileRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + requestDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, requestDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, requestDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, requestDto.getGroupId());
		}
		else
		{
			requestDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User usr = new User();
			remitAPIRespDTO = usr.editProfileChangedCountry(requestDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/usr/update-kyc-verification-status")
	@PermitAll
	@NoEncryption
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response updateKycVerificationStatus(@Valid RemitAPIRequestDTO remitAPIReqDto) throws Throwable {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation : update-kyc-verification-status : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			
			return null;//Response.status(200).entity(userDataListResponseDTO).build();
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
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIReqDto.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User user = new User();
			remitAPIRespDTO = user.updateKycVerificationStatus(remitAPIReqDto);	
		}		
		//****************** Process Request ******************************		
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
		
	@POST
	@Path("/usr/get-migrated-user-details")
	@RemitAPIAudit
	@PermitAll
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getMigratedUserDetails(@Valid CheckLoginIdRequestDTO remitAPIReqDto) throws Throwable{
		
		SenderDataResponseDTO sendDataRespDTO = new SenderDataResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			sendDataRespDTO.setStatus("F");
			sendDataRespDTO.setErrorCode("2073");
			sendDataRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			sendDataRespDTO.setStatus("F");
			sendDataRespDTO.setErrorCode("2083");
			sendDataRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIReqDto.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == sendDataRespDTO.getErrorCode())
		{
			User usr = new User();
			sendDataRespDTO = usr.getMigratedUserDetails(remitAPIReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(sendDataRespDTO).build();	
	}
	
	@POST
	@Path("/usr/post-crm-lead")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response postCrmLeadDetails(@Valid CrmLeadsRequestDTO crmLeadsRequestDTO)  throws Throwable{
		
		Logger.log("Inside /usr/post-crm-lead :" + crmLeadsRequestDTO, "User.java", "postCrmLeadDetails", null, Logger.INFO,crmLeadsRequestDTO.getGroupId());
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(crmLeadsRequestDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation crmLeadsRequestDTO : " + crmLeadsRequestDTO + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, crmLeadsRequestDTO.getGroupId());
			
			return null;//Response.status(200).entity(remitAPIRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(crmLeadsRequestDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + crmLeadsRequestDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, crmLeadsRequestDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + crmLeadsRequestDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, crmLeadsRequestDTO.getGroupId());
		}
		else
		{
			crmLeadsRequestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User usr = new User();
			remitAPIRespDTO = usr.postCrmLead(crmLeadsRequestDTO);	
		}		
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	@POST
	@Path("/usr/pre-refer-friend")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response addPreReferralDetails(@Valid ReferralDetailsRequestDTO remitAPIReqDto) throws Throwable {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDto.getGroupId());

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
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIReqDto.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User usr = new User();
			remitAPIRespDTO = usr.addPreReferralDetails(remitAPIReqDto);	
		}
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}

	private void testing()
	{
		
		
		/*StringBuilder strBuilder = new StringBuilder();
		try {
			BufferedReader in = new BufferedReader(new InputStreamReader(incomingData));
			String line = null;
			while ((line = in.readLine()) != null) {
				strBuilder.append(line);
			}
		} catch (Exception e) {
			Logger.log("Exception : " + e, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL);
			return Response.status(403).entity("Invalid Requst data").build();
		}

		String requestData = strBuilder.toString();
		
		ObjectMapper objectMapper = new ObjectMapper();
		
		RemitAPIRequestDTO remitAPIReqDto = null;
		try
	    {
			remitAPIReqDto = objectMapper.readValue(requestData, RemitAPIRequestDTO.class);
	    }
		catch (Exception e)
		{
			
		}*/		
	}
	
	@POST
	@Path("/usr/verifyExistingProfileToken")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response verifyExistingProfileToken(@Valid WiseRegistrationRequestDTO wiseRegistrationRequestDTO ) throws Throwable{
		
		WiseRegistrationResponseDTO remitApiRespDTO = new WiseRegistrationResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(wiseRegistrationRequestDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitApiRespDTO.setStatus("F");
			remitApiRespDTO.setErrorCode("2073");
			remitApiRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + wiseRegistrationRequestDTO + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, wiseRegistrationRequestDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(wiseRegistrationRequestDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + wiseRegistrationRequestDTO, "RemitUserServicesRESTImpl.jsp", "RemitUserServicesRESTImpl", t, Logger.CRITICAL, wiseRegistrationRequestDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitApiRespDTO.setStatus("F");
			remitApiRespDTO.setErrorCode("2083");
			remitApiRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + wiseRegistrationRequestDTO, "RemitUserServicesRESTImpl.jsp", "RemitUserServicesRESTImpl", null, Logger.ERROR, wiseRegistrationRequestDTO.getGroupId());
		}
		else
		{
			wiseRegistrationRequestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitApiRespDTO.getErrorCode())
		{
			User user = new User();
			remitApiRespDTO = user.verifyExistingProfileToken(wiseRegistrationRequestDTO);
		}		
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitApiRespDTO).build();
	}

	@POST
	@Path("/usr/user-active-deActive")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response userActiveDeactive(@Valid UserActiveInactiveRequestDTO remitAPIReqDto) throws Throwable {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			
			return null;//Response.status(200).entity(remitAPIRespDTO).build();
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
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIReqDto.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User user = new User();
			
			try 
			{
				remitAPIRespDTO = user.userActiveDeactive(remitAPIReqDto);				
			} 
			catch (Throwable t) {
				Logger.log("4003 Error in deActiveUser()", "RemitAPIRequestFilter.java","RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			}	
		}		
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	@POST
	@Path("/usr/change-password-prelogin")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response modifyPasswordPreLogin(@Valid ChangePasswordRequestDTO changePassReqDto, @Context HttpRequest request) throws Throwable{
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(changePassReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + changePassReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL,changePassReqDto.getGroupId().toUpperCase());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(changePassReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + changePassReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, changePassReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + changePassReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, changePassReqDto.getGroupId());
		}
		else
		{
			changePassReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User usr = new User();
			remitAPIRespDTO = usr.modifyPassword(changePassReqDto, (String)request.getAttribute("roleType"));	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/usr/get-call-back")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getCallBack(@Valid GetCallBackRequestDTO getCallBackRequestDTO) throws Throwable{
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(getCallBackRequestDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + getCallBackRequestDTO + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL,getCallBackRequestDTO.getGroupId().toUpperCase());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(getCallBackRequestDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + getCallBackRequestDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, getCallBackRequestDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + getCallBackRequestDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, getCallBackRequestDTO.getGroupId());
		}
		else
		{
			getCallBackRequestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User usr = new User();
			remitAPIRespDTO = usr.getCallBack(getCallBackRequestDTO);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/usr/get-corp-profile-details")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getCorpProfileDetils(@Valid CorpProfileDetailsRequestDTO corpProfileDetailsRequestDTO) throws Throwable{
		
		CorpProfileDetailsResponseDTO remitAPIRespDTO = new CorpProfileDetailsResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(corpProfileDetailsRequestDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + corpProfileDetailsRequestDTO + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL,corpProfileDetailsRequestDTO.getGroupId().toUpperCase());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(corpProfileDetailsRequestDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + corpProfileDetailsRequestDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, corpProfileDetailsRequestDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + corpProfileDetailsRequestDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, corpProfileDetailsRequestDTO.getGroupId());
		}
		else
		{
			corpProfileDetailsRequestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User usr = new User();
			remitAPIRespDTO = usr.getCorpProfileDetils(corpProfileDetailsRequestDTO);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/usr/get-parent-company")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getParentCompany(@Valid RemitAPIRequestDTO remitAPIRequestDTO) throws Throwable{
		
		ParentCompanyResponseDTO remitAPIRespDTO = new ParentCompanyResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIRequestDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + remitAPIRequestDTO + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL,remitAPIRequestDTO.getGroupId().toUpperCase());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIRequestDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIRequestDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIRequestDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIRequestDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIRequestDTO.getGroupId());
		}
		else
		{
			remitAPIRequestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User usr = new User();
			remitAPIRespDTO = usr.getParentCompany(remitAPIRequestDTO);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/usr/corp-user-update-status")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response corpUserUpdateStatus(@Valid CorpUserStatusRequestDTO remitAPIRequestDTO) throws Throwable{
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIRequestDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + remitAPIRequestDTO + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL,remitAPIRequestDTO.getGroupId().toUpperCase());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIRequestDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIRequestDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIRequestDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIRequestDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIRequestDTO.getGroupId());
		}
		else
		{
			remitAPIRequestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User usr = new User();
			remitAPIRespDTO = usr.corpUserUpdateStatus(remitAPIRequestDTO);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/usr/edit-corp-company-details")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response editCorpCompanyDetails(@Valid CorpUserStatusRequestDTO remitAPIRequestDTO) throws Throwable{
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIRequestDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + remitAPIRequestDTO + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL,remitAPIRequestDTO.getGroupId().toUpperCase());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIRequestDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIRequestDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIRequestDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIRequestDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIRequestDTO.getGroupId());
		}
		else
		{
			remitAPIRequestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User usr = new User();
			remitAPIRespDTO = usr.editCorpCompanyDetails(remitAPIRequestDTO);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/usr/edit-corp-user-details")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response editCorpUserDetails(@Valid CorpUserStatusRequestDTO remitAPIRequestDTO) throws Throwable{
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		Logger.log("\n 7909 raw remitAPIReqDto : " + remitAPIRequestDTO + "\n OwnerUserAddress: " + remitAPIRequestDTO.getOwnerUserAddress() + "\n getOwnerUserCountryofBirth: " + remitAPIRequestDTO.getOwnerUserCountryofBirth() + "\n getOwnerUserPEPStatus: " + remitAPIRequestDTO.getOwnerUserPEPStatus() + "\n getOwnerIsActive: " + remitAPIRequestDTO.getOwnerIsActive(), "RemitUserServicesRESTImpl.java", "OwnerAPIRequest", null, Logger.DEBUG,remitAPIRequestDTO.getGroupId().toUpperCase());
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIRequestDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("7779 Error in Server Side Validation remitAPIReqDto : " + remitAPIRequestDTO + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL,remitAPIRequestDTO.getGroupId().toUpperCase());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIRequestDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIRequestDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIRequestDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("7803 Error in inserting tranferRequest : " + remitAPIRequestDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIRequestDTO.getGroupId());
		}
		else
		{
			remitAPIRequestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User usr = new User();
			remitAPIRespDTO = usr.editCorpUserDetails(remitAPIRequestDTO);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/usr/edit-corp-support-profile-details")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response editCorpSupportProfileDetails(@Valid CorpUserStatusRequestDTO remitAPIRequestDTO) throws Throwable{
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		Logger.log("\n 7909 raw remitAPIReqDto : " + remitAPIRequestDTO + "\n OwnerUserAddress: " + remitAPIRequestDTO.getOwnerUserAddress() + "\n getOwnerUserCountryofBirth: " + remitAPIRequestDTO.getOwnerUserCountryofBirth() + "\n getOwnerUserPEPStatus: " + remitAPIRequestDTO.getOwnerUserPEPStatus() + "\n getOwnerIsActive: " + remitAPIRequestDTO.getOwnerIsActive(), "RemitUserServicesRESTImpl.java", "OwnerAPIRequest", null, Logger.DEBUG,remitAPIRequestDTO.getGroupId().toUpperCase());
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIRequestDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("7779 Error in Server Side Validation remitAPIReqDto : " + remitAPIRequestDTO + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL,remitAPIRequestDTO.getGroupId().toUpperCase());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIRequestDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIRequestDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIRequestDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("7803 Error in inserting tranferRequest : " + remitAPIRequestDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIRequestDTO.getGroupId());
		}
		else
		{
			remitAPIRequestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User usr = new User();
			remitAPIRespDTO = usr.editCorpSupportProfileDetails(remitAPIRequestDTO);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/usr/get-substatus-list")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getSubStatusList(@Valid StatusCodeRequestDTO remitAPIRequestDTO) throws Throwable{
		
		UserDataListResponseDTO remitAPIRespDTO = new UserDataListResponseDTO();		
		
		Logger.log("\n 7909 raw remitAPIReqDto : " + remitAPIRequestDTO , "RemitUserServicesRESTImpl.java", "StatusAPIRequest", null, Logger.DEBUG,remitAPIRequestDTO.getGroupId().toUpperCase());
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIRequestDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("7779 Error in Server Side Validation remitAPIReqDto : " + remitAPIRequestDTO + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL,remitAPIRequestDTO.getGroupId().toUpperCase());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIRequestDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIRequestDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIRequestDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("7803 Error in inserting tranferRequest : " + remitAPIRequestDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIRequestDTO.getGroupId());
		}
		else
		{
			remitAPIRequestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User usr = new User();
			remitAPIRespDTO = usr.getSubStatusList(remitAPIRequestDTO);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	
	@POST
	@Path("/usr/user-referral-lists")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getUserReferralLists(@Valid RemitAPIRequestDTO remitAPIReqDto ) throws Throwable {
		
		UserDataListResponseDTO userReferralListRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			userReferralListRespDTO.setStatus("F");
			userReferralListRespDTO.setErrorCode("2073");
			userReferralListRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			userReferralListRespDTO.setStatus("F");
			userReferralListRespDTO.setErrorCode("2083");
			userReferralListRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitUserServicesRestImpl.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIReqDto.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == userReferralListRespDTO.getErrorCode())
		{
			User user = new User();
			try {
				userReferralListRespDTO = user.getUserReferralLists(remitAPIReqDto);
			} catch (Throwable t) {
				Logger.log("4003 Error in getUserReferralLists()", "RemitUserServicesRestImpl.java","RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			}	
		}		
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(userReferralListRespDTO).build();
	}
	
	//API- get referral details by providing referral token 
	@POST
	@Path("/usr/referral-details")
	@RemitAPIAudit
	@PermitAll
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getReferralDetails(@Valid ReferralDetailsReqDTO remitAPIReqDto ) throws Throwable {
		
		ReferralDetailsResDTO referralDetailsResDTO = new ReferralDetailsResDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			referralDetailsResDTO.setStatus("F");
			referralDetailsResDTO.setErrorCode("2073");
			referralDetailsResDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitUserServicesRestImpl.java", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			referralDetailsResDTO.setStatus("F");
			referralDetailsResDTO.setErrorCode("2083");
			referralDetailsResDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitUserServicesRestImpl.java", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIReqDto.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == referralDetailsResDTO.getErrorCode())
		{
			User user = new User();
			try {
				referralDetailsResDTO = user.getReferralDetails(remitAPIReqDto);
			} catch (Throwable t) {
				Logger.log("4003 Error in getUserReferralLists()", "RemitUserServicesRestImpl.java","RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			}	
		}		
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(referralDetailsResDTO).build();
	}
	
	@POST
	@Path("/usr/user-ref-earn-redeem")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getUserRefEarnRedeemDetails(@Valid RemitAPIRequestDTO remitAPIReqDto ) throws Throwable {
		
		UserRefEarnRedeemResDTO userReferralListRespDTO = new UserRefEarnRedeemResDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			userReferralListRespDTO.setStatus("F");
			userReferralListRespDTO.setErrorCode("2073");
			userReferralListRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest in getUserRefEarnRedeemDetails: " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			userReferralListRespDTO.setStatus("F");
			userReferralListRespDTO.setErrorCode("2083");
			userReferralListRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest in getUserRefEarnRedeemDetails : " + remitAPIReqDto, "RemitUserServicesRestImpl.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIReqDto.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == userReferralListRespDTO.getErrorCode())
		{
			User user = new User();
			try {
				userReferralListRespDTO = user.getUserRefEarnRedeemDetails(remitAPIReqDto);
			} catch (Throwable t) {
				Logger.log("4003 Error in getUserReferralLists()", "RemitUserServicesRestImpl.java","RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			}	
		}		
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(userReferralListRespDTO).build();
	}
	
	@POST
	@Path("/usr/wiseUpdateUser")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response wiseUpdateUser(@Valid WiseNewRegProfileRequestDTO wiseNewRegProfileRequestDTO ) throws Throwable{
		
		WiseNewRegProfileResponseDTO remitApiRespDTO = new WiseNewRegProfileResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(wiseNewRegProfileRequestDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitApiRespDTO.setStatus("F");
			remitApiRespDTO.setErrorCode("2073");
			remitApiRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + wiseNewRegProfileRequestDTO + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, wiseNewRegProfileRequestDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(wiseNewRegProfileRequestDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + wiseNewRegProfileRequestDTO, "RemitUserServicesRESTImpl.jsp", "RemitUserServicesRESTImpl", t, Logger.CRITICAL, wiseNewRegProfileRequestDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitApiRespDTO.setStatus("F");
			remitApiRespDTO.setErrorCode("2083");
			remitApiRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + wiseNewRegProfileRequestDTO, "RemitUserServicesRESTImpl.jsp", "RemitUserServicesRESTImpl", null, Logger.ERROR, wiseNewRegProfileRequestDTO.getGroupId());
		}
		else
		{
			wiseNewRegProfileRequestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitApiRespDTO.getErrorCode())
		{
			User user = new User();
			remitApiRespDTO = user.wiseUpdateUser(wiseNewRegProfileRequestDTO);
		}		
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitApiRespDTO).build();
	}
	
	//referral-earning-list
	@POST
	@Path("/usr/user-refer-earnlists")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getUserRefEarnlists(@Valid RemitAPIRequestDTO remitAPIReqDto ) throws Throwable {
		
		UserDataListResponseDTO userRefEarnlistRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			userRefEarnlistRespDTO.setStatus("F");
			userRefEarnlistRespDTO.setErrorCode("2073");
			userRefEarnlistRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			userRefEarnlistRespDTO.setStatus("F");
			userRefEarnlistRespDTO.setErrorCode("2083");
			userRefEarnlistRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitUserServicesRestImpl.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIReqDto.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == userRefEarnlistRespDTO.getErrorCode())
		{
			User user = new User();
			try {
				userRefEarnlistRespDTO = user.getUserRefEarnlists(remitAPIReqDto);
			} catch (Throwable t) {
				Logger.log("4003 Error in getUserRefEarnlists()", "RemitUserServicesRestImpl.java","RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			}	
		}		
		//****************** Process Request ******************************

		return Response.status(200).entity(userRefEarnlistRespDTO).build();
	}
	//redeem check
	@POST
	@Path("/usr/user-redeem-check")
	@RemitAPIAudit
	@PermitAll
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getUserRedeemCheck(@Valid RedeemCheckReqDTO remitAPIReqDto ) throws Throwable {
		
		RedeemCheckResDTO referralDetailsResDTO = new RedeemCheckResDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			referralDetailsResDTO.setStatus("F");
			referralDetailsResDTO.setErrorCode("2073");
			referralDetailsResDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitUserServicesRestImpl.java", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			referralDetailsResDTO.setStatus("F");
			referralDetailsResDTO.setErrorCode("2083");
			referralDetailsResDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitUserServicesRestImpl.java", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIReqDto.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == referralDetailsResDTO.getErrorCode())
		{
			User user = new User();
			try {
				referralDetailsResDTO = user.getUserRedeemCheck(remitAPIReqDto);
			} catch (Throwable t) {
				Logger.log("4003 Error in getUserReferralLists()", "RemitUserServicesRestImpl.java","RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			}	
		}		
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(referralDetailsResDTO).build();
	}
	
	@POST
	@Path("/usr/holiday-lists")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getHolidayLists(@Valid HolidayListsReqDTO remitAPIReqDto) throws Throwable {
		
		UserDataListResponseDTO countryListRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			countryListRespDTO.setStatus("F");
			countryListRespDTO.setErrorCode("2073");
			countryListRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation : holiday-lists : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			countryListRespDTO.setStatus("F");
			countryListRespDTO.setErrorCode("2083");
			countryListRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIReqDto.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == countryListRespDTO.getErrorCode())
		{
			User usr = new User();
			countryListRespDTO = usr.getHolidayLists(remitAPIReqDto);	
		}		
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(countryListRespDTO).build();
	}
	
	@POST
	@Path("/usr/check-fraud-loginId")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response checkFraudLoginId(@Valid CheckLoginIdRequestDTO checkLoginIdReqDto ) throws Throwable{
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<CheckLoginIdRequestDTO>> violations = validator.validate(checkLoginIdReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<CheckLoginIdRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + checkLoginIdReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, checkLoginIdReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(checkLoginIdReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + checkLoginIdReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, checkLoginIdReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + checkLoginIdReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, checkLoginIdReqDto.getGroupId());
		}
		else
		{
			checkLoginIdReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User usr = new User();
			remitAPIRespDTO = usr.checkFraudLoginId(checkLoginIdReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/usr/wise-check-user-existance")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response wiseChekUserExistance(@Valid WiseNewRegProfileRequestDTO wiseNewRegProfileRequestDTO ) throws Throwable{
		
		WiseNewRegProfileResponseDTO remitApiRespDTO = new WiseNewRegProfileResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(wiseNewRegProfileRequestDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitApiRespDTO.setStatus("F");
			remitApiRespDTO.setErrorCode("2073");
			remitApiRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + wiseNewRegProfileRequestDTO + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, wiseNewRegProfileRequestDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(wiseNewRegProfileRequestDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + wiseNewRegProfileRequestDTO, "RemitUserServicesRESTImpl.jsp", "RemitUserServicesRESTImpl", t, Logger.CRITICAL, wiseNewRegProfileRequestDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitApiRespDTO.setStatus("F");
			remitApiRespDTO.setErrorCode("2083");
			remitApiRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + wiseNewRegProfileRequestDTO, "RemitUserServicesRESTImpl.jsp", "RemitUserServicesRESTImpl", null, Logger.ERROR, wiseNewRegProfileRequestDTO.getGroupId());
		}
		else
		{
			wiseNewRegProfileRequestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitApiRespDTO.getErrorCode())
		{
			User user = new User();
			remitApiRespDTO = user.wiseChekUserExistance(wiseNewRegProfileRequestDTO);
		}		
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitApiRespDTO).build();
	}
	
	@POST
	@Path("/usr/pre-contact-us")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response addPreContactDetails(@Valid ContactDetailsRequestDTO remitAPIReqDto) throws Throwable {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIReqDto.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User usr = new User();
			remitAPIRespDTO = usr.addPreContactDetails(remitAPIReqDto);	
		}
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	@POST
	@Path("/usr/post-contact-us")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response addPostContactDetails(@Valid ContactDetailsRequestDTO remitAPIReqDto) throws Throwable {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIReqDto.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User usr = new User();
			remitAPIRespDTO = usr.addPostContactDetails(remitAPIReqDto);	
		}
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	@POST
	@Path("/usr/user-verification-details")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response userVerificationDetails(@Valid EditProfileRequestDTO remitAPIReqDto ) throws Throwable{
		
		SenderDataResponseDTO sendDataRespDTO = new SenderDataResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			sendDataRespDTO.setStatus("F");
			sendDataRespDTO.setErrorCode("2073");
			sendDataRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			sendDataRespDTO.setStatus("F");
			sendDataRespDTO.setErrorCode("2083");
			sendDataRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIReqDto.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == sendDataRespDTO.getErrorCode())
		{
			User usr = new User();
			sendDataRespDTO = usr.getUserVerificationDetails(remitAPIReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(sendDataRespDTO).build();	
	}
	
	@POST
	@Path("/usr/recv/via-update-sender")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response viaUpdateSender(@Valid SenderProfileRequestDTO senderProfileReqDto ) throws Throwable{
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<SenderProfileRequestDTO>> violations = validator.validate(senderProfileReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<SenderProfileRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + senderProfileReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, senderProfileReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(senderProfileReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + senderProfileReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, senderProfileReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + senderProfileReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, senderProfileReqDto.getGroupId());
		}
		else
		{
			senderProfileReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User usr = new User();
			remitAPIRespDTO = usr.viaUpdateSenderDetails(senderProfileReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/usr/batelco-sender-modify")
//	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response batelcoSenderModify(@Valid BatelcoSSORequestDTO regAPIReqDto) throws Throwable {
		
		BatelcoSsoResponseDTO remitAPIRespDTO = new BatelcoSsoResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<BatelcoSSORequestDTO>> violations = validator.validate(regAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<BatelcoSSORequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + regAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, regAPIReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestDataXSSByPass(regAPIReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + regAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, regAPIReqDto.getGroupId());
		}
		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + regAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR,regAPIReqDto.getGroupId().toUpperCase());
		}
		else
		{
			regAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User usr = new User();
			remitAPIRespDTO = usr.batelcoSenderModify(regAPIReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	@POST
	@Path("/usr/signup-outward")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response signUpOutward(@Valid RegistrationRequestDTO regAPIReqDto) throws Throwable {
		
		LoginResponseDTO remitAPIRespDTO = new LoginResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RegistrationRequestDTO>> violations = validator.validate(regAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RegistrationRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + regAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, regAPIReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(regAPIReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + regAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, regAPIReqDto.getGroupId());
		}
		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + regAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR,regAPIReqDto.getGroupId().toUpperCase());
		}
		else
		{
			regAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User usr = new User();
			remitAPIRespDTO = usr.signUpOutward(regAPIReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	
	@POST
	@Path("/usr/wiseVerifyUser")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response wiseVerifyUser(@Valid WiseRegistrationRequestDTO verifyProfileReqDTO) throws Throwable{
		
		WiseProfileVerifyResponseDTO remitApiRespDTO = new WiseProfileVerifyResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(verifyProfileReqDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitApiRespDTO.setStatus("F");
			remitApiRespDTO.setErrorCode("2073");
			remitApiRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + verifyProfileReqDTO + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, verifyProfileReqDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(verifyProfileReqDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + verifyProfileReqDTO, "RemitUserServicesRESTImpl.jsp", "RemitUserServicesRESTImpl", t, Logger.CRITICAL, verifyProfileReqDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitApiRespDTO.setStatus("F");
			remitApiRespDTO.setErrorCode("2083");
			remitApiRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + verifyProfileReqDTO, "RemitUserServicesRESTImpl.jsp", "RemitUserServicesRESTImpl", null, Logger.ERROR, verifyProfileReqDTO.getGroupId());
		}
		else
		{
			verifyProfileReqDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitApiRespDTO.getErrorCode())
		{
			User user = new User();
			remitApiRespDTO = user.wiseVerifyUser(verifyProfileReqDTO);
		}		
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitApiRespDTO).build();
	}
	
	
	@POST
	@Path("/usr/sync-user-data")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response syncUserData(@Valid RemitAPIRequestDTO reqDTO) throws Throwable{
		// used for syncing WISE and LULU profile details 
		RemitAPIResponseDTO remitApiRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(reqDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitApiRespDTO.setStatus("F");
			remitApiRespDTO.setErrorCode("2073");
			remitApiRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + reqDTO + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, reqDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(reqDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + reqDTO, "RemitUserServicesRESTImpl.jsp", "RemitUserServicesRESTImpl", t, Logger.CRITICAL, reqDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitApiRespDTO.setStatus("F");
			remitApiRespDTO.setErrorCode("2083");
			remitApiRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + reqDTO, "RemitUserServicesRESTImpl.jsp", "RemitUserServicesRESTImpl", null, Logger.ERROR, reqDTO.getGroupId());
		}
		else
		{
			reqDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitApiRespDTO.getErrorCode())
		{
			User user = new User();
			remitApiRespDTO = user.syncUserData(reqDTO);
		}		
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitApiRespDTO).build();
	}
	
	@POST
	@Path("/usr/update-occupation")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response updateOccupation(@Valid EditProfileRequestDTO requestDto ) throws Throwable{
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<EditProfileRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<EditProfileRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + requestDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, requestDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, requestDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, requestDto.getGroupId());
		}
		else
		{
			requestDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User usr = new User();
			remitAPIRespDTO = usr.updateOccupation(requestDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/usr/agent-range-list")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getAgentAllowedRecvModes(@Valid AgentAllowedRecvModesReqDTO remitAPIReqDto ) throws Throwable{
		
		UserDataListResponseDTO responseDto = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<AgentAllowedRecvModesReqDTO>> violations = validator.validate(remitAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<AgentAllowedRecvModesReqDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			responseDto.setStatus("F");
			responseDto.setErrorCode("2073");
			responseDto.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			responseDto.setStatus("F");
			responseDto.setErrorCode("2083");
			responseDto.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIReqDto.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == responseDto.getErrorCode())
		{
			User usr = new User();
			responseDto = usr.getAgentAllowedRecvModes(remitAPIReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(responseDto).build();	
	}
	
	@POST
	@Path("/usr/agent-branch-shifttime")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getAgentBranchShiftTimeDetails(@Valid AgentBranchShiftTimeListReqDTO remitAPIReqDto ) throws Throwable{
		
		UserDataListResponseDTO responseDto = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<AgentBranchShiftTimeListReqDTO>> violations = validator.validate(remitAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<AgentBranchShiftTimeListReqDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			responseDto.setStatus("F");
			responseDto.setErrorCode("2073");
			responseDto.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			responseDto.setStatus("F");
			responseDto.setErrorCode("2083");
			responseDto.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIReqDto.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == responseDto.getErrorCode())
		{
			User usr = new User();
			responseDto = usr.getAgentBranchShiftTimeDetails(remitAPIReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(responseDto).build();	
	}
	
	@POST
	@Path("/usr/edit-company-details")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response editCompanyDetails(@Valid EditCompanyDetailsRequestDTO requestDto ) throws Throwable{
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<EditCompanyDetailsRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<EditCompanyDetailsRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + requestDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, requestDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, requestDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, requestDto.getGroupId());
		}
		else
		{
			requestDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User usr = new User();
			remitAPIRespDTO = usr.editCompanyDetails(requestDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/usr/get-company-details")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getCompanyDetails(@Valid RemitAPIRequestDTO requestDto ) throws Throwable{
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + requestDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, requestDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, requestDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, requestDto.getGroupId());
		}
		else
		{
			requestDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User usr = new User();
			remitAPIRespDTO = usr.getCompanyData(requestDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/usr/add-account-usage")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response addAccountUsage(@Valid AccountUsageRequestDTO requestDto ) throws Throwable{
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<AccountUsageRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<AccountUsageRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + requestDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, requestDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, requestDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, requestDto.getGroupId());
		}
		else
		{
			requestDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User usr = new User();
			remitAPIRespDTO = usr.addAccountUsage(requestDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/usr/edit-authorize-details")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response editAuthorizeUserDetails(@Valid EditAuthorizeDetailsRequestDTO requestDto ) throws Throwable{
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<EditAuthorizeDetailsRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<EditAuthorizeDetailsRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + requestDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, requestDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, requestDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, requestDto.getGroupId());
		}
		else
		{
			requestDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User usr = new User();
			remitAPIRespDTO = usr.editAuthorizeUserDetails(requestDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/usr/edit-owner-user-details")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response editOwnerUserDetails(@Valid EditAuthorizeDetailsRequestDTO requestDto ) throws Throwable{
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<EditAuthorizeDetailsRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<EditAuthorizeDetailsRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + requestDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, requestDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, requestDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, requestDto.getGroupId());
		}
		else
		{
			requestDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User usr = new User();
			remitAPIRespDTO = usr.editOwnerUserDetails(requestDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/usr/edit-director-details")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response editDirectorDetails(@Valid EditAuthorizeDetailsRequestDTO requestDto ) throws Throwable{
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<EditAuthorizeDetailsRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<EditAuthorizeDetailsRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + requestDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, requestDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, requestDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, requestDto.getGroupId());
		}
		else
		{
			requestDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User usr = new User();
			remitAPIRespDTO = usr.editDirectorDetails(requestDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/usr/crn-details")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getCRNDetails(@Valid C2RCRNDataRequestDTO requestDto ) throws Throwable{
		
		C2RCRNDataResponseDTO remitAPIRespDTO = new C2RCRNDataResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<C2RCRNDataRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<C2RCRNDataRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + requestDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, requestDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, requestDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, requestDto.getGroupId());
		}
		else
		{
			requestDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User usr = new User();
			remitAPIRespDTO = usr.getCRNDetails(requestDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/usr/edit-company-director-details")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response editCompanyDirectorDetails(@Valid EditCompanyDirectorRequestDTO requestDto ) throws Throwable{
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<EditCompanyDirectorRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<EditCompanyDirectorRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + requestDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, requestDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, requestDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, requestDto.getGroupId());
		}
		else
		{
			requestDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User usr = new User();
			remitAPIRespDTO = usr.editCompanyDirectorDetails(requestDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/usr/edit-company-data-details")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response editCompanyDetails(@Valid EditCompanyRegistrationDetailsRequestDTO requestDto ) throws Throwable{
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<EditCompanyRegistrationDetailsRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<EditCompanyRegistrationDetailsRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + requestDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, requestDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, requestDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, requestDto.getGroupId());
		}
		else
		{
			requestDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User usr = new User();
			remitAPIRespDTO = usr.editCompanyDataDetails(requestDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/usr/source-of-wealth-lists")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getSourceOfWealthList(@Valid UserDataListRequestDTO userDataListReqDto ) {
		
		UserDataListResponseDTO userDataListRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<UserDataListRequestDTO>> violations = validator.validate(userDataListReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<UserDataListRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			userDataListRespDTO.setStatus("F");
			userDataListRespDTO.setErrorCode("2073");
			userDataListRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation userDataListReqDto : " + userDataListReqDto + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, userDataListReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(userDataListReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + userDataListReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, userDataListReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			userDataListRespDTO.setStatus("F");
			userDataListRespDTO.setErrorCode("2083");
			userDataListRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + userDataListReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, userDataListReqDto.getGroupId());
		}
		else
		{
			userDataListReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == userDataListRespDTO.getErrorCode())
		{
			Country cnt = new Country();
			userDataListRespDTO = cnt.getSourceOfWealthList(userDataListReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(userDataListRespDTO).build();	
	}
	
	@POST
	@Path("/usr/company-type-list")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getCompanyTypeList(@Valid UserDataListRequestDTO userDataListReqDto ) {
		
		UserDataListResponseDTO userDataListRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<UserDataListRequestDTO>> violations = validator.validate(userDataListReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<UserDataListRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			userDataListRespDTO.setStatus("F");
			userDataListRespDTO.setErrorCode("2073");
			userDataListRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation userDataListReqDto : " + userDataListReqDto + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, userDataListReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(userDataListReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + userDataListReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, userDataListReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			userDataListRespDTO.setStatus("F");
			userDataListRespDTO.setErrorCode("2083");
			userDataListRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + userDataListReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, userDataListReqDto.getGroupId());
		}
		else
		{
			userDataListReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == userDataListRespDTO.getErrorCode())
		{
			Country cnt = new Country();
			userDataListRespDTO = cnt.getCompanyTypeList(userDataListReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(userDataListRespDTO).build();	
	}
	
	@POST
	@Path("/usr/annual-turn-over-list")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getAnnualTurnOverList1(@Valid UserDataListRequestDTO userDataListReqDto ) {
		
		UserDataListResponseDTO userDataListRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<UserDataListRequestDTO>> violations = validator.validate(userDataListReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<UserDataListRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			userDataListRespDTO.setStatus("F");
			userDataListRespDTO.setErrorCode("2073");
			userDataListRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation userDataListReqDto : " + userDataListReqDto + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, userDataListReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(userDataListReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + userDataListReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, userDataListReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			userDataListRespDTO.setStatus("F");
			userDataListRespDTO.setErrorCode("2083");
			userDataListRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + userDataListReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, userDataListReqDto.getGroupId());
		}
		else
		{
			userDataListReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == userDataListRespDTO.getErrorCode())
		{
			Country cnt = new Country();
			userDataListRespDTO = cnt.getAnnualTurnOverList(userDataListReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(userDataListRespDTO).build();	
	}
	
	@POST
	@Path("/usr/industry-subtype-lists")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getIndustrySubTypeList(@Valid IndustrySubTypeListRequestDTO remitAPIReqDto) throws Throwable {
		
		UserDataListResponseDTO countryListRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			countryListRespDTO.setStatus("F");
			countryListRespDTO.setErrorCode("2073");
			countryListRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation : industry-subtype-lists : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			countryListRespDTO.setStatus("F");
			countryListRespDTO.setErrorCode("2083");
			countryListRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIReqDto.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == countryListRespDTO.getErrorCode())
		{
			Country cnt = new Country();
			countryListRespDTO = cnt.getIndustrySubTypeList(remitAPIReqDto);	
		}		
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(countryListRespDTO).build();
	}
	
	@POST
	@Path("/usr/company-document-upload-list")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getCompanyDocumentUploadList(@Valid CompanyDocumentUploadListRequestDTO remitAPIReqDto) throws Throwable {
		
		UserDataListResponseDTO countryListRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			countryListRespDTO.setStatus("F");
			countryListRespDTO.setErrorCode("2073");
			countryListRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation : company-document-upload-list : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			countryListRespDTO.setStatus("F");
			countryListRespDTO.setErrorCode("2083");
			countryListRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIReqDto.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == countryListRespDTO.getErrorCode())
		{
			Country cnt = new Country();
			countryListRespDTO = cnt.getCompanyDocumentUploadList(remitAPIReqDto);	
		}		
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(countryListRespDTO).build();
	}
	
	@POST
	@Path("/usr/group-country-bank-map")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getGroupCountryBankMappingList(@Valid StateRequestDTO stateAPIReqDto ) throws Throwable{
		
		UserDataListResponseDTO remitAPIRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<StateRequestDTO>> violations = validator.validate(stateAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<StateRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + stateAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, stateAPIReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(stateAPIReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + stateAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, stateAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + stateAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, stateAPIReqDto.getGroupId());
		}
		else
		{
			stateAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Country cnt = new Country();
			remitAPIRespDTO = cnt.getGroupCountryBankMappingList(stateAPIReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/usr/get-dir-short-reg-details")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getDirShortRegDetils(@Valid RemitAPIRequestDTO remitAPIRequestDTO) throws Throwable{
		
		DirRegDataResponseDTO remitAPIRespDTO = new DirRegDataResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIRequestDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + remitAPIRequestDTO + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL,remitAPIRequestDTO.getGroupId().toUpperCase());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIRequestDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIRequestDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIRequestDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIRequestDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIRequestDTO.getGroupId());
		}
		else
		{
			remitAPIRequestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User usr = new User();
			remitAPIRespDTO = usr.getDirShortRegDetils(remitAPIRequestDTO);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/usr/sender-signup-sso")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response senderSignupSSO(@Valid SenderSignupSSORequestDTO requestDto) throws Throwable {
		
		LoginResponseDTO remitAPIRespDTO = new LoginResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<SenderSignupSSORequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<SenderSignupSSORequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + requestDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, requestDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, requestDto.getGroupId());
		}
		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR,requestDto.getGroupId().toUpperCase());
		}
		else
		{
			requestDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User usr = new User();
			remitAPIRespDTO = usr.senderSignupSSO(requestDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	@POST
	@Path("/usr/user-rfx-kyc-status")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getRfxKycStatus(@Valid RemitAPIRequestDTO remitAPIRequestDTO ) throws Throwable{
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIRequestDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + remitAPIRequestDTO + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, remitAPIRequestDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIRequestDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIRequestDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIRequestDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIRequestDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIRequestDTO.getGroupId());
		}
		else
		{
			remitAPIRequestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User usr = new User();
			remitAPIRespDTO = usr.getRfxKycStatus(remitAPIRequestDTO);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/usr/get-fircotrust-status")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getFircotrustStatus(@Valid RemitAPIRequestDTO remitAPIRequestDTO ) throws Throwable{
		
		FircoStatusRespDTO remitAPIRespDTO = new FircoStatusRespDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIRequestDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + remitAPIRequestDTO + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, remitAPIRequestDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIRequestDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIRequestDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIRequestDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIRequestDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIRequestDTO.getGroupId());
		}
		else
		{
			remitAPIRequestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User usr = new User();
			remitAPIRespDTO = usr.getFircotrustStatus(remitAPIRequestDTO);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}

	@POST
	@Path("/usr/check-update-crn")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response checkUpdateCrn(@Valid C2RCRNDataRequestDTO requestDto ) throws Throwable{
		
		C2RCRNDataResponseDTO remitAPIRespDTO = new C2RCRNDataResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<C2RCRNDataRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<C2RCRNDataRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + requestDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, requestDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, requestDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, requestDto.getGroupId());
		}
		else
		{
			requestDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User usr = new User();
			remitAPIRespDTO = usr.checkUpdateCrn(requestDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	
	@POST
	@Path("/usr/check-compromised-token")
	@RemitAPIAudit
	@PermitAll
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response checkForCompromisedTokens(@Valid CompromisedTokenRequestDTO remitAPIReqDto ) throws Throwable{
		
		RemitAPIResponseDTO responseDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			responseDTO.setStatus("F");
			responseDTO.setErrorCode("2073");
			responseDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			responseDTO.setStatus("F");
			responseDTO.setErrorCode("2083");
			responseDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIReqDto.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == responseDTO.getErrorCode())
		{
			User usr = new User();
			responseDTO = usr.checkForCompromisedTokens(remitAPIReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(responseDTO).build();	
	}
	
	@POST
	@Path("/usr/rfxCreateUser")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response rfxCreateUser(@Valid RemitAPIRequestDTO remitAPIReqDto ) throws Throwable{
		
		RationalFXResponseDTO responseDTO = new RationalFXResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			responseDTO.setStatus("F");
			responseDTO.setErrorCode("2073");
			responseDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "rfxCreateUser_controller", null, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "rfxCreateUser_controller", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			responseDTO.setStatus("F");
			responseDTO.setErrorCode("2083");
			responseDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "rfxCreateUser_controller", null, Logger.ERROR, remitAPIReqDto.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == responseDTO.getErrorCode())
		{
			User usr = new User();
			responseDTO = usr.rfxCreateUser(remitAPIReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(responseDTO).build();	
	}
	
	@POST
	@Path("/usr/rfxkyc")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response rfxUserKyc(@Valid RemitAPIRequestDTO remitAPIReqDto ) throws Throwable{
		
		RationalFXResponseDTO responseDTO = new RationalFXResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			responseDTO.setStatus("F");
			responseDTO.setErrorCode("2073");
			responseDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "rfxkyc_controller", null, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "rfxkyc_controller", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			responseDTO.setStatus("F");
			responseDTO.setErrorCode("2083");
			responseDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "rfxkyc_controller", null, Logger.ERROR, remitAPIReqDto.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == responseDTO.getErrorCode())
		{
			User usr = new User();
			responseDTO = usr.rfxUserKyc(remitAPIReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(responseDTO).build();	
	}
	
	@POST
	@Path("/usr/wireTransaction")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response addWireTransferDtls(@Valid EasyWireTransferRequestDTO remitAPIReqDto) throws Throwable {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIReqDto.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User usr = new User();
			remitAPIRespDTO = usr.addWireTransferDtls(remitAPIReqDto);	
		}
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	
	@POST
	@Path("/usr/get-corp-authsignatory-user")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getCorpAuthsignatoryUser(@Valid CorpAuthsignatoryUser reqDTO) throws Throwable {
		
 		UserDataListResponseDTO corpAuthsignatoryUserRespDTO = new UserDataListResponseDTO();		

		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(reqDTO);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~"
						+ violation.getInvalidValue();
				
			}

			corpAuthsignatoryUserRespDTO.setStatus("F");
			corpAuthsignatoryUserRespDTO.setErrorCode("2073");
			corpAuthsignatoryUserRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation : unique-identifier-names : " + reqDTO + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, reqDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(reqDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + reqDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, reqDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			corpAuthsignatoryUserRespDTO.setStatus("F");
			corpAuthsignatoryUserRespDTO.setErrorCode("2083");
			corpAuthsignatoryUserRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + reqDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, reqDTO.getGroupId());
		}
		else
		{
			reqDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == corpAuthsignatoryUserRespDTO.getErrorCode())
		{
			User user = new User();
			corpAuthsignatoryUserRespDTO = user.getCorpAuthsignatoryUser(reqDTO);	 
		}		
		//****************** Process Request ******************************
		
		return Response.status(200).entity(corpAuthsignatoryUserRespDTO).build();
	}
	

	@POST
	@Path("/usr/getRepresentativeUser")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getRepresentativeUser(@Valid RepresentativeUserReq reqDTO) throws Throwable {
		
 		UserDataListResponseDTO  representativeUserRespDTO = new UserDataListResponseDTO();		

		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(reqDTO);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~"
						+ violation.getInvalidValue();
				
			}

			representativeUserRespDTO.setStatus("F");
			representativeUserRespDTO.setErrorCode("2073");
			representativeUserRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation : unique-identifier-names : " + reqDTO + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, reqDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(reqDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + reqDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, reqDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			representativeUserRespDTO.setStatus("F");
			representativeUserRespDTO.setErrorCode("2083");
			representativeUserRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + reqDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, reqDTO.getGroupId());
		}
		else
		{
			reqDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == representativeUserRespDTO.getErrorCode())
		{
			User user = new User();
			representativeUserRespDTO = user.getRepresentativeUser(reqDTO);	 
		}		
		//****************** Process Request ******************************
		
		return Response.status(200).entity(representativeUserRespDTO).build();
	}
	@POST
	@Path("/usr/get-wireTransaction")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getWireTransferDtls(@Valid EasyWireTransferRequestDTO remitAPIReqDto) throws Throwable {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIReqDto.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User usr = new User();
			remitAPIRespDTO = usr.getWireTransferDtls(remitAPIReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	@POST
	@Path("/usr/receiver-search")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getReceiverSearch(@Valid BeneficiaryRequestDTO beneRequestDTO ) throws Throwable{
		
		BeneficiaryResponseDTO beneRespDTO = new BeneficiaryResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<BeneficiaryRequestDTO>> violations = validator.validate(beneRequestDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<BeneficiaryRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			beneRespDTO.setStatus("F");
			beneRespDTO.setErrorCode("2073");
			beneRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + beneRequestDTO + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, beneRequestDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(beneRequestDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + beneRequestDTO, "RemitUserServicesRESTImpl.jsp", "RemitUserServicesRESTImpl", t, Logger.CRITICAL, beneRequestDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			beneRespDTO.setStatus("F");
			beneRespDTO.setErrorCode("2084");
			beneRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2084 Error in inserting tranferRequest : " + beneRequestDTO, "RemitUserServicesRESTImpl.jsp", "RemitUserServicesRESTImpl", null, Logger.ERROR, beneRequestDTO.getGroupId());
		}
		else
		{
			beneRequestDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == beneRespDTO.getErrorCode())
		{
			User user = new User();
			beneRespDTO = user.getReceiverSearch(beneRequestDTO);
		}		
		//****************** Process Request ******************************
		
		return Response.status(200).entity(beneRespDTO).build();
	}
	
	@POST
	@Path("/usr/receiver-ids")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getReceiverIdList(@Valid StateRequestDTO stateAPIReqDto ) throws Throwable{
		
		UserDataListResponseDTO remitAPIRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<StateRequestDTO>> violations = validator.validate(stateAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<StateRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + stateAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, stateAPIReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(stateAPIReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + stateAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, stateAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + stateAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, stateAPIReqDto.getGroupId());
		}
		else
		{
			stateAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Receiver cnt = new Receiver();
			remitAPIRespDTO = cnt.getReceiverIdList(stateAPIReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	 
	@POST
	@Path("/usr/remittance-ids")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getRemittanceIdList(@Valid StateRequestDTO stateAPIReqDto ) throws Throwable{
		
		UserDataListResponseDTO remitAPIRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<StateRequestDTO>> violations = validator.validate(stateAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<StateRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + stateAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, stateAPIReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(stateAPIReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + stateAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, stateAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + stateAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, stateAPIReqDto.getGroupId());
		}
		else
		{
			stateAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Receiver cnt = new Receiver();
			remitAPIRespDTO = cnt.getRemittanceIdList(stateAPIReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/usr/occupation-ids")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getOccupationIdList(@Valid StateRequestDTO stateAPIReqDto ) throws Throwable{
		
		UserDataListResponseDTO remitAPIRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<StateRequestDTO>> violations = validator.validate(stateAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<StateRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + stateAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, stateAPIReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(stateAPIReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + stateAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, stateAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + stateAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, stateAPIReqDto.getGroupId());
		}
		else
		{
			stateAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Receiver cnt = new Receiver();
			remitAPIRespDTO = cnt.getOccupationIdList(stateAPIReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/usr/get-transfast-receive-currencies")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getTransfastReceiveCurrencies(@Valid TransfastCatalogRequestDTO transfastReqDto ) throws Throwable{
		
		UserDataListResponseDTO remitAPIRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<TransfastCatalogRequestDTO>> violations = validator.validate(transfastReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<TransfastCatalogRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + transfastReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, transfastReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(transfastReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + transfastReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, transfastReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + transfastReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, transfastReqDto.getGroupId());
		}
		else
		{
			transfastReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Receiver cnt = new Receiver();
			remitAPIRespDTO = cnt.getTransfastReceiveCurrencies(transfastReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/usr/acc/get-transfast-payment-modes")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getTransfastPaymentModes(@Valid TransfastCatalogRequestDTO transfastReqDto ) throws Throwable{
		
		UserDataListResponseDTO remitAPIRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<TransfastCatalogRequestDTO>> violations = validator.validate(transfastReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<TransfastCatalogRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + transfastReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, transfastReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(transfastReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + transfastReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, transfastReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + transfastReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, transfastReqDto.getGroupId());
		}
		else
		{
			transfastReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Account acc = new Account();
			remitAPIRespDTO = acc.getTransfastPaymentModes(transfastReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/usr/acc/get-transfast-payout-limit")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getTransfastPayoutLimit(@Valid TransfastCatalogRequestDTO transfastReqDto ) throws Throwable{
		
		UserDataListResponseDTO remitAPIRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<TransfastCatalogRequestDTO>> violations = validator.validate(transfastReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<TransfastCatalogRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + transfastReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, transfastReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(transfastReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + transfastReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, transfastReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + transfastReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, transfastReqDto.getGroupId());
		}
		else
		{
			transfastReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Account acc = new Account();
			remitAPIRespDTO = acc.getTransfastPayoutLimit(transfastReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/usr/acc/get-transfast-account-types")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getTransfastAccountTypes(@Valid TransfastCatalogRequestDTO transfastReqDto ) throws Throwable{
		
		UserDataListResponseDTO remitAPIRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<TransfastCatalogRequestDTO>> violations = validator.validate(transfastReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<TransfastCatalogRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + transfastReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, transfastReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(transfastReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + transfastReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, transfastReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + transfastReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, transfastReqDto.getGroupId());
		}
		else
		{
			transfastReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Account acc = new Account();
			remitAPIRespDTO = acc.getTransfastAccountTypes(transfastReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/usr/get-transfast-sender-id-types")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getTransfastSenderIdTypes(@Valid TransfastCatalogRequestDTO transfastReqDto ) throws Throwable{
		
		UserDataListResponseDTO remitAPIRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<TransfastCatalogRequestDTO>> violations = validator.validate(transfastReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<TransfastCatalogRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + transfastReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, transfastReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(transfastReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + transfastReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, transfastReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + transfastReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, transfastReqDto.getGroupId());
		}
		else
		{
			transfastReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			Receiver cnt = new Receiver();
			remitAPIRespDTO = cnt.getTransfastSenderIdTypes(transfastReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/usr/state-cities-towns")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getTownsList(@Valid CityRequestDTO cityAPIReqDto ) throws Throwable{
		
		UserDataListResponseDTO cityListAPIRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<CityRequestDTO>> violations = validator.validate(cityAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<CityRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			cityListAPIRespDTO.setStatus("F");
			cityListAPIRespDTO.setErrorCode("2073");
			cityListAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + cityAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, cityAPIReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(cityAPIReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + cityAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, cityAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			cityListAPIRespDTO.setStatus("F");
			cityListAPIRespDTO.setErrorCode("2083");
			cityListAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + cityAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, cityAPIReqDto.getGroupId());
		}
		else
		{
			cityAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == cityListAPIRespDTO.getErrorCode())
		{
			Country cnt = new Country();
			cityListAPIRespDTO = cnt.getCityTownsList(cityAPIReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(cityListAPIRespDTO).build();	
	}
	
	@POST
	@Path("/usr/racecode-lists")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getRaceCodeList(@Valid UserDataListRequestDTO remitAPIReqDto) throws Throwable {
		
		UserDataListResponseDTO raceCodeListRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			raceCodeListRespDTO.setStatus("F");
			raceCodeListRespDTO.setErrorCode("2073");
			raceCodeListRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation :raceCode-lists : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			raceCodeListRespDTO.setStatus("F");
			raceCodeListRespDTO.setErrorCode("2083");
			raceCodeListRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIReqDto.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == raceCodeListRespDTO.getErrorCode())
		{
			Country cnt = new Country();
			raceCodeListRespDTO = cnt.getRaceCodeList(remitAPIReqDto);	
		}		
		//****************** Process Request ******************************
		
		return Response.status(200).entity(raceCodeListRespDTO).build();
	}
	
	@POST
	@Path("/usr/source-of-fund-Dtls-list")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getSourceOfFundDtlsList(@Valid UserDataListRequestDTO remitAPIReqDto) throws Throwable {
		
		UserDataListResponseDTO sourceOfFundListRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			sourceOfFundListRespDTO.setStatus("F");
			sourceOfFundListRespDTO.setErrorCode("2073");
			sourceOfFundListRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation :source-of-fund-Dtls-list : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			sourceOfFundListRespDTO.setStatus("F");
			sourceOfFundListRespDTO.setErrorCode("2083");
			sourceOfFundListRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIReqDto.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == sourceOfFundListRespDTO.getErrorCode())
		{
			Country cnt = new Country();
			sourceOfFundListRespDTO = cnt.getSourceOfFundDtlsList(remitAPIReqDto);	
		}		
		//****************** Process Request ******************************
		
		return Response.status(200).entity(sourceOfFundListRespDTO).build();
	}
	
	@POST
	@Path("/usr/residenceType-lists")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getResidenceTypeList(@Valid UserDataListRequestDTO remitAPIReqDto) throws Throwable {
		
		UserDataListResponseDTO residencyListRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			residencyListRespDTO.setStatus("F");
			residencyListRespDTO.setErrorCode("2073");
			residencyListRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation :residenceType-lists : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			residencyListRespDTO.setStatus("F");
			residencyListRespDTO.setErrorCode("2083");
			residencyListRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIReqDto.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == residencyListRespDTO.getErrorCode())
		{
			Country cnt = new Country();
			residencyListRespDTO = cnt.getResidenceTypeList(remitAPIReqDto);	
		}		
		//****************** Process Request ******************************
		
		return Response.status(200).entity(residencyListRespDTO).build();
	}
	
	@POST
	@Path("usr/add-SOF-Dtls-declaration")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response addSOFDtlsDeclaration(@Valid SofDtlsDeclarationReqDTO reqDTO) throws Throwable {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<SofDtlsDeclarationReqDTO>> violations = validator.validate(reqDTO);
		if (!violations.isEmpty()) { 
			
			String errorMessage = "";
			for (ConstraintViolation<SofDtlsDeclarationReqDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation SofDtlsDeclarationReqDTO : " + reqDTO + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "siteValidation", null, Logger.CRITICAL,reqDTO.getGroupId().toUpperCase());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}	
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(reqDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + reqDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL,reqDTO.getGroupId().toUpperCase());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + reqDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR,reqDTO.getGroupId().toUpperCase());
		}
		else
		{
			reqDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User usr = new User();
			remitAPIRespDTO = usr.addSOFDtlsDeclaration(reqDTO);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/usr/gender-lists")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getGenderList(@Valid UserDataListRequestDTO remitAPIReqDto) throws Throwable {
		
		UserDataListResponseDTO genderListRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			genderListRespDTO.setStatus("F");
			genderListRespDTO.setErrorCode("2073");
			genderListRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation :gender-lists : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			genderListRespDTO.setStatus("F");
			genderListRespDTO.setErrorCode("2083");
			genderListRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIReqDto.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == genderListRespDTO.getErrorCode())
		{
			Country cnt = new Country();
			genderListRespDTO = cnt.getGenderList(remitAPIReqDto);	
		}		
		//****************** Process Request ******************************
		
		return Response.status(200).entity(genderListRespDTO).build();
	}
	
	@POST
	@Path("/usr/work-experience-lists")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getWorkExperienceList(@Valid UserDataListRequestDTO remitAPIReqDto) throws Throwable {
		
		UserDataListResponseDTO workExpListRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			workExpListRespDTO.setStatus("F");
			workExpListRespDTO.setErrorCode("2073");
			workExpListRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation :work-experience-lists : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			workExpListRespDTO.setStatus("F");
			workExpListRespDTO.setErrorCode("2083");
			workExpListRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIReqDto.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == workExpListRespDTO.getErrorCode())
		{
			Country cnt = new Country();
			workExpListRespDTO = cnt.getWorkExperienceList(remitAPIReqDto);	
		}		
		//****************** Process Request ******************************
		
		return Response.status(200).entity(workExpListRespDTO).build();
	}
	
		@POST
	@Path("/usr/digital-footprint")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response updateDigitalFootprint(@Valid DigitalFootprintRequestDTO remitRequestDto) throws Throwable{
		
		RemitAPIResponseDTO remitApiRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<DigitalFootprintRequestDTO>> violations = validator.validate(remitRequestDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<DigitalFootprintRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitApiRespDTO.setStatus("F");
			remitApiRespDTO.setErrorCode("2073");
			remitApiRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation updateDigitalFootprint remitAPIReqDto : " + remitRequestDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, remitRequestDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(remitRequestDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing updateDigitalFootprint tranferRequest : " + remitRequestDto, "RemitUserServicesRESTImpl.jsp", "RemitUserServicesRESTImpl", t, Logger.CRITICAL, remitRequestDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitApiRespDTO.setStatus("F");
			remitApiRespDTO.setErrorCode("2083");
			remitApiRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting updateDigitalFootprint tranferRequest : " + remitRequestDto, "RemitUserServicesRESTImpl.jsp", "RemitUserServicesRESTImpl", null, Logger.ERROR, remitRequestDto.getGroupId());
		}
		else
		{
			remitRequestDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitApiRespDTO.getErrorCode())
		{
			User user = new User();
			remitApiRespDTO = user.updateDigitalFootprint(remitRequestDto);
		}		
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitApiRespDTO).build();
	}
		
	@POST
	@Path("/usr/edit-sender-primarydtls")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response editSenderPrimaryDtls(@Valid EditUserProfileRequestDTO requestDto ) throws Throwable{
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<EditUserProfileRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<EditUserProfileRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + requestDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, requestDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, requestDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, requestDto.getGroupId());
		}
		else
		{
			requestDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User usr = new User();
			remitAPIRespDTO = usr.editSenderPrimaryDtls(requestDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/usr/page-flow-tracker")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response pageFlowTracker(@Valid PageFlowTrackerRequestDTO remitAPIReqDto) throws Throwable {
		
		RemitAPIResponseDTO remitApiResDto = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<PageFlowTrackerRequestDTO>> violations = validator.validate(remitAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<PageFlowTrackerRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitApiResDto.setStatus("F");
			remitApiResDto.setErrorCode("2073");
			remitApiResDto.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation : page-flow-tracker : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitApiResDto.setStatus("F");
			remitApiResDto.setErrorCode("2083");
			remitApiResDto.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIReqDto.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitApiResDto.getErrorCode())
		{
			User userObj = new User();
			remitApiResDto = userObj.addPageFlowTrackerData(remitAPIReqDto);	
		}		
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(remitApiResDto).build();
	}
	
	@POST
	@Path("/usr/add-custqr-details")
	@RemitAPIAudit
	@PermitAll
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response addCustQrDetails(@Valid QrCodeDetailsRequestDTO qrCodeDetailsReqDTO) throws Throwable {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<QrCodeDetailsRequestDTO>> violations = validator.validate(qrCodeDetailsReqDTO);
		if (!violations.isEmpty()) { 
			
			String errorMessage = "";
			for (ConstraintViolation<QrCodeDetailsRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation QrCodeDetailsRequestDTO : " + qrCodeDetailsReqDTO + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL,qrCodeDetailsReqDTO.getGroupId().toUpperCase());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}	
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(qrCodeDetailsReqDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + qrCodeDetailsReqDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL,qrCodeDetailsReqDTO.getGroupId().toUpperCase());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + qrCodeDetailsReqDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR,qrCodeDetailsReqDTO.getGroupId().toUpperCase());
		}
		else
		{
			qrCodeDetailsReqDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User usr = new User();
			remitAPIRespDTO = usr.addCustQrDetails(qrCodeDetailsReqDTO);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/mfa/generate-notification-request")
	@RemitAPIAudit
	@PermitAll
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response generateNotificationRequest(@Valid LoginRequestDTO requestDto) throws Throwable {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<LoginRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) { 
			
			String errorMessage = "";
			for (ConstraintViolation<LoginRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
				System.out.println(violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue() + "   ---  " + violation.getMessageTemplate());
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			System.out.println("Inside generateNotificationRequest regAPIReqDto violations");
			Logger.log("2073 Error in Server Side Validation generateNotificationRequest requestDto : " + requestDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL,requestDto.getGroupId().toUpperCase());
			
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
			Logger.log("2081 Error in Processing generateNotificationRequest tranferRequest : " + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL,requestDto.getGroupId().toUpperCase());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting generateNotificationRequest tranferRequest : " + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR,requestDto.getGroupId().toUpperCase());
		}
		else
		{
			requestDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User usr = new User();
			remitAPIRespDTO = usr.generateNotificationRequest(requestDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}	
	
	@POST
	@Path("/mfa/check-notification-status")
	@RemitAPIAudit
	@PermitAll
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response checkNotificationStatus(@Valid LoginRequestDTO requestDto) throws Throwable {
		
		UserDataListResponseDTO remitAPIRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<LoginRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) { 
			
			String errorMessage = "";
			for (ConstraintViolation<LoginRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
				System.out.println(violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue() + "   ---  " + violation.getMessageTemplate());
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			System.out.println("Inside checkNotificationStatus regAPIReqDto violations");
			Logger.log("2073 Error in Server Side Validation checkNotificationStatus requestDto : " + requestDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL,requestDto.getGroupId().toUpperCase());
			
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
			Logger.log("2081 Error in Processing checkNotificationStatus tranferRequest : " + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL,requestDto.getGroupId().toUpperCase());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting checkNotificationStatus tranferRequest : " + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR,requestDto.getGroupId().toUpperCase());
		}
		else
		{
			requestDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User usr = new User();
			remitAPIRespDTO = usr.checkNotificationStatus(requestDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/usr/crn-send-otp")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response crnSendOtp(@Valid SendOtpRequestDTO requestDto ) throws Throwable{
		
		VerificationTokenResponseDTO sendOtpRespDTO = new VerificationTokenResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<SendOtpRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<SendOtpRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			sendOtpRespDTO.setStatus("F");
			sendOtpRespDTO.setErrorCode("2073");
			sendOtpRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation crnSendOtp :" + sendOtpRespDTO + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, requestDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest :" + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, requestDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			sendOtpRespDTO.setStatus("F");
			sendOtpRespDTO.setErrorCode("2083");
			sendOtpRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest crnSendOtp :" + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, requestDto.getGroupId());
		}
		else
		{
			requestDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == sendOtpRespDTO.getErrorCode())
		{
			User usr = new User();
			sendOtpRespDTO = usr.crnSendOtp(requestDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(sendOtpRespDTO).build();	
	}
	
	@POST
	@Path("/usr/get-pincode-details")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getPincodeDetails(@Valid PinCodeMasterRequestDTO remitAPIReqDto) throws Throwable {
		
		PinCodeMasterResponseDTO remitAPIRespDTO = new PinCodeMasterResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto getPincodeDetails : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest getPincodeDetails : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest getPincodeDetails : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIReqDto.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User usr = new User();
			remitAPIRespDTO = usr.getPincodeDetails(remitAPIReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	@POST
	@Path("/usr/get-error-code-map")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getErrorCodeMapDetails(@Valid ErrorDataListRequestDto errorDataListRequestDto) throws Throwable {
		
		//PinCodeMasterResponseDTO remitAPIRespDTO = new PinCodeMasterResponseDTO();		
		ErrorDataListResponseDto errorDataListResponseDto = new ErrorDataListResponseDto();
		
		ProcessingPartner cnt = new ProcessingPartner();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<ErrorDataListRequestDto>> violations = validator.validate(errorDataListRequestDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<ErrorDataListRequestDto> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			errorDataListResponseDto.setStatus("F");
			errorDataListResponseDto.setErrorCode("2073");
			errorDataListResponseDto.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation errorDataListRequestDto getErrorCodeMapDetails  : " + errorDataListRequestDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, errorDataListRequestDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(errorDataListRequestDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in insert of getErrorCodeMapDetails : " + errorDataListRequestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, errorDataListRequestDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			errorDataListResponseDto.setStatus("F");
			errorDataListResponseDto.setErrorCode("2083");
			errorDataListResponseDto.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest getErrorCodeMapDetails : " + errorDataListRequestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, errorDataListRequestDto.getGroupId());
		}
		else
		{
			errorDataListRequestDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == errorDataListResponseDto.getErrorCode())
		{
			errorDataListResponseDto = cnt.getErrorCodeMapList(errorDataListRequestDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(errorDataListResponseDto).build();
	}
	
	@POST
	@Path("/usr/name-matching")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response checkNameMatchig(@Valid EditProfileRequestDTO requestDto) throws Throwable{
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<EditProfileRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<EditProfileRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto checkNameMatchig : " + requestDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, requestDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest checkNameMatchig : " + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, requestDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest checkNameMatchig : " + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, requestDto.getGroupId());
		}
		else
		{
			requestDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User usr = new User();
			remitAPIRespDTO = usr.checkNameMatchig(requestDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/usr/add-user-feedback")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response addFeedback(@Valid FeedbackDataListRequestDto feedbackAPIReqDto) throws Throwable {
		
		FeedbackDataResponseDTO feedbackRespDTO = new FeedbackDataResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(feedbackAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			feedbackRespDTO.setStatus("F");
			feedbackRespDTO.setErrorCode("2073");
			feedbackRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation feedbackAPIReqDto : " + feedbackAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, feedbackAPIReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(feedbackAPIReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + feedbackAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, feedbackAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			feedbackRespDTO.setStatus("F");
			feedbackRespDTO.setErrorCode("2083");
			feedbackRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + feedbackAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, feedbackAPIReqDto.getGroupId());
		}
		else
		{
			feedbackAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == feedbackRespDTO.getErrorCode())
		{
			User vrfs = new User();
			feedbackRespDTO = vrfs.addFeedback(feedbackAPIReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(feedbackRespDTO).build();	
	}
	
	@POST
	@Path("/usr/add-feedback-questionnaire")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response addFeedbackQuestionnaire(@Valid UserFeedbackQuestionnaireRequestDTO feedbackQuestAPIReqDto ) throws Throwable {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(feedbackQuestAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation feedbackQuestAPIReqDto : " + feedbackQuestAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, feedbackQuestAPIReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(feedbackQuestAPIReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + feedbackQuestAPIReqDto, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", t, Logger.CRITICAL, feedbackQuestAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + feedbackQuestAPIReqDto, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.ERROR, feedbackQuestAPIReqDto.getGroupId());
		}
		else
		{
			feedbackQuestAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User vrfs = new User();
			remitAPIRespDTO = vrfs.addFeedbackQuestionnaire(feedbackQuestAPIReqDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	
	@POST
	@Path("/usr/sso-processing-scb")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response ssoProcessingSCB(@Valid SCBIntegrationRequestDTO remitAPIReqDTO) throws Throwable {
		
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<SCBIntegrationRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<SCBIntegrationRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in ssoProcessing Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			
			return null;// Response.status(200).entity(countryListRespDTO).build();
		}
		
		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;
		
		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in Processing resendOTP tranferRequest : " + remitAPIReqDTO, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting ssoProcessing tranferRequest : " + remitAPIReqDTO, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************
		
		// ****************** Process Request ******************************
		
		if (null == remitAPIResDTO.getErrorCode()) {
			User usr = new User();
			remitAPIResDTO = usr.ssoProcessingSCB(remitAPIReqDTO);
		}
		// ****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIResDTO).build();
	}

	@POST
	@Path("usr/get-feedback-flag")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getUserFeedBackFlag1(@Valid UserFeedBackFlagRequestDTO reqDTO ) throws Throwable {
		
		UserFeedBackFlagResponseDTO resDTO = new UserFeedBackFlagResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(reqDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			resDTO.setStatus("F");
			resDTO.setErrorCode("2073");
			resDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + reqDTO + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, reqDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(reqDTO);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + reqDTO, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", t, Logger.CRITICAL, reqDTO.getGroupId());		
		}

		if(insertResult == -1)
		{
			resDTO.setStatus("F");
			resDTO.setErrorCode("2083");
			resDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + reqDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, reqDTO.getGroupId());
		}
		else
		{
			reqDTO.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == resDTO.getErrorCode())
		{
			User usr = new User();
			resDTO = usr.getUserFeedBackFlag1(reqDTO);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(resDTO).build();	
	}
	
	@POST
	@Path("/usr/get_sender_txn_count")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getSenderTxnCount(@Valid UserDataListRequestDTO remitAPIReqDto) throws Throwable {
		
		UserDataListResponseDTO senderTxnRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			senderTxnRespDTO.setStatus("F");
			senderTxnRespDTO.setErrorCode("2073");
			senderTxnRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation : transaction-count : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			senderTxnRespDTO.setStatus("F");
			senderTxnRespDTO.setErrorCode("2083");
			senderTxnRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIReqDto.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == senderTxnRespDTO.getErrorCode())
		{
			User usr = new User();
			senderTxnRespDTO = usr.getSenderTxnCount(remitAPIReqDto);	
		}		
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(senderTxnRespDTO).build();
	}
	
	@POST
	@Path("/usr/corridor-txn-limit")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response checkCorridorTxnLimit(@Valid ExchangeRateRequestDTO requestDto) throws Throwable{
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<ExchangeRateRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<ExchangeRateRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto checkCorridorTxnLimit : " + requestDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, requestDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest checkCorridorTxnLimit : " + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, requestDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest checkCorridorTxnLimit : " + requestDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, requestDto.getGroupId());
		}
		else
		{
			requestDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User usr = new User();
			remitAPIRespDTO = usr.checkCorridorTxnLimit(requestDto);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIRespDTO).build();	
	}
	@POST
	@Path("/usr/onboardingSSO")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response onboardingSSOSignup(@Valid OnboardingSSORequestDTO regAPIReqDto, @Context HttpServletRequest request) throws Throwable {
		
		OnboardingSSOResponseDTO remitAPIRespDTO = new OnboardingSSOResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(regAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + regAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, regAPIReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(regAPIReqDto);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + regAPIReqDto, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", t, Logger.CRITICAL, regAPIReqDto.getGroupId());
		}
		if(insertResult == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + regAPIReqDto, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.ERROR,regAPIReqDto.getGroupId().toUpperCase());
		}
		else
		{
			regAPIReqDto.setRemitRequestId("" +insertResult);
		}
		
		Map<String, String> result = new HashMap<>();

		Enumeration<String> headerNames = request.getHeaderNames();
		while (headerNames.hasMoreElements()) {
			String key = (String) headerNames.nextElement();
			String value = request.getHeader(key);
			result.put(key, value);
		}

		//Logger.log(result.toString(), "RemitUserServicesRESTImpl.java", "HeaderName", null, Logger.WARNING);
		
		String ip = request.getHeader("x-forwarded-for") == null ? "" : request.getHeader("x-forwarded-for");  
		String sec = request.getHeader("sec-ch-ua")  == null ? "" : request.getHeader("sec-ch-ua");  
		
		//Logger.log("ip :"+ip +": sec :"+sec, "RemitUserServicesRESTImpl.java", "HeaderName", null, Logger.WARNING);
		
		if(ip != null && !"".equals(ip))
		{
			ip = ip.split(",")[0];
		}
		
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		if(ip !=null && !ip.isEmpty())  
			regAPIReqDto.setIpAddress(ip);
		
		if(null == remitAPIRespDTO.getErrorCode())
		{
			User usr = new User();
			remitAPIRespDTO = usr.onboardingSSOSignup(regAPIReqDto);	
		}
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(remitAPIRespDTO).build();
	}
	
	@POST
	@Path("/usr/corporate-lists")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getCorporateList(@Valid UserDataListRequestDTO remitAPIReqDto) throws Throwable {
		
		UserDataListResponseDTO corpRespDTO = new UserDataListResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			corpRespDTO.setStatus("F");
			corpRespDTO.setErrorCode("2073");
			corpRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation : CorporateList : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			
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
			Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			corpRespDTO.setStatus("F");
			corpRespDTO.setErrorCode("2083");
			corpRespDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIReqDto.getGroupId());
		}
		else
		{
			remitAPIReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == corpRespDTO.getErrorCode())
		{
			Country cnt = new Country();
			corpRespDTO = cnt.getCorporate(remitAPIReqDto);	
		}		
		//****************** Process Request ******************************
				
		return Response.status(200).entity(corpRespDTO).build();
	}

	@POST
	@Path("usr/update-user-migrated-flag")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response modifyUserMigCustomerFlag(@Valid ReferralExtraDocRequestDTO refReqDTO) throws Throwable{	
	
		RemitAPIResponseDTO remitAPIResponseDTO = new RemitAPIResponseDTO();
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(refReqDTO);
		if (!violations.isEmpty()) { 
			
			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIResponseDTO.setStatus("F");
			remitAPIResponseDTO.setErrorCode("2073");
			remitAPIResponseDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + refReqDTO + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL,refReqDTO.getGroupId().toUpperCase());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}	
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;
		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(refReqDTO);
			Logger.log(" inserting tranferRequest insertResult: " + insertResult, "RemitUserServicesRESTImpl.java", "MigFlagLog", null, Logger.ERROR,refReqDTO.getGroupId().toUpperCase());
	
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + refReqDTO, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", t, Logger.CRITICAL,refReqDTO.getGroupId().toUpperCase());		
		}
	
		if(insertResult == -1)
		{
			remitAPIResponseDTO.setStatus("F");
			remitAPIResponseDTO.setErrorCode("2083");
			remitAPIResponseDTO.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + refReqDTO, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.ERROR,refReqDTO.getGroupId().toUpperCase());
		}
		else
		{
			refReqDTO.setRemitRequestId("" +insertResult);
			Logger.log("tranferRequest setRemitRequestId: " + refReqDTO.getRemitRequestId(), "RemitUserServicesRESTImpl.java", "MigFlagLog", null, Logger.ERROR,refReqDTO.getGroupId().toUpperCase());
	
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == remitAPIResponseDTO.getErrorCode())
		{
			Logger.log("inside if block modifyUserMigCustomerFlag ", "RemitUserServicesRESTImpl.java", "MigFlagLog", null, Logger.ERROR,refReqDTO.getGroupId().toUpperCase());
			User usr = new User();
			remitAPIResponseDTO = usr.modifyUserMigCustomerFlag(refReqDTO);	
		}
		//****************** Process Request ******************************
		
		return Response.status(200).entity(remitAPIResponseDTO).build();	
	}
	
	 	@POST
		@Path("usr/store-relationshipmanager-details")
		@RemitAPIAudit
		@Consumes(MediaType.APPLICATION_JSON)
		@Produces(MediaType.APPLICATION_JSON)
	    @PermitAll  
		public Response addRelationshipManagerDetails(@Valid RelationshipManagerDetailsReqDTO reqDTO, @Context HttpServletRequest request) throws Throwable {
			
			System.out.println("Inside usr/store-relationshipmanager-details :" + reqDTO);
			RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
			
			ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
			Validator validator = factory.getValidator();
			Set<ConstraintViolation<RelationshipManagerDetailsReqDTO>> violations = validator.validate(reqDTO);
			if (!violations.isEmpty()) { 
				
				String errorMessage = "";
				for (ConstraintViolation<RelationshipManagerDetailsReqDTO> violation : violations) {
					
					errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
					System.out.println(violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue() + "   ---  " + violation.getMessageTemplate());
				}
				
				remitAPIRespDTO.setStatus("F");
				remitAPIRespDTO.setErrorCode("2073");
				remitAPIRespDTO.setErrorMessage(errorMessage);
				
				System.out.println("Inside modifyFavourite regAPIReqDto violations");
				Logger.log("2073 Error in Server Side Validation RelationshipManagerDetailsReqDTO : " + reqDTO + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "siteValidation", null, Logger.CRITICAL,reqDTO.getGroupId().toUpperCase());
				
				return null;//Response.status(200).entity(countryListRespDTO).build();
			}	
			
			String ip = request.getHeader("x-forwarded-for") == null ? "" : request.getHeader("x-forwarded-for");
			
			if(ip != null && !"".equals(ip))
			{
				ip = ip.split(",")[0];
			}
			
			
			if(ip !=null && !ip.isEmpty())  
				reqDTO.setIpAddress(ip);
			
			//****************** Store Data in Request Table ******************
			APIAuditManager apiAuditManager = new APIAuditManager();
			int insertResult = -1;			

			try
			{	
				insertResult = apiAuditManager.insertTransferRequestData(reqDTO);
			}
			catch(Throwable t)
			{				
				insertResult = -1;
				Logger.log("2081 Error in Processing tranferRequest : " + reqDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL,reqDTO.getGroupId().toUpperCase());		
			}

			if(insertResult == -1)
			{
				remitAPIRespDTO.setStatus("F");
				remitAPIRespDTO.setErrorCode("2083");
				remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
				Logger.log("2083 Error in inserting tranferRequest : " + reqDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR,reqDTO.getGroupId().toUpperCase());
			}
			else
			{
				reqDTO.setRemitRequestId("" +insertResult);
			}
			//****************** Store Data in Request Table ******************
			
			//****************** Process Request ******************************
			
			if(null == remitAPIRespDTO.getErrorCode())
			{
				User usr = new User();
				remitAPIRespDTO = usr.addRelationshipManagerDetails(reqDTO);	
			}
			//****************** Process Request ******************************
			
			return Response.status(200).entity(remitAPIRespDTO).build();	
		}
	 
	 	@POST
		@Path("/usr/auto-registration")
		@PermitAll
		@RemitAPIAudit
		@Consumes(MediaType.APPLICATION_JSON)
		@Produces(MediaType.APPLICATION_JSON)
		public Response autoRegistration(@Valid AutoRegistrationDTO regAPIReqDto, @Context HttpServletRequest request) throws Throwable {
			
			RegistrationResponseDTO remitAPIRespDTO = new RegistrationResponseDTO();		
			
			ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
			Validator validator = factory.getValidator();
			Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(regAPIReqDto);
			if (!violations.isEmpty()) {
				
				String errorMessage = "";
				for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
					
					errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
				}
				
				remitAPIRespDTO.setStatus("F");
				remitAPIRespDTO.setErrorCode("2073");
				remitAPIRespDTO.setErrorMessage(errorMessage);
				
				Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + regAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, regAPIReqDto.getGroupId());
				
				return null;//Response.status(200).entity(countryListRespDTO).build();
			}				
			
			//****************** Store Data in Request Table ******************
			APIAuditManager apiAuditManager = new APIAuditManager();
			int insertResult = -1;			

			try
			{	
				insertResult = apiAuditManager.insertTransferRequestData(regAPIReqDto);
			}
			catch(Throwable t)
			{				
				insertResult = -1;
				Logger.log("2081 Error in Processing tranferRequest : " + regAPIReqDto, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", t, Logger.CRITICAL, regAPIReqDto.getGroupId());
			}
			if(insertResult == -1)
			{
				remitAPIRespDTO.setStatus("F");
				remitAPIRespDTO.setErrorCode("2083");
				remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
				Logger.log("2083 Error in inserting tranferRequest : " + regAPIReqDto, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.ERROR,regAPIReqDto.getGroupId().toUpperCase());
			}
			else
			{
				regAPIReqDto.setRemitRequestId("" +insertResult);
			}
			
			Map<String, String> result = new HashMap<>();

			Enumeration<String> headerNames = request.getHeaderNames();
			while (headerNames.hasMoreElements()) {
				String key = (String) headerNames.nextElement();
				String value = request.getHeader(key);
				result.put(key, value);
			}

			//Logger.log(result.toString(), "RemitUserServicesRESTImpl.java", "HeaderName", null, Logger.WARNING);
			
			String ip = request.getHeader("x-forwarded-for") == null ? "" : request.getHeader("x-forwarded-for");  
			String sec = request.getHeader("sec-ch-ua")  == null ? "" : request.getHeader("sec-ch-ua");  
			
			//Logger.log("ip :"+ip +": sec :"+sec, "RemitUserServicesRESTImpl.java", "HeaderName", null, Logger.WARNING);
			
			if(ip != null && !"".equals(ip))
			{
				ip = ip.split(",")[0];
			}
			
			//****************** Store Data in Request Table ******************
			
			//****************** Process Request ******************************
			if(ip !=null && !ip.isEmpty())  
				regAPIReqDto.setIpAddress(ip);
			
			if(null == remitAPIRespDTO.getErrorCode())
			{
				User usr = new User();
				remitAPIRespDTO = usr.autoRegistration(regAPIReqDto);	
			}
			//****************** Process Request ******************************
			
			
			return Response.status(200).entity(remitAPIRespDTO).build();
		}
	 
	 	@POST
		@Path("usr/add-feedback-skip-flag")
		@RemitAPIAudit
		@Consumes(MediaType.APPLICATION_JSON)
		@Produces(MediaType.APPLICATION_JSON)
		public Response addUserFeedBackSkipFlag(@Valid UserFeedBackFlagRequestDTO reqDTO ) throws Throwable {
			
			UserFeedBackFlagResponseDTO resDTO = new UserFeedBackFlagResponseDTO();		
			
			ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
			Validator validator = factory.getValidator();
			Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(reqDTO);
			if (!violations.isEmpty()) {
				
				String errorMessage = "";
				for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
					
					errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
				}
				
				resDTO.setStatus("F");
				resDTO.setErrorCode("2073");
				resDTO.setErrorMessage(errorMessage);
				
				Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + reqDTO + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, reqDTO.getGroupId());
				
				return null;//Response.status(200).entity(countryListRespDTO).build();
			}				
			
			//****************** Store Data in Request Table ******************
			APIAuditManager apiAuditManager = new APIAuditManager();
			int insertResult = -1;			

			try
			{	
				insertResult = apiAuditManager.insertTransferRequestData(reqDTO);
			}
			catch(Throwable t)
			{				
				insertResult = -1;
				Logger.log("2081 Error in Processing tranferRequest : " + reqDTO, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", t, Logger.CRITICAL, reqDTO.getGroupId());		
			}

			if(insertResult == -1)
			{
				resDTO.setStatus("F");
				resDTO.setErrorCode("2083");
				resDTO.setErrorMessage("Logging request information Fail");		
				Logger.log("2083 Error in inserting tranferRequest : " + reqDTO, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, reqDTO.getGroupId());
			}
			else
			{
				reqDTO.setRemitRequestId("" +insertResult);
			}
			//****************** Store Data in Request Table ******************
			
			//****************** Process Request ******************************
			
			if(null == resDTO.getErrorCode())
			{
				User usr = new User();
				resDTO = usr.addUserFeedBackSkipFlag(reqDTO);	
			}
			//****************** Process Request ******************************
			
			return Response.status(200).entity(resDTO).build();	
		}
	 	
	 	 @POST
			@Path("usr/marketing-consent")
			@RemitAPIAudit
			@Consumes(MediaType.APPLICATION_JSON)
			@Produces(MediaType.APPLICATION_JSON)
			public Response addConsentSubmitDetails(@Valid ConsentRequestDTO reqDTO) throws Throwable {
				
				System.out.println("Inside usr/marketing-consent :" + reqDTO);
				RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
				
				ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
				Validator validator = factory.getValidator();
				Set<ConstraintViolation<ConsentRequestDTO>> violations = validator.validate(reqDTO);
				if (!violations.isEmpty()) { 
					
					String errorMessage = "";
					for (ConstraintViolation<ConsentRequestDTO> violation : violations) {
						
						errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
						System.out.println(violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue() + "   ---  " + violation.getMessageTemplate());
					}
					
					remitAPIRespDTO.setStatus("F");
					remitAPIRespDTO.setErrorCode("2073");
					remitAPIRespDTO.setErrorMessage(errorMessage);
					
					System.out.println("Inside marketing-consent ConsentRequestDTO violations");
					Logger.log("2073 Error in Server Side Validation ConsentRequestDTO : " + reqDTO + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "siteValidation", null, Logger.CRITICAL,reqDTO.getGroupId().toUpperCase());
					
					return null;//Response.status(200).entity(countryListRespDTO).build();
				}	
				
				//****************** Store Data in Request Table ******************
				APIAuditManager apiAuditManager = new APIAuditManager();
				int insertResult = -1;			

				try
				{	
					insertResult = apiAuditManager.insertTransferRequestData(reqDTO);
				}
				catch(Throwable t)
				{				
					insertResult = -1;
					Logger.log("2081 Error in Processing tranferRequest : " + reqDTO, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", t, Logger.CRITICAL,reqDTO.getGroupId().toUpperCase());		
				}

				if(insertResult == -1)
				{
					remitAPIRespDTO.setStatus("F");
					remitAPIRespDTO.setErrorCode("2083");
					remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
					Logger.log("2083 Error in inserting tranferRequest : " + reqDTO, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.ERROR,reqDTO.getGroupId().toUpperCase());
				}
				else
				{
					reqDTO.setRemitRequestId("" +insertResult);
				}
				//****************** Store Data in Request Table ******************
				
				//****************** Process Request ******************************
				
				if(null == remitAPIRespDTO.getErrorCode())
				{
					User usr = new User();
					remitAPIRespDTO = usr.addConsentSubmitDetails(reqDTO);	
				}
				//****************** Process Request ******************************
				
				return Response.status(200).entity(remitAPIRespDTO).build();	
			}
	 	 
	 	 
	 	@POST
		@Path("/usr/empl-occupation-bankList")
		@PermitAll
		@RemitAPIAudit
		@Consumes(MediaType.APPLICATION_JSON)
		@Produces(MediaType.APPLICATION_JSON)
		public Response getEmplBankOccList(@Valid EmpOccupationListReqDTO remitAPIReqDto) throws Throwable {
			
	 		EmpOccupationListResDTO senderTxnRespDTO = new EmpOccupationListResDTO();		
			
			ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
			Validator validator = factory.getValidator();
			Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIReqDto);
			if (!violations.isEmpty()) {
				
				String errorMessage = "";
				for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
					
					errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
				}
				
				senderTxnRespDTO.setStatus("F");
				senderTxnRespDTO.setErrorCode("2073");
				senderTxnRespDTO.setErrorMessage(errorMessage);
				
				Logger.log("2073 Error in Server Side Validation : getEmplBankOccList : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, remitAPIReqDto.getGroupId());
				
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
				Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());		
			}

			if(insertResult == -1)
			{
				senderTxnRespDTO.setStatus("F");
				senderTxnRespDTO.setErrorCode("2083");
				senderTxnRespDTO.setErrorMessage("Logging request information Fail");		
				Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIReqDto.getGroupId());
			}
			else
			{
				remitAPIReqDto.setRemitRequestId("" +insertResult);
			}
			//****************** Store Data in Request Table ******************
			
			//****************** Process Request ******************************
			
			if(null == senderTxnRespDTO.getErrorCode())
			{
				User usr = new User();
				senderTxnRespDTO = usr.getEmplBankOccList(remitAPIReqDto);	
			}		
			//****************** Process Request ******************************
			
			return Response.status(200).entity(senderTxnRespDTO).build();
		}
	 	
	 	@POST
		@Path("/usr/reqmoney-count")
		@RemitAPIAudit
		@Consumes(MediaType.APPLICATION_JSON)
		@Produces(MediaType.APPLICATION_JSON)
		public Response getReqMoneyTransactionCount(@Valid ReqMoneyTransactionRequestDTO remitAPIReqDto) throws Throwable {
			
	 		ReqMoneyTransactionResponseDTO reMoneyTxnRespDTO = new ReqMoneyTransactionResponseDTO();		
			
			ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
			Validator validator = factory.getValidator();
			Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIReqDto);
			if (!violations.isEmpty()) {
				
				String errorMessage = "";
				for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
					
					errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
				}
				
				reMoneyTxnRespDTO.setStatus("F");
				reMoneyTxnRespDTO.setErrorCode("2073");
				reMoneyTxnRespDTO.setErrorMessage(errorMessage);
				
				Logger.log("2073 Error in Server Side Validation : getReqMoneyTransactionCount : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, remitAPIReqDto.getGroupId());
				
				return null;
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
				Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());		
			}

			if(insertResult == -1)
			{
				reMoneyTxnRespDTO.setStatus("F");
				reMoneyTxnRespDTO.setErrorCode("2083");
				reMoneyTxnRespDTO.setErrorMessage("Logging request information Fail");		
				Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIReqDto.getGroupId());
			}
			else
			{
				remitAPIReqDto.setRemitRequestId("" +insertResult);
			}
			//****************** Store Data in Request Table ******************
			
			//****************** Process Request ******************************
			
			if(null == reMoneyTxnRespDTO.getErrorCode())
			{
				User usr = new User();
				reMoneyTxnRespDTO = usr.getReqMoneyTransactionCount(remitAPIReqDto);	
			}		
			//****************** Process Request ******************************
			
			return Response.status(200).entity(reMoneyTxnRespDTO).build();
		}
	 	
	 	@POST
		@Path("/usr/add-company-client")
		@RemitAPIAudit
		@Consumes(MediaType.APPLICATION_JSON)
		@Produces(MediaType.APPLICATION_JSON)
		public Response addCompanyClient(@Valid AddCompanySSORequestDTO regAPIReqDto) throws Throwable {

			AddCompanySsoResponseDTO remitAPIRespDTO = new AddCompanySsoResponseDTO();		
			
			ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
			Validator validator = factory.getValidator();
			Set<ConstraintViolation<AddCompanySSORequestDTO>> violations = validator.validate(regAPIReqDto);
			if (!violations.isEmpty()) {
				
				String errorMessage = "";
				for (ConstraintViolation<AddCompanySSORequestDTO> violation : violations) {
					
					errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
				}
				
				remitAPIRespDTO.setStatus("F");
				remitAPIRespDTO.setErrorCode("2073");
				remitAPIRespDTO.setErrorMessage(errorMessage);
				
				Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + regAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, regAPIReqDto.getGroupId());
				
				return null;//Response.status(200).entity(countryListRespDTO).build();
			}				
			
			//****************** Store Data in Request Table ******************
			APIAuditManager apiAuditManager = new APIAuditManager();
			int insertResult = -1;			

			try
			{	
				insertResult = apiAuditManager.insertTransferRequestData(regAPIReqDto);
			}
			catch(Throwable t)
			{				
				insertResult = -1;
				Logger.log("2081 Error in Processing tranferRequest : " + regAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, regAPIReqDto.getGroupId());
			}
			if(insertResult == -1)
			{
				remitAPIRespDTO.setStatus("F");
				remitAPIRespDTO.setErrorCode("2083");
				remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
				Logger.log("2083 Error in inserting tranferRequest : " + regAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR,regAPIReqDto.getGroupId().toUpperCase());
			}
			else
			{
				regAPIReqDto.setRemitRequestId("" +insertResult);
			}
			//****************** Store Data in Request Table ******************
			
			//****************** Process Request ******************************
			
			if(null == remitAPIRespDTO.getErrorCode())
			{
				User usr = new User();
				remitAPIRespDTO = usr.addCompanyClient(regAPIReqDto);	
			}
			//****************** Process Request ******************************
			
			return Response.status(200).entity(remitAPIRespDTO).build();
		
	 	}
	 	
	 	@POST
		@Path("/usr/get-company-client-list")
		@RemitAPIAudit
		@Consumes(MediaType.APPLICATION_JSON)
		@Produces(MediaType.APPLICATION_JSON)
		public Response getCompanyClientList(@Valid GetCompanyClietListRequestDTO remitAPIReqDto) throws Throwable {
			
	 		GetCompanyClietListResponseDTO getCompanyClietListResponseDTO = new GetCompanyClietListResponseDTO();		
			
			ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
			Validator validator = factory.getValidator();
			Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIReqDto);
			if (!violations.isEmpty()) {
				
				String errorMessage = "";
				for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
					
					errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
				}
				
				getCompanyClietListResponseDTO.setStatus("F");
				getCompanyClietListResponseDTO.setErrorCode("2073");
				getCompanyClietListResponseDTO.setErrorMessage(errorMessage);
				
				Logger.log("2073 Error in Server Side Validation : getCompanyClientList : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, remitAPIReqDto.getGroupId());
				
				return null;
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
				Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());		
			}

			if(insertResult == -1)
			{
				getCompanyClietListResponseDTO.setStatus("F");
				getCompanyClietListResponseDTO.setErrorCode("2083");
				getCompanyClietListResponseDTO.setErrorMessage("Logging request information Fail");		
				Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIReqDto.getGroupId());
			}
			else
			{
				remitAPIReqDto.setRemitRequestId("" +insertResult);
			}
			//****************** Store Data in Request Table ******************
			
			//****************** Process Request ******************************
			
			if(null == getCompanyClietListResponseDTO.getErrorCode())
			{
				User usr = new User();
				getCompanyClietListResponseDTO = usr.getCompanyClientList(remitAPIReqDto);	
			}		
			//****************** Process Request ******************************
			
			return Response.status(200).entity(getCompanyClietListResponseDTO).build();
		}
	 	
	 	@POST
		@Path("/usr/get-company-client-info")
		@RemitAPIAudit
		@Consumes(MediaType.APPLICATION_JSON)
		@Produces(MediaType.APPLICATION_JSON)
		public Response getCompanyClientInfo(@Valid GetCompanyClientInfoRequestDTO remitAPIReqDto) throws Throwable {
			
	 		GetCompanyClientInfoResponseDTO getCompanyClientInfoResponseDTO = new GetCompanyClientInfoResponseDTO();		
			
			ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
			Validator validator = factory.getValidator();
			Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIReqDto);
			if (!violations.isEmpty()) {
				
				String errorMessage = "";
				for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
					
					errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
				}
				
				getCompanyClientInfoResponseDTO.setStatus("F");
				getCompanyClientInfoResponseDTO.setErrorCode("2073");
				getCompanyClientInfoResponseDTO.setErrorMessage(errorMessage);
				
				Logger.log("2073 Error in Server Side Validation : getCompanyClientList : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, remitAPIReqDto.getGroupId());
				
				return null;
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
				Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());		
			}

			if(insertResult == -1)
			{
				getCompanyClientInfoResponseDTO.setStatus("F");
				getCompanyClientInfoResponseDTO.setErrorCode("2083");
				getCompanyClientInfoResponseDTO.setErrorMessage("Logging request information Fail");		
				Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIReqDto.getGroupId());
			}
			else
			{
				remitAPIReqDto.setRemitRequestId("" +insertResult);
			}
			//****************** Store Data in Request Table ******************
			
			//****************** Process Request ******************************
			
			if(null == getCompanyClientInfoResponseDTO.getErrorCode())
			{
				User usr = new User();
				getCompanyClientInfoResponseDTO = usr.getCompanyClientInfo(remitAPIReqDto);	
			}		
			//****************** Process Request ******************************
			
			return Response.status(200).entity(getCompanyClientInfoResponseDTO).build();
		}
	 	
	 	@POST
		@Path("/usr/modify-company-client")
		@RemitAPIAudit
		@Consumes(MediaType.APPLICATION_JSON)
		@Produces(MediaType.APPLICATION_JSON)
		public Response modifyCompanyClient(@Valid ModifyCompanySSORequestDTO regAPIReqDto) throws Throwable {

	 		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
			
			ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
			Validator validator = factory.getValidator();
			Set<ConstraintViolation<ModifyCompanySSORequestDTO>> violations = validator.validate(regAPIReqDto);
			if (!violations.isEmpty()) {
				
				String errorMessage = "";
				for (ConstraintViolation<ModifyCompanySSORequestDTO> violation : violations) {
					
					errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
				}
				
				remitAPIRespDTO.setStatus("F");
				remitAPIRespDTO.setErrorCode("2073");
				remitAPIRespDTO.setErrorMessage(errorMessage);
				
				Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + regAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, regAPIReqDto.getGroupId());
				
				return null;//Response.status(200).entity(countryListRespDTO).build();
			}				
			
			//****************** Store Data in Request Table ******************
			APIAuditManager apiAuditManager = new APIAuditManager();
			int insertResult = -1;			

			try
			{	
				insertResult = apiAuditManager.insertTransferRequestData(regAPIReqDto);
			}
			catch(Throwable t)
			{				
				insertResult = -1;
				Logger.log("2081 Error in Processing tranferRequest : " + regAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, regAPIReqDto.getGroupId());
			}
			if(insertResult == -1)
			{
				remitAPIRespDTO.setStatus("F");
				remitAPIRespDTO.setErrorCode("2083");
				remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
				Logger.log("2083 Error in inserting tranferRequest : " + regAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR,regAPIReqDto.getGroupId().toUpperCase());
			}
			else
			{
				regAPIReqDto.setRemitRequestId("" +insertResult);
			}
			//****************** Store Data in Request Table ******************
			
			//****************** Process Request ******************************
			
			if(null == remitAPIRespDTO.getErrorCode())
			{
				User usr = new User();
				remitAPIRespDTO = usr.modifyCompanyClient(regAPIReqDto);	
			}
			//****************** Process Request ******************************
			
			return Response.status(200).entity(remitAPIRespDTO).build();		
	 	}
		
		@POST
		@Path("/usr/delete-company-client")
		@RemitAPIAudit
		@Consumes(MediaType.APPLICATION_JSON)
		@Produces(MediaType.APPLICATION_JSON)
		public Response deleteCompanyClient(@Valid DeleteCompanyClientRequestDTO deleteCompanyClientRequestDto ) throws Throwable{
			
			RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();
			
			ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
			Validator validator = factory.getValidator();
			Set<ConstraintViolation<DeleteCompanyClientRequestDTO>> violations = validator.validate(deleteCompanyClientRequestDto);
			
			if(!violations.isEmpty())
			{
				String errorMessage = "";
				for (ConstraintViolation<DeleteCompanyClientRequestDTO> violation : violations) {
				
					errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
				}
				
				remitAPIRespDTO.setStatus("F");
				remitAPIRespDTO.setErrorCode("2073");
				remitAPIRespDTO.setErrorMessage(errorMessage);
				
				Logger.log("2073 Error in Company Client Server Side Validation deleteCompanyClientRequestDto : " + deleteCompanyClientRequestDto + "\n errorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, deleteCompanyClientRequestDto.getGroupId());
				
				return null;//Response.status(200).entity(countryListRespDTO).build();
			}
			
			//****************** Store Data in Request Table ******************
			APIAuditManager apiAuditManager = new APIAuditManager();
			int insertResult = -1;

			try
			{
				insertResult = apiAuditManager.insertTransferRequestData(deleteCompanyClientRequestDto);
			}
			catch(Throwable t)
			{
				insertResult = -1;
				Logger.log("2081 Error in Processing tranferRequest : " + deleteCompanyClientRequestDto, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", t, Logger.CRITICAL, deleteCompanyClientRequestDto.getGroupId());
			}

			if(insertResult == -1)
			{
				remitAPIRespDTO.setStatus("F");
				remitAPIRespDTO.setErrorCode("2083");
				remitAPIRespDTO.setErrorMessage("Logging request information Fail");
				Logger.log("2083 Error in inserting Account Request : " + deleteCompanyClientRequestDto, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.ERROR, deleteCompanyClientRequestDto.getGroupId());
			}
			else
			{
				deleteCompanyClientRequestDto.setRemitRequestId("" +insertResult);
			}
			//****************** Store Data in Request Table ******************
			
			//****************** Process Request ******************************
			
			if(null == remitAPIRespDTO.getErrorCode())
			{
				User user = new User();
				remitAPIRespDTO = user.deleteCompanyClient(deleteCompanyClientRequestDto);
			}
			//****************** Process Request ******************************
			
			return Response.status(200).entity(remitAPIRespDTO).build();
		}
	 	
		@POST
		@Path("/usr/get-receiver-field-details")
		@PermitAll
		@RemitAPIAudit
		@Consumes(MediaType.APPLICATION_JSON)
		@Produces(MediaType.APPLICATION_JSON)
		public Response getReceiverFieldDetails(@Valid StateRequestDTO stateAPIReqDto ) throws Throwable
		{
			
			UserDataListResponseDTO remitAPIRespDTO = new UserDataListResponseDTO();		
			
			ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
			Validator validator = factory.getValidator();
			Set<ConstraintViolation<StateRequestDTO>> violations = validator.validate(stateAPIReqDto);
			if (!violations.isEmpty()) {
				
				String errorMessage = "";
				for (ConstraintViolation<StateRequestDTO> violation : violations) {
					
					errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
				}
				
				remitAPIRespDTO.setStatus("F");
				remitAPIRespDTO.setErrorCode("2073");
				remitAPIRespDTO.setErrorMessage(errorMessage);
				
				Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + stateAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, stateAPIReqDto.getGroupId());
				
				return null;//Response.status(200).entity(countryListRespDTO).build();
			}				
			
			//****************** Store Data in Request Table ******************
			APIAuditManager apiAuditManager = new APIAuditManager();
			int insertResult = -1;			

			try
			{	
				insertResult = apiAuditManager.insertTransferRequestData(stateAPIReqDto);
			}
			catch(Throwable t)
			{				
				insertResult = -1;
				Logger.log("2081 Error in Processing tranferRequest : " + stateAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, stateAPIReqDto.getGroupId());		
			}

			if(insertResult == -1)
			{
				remitAPIRespDTO.setStatus("F");
				remitAPIRespDTO.setErrorCode("2083");
				remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
				Logger.log("2083 Error in inserting tranferRequest : " + stateAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, stateAPIReqDto.getGroupId());
			}
			else
			{
				stateAPIReqDto.setRemitRequestId("" +insertResult);
			}
			//****************** Store Data in Request Table ******************
			
			//****************** Process Request ******************************
			
			if(null == remitAPIRespDTO.getErrorCode())
			{
				Country cnt = new Country();
				remitAPIRespDTO = cnt.getReceiverFieldDetails(stateAPIReqDto);	
			}
			//****************** Process Request ******************************
			
			return Response.status(200).entity(remitAPIRespDTO).build();	
		}
		
		@POST
		@Path("/usr/get-company-data-details")
		@RemitAPIAudit
		@Consumes(MediaType.APPLICATION_JSON)
		@Produces(MediaType.APPLICATION_JSON)
		public Response getCompanyDataDetails(@Valid RemitAPIRequestDTO remitAPIReqDto ) throws Throwable{
			
			CompanyDataResponseDTO sendDataRespDTO = new CompanyDataResponseDTO();		
			
			ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
			Validator validator = factory.getValidator();
			Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIReqDto);
			if (!violations.isEmpty()) {
				
				String errorMessage = "";
				for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {
					
					errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
				}
				
				sendDataRespDTO.setStatus("F");
				sendDataRespDTO.setErrorCode("2073");
				sendDataRespDTO.setErrorMessage(errorMessage);
				
				Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + remitAPIReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDto.getGroupId());
				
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
				Logger.log("2081 Error in Processing tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());		
			}

			if(insertResult == -1)
			{
				sendDataRespDTO.setStatus("F");
				sendDataRespDTO.setErrorCode("2083");
				sendDataRespDTO.setErrorMessage("Logging request information Fail");		
				Logger.log("2083 Error in inserting tranferRequest : " + remitAPIReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIReqDto.getGroupId());
			}
			else
			{
				remitAPIReqDto.setRemitRequestId("" +insertResult);
			}
			//****************** Store Data in Request Table ******************
			
			//****************** Process Request ******************************
			
			if(null == sendDataRespDTO.getErrorCode())
			{
				User usr = new User();
				sendDataRespDTO = usr.getCompanyDataDetails(remitAPIReqDto);	
			}
			//****************** Process Request ******************************
			
			return Response.status(200).entity(sendDataRespDTO).build();	
		}
	
		@POST
		@Path("/usr/customer-session-start")
		@PermitAll
		@RemitAPIAudit
		@Consumes(MediaType.APPLICATION_JSON)
		@Produces(MediaType.APPLICATION_JSON)
		public Response custSessionStart(@Valid CustSessionStartReqDTO remitAPIReqDTO) throws Throwable {

			RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();

			ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
			Validator validator = factory.getValidator();
			Set<ConstraintViolation<CustSessionStartReqDTO>> violations = validator.validate(remitAPIReqDTO);
			if (!violations.isEmpty()) {

				String errorMessage = "";
				for (ConstraintViolation<CustSessionStartReqDTO> violation : violations) {

					errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
				}

				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorCode("2073");
				remitAPIResDTO.setErrorMessage(errorMessage);

				Logger.log("2073 Error in custSessionStart Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

				return null;// Response.status(200).entity(countryListRespDTO).build();
			}

			// ****************** Store Data in Request Table ******************
			APIAuditManager apiAuditManager = new APIAuditManager();
			int insertResult = -1;

			try {
				insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
			} catch (Throwable t) {
				insertResult = -1;
				Logger.log("2081 Error in Processing custSessionStart Request : " + remitAPIReqDTO, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			}

			if (insertResult == -1) {
				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorCode("2083");
				remitAPIResDTO.setErrorMessage("Logging request information Fail");
				Logger.log("2083 Error in inserting custSessionStart Request : " + remitAPIReqDTO, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
			} else {
				remitAPIReqDTO.setRemitRequestId("" + insertResult);
			}
			// ****************** Store Data in Request Table ******************

			// ****************** Process Request ******************************

			if (null == remitAPIResDTO.getErrorCode()) {
				User user = new User();
				remitAPIResDTO = user.custSessionStart(remitAPIReqDTO);
			}
			// ****************** Process Request ******************************

			return Response.status(200).entity(remitAPIResDTO).build();
		}		
		
		@POST
		@Path("/usr/customer-session-end")
		@PermitAll
		@RemitAPIAudit
		@Consumes(MediaType.APPLICATION_JSON)
		@Produces(MediaType.APPLICATION_JSON)
		public Response custSessionEnd(@Valid CustSessionEndReqDTO remitAPIReqDTO) throws Throwable {

			RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();

			ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
			Validator validator = factory.getValidator();
			Set<ConstraintViolation<CustSessionEndReqDTO>> violations = validator.validate(remitAPIReqDTO);
			if (!violations.isEmpty()) {

				String errorMessage = "";
				for (ConstraintViolation<CustSessionEndReqDTO> violation : violations) {

					errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
				}

				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorCode("2073");
				remitAPIResDTO.setErrorMessage(errorMessage);

				Logger.log("2073 Error in custSessionEnd Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

				return null;// Response.status(200).entity(countryListRespDTO).build();
			}

			// ****************** Store Data in Request Table ******************
			APIAuditManager apiAuditManager = new APIAuditManager();
			int insertResult = -1;

			try {
				insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
			} catch (Throwable t) {
				insertResult = -1;
				Logger.log("2081 Error in Processing custSessionEnd Request : " + remitAPIReqDTO, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			}

			if (insertResult == -1) {
				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorCode("2083");
				remitAPIResDTO.setErrorMessage("Logging request information Fail");
				Logger.log("2083 Error in inserting custSessionEnd Request : " + remitAPIReqDTO, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
			} else {
				remitAPIReqDTO.setRemitRequestId("" + insertResult);
			}
			// ****************** Store Data in Request Table ******************

			// ****************** Process Request ******************************

			if (null == remitAPIResDTO.getErrorCode()) {
				User user = new User();
				remitAPIResDTO = user.custSessionEnd(remitAPIReqDTO);
			}
			// ****************** Process Request ******************************

			return Response.status(200).entity(remitAPIResDTO).build();
		}
		
		@POST
		@Path("/usr/customer-session-event")
		@PermitAll
		@RemitAPIAudit
		@Consumes(MediaType.APPLICATION_JSON)
		@Produces(MediaType.APPLICATION_JSON)
		public Response custSessionEvent(@Valid CustSessionEventReqDTO remitAPIReqDTO) throws Throwable {

			RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();

			ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
			Validator validator = factory.getValidator();
			Set<ConstraintViolation<CustSessionEventReqDTO>> violations = validator.validate(remitAPIReqDTO);
			if (!violations.isEmpty()) {

				String errorMessage = "";
				for (ConstraintViolation<CustSessionEventReqDTO> violation : violations) {

					errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
				}

				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorCode("2073");
				remitAPIResDTO.setErrorMessage(errorMessage);

				Logger.log("2073 Error in custSessionEvent Server Side Validation remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

				return null;// Response.status(200).entity(countryListRespDTO).build();
			}

			// ****************** Store Data in Request Table ******************
			APIAuditManager apiAuditManager = new APIAuditManager();
			int insertResult = -1;

			try {
				insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
			} catch (Throwable t) {
				insertResult = -1;
				Logger.log("2081 Error in Processing custSessionEvent Request : " + remitAPIReqDTO, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			}

			if (insertResult == -1) {
				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorCode("2083");
				remitAPIResDTO.setErrorMessage("Logging request information Fail");
				Logger.log("2083 Error in inserting custSessionEvent Request : " + remitAPIReqDTO, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
			} else {
				remitAPIReqDTO.setRemitRequestId("" + insertResult);
			}
			// ****************** Store Data in Request Table ******************

			// ****************** Process Request ******************************

			if (null == remitAPIResDTO.getErrorCode()) {
				User user = new User();
				remitAPIResDTO = user.custSessionEvent(remitAPIReqDTO);
			}
			// ****************** Process Request ******************************

			return Response.status(200).entity(remitAPIResDTO).build();
		}
		
		@POST
		@Path("usr/enable-whatsapp-transaction")
		@RemitAPIAudit
		@Consumes(MediaType.APPLICATION_JSON)
		@Produces(MediaType.APPLICATION_JSON)
	    @PermitAll  
		public Response enableWhatsappTxnDetails(@Valid EnableWhatsappTxnDtlsReqDTO reqDTO) throws Throwable {
			
			System.out.println("Inside usr/enable-whatsapp-transaction :" + reqDTO);
			RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
			
			ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
			Validator validator = factory.getValidator();
			Set<ConstraintViolation<EnableWhatsappTxnDtlsReqDTO>> violations = validator.validate(reqDTO);
			if (!violations.isEmpty()) { 
				
				String errorMessage = "";
				for (ConstraintViolation<EnableWhatsappTxnDtlsReqDTO> violation : violations) {
					
					errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
					System.out.println(violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue() + "   ---  " + violation.getMessageTemplate());
				}
				
				remitAPIRespDTO.setStatus("F");
				remitAPIRespDTO.setErrorCode("2073");
				remitAPIRespDTO.setErrorMessage(errorMessage);
				
				System.out.println("Inside modifyFavourite regAPIReqDto violations");
				Logger.log("2073 Error in Server Side Validation EnableWhatsappTxnDtlsReqDTO : " + reqDTO + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "siteValidation", null, Logger.CRITICAL,reqDTO.getGroupId().toUpperCase());
				
				return null;//Response.status(200).entity(countryListRespDTO).build();
			}	
			
			/*String ip = request.getHeader("x-forwarded-for") == null ? "" : request.getHeader("x-forwarded-for");
			
			if(ip != null && !"".equals(ip))
			{
				ip = ip.split(",")[0];
			}
			
			
			if(ip !=null && !ip.isEmpty())  
				reqDTO.setIpAddress(ip);*/
			
			//****************** Store Data in Request Table ******************
			APIAuditManager apiAuditManager = new APIAuditManager();
			int insertResult = -1;			

			try
			{	
				insertResult = apiAuditManager.insertTransferRequestData(reqDTO);
			}
			catch(Throwable t)
			{				
				insertResult = -1;
				Logger.log("2081 Error in Processing tranferRequest : " + reqDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL,reqDTO.getGroupId().toUpperCase());		
			}

			if(insertResult == -1)
			{
				remitAPIRespDTO.setStatus("F");
				remitAPIRespDTO.setErrorCode("2083");
				remitAPIRespDTO.setErrorMessage("Logging request information Fail");		
				Logger.log("2083 Error in inserting tranferRequest : " + reqDTO, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR,reqDTO.getGroupId().toUpperCase());
			}
			else
			{
				reqDTO.setRemitRequestId("" +insertResult);
			}
			//****************** Store Data in Request Table ******************
			
			//****************** Process Request ******************************
			
			if(null == remitAPIRespDTO.getErrorCode())
			{
				User usr = new User();
				remitAPIRespDTO = usr.enableWhatsappTxnDetails(reqDTO);	
			}
			//****************** Process Request ******************************
			
			return Response.status(200).entity(remitAPIRespDTO).build();	
		}

	 	@POST
		@Path("/usr/edit-whatsapp-transaction")
		@RemitAPIAudit
		@Consumes(MediaType.APPLICATION_JSON)
		@Produces(MediaType.APPLICATION_JSON)
		public Response editWhatsAppTransaction(@Valid EditWhatsAppTransactionRequestDTO reqDto) throws Throwable {

	 		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();

			ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
			Validator validator = factory.getValidator();
			Set<ConstraintViolation<EditWhatsAppTransactionRequestDTO>> violations = validator.validate(reqDto);
			if (!violations.isEmpty()) {

				String errorMessage = "";
				for (ConstraintViolation<EditWhatsAppTransactionRequestDTO> violation : violations) {

					errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
				}

				remitAPIRespDTO.setStatus("F");
				remitAPIRespDTO.setErrorCode("2073");
				remitAPIRespDTO.setErrorMessage(errorMessage);

				Logger.log("2073 Error in Server Side Validation editWhatsAppTransaction : " + reqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, reqDto.getGroupId());

				return null;
			}

			//****************** Store Data in Request Table ******************
			APIAuditManager apiAuditManager = new APIAuditManager();
			int insertResult = -1;

			try
			{
				insertResult = apiAuditManager.insertTransferRequestData(reqDto);
			}
			catch(Throwable t)
			{
				insertResult = -1;
				Logger.log("2081 Error in Processing editWhatsAppTransaction : " + reqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, reqDto.getGroupId());
			}
			if(insertResult == -1)
			{
				remitAPIRespDTO.setStatus("F");
				remitAPIRespDTO.setErrorCode("2083");
				remitAPIRespDTO.setErrorMessage("Logging request information Fail");
				Logger.log("2083 Error in inserting editWhatsAppTransaction : " + reqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, reqDto.getGroupId().toUpperCase());
			}
			else
			{
				reqDto.setRemitRequestId("" +insertResult);
			}
			//****************** Store Data in Request Table ******************

			//****************** Process Request ******************************

			if(null == remitAPIRespDTO.getErrorCode())
			{
				User usr = new User();
				remitAPIRespDTO = usr.editWhatsAppTransaction(reqDto);
			}
			//****************** Process Request ******************************

			return Response.status(200).entity(remitAPIRespDTO).build();
	 	}

	 	@POST
		@Path("/usr/view-whatsapp-transaction")
		@RemitAPIAudit
		@Consumes(MediaType.APPLICATION_JSON)
		@Produces(MediaType.APPLICATION_JSON)
		public Response viewWhatsAppTransaction(@Valid ViewWhatsAppTransactionRequestDTO reqDto) throws Throwable {

	 		ViewWhatsAppTransactionResponseDTO viewWhatsAppTxnRespDTO = new ViewWhatsAppTransactionResponseDTO();

			ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
			Validator validator = factory.getValidator();
			Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(reqDto);
			if (!violations.isEmpty()) {

				String errorMessage = "";
				for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {

					errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
				}

				viewWhatsAppTxnRespDTO.setStatus("F");
				viewWhatsAppTxnRespDTO.setErrorCode("2073");
				viewWhatsAppTxnRespDTO.setErrorMessage(errorMessage);

				Logger.log("2073 Error in Server Side Validation : viewWhatsAppTransaction : " + reqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "Validator", null, Logger.CRITICAL, reqDto.getGroupId());

				return null;
			}

			//****************** Store Data in Request Table ******************
			APIAuditManager apiAuditManager = new APIAuditManager();
			int insertResult = -1;

			try
			{
				insertResult = apiAuditManager.insertTransferRequestData(reqDto);
			}
			catch(Throwable t)
			{
				insertResult = -1;
				Logger.log("2081 Error in Processing viewWhatsAppTransaction : " + reqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, reqDto.getGroupId());
			}

			if(insertResult == -1)
			{
				viewWhatsAppTxnRespDTO.setStatus("F");
				viewWhatsAppTxnRespDTO.setErrorCode("2083");
				viewWhatsAppTxnRespDTO.setErrorMessage("Logging request information Fail");
				Logger.log("2083 Error in inserting viewWhatsAppTransaction : " + reqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, reqDto.getGroupId());
			}
			else
			{
				reqDto.setRemitRequestId("" +insertResult);
			}
			//****************** Store Data in Request Table ******************

			//****************** Process Request ******************************

			if(null == viewWhatsAppTxnRespDTO.getErrorCode())
			{
				User usr = new User();
				viewWhatsAppTxnRespDTO = usr.viewWhatsAppTransaction(reqDto);
			}
			//****************** Process Request ******************************

			return Response.status(200).entity(viewWhatsAppTxnRespDTO).build();
		}
}
