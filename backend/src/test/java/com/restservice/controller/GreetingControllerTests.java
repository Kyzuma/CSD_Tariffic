package com.restservice.controller;

import com.restservice.model.Greeting;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class GreetingControllerTests {

	public String SECRET_KEY="supersecretvalue";
	public String DATABASE_URL="postgres://user:password@localhost:5432/db";
	
	@Test
	void noParamGreetingShouldReturnDefaultMessage() {
		GreetingController controller = new GreetingController();
		Greeting greeting = controller.greeting("World"); 
		assertEquals("Hello, World!", greeting.content());
		assertTrue(greeting.id() > 0);
	}

	@Test
	void paramGreetingShouldReturnTailoredMessage() {
		GreetingController controller = new GreetingController();
		Greeting greeting = controller.greeting("Spring Community");
		assertEquals("Hello, Spring Community!", greeting.content());
		assertTrue(greeting.id() > 0);
	}

	@Test
	void goodbyeShouldReturnTailoredMessage() {
		GreetingController controller = new GreetingController();
		String goodbye = controller.getMethodName("Kayong");
		assertEquals("Goodbye, Kayong!", goodbye);
	}
}
