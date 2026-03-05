package com.api.remitGuru.webapi.service;

import java.io.FileOutputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.SiteValidations;
import com.api.remitGuru.web.controller.TxnBulkUploadController;
import com.api.remitGuru.webapi.entity.RemitAPIResponseDTO;
import com.api.remitGuru.webapi.entity.TxnBulkUploadDTO;
import com.api.remitGuru.webapi.validation.validator.SiteValidationException;

public class TxnBulkUploadService {

	private static final String LOG_FILE_NAME = "TxnBulkUploadService";

	@SuppressWarnings({ "unchecked", "rawtypes" })
	public RemitAPIResponseDTO uploadTxnDocument(TxnBulkUploadDTO requestDto) throws Throwable {

		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();

		remitAPIRespDTO.setRequestId(requestDto.getRequestId());
		remitAPIRespDTO.setResponseType(requestDto.getRequestType());
		remitAPIRespDTO.setGroupId(requestDto.getGroupId());
		remitAPIRespDTO.setResponseId(requestDto.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(requestDto.getRequestId());
		siteValidationRespDTO.setResponseType(requestDto.getRequestType());
		siteValidationRespDTO.setGroupId(requestDto.getGroupId());
		siteValidationRespDTO.setResponseId(requestDto.getRemitRequestId());

		siteValidation.checkMandatoryTxtbox("userId", "userId", requestDto.getUserId());
		siteValidation.checkNumberValue("userId", "userId", requestDto.getUserId());
		siteValidation.validateLength("userId", "userId", requestDto.getUserId(), 10, 10);

		siteValidation.checkMandatoryTxtbox("docType", "docType", requestDto.getDocType());
		siteValidation.checkSpaceValueEntered("docType", "docType", requestDto.getDocType());
		siteValidation.checkStringValue("docType", "docType", requestDto.getDocType());

		siteValidation.checkMandatoryTxtbox("docName", "docName", requestDto.getDocName());
		siteValidation.checkSpaceValueEntered("docName", "docName", requestDto.getDocName());

		siteValidation.checkMandatoryTxtbox("docExtension", "docExtension", requestDto.getDocExtension());
		siteValidation.checkSpaceValueEntered("docExtension", "docExtension", requestDto.getDocExtension());
		siteValidation.validateNickName("docExtension", "docExtension", requestDto.getDocExtension());

		// base 64 data
		siteValidation.checkMandatoryTxtbox("document", "document", requestDto.getDocument());
		siteValidation.checkSpaceValueEntered("document", "document", requestDto.getDocument());

		// update if required
		siteValidation.checkMandatoryTxtbox("countryCode", "countryCode", requestDto.getCountryCode());
		siteValidation.checkSpaceValueEntered("countryCode", "countryCode", requestDto.getCountryCode());

		siteValidation.checkMandatoryTxtbox("agentId", "agentId", requestDto.getAgentId());
		siteValidation.checkSpaceValueEntered("agentId", "agentId", requestDto.getAgentId());

		siteValidation.checkMandatoryTxtbox("branchId", "branchId", requestDto.getBranchId());
		siteValidation.checkSpaceValueEntered("branchId", "branchId", requestDto.getBranchId());

		siteValidation.checkMandatoryTxtbox("corporateId", "corporateId", requestDto.getCorporateId());
		siteValidation.checkSpaceValueEntered("corporateId", "corporateId", requestDto.getCorporateId());

		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(requestDto.getGroupId());
		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {

				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";

				Map<String, String> errorData = new HashMap<>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());

				errorList.add(errorData);
			}

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "API_Verification.java", "SiteValidation", null, Logger.WARNING, requestDto.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties.getMessage("message.sitevalidation.fail_" + requestDto.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation

		String mimeType = "", document = "";
		if (requestDto.getDocument().indexOf("base64") > -1) {
			mimeType = requestDto.getDocument().substring(0, requestDto.getDocument().indexOf(","));

			document = requestDto.getDocument().substring(requestDto.getDocument().indexOf(",") + 1, requestDto.getDocument().length());
		} else {
			document = requestDto.getDocument();
			mimeType = "unknown";
		}

		byte[] fileData = org.apache.commons.codec.binary.Base64.decodeBase64(document.trim());

		if (null == fileData) {
			remitAPIRespDTO.setErrorCode("9012");
			remitAPIRespDTO.setErrorMessage("Invalid Document");
			remitAPIRespDTO.setStatus("F");

			return remitAPIRespDTO;
		}

		TxnBulkUploadController controller = new TxnBulkUploadController();

		// check if the file with same name already exists
		ArrayList<String[]> fileExists = controller.checkIfFileExists(errorList);
		if (fileExists != null && !fileExists.isEmpty()) {
			remitAPIRespDTO.setErrorCode("9012");
			remitAPIRespDTO.setErrorMessage("Document with same name already exists.");
			remitAPIRespDTO.setStatus("F");
			return remitAPIRespDTO;
		}

		// insert into sender risk doc uplaod

		ArrayList addData = new ArrayList();

		addData.add(requestDto.getGroupId());// 0
		addData.add(requestDto.getUserId()); // 1
		addData.add("U"); // 2 - recordStatus = uploaded
		addData.add("N"); // 3 - Mail to Sender
		addData.add("N"); // 4 - Mail to CS
		addData.add("document"); // 5
		addData.add("D"); // 6 save file type F - folder | D - DB

		DateFormat df = new SimpleDateFormat("yyyyMMdd_HHmmssS");
		String strFileName = df.format(new java.util.Date());
		strFileName = strFileName + "_" + requestDto.getUserId() + "_" + requestDto.getDocType() + "." + requestDto.getDocExtension();
		String path = EnvProperties.getValue("TXN_BULK_UPLOAD_FILE_PATH") + "BulkTxnUploads/" + strFileName.trim();

		addData.add(requestDto.getDocType()); // 7
		addData.add(requestDto.getDocExtension()); // 8
		addData.add(requestDto.getDocName()); // 9 original file name | customerFileName
		addData.add(requestDto.getDocSize()); // 10 docSize
		addData.add(fileData); // 11 file byte array
		addData.add(mimeType); // 12 mimeType
		addData.add(strFileName.trim()); // 13 - fileName
		addData.add(path); // 14 - filePath
		addData.add(""); // 15 - recordCount

		addData.add(requestDto.getCountryCode()); // 16
		addData.add(requestDto.getCorporateId()); // 17
		addData.add(requestDto.getAgentId()); // 18
		addData.add(requestDto.getBranchId()); // 19
		addData.add(""); // 20 - daemonId

		try {
			if (true) { // Check flag from properties to enable saving to file system
				byte[] decodedBytes = Base64.getDecoder().decode(document.trim().getBytes(StandardCharsets.UTF_8));
				try (OutputStream fileWriter = new FileOutputStream(path)) {
					// Auto-Closable
					fileWriter.write(decodedBytes);
				}
			}
		} catch (Throwable t) {
			Logger.log("Error in insertDocumentData storing data loginId : " + requestDto.getUserId(), "API_Verifications.java", LOG_FILE_NAME, t, Logger.CRITICAL, requestDto.getGroupId());
		}

		int insResult = -1;

		try {
			insResult = controller.insertDocumentData(addData);
		} catch (Throwable t) {
			Logger.log("Error in insertDocumentData loginId : " + requestDto.getUserId(), "API_Verifications.java", LOG_FILE_NAME, t, Logger.CRITICAL, requestDto.getGroupId());
		}

		if (insResult != -1) {
			remitAPIRespDTO.setMessage("Success");
			remitAPIRespDTO.setStatus("S");
		} else {
			remitAPIRespDTO.setErrorCode("9012");
			remitAPIRespDTO.setErrorMessage("Failed to upload file.");
			remitAPIRespDTO.setStatus("F");
		}

		// delete file from folder
		try {
			Files.deleteIfExists(Paths.get(path));
		} catch (Exception e) {
			Logger.log("Error occurred while deliting uploaded file : " + requestDto.getUserId(), "API_Verifications.java", LOG_FILE_NAME, e, Logger.CRITICAL, requestDto.getGroupId());
		}

		return remitAPIRespDTO;

	}

}
