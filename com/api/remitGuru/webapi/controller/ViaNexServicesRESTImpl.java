package com.api.remitGuru.webapi.controller;

import static javax.ws.rs.core.Response.ok;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import javax.validation.ConstraintViolation;
import javax.validation.Valid;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;
import javax.ws.rs.Consumes;
import javax.ws.rs.HeaderParam;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.Response.Status;


import com.api.remitGuru.component.util.AESEncryptionUtilRXM;
import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.web.controller.RGUserController;
import com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser;
import com.api.remitGuru.webapi.entity.ReceiverDataResponseDTO;
import com.api.remitGuru.webapi.entity.ReceiverNickNameRequestDTO;
import com.api.remitGuru.webapi.entity.RemitAPIRequestDTO;
import com.api.remitGuru.webapi.entity.RemitAPIResponseDTO;
import com.api.remitGuru.webapi.entity.RemitimoneyRequestDTO;
import com.api.remitGuru.webapi.entity.UserDataListResponseDTO;
import com.api.remitGuru.webapi.entity.ViAmericaBeneficiaryRequestDTO;
import com.api.remitGuru.webapi.entity.ViAmericaCalculateCostResponseDTO;
import com.api.remitGuru.webapi.entity.ViAmericaCountryRequestDTO;
import com.api.remitGuru.webapi.entity.ViAmericaTxnRequestDTO;
import com.api.remitGuru.webapi.entity.ViAmericaTxnVerifyRequestDTO;
import com.api.remitGuru.webapi.entity.ViapagosRequestDTO;
import com.api.remitGuru.webapi.filter.PermitAll;
import com.api.remitGuru.webapi.service.APIAuditManager;
import com.api.remitGuru.webapi.service.Receiver;
import com.api.remitGuru.webapi.service.ViamericasService;
import com.api.remitGuru.webapi.validation.constraints.NoEncryption;

//@io.swagger.annotations.Api(value = "ViaNex Service APIs")
@Path("/")
public class ViaNexServicesRESTImpl {

	@POST
	@Path("/usr/recv/receiver-info-vianex")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getReceiverDetails(@Valid ReceiverNickNameRequestDTO recvNickNameReqDto) throws Throwable {

		ReceiverDataResponseDTO recvDataRespDTO = new ReceiverDataResponseDTO();

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<ReceiverNickNameRequestDTO>> violations = validator.validate(recvNickNameReqDto);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<ReceiverNickNameRequestDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			recvDataRespDTO.setStatus("F");
			recvDataRespDTO.setErrorCode("2073");
			recvDataRespDTO.setErrorMessage(errorMessage);

			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + recvNickNameReqDto + "\nerrorMessage : " + errorMessage, "RemitUserServicesRESTImpl.java", "RemitUserServicesRESTImpl", null, Logger.CRITICAL, recvNickNameReqDto.getGroupId());

			return null;// Response.status(200).entity(countryListRespDTO).build();
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(recvNickNameReqDto);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + recvNickNameReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, recvNickNameReqDto.getGroupId());
		}

		if (insertResult == -1) {
			recvDataRespDTO.setStatus("F");
			recvDataRespDTO.setErrorCode("2083");
			recvDataRespDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting tranferRequest : " + recvNickNameReqDto, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, recvNickNameReqDto.getGroupId());
		} else {
			recvNickNameReqDto.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == recvDataRespDTO.getErrorCode()) {
			Receiver recv = new Receiver();
			recvDataRespDTO = recv.getReceiverDetailsForViaNex(recvNickNameReqDto);
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(recvDataRespDTO).build();
	}
	
	@POST
	@Path("/viapagos/viaPagos-login")
	@RemitAPIAudit
	@PermitAll
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response viapagosLogin(@Valid RemitAPIRequestDTO remitAPIReqDTO) throws Throwable {

		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);

			Logger.log("2073 Error in Server Side Validation viapagosLogin remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "ViaNexServicesRESTImpl.java", "ViaNexServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

			return null;// Response.status(200).entity(countryListRespDTO).build();
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in Processing viapagosLogin tranferRequest : " + remitAPIReqDTO, "ViaNexServicesRESTImpl.java", "ViaNexServicesRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting viapagosLogin tranferRequest : " + remitAPIReqDTO, "ViaNexServicesRESTImpl.java", "ViaNexServicesRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == remitAPIResDTO.getErrorCode()) {
			ViamericasService viaService = new ViamericasService();
			remitAPIResDTO = viaService.viapagosLogin(remitAPIReqDTO);
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(remitAPIResDTO).build();
	}
	
	@POST
	@Path("/viapagos/transactions")
	@RemitAPIAudit
	@PermitAll
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response viapagosTransactions(@Valid RemitAPIRequestDTO remitAPIReqDTO) throws Throwable {

		UserDataListResponseDTO remitAPIResDTO = new UserDataListResponseDTO();

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);

			Logger.log("2073 Error in Server Side Validation viapagosTransactions remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "ViaNexServicesRESTImpl.java", "ViaNexServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

			return null;// Response.status(200).entity(countryListRespDTO).build();
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in Processing viapagosTransactions remitAPIReqDto : " + remitAPIReqDTO, "ViaNexServicesRESTImpl.java", "ViaNexServicesRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting viapagosTransactions remitAPIReqDto : " + remitAPIReqDTO, "ViaNexServicesRESTImpl.java", "ViaNexServicesRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == remitAPIResDTO.getErrorCode()) {
			ViamericasService viaService = new ViamericasService();
			remitAPIResDTO = viaService.viapagosTransactions(remitAPIReqDTO);
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(remitAPIResDTO).build();
	}
	
	@POST
	@Path("/viapagos/transaction-confirm")
	@RemitAPIAudit
	@PermitAll
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response viapagosTransactionConfirm(@Valid ViAmericaTxnRequestDTO remitAPIReqDTO) throws Throwable {

		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<ViAmericaTxnRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<ViAmericaTxnRequestDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);

			Logger.log("2073 Error in Server Side Validation viapagosTransactions remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "ViaNexServicesRESTImpl.java", "ViaNexServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

			return null;// Response.status(200).entity(countryListRespDTO).build();
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in Processing viapagosTransactions remitAPIReqDto : " + remitAPIReqDTO, "ViaNexServicesRESTImpl.java", "ViaNexServicesRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting viapagosTransactions remitAPIReqDto : " + remitAPIReqDTO, "ViaNexServicesRESTImpl.java", "ViaNexServicesRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == remitAPIResDTO.getErrorCode()) {
			ViamericasService viaService = new ViamericasService();
			remitAPIResDTO = viaService.viapagosTransactionConfirm(remitAPIReqDTO);
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(remitAPIResDTO).build();
	}
	
	@POST
	@Path("/viapagos/confirm-payment")
	@RemitAPIAudit
	@PermitAll
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response viapagosConfirmPayment(@Valid ViapagosRequestDTO remitAPIReqDTO) throws Throwable {

		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<ViapagosRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<ViapagosRequestDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);

			Logger.log("2073 Error in Server Side Validation viapagosConfirmPayment remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "ViaNexServicesRESTImpl.java", "ViaNexServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

			return null;// Response.status(200).entity(countryListRespDTO).build();
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in Processing viapagosConfirmPayment remitAPIReqDto : " + remitAPIReqDTO, "ViaNexServicesRESTImpl.java", "ViaNexServicesRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting viapagosConfirmPayment remitAPIReqDto : " + remitAPIReqDTO, "ViaNexServicesRESTImpl.java", "ViaNexServicesRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == remitAPIResDTO.getErrorCode()) {
			ViamericasService viaService = new ViamericasService();
			remitAPIResDTO = viaService.viapagosConfirmPayment(remitAPIReqDTO);
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(remitAPIResDTO).build();
	}
	
	@POST
	@Path("/viapagos/get-changes-list")
	@RemitAPIAudit
	@PermitAll
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getChangesList(@Valid RemitAPIRequestDTO remitAPIReqDTO) throws Throwable {

		UserDataListResponseDTO remitAPIResDTO = new UserDataListResponseDTO();

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<RemitAPIRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<RemitAPIRequestDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);

			Logger.log("2073 Error in Server Side Validation getList remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "ViaNexServicesRESTImpl.java", "ViaNexServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

			return null;// Response.status(200).entity(countryListRespDTO).build();
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in Processing getChangesList remitAPIReqDto : " + remitAPIReqDTO, "ViaNexServicesRESTImpl.java", "ViaNexServicesRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting getChangesList remitAPIReqDto : " + remitAPIReqDTO, "ViaNexServicesRESTImpl.java", "ViaNexServicesRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == remitAPIResDTO.getErrorCode()) {
			ViamericasService viaService = new ViamericasService();
			remitAPIResDTO = viaService.getChangesList(remitAPIReqDTO);
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(remitAPIResDTO).build();
	}

	@POST
	@Path("/viapagos/confirm-change")
	@RemitAPIAudit
	@PermitAll
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response viapagosConfirmChange(@Valid ViAmericaTxnRequestDTO remitAPIReqDTO) throws Throwable {

		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<ViAmericaTxnRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<ViAmericaTxnRequestDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);

			Logger.log("2073 Error in Server Side Validation viapagosConfirmChange remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "ViaNexServicesRESTImpl.java", "ViaNexServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

			return null;// Response.status(200).entity(countryListRespDTO).build();
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in Processing viapagosConfirmChange remitAPIReqDto : " + remitAPIReqDTO, "ViaNexServicesRESTImpl.java", "ViaNexServicesRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting viapagosConfirmChange remitAPIReqDto : " + remitAPIReqDTO, "ViaNexServicesRESTImpl.java", "ViaNexServicesRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == remitAPIResDTO.getErrorCode()) {
			ViamericasService viaService = new ViamericasService();
			remitAPIResDTO = viaService.viapagosConfirmChange(remitAPIReqDTO);
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(remitAPIResDTO).build();
	}

	@POST
	@Path("/via/get-rrs-status")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getRRSstatus(@Valid ViAmericaTxnVerifyRequestDTO remitAPIReqDTO) throws Throwable {

		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<ViAmericaTxnVerifyRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<ViAmericaTxnVerifyRequestDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);

			Logger.log("2073 Error in Server Side Validation getRRSstatus remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "ViaNexServicesRESTImpl.java", "ViaNexServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

			return null;// Response.status(200).entity(countryListRespDTO).build();
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in Processing getRRSstatus remitAPIReqDto : " + remitAPIReqDTO, "ViaNexServicesRESTImpl.java", "ViaNexServicesRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting getRRSstatus remitAPIReqDto : " + remitAPIReqDTO, "ViaNexServicesRESTImpl.java", "ViaNexServicesRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == remitAPIResDTO.getErrorCode()) {
			ViamericasService viaService = new ViamericasService();
			remitAPIResDTO = viaService.getRRSstatus(remitAPIReqDTO);
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(remitAPIResDTO).build();
	}
	
	@POST
	@Path("/via/receipt-generator")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response receiptGenerator(@Valid ViAmericaTxnRequestDTO remitAPIReqDTO) throws Throwable {

		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<ViAmericaTxnRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<ViAmericaTxnRequestDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);

			Logger.log("2073 Error in Server Side Validation receiptGenerator remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "ViaNexServicesRESTImpl.java", "ViaNexServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

			return null;// Response.status(200).entity(countryListRespDTO).build();
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in Processing receiptGenerator remitAPIReqDto : " + remitAPIReqDTO, "ViaNexServicesRESTImpl.java", "ViaNexServicesRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting receiptGenerator remitAPIReqDto : " + remitAPIReqDTO, "ViaNexServicesRESTImpl.java", "ViaNexServicesRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == remitAPIResDTO.getErrorCode()) {
			ViamericasService viaService = new ViamericasService();
			remitAPIResDTO = viaService.receiptGenerator(remitAPIReqDTO);
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(remitAPIResDTO).build();
	}

	@POST
	@Path("/txn/get-partners-best-rates")
	@RemitAPIAudit
	@PermitAll
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getPartnersBestRate(@Valid ViAmericaCountryRequestDTO remitAPIReqDTO) throws Throwable {

		ViAmericaCalculateCostResponseDTO remitAPIResDTO = new ViAmericaCalculateCostResponseDTO();

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<ViAmericaCountryRequestDTO>> violations = validator.validate(remitAPIReqDTO);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<ViAmericaCountryRequestDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2073");
			remitAPIResDTO.setErrorMessage(errorMessage);

			Logger.log("2073 Error in Server Side Validation getPartnersBestRate remitAPIReqDto : " + remitAPIReqDTO + "\nerrorMessage : " + errorMessage, "ViaNexServicesRESTImpl.java", "ViaNexServicesRESTImpl", null, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

			return null;// Response.status(200).entity(countryListRespDTO).build();
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(remitAPIReqDTO);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in Processing getPartnersBestRate remitAPIReqDto : " + remitAPIReqDTO, "ViaNexServicesRESTImpl.java", "ViaNexServicesRESTImpl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		if (insertResult == -1) {
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorCode("2083");
			remitAPIResDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting getPartnersBestRate remitAPIReqDto : " + remitAPIReqDTO, "ViaNexServicesRESTImpl.java", "ViaNexServicesRESTImpl", null, Logger.ERROR, remitAPIReqDTO.getGroupId());
		} else {
			remitAPIReqDTO.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == remitAPIResDTO.getErrorCode()) {
			ViamericasService viaService = new ViamericasService();
			remitAPIResDTO = viaService.getPartnersBestRate(remitAPIReqDTO);
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(remitAPIResDTO).build();
	}

	//RXM specific api
		
	@POST
	@Path("/token")
	@PermitAll
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	@NoEncryption
	public Response generateRXMToken(@HeaderParam("CLIENT_ID") String clientId, @HeaderParam("CLIENT_SECRET") String clientSecret, RemitimoneyRequestDTO remitAPIReqDTO) throws Throwable 
	{	
		if (clientId == null || clientId.isEmpty()) {
			return Response.status(Status.UNAUTHORIZED).build();
		}
		
		if (clientSecret == null || clientSecret.isEmpty()) {
			return Response.status(Status.UNAUTHORIZED).build();
		}
		
		if ("".equals(remitAPIReqDTO.getGetSSOTokenRequest() == null ? "" : remitAPIReqDTO.getGetSSOTokenRequest())) {
			return Response.status(Status.UNAUTHORIZED).build();
		}
		
		String status = "", errorDescription = "", errCode = "", ssoToken = "", getSSOTokenReqDecrypt = "";
		
		remitAPIReqDTO.setGroupId("RXM");
		
		Logger.log("remitAPIReqDTO : " + remitAPIReqDTO, "signUpWithAddReceiver.java", "generateRXMToken_cntrl", null, Logger.INFO, remitAPIReqDTO.getGroupId());
		
		String RXM_CLIENT_ID = EnvProperties.getPropertyValue(remitAPIReqDTO.getGroupId()+"_CLIENTID") == null ? "" : EnvProperties.getPropertyValue(remitAPIReqDTO.getGroupId()+"_CLIENTID");
		String RXM_CLIENTSECRET = EnvProperties.getPropertyValue(remitAPIReqDTO.getGroupId()+"_CLIENTSECRET") == null ? "" : EnvProperties.getPropertyValue(remitAPIReqDTO.getGroupId()+"_CLIENTSECRET");
		
		Logger.log("clientSecret : " + clientSecret + "\n clientId : " + clientId + "\n RXM_CLIENT_ID : " + RXM_CLIENT_ID + "\n RXM_CLIENTSECRET : " + RXM_CLIENTSECRET, "signUpWithAddReceiver.java", "generateRXMToken_cntrl", null, Logger.INFO, remitAPIReqDTO.getGroupId());

		String customerId = "", sourceChannelId = "", uniqueRequestId = "", emailId = "", product = "", timestamp = "", resPayload = "", finalEncryptedPayload = "", encString = "", Expires = "", errorResPayload = "", apiStatus = "F";

		if(!"".equals(RXM_CLIENT_ID == null ? "" : RXM_CLIENT_ID) && RXM_CLIENT_ID.equals(clientId) && !"".equals(RXM_CLIENTSECRET == null ? "" : RXM_CLIENTSECRET) && RXM_CLIENTSECRET.equals(clientSecret))
		{
			// ****************** Process Request ******************************
	
			AESEncryptionUtilRXM AESEncObj = new AESEncryptionUtilRXM();
			
			if (!"fail".equalsIgnoreCase(status == null ? "" : status)) 
			{
				try 
				{
					getSSOTokenReqDecrypt = AESEncObj.decrypt(remitAPIReqDTO.getGetSSOTokenRequest(), "PAYLOAD");
				}	
				catch(Exception e)
				{
					Logger.log("\n Error in decrypt 1 :: ", "ViaNexServicesRESTImpl.java", "generateRXMToken_cntrl", e, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
				}
				
				Logger.log(" getSSOTokenReqDecrypt : " + getSSOTokenReqDecrypt, "ViaNexServicesRESTImpl.java", "generateRXMToken_cntrl", null, Logger.INFO, remitAPIReqDTO.getGroupId());
				
				// Payload Decryption End
				if(!"".equals(getSSOTokenReqDecrypt) && getSSOTokenReqDecrypt.contains("product"))
				{
					TransferRequestJSONParser trjsonp = new TransferRequestJSONParser();
					
					try 
					{
						ArrayList ReqData = new ArrayList();
						ReqData.add(getSSOTokenReqDecrypt);
						Map responseHm = trjsonp.readJSONRequestData(ReqData);	

						customerId		= (String)responseHm.get("customerId") == null ? "" : (String)responseHm.get("customerId");
						sourceChannelId	= (String)responseHm.get("sourceChannelId") == null ? "" : (String)responseHm.get("sourceChannelId");
						uniqueRequestId	= (String)responseHm.get("uniqueRequestId") == null ? "" : (String)responseHm.get("uniqueRequestId");
						emailId			= (String)responseHm.get("emailId") == null ? "" : (String)responseHm.get("emailId");
						product			= (String)responseHm.get("product") == null ? "" : (String)responseHm.get("product");
						timestamp		= (String)responseHm.get("timestamp") == null ? "" : (String)responseHm.get("timestamp");
						
						Logger.log(" customerId : " + customerId + "\n sourceChannelId : " + sourceChannelId + "\n uniqueRequestId : " + uniqueRequestId + "\n emailId : " + emailId + "\n product : " + product + "\n timestamp : " + timestamp, "ViaNexServicesRESTImpl.java", "generateRXMToken_cntrl", null, Logger.INFO, remitAPIReqDTO.getGroupId());
					}	
					catch(Exception e)
					{
						Logger.log("\n Error in parsing token Response :: ", "ViaNexServicesRESTImpl.java", "generateRXMToken_cntrl", e, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
					}
					
					// Data Encryption start
					
					Calendar date 	= Calendar.getInstance();
					long t 			= date.getTimeInMillis();
					
					String dateformateprefix = "yyyy-MM-dd";
					String timeformate 	= "HH:mm:ss";
					
					String predate 		= new SimpleDateFormat(dateformateprefix).format(new Date());
					String postTime 	= new SimpleDateFormat(timeformate).format(new Date());
					String postTimeExpire = new SimpleDateFormat(timeformate).format(new Date(t + (120000)));
					String created 		= predate + " " + postTime;
					Expires 			= predate + " " + postTimeExpire;
					
					Logger.log(" Expires : " + Expires, "ViaNexServicesRESTImpl.java", "generateRXMToken_cntrl", null, Logger.INFO, remitAPIReqDTO.getGroupId());
					
					try 
					{
						encString = AESEncryptionUtilRXM.encrypt(customerId+"~~"+emailId+"~~"+Expires, "TOKEN");
					}	
					catch(Exception e)
					{
						Logger.log("\n Error in encrypt 2 :: ", "ViaNexServicesRESTImpl.java", "generateRXMToken_cntrl", e, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
					}
					
					Logger.log(" encString : " + encString, "ViaNexServicesRESTImpl.java", "generateRXMToken_cntrl", null, Logger.INFO, remitAPIReqDTO.getGroupId());
					
					apiStatus = "S";
					
					status = "success";
					errorDescription = "";
					errCode = "";
					ssoToken = encString;
					
					Logger.log("success ssoToken : " + ssoToken, "ViaNexServicesRESTImpl.java", "generateRXMToken_cntrl", null, Logger.INFO, remitAPIReqDTO.getGroupId());
				}
				else
				{					
					status = "fail";
					errorDescription = "Invalid Request Data";
					errCode = "";
					ssoToken = "";					
				}
			}
			// ****************** Process Request ******************************
		}
		else
		{
			status = "fail";
			errorDescription = "Invalid Client details";
			errCode = "ERR008";
		}
		
		resPayload = "{\"errorDescription\": \""+errorDescription+"\",\"errCode\": \""+errCode+"\",\"ssoToken\": \""+ssoToken+"\",\"status\": \""+status+"\" }";	
		Logger.log("before resPayload : " + resPayload, "ViaNexServicesRESTImpl.java", "generateRXMToken_cntrl", null, Logger.INFO);
		
		if(!"".equals(resPayload))
		{			
			finalEncryptedPayload = "";
					
			try 
			{
				finalEncryptedPayload = AESEncryptionUtilRXM.encrypt(resPayload, "PAYLOAD");
			}	
			catch(Exception e)
			{
				Logger.log("\n Error in encrypt 34 :: ", "ViaNexServicesRESTImpl.java", "generateRXMToken_cntrl", e, Logger.CRITICAL);
			}
			
			resPayload = "{\"getSSOTokenResponse\": \""+finalEncryptedPayload+"\" }";
				
			Logger.log(" finalEncryptedPayload : " + finalEncryptedPayload + "\n apiStatus : " + status + "\n resPayload : " + resPayload, "ViaNexServicesRESTImpl.java", "generateRXMToken_cntrl", null, Logger.INFO);
		}
		
		ArrayList tokenData = new ArrayList();
		int insertResulttoken = -1;

		tokenData.add("RXM"); //groupId
		tokenData.add(encString); //token
		tokenData.add(customerId); //customerId
		tokenData.add(emailId); //emailId
		tokenData.add(Expires); //expiresTime
		tokenData.add(product); //product
		tokenData.add(timestamp); //timestamp
		tokenData.add(uniqueRequestId); //uniqueRequestId
		tokenData.add(sourceChannelId); //sourceChannelId
		tokenData.add(getSSOTokenReqDecrypt); //ssoTokenRequest
		tokenData.add(resPayload); //ssoTokenResponse
		tokenData.add(apiStatus); //apiStatus
		tokenData.add("SYSTEM"); //createdBy

		RGUserController rgUser = new RGUserController();
		
		try
		{
			insertResulttoken = rgUser.addTokenDetails(tokenData);
		}
		catch(Throwable t)
		{
			Logger.log("Error in addTokenDetails : ", "ViaNexServicesRESTImpl.java", "generateRXMToken_cntrl", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		return ok().entity(resPayload).build();
	}
	
	@POST
	@Path("/verifyToken")
	@PermitAll
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	@NoEncryption
	public Response verifyRXMToken(@HeaderParam("CLIENT_ID") String clientId, @HeaderParam("CLIENT_SECRET") String clientSecret, RemitimoneyRequestDTO remitAPIReqDTO) throws Throwable 
	{	
		if (clientId == null || clientId.isEmpty()) {
			return Response.status(Status.UNAUTHORIZED).build();
		}
		
		if (clientSecret == null || clientSecret.isEmpty()) {
			return Response.status(Status.UNAUTHORIZED).build();
		}
		
		if ("".equals(remitAPIReqDTO.getGetSSOTokenResponse() == null ? "" : remitAPIReqDTO.getGetSSOTokenResponse())) {
			return Response.status(Status.UNAUTHORIZED).build();
		}
		
		HashMap<String, String> txnData = new HashMap();
		
		String status = "", token = "", verifyToken = "";
		
		String getSSOTokenResponse = (remitAPIReqDTO.getGetSSOTokenResponse() == null ? "" : remitAPIReqDTO.getGetSSOTokenResponse()).trim();
		remitAPIReqDTO.setGroupId("RXM");
		
		Logger.log("remitAPIReqDTO : " + remitAPIReqDTO, "ViaNexServicesRESTImpl.java", "verifyRXMToken_cntrl", null, Logger.INFO, remitAPIReqDTO.getGroupId());
		
		String RXM_CLIENT_ID = EnvProperties.getPropertyValue(remitAPIReqDTO.getGroupId()+"_CLIENTID") == null ? "" : EnvProperties.getPropertyValue(remitAPIReqDTO.getGroupId()+"_CLIENTID");
		String RXM_CLIENTSECRET = EnvProperties.getPropertyValue(remitAPIReqDTO.getGroupId()+"_CLIENTSECRET") == null ? "" : EnvProperties.getPropertyValue(remitAPIReqDTO.getGroupId()+"_CLIENTSECRET");
		
		Logger.log("clientSecret : " + clientSecret + "\n clientId : " + clientId + "\n RXM_CLIENT_ID : " + RXM_CLIENT_ID + "\n RXM_CLIENTSECRET : " + RXM_CLIENTSECRET, "signUpWithAddReceiver.java", "verifyRXMToken_cntrl", null, Logger.INFO, remitAPIReqDTO.getGroupId());
		
		if(!"".equals(RXM_CLIENT_ID == null ? "" : RXM_CLIENT_ID) && RXM_CLIENT_ID.equals(clientId) && !"".equals(RXM_CLIENTSECRET == null ? "" : RXM_CLIENTSECRET) && RXM_CLIENTSECRET.equals(clientSecret))
		{
			// ****************** Process Request ******************************
	
			AESEncryptionUtilRXM AESEncObj = new AESEncryptionUtilRXM();
			
			if (!"fail".equalsIgnoreCase(status == null ? "" : status)) 
			{
				ViamericasService viaService = new ViamericasService();
				
				try
				{
					verifyToken = viaService.verifyToken(remitAPIReqDTO);
				}
				catch(Throwable t)
				{
					Logger.log("Error in token verifyToken : " + t, "ViaNexServicesRESTImpl.java", "verifyRXMToken_cntrl", t, Logger.CRITICAL);
				}
				
				if(verifyToken.contains("~~") && verifyToken.split("~~")[0].equals("Valid")) 
				{
					try
					{
						status = "Valid";
						
						txnData.clear();
						txnData.put("status",verifyToken);
						txnData.put("errorCode","");
						txnData.put("errorDescription","");
					
						Logger.log(" RESPONSE :" + txnData.toString(), "verifyTokenRXM.java", "verifyTokenRXM.java", null, Logger.INFO);
					}
					catch(Throwable t)
					{
						txnData.clear();
						txnData.put("status",status);
						txnData.put("errorCode","ERR002");
						txnData.put("errorDescription","Invalid Request");
						
						Logger.log("Error in fetching details due to some error or invalid request : " + "\n STATUS : " + status + "\n RESPONSE :" + txnData.toString(), "verifyTokenRXM.java", "verifyTokenRXM.java", t, Logger.CRITICAL);
					}
				}
				else if(verifyToken.equalsIgnoreCase("Expired"))
				{
					txnData.clear();
					txnData.put("status",status);
					txnData.put("errorCode","ERR003");
					txnData.put("errorDescription","Token Expired");
					
					Logger.log("Token Expired :: " + "\n STATUS : " + status + "\n RESPONSE :" + txnData.toString(), "verifyTokenRXM.java", "verifyTokenRXM.java", null, Logger.INFO);	
				}
				else if(verifyToken.equalsIgnoreCase("Rgtn not found"))
				{
					txnData.clear();
					txnData.put("status",status);
					txnData.put("errorCode","ERR004");
					txnData.put("errorDescription","RGTN not found");
					
					Logger.log("RGTN invalid :: " + "\n STATUS : " + status + "\n RESPONSE :" + txnData.toString(), "verifyTokenRXM.java", "verifyTokenRXM.java", null, Logger.INFO);	
				}
				else 
				{
					txnData.clear();
					txnData.put("status",status);
					txnData.put("errorCode","ERR005");
					txnData.put("errorDescription","Invalid Token");
					
					Logger.log("Invalid Token :: " + "\n STATUS : " + status + "\n RESPONSE :" + txnData.toString(), "verifyTokenRXM.java", "verifyTokenRXM.java", null, Logger.INFO);	
				}
					
				Logger.log("success ssoToken : " + token, "ViaNexServicesRESTImpl.java", "verifyRXMToken_cntrl", null, Logger.INFO, remitAPIReqDTO.getGroupId());
			}
			else
			{	
				txnData.clear();
				txnData.put("status","fail");
				txnData.put("errorCode","ERR005");
				txnData.put("errorDescription","Invalid Request Data");				
			}
		}
		else
		{
			txnData.clear();
			txnData.put("status","fail");
			txnData.put("errorCode","ERR008");
			txnData.put("errorDescription","Invalid Client details");
		}
		
		return ok().entity(txnData).build();
	}
	//RXM specific api end
	
	@POST
	@Path("/usr/recv/via-update-beneficiary")
	@PermitAll
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response viaUpdateBeneficiary(@Valid ViAmericaBeneficiaryRequestDTO recvNickNameReqDto) throws Throwable {

		RemitAPIResponseDTO recvDataRespDTO = new RemitAPIResponseDTO();

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<ViAmericaBeneficiaryRequestDTO >> violations = validator.validate(recvNickNameReqDto);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<ViAmericaBeneficiaryRequestDTO > violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			recvDataRespDTO.setStatus("F");
			recvDataRespDTO.setErrorCode("2073");
			recvDataRespDTO.setErrorMessage(errorMessage);

			Logger.log("2073 Error in Server Side Validation viaUpdateBeneficiary remitAPIReqDto : " + recvNickNameReqDto + "\nerrorMessage : " + errorMessage, "ViaNexServicesRESTImpl.java", "viaUpdateBeneficiary_impl", null, Logger.CRITICAL, recvNickNameReqDto.getGroupId());

			return null;// Response.status(200).entity(countryListRespDTO).build();
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(recvNickNameReqDto);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in Processing viaUpdateBeneficiary tranferRequest : " + recvNickNameReqDto, "ViaNexServicesRESTImpl.java", "viaUpdateBeneficiary_impl", t, Logger.CRITICAL, recvNickNameReqDto.getGroupId());
		}

		if (insertResult == -1) {
			recvDataRespDTO.setStatus("F");
			recvDataRespDTO.setErrorCode("2083");
			recvDataRespDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting viaUpdateBeneficiary tranferRequest : " + recvNickNameReqDto, "ViaNexServicesRESTImpl.java", "viaUpdateBeneficiary_impl", null, Logger.ERROR, recvNickNameReqDto.getGroupId());
		} else {
			recvNickNameReqDto.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == recvDataRespDTO.getErrorCode()) {
			ViamericasService viaService = new ViamericasService();
			recvDataRespDTO = viaService.viaUpdateBeneficiary(recvNickNameReqDto);
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(recvDataRespDTO).build();
	}
}
