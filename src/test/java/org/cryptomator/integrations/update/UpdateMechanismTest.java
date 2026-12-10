package org.cryptomator.integrations.update;

import org.cryptomator.integrations.common.IntegrationsLoader;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.util.Map;
import java.util.Optional;

public class UpdateMechanismTest {

	@Nested
	@DisplayName("get()")
	@SuppressWarnings("rawtypes")
	public class Get {

		private static final String A = "com.example.A";
		private static final String B = "com.example.B";

		private final Map<String, UpdateMechanism> available = Map.of(A, Mockito.mock(UpdateMechanism.class), B, Mockito.mock(UpdateMechanism.class));
		private MockedStatic<IntegrationsLoader> loader;

		@BeforeEach
		public void setup() {
			// the loader only knows A and B, any other class name is either unknown or unavailable:
			loader = Mockito.mockStatic(IntegrationsLoader.class, invocation -> Optional.ofNullable(available.get(invocation.<String>getArgument(1))));
		}

		@AfterEach
		public void tearDown() {
			loader.close();
			System.clearProperty(UpdateMechanism.UPDATE_MECHANISM_PROPERTY);
		}

		@ParameterizedTest(name = "\"{0}\" yields {1}")
		@DisplayName("returns the first available update mechanism")
		@CsvSource(delimiter = '|', textBlock = """
				'com.example.A'                     | com.example.A
				'com.example.A,com.example.B'       | com.example.A
				'com.example.B,com.example.A'       | com.example.B
				'com.example.X,com.example.B'       | com.example.B
				' com.example.X ,, com.example.B ,' | com.example.B
				""")
		public void testGet(String propertyValue, String expected) {
			System.setProperty(UpdateMechanism.UPDATE_MECHANISM_PROPERTY, propertyValue);

			var result = UpdateMechanism.get();

			Assertions.assertSame(available.get(expected), result.orElseThrow());
		}

		@ParameterizedTest(name = "\"{0}\" yields empty result")
		@DisplayName("returns empty if no update mechanism is available")
		@ValueSource(strings = {"", " , ", "com.example.X", "com.example.X,com.example.Y"})
		public void testGetNoneAvailable(String propertyValue) {
			System.setProperty(UpdateMechanism.UPDATE_MECHANISM_PROPERTY, propertyValue);

			var result = UpdateMechanism.get();

			Assertions.assertTrue(result.isEmpty());
		}

		@Test
		@DisplayName("returns empty if the property is not set")
		public void testGetPropertyNotSet() {
			var result = UpdateMechanism.get();

			Assertions.assertTrue(result.isEmpty());
			loader.verifyNoInteractions();
		}

		@Test
		@DisplayName("does not load less preferred update mechanisms")
		public void testGetDoesNotLoadLessPreferred() {
			System.setProperty(UpdateMechanism.UPDATE_MECHANISM_PROPERTY, A + "," + B);

			UpdateMechanism.get();

			loader.verify(() -> IntegrationsLoader.loadSpecific(UpdateMechanism.class, B), Mockito.never());
		}

	}

}
