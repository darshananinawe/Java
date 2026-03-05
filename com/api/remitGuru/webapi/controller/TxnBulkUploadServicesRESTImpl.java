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
import com.api.remitGuru.webapi.entity.RemitAPIResponseDTO;
import com.api.remitGuru.webapi.entity.TxnBulkUploadDTO;
import com.api.remitGuru.webapi.service.APIAuditManager;
import com.api.remitGuru.webapi.service.TxnBulkUploadService;

//@io.swagger.annotations.Api(value = "Transaction Bulk Upload Service APIs")
@Path("/")
public class TxnBulkUploadServicesRESTImpl {

	private static final String callerFileName = "TxnBulkUploadServicesRESTImpl";
	private static final String logFileName = "TxnBulkUploadServices";

	@POST
	@Path("/bulktxn/upload-doc")
	@RemitAPIAudit
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response uploadTxnDocument(@Valid TxnBulkUploadDTO requestDto) throws Throwable {

		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<TxnBulkUploadDTO>> violations = validator.validate(requestDto);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<TxnBulkUploadDTO> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}

			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2073");
			remitAPIRespDTO.setErrorMessage(errorMessage);

			Logger.log("2073 Error in Server Side Validation : recv-doc-upload : " + requestDto + "\nerrorMessage : " + errorMessage, callerFileName, logFileName, null, Logger.CRITICAL, requestDto.getGroupId());

			return null;
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		try {
			insertResult = apiAuditManager.insertTransferRequestDataXSSByPass(requestDto);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + requestDto, callerFileName, logFileName, t, Logger.CRITICAL, requestDto.getGroupId());
		}

		if (insertResult == -1) {
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("2083");
			remitAPIRespDTO.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting tranferRequest : " + requestDto, callerFileName, logFileName, null, Logger.ERROR, requestDto.getGroupId());
		} else {
			requestDto.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == remitAPIRespDTO.getErrorCode()) {
			TxnBulkUploadService service = new TxnBulkUploadService();
			remitAPIRespDTO = service.uploadTxnDocument(requestDto);
		}
		// ****************** Process Request ******************************

		return Response.status(200).entity(remitAPIRespDTO).build();
	}

}
