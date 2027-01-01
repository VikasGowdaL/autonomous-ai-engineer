package com.engineer.autonomousaiengineer;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
@SpringBootTest(properties = "spring.ai.google.genai.api-key=test-key-not-used-by-context-test")
class AutonomousAiEngineerApplicationTests { @Test void contextLoads() { } }