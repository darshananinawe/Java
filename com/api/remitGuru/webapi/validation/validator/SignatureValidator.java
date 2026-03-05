package com.api.remitGuru.webapi.validation.validator;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.Map;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;

import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.webapi.validation.constraints.AssertSignature;
import com.api.remitGuru.webapi.validation.constraints.Signed;

public class SignatureValidator implements ConstraintValidator<AssertSignature, Object> {

//	String[] fields;

	@Override
	public void initialize(AssertSignature constraintAnnotation) {
//		this.fields = constraintAnnotation.fields();
	}

	@Override
	public boolean isValid(Object obj, ConstraintValidatorContext context) {
		try {

			final Method getSignature = obj.getClass().getMethod("getSignatures");

			Map<String, String> signatures = (Map<String, String>) getSignature.invoke(obj);

			Field[] declaredfields = obj.getClass().getDeclaredFields();

			for (Field f : declaredfields) {
				boolean isEncrypted = f.isAnnotationPresent(Signed.class);

				if (isEncrypted) {
					try {

						f.setAccessible(true);
						String signature = signatures.get(f.getName());
						String value = (String) f.get(obj);

						MessageDigest digest = MessageDigest.getInstance("SHA-256");
						byte[] hash = digest.digest(value.getBytes(StandardCharsets.UTF_8));
						String encoded = Base64.getUrlEncoder().encodeToString(hash);


						boolean result = encoded.equals(signature);
						if (!result)
							return false;
					} catch (Exception e) {
						Logger.log("Error in Exception : ", "SignatureValidator.java", "SignatureValidator", e, Logger.CRITICAL);
						return false;
					}
				}

			}

		} catch (Exception e) {
			Logger.log("Error in Exception outer : ", "SignatureValidator.java", "SignatureValidator", e, Logger.CRITICAL);
			return false;
		}
		return true;
	}

}
