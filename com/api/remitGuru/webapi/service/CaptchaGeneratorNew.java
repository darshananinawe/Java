package com.api.remitGuru.webapi.service;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Properties;
import java.util.UUID;

import javax.imageio.ImageIO;

import com.api.remitGuru.component.util.EncryptionDecryption2;
import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.web.controller.RGUserController;
import com.api.remitGuru.web.controller.SiteValidations;
import com.api.remitGuru.webapi.entity.CaptchaRequestDTO;
import com.api.remitGuru.webapi.entity.CaptchaResponseDTO;
import com.google.code.kaptcha.impl.DefaultKaptcha;
import com.google.code.kaptcha.util.Config;

public class CaptchaGeneratorNew {

	private final String logFileName = "CaptchaGeneratorNew";

	private SiteValidations siteValidations = new SiteValidations();

	public CaptchaResponseDTO verifyCaptcha(CaptchaRequestDTO reqDto) {

		CaptchaResponseDTO respDTO = new CaptchaResponseDTO();

		respDTO.setRequestId(reqDto.getRequestId());
		respDTO.setResponseType(reqDto.getRequestType());
		respDTO.setGroupId(reqDto.getGroupId());
		respDTO.setResponseId(reqDto.getRemitRequestId());

		try {

			String paramName = reqDto.getId();

			String ulid = reqDto.getId().split("-")[0];

			String captchaAnswer = (String) siteValidations.getSessionParam(ulid, paramName);

			if (captchaAnswer != null && captchaAnswer.equalsIgnoreCase(reqDto.getCaptchaResponse())) {

				if (reqDto.getEmailId() != null && !reqDto.getEmailId().isEmpty()) {

					EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
					String verificationToken = encDec.encryptString(reqDto.getEmailId() + "~" + ulid + "~" + UUID.randomUUID());

					RGUserController usrCntrl = new RGUserController();
					usrCntrl.addCaptchaIdentifier(reqDto.getGroupId(), reqDto.getEmailId(), verificationToken);

					respDTO.setVerificationToken(verificationToken);
					respDTO.setStatus("S");
					respDTO.setMessage("Success");

				} else {
					respDTO.setStatus("F");
					respDTO.setMessage("Fail");
				}

				// once successful , remove it from DB
				siteValidations.removeSessionParam(ulid, paramName);

			} else {
				respDTO.setStatus("F");
				respDTO.setMessage("Invalid CAPTCHA. Please try again.");
			}

		} catch (Throwable t) {
			Logger.log("4003 Error in validateCaptcha ", "API_CAPTCHA", logFileName, t, Logger.CRITICAL, reqDto.getGroupId());

			respDTO.setErrorCode("4003");
			respDTO.setErrorMessage("Error occurred while verifying captcha.");
			respDTO.setStatus("F");
		}

		return respDTO;
	}

	public CaptchaResponseDTO getCaptchaImage_V1(CaptchaRequestDTO reqDto) {

		CaptchaResponseDTO respDTO = new CaptchaResponseDTO();

		respDTO.setRequestId(reqDto.getRequestId());
		respDTO.setResponseType(reqDto.getRequestType());
		respDTO.setGroupId(reqDto.getGroupId());
		respDTO.setResponseId(reqDto.getRemitRequestId());

		try {
			String captchaCharStr =  EnvProperties.getPropertyValue("captchaCharString") == null ? "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghjkmnpqrstuvwxyz23456789" : EnvProperties.getPropertyValue("captchaCharString");
			String captchaCharLength =  EnvProperties.getPropertyValue("captchaCharLength") == null ? "6" : EnvProperties.getPropertyValue("captchaCharLength");
			String captchaFontSize =  EnvProperties.getPropertyValue("captchaFontSize") == null ? "40" : EnvProperties.getPropertyValue("captchaFontSize");
			String captchaFontColor =  EnvProperties.getPropertyValue("captchaFontColor") == null ? "black" : EnvProperties.getPropertyValue("captchaFontColor");
			String captchaFontName =  EnvProperties.getPropertyValue("captchaFontName") == null ? "Arial,Courier,Tahoma,Verdana,Serif,SansSerif" : EnvProperties.getPropertyValue("captchaFontName");
			String captchaNoiseColor =  EnvProperties.getPropertyValue("captchaNoiseColor") == null ? "black" : EnvProperties.getPropertyValue("captchaNoiseColor");
			String captchaClearFrom =  EnvProperties.getPropertyValue("captchaClearFrom") == null ? "lightGray" : EnvProperties.getPropertyValue("captchaClearFrom");
			String captchaClearTo =  EnvProperties.getPropertyValue("captchaClearTo") == null ? "white" : EnvProperties.getPropertyValue("captchaClearTo");
			
			
			DefaultKaptcha kaptcha = new DefaultKaptcha();
			Properties props = new Properties();
			//props.setProperty("kaptcha.border", "yes");
			//props.setProperty("kaptcha.border.color", "34,114,200");
			props.setProperty("kaptcha.textproducer.font.color", captchaFontColor);
			props.setProperty("kaptcha.textproducer.char.length", captchaCharLength);
			props.setProperty("kaptcha.textproducer.char.string", captchaCharStr);
			props.setProperty("kaptcha.textproducer.font.names", captchaFontName);
			props.setProperty("kaptcha.textproducer.font.size", captchaFontSize);
			//props.setProperty("kaptcha.image.width", "250");
			//props.setProperty("kaptcha.image.height", "80");
			props.setProperty("kaptcha.noise.impl", "com.google.code.kaptcha.impl.DefaultNoise");
			props.setProperty("kaptcha.noise.color", captchaNoiseColor);
			props.setProperty("kaptcha.background.impl", "com.google.code.kaptcha.impl.DefaultBackground");
			props.setProperty("kaptcha.background.clear.from", captchaClearFrom);
			props.setProperty("kaptcha.background.clear.to", captchaClearTo);
			
			if ("DTBK".equalsIgnoreCase(reqDto.getGroupId()) || "DTBT".equalsIgnoreCase(reqDto.getGroupId()) || "DTBU".equalsIgnoreCase(reqDto.getGroupId()))
			{
				props.setProperty("kaptcha.image.width", "250");
				props.setProperty("kaptcha.image.height", "80");
				props.setProperty("kaptcha.obscurificator.impl", "com.google.code.kaptcha.impl.ShadowGimpy");
			}
			else
			{
				props.setProperty("kaptcha.obscurificator.impl", "com.google.code.kaptcha.impl.WaterRipple");
			}
			
			
			kaptcha.setConfig(new Config(props));

			String captchaAnswer = kaptcha.createText();
			
			//Logger.log("captchaAnswer : " + captchaAnswer, "API_CAPTCHA", logFileName, null, Logger.INFO, reqDto.getGroupId());
			
			if (!"DTBK".equalsIgnoreCase(reqDto.getGroupId()) && !"DTBT".equalsIgnoreCase(reqDto.getGroupId()) && !"DTBU".equalsIgnoreCase(reqDto.getGroupId()))
			{
				String loadTesting = EnvProperties.getPropertyValue("LOADTESTING") == null ? "N" : EnvProperties.getPropertyValue("LOADTESTING");

				if("Y".equals(loadTesting))
				{
					captchaAnswer = EnvProperties.getPropertyValue("LOADTESTING_CAPTCHA") == null ? "123456" : EnvProperties.getPropertyValue("LOADTESTING_CAPTCHA");
				}
			}
					
			BufferedImage image = kaptcha.createImage(captchaAnswer);
			ByteArrayOutputStream os = new ByteArrayOutputStream();
			ImageIO.write(image, "png", os);
			String captchaImage = Base64.getEncoder().encodeToString(os.toByteArray());

			String uuid = UUID.randomUUID().toString();

			String ulid = String.format("%04d", new SecureRandom().nextInt(10000));

			String paramName = ulid + "-" + uuid; // combined, as it may not be available while getting the param

			// store captcha in database for verification : alternative for session storage
			int insertResult = -1;
			try {
				insertResult = siteValidations.addSessionParam(ulid, paramName, captchaAnswer);
			} catch (Throwable t) {
				insertResult = -1;
				Logger.log("2081 Error in saving SessionParam : " + reqDto, "API_CAPTCHA", logFileName, t, Logger.CRITICAL, reqDto.getGroupId());
			}

			if (insertResult == -1) {
				respDTO.setStatus("F");
				respDTO.setErrorCode("2083");
				respDTO.setErrorMessage("Logging request information Fail");
				Logger.log("2083 Error in inserting tranferRequest : " + reqDto, "API_CAPTCHA", logFileName, null, Logger.ERROR, reqDto.getGroupId());
			} else {
				reqDto.setRemitRequestId("" + insertResult);

				respDTO.setId(paramName);
				respDTO.setCaptchaImage(captchaImage);
				respDTO.setStatus("S");
				respDTO.setMessage("Success");
			}

		} catch (Throwable t) {
			Logger.log("4003 Error in getCaptchaImage_V1()  ", "API_CAPTCHA", logFileName, t, Logger.CRITICAL, reqDto.getGroupId());

			respDTO.setErrorCode("4003");
			respDTO.setErrorMessage("Error loading captcha.");
			respDTO.setStatus("F");
		}

		return respDTO;
	}
	
	public CaptchaResponseDTO verifyCaptcha_V1(CaptchaRequestDTO reqDto) {
		return verifyCaptcha(reqDto);
	}

}
