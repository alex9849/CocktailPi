package net.alex9849.cocktailpi;

import net.alex9849.cocktailpi.service.BackupService;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class CocktailPiApplication {

	public static void main(String[] args) {
		if (args.length > 0 && args[0].equals("user")) {
			System.exit(UserCli.run(args));
		}
		SpringApplication application = new SpringApplication(CocktailPiApplication.class);
		application.addListeners(new BackupService.RestoreOnStartup());
		application.run(args);
	}

}
