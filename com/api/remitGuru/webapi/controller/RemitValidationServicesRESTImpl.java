package com.api.remitGuru.webapi.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

import javax.validation.ConstraintViolation;
import javax.validation.Valid;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;
import javax.ws.rs.Consumes;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

import org.json.JSONException;

import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.SiteValidations;
import com.api.remitGuru.webapi.entity.RemitAPIResponseDTO;
import com.api.remitGuru.webapi.entity.ValidateErrorJsonRequestDTO;
import com.api.remitGuru.webapi.entity.ValidateFieldRequestDTO;
import com.api.remitGuru.webapi.filter.PermitAll;
import com.api.remitGuru.webapi.validation.validator.SiteValidationException;

//@io.swagger.annotations.Api(value = "Validation Service APIs")
@Path("/")
public class RemitValidationServicesRESTImpl {

	@POST
	@Path("/usr/validate-fields")
	@RemitAPIAudit
	@PermitAll
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response validateField(@Valid ValidateFieldRequestDTO validateFieldReqDto) throws SiteValidationException {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<ValidateFieldRequestDTO>> violations = validator.validate(validateFieldReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<ValidateFieldRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation validateField : " + validateFieldReqDto + "\nerrorMessage : " + errorMessage, "RemitValidationServicesRESTImpl.jsp", "Validator", null, Logger.CRITICAL, validateFieldReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}		
		
		//****************** Process Request ******************************
		
		//SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();	
		SiteValidations siteValidation = new SiteValidations();	
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");		
		siteValidationRespDTO.setRequestId(validateFieldReqDto.getRequestId());
		siteValidationRespDTO.setResponseType(validateFieldReqDto.getRequestType());
		siteValidationRespDTO.setGroupId(validateFieldReqDto.getGroupId());
		siteValidationRespDTO.setResponseId("99");		
		
		if(validateFieldReqDto.getValidationRule().equals("validateNickName".toUpperCase()))
			siteValidation.validateNickName(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue());
		else if(validateFieldReqDto.getValidationRule().equals("checkMandatoryTxtbox".toUpperCase()))
			siteValidation.checkMandatoryTxtbox(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue());
		else if(validateFieldReqDto.getValidationRule().equals("checkMandatoryTxtboxUserMsg".toUpperCase()))
			siteValidation.checkMandatoryTxtboxUserMsg(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue());
		else if(validateFieldReqDto.getValidationRule().equals("validateEmailId".toUpperCase()))
			siteValidation.validateEmailId(validateFieldReqDto.getFieldId(),validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue());
		else if(validateFieldReqDto.getValidationRule().equals("validateDomain2".toUpperCase()))
			siteValidation.validateDomain2(validateFieldReqDto.getFieldId(), validateFieldReqDto.getFieldValue());
		else if(validateFieldReqDto.getValidationRule().equals("checkAlphaNumeric".toUpperCase()))
			siteValidation.checkAlphaNumeric(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue());
		else if(validateFieldReqDto.getValidationRule().equals("validateAddress".toUpperCase()))
			siteValidation.validateAddress(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue());
		else if(validateFieldReqDto.getValidationRule().equals("validateName".toUpperCase()))
			siteValidation.validateName(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue());
		else if(validateFieldReqDto.getValidationRule().equals("validateCityState".toUpperCase()))
			siteValidation.validateCityState(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue());
		else if(validateFieldReqDto.getValidationRule().equals("validateNickName".toUpperCase()))
			siteValidation.validateNickName(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue());
		else if(validateFieldReqDto.getValidationRule().equals("validateZipCode".toUpperCase()))
			siteValidation.validateZipCode(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue());
		else if(validateFieldReqDto.getValidationRule().equals("validateZipCodeIndia".toUpperCase()))
			siteValidation.validateZipCodeIndia(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue());
		else if(validateFieldReqDto.getValidationRule().equals("validatePhoneNo".toUpperCase()))
			siteValidation.validatePhoneNo(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue(), Integer.parseInt("" +validateFieldReqDto.getParam1()),  Integer.parseInt("" +validateFieldReqDto.getParam1()));
		else if(validateFieldReqDto.getValidationRule().equals("validateMessage".toUpperCase()))
			siteValidation.validateMessage(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue());
		else if(validateFieldReqDto.getValidationRule().equals("validateMessageWithSeparator".toUpperCase()))
			siteValidation.validateMessageWithSeparator(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue(), validateFieldReqDto.getParam1());
		else if(validateFieldReqDto.getValidationRule().equals("validateUrl".toUpperCase()))
			siteValidation.validateUrl(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue());
		else if(validateFieldReqDto.getValidationRule().equals("validateBankName".toUpperCase()))
			siteValidation.validateBankName(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue());
		else if(validateFieldReqDto.getValidationRule().equals("validateUserMsg".toUpperCase()))
			siteValidation.validateUserMsg(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue());
		else if(validateFieldReqDto.getValidationRule().equals("checkStringValue".toUpperCase()))
			siteValidation.checkStringValue(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue());
		else if(validateFieldReqDto.getValidationRule().equals("checkNumericValueWithComma".toUpperCase()))
			siteValidation.checkNumericValueWithComma(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue());
		else if(validateFieldReqDto.getValidationRule().equals("compareTextboxes".toUpperCase()))
			siteValidation.compareTextboxes(validateFieldReqDto.getFieldId(), validateFieldReqDto.getParam1(),  validateFieldReqDto.getFieldName(), validateFieldReqDto.getParam2() , validateFieldReqDto.getFieldValue(), validateFieldReqDto.getParam3());
		else if(validateFieldReqDto.getValidationRule().equals("checkNumericValue".toUpperCase()))
			siteValidation.checkNumericValue(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue());
		else if(validateFieldReqDto.getValidationRule().equals("checkNumberValue".toUpperCase()))
			siteValidation.checkNumberValue(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue());
		else if(validateFieldReqDto.getValidationRule().equals("checkNumericValueUserMsg".toUpperCase()))
			siteValidation.checkNumericValueUserMsg(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue());
		else if(validateFieldReqDto.getValidationRule().equals("checkDecimalValue".toUpperCase()))
			siteValidation.checkDecimalValue(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue(), Integer.parseInt("" +validateFieldReqDto.getParam1()));
		else if(validateFieldReqDto.getValidationRule().equals("checkDecimalDigits".toUpperCase()))
			siteValidation.checkDecimalDigits(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue(), Integer.parseInt("" +validateFieldReqDto.getParam1()),  Integer.parseInt("" +validateFieldReqDto.getParam1()));
		else if(validateFieldReqDto.getValidationRule().equals("checkIntegerValue".toUpperCase()))
			siteValidation.checkIntegerValue(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue());
		else if(validateFieldReqDto.getValidationRule().equals("checkIsPositive".toUpperCase()))
			siteValidation.checkIsPositive(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue());
		else if(validateFieldReqDto.getValidationRule().equals("isDate".toUpperCase()))
			siteValidation.isDate(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue(), validateFieldReqDto.getParam1(), validateFieldReqDto.getParam2());
		else if(validateFieldReqDto.getValidationRule().equals("checkValidLoginID".toUpperCase()))
			siteValidation.checkValidLoginID(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue());
		else if(validateFieldReqDto.getValidationRule().equals("checkValidPassword".toUpperCase()))
			siteValidation.checkValidPassword(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue());
		else if(validateFieldReqDto.getValidationRule().equals("checkValidPasswordNew".toUpperCase()))
			siteValidation.checkValidPasswordNew(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue());
		else if(validateFieldReqDto.getValidationRule().equals("checkIDValue".toUpperCase()))
			siteValidation.checkIDValue(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue());
		//else if(validateFieldReqDto.getValidationRule().equals("checkOneOfMultipleControls".toUpperCase()))
			//siteValidation.checkOneOfMultipleControls(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue());
		else if(validateFieldReqDto.getValidationRule().equals("checkCustomValidCharUserMsg".toUpperCase()))
			siteValidation.checkCustomValidCharUserMsg(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue(), validateFieldReqDto.getParam1());
		else if(validateFieldReqDto.getValidationRule().equals("compareTextboxesNotSame".toUpperCase()))
			siteValidation.compareTextboxesNotSame(validateFieldReqDto.getFieldId(), validateFieldReqDto.getParam1(),  validateFieldReqDto.getFieldName(), validateFieldReqDto.getParam2() , validateFieldReqDto.getFieldValue(), validateFieldReqDto.getParam3());
		else if(validateFieldReqDto.getValidationRule().equals("checkValueEntered".toUpperCase()))
			siteValidation.checkValueEntered(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue(), validateFieldReqDto.getParam1());
		else if(validateFieldReqDto.getValidationRule().equals("checkSpaceValueEntered".toUpperCase()))
			siteValidation.checkSpaceValueEntered(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue());
		else if(validateFieldReqDto.getValidationRule().equals("checkValidColorCode".toUpperCase()))
			siteValidation.checkValidColorCode(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue());
		else if(validateFieldReqDto.getValidationRule().equals("validateGender".toUpperCase()))
			siteValidation.checkValidColorCode(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue());
		else if(validateFieldReqDto.getValidationRule().equals("validateLength".toUpperCase()))
			siteValidation.validateLength(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue(), Integer.parseInt("" + validateFieldReqDto.getParam1()) , Integer.parseInt("" + validateFieldReqDto.getParam2()));
		else if(validateFieldReqDto.getValidationRule().equals("validateNumericOrAlphaNumeric".toUpperCase()))
			siteValidation.validateNumericOrAlphaNumeric(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue(), Integer.parseInt("" + validateFieldReqDto.getParam1()) , Integer.parseInt("" + validateFieldReqDto.getParam2()));
		else if(validateFieldReqDto.getValidationRule().equals("validate_maxlength_allowed".toUpperCase()))
			siteValidation.validate_maxlength_allowed(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue(),  validateFieldReqDto.getParam1() , Integer.parseInt("" + validateFieldReqDto.getParam2()));
		else if(validateFieldReqDto.getValidationRule().equals("validate_minlength_allowed".toUpperCase()))
			siteValidation.validate_minlength_allowed(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue(), Integer.parseInt("" + validateFieldReqDto.getParam1()));
		else if(validateFieldReqDto.getValidationRule().equals("validate_maxlength".toUpperCase()))
			siteValidation.validate_maxlength(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue(),  validateFieldReqDto.getParam1() , Integer.parseInt("" + validateFieldReqDto.getParam2()));
		else if(validateFieldReqDto.getValidationRule().equals("validateYesOrNo".toUpperCase()))
			siteValidation.validateYesOrNo(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue());
		else if(validateFieldReqDto.getValidationRule().equals("validateAccountNo".toUpperCase()))
			siteValidation.validateAccountNo(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue() , Integer.parseInt("" + validateFieldReqDto.getParam1()));
		else if(validateFieldReqDto.getValidationRule().equals("validateCountryZipCode".toUpperCase()))
			siteValidation.validateCountryZipCode(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getParam1(), validateFieldReqDto.getFieldValue());
		else if(validateFieldReqDto.getValidationRule().equals("compareDate".toUpperCase()))
			siteValidation.compareDate(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue() , validateFieldReqDto.getParam1());
		else if(validateFieldReqDto.getValidationRule().equals("validateSIN".toUpperCase()))
			siteValidation.validateSIN(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue());
		else if(validateFieldReqDto.getValidationRule().equals("validateNIN".toUpperCase()))
			siteValidation.validateNIN(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue());
		else if(validateFieldReqDto.getValidationRule().equals("validateIP".toUpperCase()))
			siteValidation.validateIP(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue());
		else if(validateFieldReqDto.getValidationRule().equals("validatePromoCode".toUpperCase()))
			siteValidation.validatePromoCode(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue());
		else if(validateFieldReqDto.getValidationRule().equals("validateAustralianTaxFileNumber".toUpperCase()))
			siteValidation.validateAustralianTaxFileNumber(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue());
		else if(validateFieldReqDto.getValidationRule().equals("validateSingaporeNRIC".toUpperCase()))
			siteValidation.validateSingaporeNRIC(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue());
		else if(validateFieldReqDto.getValidationRule().equals("validateTextWithSeperator".toUpperCase()))
			siteValidation.validateTextWithSeperator(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue(),  validateFieldReqDto.getParam1() , Integer.parseInt("" + validateFieldReqDto.getParam2()));
		else if(validateFieldReqDto.getValidationRule().equals("validateRGTN".toUpperCase()))
			siteValidation.validateRGTN(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue());
		else if(validateFieldReqDto.getValidationRule().equals("validateRGTNWithUserID".toUpperCase()))
			siteValidation.validateRGTNWithUserID(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue(),  validateFieldReqDto.getParam1() );
		else if(validateFieldReqDto.getValidationRule().equals("validateForSpecialCharacters".toUpperCase()))
			siteValidation.validateForSpecialCharacters(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue() );
		else if(validateFieldReqDto.getValidationRule().equals("isGroupProper".toUpperCase()))
			siteValidation.isGroupProper(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue(),  validateFieldReqDto.getParam1() );
		else if(validateFieldReqDto.getValidationRule().equals("validGroupIds".toUpperCase()))
			siteValidation.validGroupIds(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue(),  validateFieldReqDto.getParam1() );
		else if(validateFieldReqDto.getValidationRule().equals("validateDOB".toUpperCase()))
			siteValidation.validateDOB(validateFieldReqDto.getFieldId() , validateFieldReqDto.getParam1(),  validateFieldReqDto.getParam2(),  validateFieldReqDto.getFieldName(), validateFieldReqDto.getParam3(), validateFieldReqDto.getParam4() , validateFieldReqDto.getFieldValue(),  validateFieldReqDto.getParam5(), validateFieldReqDto.getParam6() );
		else if(validateFieldReqDto.getValidationRule().equals("validateDate".toUpperCase()))
			siteValidation.validateDate(validateFieldReqDto.getFieldId() , validateFieldReqDto.getParam1(),  validateFieldReqDto.getParam2(),  validateFieldReqDto.getFieldName(), validateFieldReqDto.getParam3(), validateFieldReqDto.getParam4() , validateFieldReqDto.getFieldValue(),  validateFieldReqDto.getParam5(), validateFieldReqDto.getParam6() );
		else if(validateFieldReqDto.getValidationRule().equals("validateDrivingNo".toUpperCase()))
			siteValidation.validateDrivingNo(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getParam1() , validateFieldReqDto.getParam2(), validateFieldReqDto.getParam3(), validateFieldReqDto.getFieldValue());
		else if(validateFieldReqDto.getValidationRule().equals("validatePassport".toUpperCase()))
			siteValidation.validatePassport(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getParam1() , validateFieldReqDto.getParam2(), validateFieldReqDto.getParam3(), validateFieldReqDto.getParam4(), validateFieldReqDto.getFieldValue());
		else if(validateFieldReqDto.getValidationRule().equals("validateCorpKeyWord".toUpperCase()))
			siteValidation.validateCorpKeyWord(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue());
		else
			siteValidation.addErrorMessage(validateFieldReqDto.getFieldId(), "Invalid Validation Rule", validateFieldReqDto.getValidationRule());
		//public boolean checkForXSSError(ArrayList reqData)
		//TODO
		
		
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
			
			Logger.log("Site Validation error validateField \n Error : : " + validationErrors, "RemitValidationServicesRESTImpl.java", "SiteValidation", null, Logger.WARNING, validateFieldReqDto.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2074");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+validateFieldReqDto.getGroupId(),  SQLRepository.getDBLanguage(validateFieldReqDto.getGroupId())));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		else
		{
			siteValidationRespDTO.setStatus("S");
			siteValidationRespDTO.setMessage("Success");	
		}
		//SiteValidation
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(siteValidationRespDTO).build();
	}
		
	@POST
	@Path("/usr/validate-user-fields")
	@RemitAPIAudit
	@PermitAll
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response validateUserFields(@Valid ValidateFieldRequestDTO validateFieldReqDto) throws SiteValidationException {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<ValidateFieldRequestDTO>> violations = validator.validate(validateFieldReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<ValidateFieldRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation validateField : " + validateFieldReqDto + "\nerrorMessage : " + errorMessage, "RemitValidationServicesRESTImpl.jsp", "Validator", null, Logger.CRITICAL, validateFieldReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}		
		
		//****************** Process Request ******************************
		
		//SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();	
		SiteValidations siteValidation = new SiteValidations();	
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");		
		siteValidationRespDTO.setRequestId(validateFieldReqDto.getRequestId());
		siteValidationRespDTO.setResponseType(validateFieldReqDto.getRequestType());
		siteValidationRespDTO.setGroupId(validateFieldReqDto.getGroupId());
		siteValidationRespDTO.setResponseId("99");		
		
		if(validateFieldReqDto.getValidationRule().equals("validateNickName".toUpperCase()))
			siteValidation.validateNickName(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue());
		else if(validateFieldReqDto.getValidationRule().equals("checkMandatoryTxtbox".toUpperCase()))
			siteValidation.checkMandatoryTxtbox(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue());
		else if(validateFieldReqDto.getValidationRule().equals("checkMandatoryTxtboxUserMsg".toUpperCase()))
			siteValidation.checkMandatoryTxtboxUserMsg(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue());
		else if(validateFieldReqDto.getValidationRule().equals("validateEmailId".toUpperCase()))
			siteValidation.validateEmailId(validateFieldReqDto.getFieldId(),validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue());
		else if(validateFieldReqDto.getValidationRule().equals("validateDomain2".toUpperCase()))
			siteValidation.validateDomain2(validateFieldReqDto.getFieldId(), validateFieldReqDto.getFieldValue());
		else if(validateFieldReqDto.getValidationRule().equals("checkAlphaNumeric".toUpperCase()))
			siteValidation.checkAlphaNumeric(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue());
		else if(validateFieldReqDto.getValidationRule().equals("validateAddress".toUpperCase()))
			siteValidation.validateAddress(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue());
		else if(validateFieldReqDto.getValidationRule().equals("validateName".toUpperCase()))
			siteValidation.validateName(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue());
		else if(validateFieldReqDto.getValidationRule().equals("validateCityState".toUpperCase()))
			siteValidation.validateCityState(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue());
		else if(validateFieldReqDto.getValidationRule().equals("validateNickName".toUpperCase()))
			siteValidation.validateNickName(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue());
		else if(validateFieldReqDto.getValidationRule().equals("validateZipCode".toUpperCase()))
			siteValidation.validateZipCode(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue());
		else if(validateFieldReqDto.getValidationRule().equals("validateZipCodeIndia".toUpperCase()))
			siteValidation.validateZipCodeIndia(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue());
		else if(validateFieldReqDto.getValidationRule().equals("validatePhoneNo".toUpperCase()))
			siteValidation.validatePhoneNo(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue(), Integer.parseInt("" +validateFieldReqDto.getParam1()),  Integer.parseInt("" +validateFieldReqDto.getParam1()));
		else if(validateFieldReqDto.getValidationRule().equals("validateMessage".toUpperCase()))
			siteValidation.validateMessage(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue());
		else if(validateFieldReqDto.getValidationRule().equals("validateMessageWithSeparator".toUpperCase()))
			siteValidation.validateMessageWithSeparator(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue(), validateFieldReqDto.getParam1());
		else if(validateFieldReqDto.getValidationRule().equals("validateUrl".toUpperCase()))
			siteValidation.validateUrl(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue());
		else if(validateFieldReqDto.getValidationRule().equals("validateBankName".toUpperCase()))
			siteValidation.validateBankName(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue());
		else if(validateFieldReqDto.getValidationRule().equals("validateUserMsg".toUpperCase()))
			siteValidation.validateUserMsg(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue());
		else if(validateFieldReqDto.getValidationRule().equals("checkStringValue".toUpperCase()))
			siteValidation.checkStringValue(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue());
		else if(validateFieldReqDto.getValidationRule().equals("checkNumericValueWithComma".toUpperCase()))
			siteValidation.checkNumericValueWithComma(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue());
		else if(validateFieldReqDto.getValidationRule().equals("compareTextboxes".toUpperCase()))
			siteValidation.compareTextboxes(validateFieldReqDto.getFieldId(), validateFieldReqDto.getParam1(),  validateFieldReqDto.getFieldName(), validateFieldReqDto.getParam2() , validateFieldReqDto.getFieldValue(), validateFieldReqDto.getParam3());
		else if(validateFieldReqDto.getValidationRule().equals("checkNumericValue".toUpperCase()))
			siteValidation.checkNumericValue(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue());
		else if(validateFieldReqDto.getValidationRule().equals("checkNumberValue".toUpperCase()))
			siteValidation.checkNumberValue(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue());
		else if(validateFieldReqDto.getValidationRule().equals("checkNumericValueUserMsg".toUpperCase()))
			siteValidation.checkNumericValueUserMsg(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue());
		else if(validateFieldReqDto.getValidationRule().equals("checkDecimalValue".toUpperCase()))
			siteValidation.checkDecimalValue(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue(), Integer.parseInt("" +validateFieldReqDto.getParam1()));
		else if(validateFieldReqDto.getValidationRule().equals("checkDecimalDigits".toUpperCase()))
			siteValidation.checkDecimalDigits(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue(), Integer.parseInt("" +validateFieldReqDto.getParam1()),  Integer.parseInt("" +validateFieldReqDto.getParam1()));
		else if(validateFieldReqDto.getValidationRule().equals("checkIntegerValue".toUpperCase()))
			siteValidation.checkIntegerValue(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue());
		else if(validateFieldReqDto.getValidationRule().equals("checkIsPositive".toUpperCase()))
			siteValidation.checkIsPositive(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue());
		else if(validateFieldReqDto.getValidationRule().equals("isDate".toUpperCase()))
			siteValidation.isDate(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue(), validateFieldReqDto.getParam1(), validateFieldReqDto.getParam2());
		else if(validateFieldReqDto.getValidationRule().equals("checkValidLoginID".toUpperCase()))
			siteValidation.checkValidLoginID(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue());
		else if(validateFieldReqDto.getValidationRule().equals("checkValidPassword".toUpperCase()))
			siteValidation.checkValidPassword(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue());
		else if(validateFieldReqDto.getValidationRule().equals("checkValidPasswordNew".toUpperCase()))
			siteValidation.checkValidPasswordNew(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue());
		else if(validateFieldReqDto.getValidationRule().equals("checkIDValue".toUpperCase()))
			siteValidation.checkIDValue(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue());
		//else if(validateFieldReqDto.getValidationRule().equals("checkOneOfMultipleControls".toUpperCase()))
			//siteValidation.checkOneOfMultipleControls(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue());
		else if(validateFieldReqDto.getValidationRule().equals("checkCustomValidCharUserMsg".toUpperCase()))
			siteValidation.checkCustomValidCharUserMsg(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue(), validateFieldReqDto.getParam1());
		else if(validateFieldReqDto.getValidationRule().equals("compareTextboxesNotSame".toUpperCase()))
			siteValidation.compareTextboxesNotSame(validateFieldReqDto.getFieldId(), validateFieldReqDto.getParam1(),  validateFieldReqDto.getFieldName(), validateFieldReqDto.getParam2() , validateFieldReqDto.getFieldValue(), validateFieldReqDto.getParam3());
		else if(validateFieldReqDto.getValidationRule().equals("checkValueEntered".toUpperCase()))
			siteValidation.checkValueEntered(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue(), validateFieldReqDto.getParam1());
		else if(validateFieldReqDto.getValidationRule().equals("checkSpaceValueEntered".toUpperCase()))
			siteValidation.checkSpaceValueEntered(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue());
		else if(validateFieldReqDto.getValidationRule().equals("checkValidColorCode".toUpperCase()))
			siteValidation.checkValidColorCode(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue());
		else if(validateFieldReqDto.getValidationRule().equals("validateGender".toUpperCase()))
			siteValidation.checkValidColorCode(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue());
		else if(validateFieldReqDto.getValidationRule().equals("validateLength".toUpperCase()))
			siteValidation.validateLength(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue(), Integer.parseInt("" + validateFieldReqDto.getParam1()) , Integer.parseInt("" + validateFieldReqDto.getParam2()));
		else if(validateFieldReqDto.getValidationRule().equals("validateNumericOrAlphaNumeric".toUpperCase()))
			siteValidation.validateNumericOrAlphaNumeric(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue(), Integer.parseInt("" + validateFieldReqDto.getParam1()) , Integer.parseInt("" + validateFieldReqDto.getParam2()));
		else if(validateFieldReqDto.getValidationRule().equals("validate_maxlength_allowed".toUpperCase()))
			siteValidation.validate_maxlength_allowed(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue(),  validateFieldReqDto.getParam1() , Integer.parseInt("" + validateFieldReqDto.getParam2()));
		else if(validateFieldReqDto.getValidationRule().equals("validate_minlength_allowed".toUpperCase()))
			siteValidation.validate_minlength_allowed(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue(), Integer.parseInt("" + validateFieldReqDto.getParam1()));
		else if(validateFieldReqDto.getValidationRule().equals("validate_maxlength".toUpperCase()))
			siteValidation.validate_maxlength(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue(),  validateFieldReqDto.getParam1() , Integer.parseInt("" + validateFieldReqDto.getParam2()));
		else if(validateFieldReqDto.getValidationRule().equals("validateYesOrNo".toUpperCase()))
			siteValidation.validateYesOrNo(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue());
		else if(validateFieldReqDto.getValidationRule().equals("validateAccountNo".toUpperCase()))
			siteValidation.validateAccountNo(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue() , Integer.parseInt("" + validateFieldReqDto.getParam1()));
		else if(validateFieldReqDto.getValidationRule().equals("validateCountryZipCode".toUpperCase()))
			siteValidation.validateCountryZipCode(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getParam1(), validateFieldReqDto.getFieldValue());
		else if(validateFieldReqDto.getValidationRule().equals("compareDate".toUpperCase()))
			siteValidation.compareDate(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue() , validateFieldReqDto.getParam1());
		else if(validateFieldReqDto.getValidationRule().equals("validateSIN".toUpperCase()))
			siteValidation.validateSIN(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue());
		else if(validateFieldReqDto.getValidationRule().equals("validateNIN".toUpperCase()))
			siteValidation.validateNIN(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue());
		else if(validateFieldReqDto.getValidationRule().equals("validateIP".toUpperCase()))
			siteValidation.validateIP(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue());
		else if(validateFieldReqDto.getValidationRule().equals("validatePromoCode".toUpperCase()))
			siteValidation.validatePromoCode(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue());
		else if(validateFieldReqDto.getValidationRule().equals("validateAustralianTaxFileNumber".toUpperCase()))
			siteValidation.validateAustralianTaxFileNumber(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue());
		else if(validateFieldReqDto.getValidationRule().equals("validateSingaporeNRIC".toUpperCase()))
			siteValidation.validateSingaporeNRIC(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue());
		else if(validateFieldReqDto.getValidationRule().equals("validateTextWithSeperator".toUpperCase()))
			siteValidation.validateTextWithSeperator(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue(),  validateFieldReqDto.getParam1() , Integer.parseInt("" + validateFieldReqDto.getParam2()));
		else if(validateFieldReqDto.getValidationRule().equals("validateRGTN".toUpperCase()))
			siteValidation.validateRGTN(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue());
		else if(validateFieldReqDto.getValidationRule().equals("validateRGTNWithUserID".toUpperCase()))
			siteValidation.validateRGTNWithUserID(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue(),  validateFieldReqDto.getParam1() );
		else if(validateFieldReqDto.getValidationRule().equals("validateForSpecialCharacters".toUpperCase()))
			siteValidation.validateForSpecialCharacters(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue() );
		else if(validateFieldReqDto.getValidationRule().equals("isGroupProper".toUpperCase()))
			siteValidation.isGroupProper(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue(),  validateFieldReqDto.getParam1() );
		else if(validateFieldReqDto.getValidationRule().equals("validGroupIds".toUpperCase()))
			siteValidation.validGroupIds(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue(),  validateFieldReqDto.getParam1() );
		else if(validateFieldReqDto.getValidationRule().equals("validateDOB".toUpperCase()))
			siteValidation.validateDOB(validateFieldReqDto.getFieldId() , validateFieldReqDto.getParam1(),  validateFieldReqDto.getParam2(),  validateFieldReqDto.getFieldName(), validateFieldReqDto.getParam3(), validateFieldReqDto.getParam4() , validateFieldReqDto.getFieldValue(),  validateFieldReqDto.getParam5(), validateFieldReqDto.getParam6() );
		else if(validateFieldReqDto.getValidationRule().equals("validateDate".toUpperCase()))
			siteValidation.validateDate(validateFieldReqDto.getFieldId() , validateFieldReqDto.getParam1(),  validateFieldReqDto.getParam2(),  validateFieldReqDto.getFieldName(), validateFieldReqDto.getParam3(), validateFieldReqDto.getParam4() , validateFieldReqDto.getFieldValue(),  validateFieldReqDto.getParam5(), validateFieldReqDto.getParam6() );
		else if(validateFieldReqDto.getValidationRule().equals("validateDrivingNo".toUpperCase()))
			siteValidation.validateDrivingNo(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getParam1() , validateFieldReqDto.getParam2(), validateFieldReqDto.getParam3(), validateFieldReqDto.getFieldValue());
		else if(validateFieldReqDto.getValidationRule().equals("validatePassport".toUpperCase()))
			siteValidation.validatePassport(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getParam1() , validateFieldReqDto.getParam2(), validateFieldReqDto.getParam3(), validateFieldReqDto.getParam4(), validateFieldReqDto.getFieldValue());
		else if(validateFieldReqDto.getValidationRule().equals("validateCorpKeyWord".toUpperCase()))
			siteValidation.validateCorpKeyWord(validateFieldReqDto.getFieldId() , validateFieldReqDto.getFieldName(), validateFieldReqDto.getFieldValue());
		else
			siteValidation.addErrorMessage(validateFieldReqDto.getFieldId(), "Invalid Validation Rule", validateFieldReqDto.getValidationRule());
		//public boolean checkForXSSError(ArrayList reqData)
		//TODO
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String,String>> errorList = new ArrayList<>();
		
		if(returnErrorMessageText != null && returnErrorMessageText.size() > 0)
		{
			/*String validationErrors = "";			
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {
				
				Map.Entry pairs = (Map.Entry)it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";	
				
				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String)pairs.getKey()); 
				errorData.put("error", (String)pairs.getValue());
				
				errorList.add(errorData);			
			}
			
			Logger.log("Site Validation error validateField \n Error : : " + validationErrors, "RemitValidationServicesRESTImpl.java", "SiteValidation", null, Logger.WARNING, validateFieldReqDto.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2074");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+regAPIReqDto.getGroupId(),Constants.language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);	*/	
			
			siteValidationRespDTO.setStatusFlag("INVALID");
		}
		else
		{
			siteValidationRespDTO.setStatusFlag("VALID");
		}
		//SiteValidation
		
		siteValidationRespDTO.setStatus("S");
		siteValidationRespDTO.setMessage("Success");	
		
		
		return Response.status(200).entity(siteValidationRespDTO).build();
	}
	
	@POST
	@Path("/usr/validate-error-json")
	@RemitAPIAudit
	@PermitAll
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response validateErrorFields(@Valid ValidateErrorJsonRequestDTO validateErrorJsonRequestDTO) throws SiteValidationException, JSONException {
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<ValidateErrorJsonRequestDTO>> violations = validator.validate(validateErrorJsonRequestDTO);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<ValidateErrorJsonRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation validateField : " + validateErrorJsonRequestDTO + "\nerrorMessage : " + errorMessage, "RemitValidationServicesRESTImpl.jsp", "Validator", null, Logger.CRITICAL, validateErrorJsonRequestDTO.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}		
		
		//****************** Process Request ******************************
		
		//SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();	
		SiteValidations siteValidation = new SiteValidations();	
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");		
		siteValidationRespDTO.setRequestId(validateErrorJsonRequestDTO.getRequestId());
		siteValidationRespDTO.setResponseType(validateErrorJsonRequestDTO.getRequestType());
		siteValidationRespDTO.setGroupId(validateErrorJsonRequestDTO.getGroupId());

		String jsonData = validateErrorJsonRequestDTO.getField();

		jsonData = jsonData.replaceAll("\\|", "\"");

		String jsonReturn = " ";
		String jsonValue = " ";
		String language = SQLRepository.getDBLanguage(validateErrorJsonRequestDTO.getGroupId());

		if(!jsonData.equals(""))
		{
			org.json.JSONObject object = new org.json.JSONObject(jsonData);
			org.json.JSONArray errorArray = object.getJSONArray("errors");

			for(int i=0; i<errorArray.length(); i++)
			{
				org.json.JSONObject rec = errorArray.getJSONObject(i);
				
				String method = rec.getString("methodType");

				if(method.equals("method2"))
				{
					jsonReturn += "{\"textbox\":\""+(rec.getString("textbox") == null ? "" : rec.getString("textbox"))+"\",\"message\":\""+EnvProperties.getErrorMessage((rec.getString("msg") == null ? "" : rec.getString("msg")), language)+"\"},";
					
					jsonValue += "{\""+(rec.getString("textbox") == null ? "" : rec.getString("textbox"))+"\":\""+(rec.getString("textboxValue") == null ? "" : rec.getString("textboxValue"))+"\"},";
				}
				else if(method.equals("method4"))
				{
					jsonReturn += "{\"textbox\":\""+(rec.getString("textbox") == null ? "" : rec.getString("textbox"))+"\",\"message\":\""+EnvProperties.getErrorMessage((rec.getString("msg") == null ? "" : rec.getString("msg")), (rec.getString("paramName") == null ? "" : rec.getString("paramName")), EnvProperties.getFieldName((rec.getString("paramValue") == null ? "" : rec.getString("paramValue")), language), language)+"\"},";
					
					jsonValue += "{\""+(rec.getString("textbox") == null ? "" : rec.getString("textbox"))+"\":\""+(rec.getString("textboxValue") == null ? "" : rec.getString("textboxValue"))+"\"},";
				}
				else if(method.equals("method3"))
				{
					//String paramValuesArray = rec.getString("paramValues");
					org.json.JSONArray paramValuesA = rec.getJSONArray("paramValues");
					String paramValuesArray = paramValuesA.toString();

					Map<String, String> paramValuesMap = new HashMap<String, String>(); 	
					
					if(!paramValuesArray.equals(""))
					{ 
						String[] data = ((paramValuesArray.replace("{","").replace("}","").replace("[", "").replace("]", "").replace("\"", "")).replace("data:","")).split(",");

						for(int j=0; j<data.length; j++)
						{ 	
							String mapData = (String)data[j].trim(); //.replace("{","").replace("}","");
							paramValuesMap.put(mapData.split("~")[0], (String)(EnvProperties.getFieldName(mapData.split("~")[1], language))); 
						}

						jsonReturn += "{\"textbox\":\""+(rec.getString("textbox") == null ? "" : rec.getString("textbox"))+"\",\"message\":\""+EnvProperties.getErrorMessage((rec.getString("msg") == null ? "" : rec.getString("msg")), paramValuesMap, language)+"\"},";
						
						jsonValue += "{\""+(rec.getString("textbox") == null ? "" : rec.getString("textbox"))+"\":\""+(rec.getString("textboxValue") == null ? "" : rec.getString("textboxValue"))+"\"},";
					}	
				}
			}
			
			if(!((com.api.remitGuru.component.environment.Constants.enabledLogs).indexOf("ALL") != -1 || (com.api.remitGuru.component.environment.Constants.enabledLogs).indexOf("CONF") != -1) || jsonValue.toLowerCase().contains("pass"))
				jsonValue = "CONFIDENTIAL ";

//			Logger.log("Client Validation error for ADMIN Login ID : " + (user_info.getLoginId() == null ? session.getId() : user_info.getLoginId()) + " \n Error : " + "{\"errors\":[ " + jsonReturn.substring(0,jsonReturn.length()-1) + " ]}"+ "\n \n{\"errorsValues\":[ " + jsonValue.substring(0,jsonValue.length()-1) + " ]}", "/secure/admin/geti18nJsonData.jsp", "SiteValidation", null, Logger.WARNING);	
			Logger.log("Client Validation error for ADMIN Login ID : " +"" + " \n Error : " + "{\"errors\":[ " + jsonReturn.substring(0,jsonReturn.length()-1) + " ]}"+ "\n \n{\"errorsValues\":[ " + jsonValue.substring(0,jsonValue.length()-1) + " ]}", "/secure/admin/geti18nJsonData.jsp", "SiteValidation", null, Logger.WARNING);	
			
		}
		else
		{
		}
		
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
			
			Logger.log("Site Validation error validateField \n Error : : " + validationErrors, "RemitValidationServicesRESTImpl.java", "SiteValidation", null, Logger.WARNING, validateErrorJsonRequestDTO.getGroupId());
			
			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2074");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_"+validateErrorJsonRequestDTO.getGroupId(),language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);			
		}
		else
		{
			siteValidationRespDTO.setStatus("S");
			siteValidationRespDTO.setMessage("Success");	
		}
		//SiteValidation
		//****************** Process Request ******************************
		
		
		return Response.status(200).entity(siteValidationRespDTO).build();
	}
}
