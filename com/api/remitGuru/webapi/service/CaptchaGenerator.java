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

import nl.captcha.Captcha;
import nl.captcha.backgrounds.SquigglesBackgroundProducer;
import nl.captcha.noise.CurvedLineNoiseProducer;
import nl.captcha.text.producer.NumbersAnswerProducer;

public class CaptchaGenerator {

	private final String logFileName = "CaptchaGenerator";

	private SiteValidations siteValidations = new SiteValidations();

	public CaptchaResponseDTO getCaptchaImage(CaptchaRequestDTO reqDto) {

		CaptchaResponseDTO respDTO = new CaptchaResponseDTO();

		respDTO.setRequestId(reqDto.getRequestId());
		respDTO.setResponseType(reqDto.getRequestType());
		respDTO.setGroupId(reqDto.getGroupId());
		respDTO.setResponseId(reqDto.getRemitRequestId());

		try {

			Captcha captcha = new Captcha.Builder(150, 50).addText(new NumbersAnswerProducer())
					// .addBackground(new FlatColorBackgroundProducer(new Color(176, 224, 230) ))
					.addBackground(new SquigglesBackgroundProducer()).addBorder().addNoise(new CurvedLineNoiseProducer())
					// .gimp(new FishEyeGimpyRenderer())
					.build();

			BufferedImage bgTileSprite = captcha.getImage();
			ByteArrayOutputStream os = new ByteArrayOutputStream();
			ImageIO.write(bgTileSprite, "png", os);
			String captchaImage = Base64.getEncoder().encodeToString(os.toByteArray());

			String uuid = UUID.randomUUID().toString();

			String ulid = String.format("%04d", new SecureRandom().nextInt(10000));

			String paramName = ulid + "-" + uuid; // combined, as it may not be available while getting the param

			String captchaAnswer = captcha.getAnswer();
			
			String loadTesting = EnvProperties.getPropertyValue("LOADTESTING") == null ? "N" : EnvProperties.getPropertyValue("LOADTESTING");

			if("Y".equals(loadTesting))
			{
				captchaAnswer = EnvProperties.getPropertyValue("LOADTESTING_CAPTCHA") == null ? "123456" : EnvProperties.getPropertyValue("LOADTESTING_CAPTCHA");
			}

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
			Logger.log("4003 Error in getCaptchaImage()  ", "API_CAPTCHA", logFileName, t, Logger.CRITICAL, reqDto.getGroupId());

			respDTO.setErrorCode("4003");
			respDTO.setErrorMessage("Error loading captcha.");
			respDTO.setStatus("F");
		}

		return respDTO;
	}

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
}
