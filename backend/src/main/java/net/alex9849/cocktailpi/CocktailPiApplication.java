package net.alex9849.cocktailpi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class CocktailPiApplication {

	public static void main(String[] args) {
		if (args.length > 0 && args[0].equals("user")) {
			System.exit(UserCli.run(args));
		}
		SpringApplication.run(CocktailPiApplication.class, args);
	}

}
