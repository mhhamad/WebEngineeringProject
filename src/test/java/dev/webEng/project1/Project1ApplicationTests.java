package dev.webEng.project1;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class Project1ApplicationTests {

	@Value("${spring.datasource.url}")
	private String databaseUrl;

	@Test
	void contextLoads() {
	}

	/** The tests create and delete data, so they must never run on the shared database. */
	@Test
	void testsUseTheInMemoryDatabase() {
		assertTrue(databaseUrl.startsWith("jdbc:h2:mem:"));
	}

}
