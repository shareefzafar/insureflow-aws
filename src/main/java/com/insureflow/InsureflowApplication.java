package com.insureflow;

import com.insureflow.service.SecretsManagerService;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

import java.util.Map;
import java.util.logging.Logger;

@SpringBootApplication
public class InsureflowApplication {

	private static final Logger log =
			Logger.getLogger(InsureflowApplication.class.getName());

	public static void main(String[] args) {
		System.setProperty(
				"spring.servlet.multipart.enabled", "true");
		System.setProperty(
				"spring.servlet.multipart.max-file-size", "50MB");
		System.setProperty(
				"spring.servlet.multipart.max-request-size", "50MB");

		ConfigurableApplicationContext ctx =
				SpringApplication.run(
						InsureflowApplication.class, args);

		// Fetch secrets at startup
		try {
			SecretsManagerService svc =
					ctx.getBean(SecretsManagerService.class);

			Map<String, String> secrets =
					svc.getSecret("insureflow/dev/config");

			log.info("✅ Secrets loaded successfully:");
			secrets.forEach((k, v) ->
					log.info("  " + k + " = "
							+ v.substring(0, 2) + "****"));

		} catch (Exception e) {
			log.warning("⚠️ Could not load secrets: "
					+ e.getMessage());
		}
	}
}