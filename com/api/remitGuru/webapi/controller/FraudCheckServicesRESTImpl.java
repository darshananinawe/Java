package com.api.remitGuru.webapi.controller;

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

import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.webapi.entity.FraudCheckResponseDTO;
import com.api.remitGuru.webapi.entity.FraudCheckTxnCheckRequestDTO;
import com.api.remitGuru.webapi.entity.FraudCheckTxnUpdtRequestDTO;
import com.api.remitGuru.webapi.service.APIAuditManager;
import com.api.remitGuru.webapi.service.FraudCheckService;

//@io.swagger.annotations.Api(value = "Fraud Check Service APIs")
@Path("/")
public class FraudCheckServicesRESTImpl {

	private static final String callerFileName = "FraudCheckServicesRESTImpl";
	private static final String logFileName = "FraudCheckServices";

	@POST
	@Path("/fruad/transaction-check")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response transactionCheck(@Valid FraudCheckTxnCheckRequestDTO requestDto) throws Throwable {

		FraudCheckResponseDTO responseDTO = new FraudCheckResponseDTO();

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<FraudCheckTxnCheckRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<FraudCheckTxnCheckRequestDTO> violation : violations) {
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			responseDTO.setStatus("F");
			responseDTO.setErrorCode("2073");
			responseDTO.setErrorMessage(errorMessage);

			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + requestDto + "\nerrorMessage : " + errorMessage, callerFileName, logFileName, null, Logger.CRITICAL, requestDto.getGroupId());

			return null;
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(requestDto);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + requestDto, callerFileName, logFileName, t, Logger.CRITICAL, requestDto.getGroupId());
		}

		if (insertResult == -1) {
			responseDTO.setStatus("F");
			responseDTO.setErrorCode("2083");
			responseDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting tranferRequest : " + requestDto, callerFileName, logFileName, null, Logger.ERROR, requestDto.getGroupId());
		} else {
			requestDto.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == responseDTO.getErrorCode()) {

			FraudCheckService recv = new FraudCheckService();
			responseDTO = recv.transactionCheck(requestDto);
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(responseDTO).build();
	}

	@POST
	@Path("/fruad/transaction-update")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response transactionUpdate(@Valid FraudCheckTxnUpdtRequestDTO requestDto) throws Throwable {

		FraudCheckResponseDTO responseDTO = new FraudCheckResponseDTO();

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<FraudCheckTxnUpdtRequestDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<FraudCheckTxnUpdtRequestDTO> violation : violations) {
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			responseDTO.setStatus("F");
			responseDTO.setErrorCode("2073");
			responseDTO.setErrorMessage(errorMessage);

			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + requestDto + "\nerrorMessage : " + errorMessage, callerFileName, logFileName, null, Logger.CRITICAL, requestDto.getGroupId());

			return null;
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestData(requestDto);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + requestDto, callerFileName, logFileName, t, Logger.CRITICAL, requestDto.getGroupId());
		}

		if (insertResult == -1) {
			responseDTO.setStatus("F");
			responseDTO.setErrorCode("2083");
			responseDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting tranferRequest : " + requestDto, callerFileName, logFileName, null, Logger.ERROR, requestDto.getGroupId());
		} else {
			requestDto.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == responseDTO.getErrorCode()) {

			FraudCheckService recv = new FraudCheckService();
			responseDTO = recv.transactionUpdate(requestDto);
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(responseDTO).build();
	}

}
